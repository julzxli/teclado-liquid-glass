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

#[derive(Debug, Default)]
pub struct State {
    pub layer: Layer,
    pub shift: Shift,
}

impl State {
    pub fn press(&mut self, _key: Key, _now_ms: u64) -> Action { Action::None }
    pub fn auto_cap(&mut self, _before: &str) {}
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
