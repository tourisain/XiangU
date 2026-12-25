#!/usr/bin/env python3
"""Regenerate the quiet paper-grain tile bundled with XiangU."""
from pathlib import Path
from PIL import Image
import random

ROOT = Path(__file__).resolve().parent.parent
TARGET = ROOT / "app/src/main/res/drawable-nodpi/paper_grain.png"

random.seed(1807)
image = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
pixels = image.load()
for y in range(256):
    for x in range(256):
        shade = random.randint(92, 188)
        alpha = random.randint(7, 16)
        pixels[x, y] = (shade, shade, shade, alpha)

TARGET.parent.mkdir(parents=True, exist_ok=True)
image.save(TARGET, optimize=True)
print(f"texture written: {TARGET}")
