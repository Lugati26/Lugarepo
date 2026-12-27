// Vizatimi 2D në telefon. Loja i regjistron komandat në një listë; ekrani i luan mbi Canvas-in e vet kur t'i vijë radha.
package lugati.app

import android.content.Context
import android.content.res.AssetManager
import android.graphics.*
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MotionEvent
import android.view.View
import lugati.m3.Foto
import lugati.ui.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.*

/** Shkronjat e lojës. */
object Shkronjat {
    private val T = arrayOfNulls<Typeface>(Shkr.entries.size)
    fun hap(am: AssetManager) { if (T[0] != null) return
        fun t(n: String): Typeface = try { Typeface.createFromAsset(am, "shkronja/$n.ttf") } catch (e: RuntimeException) { Log.w("LUGATI", "shkronja $n", e); Typeface.DEFAULT_BOLD }
        T[Shkr.S500.ordinal] = t("SairaSemiCondensed-Medium"); T[Shkr.S700.ordinal] = t("SairaSemiCondensed-Bold"); T[Shkr.S800.ordinal] = t("SairaSemiCondensed-ExtraBold"); T[Shkr.VT.ordinal] = t("VT323-Regular")
        T[Shkr.MONO.ordinal] = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD); T[Shkr.SANS7.ordinal] = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); T[Shkr.SANS9.ordinal] = Typeface.create("sans-serif-black", Typeface.NORMAL)
    }
    operator fun get(i: Int): Typeface = T[i] ?: Typeface.DEFAULT
    fun penda() = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).also { it.hinting = Paint.HINTING_OFF }
}

/** Foto për vizatim 2D. Lirohet te filli i ekranit, që të mos hiqet sa po vizatohet. */
class FigAnd(@JvmField val bm: Bitmap) : Figure {
    override val w = bm.width; override val h = bm.height
    override fun liro() { UI_.post { bm.recycle() } }
    companion object { private val UI_ = Handler(Looper.getMainLooper()) }
}

/** Komandat e një pamjeje, të paketuara: kodet, numrat, ngjyrat dhe objektet. */
class Lista {
    @JvmField var k = ByteArray(1024); @JvmField var nk = 0; @JvmField var v = FloatArray(8192); @JvmField var nv = 0; @JvmField var i = IntArray(2048); @JvmField var ni = 0; @JvmField var o = arrayOfNulls<Any>(1024); @JvmField var no = 0
    fun op(c: Int) { if (nk == k.size) k = k.copyOf(nk * 2); k[nk++] = c.toByte() }
    fun f(x: Float) { if (nv == v.size) v = v.copyOf(nv * 2); v[nv++] = x }
    fun n(x: Int) { if (ni == i.size) i = i.copyOf(ni * 2); i[ni++] = x }
    fun o(x: Any?) { if (no == o.size) o = o.copyOf(no * 2); o[no++] = x }
    fun zbraz() { o.fill(null, 0, no); nk = 0; nv = 0; ni = 0; no = 0 }
}
private const val RUAJ = 0; private const val KTHE = 1; private const val ZHV = 2; private const val RROT = 3; private const val SHK = 4; private const val PRE = 5; private const val PRER = 6; private const val KUTI = 7; private const val KUTIV = 8; private const val MBUSH = 9; private const val VIJE = 10; private const val FIG = 11; private const val TEKST = 12; private const val FSHI = 13

