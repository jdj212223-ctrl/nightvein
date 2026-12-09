#!/usr/bin/env python3
"""
Regenerates every Nightvein asset that isn't code: textures, sounds, and data/asset JSON.

    python3 -m venv .venv && .venv/bin/pip install numpy soundfile
    .venv/bin/python tools/gen_assets.py

Everything is procedural and seeded, so re-running produces identical files.
Item and skill icons are hand-drawn as ASCII pixel art below; everything else is painted with numpy.
soundfile is needed because Minecraft only positions *mono* Ogg Vorbis.
"""
import json
import os
import struct
import zlib

import numpy as np
import soundfile as sf

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
NS = "nightvein"
ASSETS = os.path.join(ROOT, "assets", NS)
DATA = os.path.join(ROOT, "data", NS)
MC_DATA = os.path.join(ROOT, "data", "minecraft")
SR = 22050

SKILLS = ["speed", "dash", "mist_step", "night_vision", "bat_form", "fangs", "regen", "blood_sense", "hypnosis", "sun_ward",
          "shadow_cloak", "blood_lance", "dominate"]
ITEMS = ["blood_bottle", "hawthorn_tincture", "sunlit_tincture", "wooden_stake", "wolfsbane_tincture"]
# Bumped whenever a skill or item is added, so the seeds of what came before never move.
NEW_ITEM_SEED = {"wooden_stake": 20, "wolfsbane_tincture": 21}
NEW_SKILL_SEED = {"shadow_cloak": 60, "blood_lance": 61, "dominate": 62}


def path(*p):
    full = os.path.join(*p)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    return full


