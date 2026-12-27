// Filli i lojës: mban OpenGL-in, orën dhe krejt lojën. Ekrani i dërgon vetëm prekjet, madhësinë dhe pauzën.
package lugati.app

import android.opengl.*
import android.opengl.EGL14.*
import android.os.Build
import android.os.Process
import android.util.Log
import android.view.MotionEvent
import android.view.Surface
import lugati.*
import lugati.bota.Bota
import lugati.bota.UI
import lugati.loja.Loja
import lugati.ui.*
import lugati.ze.Zeri
import kotlin.math.*

/** Lidhja e OpenGL-it me ekranin. */
class Egl {
    private var d: EGLDisplay = EGL_NO_DISPLAY; private var c: EGLContext = EGL_NO_CONTEXT; private lateinit var cf: EGLConfig; private var vogel: EGLSurface = EGL_NO_SURFACE; private var dritare: EGLSurface = EGL_NO_SURFACE
    private fun gab(s: String): Nothing = throw IllegalStateException("$s: 0x" + Integer.toHexString(eglGetError()))
    fun hap() {
        d = eglGetDisplay(EGL_DEFAULT_DISPLAY); val v = IntArray(2); if (d == EGL_NO_DISPLAY || !eglInitialize(d, v, 0, v, 1)) gab("eglInitialize")
        val l = arrayOfNulls<EGLConfig>(64); val n = IntArray(1); if (!eglChooseConfig(d, intArrayOf(EGL_RENDERABLE_TYPE, EGLExt.EGL_OPENGL_ES3_BIT_KHR, EGL_SURFACE_TYPE, EGL_WINDOW_BIT or EGL_PBUFFER_BIT, EGL_RED_SIZE, 8, EGL_GREEN_SIZE, 8, EGL_BLUE_SIZE, 8, EGL_NONE), 0, l, 0, 64, n, 0) || n[0] == 0) gab("eglChooseConfig")
        // ngjyra 8 bit, pa thellësi: thellësia mbahet te tabela e lojës
        fun a(q: EGLConfig, k: Int): Int { eglGetConfigAttrib(d, q, k, v, 0); return v[0] }
        cf = l.take(n[0]).filterNotNull().minByOrNull { abs(a(it, EGL_RED_SIZE) - 8) * 100 + a(it, EGL_ALPHA_SIZE) + a(it, EGL_DEPTH_SIZE) + a(it, EGL_STENCIL_SIZE) + a(it, EGL_SAMPLES) * 100 + (if (a(it, EGL_CONFIG_CAVEAT) != EGL_NONE) 1000 else 0) } ?: gab("config")
        c = eglCreateContext(d, cf, EGL_NO_CONTEXT, intArrayOf(EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE), 0); if (c == EGL_NO_CONTEXT) gab("eglCreateContext")
        vogel = eglCreatePbufferSurface(d, cf, intArrayOf(EGL_WIDTH, 1, EGL_HEIGHT, 1, EGL_NONE), 0); if (vogel == EGL_NO_SURFACE || !eglMakeCurrent(d, vogel, vogel, c)) gab("eglMakeCurrent")
    }
    /** lidhet me sipërfaqen e ekranit; null: shkëputet */
    fun lidh(s: Surface?): Boolean {
        if (!eglMakeCurrent(d, vogel, vogel, c)) Log.w("LUGATI", "eglMakeCurrent"); if (dritare != EGL_NO_SURFACE) { eglDestroySurface(d, dritare); dritare = EGL_NO_SURFACE }; if (s == null) return false
        dritare = try { eglCreateWindowSurface(d, cf, s, intArrayOf(EGL_NONE), 0) } catch (e: RuntimeException) { Log.w("LUGATI", "sipërfaqja", e); EGL_NO_SURFACE } ?: EGL_NO_SURFACE
        if (dritare == EGL_NO_SURFACE) return false; if (!eglMakeCurrent(d, dritare, dritare, c)) { eglMakeCurrent(d, vogel, vogel, c); eglDestroySurface(d, dritare); dritare = EGL_NO_SURFACE; return false }
        eglSwapInterval(d, 1); return true
    }
    /** nxjerr kuadrin; 0 kur shkoi mirë, përndryshe gabimi i EGL-it */
    fun shfaq(): Int = if (eglSwapBuffers(d, dritare)) 0 else eglGetError()
    fun mbyll() { eglMakeCurrent(d, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT); if (dritare != EGL_NO_SURFACE) eglDestroySurface(d, dritare); eglDestroySurface(d, vogel); eglDestroyContext(d, c); eglTerminate(d) }
}

