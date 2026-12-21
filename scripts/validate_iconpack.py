#!/usr/bin/env python3
"""Validate Black Dragon's standard Android icon-pack resources before APK build."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app" / "src" / "main" / "res"
ASSETS = ROOT / "app" / "src" / "main" / "assets"
PNG_DIR = RES / "drawable-xxhdpi"
APPFILTER = RES / "xml" / "appfilter.xml"
DRAWABLES = RES / "xml" / "drawable.xml"

def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)

try:
    app_root = ET.parse(APPFILTER).getroot()
    drawable_root = ET.parse(DRAWABLES).getroot()
except ET.ParseError as exc:
    fail(f"Malformed icon-pack XML: {exc}")

png_names = {p.stem for p in PNG_DIR.glob("*.png")}

# Universal ADW fallback: every unthemed/future app should be eligible for
# launcher-generated masking, provided the launcher implements this extension.
mask = app_root.find("iconmask")
scale = app_root.find("scale")
if mask is None or not (mask.attrib.get("img") == "icon_mask_hexagon" or
                        mask.attrib.get("img1") == "icon_mask_hexagon"):
    fail("Universal ADW iconmask fallback is missing or misconfigured")
if scale is None or "factor" not in scale.attrib:
    fail("Universal ADW fallback scale is missing")
if not (RES / "drawable" / "icon_mask_hexagon.xml").exists():
    fail("Universal ADW hexagonal icon mask drawable is missing")
listed = [node.attrib.get("drawable") for node in drawable_root.findall("item")]
listed = [name for name in listed if name]
missing_png = sorted(set(listed) - png_names)
if missing_png:
    fail(f"{len(missing_png)} drawable.xml entries have no PNG: {', '.join(missing_png[:20])}")

mapped = []
missing_mapping_png = []
for node in app_root.findall("item"):
    component = node.attrib.get("component", "")
    drawable = node.attrib.get("drawable", "")
    if not component.startswith("ComponentInfo{") or not component.endswith("}"):
        fail(f"Invalid component syntax: {component!r}")
    if "/" not in component:
        fail(f"Component has no activity: {component!r}")
    if not drawable:
        fail(f"Component has no drawable: {component!r}")
    if drawable not in png_names:
        missing_mapping_png.append((component, drawable))
    mapped.append((component, drawable))

if missing_mapping_png:
    fail(f"{len(missing_mapping_png)} appfilter mappings point to missing PNGs: {missing_mapping_png[:10]}")

components = [component for component, _ in mapped]
if len(components) != len(set(components)):
    fail("Duplicate component mappings found in appfilter.xml")

for name, source in (("appfilter.xml", APPFILTER), ("drawable.xml", DRAWABLES)):
    asset_copy = ASSETS / name
    if not asset_copy.exists() or asset_copy.read_bytes() != source.read_bytes():
        fail(f"assets/{name} is missing or differs from res/xml/{name}")

if len(png_names) != len(list(PNG_DIR.glob("*.png"))):
    fail("Duplicate PNG resource names detected")

print(f"Icon pack validation passed: {len(png_names)} PNGs, {len(listed)} picker entries, {len(mapped)} app components.")