def write_json(obj, *p):
    with open(path(*p), "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


# =============================================================================== png

def write_png(img, *p):
    img = np.clip(img, 0, 255).astype(np.uint8)
    h, w, c = img.shape
    if c == 3:
        img = np.concatenate([img, np.full((h, w, 1), 255, np.uint8)], axis=2)
    raw = b"".join(b"\x00" + img[y].tobytes() for y in range(h))

    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    with open(path(*p), "wb") as f:
        f.write(png)


def rng(seed):
    return np.random.default_rng(seed)


def hexc(h):
    return np.array([(h >> 16) & 255, (h >> 8) & 255, h & 255], float)


# =============================================================================== icons

PALETTE = {
    "k": 0x120A0E,  # outline
    "w": 0xF4EEE8,  # highlight / fang
    "s": 0xB8B0B4,  # silver
    "S": 0x6E6468,  # dark silver
    "r": 0xC0182C,  # blood
    "R": 0x6A0A16,  # dark blood
    "p": 0xF0707C,  # pink
    "g": 0xA8A4B0,  # mist
    "G": 0x5C5866,  # dark mist
    "e": 0xCFE6EE,  # glass
    "E": 0x7FA0AE,  # dark glass
    "c": 0x8A5A3A,  # cork
    "l": 0x4C9A3E,  # leaf
    "L": 0x235A22,  # dark leaf
    "n": 0xFFE45C,  # sun
    "N": 0xF09A20,  # sun dark
    "v": 0xB45CFF,  # violet
    "V": 0x5A1E8C,  # dark violet
    "b": 0x2A1E26,  # bat
    "B": 0x4A3442,  # bat light
    "y": 0xFFD23F,  # eye glow
    "o": 0xA0723E,  # wood
    "O": 0x5E3E22,  # dark wood
    "h": 0xD8B88A,  # fresh-cut wood
}

ICONS = {
    "blood_bottle": [
        "",
        "      kkkk",
        "      kcck",
        "      kcck",
        "     keeeek",
        "     keEEek",
        "    keeEEeek",
        "   keerrrrEek",
        "   kerrrrrrEk",
        "   krrpprrrRk",
        "   krprrrrrRk",
        "   krrrrrrrRk",
        "   kRrrrrrRRk",
        "    kRRRRRRk",
        "     kkkkkk",
    ],
    "hawthorn_tincture": [
        "         Ll",
        "      kkkkll",
        "      kcckL",
        "      kcck",
        "     keeeek",
        "     keEEek",
        "    keeEEeek",
        "   keeppppEek",
        "   kepprrppEk",
        "   kppwpppprk",
        "   kpwpprpprk",
        "   kppprrpppk",
        "   kRppppprRk",
        "    kRRRRRRk",
        "     kkkkkk",
    ],
    "sunlit_tincture": [
        "  n         n",
        "   n  kkkk n",
        "      kcck",
        "      kcck",
        "     keeeek",
        "  n  keEEek  n",
        "    keeEEeek",
        "   keennnnEek",
        "   kennwnnnEk",
        "   knwnnnnnNk",
        "   knnnnnnnNk",
        "   knnnnnnNNk",
        "   kNnnnnnNNk",
        "    kNNNNNNk",
        "     kkkkkk",
    ],
    "speed": [
        "",
        "",
        "  kk     kk",
        "  krk    krk",
        "   krk    krk",
        "    krk    krk",
        "     krk    krk",
        "      krk    krk",
        "      krk    krk",
        "     krk    krk",
        "    krk    krk",
        "   krk    krk",
        "  krk    krk",
        "  kk     kk",
    ],
    "dash": [
        "",
        "",
        "",
        "         kk",
        "  RRRR   krk",
        "          krk",
        " rrrrrrrrrrrrk",
        " rrrrrrrrrrrrrk",
        " rrrrrrrrrrrrk",
        "          krk",
        "  RRRR   krk",
        "         kk",
    ],
    "mist_step": [
        "",
        "     gggg",
        "   ggwwwggg",
        "  gwwggggggg",
        "  gwgGGGgggG",
        "   gGG  GggG",
        "        gggG",
        "   ggggggGG",
        "  gwwwgGG",
        " gwggggg   g",
        " gwgGGGGggggG",
        "  gG    GGgG",
        "",
        "   rr  rr",
        "    r   r",
    ],
    "night_vision": [
        "",
        "",
        "",
        "     kkkkkk",
        "   kkwwwwwwkk",
        "  kwwwrrrrwwwk",
        " kwwwrRkkRrwwwk",
        " kwwwrkyykrwwwk",
        " kwwwrkyykrwwwk",
        " kwwwrRkkRrwwwk",
        "  kwwwrrrrwwwk",
        "   kkwwwwwwkk",
        "     kkkkkk",
    ],
    "bat_form": [
        "",
        "",
        "",
        "      b  b",
        " b    bbbb    b",
        " bb   bybyb  bb",
        " bBb  bbbbb bBb",
        " bBBbbbbbbbbBBb",
        " bBBBbbbbbbBBBb",
        "  bBBbbbbbbBBb",
        "  bBb bbbb bBb",
        "   bb  bb  bb",
        "   b        b",
    ],
    "fangs": [
        "",
        "",
        " kkkkkkkkkkkkk",
        " kRrrrrrrrrrRk",
        " krrprrrrrprrk",
        " krwwkrrrkwwrk",
        " kkwwk   kwwkk",
        "   kwwk kwwk",
        "   kwwk kwwk",
        "    kwk kwk",
        "    kwk kwk",
        "     k   k",
        "     r   r",
        "     r",
        "",
    ],
    "regen": [
        "",
        "",
        "   kkk   kkk",
        "  krrrk krrrk",
        " krppwrkrrrrrk",
        " krpwrrrrrrrrk",
        " krrrrrwwrrrrk",
        " krrrrrwwrrrRk",
        "  krrwwwwwwRk",
        "  krrwwwwwwRk",
        "   krrrwwrRk",
        "    krrwwRk",
        "     krRRk",
        "      kRk",
        "       k",
    ],
    "blood_sense": [
        "       R",
        "  R   kRk   R",
        "   R  krk  R",
        "     krrrk",
        "    krrrrrk",
        "R  krrprrrrk  R",
        "   krpprrrrk",
        "  krrprrrrrrk",
        "  krrrrrrrrRk",
        "  krrrrrrrrRk",
        "   krrrrrrRk",
        "   kRrrrrRRk",
        "R   kRRRRRk   R",
        "     kkkkk",
        "  R         R",
    ],
    "hypnosis": [
        "",
        "    vvvvvvv",
        "   v       v",
        "  v  VVVVV  v",
        " v  V     V  v",
        " v V  vvv  V v",
        " v V v   v V v",
        " v V v k v V v",
        " v V v  v  V v",
        " v V  vv   V v",
        " v  V     V  v",
        "  v  VVVVV  v",
        "   v       v",
        "    vvvvvvv",
    ],
    "wooden_stake": [
        "",
        "",
        "             k",
        "            khk",
        "           khok",
        "          kooOk",
        "         kooOk",
        "        kooOk",
        "       kooOk",
        "    kk kooOk",
        "    kSkoOOk",
        "     kSSOk",
        "     kOkSk",
        "    kOOk kk",
        "    kOk",
        "     k",
    ],
    "wolfsbane_tincture": [
        "         vV",
        "      kkkkvv",
        "      kcckV",
        "      kcck",
        "     keeeek",
        "     keEEek",
        "    keeEEeek",
        "   keevvvvEek",
        "   kevvwvvvEk",
        "   kvwvvVvvVk",
        "   kvvvvvvvVk",
        "   kvvVvvvVVk",
        "   kVvvvvvVVk",
        "    kVVVVVVk",
        "     kkkkkk",
    ],
    "shadow_cloak": [
        "      kkkk",
        "     kGGGGk",
        "    kGbbbbGk",
        "    kGbkkbGk",
        "   kGbkykybGk",
        "   kGbkkkkbGk",
        "   kGGbkkbGGk",
        "  kGGGbbbbGGGk",
        "  kGGGGGGGGGGk",
        "  kGGVGGGGVGGk",
        " kGGGVGGGGVGGGk",
        " kGGVGGGGGGVGGk",
        " kGVGGGGGGGGVGk",
        "kGGGGGGGGGGGGGGk",
        "kVGVGVGVGVGVGVGk",
        " k k k k k k k",
    ],
    "blood_lance": [
        "             kk",
        "            kwk",
        "           kprk",
        "          kprRk",
        "         kprRk",
        "        kprRk",
        "       krrRk",
        "  r   krrRk",
        "   r krrRk",
        "    krRk",
        "   krRk r",
        "  krRk",
        " krRk  r",
        " kRk",
        "  k   r",
    ],
    "dominate": [
        "",
        "  n  n  n  n",
        "  nNnNnNnNnN",
        "  NNNNNNNNNN",
        "",
        "   kkkkkkkk",
        "  kvvvvvvvvk",
        " kvvVkkkkVvvk",
        " kvVkrrrrkVvk",
        " kvVkrkkrkVvk",
        " kvVkrrrrkVvk",
        " kvvVkkkkVvvk",
        "  kvvvvvvvvk",
        "   kkkkkkkk",
    ],
    "sun_ward": [
        "  N   n   N",
        "   N  n  N",
        "    nnnnn",
        " N nnkkkkkn N",
        "   nkSssssSk",
        "nnnnkSsrrsSknnnn",
        "   nkSrrrrSk",
        " N nkSrrrrSk  N",
        "    kSsrrsSk",
        "    kkSssSkk",
        "     kkSSkk",
        "   N  kkkk  N",
        "  N    nn    N",
        "       n",
    ],
}


def icon(name, seed):
    rows = ICONS[name]
    assert len(rows) <= 16, name
    img = np.zeros((16, 16, 4), float)
    r = rng(seed)
    top = (16 - len(rows)) // 2
    for y, row in enumerate(rows):
        row = row.rstrip()
        assert len(row) <= 16, (name, row)
        for x, ch in enumerate(row):
            if ch in " .":
                continue
            c = hexc(PALETTE[ch])
            if ch not in "kyn":  # a little grain on surfaces, none on outlines and lights
                c = c + r.normal(0, 4)
            img[top + y, x, :3] = c
            img[top + y, x, 3] = 255
    return img


def drop(fill):
    """9x9 blood drop for the HUD: 'full', 'half' (left half filled), or 'empty' (dark socket)."""
    rows = [
        "    k",
        "   krk",
        "   krk",
        "  krrrk",
        " krprrrk",
        " krprrrk",
        " krrrrRk",
        "  kRRRk",
        "   kkk",
    ]
    img = np.zeros((9, 9, 4), float)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == " ":
                continue
            if fill == "empty" and ch != "k":
                c = (40, 14, 18)
            elif fill == "half" and ch != "k" and x > 4:
                c = (40, 14, 18)
            else:
                c = hexc(PALETTE[ch])
            img[y, x, :3] = c
            img[y, x, 3] = 255
    return img


# =============================================================================== painted textures

def noise(h, w, seed, amp):
    return rng(seed).normal(0, amp, (h, w, 1))


def cloth(h, w, seed, base, amp=4):
    return np.concatenate([np.array(base, float) + noise(h, w, seed, amp), np.full((h, w, 1), 255.0)], axis=2)


def nightwalker():
    """64x64 zombie layout: grey-white skin, black high-collared coat lined in red, eyes left for the glow layer."""
    img = np.zeros((64, 64, 4), float)
    skin = (196, 190, 196)
    img[0:16, 0:32] = cloth(16, 32, 11, skin, 5)
    img[0:8, 8:24] = cloth(8, 16, 12, (24, 18, 22), 3)       # hair on top
    img[8:10, 8:16, :3] = (24, 18, 22)                        # fringe
    img[8:16, 0:8, :3] = img[8:16, 0:8, :3] * 0.94            # right side
    img[8:16, 24:32, :3] = (26, 20, 24)                       # back of head: hair
    img[8:11, 16:24, :3] = (24, 18, 22)                       # left side top
    img[12, 9:11, :3] = (20, 6, 8)                            # eye sockets (lit by the glow layer)
    img[12, 13:15, :3] = (20, 6, 8)
    img[11, 9:11, :3] = (120, 112, 120)                       # heavy brow shadow
    img[11, 13:15, :3] = (120, 112, 120)
    img[14, 10:14, :3] = (110, 24, 32)                        # mouth
    img[15, 10, :3] = (240, 236, 230)                         # fangs
    img[15, 13, :3] = (240, 236, 230)
    # Coat: black, high red-lined collar, silver buttons.
    img[16:32, 16:40] = cloth(16, 24, 13, (20, 14, 18), 3)
    img[20:22, 20:28, :3] = (120, 14, 28)                     # collar lining
    img[20:32, 23:25, :3] = (60, 8, 16)
    for y in (23, 26, 29):
        img[y, 22, :3] = (190, 184, 190)
        img[y, 25, :3] = (190, 184, 190)
    # Arms: coat sleeves, pale hands.
    img[16:32, 40:56] = cloth(16, 16, 14, (22, 16, 20), 3)
    img[29:32, 40:56, :3] = np.array(skin) * 0.95
    img[16:20, 48:56, :3] = np.array(skin) * 0.95             # hand bottoms
    # Legs: dark trousers, boots.
    img[16:32, 0:16] = cloth(16, 16, 15, (30, 24, 30), 3)
    img[28:32, 0:16, :3] = (14, 10, 12)
    img[..., 3] = np.where(img[..., :3].sum(axis=2) > 0, 255, 0)
    write_png(img, ASSETS, "textures", "entity", "nightwalker.png")

    eyes = np.zeros((64, 64, 4), float)
    eyes[12, 9:11] = (255, 40, 50, 255)
    eyes[12, 13:15] = (255, 40, 50, 255)
    write_png(eyes, ASSETS, "textures", "entity", "nightwalker_eyes.png")


def box_uv(img, u, v, w, h, d, colour, seed, amp=4):
    """Fills every face of one model cube (box UV layout) with a grainy colour; returns the front face's origin."""
    img[v:v + d + h, u:u + 2 * d + 2 * w] = cloth(d + h, 2 * d + 2 * w, seed, colour, amp)
    img[v:v + d, u:u + d] = 0                                 # the two unused corners of a box UV
    img[v:v + d, u + d + 2 * w:u + 2 * d + 2 * w] = 0
    return u + d, v + d


def hunter(name="vampire_hunter", coat=(40, 30, 26), leather=(58, 40, 30), hair=(44, 34, 30), lining=(70, 20, 24), beard=None):
    """64x64 illager layout: weathered face, dark leather greatcoat, hawthorn sprig and silver at the collar."""
    img = np.zeros((64, 64, 4), float)
    skin = (190, 150, 118)
    fx, fy = box_uv(img, 0, 0, 8, 10, 8, skin, 31, 5)         # head
    img[0:8, 8:24, :3] = hair                         # hair on top
    img[fy:fy + 3, 0:32, :3] = hair                   # hair all round, low on the brow
    img[fy:fy + 10, 24:32, :3] = hair                 # back of the head
    img[fy + 4, fx + 1:fx + 3, :3] = (236, 232, 226)          # eyes
    img[fy + 4, fx + 5:fx + 7, :3] = (236, 232, 226)
    img[fy + 4, fx + 2, :3] = (40, 70, 60)
    img[fy + 4, fx + 5, :3] = (40, 70, 60)
    img[fy + 3, fx + 1:fx + 3, :3] = (60, 46, 38)             # brows, drawn down
    img[fy + 3, fx + 5:fx + 7, :3] = (60, 46, 38)
    img[fy + 7:fy + 10, fx:fx + 8, :3] = beard if beard else np.array(skin) * 0.72  # stubble, or a beard
    img[fy + 8, fx + 2:fx + 6, :3] = (96, 56, 48)             # mouth, set hard
    img[fy + 5:fy + 7, fx + 6, :3] = (150, 70, 64)            # an old scar
    box_uv(img, 24, 0, 2, 4, 2, np.array(skin) * 0.95, 32, 4)  # nose
    bx, by = box_uv(img, 16, 20, 8, 12, 6, leather, 33, 3)    # body
    img[by:by + 3, bx + 2:bx + 6, :3] = (210, 200, 180)       # shirt at the throat
    img[by + 4, bx + 3:bx + 5, :3] = (200, 200, 210)          # silver
    img[by + 3:by + 6, bx + 4 - 0, :3] = (200, 200, 210)
    cx, cy = box_uv(img, 0, 38, 8, 20, 6, coat, 34, 3)        # greatcoat
    img[cy:cy + 20, cx + 3:cx + 5, :3] = (24, 18, 16)         # where it closes
    img[cy:cy + 2, cx:cx + 8, :3] = lining              # red collar lining
    img[cy + 9, cx:cx + 8, :3] = (20, 14, 12)                 # belt
    for i, x in enumerate((0, 2, 5, 7)):                      # a row of stakes on the belt
        img[cy + 8:cy + 11, cx + x, :3] = (200, 160, 100) if i % 2 else (176, 130, 76)
    img[cy + 1, cx + 6, :3] = (90, 150, 60)                   # hawthorn sprig on the lapel
    img[cy + 2, cx + 6, :3] = (190, 30, 40)
    box_uv(img, 44, 22, 4, 8, 4, coat, 35, 3)                 # crossed arms (unused while it aims)
    box_uv(img, 40, 38, 8, 4, 4, coat, 36, 3)
    ax, ay = box_uv(img, 40, 46, 4, 12, 4, coat, 37, 3)       # arms: sleeves, gloved hands
    img[ay + 9:ay + 12, 40:56, :3] = (30, 22, 18)
    box_uv(img, 0, 22, 4, 12, 4, (46, 40, 38), 38, 3)         # legs
    img[22 + 4 + 8:22 + 16, 0:16, :3] = (24, 18, 14)          # boots
    write_png(img, ASSETS, "textures", "entity", name + ".png")


def werewolf():
    """64x64 zombie layout, but nothing human left: grey-brown fur, a long dark muzzle, fangs, torn trousers, claws."""
    img = np.zeros((64, 64, 4), float)
    fur = (84, 72, 64)
    dark = (46, 38, 34)
    light = (132, 120, 108)
    fx, fy = 8, 8
    img[0:16, 0:32] = cloth(16, 32, 81, fur, 9)
    img[0:8, 8:24, :3] = np.array(dark) + noise(8, 16, 82, 6)[..., 0:1]   # top of the head
    img[8:16, 24:32, :3] = np.array(dark) + noise(8, 8, 83, 6)[..., 0:1]  # back of the head
    img[fy:fy + 3, fx:fx + 8, :3] = dark                         # heavy brow ridge
    img[fy + 3, fx + 1:fx + 3, :3] = (20, 14, 10)                # eye sockets (the glow layer lights them)
    img[fy + 3, fx + 5:fx + 7, :3] = (20, 14, 10)
    img[fy + 4:fy + 8, fx + 2:fx + 6, :3] = light               # the muzzle
    img[fy + 4, fx + 3:fx + 5, :3] = (24, 18, 18)               # nose
    img[fy + 6, fx + 1:fx + 7, :3] = (70, 20, 24)               # mouth
    img[fy + 7, fx + 2, :3] = img[fy + 7, fx + 5, :3] = (236, 230, 220)   # fangs
    img[fy + 6, fx + 1, :3] = img[fy + 6, fx + 6, :3] = (236, 230, 220)
    # Hat layer: tufts of fur around the head and two ears on top.
    hat = np.zeros((16, 32, 4), float)
    r = rng(84)
    for y in range(8, 16):
        for x in range(32):
            if r.random() < 0.35 and not (40 - 32 <= x < 48 - 32 and y >= 11):   # keep the face clear
                hat[y, x, :3] = np.array(fur) * (0.7 + 0.5 * r.random())
                hat[y, x, 3] = 255
    for ex in (1, 6):                                                # ears on the top face
        hat[1:4, 8 + ex:10 + ex, :3] = dark
        hat[1:4, 8 + ex:10 + ex, 3] = 255
    img[0:16, 32:64] = hat
    # Body: fur, a paler chest, rags of a shirt.
    img[16:32, 16:40] = cloth(16, 24, 85, fur, 9)
    img[21:28, 21:27, :3] = light
    img[29:32, 20:28, :3] = (96, 70, 50)
    # Arms: fur, black claws.
    img[16:32, 40:56] = cloth(16, 16, 86, fur, 9)
    img[30:32, 40:56, :3] = (20, 16, 14)
    img[16:20, 48:56, :3] = (20, 16, 14)
    # Legs: torn trousers over fur.
    img[16:32, 0:16] = cloth(16, 16, 87, (52, 50, 70), 5)
    for x in range(16):
        tear = 24 + int(rng(88 + x).integers(0, 5))
        img[tear:32, x, :3] = np.array(fur) + rng(89 + x).normal(0, 8)
    img[..., 3] = np.where(img[..., :3].sum(axis=2) > 0, 255, img[..., 3])
    img[0:16, 32:64, 3] = hat[..., 3]
    write_png(img, ASSETS, "textures", "entity", "werewolf.png")
    eyes = np.zeros((64, 64, 4), float)
    eyes[fy + 3, fx + 1:fx + 3] = (255, 196, 40, 255)
    eyes[fy + 3, fx + 5:fx + 7] = (255, 196, 40, 255)
    write_png(eyes, ASSETS, "textures", "entity", "werewolf_eyes.png")


def coffin_textures():
    """Coffin block faces: black-stained planks, silver trim, a cross on the lid at the head."""
    def planks(seed):
        img = cloth(16, 16, seed, (44, 26, 24), 3)
        for y in (0, 5, 10, 15):
            img[y, :, :3] *= 0.6
        r = rng(seed + 1)
        for _ in range(10):
            y, x = r.integers(0, 16), r.integers(0, 14)
            img[y, x:x + 3, :3] *= 0.82
        return img

    top = planks(71)
    top[:, 0, :3] = top[:, 15, :3] = (150, 146, 156)
    write_png(top, ASSETS, "textures", "block", "coffin_top.png")
    head = top.copy()
    head[3:13, 7:9, :3] = (196, 192, 204)
    head[5:7, 4:12, :3] = (196, 192, 204)
    head[3:13, 9, :3] = (110, 106, 116)
    write_png(head, ASSETS, "textures", "block", "coffin_head_top.png")
    side = planks(72)
    side[0, :, :3] = side[15, :, :3] = (150, 146, 156)
    side[1, :, :3] = (90, 14, 24)                             # red lining just showing under the lid
    write_png(side, ASSETS, "textures", "block", "coffin_side.png")


def logo():
    n = 128
    yy, xx = np.mgrid[0:n, 0:n]
    img = np.zeros((n, n, 4), float)
    img[..., :3] = (12, 6, 10)
    img[..., 3] = 255
    r = rng(5)
    img[..., :3] += r.normal(0, 3, (n, n, 1))
    # A moon behind it all.
    moon = np.sqrt((xx - 64) ** 2 + (yy - 56) ** 2)
    img[moon < 44, :3] = (64, 24, 34)
    img[moon < 40, :3] = (98, 30, 44)
    # A vein running down through the middle, branching.
    def vein(x0, y0, dx, length, width, seed):
        rr = rng(seed)
        x = x0
        for y in range(y0, min(n, y0 + length)):
            x += dx + rr.normal(0, 0.6)
            xi = int(round(x))
            img[y, max(0, xi - width):min(n, xi + width + 1), :3] = (200, 20, 40)
            img[y, max(0, xi - width - 1):max(0, xi - width), :3] = (90, 8, 20)
    vein(64, 0, 0, 128, 2, 7)
    vein(64, 40, -0.6, 50, 1, 8)
    vein(64, 60, 0.7, 45, 1, 9)
    # Two fangs at the bottom.
    for fx in (46, 82):
        for i in range(22):
            w = max(0, 6 - i // 4)
            img[100 - 22 + i, fx - w:fx + w + 1, :3] = (236, 230, 226)
    write_png(img, ROOT, "nightvein_logo.png")


# =============================================================================== sounds

def t(sec):
    return np.arange(int(sec * SR)) / SR


def env(n, attack=0.01, release=0.2):
    e = np.ones(n)
    a = max(1, int(attack * SR))
    r = max(1, int(release * SR))
    e[:a] = np.linspace(0, 1, a)
    e[-r:] *= np.linspace(1, 0, r)
    return e


def lowpass(x, k):
    """One-pole low pass, k in (0, 1]: smaller is darker."""
    y = np.zeros_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc += k * (v - acc)
        y[i] = acc
    return y


def highpass(x, k):
    return x - lowpass(x, k)


def sweep(f0, f1, sec, shape="sine"):
    f = np.geomspace(f0, f1, int(sec * SR))
    ph = 2 * np.pi * np.cumsum(f) / SR
    if shape == "saw":
        return 2 * ((ph / (2 * np.pi)) % 1) - 1
    return np.sin(ph)


def norm(x, peak=0.8):
    m = np.max(np.abs(x)) or 1
    return x / m * peak


def save(name, x, peak=0.8):
    sf.write(path(ASSETS, "sounds", name + ".ogg"), norm(x, peak).astype(np.float32), SR, format="OGG", subtype="VORBIS")


def thump(f0, sec, decay):
    tt = t(sec)
    return sweep(f0, f0 * 0.6, sec) * np.exp(-tt * decay)


def pad(x, sec):
    return np.concatenate([x, np.zeros(int(sec * SR))])


def mix(*parts):
    n = max(len(p) for p in parts)
    out = np.zeros(n)
    for p in parts:
        out[:len(p)] += p
    return out


def sounds():
    r = rng(100)
    # Lub-dub.
    beat = pad(thump(62, 0.16, 26), 0.06)
    save("heartbeat", np.concatenate([beat, thump(54, 0.2, 22), np.zeros(int(0.1 * SR))]), 0.9)

    # Teeth going in: a sharp crunch, then something wet.
    crunch = highpass(r.normal(0, 1, int(0.07 * SR)), 0.4) * env(int(0.07 * SR), 0.002, 0.05)
    wet = lowpass(r.normal(0, 1, int(0.35 * SR)), 0.05) * np.sin(2 * np.pi * 7 * t(0.35)) ** 2 * env(int(0.35 * SR), 0.03, 0.2)
    save("bite", np.concatenate([crunch, wet * 0.8]))

    # Turned: a swell from nothing that ends in one heavy heartbeat that doesn't come back.
    sec = 2.2
    drone = (sweep(40, 80, sec) + 0.5 * sweep(60, 121, sec, "saw") * 0.3) * np.linspace(0, 1, int(sec * SR)) ** 2
    swell = lowpass(r.normal(0, 1, int(sec * SR)), 0.08) * np.linspace(0, 1, int(sec * SR)) ** 3
    save("turned", np.concatenate([drone * 0.7 + swell * 0.6, thump(48, 0.9, 5) * 1.4]))

    # Cure: a bright chord blooming open.
    tt = t(1.6)
    chord = sum(np.sin(2 * np.pi * f * tt) for f in (523, 659, 784, 1046)) * env(len(tt), 0.3, 0.9)
    save("cure", chord + 0.2 * highpass(r.normal(0, 1, len(tt)), 0.5) * env(len(tt), 0.5, 0.8), 0.6)

    # Dash: a band of air sweeping past.
    n = int(0.35 * SR)
    air = r.normal(0, 1, n)
    sweep_k = np.geomspace(0.02, 0.5, n)
    acc, out = 0.0, np.zeros(n)
    for i in range(n):
        acc += sweep_k[i] * (air[i] - acc)
        out[i] = acc
    save("dash", out * env(n, 0.02, 0.2))

    # Mist: a long soft hiss.
    n = int(0.9 * SR)
    save("mist", highpass(r.normal(0, 1, n), 0.3) * env(n, 0.15, 0.6), 0.5)

    # Hypnotize: two sines beating slowly against each other, sinking.
    tt = t(1.4)
    save("hypnotize", (sweep(330, 220, 1.4) + sweep(334, 223, 1.4)) * env(len(tt), 0.2, 0.6), 0.6)

    # Bat: wings, fast.
    tt = t(0.5)
    save("bat", lowpass(r.normal(0, 1, len(tt)), 0.2) * (0.5 + 0.5 * np.sign(np.sin(2 * np.pi * 22 * tt))) * env(len(tt), 0.01, 0.2))

    # Tackle: a body hitting a body.
    click = highpass(r.normal(0, 1, int(0.02 * SR)), 0.5)
    save("tackle", mix(np.concatenate([click, np.zeros(int(0.3 * SR))]) * 0.5, thump(90, 0.32, 12) * 1.2), 0.9)

    # Bloodrush: chrome spinning up on a heartbeat.
    tt = t(0.8)
    spin = sweep(80, 640, 0.8, "saw") * 0.3 * env(len(tt), 0.05, 0.3)
    save("bloodrush", mix(lowpass(spin, 0.2), pad(thump(60, 0.16, 26), 0.6) * 0.8), 0.7)

    # Crash: everything winding down at once.
    tt = t(1.1)
    save("crash", lowpass(sweep(400, 40, 1.1, "saw"), 0.15) * env(len(tt), 0.01, 0.6) + thump(50, 1.1, 4) * 0.6, 0.8)

    # Nightwalker: breath through teeth.
    def breath(sec, seed, f):
        rr = rng(seed)
        n = int(sec * SR)
        x = lowpass(highpass(rr.normal(0, 1, n), 0.15), 0.35) * (0.5 + 0.5 * np.sin(np.pi * np.linspace(0, 1, n)))
        return x + 0.25 * np.sin(2 * np.pi * f * t(sec)) * env(n, sec * 0.3, sec * 0.4)
    save("nightwalker_ambient", breath(1.3, 201, 90), 0.5)
    save("nightwalker_hurt", np.concatenate([highpass(r.normal(0, 1, int(0.06 * SR)), 0.5) * 0.6, breath(0.35, 202, 140)]), 0.7)
    save("nightwalker_death", breath(1.8, 203, 70) * np.linspace(1, 0.2, int(1.8 * SR)) + sweep(160, 50, 1.8) * 0.3 * env(int(1.8 * SR), 0.1, 1), 0.7)


def new_sounds():
    """Added in 0.2.0, with their own generator, so the older sounds stay byte for byte as they were."""
    r = rng(300)
    # Hunting horn, far off: a low brass note that bends up and holds.
    sec = 2.4
    tt = t(sec)
    f = 98 * (1 + 0.06 * np.minimum(tt / 0.25, 1)) * (1 + 0.004 * np.sin(2 * np.pi * 5 * tt))
    ph = 2 * np.pi * np.cumsum(f) / SR
    brass = sum(np.sin(k * ph) / k ** 0.8 for k in range(1, 9))
    horn = lowpass(brass, 0.12) * env(len(tt), 0.18, 0.9)
    save("hunt_horn", horn + 0.04 * lowpass(r.normal(0, 1, len(tt)), 0.02), 0.8)

    # Blood lance: a wet crack, then something thrown hard.
    n = int(0.45 * SR)
    snap = highpass(r.normal(0, 1, int(0.03 * SR)), 0.6)
    whoosh = lowpass(r.normal(0, 1, n), 0.25) * np.exp(-t(0.45) * 7)
    save("blood_lance", mix(snap * 0.7, whoosh, sweep(700, 120, 0.45) * 0.25 * np.exp(-t(0.45) * 9)), 0.85)

    # Stake: wood going in.
    save("stake", mix(thump(140, 0.25, 18) * 1.1, np.concatenate([np.zeros(int(0.02 * SR)), highpass(r.normal(0, 1, int(0.06 * SR)), 0.3) * 0.5])), 0.9)

    # Coffin lid: old wood dragged over wood.
    n = int(1.0 * SR)
    grain = lowpass(r.normal(0, 1, n), 0.06) * (0.6 + 0.4 * np.sin(2 * np.pi * 13 * t(1.0)) ** 2)
    save("coffin", grain * env(n, 0.05, 0.3) + 0.3 * sweep(90, 70, 1.0) * env(n, 0.1, 0.4), 0.7)

    # Thrall: the hypnosis note, dropping into something that obeys.
    tt = t(1.0)
    save("dominate", (sweep(220, 110, 1.0) + sweep(223, 111, 1.0) + 0.5 * sweep(110, 55, 1.0, "saw") * 0.3) * env(len(tt), 0.05, 0.5), 0.6)

    # Werewolf howl: a rising, wavering tone with a rough edge, held, then falling away.
    sec = 2.6
    tt = t(sec)
    contour = np.interp(tt, [0, 0.4, 1.8, 2.6], [260, 520, 500, 300])
    f = contour * (1 + 0.012 * np.sin(2 * np.pi * 6 * tt))
    ph = 2 * np.pi * np.cumsum(f) / SR
    tone = np.sin(ph) + 0.35 * np.sin(2 * ph) + 0.15 * np.sin(3 * ph)
    breathy = highpass(r.normal(0, 1, len(tt)), 0.3) * 0.12
    save("howl", (tone + breathy) * env(len(tt), 0.3, 0.9), 0.7)

    # Growl: low, rough, pulsing.
    def growl(sec, seed, f0):
        rr = rng(seed)
        n = int(sec * SR)
        rough = lowpass(rr.normal(0, 1, n), 0.05) * (0.6 + 0.4 * np.sign(np.sin(2 * np.pi * 28 * t(sec))))
        return rough + 0.5 * sweep(f0, f0 * 0.8, sec, "saw") * 0.4
    save("werewolf_growl", lowpass(growl(1.2, 401, 70), 0.2) * env(int(1.2 * SR), 0.1, 0.4), 0.7)
    save("werewolf_hurt", np.concatenate([highpass(r.normal(0, 1, int(0.04 * SR)), 0.5) * 0.5,
                                          sweep(700, 380, 0.3) * env(int(0.3 * SR), 0.01, 0.2) + 0.3 * growl(0.3, 402, 120)]), 0.7)
    save("werewolf_death", (sweep(420, 120, 1.6) + 0.4 * growl(1.6, 403, 60)) * env(int(1.6 * SR), 0.05, 1.0), 0.7)

    # Transformation: bones cracking over a swelling growl.
    n = int(1.4 * SR)
    cracks = np.zeros(n)
    for at in (0.1, 0.25, 0.33, 0.52, 0.7, 0.78, 0.95):
        i = int(at * SR)
        c = highpass(r.normal(0, 1, int(0.025 * SR)), 0.6) * np.linspace(1, 0, int(0.025 * SR))
        cracks[i:i + len(c)] += c
    save("transform", cracks + lowpass(growl(1.4, 404, 55), 0.15) * np.linspace(0.2, 1, n) ** 2 * 0.8, 0.85)

    # Shadow cloak: a breath pulled in, and gone.
    n = int(0.6 * SR)
    save("cloak", lowpass(highpass(r.normal(0, 1, n), 0.2), 0.3) * np.linspace(1, 0, n) ** 2 * env(n, 0.08, 0.1), 0.5)


SUBTITLES = {
    "bite": "Teeth sink in", "heartbeat": "Heart pounds", "turned": "Something dies and doesn't", "cure": "Blood runs warm again",
    "dash": "Vampire dashes", "mist": "Mist hisses", "hypnotize": "A will gives way", "bat": "Wings flutter",
    "tackle": "Something hits the floor", "bloodrush": "Chrome drinks", "crash": "Chrome runs dry",
    "nightwalker_ambient": "Nightwalker breathes", "nightwalker_hurt": "Nightwalker hisses", "nightwalker_death": "Nightwalker crumbles",
    "hunt_horn": "A hunting horn, far off", "blood_lance": "Blood lance flies", "stake": "Stake goes in", "coffin": "Coffin lid scrapes",
    "dominate": "A will is taken", "cloak": "Shadows close",
    "howl": "Something howls", "werewolf_growl": "Werewolf growls", "werewolf_hurt": "Werewolf yelps",
    "werewolf_death": "Werewolf dies", "transform": "Bones crack and reshape",
}


def sounds_json():
    write_json({k: {"subtitle": f"subtitles.{NS}.{k}", "sounds": [f"{NS}:{k}"]} for k in SUBTITLES}, ASSETS, "sounds.json")


# =============================================================================== models

def models():
    for name in ITEMS:
        write_json({"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}}, ASSETS, "models", "item", name + ".json")
    write_json({"parent": "minecraft:item/template_spawn_egg"}, ASSETS, "models", "item", "nightwalker_spawn_egg.json")
    write_json({"parent": "minecraft:item/template_spawn_egg"}, ASSETS, "models", "item", "vampire_hunter_spawn_egg.json")
    write_json({"parent": "minecraft:item/template_spawn_egg"}, ASSETS, "models", "item", "hunter_captain_spawn_egg.json")
    write_json({"parent": "minecraft:item/template_spawn_egg"}, ASSETS, "models", "item", "werewolf_spawn_egg.json")
    write_json({"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/wooden_stake"}}, ASSETS, "models", "item", "wooden_stake.json")
    coffin_models()


def coffin_models():
    """Two blocks long, like a bed. Each half is one box; the head half's lid has the cross."""
    def half(name, top):
        face = {"texture": "#side"}
        write_json({
            "parent": "minecraft:block/block",
            "textures": {"particle": f"{NS}:block/coffin_side", "side": f"{NS}:block/coffin_side", "top": f"{NS}:block/{top}"},
            "elements": [{
                "from": [1, 0, 0], "to": [15, 9, 16],
                "faces": {
                    "up": {"texture": "#top"}, "down": dict(face), "east": dict(face), "west": dict(face),
                    "north": dict(face, cullface="north") if name == "coffin_foot" else dict(face),
                    "south": dict(face) if name == "coffin_foot" else dict(face, cullface="south"),
                },
            }],
        }, ASSETS, "models", "block", name + ".json")
    half("coffin_head", "coffin_head_top")
    half("coffin_foot", "coffin_top")
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in rot.items():
        for part in ("head", "foot"):
            m = {"model": f"{NS}:block/coffin_{part}"}
            if y:
                m["y"] = y
            variants[f"facing={facing},part={part}"] = m
    write_json({"variants": variants}, ASSETS, "blockstates", "coffin.json")
    write_json({"parent": f"{NS}:block/coffin_head", "display": {
        "gui": {"rotation": [30, 160, 0], "translation": [0, 2, 0], "scale": [0.6, 0.6, 0.6]},
    }}, ASSETS, "models", "item", "coffin.json")


# =============================================================================== lang

SKILL_TEXT = {
    "speed": ("Unnatural Speed", "Passive", ["+12% speed.", "+24% speed.", "+40% speed. Fast enough to tackle things you run into."]),
    "dash": ("Dash", "Press R", ["Throw yourself forward. Anything you hit gets tackled. 1 blood.", "Further, and back sooner."]),
    "mist_step": ("Mist Step", "Press G", ["Become mist for a moment and reappear up to 8 blocks ahead. 2 blood.", "14 blocks, and you drift straight through walls."]),
    "night_vision": ("Night Eyes", "Press N to toggle", ["See in the dark. Free."]),
    "bat_form": ("Bat Form", "Press B to toggle", ["Become a bat: small and flying, but you can't fight or dig. Costs blood the whole time. The sun knocks you out of it.", "Faster flight, half the cost."]),
    "fangs": ("Fangs", "Bite with V", ["Bites hit harder, drink more, and heal you a little.", "Harder, more, more.", "Your bite is a weapon now."]),
    "regen": ("Regeneration", "Passive, costs blood", ["Heal every 4 seconds while you have blood.", "Every 2.5 seconds.", "Every 1.5 seconds."]),
    "blood_sense": ("Blood Sense", "Press C to toggle", ["Feel every heartbeat within 16 blocks, through walls. Red: blood. Grey: nothing inside at all. Purple: your own kind.", "32 blocks."]),
    "hypnosis": ("Hypnosis", "Press X while looking at something", ["Hold a mob still for 5 seconds; players get dizzy and slow. 2 blood.", "10 seconds, shorter cooldown."]),
    "sun_ward": ("Sun Ward", "Passive", ["The sun burns you less often.", "The sun no longer burns, it only weakens. Bat form survives it.", "The sun means nothing to you now."]),
    "shadow_cloak": ("Shadow Cloak", "Press H to toggle", ["In the dark you can't be seen. Biting or striking shows you for a moment. Costs a little blood.", "Even dim light hides you, and anything chasing you from more than 4 blocks off loses you."]),
    "blood_lance": ("Blood Lance", "Press Z", ["Throw a lance of your own blood up to 24 blocks: 6 damage. 2 blood.", "10 damage, and some of it comes back to you."]),
    "dominate": ("Dominate", "Hypnotise a mob to take it", ["A mob you hypnotise wakes up as your thrall for 30 seconds: it follows you and fights what you fight.", "60 seconds, and up to three thralls at once."]),
}


def lang():
    L = {
        "itemGroup.nightvein": "Nightvein",
        "item.nightvein.blood_bottle": "Bottle of Blood",
        "item.nightvein.blood_bottle.desc": "Vampires: +5 blood. Anyone else: regret.",
        "item.nightvein.hawthorn_tincture": "Hawthorn Tincture",
        "item.nightvein.hawthorn_tincture.desc": "Stops the turning, if you drink it in time.",
        "item.nightvein.sunlit_tincture": "Sunlit Tincture",
        "item.nightvein.sunlit_tincture.desc": "Cures a vampire. Drink it standing in full sun, and hold on.",
        "item.nightvein.nightwalker_spawn_egg": "Nightwalker Spawn Egg",
        "item.nightvein.vampire_hunter_spawn_egg": "Vampire Hunter Spawn Egg",
        "item.nightvein.wooden_stake": "Wooden Stake",
        "item.nightvein.wooden_stake.desc": "Triple damage against vampires, and a staked vampire can't heal, mist or fly for a few seconds.",
        "block.nightvein.coffin": "Coffin",
        "block.nightvein.coffin.desc": "Vampires: sleep in it by day to wake at dusk. Sunlight can't reach you in it.",
        "block.nightvein.coffin.human": "You're not dead. Not yet.",
        "block.nightvein.coffin.night": "Too restless to lie down at night. The night is for hunting.",
        "entity.nightvein.nightwalker": "Nightwalker",
        "entity.nightvein.vampire_hunter": "Vampire Hunter",
        "entity.nightvein.hunter_captain": "Hunter Captain",
        "entity.nightvein.werewolf": "Werewolf",
        "item.nightvein.werewolf_spawn_egg": "Werewolf Spawn Egg",
        "item.nightvein.wolfsbane_tincture": "Wolfsbane Tincture",
        "item.nightvein.wolfsbane_tincture.desc": "Cures lycanthropy. Not under a full moon: the moon won't let go.",
        "key.nightvein.transform": "Werewolf: change shape",
        "hud.nightvein.wolf": "WOLF",
        "hud.nightvein.moonbound": "FULL MOON",
        "screen.nightvein.lycan": "Werewolf. The vampire's thirst can't take you now. J to change shape; in wolf form, R to leap and X to howl.",
        "msg.nightvein.lycan.bitten": "Teeth, and a wolf's breath. Something in your blood is answering the moon. (A Wolfsbane Tincture might still help.)",
        "msg.nightvein.lycan.hint": "You're a werewolf. Press J to change shape; the full moon will change you whether you like it or not.",
        "msg.nightvein.lycan.moon": "The full moon drags you into the wolf",
        "msg.nightvein.lycan.dawn": "The moon lets you go",
        "msg.nightvein.lycan.starving": "Too hungry to hold the shape",
        "msg.nightvein.lycan.hungry": "You're too hungry to change",
        "msg.nightvein.lycan.moonbound": "The moon holds you in this shape until dawn",
        "msg.nightvein.lycan.no_items": "Paws can't use that",
        "msg.nightvein.lycan.cured": "The wolf in your blood goes quiet. For good.",
        "msg.nightvein.lycan.moon_wont": "Under a full moon? The wolf just laughs.",
        "msg.nightvein.wolf_blood": "Wolf's blood. It burns going down.",
        "msg.nightvein.dead_blood": "Your blood is dead. The curse has nothing to take hold of.",
        "item.nightvein.hunter_captain_spawn_egg": "Hunter Captain Spawn Egg",
        "entity.nightvein.fledgling": "%s's Fledgling",
        "msg.nightvein.sired": "It gets back up. It's yours now.",
        "msg.nightvein.sired.full": "It doesn't get back up. You can't hold more than %s fledglings.",
        "msg.nightvein.fledgling.stay": "Your fledgling waits here",
        "msg.nightvein.fledgling.follow": "Your fledgling follows you",
        "msg.nightvein.unseen": "Nobody saw a thing",
        "msg.nightvein.captain": "A captain leads them. They mean it this time.",
        "death.attack.nightvein.blood_lance": "%1$s was run through with blood",
        "death.attack.nightvein.blood_lance.player": "%1$s was run through with %2$s's blood",
        "key.nightvein.blood_lance": "Blood Lance",
        "key.nightvein.shadow_cloak": "Shadow Cloak",
        "hud.nightvein.cloaked": "UNSEEN",
        "hud.nightvein.staked": "STAKED",
        "hud.nightvein.thralls": "Thralls: %s",
        "screen.nightvein.infamy": "Infamy: %s",
        "screen.nightvein.infamy.hunted": "Infamy: %s  (they're coming for you)",
        "msg.nightvein.hunt": "A horn, far off. Torches on the horizon. Someone is hunting you.",
        "msg.nightvein.hunters_leave": "The hunters melt away with the dawn.",
        "msg.nightvein.staked": "Wood through the chest. You can't heal, mist or fly!",
        "msg.nightvein.thrall": "Its will is yours now",
        "msg.nightvein.thrall.free": "Your thrall's eyes clear",
        "msg.nightvein.cloak.on": "You draw the dark around you",
        "msg.nightvein.cloak.off": "You step out of the shadows",
        "msg.nightvein.hypnosis.hunter": "Hawthorn on its collar. Your eyes slide right off",
        "msg.nightvein.lance.miss": "Your blood splashes on the stone",
        "msg.nightvein.dusk": "You wake to the dark. It's dusk.",
        "commands.nightvein.hunt": "Sent %s hunters after %s",
        "commands.nightvein.status.lycan": "%s: werewolf, %s",
        "commands.nightvein.hunt.failed": "Couldn't find anywhere for the hunters to stand",
        "death.attack.nightvein.bite": "%1$s was drained dry",
        "death.attack.nightvein.bite.player": "%1$s was drained dry by %2$s",
        "death.attack.nightvein.thirst": "%1$s died of thirst. The other kind",
        "death.attack.nightvein.thirst.player": "%1$s died of thirst while fighting %2$s",
        "key.categories.nightvein": "Nightvein",
        "key.nightvein.bite": "Bite",
        "key.nightvein.dash": "Dash",
        "key.nightvein.mist_step": "Mist Step",
        "key.nightvein.hypnosis": "Hypnosis",
        "key.nightvein.bat_form": "Bat Form",
        "key.nightvein.blood_sense": "Blood Sense",
        "key.nightvein.night_vision": "Night Eyes",
        "key.nightvein.skills": "Vampire skills",
        "hud.nightvein.bloodrush": "BLOODRUSH",
        "hud.nightvein.crash": "CHROME DRY",
        "screen.nightvein.skills": "The Thirst",
        "screen.nightvein.human": "Your blood is still warm. (Get bitten on the neck first.)",
        "screen.nightvein.turning": "Turning... %s%%",
        "screen.nightvein.points": "Points: %s   (next in %s blood)",
        "screen.nightvein.column.hunt": "Hunt",
        "screen.nightvein.column.night": "Night",
        "screen.nightvein.column.blood": "Blood",
        "screen.nightvein.column.mind": "Mind",
        "screen.nightvein.column.sun": "Sun",
        "screen.nightvein.next": "Next level:",
        "screen.nightvein.requires": "Needs %s first",
        "screen.nightvein.click": "Click to spend a point",
        "msg.nightvein.bitten": "Something bit your neck. Your heart is doing something strange. (A Hawthorn Tincture might still stop this.)",
        "msg.nightvein.turned": "Your heart stops. You don't.",
        "msg.nightvein.turned.hint": "You're a vampire. Press V to bite, K for your skills. Drink to earn skill points. Stay out of the sun.",
        "msg.nightvein.cured": "The sun goes through you, and you're warm again. Human.",
        "msg.nightvein.too_late": "Too late for hawthorn. You need the sun now.",
        "msg.nightvein.needs_sun": "It burns! It only works in full sunlight.",
        "msg.nightvein.sun_sick": "The sun feels wrong on your skin...",
        "msg.nightvein.sun_bat": "The sun tears you out of bat form",
        "msg.nightvein.thirst": "THIRSTY",
        "msg.nightvein.crash": "The chrome drank you dry. CRASH.",
        "msg.nightvein.no_blood": "Nothing to drink in that",
        "msg.nightvein.no_blood.backrooms": "There's no blood in it. There never was.",
        "msg.nightvein.no_target": "Nothing to look into",
        "msg.nightvein.cant_bat": "Can't become a bat right now",
        "msg.nightvein.mist_blocked": "Nowhere to reform",
        "msg.nightvein.cooldown": "Not yet: %ss",
        "msg.nightvein.hypnosis.immune": "Its will is too strong",
        "msg.nightvein.hypnosis.backrooms": "There's nothing behind its eyes to reach",
        "msg.nightvein.tackle": "TACKLED. It's down.",
        "msg.nightvein.tackle.freed": "TACKLED. It let go!",
        "msg.nightvein.upgrade.not_a_vampire": "Only vampires have skills",
        "msg.nightvein.upgrade.maxed": "Already maxed",
        "msg.nightvein.upgrade.locked": "Learn the one above it first",
        "msg.nightvein.upgrade.no_points": "Drink more blood to earn a point",
        "commands.nightvein.done": "Done (%s players)",
        "commands.nightvein.no_skill": "No such skill",
        "commands.nightvein.status": "%s: %s, %s blood, %s points, infamy %s, skills %s",
    }
    for adv, (title, desc) in ADVANCEMENT_TEXT.items():
        L[f"advancements.{NS}.{adv}.title"] = title
        L[f"advancements.{NS}.{adv}.description"] = desc
    for skill, (title, key, levels) in SKILL_TEXT.items():
        L[f"skill.{NS}.{skill}"] = title
        L[f"skill.{NS}.{skill}.key"] = key
        for i, text in enumerate(levels, 1):
            L[f"skill.{NS}.{skill}.{i}"] = text
    for k, v in SUBTITLES.items():
        L[f"subtitles.{NS}.{k}"] = v
    write_json(dict(sorted(L.items())), ASSETS, "lang", "en_us.json")


# =============================================================================== data

def item(i):
    return i if ":" in i else f"{NS}:{i}"


def shapeless(name, ingredients, count=1, result=None):
    write_json({
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [{"item": item(i)} for i in ingredients],
        "result": {"id": item(result or name), "count": count},
    }, DATA, "recipe", name + ".json")


def shaped(name, pattern, key, count=1, category="misc"):
    write_json({
        "type": "minecraft:crafting_shaped",
        "category": category,
        "pattern": pattern,
        "key": {k: ({"tag": v[1:]} if v.startswith("#") else {"item": item(v)}) for k, v in key.items()},
        "result": {"id": item(name), "count": count},
    }, DATA, "recipe", name + ".json")


def werewolf_data():
    write_json({
        "type": "minecraft:entity",
        "pools": [
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:leather",
                                      "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]}]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "minecraft:bone",
                                      "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 0, "max": 2}}]}]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:wolfsbane_tincture"}],
             "conditions": [{"condition": "minecraft:killed_by_player"}, chance(0.08)]},
        ],
    }, DATA, "loot_table", "entities", "werewolf.json")
    # A biome modifier takes one tag (or a list of biome ids), so forests and taiga get one each.
    for tag in ("is_forest", "is_taiga"):
        write_json({
            "type": "neoforge:add_spawns",
            "biomes": f"#minecraft:{tag}",
            "spawners": {"type": f"{NS}:werewolf", "weight": 8, "minCount": 1, "maxCount": 1},
        }, DATA, "neoforge", "biome_modifier", f"werewolf_spawns_{tag.removeprefix('is_')}.json")


