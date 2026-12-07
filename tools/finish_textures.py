#!/usr/bin/env python3
"""Build-time 512x512 texture finishing pass for NEXOR assets.

Preserves each original texture's design, enlarges with high-quality resampling,
and adds restrained deterministic material micro-detail. Missing legacy textures
used by block models are generated from matching project materials.
"""
from pathlib import Path
import hashlib
import math
import random
import subprocess
import sys

from PIL import Image, ImageEnhance, ImageFilter, ImageDraw, ImageFile

# Some legacy atlas PNGs contain truncated ancillary image data. Pillow can
# still decode their pixel payload; allow recovery and rewrite them cleanly.
ImageFile.LOAD_TRUNCATED_IMAGES = True

ASSET = Path("src/main/resources/assets/nexorwatcher")
TEXTURES = ASSET / "textures"
SIZE = (512, 512)
SKIP_NAMES = {"god_sword"}

def seed_for(path: Path) -> int:
    return int(hashlib.sha256(str(path).encode()).hexdigest()[:8], 16)

def add_microdetail(image: Image.Image, path: Path) -> Image.Image:
    image = image.convert("RGBA").resize(SIZE, Image.Resampling.LANCZOS)
    rgb = image.convert("RGB")
    rng = random.Random(seed_for(path))
    # Low-amplitude luminance grain gives enlarged surfaces subtle texture
    # without replacing or obscuring the original artwork.
    noise = Image.new("RGB", SIZE)
    noise.putdata([(v, v, v) for v in (rng.randrange(112, 145) for _ in range(SIZE[0] * SIZE[1]))])
    noise = noise.filter(ImageFilter.GaussianBlur(0.35))
    rgb = Image.blend(rgb, noise, 0.035)
    # Very subtle contrast restoration keeps edges legible after resampling.
    rgb = ImageEnhance.Contrast(rgb).enhance(1.035)
    return Image.merge("RGBA", (*rgb.split(), image.getchannel("A")))

