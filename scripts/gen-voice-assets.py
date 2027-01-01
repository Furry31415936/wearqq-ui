# -*- coding: utf-8 -*-
"""生成「插入语音文件」演示用原创 WAV（8kHz / 单声道 / 16-bit PCM）并打印 Kotlin 元数据。

用法: python scripts/gen-voice-assets.py <assets 目录> [--kotlin]
输出: <assets>/audio/memo_3s.wav、memo_6s.wav、memo_10s.wav（合成语音节奏包络，非真实人声）。
"""
import os
import sys
import math
import random
import struct
import wave

RATE = 8000

# (id, 标题, 秒数, 文件名)
SPECS = [
    ("a1", "晨间备忘", 3, "memo_3s.wav"),
    ("a2", "会议纪要", 6, "memo_6s.wav"),
    ("a3", "灵感记录", 10, "memo_10s.wav"),
]


def synth(seed, seconds):
    rnd = random.Random(seed)
    n = int(seconds * RATE)
    out = []
    t = 0.0
    while len(out) < n:
        # 音节：基频 + 谐波 + 包络；音节间留极短气口
        syl_len = rnd.uniform(0.14, 0.26)
        gap = rnd.uniform(0.03, 0.10)
        base = rnd.uniform(150.0, 320.0)
        amp = rnd.uniform(0.35, 0.95)
        vib = rnd.uniform(0.0, 6.0)
        f2 = base * rnd.uniform(2.0, 3.2)
        f3 = base * rnd.uniform(4.0, 5.5)
        sn = int(syl_len * RATE)
        for i in range(sn):
            if len(out) >= n:
                break
            x = i / float(sn)
            env = math.sin(math.pi * x) ** 0.7
            tt = t + i / float(RATE)
            s = 0.55 * math.sin(2 * math.pi * base * tt + vib * math.sin(2 * math.pi * 5.0 * tt))
            s += 0.28 * math.sin(2 * math.pi * f2 * tt)
            s += 0.14 * math.sin(2 * math.pi * f3 * tt)
            s += 0.05 * rnd.uniform(-1.0, 1.0)
            out.append(max(-1.0, min(1.0, s * env * amp)))
        t += syl_len
        gn = int(gap * RATE)
        for _ in range(gn):
            if len(out) >= n:
                break
            out.append(rnd.uniform(-0.004, 0.004))
            t += 1.0 / RATE
    return out[:n]


def wave17(samples):
    """把整段音频分成 17 段，取每段峰值归一化到 0..1，用于 17 根波形展示。"""
    n = len(samples)
    bars = []
    for i in range(17):
        a = i * n // 17
        b = max(a + 1, (i + 1) * n // 17)
        peak = max(abs(v) for v in samples[a:b])
        bars.append(round(min(1.0, max(0.12, peak)), 2))
    m = max(bars)
    if m > 0:
        bars = [round(min(1.0, 0.2 + 0.8 * (b / m)), 2) for b in bars]
    return bars


def main():
    dest = sys.argv[1] if len(sys.argv) > 1 and not sys.argv[1].startswith("--") else "."
    adir = os.path.join(dest, "audio")
    os.makedirs(adir, exist_ok=True)
    kotlin = []
    for idx, (sid, title, seconds, fname) in enumerate(SPECS):
        samples = synth(1000 + idx * 37 + seconds, seconds)
        pcm = struct.pack("<" + "h" * len(samples), *[int(round(v * 32767)) for v in samples])
        path = os.path.join(adir, fname)
        with wave.open(path, "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(RATE)
            w.writeframes(pcm)
        size = os.path.getsize(path)
        bars = wave17(samples)
        bars_kt = ", ".join("%.2ff" % b for b in bars)
        kotlin.append(
            '    WqAudioSample("%s", "%s", "audio/%s", %d, %d, listOf(%s)),'
            % (sid, title, fname, seconds * 1000, size, bars_kt)
        )
        print("%s -> %s (%d bytes, %ds)" % (fname, path, size, seconds))
    if "--kotlin" in sys.argv or True:
        print("--- Kotlin WqAudioSample ---")
        for line in kotlin:
            print(line)


if __name__ == "__main__":
    main()
