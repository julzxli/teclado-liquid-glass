use crate::Layer;

pub fn rows(layer: Layer) -> [&'static str; 3] {
    match layer {
        Layer::Letters => ["qwertyuiop", "asdfghjklñ", "zxcvbnm"],
        Layer::Numbers => ["1234567890", "-/:;()$&@\"", ".,?!'"],
        Layer::Symbols => ["[]{}#%^*+=", "_\\|~<>€£¥•", ".,?!'"],
    }
}

pub fn accents(c: char) -> &'static str {
    match c {
        'a' => "á",
        'e' => "é",
        'i' => "í",
        'o' => "ó",
        'u' => "úü",
        '?' => "¿",
        '!' => "¡",
        _ => "",
    }
}
