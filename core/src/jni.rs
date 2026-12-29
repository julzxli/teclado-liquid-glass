use std::sync::{Mutex, MutexGuard};

use jni::objects::{JObject, JString};
use jni::sys::{jint, jlong, jstring};
use jni::JNIEnv;

use crate::{accents, encode, key_from_code, rows, Action, Layer, State};

static STATE: Mutex<Option<State>> = Mutex::new(None);

fn state() -> MutexGuard<'static, Option<State>> {
    STATE.lock().unwrap_or_else(|e| e.into_inner())
}

fn layer_from(n: jint) -> Layer {
    match n {
        1 => Layer::Numbers,
        2 => Layer::Symbols,
        _ => Layer::Letters,
    }
}

fn out(env: &mut JNIEnv, s: &str) -> jstring {
    env.new_string(s).map(|j| j.into_raw()).unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_io_github_tecladoliquido_Core_nativePress(mut env: JNIEnv, _o: JObject, code: jint, now: jlong) -> jstring {
    let text = {
        let mut guard = state();
        let s = guard.get_or_insert_with(State::default);
        let action = key_from_code(code).map_or(Action::None, |k| s.press(k, now as u64));
        encode(&action, s)
    };
    out(&mut env, &text)
}

#[no_mangle]
pub extern "system" fn Java_io_github_tecladoliquido_Core_nativeAutoCap(mut env: JNIEnv, _o: JObject, before: JString) -> jstring {
    let before: String = env.get_string(&before).map(Into::into).unwrap_or_default();
    let text = {
        let mut guard = state();
        let s = guard.get_or_insert_with(State::default);
        s.auto_cap(&before);
        encode(&Action::None, s)
    };
    out(&mut env, &text)
}

#[no_mangle]
pub extern "system" fn Java_io_github_tecladoliquido_Core_nativeReset(_env: JNIEnv, _o: JObject, layer: jint) {
    *state() = Some(State { layer: layer_from(layer), ..State::default() });
}

#[no_mangle]
pub extern "system" fn Java_io_github_tecladoliquido_Core_nativeRows(mut env: JNIEnv, _o: JObject, layer: jint) -> jstring {
    out(&mut env, &rows(layer_from(layer)).join("\n"))
}

#[no_mangle]
pub extern "system" fn Java_io_github_tecladoliquido_Core_nativeAccents(mut env: JNIEnv, _o: JObject, code: jint) -> jstring {
    out(&mut env, char::from_u32(code as u32).map_or("", accents))
}
