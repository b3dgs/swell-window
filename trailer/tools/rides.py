#!/usr/bin/env python3
"""Sum up the marks of scouting runs: rides.py <take.tsv>... prints each ride with its steps, and what else happened."""
import sys

for path in sys.argv[1:]:
    print('==', path)
    start = None
    extra = []
    for line in open(path):
        step, name, detail = line.rstrip('\n').split('\t', 2)
        step = int(step)
        if name == 'args' or name == 'scene':
            print('  ', name, detail[:160])
        elif name == 'ride' and detail.startswith('start'):
            start = (step, detail)
            moves = []
        elif name == 'ride' and detail.startswith('end') and start:
            print(f'  ride {start[0]:6d}-{step:6d} ({(step - start[0]) / 60:5.1f}s) {start[1][6:]} | {detail[4:]}')
            start = None
        elif name in ('others', 'cry', 'pass', 'view', 'lookout', 'takeoff', 'mark', 'reached', 'not_reached') :
            if name == 'pass' or name == 'takeoff' and 'start' in detail:
                if '-v' not in sys.argv: continue
            print(f'       {step:6d} {name} {detail}')
