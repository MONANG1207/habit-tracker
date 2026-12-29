"""
Original synthesized music and SFX generator for TickStreak promo video.
48 kHz, 24-bit PCM stereo WAV output, driven deterministically by src/timeline.json.
Zero external audio samples or copyrighted material.
"""

import json
import math
import os
import random
import struct
import wave

SAMPLE_RATE = 48000
TWO_PI = 2.0 * math.pi


def clamp(v: float, lo: float = -1.0, hi: float = 1.0) -> float:
    return lo if v < lo else (hi if v > hi else v)


def write_wav_24bit(path: str, left: list[float], right: list[float] | None = None) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    if right is None:
        right = left
    n = min(len(left), len(right))
    buf = bytearray(n * 6)
    scale = 8388607.0
    idx = 0
    for i in range(n):
        lv = int(round(clamp(left[i]) * scale))
        rv = int(round(clamp(right[i]) * scale))
        buf[idx] = lv & 0xFF
        buf[idx + 1] = (lv >> 8) & 0xFF
        buf[idx + 2] = (lv >> 16) & 0xFF
        buf[idx + 3] = rv & 0xFF
        buf[idx + 4] = (rv >> 8) & 0xFF
        buf[idx + 5] = (rv >> 16) & 0xFF
        idx += 6

    with wave.open(path, "wb") as wf:
        wf.setnchannels(2)
        wf.setsampwidth(3)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(bytes(buf))


def synth_tick() -> list[float]:
    n = int(0.035 * SAMPLE_RATE)
    out = [0.0] * n
    for i in range(n):
        t = i / SAMPLE_RATE
        env = math.exp(-t * 145.0)
        freq = 1800.0 + 900.0 * math.exp(-t * 250.0)
        out[i] = 0.75 * env * math.sin(TWO_PI * freq * t)
    return out


def synth_pop() -> list[float]:
    n = int(0.09 * SAMPLE_RATE)
    out = [0.0] * n
    for i in range(n):
        t = i / SAMPLE_RATE
        env = math.exp(-t * 48.0) * (1.0 - math.exp(-t * 900.0))
        freq = 520.0 + 420.0 * math.exp(-t * 90.0)
        out[i] = 0.72 * env * math.sin(TWO_PI * freq * t)
    return out


def synth_streak_up() -> list[float]:
    notes = [440.0, 523.25, 659.25]  # A4 -> C5 -> E5
    n = int(0.45 * SAMPLE_RATE)
    out = [0.0] * n
    for idx, freq in enumerate(notes):
        start = int(idx * 0.085 * SAMPLE_RATE)
        dur = int(0.24 * SAMPLE_RATE)
        for j in range(dur):
            if start + j >= n:
                break
            t = j / SAMPLE_RATE
            env = math.exp(-t * 16.0) * min(1.0, t / 0.004)
            sig = math.sin(TWO_PI * freq * t) + 0.3 * math.sin(TWO_PI * freq * 2.0 * t)
            out[start + j] += 0.35 * env * sig
    return out


def synth_chime() -> list[float]:
    freqs = [880.0, 1046.5, 1318.5]  # A5, C6, E6
    n = int(0.75 * SAMPLE_RATE)
    out = [0.0] * n
    for i in range(n):
        t = i / SAMPLE_RATE
        env = math.exp(-t * 5.2) * min(1.0, t / 0.005)
        sig = sum(math.sin(TWO_PI * f * t) for f in freqs) / len(freqs)
        sig += 0.25 * math.sin(TWO_PI * 1760.0 * t) * math.exp(-t * 9.0)
        out[i] = 0.6 * env * sig
    return out


def synth_impact() -> list[float]:
    rng = random.Random(42)
    n = int(0.55 * SAMPLE_RATE)
    out = [0.0] * n
    lp = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        freq = 35.0 + 62.0 * math.exp(-t * 22.0)
        sub = math.sin(TWO_PI * freq * t) * math.exp(-t * 7.5)
        noise = (rng.random() * 2.0 - 1.0)
        lp = lp * 0.78 + noise * 0.22
        burst = lp * math.exp(-t * 28.0)
        out[i] = clamp(0.8 * sub + 0.45 * burst)
    return out