/** Madhësia e ekranit në njësi (dp) dhe skajet që i zë telefoni. */
class Masa(@JvmField val w: Double, @JvmField val h: Double, @JvmField val dpr: Double, @JvmField val st: Double, @JvmField val sr: Double, @JvmField val sb: Double, @JvmField val sl: Double) { fun njesoj(o: Masa?) = o != null && w == o.w && h == o.h && dpr == o.dpr && st == o.st && sr == o.sr && sb == o.sb && sl == o.sl }

class Filli(akt: Aktiviteti, xhami: Mbulesa, @JvmField val tingulli: Tingulli, private val lehte: Boolean, private val versioni: String, private val prove: Boolean) : Thread(null, null, "loja", 4L shl 20) {
    /** ekrani i tashëm: ndërron kur telefoni e rihap pamjen (temë e re, gjuhë e re), kurse loja vazhdon e njëjta */
    @Volatile var akt = akt; private set
    @Volatile private var xhami = xhami; @Volatile private var sipW = 0; @Volatile private var sipH = 0
    private val o = Object(); private var sip: Surface? = null; private var sw = 0; private var sh = 0; private var nderroi = false; private var lidhur = false; private var aktiv = false; private var fund = false; @Volatile private var masa: Masa? = null; private var masaE: Masa? = null; private var masaR: Masa? = null
    private val egl = Egl(); private var W: Bota? = null; private lateinit var L: Loja; private lateinit var V: Vizato; private val U = Pamja()

