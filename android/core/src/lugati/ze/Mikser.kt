// Mikseri i zërit: i njëjti graf si te faqja (Web Audio), i llogaritur këtu që të dalë njësoj në çdo telefon.
// korridori → filtri i derës + jehona e gjatë; lifti + jehona e shkurtër; sfondi; pastaj dy kufizues.
package lugati.ze

import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.*

const val Q = 512 // sa mostra llogariten njëherësh

/** Filtër i rendit të dytë, me formulat e Web Audio (Q në dB për të ultin e të lartin). */
class Biq { private var b0 = 1.0; private var b1 = .0; private var b2 = .0; private var a1 = .0; private var a2 = .0; private val z = DoubleArray(4)
    private fun ve(p0: Double, p1: Double, p2: Double, q0: Double, q1: Double, q2: Double) { b0 = p0 / q0; b1 = p1 / q0; b2 = p2 / q0; a1 = q1 / q0; a2 = q2 / q0 }
    fun ulet(hz: Int, f: Double, q: Double = 1.0) { val w = 2 * PI * min(f, hz * .499) / hz; val c = cos(w); val a = sin(w) / (2 * 10.0.pow(q / 20)); ve((1 - c) / 2, 1 - c, (1 - c) / 2, 1 + a, -2 * c, 1 - a) }
    fun larte(hz: Int, f: Double, q: Double = 1.0) { val w = 2 * PI * f / hz; val c = cos(w); val a = sin(w) / (2 * 10.0.pow(q / 20)); ve((1 + c) / 2, -(1 + c), (1 + c) / 2, 1 + a, -2 * c, 1 - a) }
    fun maja(hz: Int, f: Double, q: Double, g: Double) { val w = 2 * PI * f / hz; val c = cos(w); val a = sin(w) / (2 * q); val A = 10.0.pow(g / 40); ve(1 + a * A, -2 * c, 1 - a * A, 1 + a / A, -2 * c, 1 - a / A) }
    fun nje(x: Float, k: Int = 0): Float { val y = b0 * x + z[k]; z[k] = b1 * x - a1 * y + z[k + 1]; z[k + 1] = b2 * x - a2 * y; return y.toFloat() }
    fun hap(x: FloatArray, o: Int, n: Int, k: Int) { var u = z[k]; var v = z[k + 1]; for (i in o until o + n) { val a = x[i]; val y = b0 * a + u; u = b1 * a - a1 * y + v; v = b2 * a - a2 * y; x[i] = y.toFloat() }; if (abs(u) < 1e-20) u = .0; if (abs(v) < 1e-20) v = .0; z[k] = u; z[k + 1] = v } }

class Fft(val n: Int) { private val c = FloatArray(n / 2) { cos(2 * PI * it / n).toFloat() }; private val s = FloatArray(n / 2) { -sin(2 * PI * it / n).toFloat() }; private val rv = IntArray(n).also { r -> var lg = 0; while (1 shl lg < n) lg++; for (i in 0 until n) r[i] = Integer.reverse(i) ushr (32 - lg) }
    fun hap(re: FloatArray, im: FloatArray) { for (i in 0 until n) { val j = rv[i]; if (j > i) { var t = re[i]; re[i] = re[j]; re[j] = t; t = im[i]; im[i] = im[j]; im[j] = t } }
        var i = 0; while (i < n) { val a = re[i + 1]; val b = im[i + 1]; re[i + 1] = re[i] - a; im[i + 1] = im[i] - b; re[i] += a; im[i] += b; i += 2 }
        var h = 2; while (h < n) { val st = n / (2 * h); var o = 0; while (o < n) { var k = 0; for (j in o until o + h) { val wr = c[k]; val wi = s[k]; k += st; val m = j + h; val xr = re[m] * wr - im[m] * wi; val xi = re[m] * wi + im[m] * wr; re[m] = re[j] - xr; im[m] = im[j] - xi; re[j] += xr; im[j] += xi }; o += 2 * h }; h *= 2 } } }

