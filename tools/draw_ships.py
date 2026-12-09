"""Hand-built vector sprites for the late-game ships, in the same flat style as the Kenney
player ships (light hull, grey shading, dark canopy, one team colour + yellow accents).
Each ship is described as RIGHT-half polygons (x >= 0, nose at -y) and mirrored, drawn at
4x then downsampled for clean anti-aliasing. Run from repo root: python3 tools/draw_ships.py"""
from PIL import Image, ImageDraw
OUT = "app/src/main/assets/sprites/"
SS = 4
HULL, HULL_SHADE, WHITE, CANOPY, YELLOW, GREY = (211, 225, 231), (185, 206, 215), (242, 242, 242), (74, 60, 85), (255, 204, 0), (150, 160, 170)

def dark(c, f=0.72): return tuple(int(v * f) for v in c[:3])

class Ship:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.im = Image.new("RGBA", (w * SS, h * SS)); self.d = ImageDraw.Draw(self.im)
        self.cx, self.cy = w * SS / 2, h * SS / 2
    def P(self, pts, mirror=True):
        return [(self.cx + x * SS, self.cy + y * SS) for x, y in pts], \
               [(self.cx - x * SS, self.cy + y * SS) for x, y in pts] if mirror else None
    def poly(self, pts, fill, outline=None, mirror=True, width=1.6, closed_sym=False):
        r, l = self.P(pts, mirror)
        if closed_sym:   # one symmetric polygon: right half then mirrored left half reversed
            full = r + list(reversed(l))
            self.d.polygon(full, fill=fill)
            if outline: self.d.line(full + [full[0]], fill=outline, width=int(width * SS), joint="curve")
            return
        for side in (r, l) if mirror else (r,):
            self.d.polygon(side, fill=fill)
            if outline: self.d.line(side + [side[0]], fill=outline, width=int(width * SS), joint="curve")
    def ellipse(self, x, y, rx, ry, fill, outline=None, mirror=True):
        for sx in ((1, -1) if (mirror and x) else (1,)):
            cx, cy = self.cx + sx * x * SS, self.cy + y * SS
            self.d.ellipse([cx - rx * SS, cy - ry * SS, cx + rx * SS, cy + ry * SS], fill=fill,
                           outline=outline, width=int(1.4 * SS) if outline else 0)
    def rect(self, x, y, w, h, fill, mirror=True):
        for sx in ((1, -1) if (mirror and x) else (1,)):
            cx = self.cx + sx * x * SS
            self.d.rectangle([cx - w / 2 * SS, self.cy + y * SS, cx + w / 2 * SS, self.cy + (y + h) * SS], fill=fill)
    def save(self, name):
        im = self.im.resize((self.w, self.h), Image.LANCZOS)
        im = im.crop(im.getbbox()); im.save(OUT + name + ".png", optimize=True); print(name, im.size)

def engines(s, xs, y, glow):
    for x in xs:
        s.rect(x, y, 7, 6, GREY); s.ellipse(x, y + 8, 3, 3.5, glow)

def spectre():
    C = (150, 80, 230); s = Ship(116, 84)
    # crescent bat-wings sweeping FORWARD to sharp tips
    s.poly([(4, -6), (22, -12), (40, -24), (54, -38), (56, -30), (52, -12), (42, 8), (26, 22), (8, 24)], HULL, dark(HULL_SHADE))
    s.poly([(40, -24), (54, -38), (56, -30), (52, -14), (44, -14)], C, dark(C))          # wingtip colour
    s.poly([(10, 2), (34, -8), (36, -2), (14, 12)], C)                                    # wing stripe
    # missile pods under the wings
    s.rect(26, -10, 6, 16, GREY); s.ellipse(26, -11, 3, 3, (230, 70, 60))
    # narrow spine + tail
    s.poly([(0, -42), (6, -26), (8, -4), (8, 22), (5, 34), (0, 32)], WHITE, dark(HULL_SHADE), closed_sym=True)
    s.poly([(0, -30), (4, -20), (5, 10), (0, 14)], C, closed_sym=True)
    s.ellipse(0, -16, 4.2, 8, CANOPY)
    engines(s, [6], 26, YELLOW)
    s.save("ship_spectre")

