#!/usr/bin/env python3
"""Përgatit skedarët e aplikacionit nga dosja e lojës.   python3 pergatit.py <dosja loja> <dalja>"""
import base64, gzip, json, os, re, shutil, struct, sys
L, D = sys.argv[1:3]
def ruaj(n, b):
    f = os.path.join(D, n); os.makedirs(os.path.dirname(f), exist_ok=True)
    open(f, 'wb').write(b); return len(b)
gj = {}
# ---- modelet: rreshti i parë gjeometria (gzip), të tjerët teksturat
for f in sorted(os.listdir(L + '/m')):
    if f.endswith('.json'): gj['m'] = gj.get('m', 0) + ruaj('m/' + f, open(f'{L}/m/{f}', 'rb').read()); continue
    n = f[:-4]; R = open(f'{L}/m/{f}').read().split('\n'); gj['m'] = gj.get('m', 0) + ruaj(f'm/{n}.bin', gzip.decompress(base64.b64decode(R[0])))
    for r in R[1:]:
        if r.strip(): k, v = r.split(':', 1); gj['t njerëz'] = gj.get('t njerëz', 0) + ruaj(f't/{k}.webp', base64.b64decode(v))
# ---- teksturat dhe zërat
for d in ('t', 'a'):
    for f in sorted(os.listdir(f'{L}/{d}')): gj[d] = gj.get(d, 0) + ruaj(f'{d}/{f}', open(f'{L}/{d}/{f}', 'rb').read())
# ---- kamerat e menysë: pamjet e palëvizshme mbeten; të lëvizshmet ndahen në kuadro, secili webp më vete, pa u ngjeshur prapë
def pjese(b, i, e):
    while i + 8 <= e:
        k = b[i:i + 4]; n = struct.unpack('<I', b[i + 4:i + 8])[0]; yield k, b[i + 8:i + 8 + n]; i += 8 + n + (n & 1)
def u24(b, i): return b[i] | b[i + 1] << 8 | b[i + 2] << 16
def webp(w, h, P):
    alfa = any(k == b'ALPH' for k, _ in P) or any(k == b'VP8L' for k, _ in P)
    x = b''
    if any(k == b'ALPH' for k, _ in P): x = b'VP8X' + struct.pack('<I', 10) + bytes([0x10, 0, 0, 0]) + struct.pack('<I', w - 1)[:3] + struct.pack('<I', h - 1)[:3]
    for k, d in P: x += k + struct.pack('<I', len(d)) + d + (b'\0' if len(d) & 1 else b'')
    return b'RIFF' + struct.pack('<I', 4 + len(x)) + b'WEBP' + x
for f in sorted(os.listdir(L + '/kam/2')):
    b = open(f'{L}/kam/2/{f}', 'rb').read(); C = list(pjese(b, 12, len(b))); n = f[:-5]
    if not any(k == b'ANMF' for k, _ in C): gj['kam'] = gj.get('kam', 0) + ruaj(f'kam/{n}.webp', b); continue
    X = next(d for k, d in C if k == b'VP8X'); W, H = u24(X, 4) + 1, u24(X, 7) + 1; K = []; T = b''
    for k, d in C:
        if k != b'ANMF': continue
        x, y, w, h, ms, fl = u24(d, 0) * 2, u24(d, 3) * 2, u24(d, 6) + 1, u24(d, 9) + 1, u24(d, 12), d[15]
        q = webp(w, h, [p for p in pjese(d, 16, len(d)) if p[0] in (b'ALPH', b'VP8 ', b'VP8L')]); K.append([len(T), len(q), x, y, w, h, ms, fl & 1, (fl >> 1) & 1]); T += q
    # kreu: [vendi, gjatësia, x, y, w, h, ms, hedhja, pa përzierje]
    h = json.dumps({'w': W, 'h': H, 'k': K}, separators=(',', ':')).encode(); h += b' ' * (-(len(h) + 4) % 4)
    gj['kam'] = gj.get('kam', 0) + ruaj(f'kam/{n}.klip', struct.pack('<I', len(h)) + h + T)
print({k: f'{v / 1e6:.1f} MB' for k, v in gj.items()})