/** Një pjesë e përgjigjes së jehonës, në copa të barabarta prej B mostrash; majtas e djathtas në një FFT të vetme. */
private class Copa(ir: Array<FloatArray>, nga: Int, deri: Int, val B: Int, val ft: Fft) { val P = (deri - nga + B - 1) / B; private val k = B + 1; private val H = Array(P) { FloatArray(4 * k) }; private val X = Array(P) { FloatArray(4 * k) }; private var cur = 0; val re = FloatArray(2 * B); val im = FloatArray(2 * B); private val Y = FloatArray(4 * k)
    init { for (p in 0 until P) { re.fill(0f); im.fill(0f); for (i in 0 until B) { val j = nga + p * B + i; if (j < deri) { re[i] = ir[0][j]; im[i] = ir[1][j] } }; ft.hap(re, im); ndaj(H[p]) } }
    private fun ndaj(o: FloatArray) { val n = 2 * B; for (i in 0..B) { val j = (n - i) and (n - 1); val a = re[i]; val b = im[i]; val c = re[j]; val d = im[j]; o[4 * i] = (a + c) * .5f; o[4 * i + 1] = (b - d) * .5f; o[4 * i + 2] = (b + d) * .5f; o[4 * i + 3] = (c - a) * .5f } }
    /** re/im mbushur me (blloku i vjetër, blloku i ri) */
    fun hyn() { ft.hap(re, im); cur = (cur + P - 1) % P; ndaj(X[cur]); Y.fill(0f) }
    fun shuma(a: Int, b: Int) { val y = Y; for (p in a until b) { val x = X[(cur + p) % P]; val h = H[p]; var i = 0; while (i < y.size) { val x0 = x[i]; val x1 = x[i + 1]; val x2 = x[i + 2]; val x3 = x[i + 3]; val h0 = h[i]; val h1 = h[i + 1]; val h2 = h[i + 2]; val h3 = h[i + 3]; y[i] += x0 * h0 - x1 * h1; y[i + 1] += x0 * h1 + x1 * h0; y[i + 2] += x2 * h2 - x3 * h3; y[i + 3] += x2 * h3 + x3 * h2; i += 4 } } }
    /** rezultati: re[B..2B) majtas, im[B..2B) djathtas */
    fun del() { val n = 2 * B; val y = Y; for (i in 0..B) { val a = y[4 * i]; val b = y[4 * i + 1]; val c = y[4 * i + 2]; val d = y[4 * i + 3]; re[i] = a - d; im[i] = b + c; if (i > 0 && i < B) { re[n - i] = a + d; im[n - i] = c - b } }
        /* e kundërta: këmbehen pjesët */ ft.hap(im, re); val s = 1f / n; for (i in B until n) { re[i] *= s; im[i] *= s } }
    fun zbraz() { for (x in X) x.fill(0f); cur = 0 } }

