#!/usr/bin/env python3
"""Shkruan loja/ver.json: faqja e lexon sa herë hapet dhe i merr vetëm skedarët që kanë ndryshuar.
Nise para çdo commit-i: python3 ver.py"""
import hashlib, json, os, re, datetime
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'loja')
h = lambda b: hashlib.sha256(b).hexdigest()[:8]
f = {}
for d, _, ns in os.walk(R):
    for n in ns:
        p = os.path.relpath(os.path.join(d, n), R).replace(os.sep, '/')
        if p not in ('index.html', 'ver.json'):
            f[p] = h(open(os.path.join(R, p), 'rb').read())
f = dict(sorted(f.items()))
P = os.path.join(R, 'index.html')
s = re.sub(r'data-v="\w*"', 'data-v=""', open(P, encoding='utf-8').read(), count=1)
html = h(s.encode())
open(P, 'w', encoding='utf-8').write(s.replace('data-v=""', f'data-v="{html}"', 1))
v = h((html + json.dumps(f)).encode())
V = os.path.join(R, 'ver.json')
old = json.load(open(V)) if os.path.exists(V) else {}
if old.get('v') != v:
    t = datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%MZ')
    json.dump({'v': v, 'd': t, 'html': html, 'f': f}, open(V, 'w'), separators=(',', ':'))
print('versioni', v)
