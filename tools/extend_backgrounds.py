"""Act II backdrops (sectors 16-23). The original CC0 source tiles aren't kept in the repo, so
these regrade already-shipped Act I tiles: luminance is re-extracted, the tile is flipped /
rotated (keeps it seamless while hiding the reuse) and remapped through a new 3-stop palette.
Usage: python3 tools/extend_backgrounds.py app/src/main/assets/backgrounds"""
import sys
from PIL import Image, ImageOps, ImageEnhance
d = sys.argv[1]
T = Image.Transpose
# (new index, source index, transform, shadow, mid, highlight, contrast)
S = [
 (16, 3,  T.FLIP_LEFT_RIGHT, (1,8,10),  (15,85,90),   (150,255,230), 1.25),  # abyssal gate
 (17, 1,  T.FLIP_TOP_BOTTOM, (10,4,14), (125,60,125), (215,240,255), 1.2),   # crystal veil
 (18, 6,  T.ROTATE_180,      (4,3,16),  (70,35,150),  (220,200,255), 1.25),  # storm citadel
 (19, 8,  T.FLIP_LEFT_RIGHT, (8,6,6),   (85,70,64),   (255,150,70),  1.3),   # ashen wastes
 (20, 14, T.ROTATE_90,       (1,8,4),   (35,100,65),  (215,255,225), 1.2),   # phantom reach
 (21, 13, T.FLIP_TOP_BOTTOM, (3,0,6),   (130,15,115), (110,240,255), 1.2),   # the singularity
 (22, 10, T.ROTATE_270,      (18,4,0),  (190,75,15),  (255,245,200), 1.25),  # corona blaze
 (23, 0,  T.ROTATE_180,      (3,6,22),  (50,70,155),  (255,215,130), 1.2),   # the final dawn
]
def lerp(a, b, t): return tuple(int(a[i] + (b[i]-a[i])*t) for i in range(3))
for idx, src, tr, sh, mid, hi, con in S:
    im = Image.open(f"{d}/bg_sector_{src:02d}.webp").convert("RGB").transpose(tr)
    lum = ImageOps.autocontrast(ImageOps.grayscale(im), cutoff=(1, 0.3))
    lum = ImageEnhance.Contrast(lum).enhance(con)
    lum = lum.point(lambda v: int(255 * (v / 255) ** 1.25))
    lut = [lerp(sh, mid, v/127.5) if v < 128 else lerp(mid, hi, (v-127.5)/127.5) for v in range(256)]
    out = Image.merge("RGB", [lum.point([c[k] for c in lut]) for k in range(3)])
    out = ImageEnhance.Brightness(out).enhance(0.85)
    out.save(f"{d}/bg_sector_{idx:02d}.webp", "WEBP", quality=80, method=6)
print("done")
