#!/usr/bin/env python3
"""Record the takes of takes.json: shoot.py [id...] [--all] [--scout] [--force] [--jobs N].

A take is a run of the game played by script (run.sh) of which a window of steps is recorded to clips/<id>.mkv
(lossless, 1280x720, 60 frames a second), clips/<id>.wav (the sound of the game) and clips/<id>.tsv.
--scout plays the whole script without recording, and writes scout/<id>.tsv.
A take is recorded again only when its definition changed.
"""
import concurrent.futures, hashlib, json, os, subprocess, sys

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

def command(take, defaults, scout):
    args = dict(defaults)
    args.update(take.get('args', {}))
    words = [os.path.join(HERE, 'run.sh'), take.get('scenario', 'quick')]
    words += [f'{key}={value}' for key, value in args.items()]
    words.append('script=' + take['script'])
    if scout:
        words += ['name=' + take['id'], 'out=trailer/scout']
    else:
        words += ['name=' + take['id'], 'take=trailer/clips/' + take['id'],
                  f'from={take["from"]}', f'to={take["to"]}']
    return words

def shoot(take, defaults, scout, force):
    words = command(take, defaults, scout)
    stamp = os.path.join(HERE, 'scout' if scout else 'clips', take['id'] + '.args')
    key = hashlib.sha1(json.dumps(words).encode()).hexdigest()
    if not force and os.path.exists(stamp) and open(stamp).read() == key:
        return take['id'], 'kept'
    done = subprocess.run(words, capture_output=True, text=True)
    if done.returncode != 0:
        return take['id'], 'FAILED ' + done.stderr[-600:]
    open(stamp, 'w').write(key)
    return take['id'], done.stdout.strip().splitlines()[-1]

def main():
    args = sys.argv[1:]
    scout = '--scout' in args
    force = '--force' in args
    jobs = int(args[args.index('--jobs') + 1]) if '--jobs' in args else 3
    ids = [a for a in args if not a.startswith('--') and not a.isdigit() and not a.endswith('.json')]
    name = args[args.index('--file') + 1] if '--file' in args else 'takes.json'
    data = json.load(open(os.path.join(HERE, name)))
    takes = [t for t in data['takes'] if '--all' in args or t['id'] in ids
             or any(t['id'].startswith(i[:-1]) for i in ids if i.endswith('*'))]
    os.makedirs(os.path.join(HERE, 'clips'), exist_ok=True)
    os.makedirs(os.path.join(HERE, 'scout'), exist_ok=True)
    subprocess.run([os.path.join(HERE, 'run.sh'), 'menu', 'script=w:1', 'name=warm', 'out=trailer/scout'],
                   capture_output=True)
    with concurrent.futures.ThreadPoolExecutor(jobs) as pool:
        for name, result in pool.map(lambda t: shoot(t, data.get('defaults', {}), scout, force), takes):
            print(f'{name}: {result}', flush=True)

if __name__ == '__main__':
    main()
