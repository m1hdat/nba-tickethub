"""Extract user-supplied SVG scenes and prepare gradient-safe Android WebP assets.

Usage: python tools/prepare-team-scenes.py PATH_TO_MARKDOWN
Build-time only: Pillow + resvg-py. No app/runtime dependency.
"""
import argparse
import hashlib
import io
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET

from PIL import Image
import resvg_py

ROOT = Path(__file__).resolve().parents[1]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('markdown', type=Path)
    args = parser.parse_args()
    raw = args.markdown.read_bytes()
    blocks = re.findall(r'Scene\s+([A-Z0-9]+).*?(<svg\b.*?</svg>)', raw.decode('utf-8'), re.S)
    catalog = json.loads((ROOT / 'app/src/main/assets/venues/catalog.json').read_text(encoding='utf-8'))
    ids = {team['teamId'] for team in catalog['themes']}
    assert len(blocks) == 30 and {code.lower() for code, _ in blocks} == ids
    assert len({code for code, _ in blocks}) == 30
    svg_dir = ROOT / 'tools/assets/team-scenes'
    android_dir = ROOT / 'app/src/main/res/drawable-nodpi'
    svg_dir.mkdir(parents=True, exist_ok=True)
    android_dir.mkdir(parents=True, exist_ok=True)
    manifest = {'source': args.markdown.name, 'sourceSha256': hashlib.sha256(raw).hexdigest(),
                'mappingRule': 'All 30 source codes map directly to lowercase catalog teamId; no aliases.',
                'rasterizer': 'resvg-py 0.5.0; Pillow lossless WebP; 720x1040', 'teams': {}}
    for code, svg in blocks:
        team_id = code.lower()
        ET.fromstring(svg)
        assert not re.search(r'<script|<foreignObject|(?:href|src)\s*=', svg, re.I), code
        (svg_dir / f'{team_id}.svg').write_text(svg + '\n', encoding='utf-8')
        png = resvg_py.svg_to_bytes(svg_string=svg, width=720, height=1040)
        image = Image.open(io.BytesIO(png)).convert('RGB')
        image.save(android_dir / f'team_scene_{team_id}.webp', format='WEBP', lossless=True, method=6)
        manifest['teams'][team_id] = {'sourceCode': code, 'svg': f'{team_id}.svg',
                                     'android': f'team_scene_{team_id}', 'svgSha256': hashlib.sha256(svg.encode()).hexdigest()}
    (svg_dir / 'SOURCES.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('Prepared 30 original SVGs and 30 lossless WebP scenes; catalog mapping verified.')


if __name__ == '__main__':
    main()
