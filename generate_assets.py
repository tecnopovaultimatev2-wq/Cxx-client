import os, json, zlib, struct

def w(p, s):
    os.makedirs(os.path.dirname(p) or '.', exist_ok=True)
    open(p, 'w').write(s)

def png(path, px, W=16, H=16):
    raw = b''.join(b'\x00' + bytes(sum((list(px.get((x, y), (0, 0, 0, 0))) for x in range(W)), [])) for y in range(H))
    def ch(t, d):
        c = struct.pack('>I', len(d)) + t + d
        return c + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'wb').write(b'\x89PNG\r\n\x1a\n' + ch(b'IHDR', struct.pack('>IIBBBBB', W, H, 8, 6, 0, 0, 0))
                           + ch(b'IDAT', zlib.compress(raw)) + ch(b'IEND', b''))

R = 'src/main/resources/'

# China hat texture: amethyst gradient with gold bands
hat = {}
for y in range(16):
    for x in range(16):
        t = y / 15
        c = (int(150 - 50 * t), int(80 - 30 * t), int(210 - 40 * t), 255)
        if y in (3, 4, 10, 11):
            c = (240, 200, 90, 255)
        hat[(x, y)] = c
png(R + 'assets/cxx/textures/item/china_hat.png', hat)

# CS pickaxe texture: dark paracord handle + fade-pattern blade
pk = {}
for i in range(3, 13):
    x, y = i - 1, 16 - i - 1
    pk[(x, y)] = (35, 35, 40, 255) if i % 2 else (210, 90, 20, 255)
    pk[(x + 1, y)] = (20, 20, 24, 255)
arc = [(6,5),(7,4),(8,3),(9,2),(10,2),(11,2),(12,3),(13,4),(13,5),(13,6),(5,6),(4,7)]
for k, (x, y) in enumerate(arc):
    f = k / len(arc)
    pk[(x, y)] = (int(200 - 80 * f), int(210 - 120 * f), int(230 + 20 * f), 255)
for (x, y) in [(8,4),(9,3),(10,3),(11,3),(12,4),(12,5)]:
    pk[(x, y)] = (235, 240, 250, 255)
pk[(7, 6)] = (120, 60, 200, 255)
pk[(6, 7)] = (120, 60, 200, 255)
PK = R + 'resourcepacks/cs_pickaxe/'
png(PK + 'assets/cxx/textures/item/cs_pickaxe.png', pk)

# China hat model: stepped cone
els = []
y = 14.0
for wd in (22, 18, 14, 10, 6, 2):
    h = 1.7
    lo, hi = 8 - wd / 2, 8 + wd / 2
    f = {d: {"uv": [0, 0, 16, 16], "texture": "#0"} for d in ("north", "south", "east", "west", "up", "down")}
    els.append({"from": [lo, y, lo], "to": [hi, y + h, hi], "faces": f})
    y += h
w(R + 'assets/cxx/models/item/china_hat.json', json.dumps(
    {"textures": {"0": "cxx:item/china_hat", "particle": "cxx:item/china_hat"}, "elements": els}, indent=1))
w(R + 'assets/cxx/items/china_hat.json', json.dumps(
    {"model": {"type": "minecraft:model", "model": "cxx:item/china_hat"}}))

# CS pickaxe resource pack (built into the mod)
w(PK + 'assets/cxx/models/item/cs_pickaxe.json', json.dumps(
    {"parent": "minecraft:item/handheld", "textures": {"layer0": "cxx:item/cs_pickaxe"}}))
for m in ("wooden", "stone", "copper", "iron", "golden", "diamond", "netherite"):
    w(PK + f'assets/minecraft/items/{m}_pickaxe.json', json.dumps(
        {"model": {"type": "minecraft:model", "model": "cxx:item/cs_pickaxe"}}))
w(PK + 'pack.mcmeta', json.dumps({"pack": {"description": "CXX CS Pickaxe", "pack_format": 75}}))

# language
w(R + 'assets/cxx/lang/en_us.json', json.dumps({"key.cxx.menu": "Open CXX Menu"}, indent=1))
print("assets generated")
