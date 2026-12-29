"""Synthesises the key clicks (original sounds, under 30 ms each)."""
import math, random, struct, wave
from pathlib import Path

RATE = 44100
OUT = Path(__file__).resolve().parent.parent / "app/src/main/res/raw"

def click(name, freq, ms, noise, seed):
    rnd = random.Random(seed)
    n = int(RATE * ms / 1000)
    with wave.open(str(OUT / f"{name}.wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE)
        frames = bytearray()
        for i in range(n):
            t = i / RATE
            env = math.exp(-t * 320) * min(1.0, i / 20) * (1 - i / n)
            v = (1 - noise) * math.sin(2 * math.pi * freq * t) + noise * rnd.uniform(-1, 1)
            frames += struct.pack("<h", int(v * env * 26000))
        w.writeframes(bytes(frames))

click("key", 1900, 18, 0.45, 1)
click("delete", 950, 24, 0.55, 2)
click("modifier", 1250, 22, 0.35, 3)