def synth_shutter() -> list[float]:
    rng = random.Random(99)
    n = int(0.14 * SAMPLE_RATE)
    out = [0.0] * n
    for click_t in (0.0, 0.055):
        start = int(click_t * SAMPLE_RATE)
        dur = int(0.025 * SAMPLE_RATE)
        for j in range(dur):
            if start + j >= n:
                break
            t = j / SAMPLE_RATE
            env = math.exp(-t * 220.0)
            click = math.sin(TWO_PI * 2400.0 * t) * 0.55 + (rng.random() * 2.0 - 1.0) * 0.45
            out[start + j] += 0.7 * env * click
    return out


def synth_whoosh() -> list[float]:
    rng = random.Random(7)
    n = int(0.38 * SAMPLE_RATE)
    out = [0.0] * n
    bp = 0.0
    lp = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        u = t / 0.38
        env = math.sin(math.pi * u) ** 1.4
        cutoff = 300.0 + 3700.0 * (u ** 1.3)
        alpha = min(0.95, TWO_PI * cutoff / SAMPLE_RATE)
        x = rng.random() * 2.0 - 1.0
        lp = lp + alpha * (x - lp)
        bp = bp * 0.65 + (x - lp) * 0.35
        out[i] = 0.55 * env * (lp * 0.6 + bp * 0.4)
    return out


def synth_riser() -> list[float]:
    rng = random.Random(123)
    dur_s = 1.45
    n = int(dur_s * SAMPLE_RATE)
    out = [0.0] * n
    lp = 0.0
    phase = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        u = t / dur_s
        env = (u ** 1.8) * (1.0 if u < 0.96 else (1.0 - u) / 0.04)
        cutoff = 250.0 + 4200.0 * (u ** 2.0)
        alpha = min(0.95, TWO_PI * cutoff / SAMPLE_RATE)
        x = rng.random() * 2.0 - 1.0
        lp = lp + alpha * (x - lp)
        freq = 220.0 + 440.0 * (u ** 2.0)
        phase += TWO_PI * freq / SAMPLE_RATE
        tone = math.sin(phase) * 0.25
        out[i] = 0.55 * env * (lp * 0.75 + tone)
    return out