/** I luan komandat mbi një Canvas. */
class Penda {
    private val m = Paint(Paint.ANTI_ALIAS_FLAG); private val s = Paint(Paint.ANTI_ALIAS_FLAG).also { it.style = Paint.Style.STROKE }; private val t = Shkronjat.penda(); private val b = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG); private val x = Paint().also { it.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }; private val r = RectF()
    private fun ngj(p: Paint, c: Int, sh: Any?) { p.color = c; p.shader = sh as Shader? }
    fun luaj(c: Canvas, L: Lista) {
        val v = L.v; val i = L.i; val o = L.o; var a = 0; var q = 0; var z = 0
        for (j in 0 until L.nk) when (L.k[j].toInt()) {
            RUAJ -> c.save()
            KTHE -> c.restore()
            ZHV -> { c.translate(v[a], v[a + 1]); a += 2 }
            RROT -> c.rotate(v[a++])
            SHK -> { c.scale(v[a], v[a + 1]); a += 2 }
            PRE -> { c.clipRect(v[a], v[a + 1], v[a + 2], v[a + 3]); a += 4 }
            PRER -> c.clipPath(o[z++] as Path)
            KUTI -> { ngj(m, i[q++], o[z++]); val rr = v[a + 4]; if (rr > 0) { r.set(v[a], v[a + 1], v[a + 2], v[a + 3]); c.drawRoundRect(r, rr, rr, m) } else c.drawRect(v[a], v[a + 1], v[a + 2], v[a + 3], m); a += 5 }
            KUTIV -> { ngj(s, i[q++], o[z++]); s.strokeWidth = v[a + 5]; s.strokeCap = Paint.Cap.BUTT; s.strokeJoin = Paint.Join.MITER; val rr = v[a + 4]; if (rr > 0) { r.set(v[a], v[a + 1], v[a + 2], v[a + 3]); c.drawRoundRect(r, rr, rr, s) } else c.drawRect(v[a], v[a + 1], v[a + 2], v[a + 3], s); a += 6 }
            MBUSH -> { ngj(m, i[q++], o[z + 1]); c.drawPath(o[z] as Path, m); z += 2 }
            VIJE -> { ngj(s, i[q], o[z + 1]); val rr = i[q + 1] == 1; q += 2; s.strokeWidth = v[a++]; s.strokeCap = if (rr) Paint.Cap.ROUND else Paint.Cap.BUTT; s.strokeJoin = if (rr) Paint.Join.ROUND else Paint.Join.MITER; c.drawPath(o[z] as Path, s); z += 2 }
            FIG -> { val bm = o[z++] as Bitmap; b.alpha = i[q++]; val sx = v[a]; val sy = v[a + 1]; val sw = v[a + 2]; val sh = v[a + 3]; r.set(v[a + 4], v[a + 5], v[a + 4] + v[a + 6], v[a + 5] + v[a + 7]); a += 8
                if (!bm.isRecycled) { if (sx == 0f && sy == 0f && sw == bm.width.toFloat() && sh == bm.height.toFloat()) c.drawBitmap(bm, null, r, b) else { c.save(); c.clipRect(r); c.translate(r.left, r.top); c.scale(r.width() / sw, r.height() / sh); c.translate(-sx, -sy); c.drawBitmap(bm, 0f, 0f, b); c.restore() } } }
            TEKST -> { val e = o[z] as String; val X = v[a]; val Y = v[a + 1]; t.typeface = Shkronjat[i[q + 2]]; t.textSize = v[a + 2]; val hj = i[q + 1]; val rr = v[a + 3]; val dy = v[a + 4]
                if (hj != 0 && rr <= 0f) { t.clearShadowLayer(); ngj(t, hj, null); c.drawText(e, X, Y + dy, t) }
                ngj(t, i[q], o[z + 1]); if (hj != 0 && rr > 0f) t.setShadowLayer(rr, 0f, dy, hj) else t.clearShadowLayer(); c.drawText(e, X, Y, t); a += 5; q += 3; z += 2 }
            FSHI -> { c.drawRect(v[a], v[a + 1], v[a + 2], v[a + 3], x); a += 4 }
        }
    }
}

