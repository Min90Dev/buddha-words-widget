# Launcher icon: a soft lotus on a warm circle (drawn, no external art).
import math
from PIL import Image, ImageDraw, ImageFilter
S = 4 * 192
im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(im)
c = S / 2
# warm round background with a subtle radial glow
for r in range(int(S * 0.48), 0, -2):
    t = r / (S * 0.48)
    col = (int(246 - 30 * (1 - t)), int(224 - 40 * (1 - t)), int(190 - 60 * (1 - t)), 255)
    d.ellipse([c - r, c - r, c + r, c + r], fill=col)
def petal(angle, length, width, fill):
    pts = []
    for i in range(0, 61):
        u = i / 60 * math.pi
        x = math.sin(u) * width / 2
        y = -(1 - math.cos(u)) / 2 * length
        pts.append((x, y))
    pts += [(-x, y) for x, y in reversed(pts)]
    a = math.radians(angle)
    base = (c, c + S * 0.16)
    pts = [(base[0] + x * math.cos(a) - y * math.sin(a), base[1] + x * math.sin(a) + y * math.cos(a)) for x, y in pts]
    d.polygon(pts, fill=fill)
for ang, ln, w, f in [(-62, .30, .13, (255, 248, 236, 255)), (62, .30, .13, (255, 248, 236, 255)),
                      (-32, .38, .15, (255, 252, 246, 255)), (32, .38, .15, (255, 252, 246, 255)),
                      (0, .44, .17, (255, 255, 255, 255))]:
    petal(ang, S * ln, S * w, f)
# thin outline for petals
d.arc([c - S * .30, c + S * .10, c + S * .30, c + S * .26], 15, 165, fill=(176, 122, 63, 255), width=int(S * .018))
d.ellipse([c - S * .035, c - S * .30, c + S * .035, c - S * .23], fill=(176, 122, 63, 230))
im = im.resize((192, 192), Image.LANCZOS)
im.save('res/mipmap/ic_launcher.png', optimize=True)
print('icon ok')
