#!/usr/bin/env python3
"""nderto.py [prove|lesho]: e ndërton APK-në pa Android Studio.

Çka duhet (rrugët jepen me variabla të mjedisit):
  KOTLINC      bin/kotlinc (Kotlin 2.x)            R8   r8.jar
  ANDROID_JAR  android.jar (API 34 ose më e re)     FRAMEWORK  APK/JAR me burimet e Android-it për aapt2 (zakonisht i njëjti android.jar)
  aapt2, zipalign, apksigner, javac, java në PATH
  ASETE        skedarët e lojës që i bën pergatit/ (parazgjedhja: android/asete; shih README.md)
Për "lesho": CELESI (keystore), CELESI_FJ (skedar me fjalëkalimin), CELESI_EMRI (alias, parazgjedhja lugati).
Rezultati: ndertimi/lugati-prove.apk ose ndertimi/lugati.apk
"""
import hashlib, os, shutil, subprocess, sys, time
from concurrent.futures import ThreadPoolExecutor

A = os.path.dirname(os.path.abspath(__file__)); E = os.environ; lloji = sys.argv[1] if len(sys.argv) > 1 else 'prove'; prove = lloji != 'lesho'
KOTLINC = E.get('KOTLINC', 'kotlinc'); R8 = E.get('R8', 'r8.jar'); JAR = E.get('ANDROID_JAR', 'android.jar'); FW = E.get('FRAMEWORK', JAR); ASETE = E.get('ASETE', f'{A}/asete'); N = E.get('NDERTIMI', f'{A}/ndertimi'); G = f'{N}/{lloji}'
ID, MIN, SYNIMI, EMRI = 'io.github.lugati26.lugati', 24, 35, '1.0'
E['JAVA_TOOL_OPTIONS'] = ''; E['_JAVA_OPTIONS'] = ''
t0 = time.time()
def thuaj(s): print(f'[{time.time() - t0:5.1f}s] {s}', flush=True)
def bej(*k, **a):
    r = subprocess.run([str(x) for x in k], capture_output=True, text=True, **a); o = '\n'.join(l for l in (r.stdout + r.stderr).splitlines() if not l.startswith(('Picked up', 'warning:')))
    if r.returncode: print(o[-6000:]); sys.exit(f'DËSHTOI: {k[0]}')
    return o
def skedaret(d, b): return sorted(os.path.join(p, f) for p, _, L in os.walk(d) for f in L if f.endswith(b))
def shenja(L, *x):
    h = hashlib.sha256(repr(x).encode())
    for f in L: h.update(f.encode()); h.update(open(f, 'rb').read())
    return h.hexdigest()
def kesh(emri, sh, dalja, f):
    """përsërit një hap vetëm kur ka ndërruar burimi"""
    s = f'{G}/{emri}.sha'
    if all(os.path.exists(d) for d in dalja) and os.path.exists(s) and open(s).read() == sh: return
    f(); open(s, 'w').write(sh)

if not os.path.isdir(f'{ASETE}/m'): sys.exit(f'Mungon {ASETE}: së pari python3 pergatit/pergatit.py ../loja asete dhe node pergatit/piq.js ../loja asete')
os.makedirs(G, exist_ok=True); tani = time.time(); T = time.gmtime(tani + 3600)  # ora e Prishtinës në dimër
KODI = int(time.strftime('%y%m%d', T)) * 100 + T.tm_hour; VER = time.strftime('%d.%m.%Y, %H:%M', T)
W = ['-nowarn', '-no-reflect', '-jvm-target', '11', '-Xno-param-assertions', '-Xno-call-assertions', '-Xno-receiver-assertions']

def burimet():
    shutil.rmtree(f'{G}/res', ignore_errors=True); shutil.copytree(f'{A}/app/res', f'{G}/res'); os.makedirs(f'{G}/res/values', exist_ok=True)
    open(f'{G}/res/values/versioni.xml', 'w', encoding='utf-8').write(f'<?xml version="1.0" encoding="utf-8"?>\n<resources><string name="versioni" translatable="false">{VER}</string></resources>\n')
    bej('aapt2', 'compile', '--dir', f'{G}/res', '-o', f'{G}/res.zip'); shutil.rmtree(f'{G}/gen', ignore_errors=True); os.makedirs(f'{G}/gen')
    m = open(f'{A}/app/AndroidManifest.xml', encoding='utf-8').read().replace('<manifest ', f'<manifest package="{ID}" ', 1); open(f'{G}/AndroidManifest.xml', 'w', encoding='utf-8').write(m)
    bej('aapt2', 'link', '-I', FW, '--manifest', f'{G}/AndroidManifest.xml', '-A', ASETE, '-A', f'{A}/app/asete', '--java', f'{G}/gen', '--custom-package', 'lugati.app', '--proguard', f'{G}/mbaj.pro', '--min-sdk-version', MIN, '--target-sdk-version', SYNIMI, '--version-code', KODI, '--version-name', EMRI, '--replace-version', '-0', '.webp', '-0', '.mp3', '-0', '.klip', *(['--debug-mode'] if prove else []), '-o', f'{G}/b.apk', f'{G}/res.zip')
    thuaj('burimet dhe asetet')
