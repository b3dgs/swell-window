#!/usr/bin/env python3
"""Write TAKES.md: every take of takes.json, what it holds, its length, and whether edit.json uses it."""
import json
import os

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
data = json.load(open(os.path.join(HERE, 'takes.json')))
edit = json.load(open(os.path.join(HERE, 'edit.json')))
used = {}
for number, shot in enumerate(edit['shots'], 1):
    used.setdefault(shot['clip'], []).append(str(number))
rows = ['# The takes', '',
        'Written by `tools/catalogue.py` from `takes.json` and `edit.json`. A take without a shot is a spare: another',
        'light, view or moment of the same scene, ready to replace a shot of the edit.', '',
        '| Take | Session | Steps recorded | Seconds | Shots of the edit | Holds |',
        '|------|---------|----------------|---------|-------------------|-------|']
spare = 0
for take in data['takes']:
    args = dict(data.get('defaults', {}))
    args.update(take.get('args', {}))
    if take.get('scenario') == 'menu':
        session = 'menu, career of ' + str(args.get('career', 0))
    else:
        keys = ('slot', 'hour', 'sky', 'board', 'height', 'wind', 'rideview')
        session = ', '.join(str(args[key]).lower() for key in keys if key in args)
    shots = ', '.join(used.get(take['id'], [])) or 'spare'
    spare += take['id'] not in used
    rows.append(f"| `{take['id']}` | {session} | {take['from']} to {take['to']} | {(take['to'] - take['from']) / 60:.0f} "
                f"| {shots} | {take.get('note', '')} |")
rows += ['', f"{len(data['takes'])} takes, {spare} spare."]
open(os.path.join(HERE, 'TAKES.md'), 'w').write('\n'.join(rows) + '\n')
print(rows[-1])