def generate_music(duration_s: float, cut: str) -> tuple[list[float], list[float]]:
    n = int(round(duration_s * SAMPLE_RATE))
    left = [0.0] * n
    right = [0.0] * n
    rng = random.Random(2026)

    beat_s = 0.5  # 120 BPM
    bar_s = 2.0
    bass_roots = [110.0, 87.31, 130.81, 98.00]  # A2, F2, C3, G2
    arp_notes_am = [
        [220.0, 261.63, 329.63, 440.0],   # Am
        [174.61, 220.0, 261.63, 349.23],  # F
        [261.63, 329.63, 392.00, 523.25], # C
        [196.00, 246.94, 293.66, 392.00], # G
    ]

    total_bars = int(round(duration_s / bar_s))
    final_bar = total_bars - 1

    # Helper to add sample safely
    def add_lr(idx: int, l_val: float, r_val: float) -> None:
        if 0 <= idx < n:
            left[idx] += l_val
            right[idx] += r_val

    # 1. Soft pulse in intro bars (bars 0..1 for 30s, bar 0 for 15s)
    intro_beats = 4 if cut == "15s" else 8
    for b in range(intro_beats):
        start = int(b * beat_s * SAMPLE_RATE)
        dur = int(0.18 * SAMPLE_RATE)
        for j in range(dur):
            t = j / SAMPLE_RATE
            env = math.exp(-t * 22.0)
            sig = 0.22 * env * math.sin(TWO_PI * 110.0 * t)
            add_lr(start + j, sig, sig)

    # 2. Full groove from drop bar until final bar
    drop_bar = 1 if cut == "15s" else 2
    end_groove_bar = final_bar

    for bar in range(drop_bar, end_groove_bar):
        chord_idx = (bar - drop_bar) % 4
        root = bass_roots[chord_idx]
        arp = arp_notes_am[chord_idx]
        bar_start_s = bar * bar_s

        # Kick on every beat
        for beat in range(4):
            start = int((bar_start_s + beat * beat_s) * SAMPLE_RATE)
            dur = int(0.22 * SAMPLE_RATE)
            for j in range(dur):
                t = j / SAMPLE_RATE
                f = 46.0 + 115.0 * math.exp(-t * 36.0)
                env = math.exp(-t * 14.0)
                sig = 0.55 * env * math.sin(TWO_PI * f * t)
                add_lr(start + j, sig, sig)

        # Clap on beats 2 & 4 (indices 1 & 3)
        for beat in (1, 3):
            start = int((bar_start_s + beat * beat_s) * SAMPLE_RATE)
            dur = int(0.15 * SAMPLE_RATE)
            hp = 0.0
            prev = 0.0
            for j in range(dur):
                t = j / SAMPLE_RATE
                x = rng.random() * 2.0 - 1.0
                hp = 0.7 * (hp + x - prev)
                prev = x
                env = math.exp(-t * 26.0)
                sig = 0.28 * env * hp
                add_lr(start + j, sig * 0.92, sig * 1.05)

        # Hats: offbeat 8ths + 16ths in later bars
        dense_hats = (cut == "30s" and bar >= 7) or (cut == "15s" and bar >= 4)
        step_count = 16 if dense_hats else 8
        step_dur_s = bar_s / step_count
        for s_idx in range(step_count):
            if not dense_hats and s_idx % 2 == 0:
                continue
            start = int((bar_start_s + s_idx * step_dur_s) * SAMPLE_RATE)
            dur = int(0.045 * SAMPLE_RATE)
            accent = 1.0 if s_idx % 2 == 1 else 0.55
            prev = 0.0
            for j in range(dur):
                t = j / SAMPLE_RATE
                x = rng.random() * 2.0 - 1.0
                hp = x - prev
                prev = x
                env = math.exp(-t * 85.0)
                sig = 0.14 * accent * env * hp
                pan = 0.15 if s_idx % 2 == 0 else -0.15
                add_lr(start + j, sig * (1.0 - pan), sig * (1.0 + pan))

        # Bassline (syncopated 8th groove)
        bass_pattern = [0, 2, 3, 4, 6]
        for step in bass_pattern:
            start = int((bar_start_s + step * 0.25) * SAMPLE_RATE)
            dur = int(0.24 * SAMPLE_RATE)
            freq = root * (1.5 if step == 6 else 1.0)
            for j in range(dur):
                t = j / SAMPLE_RATE
                env = math.exp(-t * 9.0) * min(1.0, t / 0.005)
                sig = (
                    0.26 * math.sin(TWO_PI * freq * t)
                    + 0.10 * math.sin(TWO_PI * freq * 2.0 * t)
                ) * env
                add_lr(start + j, sig, sig)

        # Plucky arpeggio (from bar 3 in 30s, or drop_bar in 15s)
        arp_active = (cut == "15s") or (bar >= 3)
        if arp_active:
            for step in range(8):
                start = int((bar_start_s + step * 0.25) * SAMPLE_RATE)
                dur = int(0.20 * SAMPLE_RATE)
                freq = arp[step % len(arp)]
                pan = -0.25 if step % 2 == 0 else 0.25
                for j in range(dur):
                    t = j / SAMPLE_RATE
                    env = math.exp(-t * 15.0) * min(1.0, t / 0.003)
                    sig = (
                        0.15 * math.sin(TWO_PI * freq * t)
                        + 0.06 * math.sin(TWO_PI * freq * 2.0 * t)
                    ) * env
                    add_lr(start + j, sig * (1.0 - pan), sig * (1.0 + pan))

    # 3. Final chord stab on final bar start and smooth decay to end
    stab_s = final_bar * bar_s if cut == "30s" else (duration_s - 2.5)
    stab_start = int(stab_s * SAMPLE_RATE)
    stab_freqs = [110.0, 220.0, 261.63, 329.63, 440.0]  # Am chord
    stab_len = n - stab_start
    for j in range(stab_len):
        t = j / SAMPLE_RATE
        env = math.exp(-t * 2.4) * min(1.0, t / 0.006)
        fade_out = 1.0 if j < stab_len - int(0.15 * SAMPLE_RATE) else max(0.0, (stab_len - j) / (0.15 * SAMPLE_RATE))
        sig = sum(math.sin(TWO_PI * f * t) for f in stab_freqs) / len(stab_freqs)
        val = 0.45 * env * fade_out * sig
        add_lr(stab_start + j, val, val)

    return left, right


