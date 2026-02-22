#!/usr/bin/env python3
"""Post-process a Gemini-generated icon: resize to 16/24/32/64 and make background transparent.

Usage: python3 docs/process-icon.py <input.png> <icon-name>

Reads input.png, removes white/near-white background, resizes to 4 sizes,
saves to designer/icons/{16,24,32,64}/<icon-name>.png
"""

import sys
from pathlib import Path
from PIL import Image
import numpy as np

SIZES = [16, 24, 32, 64]
ICONS_DIR = Path(__file__).parent.parent / "designer" / "icons"
WHITE_THRESHOLD = 240  # pixels with R,G,B all above this become transparent


def remove_background(img):
    """Remove white/near-white background, making it transparent."""
    img = img.convert("RGBA")
    data = np.array(img)
    # Pixels where R, G, B are all above threshold → transparent
    white_mask = (data[:, :, 0] > WHITE_THRESHOLD) & \
                 (data[:, :, 1] > WHITE_THRESHOLD) & \
                 (data[:, :, 2] > WHITE_THRESHOLD)
    data[white_mask, 3] = 0
    return Image.fromarray(data)


def process(input_path, icon_name):
    img = Image.open(input_path).convert("RGB")
    img_rgba = remove_background(img)

    for size in SIZES:
        out_dir = ICONS_DIR / str(size)
        out_dir.mkdir(parents=True, exist_ok=True)
        resized = img_rgba.resize((size, size), Image.LANCZOS)
        out_path = out_dir / f"{icon_name}.png"
        resized.save(out_path, "PNG")
        print(f"  {size}x{size} → {out_path}")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <input.png> <icon-name>")
        sys.exit(1)
    process(sys.argv[1], sys.argv[2])
