#!/usr/bin/env python3
"""Génère les MP3 de test du spike (nécessite lame).

f_v23.mp3      : tags ID3v2 écrits par lame (accents, pochette PNG)
f_notag.mp3    : aucun tag
f_v1only.mp3   : tag ID3v1 seul
f_vbr.mp3      : VBR avec en-tête Xing/LAME (gapless), tag ID3v2
"""
import math, os, struct, subprocess, sys, wave, zlib

out = sys.argv[1] if len(sys.argv) > 1 else "fixtures"
os.makedirs(out, exist_ok=True)

# 20 s de sinus stéréo 44,1 kHz
wav = os.path.join(out, "src.wav")
with wave.open(wav, "wb") as w:
    w.setnchannels(2); w.setsampwidth(2); w.setframerate(44100)
    frames = bytearray()
    for i in range(44100 * 20):
        v = int(8000 * math.sin(2 * math.pi * 440 * i / 44100))
        frames += struct.pack("<hh", v, v)
    w.writeframes(bytes(frames))

# Pochette PNG 300x300 unie (écrite à la main, sans PIL)
def png(path, size=300, rgb=(61, 90, 128)):
    raw = b"".join(b"\x00" + bytes(rgb) * size for _ in range(size))
    def chunk(t, d):
        c = struct.pack(">I", len(d)) + t + d
        return c + struct.pack(">I", zlib.crc32(t + d) & 0xFFFFFFFF)
    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 2, 0, 0, 0))
    data += chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    open(path, "wb").write(data)

cover = os.path.join(out, "cover.png")
png(cover)

def lame(args, name):
    subprocess.run(["lame", "--quiet", *args, wav, os.path.join(out, name)], check=True)

tags = ["--tt", "Marées lentes", "--ta", "Lune Basse", "--tl", "Horizons",
        "--ty", "2023", "--tn", "2/10", "--tg", "Électro"]
lame(["-b", "320", "--id3v2-only", *tags, "--ti", cover], "f_v23.mp3")
lame(["-b", "192"], "f_notag.mp3")
lame(["-b", "192", "--id3v1-only", "--tt", "Titre v1", "--ta", "Artiste v1"], "f_v1only.mp3")
lame(["-V", "2", "--id3v2-only", *tags], "f_vbr.mp3")
os.remove(wav)
print("ok", sorted(os.listdir(out)))