/** Jehona: konvolucion i vërtetë, pa vonesë; bishti i gjatë llogaritet nga pak në secilin hap. */
class Kumbues(ir: Array<FloatArray>) { private val n = ir[0].size; private val A = Copa(ir, 0, min(n, 8 * Q), Q, Fft(2 * Q)); private val B2 = 4 * Q; private val T = if (n > 8 * Q) Copa(ir, 8 * Q, n, B2, Fft(2 * B2)) else null
    private val pL = FloatArray(Q); private val pR = FloatArray(Q); private val iL = FloatArray(B2); private val iR = FloatArray(B2); private val vL = FloatArray(B2); private val vR = FloatArray(B2); private var oL = FloatArray(B2); private var oR = FloatArray(B2); private val nL = FloatArray(B2); private val nR = FloatArray(B2); private var j = 0; private var heshtje = Int.MAX_VALUE / 2
    fun hap(L: FloatArray, R: FloatArray, dL: FloatArray, dR: FloatArray, g: Float) { var ka = false; for (i in 0 until Q) if (L[i] != 0f || R[i] != 0f) { ka = true; break }; if (ka) heshtje = 0 else { heshtje += Q; if (heshtje > n + 5 * B2) { if (heshtje < n + 5 * B2 + 2 * Q) { A.zbraz(); T?.zbraz(); pL.fill(0f); pR.fill(0f); for (x in arrayOf(iL, iR, vL, vR, oL, oR, nL, nR)) x.fill(0f); j = 0 } else heshtje = n + 5 * B2 + 3 * Q; return } }
        System.arraycopy(pL, 0, A.re, 0, Q); System.arraycopy(pR, 0, A.im, 0, Q); System.arraycopy(L, 0, A.re, Q, Q); System.arraycopy(R, 0, A.im, Q, Q); System.arraycopy(L, 0, pL, 0, Q); System.arraycopy(R, 0, pR, 0, Q); A.hyn(); A.shuma(0, A.P); A.del(); for (i in 0 until Q) { dL[i] += A.re[Q + i] * g; dR[i] += A.im[Q + i] * g }
        val t = T ?: return; if (j == 0) { System.arraycopy(nL, 0, oL, 0, B2); System.arraycopy(nR, 0, oR, 0, B2); System.arraycopy(vL, 0, t.re, 0, B2); System.arraycopy(vR, 0, t.im, 0, B2); System.arraycopy(iL, 0, t.re, B2, B2); System.arraycopy(iR, 0, t.im, B2, B2); System.arraycopy(iL, 0, vL, 0, B2); System.arraycopy(iR, 0, vR, 0, B2); t.hyn() }
        t.shuma(t.P * j / 4, t.P * (j + 1) / 4); if (j == 3) { t.del(); System.arraycopy(t.re, B2, nL, 0, B2); System.arraycopy(t.im, B2, nR, 0, B2) }
        val o = j * Q; for (i in 0 until Q) { dL[i] += oL[o + i] * g; dR[i] += oR[o + i] * g }; System.arraycopy(L, 0, iL, o, Q); System.arraycopy(R, 0, iR, o, Q); j = (j + 1) and 3 }
    companion object { /** zhurmë që shuhet për t sekonda, e zbutur me lo; fuqia si te Web Audio */
        fun ir(hz: Int, t: Double, lo: Double, r: () -> Double): Array<FloatArray> { val n = (hz * t).toInt(); val d = Array(2) { FloatArray(n) }; var p = .0; for (k in 0..1) { var y = .0; for (i in 0 until n) { y += ((r() * 2 - 1) * exp(-i.toDouble() / hz * 6.9 / t) - y) * lo; d[k][i] = y.toFloat(); p += y * y } }; val s = (1 / max(.000125, sqrt(p / (2.0 * n))) * .00125 * 44100 / hz).toFloat(); for (q in d) for (i in q.indices) q[i] *= s; return d } } }

/** Kufizuesi: i njëjti algoritëm si DynamicsCompressor i shfletuesit. */
class Kompres(private val hz: Int, th: Double, knee: Double, ratio: Double, att: Double, rel: Double) {
    private fun lin(d: Double) = 10.0.pow(d / 20); private fun db(x: Double) = 20 * log10(x); private val T = lin(th); private val sl = 1 / ratio; private val kT = th + knee; private val kL = lin(kT); private val K: Double; private val yk: Double; private val mk: Double
    private fun gju(x: Double, k: Double) = if (x < T) x else T + (1 - exp(-k * (x - T))) / k; private fun ngop(x: Double, k: Double) = if (x < kL) gju(x, k) else lin(yk + sl * (db(x) - kT))
    private fun pjer(x: Double, k: Double): Double { if (x < T) return 1.0; val b = x * 1.001; return (db(gju(b, k)) - db(gju(x, k))) / (db(b) - db(x)) }
    init { var a = .1; var b = 10000.0; var k = 5.0; val x = lin(kT); repeat(15) { if (pjer(x, k) < sl) b = k else a = k; k = sqrt(a * b) }; K = k; yk = db(gju(kL, k)) }
    private val aF = max(.001, att) * hz; private val rF = hz * rel; private val sF = .0025 * hz; private val r2 = lin(2 / sF) - 1; private val y1 = rF * .09; private val y2 = rF * .16; private val y3 = rF * .42; private val y4 = rF * .98
    private val kA = .9999999999999998 * y1 + 1.8432219684323923e-16 * y2 - 1.9373394351676423e-16 * y3 + 8.824516011816245e-18 * y4; private val kB = -1.5788320352845888 * y1 + 2.3305837032074286 * y2 - .9141194204840429 * y3 + .1623677525612032 * y4; private val kC = .5334142869106424 * y1 - 1.272736789213631 * y2 + .9258856042207512 * y3 - .18656310191776226 * y4; private val kD = .08783463138207234 * y1 - .1694162967925622 * y2 + .08588057951595272 * y3 - .00429891410546283 * y4; private val kE = -.042416883008123074 * y1 + .1115693827987602 * y2 - .09764676325265872 * y3 + .028494263462021576 * y4
    private var det = .0; private var cg = 1.0; private var mx = -1.0; private val M = 1023; private val dL = FloatArray(1024); private val dR = FloatArray(1024); private var wr = min(1023, (.006 * hz).toInt()); private var rd = 0
    init { mk = (1 / ngop(1.0, K)).pow(.6) }
    fun hap(L: FloatArray, R: FloatArray) { var i = 0; while (i < Q) { if (det.isNaN() || det.isInfinite()) det = 1.0; val sd = asin(min(1.0, det)) / (.5 * PI); val e: Double; var df = db(cg / sd)
            if (sd > cg) { mx = -1.0; if (df.isNaN() || df.isInfinite()) df = -1.0; val x = .25 * (min(.0, max(-12.0, df)) + 12); val x2 = x * x; e = lin(5 / (kA + kB * x + kC * x2 + kD * x2 * x + kE * x2 * x2)) } else { if (df.isNaN() || df.isInfinite()) df = 1.0; if (mx == -1.0 || mx < df) mx = df; e = 1 - (.25 / max(.5, mx)).pow(1 / aF) }
            for (z in i until i + 32) { val l = L[z]; val r = R[z]; dL[wr] = l; dR[wr] = r; val a = max(abs(l), abs(r)).toDouble(); var at = 1.0; var rt = r2; if (a > T) { at = ngop(a, K) / a; val ad = max(2.0, -db(at)); rt = lin(ad / sF) - 1 }; det = min(1.0, det + (at - det) * (if (at > det) rt else 1.0))
                if (e < 1) cg += (sd - cg) * e else cg = min(1.0, cg * e); val g = (mk * sin(.5 * PI * cg)).toFloat(); L[z] = dL[rd] * g; R[z] = dR[rd] * g; rd = (rd + 1) and M; wr = (wr + 1) and M }; i += 32 } } }