def procedural_bark(path: Path):
    rng = random.Random(seed_for(path))
    im = Image.new("RGB", SIZE, (65, 43, 30))
    px = im.load()
    for y in range(512):
        for x in range(512):
            grain = rng.randint(-15, 15)
            band = int(13 * math.sin(x * 0.075 + math.sin(y * 0.018) * 2))
            px[x, y] = (max(0, min(255, 91 + grain + band)),
                        max(0, min(255, 57 + grain // 2 + band // 2)),
                        max(0, min(255, 36 + grain // 3)))
    d = ImageDraw.Draw(im, "RGBA")
    for _ in range(95):
        x = rng.randrange(512); y = rng.randrange(512)
        h = rng.randrange(12, 110)
        d.line((x, y, x + rng.randrange(-4, 5), min(511, y+h)),
               fill=(25, 15, 10, rng.randrange(35, 95)), width=rng.randrange(1, 4))
    return im.convert("RGBA")

def procedural_foliage(path: Path, violet=False):
    rng = random.Random(seed_for(path))
    bg = (31, 65, 38, 255) if not violet else (54, 35, 75, 255)
    im = Image.new("RGBA", SIZE, bg)
    d = ImageDraw.Draw(im, "RGBA")
    for _ in range(360):
        x, y = rng.randrange(512), rng.randrange(512)
        rx, ry = rng.randrange(5, 19), rng.randrange(8, 25)
        if violet:
            c = (rng.randrange(83, 151), rng.randrange(48, 104), rng.randrange(126, 190), 230)
        else:
            c = (rng.randrange(38, 91), rng.randrange(93, 157), rng.randrange(40, 89), 235)
        d.ellipse((x-rx, y-ry, x+rx, y+ry), fill=c, outline=(15, 30, 17, 180), width=1)
        d.line((x, y-ry+3, x, y+ry-3), fill=(190, 190, 140, 90), width=1)
    return im

def save_missing():
    generated = {
        TEXTURES / "block/generated/other_side_heartwood_bark.png": lambda p: procedural_bark(p),
        TEXTURES / "block/generated/other_side_thorn_foliage.png": lambda p: procedural_foliage(p, False),
        TEXTURES / "block/generated/other_side_violet_foliage.png": lambda p: procedural_foliage(p, True),
    }
    planet_sources = {
        "planet_astra_surface.png": TEXTURES / "block/planet_astra.png",
        "planet_cryon_surface.png": TEXTURES / "block/planet_cryon.png",
        "planet_ferrum_surface.png": TEXTURES / "block/planet_ferrum.png",
    }
    for dest, maker in generated.items():
        if not dest.exists():
            dest.parent.mkdir(parents=True, exist_ok=True)
            maker(dest).save(dest, "PNG", optimize=True)
    for name, source in planet_sources.items():
        dest = TEXTURES / "block" / name
        if not dest.exists():
            dest.parent.mkdir(parents=True, exist_ok=True)
            Image.open(source).convert("RGBA").save(dest, "PNG", optimize=True)

def make_vent_panel():
    """Create a clean, detailed metal vent-panel texture for the broken legacy PNG."""
    im = Image.new("RGB", SIZE, (48, 55, 61))
    d = ImageDraw.Draw(im)
    # Brushed-metal base with restrained horizontal variation.
    for y in range(512):
        shade = 48 + int(7 * math.sin(y * 0.11)) + (y % 5 - 2)
        d.line((0, y, 511, y), fill=(shade, shade + 5, shade + 8))
    # Recessed grille and frame.
    d.rectangle((42, 42, 469, 469), fill=(28, 34, 39), outline=(135, 146, 151), width=12)
    d.rectangle((64, 64, 447, 447), outline=(75, 86, 93), width=5)
    for x in range(92, 421, 32):
        d.rounded_rectangle((x, 88, x + 12, 423), radius=5, fill=(112, 124, 130), outline=(23, 29, 34), width=3)
        d.line((x + 3, 94, x + 3, 416), fill=(166, 174, 177), width=2)
    # Corner fasteners.
    for x, y in ((57, 57), (455, 57), (57, 455), (455, 455)):
        d.ellipse((x-10, y-10, x+10, y+10), fill=(173, 180, 181), outline=(18, 23, 27), width=4)
        d.line((x-5, y, x+5, y), fill=(45, 51, 55), width=3)
    return im.convert("RGBA")

def repair_known_corrupt_textures():
    """Replace known unreadable legacy PNGs with valid matching assets."""
    cryon = TEXTURES / "environment/cryon_surface.png"
    source = TEXTURES / "block/planet_cryon.png"
    if cryon.exists():
        try:
            with Image.open(cryon) as im:
                im.verify()
        except Exception:
            with Image.open(source) as im:
                im.load()
                im.convert("RGBA").resize(SIZE, Image.Resampling.LANCZOS).save(cryon, "PNG", optimize=True)
            print(f"Repaired unreadable texture from matching material: {cryon}")

    vent = TEXTURES / "item/vent_panel.png"
    if vent.exists():
        try:
            with Image.open(vent) as im:
                im.verify()
        except Exception:
            make_vent_panel().save(vent, "PNG", optimize=True)
            print(f"Rebuilt unreadable vent panel texture: {vent}")

def main():
    save_missing()
    repair_known_corrupt_textures()
    processed = 0
    for path in sorted(TEXTURES.rglob("*.png")):
        if path.stem in SKIP_NAMES:
            continue
        try:
            with Image.open(path) as im:
                if im.size != SIZE:
                    result = add_microdetail(im.copy(), path)
                    result.save(path, "PNG", optimize=True)
                processed += 1
        except Exception as exc:
            print(f"ERROR: {path}: {exc}")
            return 1
    print(f"Texture finishing complete: {processed} non-weapon PNG files are 512x512.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