def berthama():
    L = skedaret(f'{A}/core/src', '.kt'); kesh('core', shenja(L, W), [f'{G}/core.jar'], lambda: bej(KOTLINC, f'{A}/core/src', *W, '-d', f'{G}/core.jar')); thuaj('motori dhe loja')
with ThreadPoolExecutor(2) as x: [f.result() for f in (x.submit(burimet), x.submit(berthama))]

# te APK-ja e provës hyjnë edhe roboti dhe skenat
KOD = [f'{A}/app/kod'] + ([f'{A}/app/prove', f'{A}/prova/te_dyja'] if prove else [])
def aplikacioni():
    bej(KOTLINC, *KOD, f'{G}/gen', *W, '-classpath', f'{G}/core.jar:{JAR}', '-d', f'{G}/app.jar'); shutil.rmtree(f'{G}/r', ignore_errors=True); bej('javac', '-nowarn', '--release', '11', '-d', f'{G}/r', *skedaret(f'{G}/gen', '.java')); bej('jar', 'uf', f'{G}/app.jar', '-C', f'{G}/r', '.')
kesh('app', shenja([f for d in KOD for f in skedaret(d, '.kt')] + [f'{G}/core.jar'] + skedaret(f'{G}/gen', '.java'), W), [f'{G}/app.jar'], aplikacioni); thuaj('pjesa e telefonit')

lib = os.path.join(os.path.dirname(os.path.dirname(os.path.realpath(shutil.which(KOTLINC) or KOTLINC))), 'lib', 'kotlin-stdlib.jar')
def lib_java():
    """disa android.jar nuk i kanë klasat java.*: atëherë merren nga JDK-ja"""
    import zipfile
    if 'java/lang/Object.class' in zipfile.ZipFile(JAR).namelist(): return []
    return ['--lib', os.path.dirname(os.path.dirname(os.path.realpath(shutil.which('java'))))]
def dex():
    shutil.rmtree(f'{G}/dex', ignore_errors=True); os.makedirs(f'{G}/dex')
    o = bej('java', '-Xmx3g', '-cp', R8, 'com.android.tools.r8.R8', '--release', '--min-api', MIN, *lib_java(), '--lib', JAR, '--pg-conf', f'{A}/app/rregullat.pro', '--pg-conf', f'{G}/mbaj.pro', *(['--pg-conf', f'{A}/app/prove/rregullat.pro'] if prove else []), '--output', f'{G}/dex', f'{G}/core.jar', f'{G}/app.jar', lib); print(o[:3000]) if o.strip() else None
kesh('dex', shenja([f'{G}/core.jar', f'{G}/app.jar', f'{A}/app/rregullat.pro', f'{G}/mbaj.pro']), [f'{G}/dex/classes.dex'], dex); thuaj('dex ' + str(os.path.getsize(f'{G}/dex/classes.dex')))

shutil.copy(f'{G}/b.apk', f'{G}/c.apk'); bej('zip', '-q', '-j', f'{G}/c.apk', *skedaret(f'{G}/dex', '.dex')); dalja = f'{N}/lugati' + ('-prove' if prove else '') + '.apk'
for f in (dalja, f'{G}/d.apk'):
    if os.path.exists(f): os.remove(f)
bej('zipalign', '-f', '-p', '4', f'{G}/c.apk', f'{G}/d.apk')
if prove:
    k, fj, al = f'{N}/prove.p12', 'pass:provaprova', 'prove'
    if not os.path.exists(k): bej('keytool', '-genkeypair', '-keystore', k, '-storetype', 'PKCS12', '-storepass', 'provaprova', '-alias', 'prove', '-keyalg', 'RSA', '-keysize', '2048', '-validity', '10000', '-dname', 'CN=Prove')
else: k, fj, al = E['CELESI'], 'file:' + E['CELESI_FJ'], E.get('CELESI_EMRI', 'lugati')
bej('apksigner', 'sign', '--ks', k, '--ks-pass', fj, '--ks-key-alias', al, '--v4-signing-enabled', 'false', '--out', dalja, f'{G}/d.apk'); print(bej('apksigner', 'verify', '-v', dalja).splitlines()[0]); thuaj(f'{dalja} {os.path.getsize(dalja) / 1e6:.1f} MB, versioni {KODI}')