def aegis():
    C = (235, 70, 150); s = Ship(100, 96)
    # kite-shield hull with two forward emitter prongs
    s.poly([(0, -24), (10, -26), (14, -42), (22, -40), (24, -20), (40, -4), (42, 12), (30, 30), (12, 40), (0, 42)],
           HULL, dark(HULL_SHADE), closed_sym=True)
    s.poly([(24, -20), (40, -4), (42, 12), (34, 22), (28, 4)], C, dark(C))                # flank armour
    s.poly([(0, 8), (12, 18), (12, 24), (0, 14)], C, closed_sym=True)                     # chevrons, pointing up
    s.poly([(0, 20), (12, 30), (12, 35), (0, 26)], dark(C), closed_sym=True)
    s.poly([(14, -42), (22, -40), (22, -30), (15, -30)], C)                               # prong caps
    s.ellipse(18, -44, 4, 4, (255, 160, 215)); s.ellipse(18, -44, 2, 2, WHITE)            # emitter glow
    s.rect(36, 2, 6, 10, GREY)                                                            # side guns
    s.ellipse(0, -12, 5, 8, CANOPY)
    engines(s, [0, 14], 38, YELLOW)
    s.save("ship_aegis")

def leviathan():
    C = (205, 45, 60); s = Ship(124, 104)
    # wide rear wings
    s.poly([(12, 4), (50, 20), (58, 34), (52, 38), (12, 30)], HULL, dark(HULL_SHADE))
    s.poly([(36, 14), (50, 20), (58, 34), (52, 38), (40, 34)], C, dark(C))
    s.rect(50, 14, 5, 12, GREY)                                                           # wingtip guns
    # forward canards
    s.poly([(10, -26), (26, -18), (26, -12), (10, -14)], HULL_SHADE, dark(HULL_SHADE))
    # long segmented spine
    s.poly([(0, -50), (8, -40), (12, -14), (14, 0), (14, 30), (10, 42), (0, 46)], HULL, dark(HULL_SHADE), closed_sym=True)
    for y in (-30, -10, 10):
        s.poly([(0, y - 2), (11, y + 1), (12, y + 6), (0, y + 4)], C, closed_sym=True)   # armour bands
    for y in (-36, -16, 4):                                                               # dorsal turrets
        s.ellipse(0, y + 8, 5, 5, GREY, dark(GREY)); s.rect(0, y + 1, 2.2, 7, dark(GREY))
    s.ellipse(0, 24, 4.5, 7, CANOPY)
    engines(s, [0, 9], 44, (255, 150, 60))
    s.save("ship_leviathan")

def eclipse():
    C = (60, 220, 200); G = (70, 76, 92); s = Ship(110, 88)
    # flat faceted diamond stealth hull
    s.poly([(0, -42), (52, 24), (32, 22), (20, 32), (0, 24)], G, dark(G, 0.6), closed_sym=True)
    s.poly([(0, -42), (26, -8), (0, 2)], (95, 102, 120), closed_sym=True)                 # lit facet
    for a, b in (((0, 2), (40, 14)), ((26, -8), (32, 22)), ((0, -30), (12, -6))):          # glowing seams
        for sx in (1, -1):
            s.d.line([(s.cx + sx * a[0] * SS, s.cy + a[1] * SS), (s.cx + sx * b[0] * SS, s.cy + b[1] * SS)], fill=C, width=int(1.3 * SS))
    s.poly([(30, 18), (38, 8), (40, 22)], dark(G, 0.8))                                    # tail fins
    s.ellipse(0, -10, 4.5, 9, (40, 120, 120)); s.ellipse(-1.2, -13, 1.6, 3, (160, 255, 240), mirror=False)
    engines(s, [10], 24, C)
    s.save("ship_eclipse")

if __name__ == "__main__":
    spectre(); aegis(); leviathan(); eclipse()