def recipes():
    shapeless("hawthorn_tincture", ["minecraft:glass_bottle", "minecraft:sweet_berries", "minecraft:golden_carrot", "minecraft:sugar"])
    shapeless("sunlit_tincture", ["hawthorn_tincture", "minecraft:sunflower", "minecraft:golden_apple", "minecraft:glowstone_dust"])
    shapeless("wolfsbane_tincture", ["minecraft:glass_bottle", "minecraft:blue_orchid", "minecraft:fermented_spider_eye", "minecraft:sugar"])
    shaped("wooden_stake", ["  F", " S ", "S  "], {"F": "minecraft:flint", "S": "minecraft:stick"}, category="equipment")
    shaped("coffin", ["PPP", "WNW", "PPP"], {"P": "minecraft:dark_oak_planks", "W": "minecraft:red_wool", "N": "minecraft:iron_nugget"})


def damage_types():
    write_json({"message_id": "nightvein.bite", "exhaustion": 0.1, "scaling": "when_caused_by_living_non_player"}, DATA, "damage_type", "bite.json")
    write_json({"message_id": "nightvein.thirst", "exhaustion": 0.0, "scaling": "never"}, DATA, "damage_type", "thirst.json")
    write_json({"message_id": "nightvein.blood_lance", "exhaustion": 0.1, "scaling": "when_caused_by_living_non_player"}, DATA, "damage_type", "blood_lance.json")
    write_json({"values": [f"{NS}:thirst"]}, MC_DATA, "tags", "damage_type", "bypasses_armor.json")
    write_json({"values": [f"{NS}:thirst"]}, MC_DATA, "tags", "damage_type", "no_knockback.json")