def mix_with_sfx(
    music_l: list[float],
    music_r: list[float],
    sfx_bank: dict[str, list[float]],
    sfx_events: list[dict],
    fps: int,
) -> tuple[list[float], list[float]]:
    n = len(music_l)
    duck = [1.0] * n

    # Gentle sidechain ducking envelope under SFX hits
    for ev in sfx_events:
        start = int(round((ev["frame"] / fps) * SAMPLE_RATE))
        sfx = sfx_bank[ev["name"]]
        gain = ev.get("gain", 0.8)
        for j in range(len(sfx)):
            idx = start + j
            if 0 <= idx < n:
                duck_amt = 1.0 - 0.32 * gain * math.exp(-j / (0.12 * SAMPLE_RATE))
                if duck_amt < duck[idx]:
                    duck[idx] = duck_amt

    out_l = [music_l[i] * duck[i] for i in range(n)]
    out_r = [music_r[i] * duck[i] for i in range(n)]

    for ev in sfx_events:
        start = int(round((ev["frame"] / fps) * SAMPLE_RATE))
        sfx = sfx_bank[ev["name"]]
        gain = ev.get("gain", 0.8)
        for j, sv in enumerate(sfx):
            idx = start + j
            if 0 <= idx < n:
                out_l[idx] += sv * gain * 0.75
                out_r[idx] += sv * gain * 0.75

    # Soft limiter to keep pre-normalized raw WAV clean
    for i in range(n):
        out_l[i] = math.tanh(out_l[i])
        out_r[i] = math.tanh(out_r[i])

    return out_l, out_r


def main() -> None:
    here = os.path.dirname(os.path.abspath(__file__))
    source_root = os.path.dirname(here)
    deliverables_root = os.path.dirname(source_root)

    with open(os.path.join(source_root, "src", "timeline.json"), "r", encoding="utf-8") as f:
        timeline = json.load(f)

    fps = timeline["fps"]
    stems_dir = os.path.join(deliverables_root, "audio_stems")
    sfx_dir = os.path.join(stems_dir, "sfx")
    os.makedirs(sfx_dir, exist_ok=True)

    sfx_bank = {
        "tick": synth_tick(),
        "pop": synth_pop(),
        "streak_up": synth_streak_up(),
        "chime": synth_chime(),
        "impact": synth_impact(),
        "shutter": synth_shutter(),
        "whoosh": synth_whoosh(),
        "riser": synth_riser(),
    }
    for name, samples in sfx_bank.items():
        write_wav_24bit(os.path.join(sfx_dir, f"{name}.wav"), samples)

    for cut_name in ("30s", "15s"):
        cut_cfg = timeline["cuts"][cut_name]
        dur_s = cut_cfg["durationFrames"] / fps
        ml, mr = generate_music(dur_s, cut_name)
        write_wav_24bit(os.path.join(stems_dir, f"music_{cut_name}.wav"), ml, mr)
        mix_l, mix_r = mix_with_sfx(ml, mr, sfx_bank, cut_cfg["sfx"], fps)
        write_wav_24bit(os.path.join(source_root, "public", f"raw_mix_{cut_name}.wav"), mix_l, mix_r)

    print("Audio stems and raw mixes generated.")


if __name__ == "__main__":
    main()
