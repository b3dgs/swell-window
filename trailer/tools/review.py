#!/usr/bin/env python3
"""One sheet of small pictures of takes, to compare them: review.py <out.png> <seconds between pictures> <take>..."""
import os, subprocess, sys, tempfile
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
out, every, takes = sys.argv[1], float(sys.argv[2]), sys.argv[3:]
width, cols = 256, 10
rows = []
for take in takes:
    folder = tempfile.mkdtemp()
    subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-i', os.path.join(HERE, 'clips', take + '.mkv'),
                    '-vf', f'fps=1/{every},scale={width}:-1', os.path.join(folder, 'f%04d.png')], check=True)
    rows.append((take, sorted(os.path.join(folder, f) for f in os.listdir(folder))))
height = width * 9 // 16
lines = sum((len(files) + cols - 1) // cols for _, files in rows)
sheet = Image.new('RGB', (cols * width, lines * (height + 12)), (20, 20, 30))
draw = ImageDraw.Draw(sheet)
line = 0
for take, files in rows:
    for index, name in enumerate(files):
        x, y = index % cols * width, (line + index // cols) * (height + 12)
        sheet.paste(Image.open(name).convert('RGB'), (x, y + 12))
        draw.text((x + 2, y), f'{take} {index * every:.0f}s' if index % cols == 0 else f'{index * every:.0f}s',
                  fill=(255, 255, 120))
    line += (len(files) + cols - 1) // cols
sheet.save(out)
print(out, sheet.size)
