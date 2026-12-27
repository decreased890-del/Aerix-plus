#!/usr/bin/env python3
"""
Aerix Launcher plus — stock ZalithLauncher 2 screens, re-drawn in the dashboard's glass style.

Every image is a 1080x2400 mockup of one upstream (still stock-looking) screen, rendered with the
exact palette, glass panels, typography scale and chrome used by `AerixDashboard` / `AerixFrame`:

  * backdrop      -> AerixBackdrop: vertical background .. backgroundAlt + soft wallpaper blobs
  * panels        -> GlassPanel: white 0.18 -> 0.07 vertical gradient, 1px white 0.40 -> 0.06 border
  * chrome        -> AerixTopBar (back chip + title), AerixRail (5 round slots), Play capsule
  * type          -> Inter (400/500/600/700), the same 9..16sp ramp used in the overlay

Run:  python3 generate_aerix_screens.py
"""

import math
import os

from PIL import Image, ImageDraw, ImageFilter, ImageFont

W, H = 1080, 2400
OUT = os.path.dirname(os.path.abspath(__file__))
FONT = "/tmp/fonts/InterVariable.ttf"
if not os.path.exists(FONT):
    FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"

# ---------------------------------------------------------------- palette (AerixTheme.kt, "violet")
BG = (0x18, 0x0F, 0x2C)
BG_ALT = (0x26, 0x17, 0x47)
PRIMARY = (0x8B, 0x5C, 0xFF)
PRIMARY_ALT = (0xB7, 0x85, 0xFF)
TEXT = (0xF4, 0xEF, 0xFF)
MUTED = (0xBF, 0xB2, 0xDE)
GREEN = (0x4A, 0xD9, 0x9A)
AMBER = (0xFF, 0xC2, 0x6B)
RED = (0xFF, 0x6B, 0x81)
BLUE = (0x6E, 0xA8, 0xFF)

_font_cache = {}


def font(size, weight=400):
    key = (size, weight)
    if key in _font_cache:
        return _font_cache[key]
    f = ImageFont.truetype(FONT, size)
    try:
        f.set_variation_by_axes([weight])
    except Exception:
        pass
    _font_cache[key] = f
    return f


def rgba(color, alpha):
    return (color[0], color[1], color[2], max(0, min(255, int(round(alpha * 255)))))


def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def text(draw, xy, s, size=30, weight=400, color=TEXT, anchor="la", spacing=1.0):
    draw.text(xy, s, font=font(size, weight), fill=color + (255,) if len(color) == 3 else color,
              anchor=anchor, spacing=int(size * 0.35 * spacing))


def text_w(s, size=30, weight=400):
    return font(size, weight).getlength(s)


# ---------------------------------------------------------------- primitives
def vgrad(size, top, bottom, alpha=(255, 255)):
    """Vertical gradient image with rounded-rect *mask* applied by the caller."""
    w, h = size
    strip = Image.new("RGBA", (1, h))
    px = strip.load()
    for y in range(h):
        t = y / max(1, h - 1)
        c = mix(top, bottom, t)
        a = alpha[0] + (alpha[1] - alpha[0]) * t
        px[0, y] = rgba(c, a / 255)
    return strip.resize((w, h), Image.BILINEAR)


def rrect_mask(size, radius):
    m = Image.new("L", size, 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, size[0] - 1, size[1] - 1], radius=radius, fill=255)
    return m


def shadow(base, box, radius, spread=26, alpha=110):
    layer = Image.new("RGBA", base.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.rounded_rectangle(
        [box[0] - spread * 0.2, box[1] + spread * 0.8, box[2] + spread * 0.2, box[3] + spread * 1.1],
        radius=radius, fill=(0, 0, 0, alpha)
    )
    base.alpha_composite(layer.filter(ImageFilter.GaussianBlur(spread)))


def glass(base, box, radius=84, strong=False, tint=None):
    """GlassPanel: gradient -> 0.18/0.26 to 0.07/0.13, 1px 0.40 -> 0.06 border, soft shadow."""
    x0, y0, x1, y1 = [int(v) for v in box]
    size = (x1 - x0, y1 - y0)
    shadow(base, box, radius)
    fill = vgrad(size, (255, 255, 255), (255, 255, 255),
                 alpha=(255 * (0.26 if strong else 0.18), 255 * (0.13 if strong else 0.07)))
    if tint is not None:
        layer = Image.new("RGBA", size, (0, 0, 0, 0))
        ImageDraw.Draw(layer).rounded_rectangle([0, 0, size[0] - 1, size[1] - 1], radius=radius,
                                                fill=rgba(tint, 0.5))
        fill = Image.alpha_composite(fill, layer)
    fill.putalpha(rrect_mask(size, radius))
    base.alpha_composite(fill, (x0, y0))

    border = Image.new("RGBA", size, (0, 0, 0, 0))
    bd = ImageDraw.Draw(border)
    for i in range(2):
        a = int(255 * (0.36 - i * 0.16))
        bd.rounded_rectangle([i, i, size[0] - 1 - i, size[1] - 1 - i], radius=radius - i,
                             outline=(255, 255, 255, a), width=1)
    base.alpha_composite(border, (x0, y0))


def solid(base, box, radius, color, alpha=1.0):
    x0, y0, x1, y1 = [int(v) for v in box]
    layer = Image.new("RGBA", (x1 - x0, y1 - y0), (0, 0, 0, 0))
    ImageDraw.Draw(layer).rounded_rectangle([0, 0, x1 - x0 - 1, y1 - y0 - 1], radius=radius,
                                           fill=rgba(color, alpha))
    base.alpha_composite(layer, (x0, y0))


def grad_pill(base, box, radius, c0, c1, a0=1.0, a1=1.0):
    x0, y0, x1, y1 = [int(v) for v in box]
    size = (x1 - x0, y1 - y0)
    fill = vgrad(size, c0, c1, alpha=(255 * a0, 255 * a1))
    fill.putalpha(rrect_mask(size, radius))
    base.alpha_composite(fill, (x0, y0))


def divider(base, x0, x1, y, alpha=0.10):
    layer = Image.new("RGBA", (int(x1 - x0), 2), (255, 255, 255, int(255 * alpha)))
    base.alpha_composite(layer, (int(x0), int(y)))


# ---------------------------------------------------------------- icons (drawn, no font deps)
def _icon_canvas(size=64):
    size = int(size)
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)


