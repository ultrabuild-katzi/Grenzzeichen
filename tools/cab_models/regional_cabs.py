"""Rebuild the regional cab geometry, instrument atlases and chairs (Python 3 + Pillow).

Coordinates are model pixels, from the driver's viewpoint: +x right, -z towards the chair.
The screen bones carry one glass cube, pivoted at its upper left corner for the live renderer.
"""
import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


RES = Path(__file__).resolve().parents[2] / "src" / "main" / "resources"
ASSET = RES / "assets" / "grenzzeichen"
LOOT = RES / "data" / "grenzzeichen" / "loot_tables" / "blocks"
FACES = ("north", "south", "west", "east", "up", "down")
TOP = 14.5
INK = "#e7e5d7"


def write(path, obj):
    path.write_text(json.dumps(obj, ensure_ascii=True, separators=(",", ":")) + "\n", encoding="utf-8")


def vec(values):
    return [round(v, 4) + 0 for v in values]


def label(draw, x, y, text, size=9, color=INK):
    draw.text((x, y), text, fill=color, anchor="mm", font=ImageFont.load_default(size=size))


def polar(r, degrees):
    a = math.radians(degrees)
    return 64 + r * math.sin(a), 64 - r * math.cos(a)


class Atlas:
    def __init__(self, number, colors):
        rng = random.Random(number)
        self.image = Image.new("RGB", (1024, 512), "#29292c")
        self.regions = {}
        self.x = self.y = self.row = 0
        materials = dict(top=colors[0], bank=colors[1], hood=colors[2], case=colors[3],
                         iron=(67, 68, 71), dark=(38, 38, 42), black=(26, 26, 29),
                         grip=(47, 45, 50), steel=(165, 165, 163), lens=(39, 43, 48),
                         red=(157, 47, 47), blue=(52, 97, 150), green=(50, 124, 92),
                         amber=(220, 178, 72), white=(218, 216, 205), yellow=(243, 219, 52))
        for key, rgb in materials.items():
            im = Image.new("RGB", (32, 32))
            im.putdata([tuple(max(0, min(255, v + noise)) for v in rgb)
                        for noise in (rng.choice((-3, -2, -1, 0, 0, 0, 1, 2, 3)) for _ in range(1024))])
            self.tile(key, im)
        for key, vmax in (("tacho", 140 if number == 642 else 180), ("luft", 12), ("zylinder", 10)):
            im = Image.new("RGB", (128, 128), "#252526")
            d = ImageDraw.Draw(im)
            for r, col in ((63, "#171719"), (61, "#777775"), (59, "#313132"), (56, "#17191b"), (54, "#272728")):
                d.ellipse((64-r, 64-r, 64+r, 64+r), fill=col)
            step = 5 if key == "tacho" else .25
            for i in range(round(vmax / step) + 1):
                angle = -135 + 270 * i * step / vmax
                major = i % 4 == 0
                d.line([polar(44 if major else 49, angle), polar(53, angle)], fill=INK, width=2 if major else 1)
                if major:
                    label(d, *polar(36, angle), str(round(i*step)), 9)
            label(d, 64, 94, "km/h" if key == "tacho" else "bar", 10)
            if key != "tacho":
                for angle, col in ((-135+270*5/vmax, "#dcb84f"), (-135+270*(8 if key == "luft" else 0)/vmax, "#c54941")):
                    d.line([polar(12, angle+180), polar(49, angle)], fill=col, width=3)
                d.ellipse((60, 60, 68, 68), fill="#a43432")
            self.tile(key, im)
        for key, color in (("monitor", "#d9d3c8"), ("gold", "#e7c56e"), ("radio", "#adc8c3")):
            im = Image.new("RGB", (180, 122), "#2c2b2e")
            d = ImageDraw.Draw(im)
            for i in range(10):
                x = 26 + 13*i
                for y, txt in ((4, ("*", "S", "i", "St", "v>", "v=", "+", "-", "o", "UD")[i]), (107, str((i+1)%10))):
                    d.rounded_rectangle((x, y, x+11, y+10), 2, outline=color)
                    label(d, x+5.5, y+5, txt, 6, color)
            for x in (8, 160):
                for i, t in enumerate(("C", "^", "v", "<", ">", "E")):
                    y = 18+i*14
                    d.rounded_rectangle((x, y, x+10, y+10), 2, outline=color)
                    label(d, x+5, y+5, t, 7, color)
            for x in (3, 176):
                for y in (4, 117):
                    d.ellipse((x-1, y-1, x+1, y+1), fill="#89868a")
            self.tile(key, im)
        im = Image.new("RGB", (128, 96), "#36363a")
        d = ImageDraw.Draw(im)
        d.rectangle((15, 7, 111, 32), fill="#1e2520", outline="#55574b", width=2)
        d.rectangle((21, 12, 105, 26), fill="#849d64" if number != 440 else "#3c463d")
        for row in range(4):
            for col in range(6):
                x, y = 11 + 17*col, 40 + 12*row
                d.rounded_rectangle((x, y, x+13, y+9), 2, fill="#cac7b1")
                label(d, x+7, y+5, str((row*6+col+1)%10), 7, "#454650")
        self.tile("keypad", im)
        im = Image.new("RGB", (96, 42), "#343537")
        d = ImageDraw.Draw(im)
        for i, (t, col) in enumerate(zip(("55", "70", "85", "B40", "500", "1000"),
                                          ("#4278a0", "#5185af", "#5893be", "#d9d2be", "#ba5148", "#da9b52"))):
            x, y = 4+(i%3)*30, 2+(i//3)*20
            d.rectangle((x, y, x+26, y+16), fill=col)
            label(d, x+13, y+8, t, 11, "#272932")
        self.tile("pzb", im)
        im = Image.new("RGB", (96, 32), "#2f3035")
        d = ImageDraw.Draw(im)
        for i, text in enumerate(("Befehl", "Frei", "Wachsam")):
            label(d, 16+32*i, 17, text, 7)
        self.tile("legends", im)
        im = Image.new("RGB", (100, 25), "#dad8c9")
        label(ImageDraw.Draw(im), 50, 13, "95 80 0 642 221-5", 11, "#292930")
        self.tile("plate642", im)
        im = Image.new("RGB", (32, 32), "#939393")
        d = ImageDraw.Draw(im)
        for i in range(0, 32, 8):
            for j in range(0, 32, 8):
                d.line((i+1, j+4, i+4, j+1), fill="#c0c0bc")
                d.line((i+4, j+5, i+6, j+7), fill="#757577")
        self.tile("tread", im)

    def tile(self, key, im):
        w, h = im.size
        if self.x+w+2 > self.image.width:
            self.y += self.row+2
            self.x = self.row = 0
        assert self.y+h+2 <= self.image.height, key
        self.image.paste(im, (self.x+1, self.y+1))
        self.regions[key] = (self.x+1, self.y+1, w, h)
        self.x += w+2
        self.row = max(self.row, h)

    def uv(self, region):
        if isinstance(region, str):
            x, y, w, h = self.regions[region]
        else:
            name, left, top, right, bottom = region
            x, y, w, h = self.regions[name]
            x, y, w, h = x+left*w, y+top*h, (right-left)*w, (bottom-top)*h
        return {"uv": vec((x, y)), "uv_size": vec((w, h))}


class Bone:
    def __init__(self, cab, name, parent=None, pivot=(0, 0, 0), rotation=None):
        self.cab = cab
        self.o = tuple(p + q for p, q in zip(pivot, parent.o)) if parent else pivot
        self.data = {"name": name, "pivot": vec(self.o)}
        if parent:
            self.data["parent"] = parent.data["name"]
        if rotation:
            self.data["rotation"] = vec(rotation)
        cab.bones.append(self.data)

    def child(self, name, pivot, rotation=None):
        return Bone(self.cab, name, self, pivot, rotation)

    def box(self, x, y, z, w, h, depth, material, *, front=None, top=None, rotation=None, pivot=None):
        assert min(w, h, depth) > 0
        center = (x, y, z)
        size = (w, h, depth)
        uv = {s: self.cab.atlas.uv((front if s == "north" else top if s == "up" else None) or material) for s in FACES}
        c = dict(origin=vec(a+b-s/2 for a, b, s in zip(self.o, center, size)), size=vec(size), uv=uv)
        if rotation:
            c.update(rotation=vec(rotation), pivot=vec(a+b for a, b in zip(self.o, pivot or center)))
        self.data.setdefault("cubes", []).append(c)


def glass(panel, name, x, y, w, h, frame="monitor"):
    panel.box(x, y, -.21, w, h, .38, "black", front=frame)
    sw, sh, z = w*.74, h*.72, -.424
    screen = panel.child("lcd_" + name, (x-sw/2, y+sh/2, z))
    screen.box(sw/2, -sh/2, .01, sw, sh, .02, "lens")


def dial(panel, x, y, r, face):
    # Circular strips keep the rim round even on the angled wings, without a square decal.
    n = 14
    for i in range(n):
        dy = (i+.5)*2/n-1
        half = math.sqrt(1-dy*dy)
        panel.box(x, y-dy*r, -.20, 2*r*half, 2*r/n, .36, "black",
                  front=(face, .5-half/2, i/n, .5+half/2, (i+1)/n))
    if face == "tacho":
        needle = panel.child("tachonadel", (x, y, -.405))
        # Set the idle pointing direction on the cube, leaving the bone's rotation free.
        needle.box(0, r*.39, 0, .085, r*.81, .033, "yellow" if panel.cab.nr == 642 else "white",
                   rotation=(0, 0, -135), pivot=(0, 0, 0))
        needle.box(0, 0, -.024, r*.19, r*.19, .04, "steel")


def toggle(deck, x, z, style="toggle", color="grip"):
    deck.box(x, .065, z, .65, .13, 1.18, "black")
    if style == "button":
        deck.box(x, .185, z, .47, .12, .53, color)
    else:
        deck.box(x, .40, z, .24, .65, .29, color, rotation=(-8, 0, 0))
        deck.box(x, .73, z+.04, .52 if style=="paddle" else .36, .20, .34, color)


def plate(deck, x, z, w, d, material):
    deck.box(x, .019, z, w, .038, d, "iron", top=material)
    for sx in (-1, 1):
        for sz in (-1, 1):
            deck.box(x+sx*(w/2-.16), .045, z+sz*(d/2-.16), .11, .018, .11, "steel")


def lever(deck, name, x, z, length, idle, material="steel", knob="grip"):
    deck.box(x, .07, z, .88, .14, 2.45, "black")
    for sign in (-1, 1):
        deck.box(x+sign*.29, .20, z, .15, .29, 1.64, "iron")
    handle = deck.child(name, (x, .21, z))
    grip = handle.child(name+"_griff", (0, 0, 0), (idle, 0, 0))
    grip.box(0, length/2, 0, .24, length, .25, material)
    grip.box(0, length+.07, 0, .55, .28, .54, knob)
    grip.box(0, length+.22, 0, .67, .30, .65, knob)
    grip.box(0, length+.43, 0, .50, .15, .48, knob)


def receiver(panel, x, y):
    panel.box(x, y, -.5, 4.3, .46, .63, "black")
    for s in (-1, 1):
        panel.box(x+s*1.78, y, -.57, .81, .75, .88, "grip")
    for i in range(12):
        panel.box(x-1.8-i*.07, y-.3-i*.19, -.58-i*.05, .23, .22, .21, "black")


class Cab:
    def __init__(self, nr, profile, colors, depth, hood):
        self.nr, self.profile = nr, profile
        self.bones = []
        self.atlas = Atlas(nr, colors)
        self.root = Bone(self, "fuehrerstand_br_"+str(nr))
        self.shell(depth, hood)
        self.decks, self.panels = [], []
        for i, ((x0, z0), (x1, z1)) in enumerate(zip(profile, profile[1:])):
            yaw = -math.degrees(math.atan2(z1-z0, x1-x0))
            x, z = (x0+x1)/2, (z0+z1)/2
            sec = self.root.child("segment_"+str(i), (x, TOP, z), (0, yaw, 0))
            panel = sec.child("instrumententafel_"+str(i), (0, 0, 0), (-13, 0, 0))
            w = math.hypot(x1-x0, z1-z0)
            panel.box(0, 3, .22, w-.045, 6, .44, "bank")
            self.decks.append(sec)
            self.panels.append(panel)

    def z(self, x):
        for (x0, z0), (x1, z1) in zip(self.profile, self.profile[1:]):
            if x <= x1:
                return z0+(z1-z0)*(x-x0)/(x1-x0)
        raise ValueError(x)

    def shell(self, depth, hood):
        b = self.root.child("pultkoerper", (0, 0, 0))
        # Fill the mitres behind the pitched panels. A continuous nosing hides the ends
        # of the strips along each angled edge of the desktop and sun hood.
        for (a, za), (c, zc) in zip(self.profile, self.profile[1:]):
            n = max(1, math.ceil(abs(zc-za)/.38))
            w = (c-a)/n
            yaw = -math.degrees(math.atan2(zc-za, c-a))
            span = math.hypot(c-a, zc-za)
            for y, dz, h, thick, mat in (
                    (TOP-.60, -depth, 1.22, .92, "top"),
                    (TOP+5.97, 1.015, .85, .92, "hood")):
                b.box((a+c)/2, y, (za+zc)/2+dz, span, h, thick, mat, rotation=(0,yaw,0))
            for i in range(n):
                x = a+(i+.5)*w
                z = self.z(x)
                b.box(x, TOP-.60, z-depth/2+1.12, w, 1.2, depth+2.24, "top")
                b.box(x, TOP-1.26, z-depth/2+.92, w, .16, depth+1.46, "bank")
                b.box(x, TOP+2.78, z+1.56, w, 5.57, 1.22, "bank")
                b.box(x, TOP+5.97, z+1.38+hood/2, w, .83, hood+.73, "hood")
                b.box(x, TOP+5.62, z+1.1, w, .22, .60, "bank")
        b.box(0, .35, .9, 43.5, .7, 11, "iron", top="tread")
        b.box(0, 6.7, 5.8, 43.6, 12.6, 2, "case")
        b.box(0, .79, -.7, 9.4, .18, 8.5, "steel", top="tread")
        for s in (-1, 1):
            # Side cabinets frame the recessed pedal well, rather than a full-width solid block.
            b.box(s*15, 6.85, .55, 14.5, 13.2, 8.9, "case")
            cheek = self.root.child("unterschrank_"+str(s).replace("-", "l"), (s*15.25, 0, -.95), (0, s*17, 0))
            cheek.box(0, 6.9, -2.4, 12.9, 13, 4.85, "case")
            cheek.box(0, 6.7, -4.87, 10.1, 10.5, .11, "iron")
            cheek.box(0, 6.7, -4.96, 9.85, 10.25, .10, "case")
            cheek.box(0, 10.0, -5.06, 1.6, .24, .16, "steel")
            if self.nr == 440:
                for j in range(7):
                    cheek.box(s*2.7, 6+j*.29, -5.05, 2.55-abs(3-j)*.24, .16, .14, "black")
            elif self.nr == 642:
                cheek.box(0, 7.65, -5.08, 6.3, 2.6, .14, "dark")
                for j in range(4):
                    cheek.box(-2.2+j*1.3, 7.7, -5.23, .52, .43, .23, "grip")
            elif s < 0:
                for j in range(6):
                    cheek.box(-2+j%3*1.7, 6+j//3*1.5, -5.15, .92, .8, .36, "black")
            else:
                cheek.box(0, 6.5, -5.08, 4.4, 4.1, .18, "dark")
                cheek.box(.6, 6.6, -5.48, .81, 1, .84, "red")
                cheek.box(.6, 5.7, -5.55, .28, 1.77, .39, "red")
        b.box(0, 1.1, .1, 4.75, .48, 2.2, "black", top="steel")
        b.box(4.0, 1.04, .55, .92, .42, 2.65, "grip")

    def finish(self):
        name = "fuehrerstand_br_"+str(self.nr)
        desc = dict(identifier="geometry."+name, texture_width=1024, texture_height=512,
                    visible_bounds_width=4, visible_bounds_height=3, visible_bounds_offset=[0, .8, 0])
        assert len({b["name"] for b in self.bones}) == len(self.bones)
        write(ASSET/"geo"/(name+".geo.json"), {"format_version":"1.12.0",
              "minecraft:geometry":[{"description":desc, "bones":self.bones}]})
        self.atlas.image.save(ASSET/"textures"/"block"/(name+".png"))


def br403():
    c = Cab(403, [(-23,-4.75),(-14.6,1.10),(-5.1,4.52),(5.1,4.52),(14.6,1.10),(23,-4.75)],
            ((199,195,186),(61,56,54),(205,201,193),(94,90,86)), 7.7, 1.65)
    phone, left, center, right, blank = c.panels
    phone.box(0, 3.9, -.24, 7.1, 2.85, .42, "black", front="radio")
    phone.box(0, 3.9, -.47, 5.2, 1.93, .12, "lens")
    receiver(phone, 0, 1.35)
    glass(left, "zugdaten", 0, 3, 8.6, 5.45)
    # The two portrait displays share a surround; leave a dark mullion between them.
    center.box(0, 3, -.24, 7.85, 5.64, .4, "black")
    for x, name in ((-1.83, "geschwindigkeit"), (1.83, "zugkraft")):
        screen = center.child("lcd_" + name, (x-1.51, 5.31, -.46))
        screen.box(1.51, -2.31, .01, 3.02, 4.62, .02, "lens")
    glass(right, "bremszustand", 0, 3, 8.6, 5.45)
    blank.box(-2.95, 4.25, -.18, .77, .77, .27, "black")
    for i, style in enumerate(("button", "toggle", "paddle")):
        toggle(c.decks[0], -2.45+i*1.25, -2.9, style, "steel")
    for i, name in enumerate(("v_soll", "fahrschalter")):
        x = -.9+2.9*i
        c.decks[1].box(x, .18, -3.93, .78, .36, 2.27, "top")
        lever(c.decks[1], name, x, -3.93, 1.7, 56, "white", "steel")
    toggle(c.decks[1], 2.35, -1.32, "button", "red")
    for i in range(4):
        toggle(c.decks[2], -2.75+i*1.65, -1.72, color="steel")
    for x in (-3.15, 0, 3.15):
        c.decks[2].box(x, .23, -3.02, .52, .45, .79, "white")
    lever(c.decks[3], "bremshebel", -.58, -3.86, 2.25, -12, "white", "steel")
    for d, x, z in ((3,2.4,-2.36),(4,-2.68,-2.6),(4,.15,-3),(4,2.63,-3)):
        toggle(c.decks[d], x, z, "button", "steel")
    c.finish()


def br440():
    c = Cab(440, [(-23,-4.8),(-15,1.15),(-5.3,4.7),(6.1,5.1),(14.6,2.1),(23,-3.7)],
            ((106,91,157),(56,53,75),(76,71,91),(111,110,113)), 6.95, 2.75)
    l, diag, center, key, air = c.panels
    glass(l, "radio", .4, 3, 7.3, 3.8, "radio")
    glass(diag, "grundbild", -.1, 3, 8.65, 5.4)
    center.box(-4.4, 4.15, -.17, 2.0, 1.55, .27, "black", front="pzb")
    for i, col in enumerate(("white","red","blue","amber")):
        center.box(-5.15+i*.55, 1.25, -.18, .48, .47, .30, col)
    dial(center, -1.73, 4.05, 1.48, "tacho")
    center.box(-1.72, 1.3, -.20, 1.0, 1.65, .30, "black")
    for i in range(6):
        center.box(-1.72, .75+.20*i, -.373, .37, .08, .045, "amber" if i<3 else "green")
    glass(center, "ebula", 2.53, 2.94, 6.05, 5.2)
    key.box(0, 3.1, -.30, 5.5, 3.85, .48, "iron", front="keypad")
    dial(air, -2.55, 4.1, 1.32, "luft")
    dial(air, -2.55, 1.45, 1.27, "zylinder")
    air.box(3.55, 4.15, -.27, 1.55, 1.45, .45, "red")
    for j in range(6):
        air.box(.05+(j%2)*1.5, 1.25+j//2*1.13, -.22, .74, .74, .35, "steel")
        air.box(.05+(j%2)*1.5, 1.25+j//2*1.13, -.43, .46, .48, .18, "black")
    for d, w in zip(c.decks, (7.4, 8.7, 10.2, 7.8, 7.2)):
        plate(d, 0, -3.2, w, 4.65, "top")
    for i in range(3):
        toggle(c.decks[1], -3.4+i*1.12, -2.1)
    c.decks[1].box(-2.26, .06, -2.97, 3.6, .05, .57, "top", top="legends")
    lever(c.decks[1], "kombihebel", 2.25, -3.3, 1.95, -2, "grip")
    for i in range(4):
        toggle(c.decks[2], -3.3+i*2.0, -2.1, "paddle" if i%2==0 else "button", "grip" if i%2==0 else "blue")
    for i in range(6):
        toggle(c.decks[3], -2.5+i%3*1.95, -1.9-i//3*1.5, "button", ("white","red","grip")[i%3])
    toggle(c.decks[0], -2, -2.7, "paddle")
    toggle(c.decks[0], 1, -2.7)
    lever(c.decks[4], "bremshebel", 1.4, -3.1, 1.75, 4)
    c.finish()


def br642():
    c = Cab(642, [(-23,-2.8),(-15.1,1.0),(-6.3,4.7),(6.3,4.7),(15.2,1.65),(23,-2.2)],
            ((101,131,163),(79,103,127),(111,142,172),(84,85,87)), 8.25, 3.65)
    l, diag, center, ebula, key = c.panels
    glass(l, "radio", .35, 3.75, 6.7, 3.3, "radio")
    receiver(l, .15, 1.15)
    glass(diag, "tuerstatus", 0, 3.04, 8.25, 5.31, "gold")
    glass(ebula, "ebula", 0, 3.05, 8.3, 5.2, "gold")
    center.box(-3.65, 4.05, -.17, 2.75, 1.48, .26, "black", front="pzb")
    center.box(.22, 4, -.16, 2.82, 2.70, .29, "black")
    dial(center, .22, 4, 1.22, "tacho")
    dial(center, 4.34, 4.20, 1.20, "luft")
    dial(center, 4.34, 1.48, 1.18, "zylinder")
    center.box(-1.7, 1.53, -.22, 7.46, 1.50, .33, "black")
    for i, col in enumerate(("blue","white","red","white","red","green","green")):
        center.box(-4.66+i*.99, 1.53, -.45, .70, .69, .28, col)
    key.box(.3, 3.46, -.26, 5.8, 2.65, .43, "iron", front="keypad")
    key.box(.30, 1.85, -.23, 6.6, .76, .35, "white", front="plate642")
    for i, col in enumerate(("red","green","grip","white","white","red")):
        key.box(-2.5+i, .91, -.20, .60, .54, .30, col)
    for i in range(11):
        toggle(c.decks[2], -5.12+i*1.015, -1.21, "paddle" if i in (0,3,6,9) else "toggle")
    for x in (-3.75, -.13, 3.49):
        c.decks[2].box(x, .31, -3.33, 1.66, .55, 1.22, "grip", rotation=(-9,0,0))
    for i in range(3):
        toggle(c.decks[0], .16+i*1.10, -3.1)
    toggle(c.decks[1], -1, -2.16)
    toggle(c.decks[1], .61, -2.16, "button", "white")
    lever(c.decks[3], "kombihebel", -2.7, -4.8, 1.64, 34, "grip")
    lever(c.decks[4], "bremshebel", -.80, -2.95, 2.12, -11)
    c.decks[4].box(2.15, .29, -4.20, .86, .51, .86, "red")
    c.finish()


def br766():
    c = Cab(766, [(-23,-4.6),(-14.65,1.35),(-5,4.4),(5,4.4),(14.65,1.35),(23,-4.6)],
            ((101,94,134),(60,58,63),(92,86,121),(98,97,96)), 7.15, 1.54)
    l, electrical, mfa, schedule, air = c.panels
    glass(l, "radio", .44, 2.7, 7.75, 3.05, "radio")
    glass(electrical, "elektrik", -.15, 3.08, 8.35, 5.38)
    glass(mfa, "mfa", 0, 3.08, 7.72, 5.38)
    glass(schedule, "ebula", -.20, 3.08, 8.27, 5.38, "gold")
    dial(air, -2.44, 3.15, 1.78, "luft")
    dial(air, 1.12, 4.08, 1.01, "zylinder")
    dial(air, 3.53, 4.08, .97, "luft")
    air.box(2.02, 1.67, -.23, 4.52, 1.65, .35, "iron", front="keypad")
    plate(c.decks[0], 0, -2.85, 7.6, 4.1, "iron")
    plate(c.decks[2], 0, -2.43, 9, 3.0, "iron")
    for i in range(6):
        toggle(c.decks[0], -2.55+i%3*2.18, -1.79-i//3*1.62, "paddle" if i%3==0 else "toggle")
        toggle(c.decks[2], -3.7+i*1.21, -2.0)
    for x in (-2.82, 1.5):
        c.decks[2].box(x, .25, -4.05, 1.19, .45, 1.28, "black")
    toggle(c.decks[2], 3.7, -2.1, "button", "amber")
    lever(c.decks[1], "fahrschalter", 1.55, -3.65, 2.12, 55, "grip")
    lever(c.decks[3], "dynamische_bremse", -.62, -3.51, 2.35, -24)
    lever(c.decks[3], "bremshebel", 1.37, -3.51, 2.41, -24)
    lever(c.decks[4], "zusatzbremse", .1, -3.54, 1.85, -12)
    toggle(c.decks[4], 2.43, -3.45)
    c.finish()


def seat(number):
    fabric = "black_wool" if number == 440 else "br_146_seat_fabric"
    textures = dict(particle="minecraft:block/black_concrete", iron="minecraft:block/gray_concrete",
                    rubber="minecraft:block/black_concrete", cloth=("minecraft:block/" if number==440 else "grenzzeichen:block/")+fabric)
    elements = []

    def part(name, start, end, mat, tilt=0):
        # Vanilla infers UV from absolute block coordinates. A chair taller than one
        # block would read neighbouring atlas sprites on its backrest and headrest.
        dx, dy, dz = [min(16,b-a) for a,b in zip(start,end)]
        faces = {}
        for face in FACES:
            w,h = (dx,dz) if face in ("up","down") else (dx if face in ("north","south") else dz,dy)
            faces[face] = {"texture":"#"+mat, "uv":[0,0,round(w,3),round(h,3)]}
        e = {"name":name, "from":start, "to":end, "faces":faces}
        if tilt:
            e["rotation"] = dict(origin=[8, start[1], (start[2]+end[2])/2], axis="x", angle=tilt)
        elements.append(e)

    part("mounting plate", [3,0,3], [13,1,13], "iron")
    if number == 403:
        textures["plinth"] = "minecraft:block/brown_terracotta"
        part("box pedestal", [1.1,1,1], [14.9,6.6,15], "plinth")
        part("chair slide", [2.4,6.6,2.4], [13.6,8.7,13.6], "rubber")
    elif number == 766:
        part("lower rail", [3,1,3], [13,2.3,13], "rubber")
        for x in (4, 11):
            for z, tilt in ((5,-45), (11,45)):
                part("scissor link", [x,2.2,z-.45], [x+.65,10.6,z+.45], "iron", tilt)
    else:
        part("pedestal", [3.7,1,3.8], [12.3,4.5,12.2], "iron")
        for i in range(4):
            part("suspension", [2.8+i%2*.5,4+i*1.25,3+i%2*.5], [13.2-i%2*.5,5.25+i*1.25,13-i%2*.5], "rubber")
    part("seat pan", [2.1,8.7,2], [13.9,10.4,14], "rubber")
    part("upholstery", [2.3,10.3,2], [13.7,12.5,13.7], "cloth")
    part("backrest", [2.7,12,10.1], [13.3,24.3,13.1], "cloth", 22.5)
    for x in (1,13.25):
        part("armrest hinge", [x,10.3,10.5], [x+1.7,16,12.4], "iron")
        part("armrest", [x,15.2,3], [x+1.7,16.9,12.4], "rubber")
    for x in (5,10):
        part("headrest rod", [x,22.2,15], [x+.55,26.8,15.8], "iron")
    part("headrest", [4,25.9,14.4], [12,30,17.1], "cloth" if number in (403,642) else "rubber")
    write(ASSET/"models"/"block"/f"br_{number}_driver_seat.json", dict(textures=textures,elements=elements))


def registration_assets(nr):
    for new_id, template in ((f"fuehrerstand_br_{nr}", "fuehrerstand_br_442"), (f"br_{nr}_driver_seat", "br_442_driver_seat")):
        for folder in (ASSET/"blockstates", ASSET/"models"/"item", LOOT):
            (folder/(new_id+".json")).write_text((folder/(template+".json")).read_text().replace(template, new_id), encoding="utf-8")


if __name__ == "__main__":
    for build, number in ((br403,403), (br440,440), (br642,642), (br766,766)):
        build()
        seat(number)
        registration_assets(number)