def loot_and_spawns():
    write_json({
        "type": "minecraft:entity",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": f"{NS}:blood_bottle"}],
            "conditions": [{"condition": "minecraft:killed_by_player"},
                           {"condition": "minecraft:random_chance_with_enchanted_bonus", "unenchanted_chance": 0.35,
                            "enchanted_chance": {"type": "minecraft:linear", "base": 0.45, "per_level_above_first": 0.1},
                            "enchantment": "minecraft:looting"}],
        }, {
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": "minecraft:bone",
                         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 0, "max": 2}}]}],
        }],
    }, DATA, "loot_table", "entities", "nightwalker.json")
    write_json({
        "type": "neoforge:add_spawns",
        "biomes": "#minecraft:is_overworld",
        "spawners": {"type": f"{NS}:nightwalker", "weight": 10, "minCount": 1, "maxCount": 2},
    }, DATA, "neoforge", "biome_modifier", "nightwalker_spawns.json")


def chance(p, looting=0.05):
    return {"condition": "minecraft:random_chance_with_enchanted_bonus", "unenchanted_chance": p,
            "enchanted_chance": {"type": "minecraft:linear", "base": p + looting, "per_level_above_first": looting},
            "enchantment": "minecraft:looting"}


def new_loot():
    def counted(name, lo, hi):
        return {"type": "minecraft:item", "name": name,
                "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
    write_json({
        "type": "minecraft:entity",
        "pools": [
            {"rolls": 1, "entries": [counted("minecraft:arrow", 0, 3)]},
            {"rolls": 1, "entries": [counted("minecraft:emerald", 0, 1)]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:wooden_stake"}],
             "conditions": [{"condition": "minecraft:killed_by_player"}, chance(0.25)]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:hawthorn_tincture"}],
             "conditions": [{"condition": "minecraft:killed_by_player"}, chance(0.1)]},
        ],
    }, DATA, "loot_table", "entities", "vampire_hunter.json")
    write_json({
        "type": "minecraft:entity",
        "pools": [
            {"rolls": 1, "entries": [counted("minecraft:emerald", 1, 3)]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:wooden_stake"}],
             "conditions": [{"condition": "minecraft:killed_by_player"}]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:sunlit_tincture"}],
             "conditions": [{"condition": "minecraft:killed_by_player"}, chance(0.15)]},
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:hawthorn_tincture"}],
             "conditions": [{"condition": "minecraft:killed_by_player"}, chance(0.4)]},
        ],
    }, DATA, "loot_table", "entities", "hunter_captain.json")
    write_json({
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1, "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": f"{NS}:coffin",
                         "conditions": [{"condition": "minecraft:block_state_property", "block": f"{NS}:coffin", "properties": {"part": "head"}}]}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    }, DATA, "loot_table", "blocks", "coffin.json")
    write_json({"values": [f"{NS}:coffin"]}, MC_DATA, "tags", "block", "mineable", "axe.json")