/** vlerë që i afrohet cakut me kohën tc (setTargetAtTime) */
class Rrjedh(@JvmField var v: Double) { @JvmField var c = v; private var tc = .01; fun ve(x: Double, t: Double) { c = x; tc = max(1e-4, t) }; fun hap(s: Double): Double { if (v != c) { v = c + (v - c) * exp(-s / tc); if (abs(v - c) < 1e-6) v = c }; return v } }

/** Burim zëri që mikseri e luan: copë tingulli, zë, sfond që përsëritet, ose zilja. */
abstract class Burim { @JvmField var kan = 1; /** 0 korridori, 1 lifti, 2 sfondi, 3 fjalët në korridor (më pak jehonë) */ @JvmField val g = Rrjedh(1.0); @JvmField var pL = 1f; @JvmField var pR = 1f; @JvmField var prit = 0L; @JvmField var ndalet = Long.MAX_VALUE; /** koha e mikserit kur nisi */ @Volatile @JvmField var t0 = Double.NaN; @Volatile @JvmField var mbaroi = false; abstract fun mbush(m: Mikser, x: FloatArray, n: Int): Boolean }

class Cope(val p: Pcm, nga: Double, sa: Double, r: Double, val cikel: Boolean = false, private val z: Biq? = null) : Burim() { @JvmField val r = Rrjedh(r); private val a = nga * p.hz; private val b = min(p.s.size.toDouble(), (nga + sa) * p.hz); @JvmField var pos = a; private val s = p.s
    override fun mbush(m: Mikser, x: FloatArray, n: Int): Boolean { val st = r.hap(n.toDouble() / m.hz) * p.hz / m.hz; val W = Mikser.W; val N = s.size; val ia = a.toInt(); val gj = b - a
        for (i in 0 until n) { if (pos >= b) { if (!cikel) { x.fill(0f, i, n); return false }; pos -= gj }; val k = pos.toInt(); var w = ((pos - k) * 512).toInt() * 16; var v = 0f; val j = k - 7
            if (j >= 0 && j + 16 <= N && (!cikel || j >= ia && j + 16 <= b)) for (q in j until j + 16) v += s[q] * W[w++] else for (q in j until j + 16) { var y = q; if (cikel) { if (y >= b) y -= gj.toInt() else if (y < ia) y += gj.toInt() }; if (y in 0 until N) v += s[y] * W[w]; w++ }
            x[i] = v; pos += st }
        if (z != null) z.hap(x, 0, n, 0); return true } }

