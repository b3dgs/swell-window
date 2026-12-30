#!/usr/bin/env python3
"""Contact sheets of the small pictures of a scouting run, or of a take: sheet.py <folder|video> [cols] [rows] [every]."""
import os, subprocess, sys, tempfile
from PIL import Image, ImageDraw

def sheets(files, labels, out, cols=6, rows=5, width=320):
    made = []
    per = cols * rows
    for index in range(0, len(files), per):
        part = files[index:index + per]
        first = Image.open(part[0])
        height = round(first.height * width / first.width)
        sheet = Image.new('RGB', (cols * width, rows * (height + 14)), (20, 20, 30))
        draw = ImageDraw.Draw(sheet)
        for place, name in enumerate(part):
            image = Image.open(name).convert('RGB').resize((width, height), Image.BILINEAR)
            x, y = place % cols * width, place // cols * (height + 14)
            sheet.paste(image, (x, y + 14))
            draw.text((x + 3, y + 1), labels[index + place], fill=(255, 255, 120))
        path = f'{out}-{index // per:02d}.png'
        sheet.save(path)
        made.append(path)
    return made

def main():
    source = sys.argv[1]
    cols = int(sys.argv[2]) if len(sys.argv) > 2 else 6
    rows = int(sys.argv[3]) if len(sys.argv) > 3 else 5
    every = float(sys.argv[4]) if len(sys.argv) > 4 else 1.0
    if os.path.isdir(source):
        files = sorted(os.path.join(source, f) for f in os.listdir(source) if f.endswith('.png'))
        labels = [f'{int(os.path.basename(f)[1:7])} ({int(os.path.basename(f)[1:7]) / 60:.1f}s)' for f in files]
        out = source.rstrip('/') + '-sheet'
    else:
        folder = tempfile.mkdtemp()
        subprocess.run(['ffmpeg', '-hide_banner', '-loglevel', 'error', '-i', source, '-vf',
                        f'fps=1/{every},scale=640:-1', os.path.join(folder, 'f%05d.png')], check=True)
        files = sorted(os.path.join(folder, f) for f in os.listdir(folder))
        labels = [f'{i * every:.1f}s' for i in range(len(files))]
        out = os.path.splitext(source)[0] + '-sheet'
    for path in sheets(files, labels, out, cols, rows):
        print(path)

if __name__ == '__main__':
    main()