def icon(base, name, cx, cy, size, color=TEXT, alpha=1.0, width=None):
    S = int(size * 4)
    img, d = _icon_canvas(S)
    w = max(2, int(width if width else S * 0.075))
    col = rgba(color, alpha)
    c = S / 2
    if name == "back":
        d.line([(c + S * 0.16, S * 0.2), (c - S * 0.16, c), (c + S * 0.16, S * 0.8)],
               fill=col, width=w, joint="curve")
    elif name == "chevron":
        d.line([(c - S * 0.09, S * 0.24), (c + S * 0.11, c), (c - S * 0.09, S * 0.76)],
               fill=col, width=w, joint="curve")
    elif name == "play":
        d.polygon([(c - S * 0.13, S * 0.2), (c + S * 0.24, c), (c - S * 0.13, S * 0.8)], fill=col)
    elif name == "home":
        d.line([(c - S * 0.26, c - S * 0.02), (c, S * 0.24), (c + S * 0.26, c - S * 0.02)],
               fill=col, width=w, joint="curve")
        d.line([(c - S * 0.19, c - S * 0.06), (c - S * 0.19, S * 0.76),
                (c + S * 0.19, S * 0.76), (c + S * 0.19, c - S * 0.06)], fill=col, width=w,
               joint="curve")
    elif name == "spark":
        for dx, dy, r in ((0, -0.26, 0.16), (0.24, 0.12, 0.13), (-0.24, 0.14, 0.11)):
            rr = S * r
            d.ellipse([c + S * dx - rr, c + S * dy - rr, c + S * dx + rr, c + S * dy + rr], fill=col)
    elif name == "grid":
        for gx in (-1, 1):
            for gy in (-1, 1):
                d.rounded_rectangle(
                    [c + gx * S * 0.25 - S * 0.16, c + gy * S * 0.25 - S * 0.16,
                     c + gx * S * 0.25 + S * 0.16, c + gy * S * 0.25 + S * 0.16],
                    radius=S * 0.06, fill=col)
    elif name == "shirt":
        d.polygon([(c - S * 0.12, S * 0.26), (c - S * 0.34, S * 0.36), (c - S * 0.24, S * 0.52),
                   (c - S * 0.12, S * 0.46), (c - S * 0.12, S * 0.78), (c + S * 0.12, S * 0.78),
                   (c + S * 0.12, S * 0.46), (c + S * 0.24, S * 0.52), (c + S * 0.34, S * 0.36),
                   (c + S * 0.12, S * 0.26)], fill=col)
    elif name == "tune":
        for i, (dx, dy, r) in enumerate(((-0.22, -0.02, 0.09), (0.0, -0.24, 0.09), (0.22, 0.02, 0.09))):
            pass
        d.line([(S * 0.16, c - S * 0.2), (S * 0.84, c - S * 0.2)], fill=col, width=w)
        d.line([(S * 0.16, c + S * 0.2), (S * 0.84, c + S * 0.2)], fill=col, width=w)
        d.ellipse([c - S * 0.28 - S * 0.1, c - S * 0.2 - S * 0.1, c - S * 0.28 + S * 0.1,
                   c - S * 0.2 + S * 0.1], fill=col)
        d.ellipse([c + S * 0.2 - S * 0.1, c + S * 0.2 - S * 0.1, c + S * 0.2 + S * 0.1,
                   c + S * 0.2 + S * 0.1], fill=col)
    elif name == "search":
        r = S * 0.24
        d.ellipse([c - r - S * 0.06, c - r - S * 0.06, c + r - S * 0.06, c + r - S * 0.06],
                  outline=col, width=w)
        d.line([(c + r * 0.7, c + r * 0.7), (c + S * 0.32, c + S * 0.32)], fill=col, width=w)
    elif name == "plus":
        d.line([(c - S * 0.22, c), (c + S * 0.22, c)], fill=col, width=w)
        d.line([(c, c - S * 0.22), (c, c + S * 0.22)], fill=col, width=w)
    elif name == "dots":
        for dy in (-0.2, 0.0, 0.2):
            r = S * 0.055
            d.ellipse([c - r, c + S * dy - r, c + r, c + S * dy + r], fill=col)
    elif name == "folder":
        d.polygon([(S * 0.14, S * 0.28), (S * 0.44, S * 0.28), (S * 0.52, S * 0.38),
                   (S * 0.86, S * 0.38), (S * 0.86, S * 0.78), (S * 0.14, S * 0.78)], fill=col)
    elif name == "file":
        d.rounded_rectangle([S * 0.24, S * 0.14, S * 0.76, S * 0.86], radius=S * 0.06, fill=col)
    elif name == "arrowdown":
        d.line([(c, S * 0.18), (c, S * 0.68)], fill=col, width=w)
        d.line([(c - S * 0.18, S * 0.52), (c, S * 0.72), (c + S * 0.18, S * 0.52)], fill=col, width=w,
               joint="curve")
    elif name == "check":
        d.line([(S * 0.2, c), (S * 0.42, S * 0.72), (S * 0.82, S * 0.28)], fill=col, width=w,
               joint="curve")
    elif name == "copy":
        d.rounded_rectangle([S * 0.18, S * 0.18, S * 0.62, S * 0.62], radius=S * 0.08, outline=col,
                            width=w)
        d.rounded_rectangle([S * 0.38, S * 0.38, S * 0.82, S * 0.82], radius=S * 0.08, outline=col,
                            width=w)
    elif name == "trash":
        d.rounded_rectangle([S * 0.26, S * 0.3, S * 0.74, S * 0.84], radius=S * 0.08, outline=col,
                            width=w)
        d.line([(S * 0.18, S * 0.26), (S * 0.82, S * 0.26)], fill=col, width=w)
        d.line([(S * 0.42, S * 0.16), (S * 0.58, S * 0.16)], fill=col, width=w)
    img = img.resize((int(size), int(size)), Image.LANCZOS)
    base.alpha_composite(img, (int(cx - size / 2), int(cy - size / 2)))


# ---------------------------------------------------------------- backdrop
def backdrop(seed=0):
    """AerixBackdrop: theme gradient + a soft, out-of-focus wallpaper so the glass has something
    bright behind it (the real shell blurs whatever wallpaper is applied)."""
    img = Image.new("RGBA", (W, H), rgba(BG, 1))
    img.alpha_composite(vgrad((W, H), BG, BG_ALT))

    blobs = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(blobs)
    specs = [
        (0.20, 0.16, 0.78, PRIMARY, 0.55),
        (0.86, 0.30, 0.62, (0x2F, 0x7B, 0xD9), 0.42),
        (0.50, 0.62, 0.95, PRIMARY_ALT, 0.30),
        (0.12, 0.86, 0.70, (0xD9, 0x5C, 0x9B), 0.28),
        (0.92, 0.74, 0.55, (0x2F, 0xD3, 0xC0), 0.22),
    ]
    for bx, by, br, col, a in specs:
        r = W * br
        cx, cy = W * bx, H * by
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=rgba(col, a))
    blobs = blobs.filter(ImageFilter.GaussianBlur(120))
    img.alpha_composite(blobs)

    # subtle horizon bands: reads as an out-of-focus landscape rather than a flat gradient
    bands = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    bd = ImageDraw.Draw(bands)
    bd.rectangle([0, H * 0.58, W, H * 0.62], fill=rgba((0, 0, 0), 0.18))
    bands = bands.filter(ImageFilter.GaussianBlur(60))
    img.alpha_composite(bands)

    shade = Image.new("L", (1, H))
    sp = shade.load()
    for y in range(H):
        t = y / (H - 1)
        sp[0, y] = int(150 * (0.35 + 0.65 * abs(t - 0.45) * 2))
    img.alpha_composite(Image.new("RGBA", (W, H), (0, 0, 0, 255)).resize((W, H)).copy()
                        .putalpha if False else Image.merge(
        "RGBA", (Image.new("L", (W, H), 0), Image.new("L", (W, H), 0), Image.new("L", (W, H), 0),
                 shade.resize((W, H)))))
    return img


