#!/usr/bin/env python3
"""Generate a composite grid image of all ESM designer icons.

Reads all PNG/GIF icons from designer/icons/ (excluding none.png),
arranges them in category-grouped rows with section labels,
and outputs docs/icon-grid.png.

Usage: python3 docs/generate-icon-grid.py
"""

from PIL import Image, ImageDraw, ImageFont
from pathlib import Path

ICONS_DIR = Path(__file__).parent.parent / "designer" / "icons"
OUTPUT = Path(__file__).parent / "icon-grid.png"

CELL = 24          # cell size for 16x16 icons (icon + padding)
ICON16 = 16
PAD = (CELL - ICON16) // 2  # 4px padding each side
LABEL_H = 18       # height for section label rows
ROW_GAP = 4        # gap between sections
COLS = 10          # max columns for 16x16 grid
BG_COLOR = (255, 255, 255, 255)
LABEL_COLOR = (80, 80, 80)

# Grid layout: (section_label, [(filename, coordinate), ...])
GRID = [
    ("CRUD Badges 8x8", [
        ("C_8.png", "0a"), ("R_8.png", "0b"), ("U_8.png", "0c"),
        ("D_8.png", "0d"), ("clear_8.png", "0e"),
    ]),
    ("CRUD Badges 16x16", [
        ("C_16.png", "1a"), ("R_16.png", "1b"),
        ("U_16.png", "1c"), ("D_16.png", "1d"),
    ]),
    ("Namespace & Structure", [
        ("package.png", "2a"), ("entity.png", "2b"),
        ("entitytype.gif", "2c"), ("unmappedtransferobject.png", "2d"),
        ("mappedtransferobject.png", "2e"), ("mapping.png", "2f"),
        ("enum.gif", "2g"), ("literal.gif", "2h"),
        ("datatype.gif", "2i"), ("inheritance.png", "2j"),
        ("mixin.png", "3a"),
    ]),
    ("Attributes", [
        ("attribute.png", "4a"), ("attribute_ro.png", "4b"),
        ("derivedattribute.gif", "4c"),
    ]),
    ("Relations", [
        ("one-to-one-1-dir.png", "5a"), ("one-to-one-2-dir.png", "5b"),
        ("containment.png", "5c"), ("aggregation.png", "5d"),
        ("derived-association.png", "5e"), ("derived-aggregation.png", "5f"),
        ("cascadedelete.gif", "5g"),
    ]),
    ("Operations & Parameters", [
        ("action.png", "6a"), ("function.png", "6b"),
        ("initializer.gif", "6c"), ("form.png", "6d"),
        ("delete.gif", "6e"), ("data.gif", "6f"),
    ]),
    ("Access & Actors", [
        ("actor.png", "7a"), ("accesspoint.png", "7b"),
        ("menu_item.gif", "7c"), ("menu_item_disabled.gif", "7d"),
        ("exposedgraph.png", "7e"), ("exposedservice_4.gif", "7f"),
    ]),
    ("UI Components", [
        ("view.gif", "8a"), ("table.gif", "8b"),
        ("column.gif", "8c"), ("datafield.gif", "8d"),
        ("referencefield.gif", "8e"), ("operationform.gif", "8f"),
        ("button.gif", "8g"), ("action_group.gif", "8h"),
        ("group.gif", "8i"), ("tabbar.gif", "8j"),
        ("stepper.gif", "9a"), ("text.gif", "9b"),
        ("divider.png", "9c"), ("icon.gif", "9d"),
        ("placeholder.gif", "9e"), ("split_horizontal.gif", "9f"),
        ("split_vertical.gif", "9g"),
    ]),
    ("Toolbar & Actions", [
        ("find.png", "10a"), ("create.gif", "10b"),
        ("update.gif", "10c"), ("ascending.gif", "10d"),
        ("descending.gif", "10e"), ("up.gif", "10f"),
        ("down.gif", "10g"), ("editor.gif", "10h"),
        ("tree.gif", "11a"),
    ]),
    ("CRUD Decorations & Variants", [
        ("create_gray.gif", "12a"), ("create_gray2.gif", "12b"),
        ("update_gray.gif", "12c"), ("update2.gif", "12d"),
        ("update3.gif", "12e"), ("delete_gray.gif", "12f"),
        ("delete_widget.gif", "12g"), ("Add_16x16.gif", "12h"),
        ("Create_16x16.gif", "12i"),
        ("Delete_16x16.gif", "13a"),
    ]),
    ("Large Icons", [
        ("actor64.png", "14a"), ("monitor64.png", "14e"),
    ]),
    ("Separator", [
        ("separator.png", "18a"),
    ]),
]


def load_icon(name):
    path = ICONS_DIR / name
    if not path.exists():
        # find.png only in subdirs, skip gracefully
        return None
    img = Image.open(path).convert("RGBA")
    return img


def compute_layout():
    """Compute total canvas size and per-icon placement."""
    placements = []  # (x, y, img, coord, filename)
    y = 0

    for section_label, icons in GRID:
        # Section label row
        label_y = y
        y += LABEL_H

        # Determine if this is a special-size section
        is_8x8 = "8x8" in section_label
        is_large = section_label in ("Large Icons", "Separator")

        if is_large:
            x = 0
            for filename, coord in icons:
                img = load_icon(filename)
                if img is None:
                    continue
                placements.append((x, y, img, coord, filename, section_label, label_y))
                x += img.width + 8
            max_h = max((p[2].height for p in placements if p[5] == section_label), default=0)
            y += max_h + ROW_GAP
        elif is_8x8:
            x = 0
            for filename, coord in icons:
                img = load_icon(filename)
                if img is None:
                    continue
                placements.append((x, y, img, coord, filename, section_label, label_y))
                x += 16  # 8px icon + 8px gap
            y += 12 + ROW_GAP  # 8px icon height + small padding
        else:
            # Standard 16x16 grid
            col = 0
            for filename, coord in icons:
                img = load_icon(filename)
                if img is None:
                    continue
                if col >= COLS:
                    col = 0
                    y += CELL
                x = col * CELL + PAD
                icon_y = y + PAD
                placements.append((x, icon_y, img, coord, filename, section_label, label_y))
                col += 1
            y += CELL + ROW_GAP

    return placements, y


def render(placements, total_h):
    # Compute width
    max_x = max(p[0] + p[2].width for p in placements) if placements else 400
    width = max(max_x + PAD, COLS * CELL)
    canvas = Image.new("RGBA", (width, total_h), BG_COLOR)
    draw = ImageDraw.Draw(canvas)

    # Draw section labels
    drawn_labels = set()
    for _, _, _, _, _, section_label, label_y in placements:
        if (section_label, label_y) not in drawn_labels:
            drawn_labels.add((section_label, label_y))
            draw.text((0, label_y), section_label, fill=LABEL_COLOR)

    # Paste icons
    for x, y, img, coord, filename, _, _ in placements:
        canvas.paste(img, (x, y), img)

    canvas.save(OUTPUT, "PNG")
    print(f"Generated {OUTPUT} ({canvas.width}x{canvas.height})")


def main():
    placements, total_h = compute_layout()
    render(placements, total_h)
    print(f"Total icons placed: {len(placements)}")

    # Print coordinate map for reference
    print("\nCoordinate map:")
    for _, _, _, coord, filename, section, _ in placements:
        print(f"  {coord}: {filename}")


if __name__ == "__main__":
    main()
