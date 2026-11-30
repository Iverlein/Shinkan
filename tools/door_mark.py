"""Cut a door mark from its painting (SPEC §8.1): black strokes on flat magenta to a mask.

    python3 tools/door_mark.py art/door_games.webp app/src/main/res/drawable-nodpi/door_games.png

The painting (machine rule 15: marks are painted, not drawn in code) has pure black
strokes on #FF00FF. A pixel mixing the two at coverage a reads (255(1-a), 0, 255(1-a)),
so the coverage is 1 - max(R, B) / 255, less a floor for the background's noise. Only the shape is kept: black with that
alpha, which the home tints with the button's colour, centred and scaled so the strokes fill FILL of the width, at 384 px (96 dp at
xxxhdpi) for drawable-nodpi. Needs Pillow.
"""
import argparse

from PIL import Image

SIZE = 384
FLOOR = 12
# The strokes' share of the mark's width: the globe fills 83 % of its box, the screen 87 %.
FILL = 0.87


def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("painting")
    ap.add_argument("mask")
    ap.add_argument("--size", type=int, default=SIZE)
    args = ap.parse_args()
    rgb = Image.open(args.painting).convert("RGB")
    r, _, b = rgb.split()
    # max(R, B) per pixel is the background's share; its complement is the stroke's coverage.
    peak = Image.frombytes("L", rgb.size, bytes(map(max, r.tobytes(), b.tobytes())))
    # A painted background is never quite flat (up to 7 of 255 here): below FLOOR is background,
    # and the ramp above it is stretched back to 0..255 so the strokes keep their weight.
    alpha = Image.eval(peak, lambda v: max(0, min(255, round((255 - v - FLOOR) * 255 / (255 - FLOOR)))))
    # Centred on its strokes and scaled so they fill FILL of the width, as the other marks do.
    left, top, right, bottom = alpha.getbbox()
    strokes = alpha.crop((left, top, right, bottom))
    side = round(strokes.width / FILL)
    square = Image.new("L", (side, side), 0)
    square.paste(strokes, ((side - strokes.width) // 2, (side - strokes.height) // 2))
    black = Image.new("L", square.size, 0)
    Image.merge("RGBA", (black, black, black, square)).resize((args.size, args.size), Image.LANCZOS).save(args.mask, optimize=True)


if __name__ == "__main__":
    main()
