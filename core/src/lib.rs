mod jni;
mod layout;
pub use layout::{accents, rows};

#[derive(Clone, Copy, Debug, Default, PartialEq, Eq)]
pub enum Layer { #[default] Letters, Numbers, Symbols }

#[derive(Clone, Copy, Debug, Default, PartialEq, Eq)]
pub enum Shift { #[default] Off, Once, Lock }

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Key { Char(char), Shift, Backspace, Space, Enter, ToNumbers, ToSymbols, ToLetters }

#[derive(Clone, Debug, PartialEq, Eq)]
pub enum Action { Insert(String), Delete, Enter, None }

const DOUBLE_TAP_MS: u64 = 300;

#[derive(Debug, Default)]
pub struct State {
    pub layer: Layer,
    pub shift: Shift,
    last_shift_ms: Option<u64>,
}

impl State {
    pub fn press(&mut self, key: Key, now_ms: u64) -> Action {
        if key != Key::Shift {
            self.last_shift_ms = None;
        }
        match key {
            Key::Char(c) => {
                let text = if self.shift == Shift::Off { c.to_string() } else { c.to_uppercase().collect() };
                if self.shift == Shift::Once {
                    self.shift = Shift::Off;
                }
                return Action::Insert(text);
            }
            Key::Shift => {
                let double = self.last_shift_ms.is_some_and(|t| now_ms.saturating_sub(t) < DOUBLE_TAP_MS);
                self.shift = match self.shift {
                    Shift::Lock => Shift::Off,
                    _ if double => Shift::Lock,
                    Shift::Off => Shift::Once,
                    Shift::Once => Shift::Off,
                };
                self.last_shift_ms = Some(now_ms);
            }
            Key::Space => {
                self.layer = Layer::Letters;
                return Action::Insert(" ".into());
            }
            Key::Backspace => return Action::Delete,
            Key::Enter => return Action::Enter,
            Key::ToNumbers => self.layer = Layer::Numbers,
            Key::ToSymbols => self.layer = Layer::Symbols,
            Key::ToLetters => self.layer = Layer::Letters,
        }
        Action::None
    }

    pub fn auto_cap(&mut self, before: &str) {
        if self.shift == Shift::Lock {
            return;
        }
        let starts = before.is_empty() || [". ", "? ", "! ", "\n"].iter().any(|end| before.ends_with(end));
        self.shift = if starts { Shift::Once } else { Shift::Off };
    }
}

pub fn key_from_code(code: i32) -> Option<Key> {
    Some(match code {
        -1 => Key::Shift,
        -2 => Key::Backspace,
        -3 => Key::Space,
        -4 => Key::Enter,
        -5 => Key::ToNumbers,
        -6 => Key::ToSymbols,
        -7 => Key::ToLetters,
        c => Key::Char(char::from_u32(u32::try_from(c).ok()?)?),
    })
}

/// "<action>|<layer>|<shift>|<text>"; the text goes last because it may contain '|'.
pub fn encode(action: &Action, s: &State) -> String {
    let (kind, text) = match action {
        Action::Insert(t) => ('I', t.as_str()),
        Action::Delete => ('D', ""),
        Action::Enter => ('E', ""),
        Action::None => ('N', ""),
    };
    format!("{kind}|{}|{}|{text}", s.layer as u8, s.shift as u8)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn enie_junto_a_la_l() { assert!(rows(Layer::Letters)[1].ends_with("lñ")); }

    #[test]
    fn shift_una_vez() {
        let mut s = State::default();
        s.press(Key::Shift, 0);
        assert_eq!(s.press(Key::Char('ñ'), 1), Action::Insert("Ñ".into()));
        assert_eq!(s.shift, Shift::Off);
    }

    #[test]
    fn doble_toque_bloquea() {
        let mut s = State::default();
        s.press(Key::Shift, 0);
        s.press(Key::Shift, 200);
        assert_eq!(s.shift, Shift::Lock);
    }

    #[test]
    fn dos_toques_lentos_apagan() {
        let mut s = State::default();
        s.press(Key::Shift, 0);
        s.press(Key::Shift, 900);
        assert_eq!(s.shift, Shift::Off);
    }

    #[test]
    fn doble_toque_bloquea_con_mayuscula_automatica() {
        let mut s = State::default();
        s.auto_cap("");
        s.press(Key::Shift, 1000);
        s.press(Key::Shift, 1150);
        assert_eq!(s.shift, Shift::Lock);
    }

    #[test]
    fn mayuscula_tras_punto() {
        let mut s = State::default();
        s.auto_cap("Hola. ");
        assert_eq!(s.shift, Shift::Once);
        s.auto_cap("Hola. a");
        assert_eq!(s.shift, Shift::Off);
    }

    #[test]
    fn espacio_vuelve_a_letras() {
        let mut s = State::default();
        s.press(Key::ToNumbers, 0);
        assert_eq!(s.press(Key::Space, 1), Action::Insert(" ".into()));
        assert_eq!(s.layer, Layer::Letters);
    }

    #[test]
    fn acentos() {
        assert_eq!(accents('u'), "úü");
        assert_eq!(accents('?'), "¿");
        assert_eq!(accents('!'), "¡");
    }
}
