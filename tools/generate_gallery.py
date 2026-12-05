#!/usr/bin/env python3
"""Original NAMMA HUB gallery artwork (1080x1350), bundled in assets/gallery."""
import math
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(BASE, "app", "src", "main", "assets", "gallery")
os.makedirs(OUT, exist_ok=True)

TAMIL = "/system/fonts/NotoSansTamil-VF.ttf"
TAMIL_BOLD = "/system/fonts/NotoSansTamil-VF.ttf"
LATIN = "/system/fonts/RobotoStatic-Regular.ttf"

PALETTES = [
    ((15, 23, 42), (30, 58, 138), (34, 211, 238)),
    ((28, 25, 23), (120, 53, 15), (251, 191, 36)),
    ((15, 23, 42), (76, 29, 149), (167, 139, 250)),
    ((6, 78, 59), (16, 185, 129), (167, 243, 208)),
    ((76, 5, 25), (190, 24, 93), (251, 113, 133)),
    ((8, 47, 73), (2, 132, 199), (125, 211, 252)),
    ((30, 41, 59), (71, 85, 105), (226, 232, 240)),
    ((17, 24, 39), (67, 56, 202), (129, 140, 248)),
]

CARDS = [
    ("BEGIN TODAY", "இன்றே தொடங்கு", "Small steps, big change.", "சிறு அடிகள், பெரிய மாற்றம்."),
    ("READ AND RISE", "படித்து உயர்", "Knowledge is your strength.", "அறிவே உங்கள் பலம்."),
    ("SAVE SMART", "புத்திசாலியாக சேமி", "A little every day.", "ஒவ்வொரு நாளும் சிறிது."),
    ("STAY HEALTHY", "ஆரோக்கியமாக இரு", "Move, eat well, sleep well.", "நட, நன்றாக உண், நன்றாக உறங்கு."),
    ("OUR LANGUAGE", "நம் மொழி", "Tamil is our pride.", "தமிழ் நம் பெருமை."),
    ("PLAN YOUR DAY", "உங்கள் நாளை திட்டமிடு", "A clear plan brings calm.", "தெளிவான திட்டம் அமைதி தரும்."),
    ("BE KIND", "கருணையாக இரு", "Kindness costs nothing.", "கருணைக்கு விலை இல்லை."),
    ("DREAM BIG", "பெரிய கனவு காண்", "Work steadily towards it.", "அதை நோக்கி தொடர்ந்து உழை."),
]


def font(path, size):
    f = ImageFont.truetype(path, size)
    try:
        f.set_variation_by_axes([700])
    except Exception:
        pass
    return f


def wrap(draw, text, f, max_width):
    words = text.split()
    lines, line = [], ""
    for w in words:
        test = (line + " " + w).strip()
        if draw.textlength(test, font=f) <= max_width:
            line = test
        else:
            if line:
                lines.append(line)
            line = w
    if line:
        lines.append(line)
    return lines


for i, (english, tamil, sub_en, sub_ta) in enumerate(CARDS):
    w, h = 1080, 1350
    c0, c1, accent = PALETTES[i]
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        for x in range(0, w, 2):
            t = (x + y * 0.7) / (w + h * 0.7)
            r = int(c0[0] + (c1[0] - c0[0]) * t)
            g = int(c0[1] + (c1[1] - c0[1]) * t)
            b = int(c0[2] + (c1[2] - c0[2]) * t)
            px[x, y] = (r, g, b)
            if x + 1 < w:
                px[x + 1, y] = (r, g, b)
    layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    # soft blobs
    d.ellipse([-220, -180, 520, 560], fill=accent + (38,))
    d.ellipse([w - 430, h - 520, w + 220, h + 150], fill=accent + (34,))
    d.ellipse([w - 250, 120, w + 100, 470], outline=(255, 255, 255, 40), width=3)
    layer = layer.filter(ImageFilter.GaussianBlur(2))
    img = Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB")
    d = ImageDraw.Draw(img, "RGBA")
    # top brand row
    d.ellipse([72, 74, 108, 110], fill=(255, 255, 255, 230))
    d.ellipse([84, 86, 96, 98], fill=accent + (255,))
    d.text((126, 78), "NAMMA HUB", font=font(LATIN, 34), fill=(255, 255, 255, 235))
    # accent rule
    d.rounded_rectangle([76, 360, 260, 374], radius=7, fill=accent + (255,))
    # English heading
    f_en = font(LATIN, 96)
    y = 430
    for line in wrap(d, english, f_en, w - 152):
        d.text((76, y), line, font=f_en, fill=(255, 255, 255, 255))
        y += 118
    # Tamil heading
    f_ta = font(TAMIL, 76)
    y += 30
    for line in wrap(d, tamil, f_ta, w - 152):
        d.text((76, y), line, font=f_ta, fill=(255, 255, 255, 235))
        y += 104
    # subtitles near bottom
    f_sub = font(LATIN, 40)
    f_ta_sub = font(TAMIL, 38)
    d.text((76, h - 300), sub_en, font=f_sub, fill=(255, 255, 255, 220))
    d.text((76, h - 240), sub_ta, font=f_ta_sub, fill=accent + (255,))
    d.line([76, h - 160, w - 76, h - 160], fill=(255, 255, 255, 70), width=2)
    d.text((76, h - 130), "EVERYTHING YOU NEED IN ONE APP", font=font(LATIN, 24), fill=(255, 255, 255, 170))
    img.save(os.path.join(OUT, f"g{i+1:02d}.png"), optimize=True)

print("generated", len(CARDS), "gallery images in", OUT)
