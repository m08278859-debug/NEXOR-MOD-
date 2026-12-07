#!/usr/bin/env python3
"""Normalize NEXOR THE WATCHER resource textures to 512x512.

Uses Lanczos resampling and restrained edge/local-contrast enhancement.
It does not fabricate object details or alter transparent pixels intentionally.
"""
from pathlib import Path
from PIL import Image, ImageFilter, ImageEnhance
import json

ROOT = Path("src/main/resources/assets/nexorwatcher/textures")
REPORT = Path("build/reports/texture-upscale-report.json")
TARGET = (512, 512)
SKIP_NAMES = {"god_sword.png"}  # Leave weapon artwork untouched


def enhance(image: Image.Image) -> Image.Image:
    original_mode = image.mode
    has_alpha = "A" in image.getbands()
    if has_alpha:
        alpha = image.getchannel("A")
        rgb = image.convert("RGB")
        rgb = rgb.resize(TARGET, Image.Resampling.LANCZOS)
        # Mild sharpening and local contrast improve edge readability without
        # introducing artificial colored speckles into material maps.
        rgb = ImageEnhance.Contrast(rgb).enhance(1.035)
        rgb = rgb.filter(ImageFilter.UnsharpMask(radius=1.15, percent=115, threshold=3))
        result = rgb.convert("RGBA")
        result.putalpha(alpha.resize(TARGET, Image.Resampling.LANCZOS))
        return result
    image = image.convert("RGB").resize(TARGET, Image.Resampling.LANCZOS)
    image = ImageEnhance.Contrast(image).enhance(1.035)
    return image.filter(ImageFilter.UnsharpMask(radius=1.15, percent=115, threshold=3))


def main() -> int:
    if not ROOT.exists():
        raise SystemExit(f"Texture directory not found: {ROOT}")
    changed, unchanged, errors = [], [], []
    for path in sorted(ROOT.rglob("*.png")):
        if path.name.lower() in SKIP_NAMES:
            unchanged.append({"path": str(path), "skipped": "restricted artwork"})
            continue
        try:
            with Image.open(path) as source:
                source.load()
                before = source.size
                if before == TARGET:
                    unchanged.append({"path": str(path), "size": list(before)})
                    continue
                result = enhance(source)
                result.save(path, format="PNG", optimize=True)
                changed.append({"path": str(path), "from": list(before), "to": list(TARGET)})
        except Exception as exc:
            errors.append({"path": str(path), "error": str(exc)})
    REPORT.parent.mkdir(parents=True, exist_ok=True)
    REPORT.write_text(json.dumps({
        "target": list(TARGET),
        "changed_count": len(changed),
        "already_512_count": len(unchanged),
        "error_count": len(errors),
        "changed": changed,
        "already_512": unchanged,
        "errors": errors,
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Changed: {len(changed)}; already 512x512: {len(unchanged)}; errors: {len(errors)}")
    for item in errors:
        print(f"ERROR {item['path']}: {item['error']}")
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
