# -*- coding: utf-8 -*-
"""生成 WearQQ UI 演示用原创素材（几何抽象头像 + 示例图片）。全部为本项目自绘。"""
import os, sys, math, random
from PIL import Image, ImageDraw, ImageFilter

def lerp(c1, c2, t):
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))

def gradient(w, h, c1, c2, vertical=True):
    im = Image.new("RGB", (w, h), c1)
    px = im.load()
    for y in range(h):
        t = y / (h - 1) if h > 1 else 0
        col = lerp(c1, c2, t)
        for x in range(w):
            px[x, y] = col if vertical else lerp(c1, c2, x / (w - 1))
    return im

def avatar(path, c1, c2, shapes):
    s = 128
    im = gradient(s, s, c1, c2)
    d = ImageDraw.Draw(im, "RGBA")
    rnd = random.Random(hash(path) & 0xFFFF)
    for kind in shapes:
        if kind == "circles":
            for _ in range(7):
                r = rnd.randint(8, 34)
                x = rnd.randint(-10, s); y = rnd.randint(-10, s)
                d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, rnd.randint(26, 70)))
        elif kind == "petals":
            for i in range(6):
                a = i * math.pi / 3
                cx = s // 2 + int(26 * math.cos(a)); cy = s // 2 + int(26 * math.sin(a))
                r = 18
                d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(255, 255, 255, 80))
            d.ellipse([s//2-13, s//2-13, s//2+13, s//2+13], fill=(255, 236, 179, 200))
        elif kind == "grid":
            for i in range(5):
                d.rectangle([14 + i*22, 14, 26 + i*22, 114], fill=(255, 255, 255, 34))
            for j in range(4):
                d.rectangle([14, 18 + j*26, 114, 30 + j*26], fill=(255, 255, 255, 22))
        elif kind == "rings":
            for r in (18, 32, 46):
                d.ellipse([s//2-r, s//2-r, s//2+r, s//2+r], outline=(255, 255, 255, 90), width=5)
        elif kind == "star":
            pts = []
            for i in range(10):
                a = -math.pi/2 + i * math.pi / 5
                r = 40 if i % 2 == 0 else 17
                pts.append((s//2 + r * math.cos(a), s//2 + r * math.sin(a)))
            d.polygon(pts, fill=(255, 255, 255, 90))
        elif kind == "brackets":
            d.arc([16, 24, 76, 104], 90, 270, fill=(255, 255, 255, 120), width=7)
            d.arc([52, 24, 112, 104], -90, 90, fill=(255, 255, 255, 120), width=7)
            d.line([52, 64, 76, 64], fill=(255, 255, 255, 120), width=7)
        elif kind == "lens":
            d.ellipse([32, 36, 96, 100], outline=(255, 255, 255, 150), width=6)
            d.ellipse([48, 52, 80, 84], fill=(255, 255, 255, 100))
            d.rectangle([44, 26, 84, 38], fill=(255, 255, 255, 140))
        elif kind == "dots":
            for i in range(4):
                for j in range(4):
                    d.ellipse([20 + i*24, 20 + j*24, 34 + i*24, 34 + j*24], fill=(255, 255, 255, 60))
        elif kind == "leaf":
            for k in (-1, 1):
                d.pieslice([s//2 - 40, s//2 - 40 + k*12, s//2 + 4, s//2 + 4 + k*12], 0, 180, fill=(255, 255, 255, 84))
            d.line([s//2, 34, s//2, 100], fill=(255, 255, 255, 120), width=4)
        elif kind == "camera":
            d.rounded_rectangle([26, 44, 102, 94], radius=10, fill=(255, 255, 255, 70))
            d.ellipse([50, 48, 82, 80], fill=(255, 255, 255, 110))
    im.save(path, "PNG", optimize=True)

def photo(path, kind):
    w, h = 480, 360
    d = None
    if kind == "cover":
        im = gradient(w, h, (32, 48, 84), (122, 92, 150), vertical=False)
        d = ImageDraw.Draw(im, "RGBA")
        for i, (x, r, a) in enumerate([(110, 110, 70), (330, 150, 50), (430, 70, 90)]):
            d.ellipse([x - r, 190 - r, x + r, 190 + r], fill=(255, 255, 255, a))
        d.rectangle([40, 300, 440, 316], fill=(255, 255, 255, 90))
        d.rectangle([40, 46, 210, 66], fill=(255, 255, 255, 120))
    elif kind == "river":
        im = gradient(w, h, (24, 44, 78), (215, 150, 110))
        d = ImageDraw.Draw(im, "RGBA")
        d.ellipse([200, 150, 280, 230], fill=(255, 220, 150, 230))
        for i in range(10):
            y = 240 + i * 11
            d.rectangle([60 + (i * 37) % 120, y, 420 - (i * 23) % 90, y + 5], fill=(255, 200, 150, 70 + i * 6))
        d.polygon([(0, 360), (120, 250), (240, 320), (360, 240), (480, 330), (480, 360)], fill=(18, 30, 52, 220))
    elif kind == "sunset":
        im = gradient(w, h, (255, 140, 70), (90, 40, 100))
        d = ImageDraw.Draw(im, "RGBA")
        d.ellipse([170, 110, 310, 250], fill=(255, 225, 140, 230))
        for i, (x, y, r) in enumerate([(90, 100, 44), (390, 140, 58), (250, 70, 30)]):
            d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, 60))
        for i in range(8):
            d.rectangle([0, 280 + i * 10, 480, 284 + i * 10], fill=(255, 190, 140, 30))
    else:  # podcast
        im = gradient(w, h, (20, 22, 34), (60, 40, 92))
        d = ImageDraw.Draw(im, "RGBA")
        d.ellipse([190, 60, 290, 170], fill=(255, 255, 255, 60))
        d.rounded_rectangle([216, 110, 264, 214], radius=24, fill=(255, 255, 255, 150))
        d.arc([176, 150, 304, 268], 20, 160, fill=(255, 255, 255, 170), width=10)
        d.line([240, 252, 240, 300], fill=(255, 255, 255, 170), width=10)
        d.line([196, 300, 284, 300], fill=(255, 255, 255, 170), width=10)
        for i in range(5):
            r = 14 + i * 5
            d.ellipse([240 - r, 150 - r, 240 + r, 150 + r], outline=(255, 255, 255, 26), width=3)
    im.save(path, "JPEG", quality=86, optimize=True)

def main(dest):
    adir = os.path.join(dest, "avatars"); pdir = os.path.join(dest, "photos")
    os.makedirs(adir, exist_ok=True); os.makedirs(pdir, exist_ok=True)
    specs = {
        "lin":   ((255, 190, 210), (233, 120, 160), ["petals"]),
        "chen":  ((120, 170, 235), (48, 86, 160), ["grid", "circles"]),
        "zhou":  ((150, 220, 170), (50, 140, 110), ["dots"]),
        "su":    ((200, 170, 240), (110, 70, 170), ["star"]),
        "gu":    ((255, 210, 150), (220, 130, 60), ["rings"]),
        "me":    ((150, 225, 220), (30, 140, 150), ["leaf"]),
        "mom":   ((255, 230, 160), (230, 160, 90), ["petals", "rings"]),
        "group_dev":     ((140, 160, 250), (60, 70, 160), ["brackets"]),
        "group_product": ((130, 210, 200), (40, 120, 130), ["grid"]),
        "group_photo":   ((90, 90, 110), (30, 30, 40), ["camera"]),
    }
    for name, (c1, c2, shapes) in specs.items():
        avatar(os.path.join(adir, name + ".png"), c1, c2, shapes)
    for name in ("cover", "river", "sunset", "podcast"):
        photo(os.path.join(pdir, name + ".jpg"), name)
    print("assets written to", dest, "avatars:", len(specs), "photos: 4")

if __name__ == "__main__":
    dest = sys.argv[1] if len(sys.argv) > 1 else "."
    main(dest)