/** Kanavace që regjistron. [s]: sa piksela ka një njësi; çdo madhësi kthehet menjëherë në piksela, që shkronjat e hijet të dalin të mprehta. */
open class Regjistrues(@JvmField var s: Double) : Kanavace {
    @JvmField var L = Lista(); private var al = 1.0; private var st = DoubleArray(32); private var ns = 0
    /** pas çdo komande; tabela e vizaton menjëherë */
    protected open fun beri() {}
    fun nise(l: Lista) { L = l; al = 1.0; ns = 0 }
    private fun f(x: Double) = L.f((x * s).toFloat())
    private fun a(c: Int): Int = if (al >= 1.0) c else (((c ushr 24) * al + .5).toInt() shl 24) or (c and 0xffffff)
    private class Sh(val b: Boje, val s: Double) { private val h = ((b.x0 * 31 + b.y0) * 31 + b.x1 * 7 + b.y1 * 3 + s).hashCode() * 31 + b.ng.contentHashCode() * 7 + b.nd.contentHashCode() + b.lloj; override fun hashCode() = h
        override fun equals(other: Any?) = other is Sh && other.h == h && other.s == s && other.b.lloj == b.lloj && other.b.x0 == b.x0 && other.b.y0 == b.y0 && other.b.x1 == b.x1 && other.b.y1 == b.y1 && other.b.ng.contentEquals(b.ng) && other.b.nd.contentEquals(b.nd) }
    private val shs = object : LinkedHashMap<Sh, Shader>(32, .75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<Sh, Shader>?) = size > 96 }
    private fun boja(b: Boje) { if (b.lloj == 0) { L.n(a(b.c)); L.o(null) } else { L.n(a(-1)); L.o(shs.getOrPut(Sh(b, s)) { if (b.lloj == 1) LinearGradient((b.x0 * s).toFloat(), (b.y0 * s).toFloat(), (b.x1 * s).toFloat(), (b.y1 * s).toFloat(), b.ng!!, b.nd, Shader.TileMode.CLAMP) else RadialGradient((b.x0 * s).toFloat(), (b.y0 * s).toFloat(), max(.01, b.x1 * s).toFloat(), b.ng!!, b.nd, Shader.TileMode.CLAMP) }) } }

    override fun ruaj() { if (ns == st.size) st = st.copyOf(ns * 2); st[ns++] = al; L.op(RUAJ); beri() }
    override fun kthe() { al = st[--ns]; L.op(KTHE); beri() }
    override fun zhvendos(x: Double, y: Double) { L.op(ZHV); f(x); f(y); beri() }
    override fun rrotullo(a: Double) { L.op(RROT); L.f((a * 180 / PI).toFloat()); beri() }
    override fun shkalle(x: Double, y: Double) { L.op(SHK); L.f(x.toFloat()); L.f(y.toFloat()); beri() }
    override fun prerje(x: Double, y: Double, w: Double, h: Double, r: Double) { if (r > 0) { val q = min(r, min(w, h) / 2) * s; L.op(PRER); L.o(Path().also { it.addRoundRect(RectF((x * s).toFloat(), (y * s).toFloat(), ((x + w) * s).toFloat(), ((y + h) * s).toFloat()), q.toFloat(), q.toFloat(), Path.Direction.CW) }) } else { L.op(PRE); f(x); f(y); f(x + w); f(y + h) }; beri() }
    override fun alfa(a: Double) { al *= a.coerceIn(.0, 1.0) }
    override fun kuti(x: Double, y: Double, w: Double, h: Double, b: Boje, r: Double) { L.op(KUTI); f(x); f(y); f(x + w); f(y + h); f(min(r, min(w, h) / 2)); boja(b); beri() }
    override fun kutiVije(x: Double, y: Double, w: Double, h: Double, tr: Double, b: Boje, r: Double) { L.op(KUTIV); f(x); f(y); f(x + w); f(y + h); f(min(r, min(w, h) / 2)); f(tr); boja(b); beri() }

    // hija e një kutie: vizatohet një herë e turbulluar, në madhësi të vogël, dhe mbahet
    private class Hj(val w: Int, val h: Int, val r: Int, val b: Int, val c: Int) { override fun hashCode() = (((w * 31 + h) * 31 + r) * 31 + b) * 31 + c; override fun equals(other: Any?) = other is Hj && other.w == w && other.h == h && other.r == r && other.b == b && other.c == c }
    private class HjB(val bm: Bitmap, val q: Float, val m: Float)
    private val hjs = object : LinkedHashMap<Hj, HjB>(32, .75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<Hj, HjB>?) = size > 48 }
    override fun hije(x: Double, y: Double, w: Double, h: Double, r: Double, blur: Double, c: Int) { if (w <= 0 || h <= 0) return; val W = (w * s).toFloat(); val H = (h * s).toFloat(); val sig = max(.5, blur / 2 * s).toFloat(); val rr = (min(r, min(w, h) / 2) * s).toFloat(); val rgb = c or (0xff shl 24)
        val e = hjs.getOrPut(Hj(W.roundToInt(), H.roundToInt(), rr.roundToInt(), (sig * 8).roundToInt(), rgb)) { val q = min(1f, 5f / sig); val m = ceil(3 * sig * q) + 1; val bm = Bitmap.createBitmap(max(1, ceil(W * q + 2 * m).toInt()), max(1, ceil(H * q + 2 * m).toInt()), Bitmap.Config.ARGB_8888); val p = Paint(Paint.ANTI_ALIAS_FLAG); p.color = rgb; val z = sig * q; if (z > .52f) p.maskFilter = BlurMaskFilter((z - .5f) / .57735f, BlurMaskFilter.Blur.NORMAL); Canvas(bm).drawRoundRect(RectF(m, m, m + W * q, m + H * q), rr * q, rr * q, p); HjB(bm, q, m) }
        L.op(FIG); L.f(0f); L.f(0f); L.f(e.bm.width.toFloat()); L.f(e.bm.height.toFloat()); L.f((x * s).toFloat() - e.m / e.q); L.f((y * s).toFloat() - e.m / e.q); L.f(e.bm.width / e.q); L.f(e.bm.height / e.q); L.n(a(c) ushr 24); L.o(e.bm); beri() }

    private class Rr(val s: Double, val p: Path)
    private fun rruga(p: Rruge): Path { (p.kesh as? Rr)?.let { if (it.s == s) return it.p }; val q = Path(); var i = 0; val v = p.v; fun n(): Float { return (v[i++] * s).toFloat() }; for (k in p.k) when (k) { 0 -> { val x = n(); q.moveTo(x, n()) }; 1 -> { val x = n(); q.lineTo(x, n()) }; 2 -> { val a = n(); val b = n(); val c = n(); val d = n(); val x = n(); q.cubicTo(a, b, c, d, x, n()) }; else -> q.close() }; p.kesh = Rr(s, q); return q }
    override fun mbush(p: Rruge, b: Boje) { L.op(MBUSH); L.o(rruga(p)); boja(b); beri() }
    override fun vije(p: Rruge, tr: Double, b: Boje, rrumb: Boolean) { L.op(VIJE); f(tr); L.o(rruga(p)); boja(b); L.n(if (rrumb) 1 else 0); beri() }
    override fun figure(f: Figure, sx: Double, sy: Double, sw: Double, sh: Double, x: Double, y: Double, w: Double, h: Double) { L.op(FIG); L.f(sx.toFloat()); L.f(sy.toFloat()); L.f(sw.toFloat()); L.f(sh.toFloat()); f(x); f(y); f(w); f(h); L.n((255 * al + .5).toInt()); L.o((f as FigAnd).bm); beri() }
    override fun tekst(t: String, x: Double, y: Double, f: Shkr, m: Double, b: Boje, hije: Int, blur: Double, dy: Double) { L.op(TEKST); f(x); f(y); f(m); val z = blur / 2 * s; L.f(if (blur <= 0) 0f else max(.02, (z - .5) / .57735).toFloat()); f(dy); L.o(t); boja(b); val h = a(hije); L.n(if (h ushr 24 == 0) 0 else if (h ushr 24 == 255) (254 shl 24) or (h and 0xffffff) else h); L.n(f.ordinal); beri() }
    protected fun fshi(x: Double, y: Double, w: Double, h: Double) { L.op(FSHI); f(x); f(y); f(x + w); f(y + h); beri() }
}

