#!/usr/bin/env python3
"""Generate XiangU's lime-white / ink monogram icon set."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
FONT = ROOT / "app/src/main/res/font"
RES = ROOT / "app/src/main/res"
DOCS = ROOT / "docs"
S = 2048
BG = (241, 240, 233, 255)
INK = (16, 17, 14, 255)


def draw_monogram(size: int = S) -> Image.Image:
    """X above a smaller U, with the combined letter block exactly centered."""
    art = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(art)

    fx = ImageFont.truetype(str(FONT / "bodoni_regular.ttf"), int(size * 0.596))
    b = d.textbbox((0, 0), "X", font=fx)
    x = (size - (b[2] - b[0])) / 2 - b[0]
    y = int(size * 0.10) - b[1]
    d.text((x, y), "X", font=fx, fill=INK)
    xb = d.textbbox((x, y), "X", font=fx)

    fu = ImageFont.truetype(str(FONT / "cormorant_light.ttf"), int(size * 0.205))
    ub = d.textbbox((0, 0), "U", font=fu)
    ux = (size - (ub[2] - ub[0])) / 2 - ub[0]
    uy = xb[3] + int(size * 0.05) - ub[1]
    d.text((ux, uy), "U", font=fu, fill=INK)

    box = art.getbbox()
    letters = art.crop(box)
    centered = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    centered.alpha_composite(
        letters,
        ((size - letters.width) // 2, (size - letters.height) // 2)
    )
    return centered


def legacy() -> Image.Image:
    art = draw_monogram()
    icon = Image.new("RGBA", (S, S), BG)
    icon.alpha_composite(art)
    return icon


def adaptive_foreground(color=INK) -> Image.Image:
    art = draw_monogram()
    if color != INK:
        solid = Image.new("RGBA", art.size, color)
        alpha = art.getchannel("A")
        solid.putalpha(alpha)
        art = solid
    art = art.crop(art.getbbox())
    target = int(S * 0.60)
    ratio = target / max(art.size)
    art = art.resize(
        (max(1, int(art.width * ratio)), max(1, int(art.height * ratio))),
        Image.Resampling.LANCZOS
    )
    canvas = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    canvas.alpha_composite(art, ((S - art.width) // 2, (S - art.height) // 2))
    return canvas


def save(img: Image.Image, path: Path, px: int) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    img.resize((px, px), Image.Resampling.LANCZOS).save(path, optimize=True)


def main() -> None:
    full = legacy()
    fg = adaptive_foreground()
    mono = adaptive_foreground((255, 255, 255, 255))
    densities = {
        "mdpi": 1,
        "hdpi": 1.5,
        "xhdpi": 2,
        "xxhdpi": 3,
        "xxxhdpi": 4,
    }
    for density, scale in densities.items():
        folder = RES / f"mipmap-{density}"
        save(full, folder / "ic_launcher.png", int(48 * scale))
        save(full, folder / "ic_launcher_round.png", int(48 * scale))
        save(fg, folder / "ic_launcher_foreground.png", int(108 * scale))
        save(mono, folder / "ic_launcher_monochrome.png", int(108 * scale))

    DOCS.mkdir(parents=True, exist_ok=True)
    full.resize((1024, 1024), Image.Resampling.LANCZOS).save(
        DOCS / "icon.png", optimize=True
    )
    print("icons written")


if __name__ == "__main__":
    main()
