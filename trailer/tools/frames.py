#!/usr/bin/env python3
"""Chosen frames of takes on one sheet: frames.py <out.png> [--cols N] [--width W] <take>:<step>...

The step is the one of the events of the take (the step of the session), so a moment read in the events is seen.
"""
import io, json, os, subprocess, sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
args = sys.argv[1:]
cols = int(args[args.index('--cols') + 1]) if '--cols' in args else 3
width = int(args[args.index('--width') + 1]) if '--width' in args else 640
picks = [a for i, a in enumerate(args[1:], 1) if ':' in a]
takes = {t['id']: t for t in json.load(open(os.path.join(HERE, 'takes.json')))['takes']}
height = width * 9 // 16
sheet = Image.new('RGB', (cols * width, ((len(picks) + cols - 1) // cols) * height), (20, 20, 30))
draw = ImageDraw.Draw(sheet)
for index, pick in enumerate(picks):
    take, step = pick.split(':')
    frame = int(step) - takes[take]['from']
    done = subprocess.run(['ffmpeg', '-v', 'error', '-ss', f'{(frame - 0.5) / 60:.5f}', '-i',
                           os.path.join(HERE, 'clips', take + '.mkv'), '-frames:v', '1', '-vf',
                           f'scale={width}:-1:flags=area', '-f', 'image2pipe', '-c:v', 'png', '-'],
                          capture_output=True, check=True)
    x, y = index % cols * width, index // cols * height
    sheet.paste(Image.open(io.BytesIO(done.stdout)).convert('RGB'), (x, y))
    draw.rectangle((x, y, x + 8 + 6 * len(pick), y + 12), fill=(0, 0, 0))
    draw.text((x + 3, y), pick, fill=(255, 255, 120))
sheet.save(args[0])
print(args[0], sheet.size)
