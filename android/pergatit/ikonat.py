#!/usr/bin/env python3
"""ikonat.py: ikonat e aplikacionit nga loja/ikona (PIL). Rezultati rri te app/res/mipmap-*."""
import os
from PIL import Image, ImageDraw
A = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); I = os.path.join(A, '..', 'loja', 'ikona')
def ruaj(im, d, n): os.makedirs(f'{A}/app/res/{d}', exist_ok=True); im.save(f'{A}/app/res/{d}/{n}.webp', quality=92, method=6)
q = Image.open(f'{I}/512.png').convert('RGBA')
for d, m in (('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)):
    # telefonat e vjetër e shfaqin ikonën ashtu si është: qoshe të rrumbullakta dhe pak hapësirë anash
    s = m * 4; k = Image.new('L', (s, s), 0); p = s * .04; ImageDraw.Draw(k).rounded_rectangle((p, p, s - p, s - p), s * .2, fill=255)
    z = round(s - 2 * p); f = Image.new('RGBA', (s, s), (0, 0, 0, 0)); f.paste(q.resize((z, z), Image.LANCZOS), (round(p), round(p))); f.putalpha(k); ruaj(f.resize((m, m), Image.LANCZOS), f'mipmap-{d}', 'ikona')
ruaj(Image.open(f'{I}/m512.png').convert('RGB').resize((432, 432), Image.LANCZOS), 'mipmap-xxxhdpi', 'ikona_para')