# ---------------------------------------------------------------- chrome
def status_bar(img):
    d = ImageDraw.Draw(img)
    text(d, (58, 46), "9:41", 34, 600, TEXT)
    # signal / wifi / battery
    x = W - 58
    d.rounded_rectangle([x - 74, 48, x, 78], radius=9, outline=rgba(TEXT, 0.85), width=3)
    d.rounded_rectangle([x - 70, 52, x - 26, 74], radius=6, fill=rgba(TEXT, 0.9))
    d.rounded_rectangle([x + 4, 56, x + 9, 70], radius=3, fill=rgba(TEXT, 0.6))
    for i in range(3):
        wx = W - 118 - i * 20
        d.line([(wx, 78), (wx, 60 - i * 0), ], fill=rgba(TEXT, 0.8), width=4)
    for i, h in enumerate((16, 26, 36)):
        wx = W - 196 + i * 16
        d.rounded_rectangle([wx, 78 - h, wx + 9, 78], radius=4, fill=rgba(TEXT, 0.85))


def top_bar(img, title, trailing=None, back=True):
    """AerixTopBar: glass chip (back arrow + title) left, capsules right."""
    y0, h = 128, 132
    chip_w = 96 + text_w(title, 46, 600) + (54 if back else 0)
    glass(img, (54, y0, 54 + chip_w, y0 + h), radius=h // 2, strong=True)
    x = 54 + 34
    if back:
        icon(img, "back", x + 22, y0 + h / 2, 46, TEXT, 0.9)
        x += 62
    text(ImageDraw.Draw(img), (x + 8, y0 + h / 2), title, 44, 600, TEXT, anchor="lm")

    if trailing:
        tx = W - 54
        for label, primary, icon_name in reversed(trailing):
            w = text_w(label, 36, 600) + (96 if icon_name else 68)
            if primary:
                grad_pill(img, (tx - w, y0 + 10, tx, y0 + h - 10), (h - 20) // 2, PRIMARY,
                          PRIMARY_ALT, 0.95, 0.85)
                tc = (255, 255, 255)
            else:
                glass(img, (tx - w, y0 + 10, tx, y0 + h - 10), (h - 20) // 2)
                tc = TEXT
            cx = tx - w / 2 + (14 if icon_name else 0)
            if icon_name:
                icon(img, icon_name, tx - w + 40, y0 + h / 2, 34, tc, 0.95)
            text(ImageDraw.Draw(img), (cx, y0 + h / 2), label, 36, 600, tc, anchor="mm")
            tx -= w + 16


def rail(img, active="home", play=True):
    """AerixRail (bottom-left glass pill) + the single Play capsule (bottom-right)."""
    y1 = H - 60
    slot, h = 116, 158
    order = ["home", "spark", "grid", "shirt", "tune"]
    rail_w = len(order) * slot + 32
    y0 = y1 - h
    glass(img, (54, y0, 54 + rail_w, y1), radius=h // 2, strong=False)
    for i, name in enumerate(order):
        cx = 54 + 16 + slot / 2 + i * slot
        if name == active:
            grad_pill(img, (cx - slot / 2 + 6, y0 + 12, cx + slot / 2 - 6, y1 - 12), slot // 2,
                      PRIMARY, PRIMARY_ALT, 0.62, 0.30)
            icon(img, name, cx, y0 + h / 2, 52, TEXT, 1.0)
        else:
            icon(img, name, cx, y0 + h / 2, 52, MUTED, 0.85)
    if play:
        pw, ph = 300, 132
        px1 = W - 54
        grad_pill(img, (px1 - pw, y1 - ph, px1, y1), ph // 2, PRIMARY, PRIMARY_ALT, 0.98, 0.86)
        glass(img, (px1 - pw, y1 - ph, px1, y1), ph // 2)  # border highlight on top
        icon(img, "play", px1 - pw + 62, y1 - ph / 2, 34, (255, 255, 255), 1.0)
        text(ImageDraw.Draw(img), (px1 - pw / 2 + 26, y1 - ph / 2), "Play", 46, 600,
             (255, 255, 255), anchor="mm")


SEED = 0


def screen(title, trailing=None, active="home", back=True, play=True, seed=None):
    img = backdrop(SEED if seed is None else seed)
    status_bar(img)
    top_bar(img, title, trailing, back)
    rail(img, active, play)
    return img


def section_label(img, y, label, x=66):
    text(ImageDraw.Draw(img), (x, y), label.upper(), 28, 600, MUTED)
    return y + 46


# ---------------------------------------------------------------- small components
def chip(img, x, y, label, active=False, h=76, pad=34, icon_name=None, color=None):
    w = text_w(label, 32, 600) + pad * 2 + (40 if icon_name else 0)
    if active:
        grad_pill(img, (x, y, x + w, y + h), h // 2, PRIMARY, PRIMARY_ALT, 0.72, 0.42)
    else:
        glass(img, (x, y, x + w, y + h), h // 2)
    cx = x + pad + (34 if icon_name else 0)
    if icon_name:
        icon(img, icon_name, x + pad + 10, y + h / 2, 32, TEXT if active else MUTED, 0.95)
    text(ImageDraw.Draw(img), (cx, y + h / 2), label, 32, 600,
         TEXT if active else MUTED, anchor="lm")
    return x + w


def switch(img, x, y, on=True, w=104, h=58):
    if on:
        grad_pill(img, (x, y, x + w, y + h), h // 2, PRIMARY, PRIMARY_ALT, 0.95, 0.8)
    else:
        solid(img, (x, y, x + w, y + h), h // 2, (255, 255, 255), 0.16)
    kx = x + w - h / 2 - 5 if on else x + h / 2 + 5
    d = ImageDraw.Draw(img)
    d.ellipse([kx - h / 2 + 5, y + 5, kx + h / 2 - 5, y + h - 5], fill=(255, 255, 255, 255))


def slider(img, x, y, w, frac=0.42, h=16):
    solid(img, (x, y, x + w, y + h), h // 2, (255, 255, 255), 0.18)
    grad_pill(img, (x, y, x + w * frac, y + h), h // 2, PRIMARY, PRIMARY_ALT, 1.0, 0.9)
    kx = x + w * frac
    ImageDraw.Draw(img).ellipse([kx - 20, y + h / 2 - 20, kx + 20, y + h / 2 + 20],
                                fill=(255, 255, 255, 255))


def icon_tile(img, x, y, size, glyph, tint=PRIMARY, alpha=0.42):
    solid(img, (x, y, x + size, y + size), int(size * 0.32), tint, alpha)
    icon(img, glyph, x + size / 2, y + size / 2, size * 0.52, (255, 255, 255), 0.95)


def row(img, y, title, subtitle=None, glyph="file", tint=PRIMARY, right_text=None,
        chevron=True, dot=None, mono=None):
    """A stock settings/list row, rebuilt as a glass row."""
    glass(img, (54, y, W - 54, y + 176), 44)
    icon_tile(img, 84, y + 36, 104, glyph, tint)
    tx = 216
    text(ImageDraw.Draw(img), (tx, y + (58 if subtitle else 88)), title, 38, 600, TEXT, anchor="lm")
    if subtitle:
        text(ImageDraw.Draw(img), (tx, y + 116), subtitle, 28, 400, MUTED, anchor="lm")
    rx = W - 96
    if dot:
        ImageDraw.Draw(img).ellipse([rx - 34, y + 78, rx - 10, y + 102], fill=rgba(dot, 1))
        rx -= 56
    if right_text:
        text(ImageDraw.Draw(img), (rx, y + 88), right_text, 30, 500, MUTED, anchor="rm")
        rx -= text_w(right_text, 30, 500) + 34
    if chevron:
        icon(img, "chevron", rx - 10, y + 88, 34, MUTED, 0.8)
    return y + 176 + 16


# ---------------------------------------------------------------- screens
def s_download():
    img = screen("Download", trailing=[("Favorites", False, None)])
    d = ImageDraw.Draw(img)
    y = 300
    # search
    glass(img, (54, y, W - 54, y + 124), 40)
    icon(img, "search", 118, y + 62, 40, MUTED, 0.9)
    text(d, (170, y + 62), "Search versions, mods, modpacks…", 34, 400, MUTED, anchor="lm")
    y += 152

    # primary segmented control: Game / Addons / Modpacks
    seg_w = W - 108
    glass(img, (54, y, 54 + seg_w, y + 116), 58)
    labels = ["Game", "Addons", "Modpacks", "Saves"]
    seg = seg_w / len(labels)
    grad_pill(img, (62, y + 8, 62 + seg - 8, y + 108), 52, PRIMARY, PRIMARY_ALT, 0.85, 0.55)
    for i, label in enumerate(labels):
        text(d, (62 + seg * (i + 0.5) - 4, y + 58), label, 34, 600,
             TEXT if i == 0 else MUTED, anchor="mm")
    y += 148

    y = section_label(img, y, "Channel")
    x = 66
    for i, label in enumerate(["Release", "Snapshot", "Old beta", "Old alpha"]):
        x = chip(img, x, y, label, active=(i == 0)) + 16
    y += 116

    y = section_label(img, y, "Loader")
    x = 66
    for i, label in enumerate(["Fabric", "Forge", "NeoForge", "Quilt", "OptiFine"]):
        x = chip(img, x, y, label, active=(i == 0)) + 14
    y += 124

    rows = [
        ("1.21.4", "Latest release · 3 addons installed", "check", GREEN, "Installed"),
        ("1.21.1", "Release · ready to play", "arrowdown", PRIMARY, "Install"),
        ("1.20.6", "Release · 2 mods installed", "check", GREEN, "Installed"),
        ("24w14a", "Snapshot · experimental", "arrowdown", AMBER, "Install"),
        ("1.19.4", "Release · legacy", "arrowdown", BLUE, "Install"),
    ]
    for version, sub, glyph, tint, action in rows:
        glass(img, (54, y, W - 54, y + 176), 44)
        icon_tile(img, 84, y + 36, 104, glyph, tint, 0.38)
        text(d, (216, y + 58), "Minecraft " + version, 38, 600, TEXT, anchor="lm")
        text(d, (216, y + 118), sub, 28, 400, MUTED, anchor="lm")
        bw = text_w(action, 30, 600) + 56
        if action == "Install":
            grad_pill(img, (W - 96 - bw, y + 58, W - 96, y + 118), 30, PRIMARY, PRIMARY_ALT, 0.95, 0.8)
            text(d, (W - 96 - bw / 2, y + 88), action, 30, 600, (255, 255, 255), anchor="mm")
        else:
            glass(img, (W - 96 - bw, y + 58, W - 96, y + 118), 30)
            text(d, (W - 96 - bw / 2, y + 88), action, 30, 600, GREEN, anchor="mm")
        y += 192
    return img


def s_addons():
    img = screen("Mods", trailing=[("Filters", False, None)], active="grid")
    d = ImageDraw.Draw(img)
    y = 300
    glass(img, (54, y, W - 54, y + 124), 40)
    icon(img, "search", 118, y + 62, 40, MUTED, 0.9)
    text(d, (170, y + 62), "sodium", 34, 500, TEXT, anchor="lm")
    text(d, (W - 96, y + 62), "×", 40, 500, MUTED, anchor="rm")
    y += 152

    x = 66
    for i, label in enumerate(["Relevance", "1.21.4", "Fabric", "Any version"]):
        x = chip(img, x, y, label, active=(i < 3), h=72, icon_name="chevron" if i > 0 else None) + 14
    y += 112

    mods = [
        ("Sodium", "by CaffeineMC · 12.4M downloads", "Rendering engine rewrite, 3-5x the FPS of vanilla.",
         GREEN, "check", "Installed"),
        ("Iris Shaders", "by IrisShaders · 8.1M downloads", "Shader pack support that plays well with Sodium.",
         PRIMARY, "arrowdown", "Install"),
        ("Lithium", "by CaffeineMC · 6.7M downloads", "Game-logic optimisation without changing behaviour.",
         BLUE, "arrowdown", "Install"),
        ("JEI", "by mezz · 21.9M downloads", "Item and recipe lookup, opened with a single key.",
         AMBER, "arrowdown", "Install"),
    ]
    for name, meta, blurb, tint, glyph, action in mods:
        h = 292
        glass(img, (54, y, W - 54, y + h), 44)
        icon_tile(img, 84, y + 36, 112, glyph, tint, 0.40)
        text(d, (220, y + 62), name, 40, 600, TEXT, anchor="lm")
        text(d, (220, y + 116), meta, 28, 400, MUTED, anchor="lm")
        text(d, (84, y + 186), blurb, 30, 400, mix(TEXT, MUTED, 0.35), anchor="lm")
        bw = text_w(action, 30, 600) + 60
        if action == "Install":
            grad_pill(img, (W - 92 - bw, y + 216, W - 92, y + 272), 28, PRIMARY, PRIMARY_ALT, 0.95, 0.8)
            icon(img, glyph, W - 92 - bw + 32, y + 244, 26, (255, 255, 255), 1.0)
            text(d, (W - 92 - bw / 2 + 16, y + 244), action, 30, 600, (255, 255, 255), anchor="mm")
        else:
            glass(img, (W - 92 - bw, y + 216, W - 92, y + 272), 28)
            icon(img, glyph, W - 92 - bw + 32, y + 244, 26, GREEN, 1.0)
            text(d, (W - 92 - bw / 2 + 16, y + 244), action, 30, 600, GREEN, anchor="mm")
        y += h + 18
    return img


def s_version_settings():
    img = screen("Version settings", trailing=[("Save", True, None)], active="grid")
    d = ImageDraw.Draw(img)
    y = 300
    # instance header
    glass(img, (54, y, W - 54, y + 232), 52, strong=True)
    solid(img, (84, y + 36, 84 + 160, y + 196), 38, PRIMARY, 0.30)
    icon(img, "grid", 84 + 80, y + 116, 74, TEXT, 0.9)
    text(d, (280, y + 74), "Aerix · Fabric 1.21.4", 40, 600, TEXT, anchor="lm")
    text(d, (280, y + 132), "as.aerixplus.net · 3 mods · 4 GB", 28, 400, MUTED, anchor="lm")
    x = 280
    for label in ("Launch", "Export"):
        w = text_w(label, 28, 600) + 52
        if label == "Launch":
            grad_pill(img, (x, y + 162, x + w, y + 216), 27, PRIMARY, PRIMARY_ALT, 0.9, 0.72)
            text(d, (x + w / 2, y + 189), label, 28, 600, (255, 255, 255), anchor="mm")
        else:
            glass(img, (x, y + 162, x + w, y + 216), 27)
            text(d, (x + w / 2, y + 189), label, 28, 600, TEXT, anchor="mm")
        x += w + 14
    y += 256

    y = section_label(img, y, "Renderer")
    glass(img, (54, y, W - 54, y + 208), 44)
    text(d, (84, y + 58), "Graphics API", 36, 500, TEXT, anchor="lm")
    text(d, (84, y + 118), "Choose what the game renders with", 28, 400, MUTED, anchor="lm")
    x = 84
    for i, label in enumerate(["Holy GL4", "Zink", "VirGL"]):
        x = chip(img, x, y + 152, label, active=(i == 0), h=72, pad=30) + 12
    y += 232

    y = section_label(img, y, "Memory")
    glass(img, (54, y, W - 54, y + 214), 44)
    text(d, (84, y + 56), "Allocated RAM", 36, 500, TEXT, anchor="lm")
    text(d, (W - 92, y + 56), "6.0 GB", 34, 600, PRIMARY_ALT, anchor="rm")
    slider(img, 84, y + 118, W - 178, 0.55)
    text(d, (84, y + 168), "512 MB", 26, 400, MUTED, anchor="lm")
    text(d, (W - 92, y + 168), "8 GB", 26, 400, MUTED, anchor="rm")
    y += 238

    y = section_label(img, y, "Window & Java")
    for title, sub, glyph, tint, on in [
        ("Fullscreen", "Start the game without window borders", "grid", PRIMARY, True),
        ("Custom Java arguments", "-XX:+UseG1GC -XX:G1NewSizePercent=20", "file", BLUE, True),
        ("Keep launcher in memory", "Faster relaunch after a crash", "check", GREEN, False),
    ]:
        glass(img, (54, y, W - 54, y + 168), 44)
        icon_tile(img, 84, y + 34, 100, glyph, tint, 0.36)
        text(d, (212, y + 62), title, 36, 500, TEXT, anchor="lm")
        text(d, (212, y + 116), sub, 27, 400, MUTED, anchor="lm")
        switch(img, W - 96 - 104, y + 55, on)
        y += 184
    return img


def s_versions_manage():
    img = screen("Instances", trailing=[("New", True, "plus")], active="grid")
    d = ImageDraw.Draw(img)
    y = 300
    counts = [("All", "12"), ("Fabric", "7"), ("Forge", "3"), ("NeoForge", "2")]
    x = 66
    for i, (label, count) in enumerate(counts):
        w = text_w(label, 32, 600) + text_w(count, 28, 600) + 78
        if i == 0:
            grad_pill(img, (x, y, x + w, y + 84), 42, PRIMARY, PRIMARY_ALT, 0.75, 0.45)
        else:
            glass(img, (x, y, x + w, y + 84), 42)
        text(d, (x + 30, y + 42), label, 32, 600, TEXT if i == 0 else MUTED, anchor="lm")
        text(d, (x + w - 28, y + 42), count, 28, 600, TEXT if i == 0 else MUTED, anchor="rm")
        x += w + 14
    y += 116

    instances = [
        ("Aerix · Fabric 1.21.4", "last played 2 hours ago", PRIMARY, "grid", "4 GB", True),
        ("Vanilla 1.21.1", "last played yesterday", GREEN, "check", "2 GB", False),
        ("All the Mods 10", "NeoForge · 1.20.1", AMBER, "spark", "8 GB", False),
        ("Skyblock", "Fabric · 1.21.4", BLUE, "grid", "3 GB", False),
        ("Create: Above", "Forge · 1.19.2", RED, "tune", "6 GB", False),
    ]
    for name, sub, tint, glyph, ram, active in instances:
        h = 208
        glass(img, (54, y, W - 54, y + h), 48, strong=active)
        solid(img, (84, y + 40, 84 + 128, y + 168), 36, tint, 0.32)
        icon(img, glyph, 84 + 64, y + 104, 62, (255, 255, 255), 0.95)
        text(d, (244, y + 74), name, 38, 600, TEXT, anchor="lm")
        text(d, (244, y + 130), sub, 28, 400, MUTED, anchor="lm")
        chip_w = text_w(ram, 26, 600) + 44
        glass(img, (244, y + 150, 244 + chip_w, y + 194), 22)
        text(d, (244 + chip_w / 2, y + 172), ram, 26, 600, MUTED, anchor="mm")
        icon(img, "dots", W - 100, y + 104, 44, MUTED, 0.9)
        y += h + 18
    return img


def s_accounts():
    img = screen("Accounts", trailing=[("Add", True, "plus")], active="shirt")
    d = ImageDraw.Draw(img)
    y = 300
    glass(img, (54, y, W - 54, y + 372), 56, strong=True)
    # skin preview plate
    solid(img, (84, y + 36, 84 + 220, y + 336), 44, PRIMARY, 0.26)
    # simple blocky character silhouette
    px, py = 84 + 58, y + 96
    for (bx, by, bw, bh, col, a) in [
        (60, 0, 104, 96, (0xE8, 0xC8, 0xA8), 1.0),        # head
        (48, 100, 128, 128, (0x6E, 0xA8, 0xFF), 1.0),     # torso
        (10, 104, 34, 110, (0xE8, 0xC8, 0xA8), 1.0),      # arms
        (180, 104, 34, 110, (0xE8, 0xC8, 0xA8), 1.0),
        (52, 232, 50, 90, (0x2B, 0x33, 0x55), 1.0),       # legs
        (110, 232, 50, 90, (0x2B, 0x33, 0x55), 1.0),
    ]:
        solid(img, (px + bx, py + by, px + bx + bw, py + by + bh), 10, col, a)
    # eyes
    solid(img, (px + 78, py + 34, px + 92, py + 48), 4, (0x1B, 0x1E, 0x2E), 1.0)
    solid(img, (px + 132, py + 34, px + 146, py + 48), 4, (0x1B, 0x1E, 0x2E), 1.0)

    text(d, (342, y + 78), "AerixPlus", 44, 700, TEXT, anchor="lm")
    text(d, (342, y + 136), "Microsoft account · licensed", 28, 400, MUTED, anchor="lm")
    y2 = y + 180
    for label in ("Online", "Skin: Slim"):
        w = text_w(label, 26, 600) + 44
        glass(img, (342, y2, 342 + w, y2 + 52), 26)
        text(d, (342 + w / 2, y2 + 26), label, 26, 600, GREEN if "Online" in label else MUTED,
             anchor="mm")
        y2 += 60
    x = 342
    for label, primary in (("Wardrobe", True), ("Sign out", False)):
        w = text_w(label, 30, 600) + 64
        if primary:
            grad_pill(img, (x, y + 274, x + w, y + 336), 31, PRIMARY, PRIMARY_ALT, 0.92, 0.74)
            text(d, (x + w / 2, y + 305), label, 30, 600, (255, 255, 255), anchor="mm")
        else:
            glass(img, (x, y + 274, x + w, y + 336), 31)
            text(d, (x + w / 2, y + 305), label, 30, 600, MUTED, anchor="mm")
        x += w + 14
    y += 396

    y = section_label(img, y, "Add an account")
    for title, sub, glyph, tint in [
        ("Microsoft", "Sign in with the official Xbox flow", "check", GREEN),
        ("Authlib Injector", "Third-party / yggdrasil server", "file", BLUE),
        ("Offline", "Play without an account (LAN only)", "shirt", AMBER),
    ]:
        glass(img, (54, y, W - 54, y + 160), 44)
        icon_tile(img, 84, y + 30, 100, glyph, tint, 0.34)
        text(d, (212, y + 64), title, 36, 600, TEXT, anchor="lm")
        text(d, (212, y + 116), sub, 27, 400, MUTED, anchor="lm")
        icon(img, "chevron", W - 100, y + 80, 34, MUTED, 0.8)
        y += 176
    return img


def s_settings():
    img = screen("Settings", trailing=[("Search", False, "search")], active="tune")
    d = ImageDraw.Draw(img)
    y = 300
    y = section_label(img, y, "Theme")
    glass(img, (54, y, W - 54, y + 236), 48)
    text(d, (84, y + 56), "Glass palette", 36, 500, TEXT, anchor="lm")
    x = 84
    for i, (name, col) in enumerate([("Violet", PRIMARY), ("Ocean", BLUE), ("Lagoon", (0x2F, 0xD3, 0xC0)),
                                     ("Ember", AMBER), ("Bloom", (0xFF, 0x4F, 0xA3))]):
        cx, cy = x + 26, y + 130
        if i == 0:
            ImageDraw.Draw(img).ellipse([cx - 34, cy - 34, cx + 34, cy + 34],
                                        outline=rgba(TEXT, 0.9), width=4)
        ImageDraw.Draw(img).ellipse([cx - 24, cy - 24, cx + 24, cy + 24], fill=rgba(col, 1.0))
        x += 92
    text(d, (84, y + 190), "Wallpaper tint follows the background", 28, 400, MUTED, anchor="lm")
    switch(img, W - 96 - 104, y + 162, True)
    y += 260

    y = section_label(img, y, "General")
    for title, sub, glyph, tint, right in [
        ("Appearance", "Palette, glass blur, animations", "spark", PRIMARY, None),
        ("Controls", "On-screen layout and key mapping", "tune", BLUE, None),
        ("Download", "Threads, mirrors, download folder", "arrowdown", GREEN, "8 threads"),
        ("Storage", "6.2 GB used by instances and addons", "folder", AMBER, None),
        ("Language", "English (United States)", "file", PRIMARY_ALT, None),
        ("About", "Zalith Launcher 2 · build 1.21.4", "check", MUTED, None),
    ]:
        glass(img, (54, y, W - 54, y + 160), 44)
        icon_tile(img, 84, y + 30, 100, glyph, tint, 0.34)
        text(d, (212, y + 64), title, 36, 600, TEXT, anchor="lm")
        text(d, (212, y + 116), sub, 27, 400, MUTED, anchor="lm")
        if right:
            text(d, (W - 130, y + 80), right, 28, 500, MUTED, anchor="rm")
        icon(img, "chevron", W - 100, y + 80, 34, MUTED, 0.8)
        y += 176
    return img


def s_controls():
    img = screen("Controls", trailing=[("Reset", False, None)], active="tune")
    d = ImageDraw.Draw(img)
    y = 300
    y = section_label(img, y, "On-screen layout")
    glass(img, (54, y, W - 54, y + 700), 52, strong=True)
    # faux game view
    solid(img, (84, y + 30, W - 84, y + 670), 40, (0x12, 0x1A, 0x2E), 0.55)
    # joystick
    ImageDraw.Draw(img).ellipse([150, y + 400, 330, y + 580], fill=rgba((255, 255, 255), 0.14),
                                outline=rgba((255, 255, 255), 0.35), width=4)
    ImageDraw.Draw(img).ellipse([205, y + 455, 275, y + 525], fill=rgba(TEXT, 0.55))
    # jump / sneak / attack buttons
    for bx, by, r, label in ((W - 300, y + 520, 78, "Jump"), (W - 430, y + 430, 62, "Sneak"),
                             (W - 210, y + 380, 62, "Attack")):
        ImageDraw.Draw(img).ellipse([bx - r, by - r, bx + r, by + r],
                                    fill=rgba(PRIMARY, 0.35), outline=rgba(TEXT, 0.5), width=3)
        text(d, (bx, by), label, 24, 600, TEXT, anchor="mm")
    # hotbar
    hx = 84 + 40
    for i in range(9):
        solid(img, (hx + i * 68, y + 592, hx + i * 68 + 60, y + 652), 12, (0, 0, 0), 0.35)
    solid(img, (hx, y + 588, hx + 68, y + 656), 12, (255, 255, 255), 0.55)
    # action chips on top of the preview
    x = 108
    for label in ("Edit layout", "Scale", "Opacity"):
        x = chip(img, x, y + 44, label, h=68, pad=28) + 12
    y += 724

    y = section_label(img, y, "Mouse & keys")
    for title, sub, glyph, tint, val in [
        ("Button scale", "Size of every on-screen control", "grid", PRIMARY, 0.62),
        ("Opacity", "How much the buttons fade out", "spark", BLUE, 0.44),
        ("Mouse sensitivity", "Relative cursor speed", "tune", GREEN, 0.7),
    ]:
        glass(img, (54, y, W - 54, y + 196), 44)
        text(d, (84, y + 52), title, 36, 500, TEXT, anchor="lm")
        text(d, (84, y + 100), sub, 27, 400, MUTED, anchor="lm")
        slider(img, 84, y + 148, W - 178, val)
        y += 212
    return img


def s_logs():
    img = screen("Logs", trailing=[("Share", False, None)], active="tune")
    d = ImageDraw.Draw(img)
    y = 300
    x = 66
    for i, label in enumerate(["All", "Warn", "Error", "Debug"]):
        x = chip(img, x, y, label, active=(i == 0), h=72, pad=30) + 12
    y += 104

    glass(img, (54, y, W - 54, H - 280), 44, strong=True)
    lines = [
        ("12:04:31", "INFO", "Loading instance Aerix · Fabric 1.21.4", MUTED),
        ("12:04:31", "INFO", "Java: 21.0.4 (arm64) · 8 threads", MUTED),
        ("12:04:32", "INFO", "Fabric Loader 0.16.9 initialising", MUTED),
        ("12:04:33", "WARN", "Sodium: falling back to GLES 3.2", AMBER),
        ("12:04:34", "INFO", "Loaded 214 mods in 4.2s", GREEN),
        ("12:04:35", "ERROR", "Shader cache miss, recompiling iris.pack", RED),
        ("12:04:36", "INFO", "Sound engine started", MUTED),
        ("12:04:37", "INFO", "Setting user: AerixPlus", MUTED),
        ("12:04:38", "DEBUG", "Tick loop 20.0 tps", MUTED),
        ("12:04:41", "INFO", "OpenGL: Mali-G715 · 4.5", MUTED),
    ]
    ly = y + 44
    for stamp, level, msg, col in lines:
        text(d, (94, ly), stamp, 26, 500, mix(MUTED, BG, 0.25), anchor="lm")
        lw = text_w(level, 24, 700) + 26
        solid(img, (232, ly - 20, 232 + lw, ly + 20), 12, col, 0.28)
        text(d, (232 + lw / 2, ly), level, 24, 700, col, anchor="mm")
        text(d, (232 + lw + 22, ly), msg, 27, 400, TEXT, anchor="lm")
        ly += 74

    # bottom copy bar
    glass(img, (54, H - 250, W - 54, H - 122), 44)
    icon(img, "copy", 100, H - 186, 40, MUTED, 0.9)
    text(d, (150, H - 186), "Copy full log to clipboard", 32, 500, TEXT, anchor="lm")
    grad_pill(img, (W - 96 - 190, H - 226, W - 96, H - 146), 40, PRIMARY, PRIMARY_ALT, 0.95, 0.8)
    text(d, (W - 96 - 95, H - 186), "Copy", 32, 600, (255, 255, 255), anchor="mm")
    return img


def s_files():
    img = screen("Files", trailing=[("New folder", True, "plus")], active="grid")
    d = ImageDraw.Draw(img)
    y = 300
    glass(img, (54, y, W - 54, y + 116), 38)
    icon(img, "folder", 110, y + 58, 40, PRIMARY_ALT, 0.95)
    crumbs = ["Internal", ".minecraft", "saves"]
    cx = 158
    for i, crumb in enumerate(crumbs):
        col = TEXT if i == len(crumbs) - 1 else MUTED
        text(d, (cx, y + 58), crumb, 32, 600 if i == len(crumbs) - 1 else 500, col, anchor="lm")
        cx += text_w(crumb, 32, 500) + 26
        if i < len(crumbs) - 1:
            icon(img, "chevron", cx - 14, y + 58, 22, MUTED, 0.7)
    y += 140

    x = 66
    for i, label in enumerate(["3 folders", "2.4 GB", "Sort: name"]):
        x = chip(img, x, y, label, active=False, h=68, pad=28) + 12
    y += 100

    entries = [
        ("folder", "New World", "folder · 412 MB", PRIMARY_ALT, True),
        ("folder", "Skyblock Island", "folder · 1.1 GB", PRIMARY_ALT, True),
        ("folder", "Modded Test", "folder · 890 MB", PRIMARY_ALT, True),
        ("file", "level.dat", "1.2 MB · 12 Dec 2026", MUTED, False),
        ("file", "session.lock", "0 B · 12 Dec 2026", MUTED, False),
        ("file", "world_icon.jpeg", "48 KB · 12 Dec 2026", AMBER, False),
    ]
    for glyph, name, meta, tint, chev in entries:
        glass(img, (54, y, W - 54, y + 148), 40)
        icon_tile(img, 82, y + 26, 96, glyph, tint, 0.30)
        text(d, (206, y + 58), name, 34, 600, TEXT, anchor="lm")
        text(d, (206, y + 106), meta, 27, 400, MUTED, anchor="lm")
        icon(img, "chevron" if chev else "dots", W - 96, y + 74, 32, MUTED, 0.8)
        y += 164
    return img


def s_addon_info():
    img = screen("Sodium", trailing=[("Favorite", False, None)], active="grid", back=True)
    d = ImageDraw.Draw(img)
    y = 300
    # hero
    glass(img, (54, y, W - 54, y + 436), 52, strong=True)
    hero = Image.new("RGBA", (W - 108, 300), (0, 0, 0, 0))
    hero.alpha_composite(vgrad((W - 108, 300), mix(PRIMARY, BG, 0.45), mix(GREEN, BG, 0.55)))
    for i in range(6):
        hx = (i * 137) % (W - 200)
        hy = (i * 91) % 220
        ImageDraw.Draw(hero).rounded_rectangle([hx, hy, hx + 120, hy + 90], radius=18,
                                               fill=rgba((255, 255, 255), 0.07))
    hero = hero.filter(ImageFilter.GaussianBlur(1))
    hero.putalpha(rrect_mask((W - 108, 300), 46))
    img.alpha_composite(hero, (54, y))
    icon_tile(img, 92, y + 330, 118, "check", GREEN, 0.55)
    text(d, (236, y + 356), "Sodium", 44, 700, TEXT, anchor="lm")
    text(d, (236, y + 408), "by CaffeineMC · rendering", 28, 400, MUTED, anchor="lm")
    text(d, (W - 96, y + 366), "12.4M", 34, 600, TEXT, anchor="rm")
    text(d, (W - 96, y + 408), "downloads", 24, 400, MUTED, anchor="rm")
    y += 460

    x = 66
    for i, label in enumerate(["Fabric", "1.21.4", "12.3.0", "MIT"]):
        x = chip(img, x, y, label, active=(i < 2), h=70, pad=28) + 12
    y += 104

    glass(img, (54, y, W - 54, y + 300), 44)
    text(d, (84, y + 52), "About", 36, 600, TEXT, anchor="lm")
    body = [
        "A modern rendering engine for Minecraft that",
        "rewrites the chunk renderer and cuts draw",
        "calls, giving 3-5x the frame rate of vanilla",
        "on the same device. Safe with existing worlds.",
    ]
    by = y + 112
    for line in body:
        text(d, (84, by), line, 29, 400, mix(TEXT, MUTED, 0.3), anchor="lm")
        by += 42
    y += 324

    glass(img, (54, y, W - 54, y + 168), 44)
    icon_tile(img, 84, y + 34, 100, "arrowdown", PRIMARY, 0.36)
    text(d, (212, y + 62), "Version 12.3.0", 35, 600, TEXT, anchor="lm")
    text(d, (212, y + 114), "4.1 MB · released 3 days ago", 27, 400, MUTED, anchor="lm")
    icon(img, "chevron", W - 96, y + 84, 32, MUTED, 0.8)
    y += 190

    grad_pill(img, (54, y, W - 54, y + 132), 66, PRIMARY, PRIMARY_ALT, 0.96, 0.82)
    icon(img, "arrowdown", W / 2 - 96, y + 66, 34, (255, 255, 255), 1.0)
    text(d, (W / 2 + 16, y + 66), "Install to Aerix · Fabric 1.21.4", 36, 600,
         (255, 255, 255), anchor="mm")
    return img


def s_export():
    img = screen("Export instance", trailing=None, active="grid")
    d = ImageDraw.Draw(img)
    y = 300
    glass(img, (54, y, W - 54, y + 236), 52, strong=True)
    icon_tile(img, 88, y + 44, 148, "grid", PRIMARY, 0.34)
    text(d, (272, y + 86), "Aerix · Fabric 1.21.4", 40, 600, TEXT, anchor="lm")
    text(d, (272, y + 142), "12 mods · 4 resource packs · 2.1 GB", 28, 400, MUTED, anchor="lm")
    text(d, (272, y + 190), "Exported as .zip, keeps saves and settings", 26, 400,
         mix(MUTED, BG, 0.2), anchor="lm")
    y += 260

    y = section_label(img, y, "Include")
    for title, sub, on in [
        ("Minecraft jar files", ".minecraft/versions and libraries", True),
        ("Mods & configs", "mods/, config/ and resourcepacks/", True),
        ("World saves", "saves/ (2 worlds, 1.5 GB)", False),
        ("Screenshots", "screenshots/ (48 images)", False),
    ]:
        glass(img, (54, y, W - 54, y + 160), 44)
        text(d, (84, y + 64), title, 36, 500, TEXT, anchor="lm")
        text(d, (84, y + 116), sub, 27, 400, MUTED, anchor="lm")
        switch(img, W - 96 - 104, y + 51, on)
        y += 176

    y = section_label(img, y, "Archive")
    glass(img, (54, y, W - 54, y + 186), 44)
    icon(img, "folder", 116, y + 93, 46, PRIMARY_ALT, 0.95)
    text(d, (166, y + 62), "aerix-fabric-1.21.4.zip", 33, 600, TEXT, anchor="lm")
    text(d, (166, y + 116), "Internal storage / Aerix / exports", 27, 400, MUTED, anchor="lm")
    icon(img, "chevron", W - 96, y + 93, 32, MUTED, 0.8)
    y += 210

    grad_pill(img, (54, y, W - 54, y + 136), 68, PRIMARY, PRIMARY_ALT, 0.96, 0.82)
    text(d, (W / 2, y + 68), "Start export · 1.6 GB", 38, 600, (255, 255, 255), anchor="mm")
    return img


def s_multiplayer():
    img = screen("Multiplayer", trailing=[("Refresh", False, None)], active="home")
    d = ImageDraw.Draw(img)
    y = 300
    glass(img, (54, y, W - 54, y + 124), 40)
    icon(img, "search", 118, y + 62, 40, MUTED, 0.9)
    text(d, (170, y + 62), "Server address", 34, 400, MUTED, anchor="lm")
    grad_pill(img, (W - 96 - 170, y + 18, W - 96, y + 106), 44, PRIMARY, PRIMARY_ALT, 0.95, 0.8)
    text(d, (W - 96 - 85, y + 62), "Join", 32, 600, (255, 255, 255), anchor="mm")
    y += 152

    y = section_label(img, y, "Your servers")
    servers = [
        ("play.aerix.gg", "1.21.4 · 128/500 · 24 ms", GREEN, "Online"),
        ("mc.hypixel.net", "1.8-1.21 · 41k/90k · 180 ms", GREEN, "Online"),
        ("skyblock.aerix.gg", "1.20.6 · 62/200 · 31 ms", GREEN, "Online"),
        ("creative.aerix.gg", "1.21.4 · offline", RED, "Offline"),
    ]
    for host, meta, col, state in servers:
        glass(img, (54, y, W - 54, y + 184), 48)
        solid(img, (84, y + 40, 84 + 104, y + 144), 34, col, 0.28)
        icon(img, "spark", 84 + 52, y + 92, 52, col, 1.0)
        text(d, (216, y + 66), host, 36, 600, TEXT, anchor="lm")
        text(d, (216, y + 120), meta, 27, 400, MUTED, anchor="lm")
        chip_w = text_w(state, 26, 600) + 48
        glass(img, (W - 96 - chip_w, y + 66, W - 96, y + 120), 27)
        text(d, (W - 96 - chip_w / 2, y + 93), state, 26, 600, col, anchor="mm")
        y += 200

    y = section_label(img, y, "Featured")
    glass(img, (54, y, W - 54, y + 220), 48, strong=True)
    text(d, (84, y + 60), "Aerix Island · Skyblock", 36, 600, TEXT, anchor="lm")
    text(d, (84, y + 114), "Community server · 1.21.4 · 0 mods required", 27, 400, MUTED, anchor="lm")
    grad_pill(img, (84, y + 146, 84 + 200, y + 204), 29, PRIMARY, PRIMARY_ALT, 0.9, 0.72)
    text(d, (184, y + 175), "Add server", 30, 600, (255, 255, 255), anchor="mm")
    return img


def s_mods_library():
    """Library tab: everything the instance owns (mods, packs, worlds, screenshots)."""
    img = screen("Library", trailing=[("Open folder", False, "folder")], active="grid")
    d = ImageDraw.Draw(img)
    y = 300
    x = 66
    for i, label in enumerate(["Mods", "Packs", "Worlds", "Shots", "Servers"]):
        x = chip(img, x, y, label, active=(i == 0), h=80, pad=32) + 12
    y += 112

    cards = [
        ("Sodium", "Fabric · 12.3.0", "On", GREEN),
        ("Iris Shaders", "Fabric · 1.8.1", "On", GREEN),
        ("Lithium", "Fabric · 0.14.3", "On", GREEN),
        ("JEI", "Fabric · 19.21", "Off", MUTED),
    ]
    for name, meta, state, col in cards:
        glass(img, (54, y, W - 54, y + 176), 44)
        icon_tile(img, 84, y + 36, 104, "grid" if state == "On" else "file", col, 0.28)
        text(d, (216, y + 62), name, 38, 600, TEXT, anchor="lm")
        text(d, (216, y + 118), meta, 28, 400, MUTED, anchor="lm")
        cw = text_w(state, 26, 600) + 52
        if state == "On":
            glass(img, (W - 96 - cw, y + 60, W - 96, y + 116), 28)
            text(d, (W - 96 - cw / 2, y + 88), state, 26, 600, GREEN, anchor="mm")
        else:
            glass(img, (W - 96 - cw, y + 60, W - 96, y + 116), 28)
            text(d, (W - 96 - cw / 2, y + 88), state, 26, 600, MUTED, anchor="mm")
        y += 192
    return img


def save(img, name):
    path = os.path.join(OUT, name)
    img.convert("RGB").save(path, "PNG", optimize=True)
    print("wrote", path, os.path.getsize(path) // 1024, "KB")


def main():
    screens = [
        ("01-download.png", s_download),
        ("02-addons-search.png", s_addons),
        ("03-version-settings.png", s_version_settings),
        ("04-instances.png", s_versions_manage),
        ("05-accounts.png", s_accounts),
        ("06-settings.png", s_settings),
        ("07-controls.png", s_controls),
        ("08-logs.png", s_logs),
        ("09-files.png", s_files),
        ("10-addon-info.png", s_addon_info),
        ("11-export.png", s_export),
        ("12-multiplayer.png", s_multiplayer),
        ("13-library.png", s_mods_library),
    ]
    global SEED
    for index, (name, fn) in enumerate(screens):
        SEED = index
        save(fn(), name)


if __name__ == "__main__":
    main()