/** zilja e telefonit: dy tinguj që alternojnë shpejt + dridhja; në xhep dëgjohet e mbytur, hap() e nxjerr jashtë */
class Zile(private val hz: Int) : Burim() { private var i = 0L; private var f1 = .0; private var f2 = .0; private val lp = Biq(); private val hp = Biq().also { it.larte(hz, 120.0) }; private val f = Rrjedh(950.0); private val v = Rrjedh(.55)
    init { g.v = 1.0; prit = (.05 * hz).toLong() }
    private fun blep(t0: Double, d: Double): Double { var t = t0; return if (t < d) { t /= d; t + t - t * t - 1 } else if (t > 1 - d) { t = (t - 1) / d; t * t + t + t + 1 } else .0 }
    fun hapet() { f.ve(5200.0, .12); v.ve(.8, .12) }
    fun shuhet(tani: Long) { v.ve(.0, .015); ndalet = tani + (.12 * hz).toLong() }
    override fun mbush(m: Mikser, x: FloatArray, n: Int): Boolean { lp.ulet(hz, f.hap(n.toDouble() / hz), .6); val g0 = v.v; val g1 = v.hap(n.toDouble() / hz)
        for (j in 0 until n) { val t = i.toDouble() / hz; i++; val c = t % 2.1; val u = if (c >= .62) c - .62 else c; val e = if (t >= 18.9 || u >= .45) .0 else if (u < .012) u / .012 else if (u < .41) 1.0 else (.45 - u) / .04; val q = if (u < .45) (u / .045).toInt() else 9; val d1 = (if (q % 2 == 1) 1568.0 else 1245.0) / hz; val d2 = 158.0 / hz
            val a = (if (f1 < .5) 1.0 else -1.0) + blep(f1, d1) - blep((f1 + .5) % 1.0, d1); val s2 = (f2 + .5) % 1.0; val b = 2 * s2 - 1 - blep(s2, d2); f1 = (f1 + d1) % 1.0; f2 = (f2 + d2) % 1.0; x[j] = ((a * .10 + b * .16) * .848 * e * 32768).toFloat() }
        lp.hap(x, 0, n, 0); hp.hap(x, 0, n, 0); for (j in 0 until n) x[j] = (x[j] * (g0 + (g1 - g0) * j / n)).toFloat(); return i < 20L * hz } }

