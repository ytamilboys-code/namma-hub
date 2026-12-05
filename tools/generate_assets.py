#!/usr/bin/env python3
"""Generates NAMMA HUB launcher and store graphics. Original artwork, no external assets."""
import math
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(BASE, "app", "src", "main", "res")
ASSETS = os.path.join(BASE, "play", "assets")
BLUE = (30, 58, 138)
PURPLE = (76, 29, 149)
CYAN = (34, 211, 238)


def gradient(size):
    w, h = size
    img = Image.new("RGB", size)
    px = img.load()
    for y in range(h):
        for x in range(w):
            t = (x + y) / max(1, w + h - 2)
            r = int(BLUE[0] + (PURPLE[0] - BLUE[0]) * t)
            g = int(BLUE[1] + (PURPLE[1] - BLUE[1]) * t)
            b = int(BLUE[2] + (PURPLE[2] - BLUE[2]) * t)
            px[x, y] = (r, g, b)
    return img


def hub(size, cx=None, cy=None, scale=1.0, fg=(255, 255, 255), accent=CYAN):
    img = gradient(size)
    w, h = size
    cx = w / 2 if cx is None else cx
    cy = h / 2 if cy is None else cy
    unit = min(w, h) * scale
    # soft glow
    glow = Image.new("RGBA", size, (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse([cx - unit * .426, cy - unit * .426, cx + unit * .426, cy + unit * .426], fill=accent + (38,))
    img = Image.alpha_composite(img.convert("RGBA"), glow.filter(ImageFilter.GaussianBlur(unit * .06))).convert("RGB")
    d = ImageDraw.Draw(img)
    # cyan orbit ring
    ring_r = unit * .389
    d.ellipse([cx - ring_r, cy - ring_r, cx + ring_r, cy + ring_r], outline=accent + (255,), width=max(1, int(unit * .023)))
    # white spokes + nodes
    spoke_w = max(1, int(unit * .023))
    for i in range(6):
        a = math.radians(90 - i * 60)
        x = cx + math.cos(a) * unit * .316
        y = cy + math.sin(a) * unit * .316
        d.line([(cx, cy), (x, y)], fill=fg + (255,), width=spoke_w)
        r = unit * .06
        d.ellipse([x - r, y - r, x + r, y + r], fill=fg + (255,))
    # cyan core with white hub dot
    r = unit * .102
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=accent + (255,))
    r = unit * .042
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=fg + (255,))
    return img


def rounded(img, radius_ratio=0.22):
    size = img.size
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size[0] - 1, size[1] - 1],
                                          radius=int(min(size) * radius_ratio), fill=255)
    out = Image.new("RGBA", size, (0, 0, 0, 0))
    out.paste(img, (0, 0), mask)
    return out


def circle(img):
    size = img.size
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).ellipse([0, 0, size[0] - 1, size[1] - 1], fill=255)
    out = Image.new("RGBA", size, (0, 0, 0, 0))
    out.paste(img, (0, 0), mask)
    return out


def save_icons():
    for density, px in [("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)]:
        folder = os.path.join(RES, "mipmap-" + density)
        os.makedirs(folder, exist_ok=True)
        rounded(hub((px, px), scale=.92), .22).save(os.path.join(folder, "ic_launcher.png"))
        circle(hub((px, px), scale=.92)).save(os.path.join(folder, "ic_launcher_round.png"))
    for folder in [os.path.join(RES, "mipmap-anydpi-v26")]:
        os.makedirs(folder, exist_ok=True)
        for name in ["ic_launcher.xml", "ic_launcher_round.xml"]:
            with open(os.path.join(folder, name), "w") as f:
                f.write('''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
''')
    os.makedirs(os.path.join(RES, "mipmap-anydpi"), exist_ok=True)


def save_store():
    os.makedirs(ASSETS, exist_ok=True)
    # Play icon 512x512 (full square, Play masks it)
    hub((512, 512), scale=.86).save(os.path.join(ASSETS, "app-icon-512.png"))
    # Feature graphic 1024x500
    img = gradient((1024, 500)).convert("RGBA")
    d = ImageDraw.Draw(img, "RGBA")
    logo = hub((500, 500), scale=.9).convert("RGBA")
    logo = rounded(logo, .18)
    img.alpha_composite(logo, (60, 0))
    try:
        font_big = ImageFont.truetype("/system/fonts/Roboto-Bold.ttf", 82)
        font_mid = ImageFont.truetype("/system/fonts/Roboto-Regular.ttf", 36)
        font_small = ImageFont.truetype("/system/fonts/Roboto-Medium.ttf", 26)
    except Exception:
        font_big = font_mid = font_small = ImageFont.load_default()
    d.text((590, 150), "NAMMA HUB", font=font_big, fill=(255, 255, 255, 255))
    d.rounded_rectangle([594, 255, 900, 302], radius=23, fill=CYAN + (255,))
    d.text((614, 264), "TAMIL + ENGLISH", font=font_small, fill=(15, 23, 42, 255))
    d.text((594, 330), "Everything You Need", font=font_mid, fill=(226, 232, 240, 255))
    d.text((594, 372), "in One App.", font=font_mid, fill=(226, 232, 240, 255))
    img.convert("RGB").save(os.path.join(ASSETS, "feature-graphic-1024x500.png"))
    # Simple logo art
    hub((1024, 1024), scale=.8).save(os.path.join(ASSETS, "logo-1024.png"))


if __name__ == "__main__":
    save_icons()
    save_store()
    print("generated launcher icons + store graphics")