/** Tabelë jashtë ekranit: çdo komandë vizatohet menjëherë mbi foton e vet. */
class TabeleAnd(w: Int, h: Int) : Regjistrues(1.0), Tabele {
    private val bm: Bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); private val c = Canvas(bm); private val p = Penda()
    override fun beri() { p.luaj(c, L); L.zbraz() }
    override fun pastro(x: Double, y: Double, w: Double, h: Double) = fshi(x, y, w, h)
    override val pamje: Figure = FigAnd(bm)
    override fun foto(): Foto { val w = bm.width; val h = bm.height; val r = IntArray(w * h); bm.getPixels(r, 0, w, 0, 0, w, h); for (i in r.indices) { val q = r[i]; r[i] = (q and -0xff0100) or ((q shr 16) and 255) or ((q and 255) shl 16) }; val b = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.LITTLE_ENDIAN); b.asIntBuffer().put(r); b.position(0); return Foto(w, h, b) }
}

/** Xhami mbi lojën: butonat, titrat, menyja. Merr listën e fundit që e la gati filli i lojës. */
class Mbulesa(ctx: Context) : View(ctx) {
    private val gati = AtomicReference<Lista?>(); private val lira = ConcurrentLinkedQueue<Lista>(); private var tash: Lista? = null; private val p = Penda()
    @JvmField var prekja: ((MotionEvent) -> Unit)? = null; @JvmField var masa: (() -> Unit)? = null; /** sa herë u vizatua (për provë) */ @JvmField @Volatile var vizatime = 0
    fun boshe(): Lista = lira.poll() ?: Lista()
    fun shfaq(l: Lista) { gati.getAndSet(l)?.let { it.zbraz(); lira.add(it) }; postInvalidateOnAnimation() }
    override fun onDraw(c: Canvas) { gati.getAndSet(null)?.let { n -> tash?.let { it.zbraz(); lira.add(it) }; tash = n }; val l = tash ?: return; vizatime++; val q = c.save(); try { p.luaj(c, l) } catch (e: RuntimeException) { Log.e("LUGATI", "vizatimi", e) } finally { c.restoreToCount(q) } }
    /** gjatë lojës gishti ecën lirisht deri te skajet (prozhektori): gjesti "Prapa" i telefonit vlen vetëm në meny dhe te dritaret */
    private var lire = false
    fun skajet(v: Boolean) { lire = v; if (Build.VERSION.SDK_INT >= 29) systemGestureExclusionRects = if (v) listOf(Rect(0, 0, width, height)) else emptyList() }
    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) { skajet(lire); masa?.invoke() }
    @android.annotation.SuppressLint("ClickableViewAccessibility") override fun onTouchEvent(e: MotionEvent): Boolean { prekja?.invoke(e); return true }
    override fun onHoverEvent(e: MotionEvent): Boolean { prekja?.invoke(e); return true }
}