# name: (icon, parent, frame, title, description)
ADVANCEMENTS = {
    "root": ("blood_bottle", None, "task"),
    "hawthorn": ("hawthorn_tincture", "root", "task"),
    "turned": ("nightwalker_spawn_egg", "root", "task"),
    "first_skill": ("minecraft:redstone", "turned", "task"),
    "bat_form": ("minecraft:phantom_membrane", "first_skill", "task"),
    "dominate": ("minecraft:lead", "first_skill", "task"),
    "elder": ("minecraft:nether_star", "first_skill", "challenge"),
    "coffin": ("coffin", "turned", "task"),
    "hunted": ("minecraft:crossbow", "turned", "task"),
    "hunter_slain": ("wooden_stake", "hunted", "goal"),
    "cured": ("sunlit_tincture", "turned", "goal"),
    "sire": ("nightwalker_spawn_egg", "first_skill", "goal"),
    "unseen": ("minecraft:black_dye", "turned", "task"),
    "captain_slain": ("hunter_captain_spawn_egg", "hunter_slain", "challenge"),
    "moonstruck": ("werewolf_spawn_egg", "root", "task"),
    "full_moon": ("minecraft:clock", "moonstruck", "goal"),
    "old_enemies": ("minecraft:bone", "root", "task"),
    "wolfsbane": ("wolfsbane_tincture", "moonstruck", "task"),
}
ADVANCEMENT_TEXT = {
    "root": ("Nightvein", "Get bitten by something that isn't human"),
    "hawthorn": ("Not Tonight", "Stop the turning with a Hawthorn Tincture"),
    "turned": ("Forever Night", "Finish turning into a vampire"),
    "first_skill": ("Acquired Taste", "Drink enough blood to learn a vampire skill"),
    "bat_form": ("Wings of the Night", "Take Bat Form"),
    "dominate": ("Thrall", "Take a mob's will with Dominate"),
    "elder": ("Elder", "Master every vampire skill"),
    "coffin": ("Dead to the World", "Sleep through the day in a coffin"),
    "hunted": ("The Hunt", "Earn enough infamy that hunters come for you"),
    "hunter_slain": ("Hunter Hunted", "Kill a Vampire Hunter"),
    "cured": ("Warm Again", "Cure your vampirism with a Sunlit Tincture in full sun"),
    "sire": ("Bloodline", "Kill a villager with a bite to the neck, and watch it get back up"),
    "unseen": ("Without a Trace", "Feed on someone asleep, hypnotised, or from inside the Shadow Cloak"),
    "captain_slain": ("Who Hunts the Hunters", "Kill a Hunter Captain"),
    "moonstruck": ("Moonstruck", "Get bitten by a werewolf and carry the curse"),
    "full_moon": ("Bad Moon Rising", "Change under the full moon"),
    "old_enemies": ("Old Enemies", "Kill a werewolf as a vampire, or a vampire as a werewolf"),
    "wolfsbane": ("Wolfsbane", "Cure lycanthropy with a Wolfsbane Tincture"),
}