    // ---------- nga filli i ekranit
    fun lidhu(a: Aktiviteti, x: Mbulesa) { akt = a; xhami = x; if (sipW > 0) a.siperfaqjaSa(sipW, sipH); pune { skajeLire = false; V.duhet = true } }
    fun siperfaqja(s: Surface, w: Int, h: Int) = synchronized(o) { sip = s; sw = w; sh = h; nderroi = true; o.notifyAll() }
    /** sipërfaqja po hiqet: pritet derisa loja ta lëshojë */
    fun paSiperfaqe() = synchronized(o) { sip = null; nderroi = true; o.notifyAll(); val t = System.nanoTime(); while (lidhur && isAlive && System.nanoTime() - t < 2_000_000_000L) o.wait(50) }
    fun masa(m: Masa) { if (m.njesoj(masa)) return; masa = m; zgjoje() }
    fun aktiv(v: Boolean) = synchronized(o) { aktiv = v; o.notifyAll() }
    fun mbaro() = synchronized(o) { fund = true; o.notifyAll() }
    private fun zgjoje() = synchronized(o) { o.notifyAll() }
    fun pune(f: () -> Unit) { Koha.ngaJashte(f); zgjoje() }
    /** aplikacioni doli prej para syve: loja ndalet. Shenja "gjallë" (lugatiP) mbahet vetëm sa është përpara, që mbyllja nga sistemi të mos duket si prishje */
    fun pushim(v: Boolean) = pune { if (v) L.pauz(true) else L.gjalle(L.G.on) }
    fun prapa() = pune { if (!V.prapa()) P.mbyll() }
    fun humbiZerin() = pune { L.pauz(true) }
    fun prekja(e: MotionEvent) { val s = 1 / (masa?.dpr ?: return); fun x(i: Int): Double { return e.getX(i) * s }; fun y(i: Int): Double { return e.getY(i) * s }
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> { val i = e.actionIndex; val id = e.getPointerId(i); val a = x(i); val b = y(i); pune { V.poshte(id, a, b) } }
            MotionEvent.ACTION_MOVE -> { val n = e.pointerCount; val id = IntArray(n) { e.getPointerId(it) }; val a = DoubleArray(n) { x(it) }; val b = DoubleArray(n) { y(it) }; pune { for (i in 0 until n) V.leviz(id[i], a[i], b[i]) } }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> { val i = e.actionIndex; val id = e.getPointerId(i); val a = x(i); val b = y(i); pune { V.lart(id, a, b) } }
            MotionEvent.ACTION_CANCEL -> { val id = IntArray(e.pointerCount) { e.getPointerId(it) }; pune { for (i in id) V.lart(i, .0, .0, true) } }
            MotionEvent.ACTION_HOVER_MOVE -> { val a = x(0); val b = y(0); pune { if (U.hud && U.dg == null) L.aim(a, b) } }
        } }
    /** sipërfaqja merr madhësinë e lojës vetëm kur ndërron ekrani; ulja e cilësisë gjatë lojës mbetet brenda motorit */
    fun rezolucioni(w: Int, h: Int) { val m = masaE; if (m == null || m === masaR) return; masaR = m; sipW = w; sipH = h; akt.siperfaqjaSa(w, h) }

    // ---------- filli i lojës
    override fun run() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY); var gab = 0
        try { egl.hap(); if (!prit(false)) return; hapLojen() } catch (e: InterruptedException) { return } catch (e: Throwable) { Log.e("LUGATI", "nisja", e); akt.gabim(); return }
        while (prit(true)) try { kuadri(); gab = 0 } catch (e: Throwable) { Log.e("LUGATI", "kuadri", e); if (++gab == 40) { akt.gabim(); return } }
        tingulli.mbaro(); egl.mbyll()
    }
    private var para = 0L; private var ora = .0; private var rivizato = false; /** krejt çka i duhet menysë u ngarkua */ private var gati = false; private var skajeLire = false
    /** pret sa nuk ka ku të vizatohet. false: aplikacioni u mbyll */
    private fun prit(krejt: Boolean): Boolean { synchronized(o) { while (true) {
        if (fund) { if (lidhur) { egl.lidh(null); lidhur = false; o.notifyAll() }; return false }
        if (nderroi && krejt) { nderroi = false; val s = sip; lidhur = egl.lidh(s); if (s != null && !lidhur) { Log.w("LUGATI", "sipërfaqja s'u lidh") }; W?.let { it.sw = sw; it.sh = sh }; rivizato = lidhur; o.notifyAll() }
        if (krejt) { if (aktiv && lidhur) return true } else if (masa != null) return true
        o.wait(); para = System.nanoTime() } } }

    private fun hapLojen() {
        val m = masa!!; P = Pajisja(this, tingulli); Koha.gabim = { Log.e("LUGATI", "gabim", it) }; lugati.njeri.Q.low = lehte
        val pn = HashMap<Shkr, android.graphics.Paint>(); UI.gjereF = { t, f, s -> val d = masaE?.dpr ?: 2.0; val p = pn.getOrPut(f) { Shkronjat.penda().also { it.typeface = Shkronjat[f.ordinal] } }; p.textSize = (s * d).toFloat(); p.measureText(t) / d }
        // po u mbyll vetë herën e kaluar në mes të lojës, tri ditë pamja mbahet më e lehtë (shih Aktiviteti)
        P.ruaj("lugatiP", null); masaE = m
        val W = Bota(Gles(), lehte); this.W = W; W.iw = m.w; W.ih = m.h; W.dpr = m.dpr; W.size()
        val S = Zeri(tingulli.m); S.pauz = { tingulli.prit(it) }; tingulli.humbi = { humbiZerin() }
        L = Loja(W, S, U); V = Vizato(L, versioni); skajet(m); para = System.nanoTime()
        nis { L.nise(); gati = true }.kap { Log.e("LUGATI", "ngarkimi", it); akt.gabim() }
        val g = Gles(); Log.i("LUGATI", "${g.getString(lugati.gl.K.RENDERER)} | ${g.getString(lugati.gl.K.VERSION)} | ${m.w.toInt()}x${m.h.toInt()}@${m.dpr} | loja ${W.R?.w}x${W.R?.h} | lehtë $lehte")
    }
    private fun skajet(m: Masa) { V.iw = m.w; V.ih = m.h; V.dpr = m.dpr; V.st = m.st; V.sr = m.sr; V.sb = m.sb; V.sl = m.sl; V.duhet = true; reg.s = m.dpr }
    private val reg = Regjistrues(2.0); private var mat = .0; private var matN = 0; private var matT = .0; private var matP = .0

    private fun kuadri() {
        val t0 = System.nanoTime(); val d = (t0 - para) / 1e9; para = t0; if (prove && gati && !provuar) { provuar = true; prova() }
        val doli = hapi(d); val m = 16.0 - (System.nanoTime() - t0) / 1e6
        if (doli) { L.shpejtesia(d); if (m > 5.5) sleep(m.toLong()) /* ekranet 120 Hz: 60 kuadro mjaftojnë, telefoni nxehet më pak */ } else synchronized(o) { if (!nderroi && !fund && m >= 1) o.wait(m.toLong()) }
    }
    /** një hap i lojës: ora, logjika, vizatimi dhe xhami. true: doli kuadër i ri në ekran */
    fun hapi(d: Double): Boolean {
        val W = W!!; val t0 = System.nanoTime(); ora += d * 1000
        masa?.let { m -> if (m !== masaE) { val e = masaE!!; masaE = m; skajet(m); if (m.w != e.w || m.h != e.h || m.dpr != e.dpr) { L.masa(m.w, m.h, m.dpr); rivizato = true }; masaR = m } }
        Koha.puno(ora); val k0 = W.kuadro; if (gati) L.frame(d.coerceIn(.001, .05))
        // sipërfaqe e re gjatë pauzës: kuadri i fundit vizatohet prapë
        if (rivizato && W.kuadro == k0 && !U.menu && (U.hud || U.fundi)) W.vizato(.0)
        if (V.hap(min(d, .1))) { val x = xhami; val l = x.boshe(); reg.nise(l); V.vizato(reg); x.shfaq(l) }
        val lire = U.hud && U.dg == null && !U.fundi; if (lire != skajeLire) { skajeLire = lire; val x = xhami; x.post { x.skajet(lire) } }
        val doli = W.kuadro != k0; matP += (System.nanoTime() - t0) / 1e9
        if (doli) { rivizato = false
            when (val g = egl.shfaq()) { 0 -> {}; EGL_CONTEXT_LOST -> { Log.e("LUGATI", "karta grafike u rinis"); akt.rinis() }; else -> { Log.w("LUGATI", "eglSwapBuffers 0x" + Integer.toHexString(g)); synchronized(o) { if (sip != null) { nderroi = true; o.wait(30) } } } } }
        if (prove) { mat += d; matN++; matT = max(matT, d); if (mat > 5) { Log.i("LUGATI", "%.1f kuadro/s, më i gjati %.0f ms, puna %.1f ms, loja %dx%d, xhami %d, zëri u shkëput %d".format(matN / mat, matT * 1000, matP / matN * 1000, W.R?.w, W.R?.h, xhami.vizatime, tingulli.shk)); mat = .0; matN = 0; matT = .0; matP = .0; xhami.vizatime = 0 } }
        return doli
    }

    // ---------- vetëm te APK-ja e provës: roboti dhe skenat (android/app/prove); në APK-në e vërtetë ajo klasë nuk ekziston
    private var provuar = false
    private fun prova() { val k = try { Class.forName("lugati.prova.NeTelefon") } catch (_: ClassNotFoundException) { return }; k.getMethod("nis", Filli::class.java, Loja::class.java, Vizato::class.java, android.content.Intent::class.java).invoke(null, this, L, V, akt.intent) }
    /** hap me kohë të caktuar; false: aplikacioni u mbyll */
    fun hapiProve(d: Double): Boolean { if (!prit(true)) return false; hapi(d); para = System.nanoTime(); return true }
}