class Mikser(@JvmField val hz: Int, rast: (() -> Double)? = null) {
    private val urdhra = ConcurrentLinkedQueue<() -> Unit>(); private val L = ArrayList<Burim>(); private val rr = java.util.Random(7); private val rn = rast ?: { rr.nextDouble() }
    private val rvK = Kumbues(Kumbues.ir(hz, 2.2, .35, rn)); private val rvC = Kumbues(Kumbues.ir(hz, .35, .7, rn)); private val cp = Kompres(hz, -14.0, 30.0, 5.0, .003, .2); private val lm = Kompres(hz, -7.0, .0, 20.0, .001, .09)
    private val kL = FloatArray(Q); private val kR = FloatArray(Q); private val fL = FloatArray(Q); private val fR = FloatArray(Q); private val cL = FloatArray(Q); private val cR = FloatArray(Q); private val aM = FloatArray(Q); private val mL = FloatArray(Q); private val mR = FloatArray(Q); private val x = FloatArray(Q); private val lp = Biq(); private val lpF = Rrjedh(16000.0); private val lf = Biq(); private val lfF = Rrjedh(16000.0); private val kG = Rrjedh(1.0); private val mG = Rrjedh(1.0); private val aG = Rrjedh(1.0); private var ulT = 0L
    @Volatile private var n = 0L; /** koha e llogaritur, sekonda */ @Volatile var koha = .0; private set
    /** koha që dëgjohet tash nga altoparlanti; e vë pjesa e telefonit */ @Volatile var degjohet: (() -> Double)? = null
    fun ur(f: () -> Unit) { urdhra.add(f) }
    fun shto(b: Burim) { L.add(b) }
    val tani get() = n
    /** dera e mbyllur: f për zhurmat e korridorit, ff për fjalët (mbyten më pak), g forca */
    fun mbytja(f: Double, ff: Double, g: Double) = ur { lpF.ve(f, .08); lfF.ve(ff, .08); kG.ve(g, .08) }
    /** sfondi ulet sa flet dikush dhe kthehet butë */
    fun ul(d: Double) = ur { ulT = max(ulT, n + (d * hz).toLong()); aG.ve(.4, .07) }
    fun zeri(po: Boolean, menjehere: Boolean = false) = ur { val v = if (po) 1.0 else .0; mG.ve(v, .03); if (menjehere) mG.v = v }
    /** llogarit Q mostra stereo në o (majtas, djathtas, …) */
    fun hap(o: ShortArray, off: Int = 0) { while (true) (urdhra.poll() ?: break)(); if (ulT in 1..n) { ulT = 0; aG.ve(1.0, .3) }; kL.fill(0f); kR.fill(0f); fL.fill(0f); fR.fill(0f); cL.fill(0f); cR.fill(0f); aM.fill(0f); val sk = Q.toDouble() / hz
        var i = 0; while (i < L.size) { val b = L[i]; if (b.prit >= Q) { b.prit -= Q; i++; continue }; val f = b.prit.toInt(); b.prit = 0; if (b.t0.isNaN()) b.t0 = (n + f).toDouble() / hz; var m = Q - f; var gj = true; if (b.ndalet < n + Q) { m = max(0, (b.ndalet - n - f).toInt()); gj = false }
            if (m > 0) { val g0 = b.g.v; val g1 = b.g.hap(sk); if (!b.mbush(this, x, m)) gj = false; val s = 1.0 / 32768; var g = (g0 * s).toFloat(); val d = ((g1 - g0) * s / Q).toFloat(); if (b.kan == 2) for (j in 0 until m) { aM[f + j] += x[j] * g; g += d } else { val l = when (b.kan) { 0 -> kL; 3 -> fL; else -> cL }; val r = when (b.kan) { 0 -> kR; 3 -> fR; else -> cR }; val pl = b.pL; val pr = b.pR; for (j in 0 until m) { val v = x[j] * g; l[f + j] += v * pl; r[f + j] += v * pr; g += d } } }
            if (!gj) { b.mbaroi = true; L.removeAt(i) } else i++ }
        val a = kG.v; val e = (kG.hap(sk) - a) / Q; for (j in 0 until Q) { val g = (a + e * j).toFloat(); fL[j] *= g; fR[j] *= g; kL[j] *= g; kR[j] *= g; mL[j] = kL[j]; mR[j] = kR[j]; kL[j] += .3f * fL[j]; kR[j] += .3f * fR[j] }; rvK.hap(kL, kR, mL, mR, .55f)
        for (q in 0 until 4) { lp.ulet(hz, lpF.hap(sk / 4)); lp.hap(mL, q * Q / 4, Q / 4, 0); lp.hap(mR, q * Q / 4, Q / 4, 2); lf.ulet(hz, lfF.hap(sk / 4)); lf.hap(fL, q * Q / 4, Q / 4, 0); lf.hap(fR, q * Q / 4, Q / 4, 2) }
        rvC.hap(cL, cR, mL, mR, .35f); val u = mG.v; val w = (mG.hap(sk) - u) / Q; val a0 = aG.v; val a1 = (aG.hap(sk) - a0) / Q; for (j in 0 until Q) { val g = (u + w * j).toFloat(); aM[j] *= (a0 + a1 * j).toFloat(); mL[j] = (mL[j] + fL[j] + cL[j] + aM[j]) * g; mR[j] = (mR[j] + fR[j] + cR[j] + aM[j]) * g }
        cp.hap(mL, mR); lm.hap(mL, mR); for (j in 0 until Q) { o[off + 2 * j] = sh(mL[j]); o[off + 2 * j + 1] = sh(mR[j]) }; n += Q; koha = n.toDouble() / hz }
    private fun sh(v: Float): Short { val y = v * (1.1f * 32767f); return (if (y >= 32767f) 32767 else if (y <= -32768f) -32768 else (y + (if (y < 0) -.5f else .5f)).toInt()).toShort() }
    companion object { /** interpolim me 16 pika (sinc me dritare), 512 vende mes dy mostrave */ @JvmField val W = FloatArray(512 * 16).also { t -> for (f in 0 until 512) { var s = .0; val v = DoubleArray(16) { k -> val x = k - 7 - f / 512.0; val q = PI * x * .94; val u = (x + 8) / 16; val h = .42 - .5 * cos(2 * PI * u) + .08 * cos(4 * PI * u); ((if (abs(q) < 1e-9) 1.0 else sin(q) / q) * h).also { s += it } }; for (k in 0..15) t[f * 16 + k] = (v[k] / s).toFloat() } } }
}
