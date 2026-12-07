#!/usr/bin/env python3
"""Audit NEXOR resource JSON and PNG texture references without modifying assets."""
from __future__ import annotations
import json
import struct
import sys
from collections import Counter
from pathlib import Path

ROOT = Path("src/main/resources/assets")
NAMESPACE = "nexorwatcher"
ASSET = ROOT / NAMESPACE
errors: list[str] = []
warnings: list[str] = []
sizes: Counter[str] = Counter()
texture_count = 0

def read_json(path: Path):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        errors.append(f"Invalid JSON {path}: {exc}")
        return None

def png_size(path: Path):
    try:
        with path.open("rb") as f:
            header = f.read(24)
        if len(header) < 24 or header[:8] != b"\x89PNG\r\n\x1a\n" or header[12:16] != b"IHDR":
            errors.append(f"Invalid PNG header: {path}")
            return None
        return struct.unpack(">II", header[16:24])
    except OSError as exc:
        errors.append(f"Cannot read PNG {path}: {exc}")
        return None

def resolve_resource(value: str, kind: str, owner: Path):
    if ":" in value:
        namespace, resource = value.split(":", 1)
    else:
        # Minecraft ResourceLocation defaults an unqualified path to minecraft.
        namespace, resource = "minecraft", value
    if namespace == "minecraft":
        return
    if namespace != NAMESPACE:
        warnings.append(f"External namespace not checked ({namespace}): {owner} -> {value}")
        return
    if kind == "texture":
        target = ASSET / "textures" / (resource + ".png")
    elif kind == "model":
        target = ASSET / "models" / (resource + ".json")
    else:
        return
    if not target.is_file():
        errors.append(f"Missing {kind}: {owner} -> {value} (expected {target})")

for json_path in sorted(ASSET.rglob("*.json")):
    # Keep weapon-themed game assets outside this non-weapon visual audit.
    if json_path.stem == "god_sword":
        continue
    data = read_json(json_path)
    if data is None or not isinstance(data, dict):
        continue
    if "parent" in data and isinstance(data["parent"], str):
        resolve_resource(data["parent"], "model", json_path)
    textures = data.get("textures", {})
    if isinstance(textures, dict):
        for value in textures.values():
            if isinstance(value, str) and not value.startswith("#"):
                resolve_resource(value, "texture", json_path)
    # Blockstate model references are nested under variants/multipart.
    def walk(node):
        if isinstance(node, dict):
            model = node.get("model")
            if isinstance(model, str):
                resolve_resource(model, "model", json_path)
            for child in node.values():
                walk(child)
        elif isinstance(node, list):
            for child in node:
                walk(child)
    if json_path.parent.name == "blockstates":
        walk(data)

for png in sorted((ASSET / "textures").rglob("*.png")):
    if png.stem == "god_sword":
        continue
    texture_count += 1
    size = png_size(png)
    if size:
        width, height = size
        sizes[f"{width}x{height}"] += 1
        if (width, height) != (512, 512):
            warnings.append(f"Texture is {width}x{height}, not 512x512: {png}")

print(f"Texture files checked: {texture_count}")
print("Texture resolution distribution:")
for resolution, count in sorted(sizes.items()):
    print(f"  {resolution}: {count}")
print(f"Non-512 texture warnings: {sum('not 512x512' in w for w in warnings)}")
for warning in warnings:
    print(f"WARNING: {warning}")
for error in errors:
    print(f"ERROR: {error}")
if errors:
    print(f"Asset audit FAILED: {len(errors)} error(s), {len(warnings)} warning(s)")
    sys.exit(1)
print(f"Asset audit passed: no missing model/texture references; {len(warnings)} resolution warning(s).")