def advancements():
    for name, (icon_id, parent, frame) in ADVANCEMENTS.items():
        adv = {
            "display": {
                "icon": {"id": item(icon_id)},
                "title": {"translate": f"advancements.{NS}.{name}.title"},
                "description": {"translate": f"advancements.{NS}.{name}.description"},
                "frame": frame,
                "show_toast": True,
                "announce_to_chat": parent is not None,
                "hidden": False,
            },
            # Awarded from code (see Awards.java): none of these has a vanilla trigger.
            "criteria": {"done": {"trigger": "minecraft:impossible"}},
        }
        if parent is None:
            adv["display"]["background"] = "minecraft:textures/block/nether_wart_block.png"
        else:
            adv["parent"] = f"{NS}:{parent}"
        write_json(adv, DATA, "advancement", name + ".json")


def structure(name, size):
    """An empty GameTest template of the given size (gzipped NBT, written by hand: nothing in it but its bounds)."""
    import gzip

    def tag_name(t, n):
        b = n.encode()
        return bytes([t]) + struct.pack(">H", len(b)) + b

    body = tag_name(9, "size") + bytes([3]) + struct.pack(">i", 3) + b"".join(struct.pack(">i", v) for v in size)
    for empty in ("entities", "blocks", "palette"):
        body += tag_name(9, empty) + bytes([10]) + struct.pack(">i", 0)
    body += tag_name(3, "DataVersion") + struct.pack(">i", 3955)
    nbt = tag_name(10, "") + body + b"\x00"
    with open(path(DATA, "structure", name + ".nbt"), "wb") as f:
        f.write(gzip.compress(nbt, mtime=0))


def main():
    structure("arena", (9, 5, 9))
    for i, name in enumerate(ITEMS):
        write_png(icon(name, NEW_ITEM_SEED.get(name, 10 + i)), ASSETS, "textures", "item", name + ".png")
    for i, name in enumerate(SKILLS):
        write_png(icon(name, NEW_SKILL_SEED.get(name, 40 + i)), ASSETS, "textures", "gui", "skills", name + ".png")
    for fill in ("full", "half", "empty"):
        write_png(drop(fill), ASSETS, "textures", "gui", "sprites", "hud", f"blood_{fill}.png")
    nightwalker()
    hunter()
    # The captain: a crimson coat, grey in the hair and a full grey beard. Same seeds, so only the colours differ.
    hunter("hunter_captain", coat=(70, 18, 24), leather=(34, 26, 24), hair=(120, 116, 112), lining=(200, 170, 60), beard=(140, 136, 130))
    coffin_textures()
    werewolf()
    logo()
    sounds()
    new_sounds()
    sounds_json()
    models()
    lang()
    recipes()
    damage_types()
    loot_and_spawns()
    new_loot()
    werewolf_data()
    advancements()


if __name__ == "__main__":
    main()
