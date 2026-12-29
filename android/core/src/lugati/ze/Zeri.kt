// Tingujt e lojës: incizimet, zombitë, zërat shqip. Port i snd.js.
package lugati.ze

import lugati.*
import lugati.m3.R
import lugati.njeri.Fjali
import lugati.njeri.Json
import lugati.njeri.lst
import lugati.njeri.num
import lugati.njeri.obj
import kotlin.math.*

/** copë titrash me kohë: prej a deri b, kush flet (0/1), teksti */
class Copez(@JvmField val a: Double, @JvmField val b: Double, @JvmField val kush: Int, @JvmField val t: String)
/** një fjali e incizuar: vendi, gjatësia, buzët, teksti, copat me kohë, forca e zërit, skedari (0 v, 1 w, 2 x) */
class Rreshti(@JvmField val o: Double, d: Double, v: DoubleArray, @JvmField val t: String, @JvmField val s: List<Copez>?, a: String?, @JvmField val w: Int) : Fjali(v, d, a)

/** zërat e incizuar të këtyre luhen si gjithmonë; të tjerët flasin me më pak jehonë dhe me sfond më të ulët, që t'u kuptohen fjalët */
private val INC = setOf("zekri", "z5", "strategi", "xhaviti", "esati", "cima", "strategi3")
/** m: mikseri, ose null kur s'ka zë (provat) */
class Zeri(@JvmField val m: Mikser?) {
    @JvmField var on = true; private val tk = HashMap<String, Int>(); private val vo = HashMap<String, Burim>(); private val L = HashMap<String, Cope>(); private val vb = HashMap<String, Premtim<Pcm?>>(); private val want = LinkedHashMap<String, DoubleArray>(); /** zëri i fundit që nisi */ @JvmField var vs: Burim? = null
    private var fx: Map<String, DoubleArray> = emptyMap(); private var lpT: Map<String, DoubleArray> = emptyMap(); private var zx: Map<String, List<IntOrD>> = emptyMap(); private var zn = 0; private var FJ: Array<Map<String, Map<String, Any?>>> = arrayOf(emptyMap(), emptyMap(), emptyMap()); private var kf: Map<String, List<DoubleArray>> = emptyMap(); private var fetching: Premtim<Unit>? = null; private var B: Pcm? = null; private var P_: Pcm? = null; private var zb: Array<Pcm?> = arrayOfNulls(8); private var rdy: Premtim<Unit>? = null
    private class IntOrD(val f: Int, val a: Double, val d: Double, val b: Int)
    private fun dv(x: Any?): DoubleArray { val l = lst(x); return DoubleArray(l.size) { num(l[it]) } }
    fun merr(): Premtim<Unit> = fetching ?: sfond { fun j(u: String): Map<String, Any?> { return obj(Json(String(P.hap("a/$u.json"), Charsets.UTF_8)).lexo()) }; val f = j("fx"); val x = j("x"); fun fj(o: Any?): Map<String, Map<String, Any?>> { return obj(o).mapValues { obj(it.value) } }
        fx = obj(f["fx"]).mapValues { dv(it.value) }; lpT = obj(f["lp"]).mapValues { dv(it.value) }; zx = obj(f["zx"]).mapValues { q -> lst(q.value).map { val e = dv(it); IntOrD(e[0].toInt(), e[1], e[2], e[3].toInt()) } }; zn = num(f["zn"]).toInt(); kf = obj(x["fx"]).mapValues { q -> lst(q.value).map { dv(it) } }; FJ = arrayOf(fj(j("v")), fj(j("w")), fj(x["v"])) }.also { fetching = it }
    private fun pcm(n: String) = sfond { Mp3.zberthe(P.hap("a/$n.mp3")) }
    /** nis tingujt; provohet prapë po dështoi */
    fun init(): Premtim<Unit> = rdy ?: nis { merr().await(); if (m != null) { val b = pcm("fx"); val p = pcm("lp"); B = b.await(); leshoje { zombat() }; P_ = p.await(); for ((n, v) in ArrayList(want.entries)) loop(n, v[0], v[1], v[2]) } }.also { rdy = it }
    fun prit(p: Boolean) { /* ndalja e përkohshme bëhet te pjesa e telefonit */ pauz?.invoke(p) }; @JvmField var pauz: ((Boolean) -> Unit)? = null
    private var mk = Double.NaN; fun muffle(k: Double) { if (m == null || k == mk) return; mk = k; m.mbytja(400 * 38.0.pow(1 - k), 900 * 17.0.pow(1 - k), 1 - .45 * k) }
    /** luan një tingull: g forca, r shpejtësia, p majtas/djathtas, k korridori, d vonesa; kthen gjatësinë */
    fun play(n: String, g: Double = 1.0, r: Double = 1.0, p: Double = .0, k: Boolean = false, d: Double = .0): Double { val e = fx[n] ?: return .0; return luaj(B, e[0], e[1], g, r, p, k, d) }
    fun play(L: List<String>, g: Double = 1.0, r: Double = 1.0, p: Double = .0, k: Boolean = false, d: Double = .0) = play(L[(R.r() * L.size).toInt()], g, r, p, k, d)
    private fun luaj(b: Pcm?, a: Double, dd: Double, g: Double, r: Double, p: Double, k: Boolean, d: Double): Double { if (m != null) { if (b == null) return .0; val c = Cope(b, a, dd + .03, r); c.g.v = g; c.g.c = g; c.kan = if (k) 0 else 1; if (p != .0) { val x = (cl(p) + 1) / 2 * PI / 2; c.pL = cos(x).toFloat(); c.pR = sin(x).toFloat() }; c.prit = (d * m.hz).toLong(); m.ur { m.shto(c) } }; return dd / r }
    private fun cl(p: Double) = max(-1.0, min(1.0, p))
    /** tingulli b1…bn, rastësisht njëri */
    fun vr(b: String, n: Int, g: Double = 1.0, r: Double = 1.0, p: Double = .0, k: Boolean = false, d: Double = .0) = play(b + (1 + (R.r() * n).toInt()), g, r, p, k, d)
    // zombitë: 228 tinguj në tri skedarë që vijnë njëri pas tjetrit pa e vonuar nisjen
    private suspend fun zombat() { for (i in 0 until zn) if (zb[i] == null) zb[i] = pcm("z$i").await() }
    private val zu = HashMap<String, Int>(); private val zh = ArrayList<Int>(); @JvmField var zf = ""
    /** k: gz rrënkim, rz ulërimë, hz goditje me zë, kz kafshim, bz frymë, dz derë, sz thonj, mz mish. Asnjë s'përsëritet pa kaluar dy të tretat e të tjerëve, as dy nga i njëjti burim afër njëri-tjetrit */
    fun zo(k: String, g: Double = 1.0, r: Double = 1.0, p: Double = .0, kor: Boolean = false, d: Double = .0): Double { val l = zx[k]; val A = ArrayList<Int>(); if (l != null) for (i in l.indices) if (m == null || zb[l[i].f] != null) A.add(i)
        if (A.isEmpty()) { val f = when (k) { "gz" -> "gr" to 7; "rz" -> "ro" to 3; "hz" -> "gr" to 7; "bz" -> "br" to 3; "dz" -> "bang" to 5; "sz" -> "scr" to 4; "mz" -> "me" to 3; else -> null }; return if (f != null) vr(f.first, f.second, g, r, p, kor, d) else play(listOf("sc_a", "sc_b"), g, r, p, kor, d) }
        val n = (zu[k] ?: 0) + 1; zu[k] = n; val C = A.filter { !(zu["$k$it"]?.let { q -> n - q <= A.size * .66 } ?: false) }; val D = C.filter { l!![it].b !in zh }; val z = if (D.isNotEmpty()) D else C; val i = z[(R.r() * z.size).toInt()]; val e = l!![i]; zu["$k$i"] = n; zh.add(e.b); if (zh.size > 9) zh.removeAt(0); zf = "$k${i + 1}"; return luaj(zb[e.f], e.a, e.d, g * 1.25, r, p, kor, d) }
    /** sfond që përsëritet: v forca, t koha e kalimit, r shpejtësia */
    fun loop(n: String, v: Double, t: Double = .5, r: Double = 1.0) { want[n] = doubleArrayOf(v, t, r); if (m == null) return; val b = P_ ?: return; var l = L[n]; if (l == null) { if (v == .0) return; val e = lpT[n]!!; l = Cope(b, e[0], e[1], 1.0, true); l.pos = (e[0] + R.r() * e[1] * .8) * b.hz; l.g.v = .0; l.g.c = .0; l.kan = 2; L[n] = l; val q = l; m.ur { m.shto(q) } }; m.ur { l.g.ve(v, t / 3); l.r.ve(r, t / 3) } }
    fun hush() { cut(); for (n in ArrayList(want.keys)) loop(n, .0, .4) }
    /** w: skedari i zërit: 0 fjalët e para, 1 pyetjet dhe përgjigjet e shtuara, 2 kolla, shkallët dhe zëri prapa derës */
    fun pre(id: String, w: Int = 0): Premtim<Pcm?> { val n = (when (w) { 2 -> "x_"; 1 -> "w_"; else -> "v_" }) + id; return vb[n] ?: nis<Pcm?> { if (m == null || !P.ka("a/$n.mp3")) null else try { pcm(n).await() } catch (e: Exception) { vb.remove(n); null } }.also { vb[n] = it } }
    /** zëri i dikujt para se të hapet dera; dera nuk pret më shumë se 12 sekonda */
    suspend fun gatit(id: String) { Premtim.gara(pre(id), nis { fli(12e3) }).await() }
    fun line(id: String, k: String): Rreshti? { for (w in 0..2) { val e = lst(FJ[w][id]?.get(k) ?: continue); val s = e.getOrNull(4) as? List<*>; return Rreshti(num(e[0]), num(e[1]), dv(e[2]), e[3] as String, s?.map { q -> val c = lst(q); Copez(num(c[0]), num(c[1]), num(c[2]).toInt(), c[3] as String) }, e.getOrNull(5) as? String, w) }; return null }
    private fun shuaj(b: Burim) { if (m != null) m.ur { b.g.ve(.0, .03); b.ndalet = min(b.ndalet, m.tani + (.16 * m.hz).toLong()) } }
    /** e ndal një zë të caktuar, pa i prekur tjerët */
    fun ndale(b: Burim?) { if (b != null) shuaj(b) }
    /** e ndal zërin e dikujt (ose të krejtve) butë, pa krismë */
    fun cut(id: String? = null) { if (id == null) rg?.ndal(); for (k in if (id != null) listOf(id) else (vo.keys + tk.keys).toList()) { tk[k] = (tk[k] ?: 0) + 1; vo.remove(k)?.let { shuaj(it) } } }
    /** flet: kthen rreshtin me kohët e buzëve; i njëjti njeri s'flet dy herë njëkohësisht */
    suspend fun say(id: String, k: String, g: Double = 1.0, kor: Boolean = false, z: Boolean = false): Rreshti? { cut(id); val t = tk[id]; merr().await(); val l = line(id, k) ?: return null; var b: Pcm? = null; if (m != null) { val q = pre(id, l.w); if (Premtim.gara(q, nis { fli(9e3) }).await() == 0) b = q.vlera }; /* zëri s'erdhi me kohë: mbeten titrat */ if (t != tk[id]) return null
        if (b != null && m != null) { val c = Cope(b, l.o, l.d + .06, 1.0, false, if (z) Biq().also { it.maja(m.hz, 260.0, 1.0, 5.0) } else null); c.g.v = g; c.g.c = g; val im = id !in INC; c.kan = if (!kor) 1 else if (im) 3 else 0; if (im) m.ul(l.d + .1); m.ur { m.shto(c) }; vs = c; vo[id] = c; if (m.degjohet != null) l.now = { val x = c.t0; if (x.isNaN()) -.05 else m.degjohet!!() - x } }; return l }
    /** zilja e telefonit */
    inner class Zilja { private val z = m?.let { Zile(it.hz) }; private var h = false; private var u = false; init { if (z != null) m!!.ur { m.shto(z) } }; fun hap() { if (h) return; h = true; if (z != null) m!!.ur { z.hapet() } }; fun ndal() { if (u) return; u = true; rg = null; if (z != null) m!!.ur { z.shuhet(m.tani) } } }
    private var rg: Zilja? = null; fun ring(): Zilja { rg?.ndal(); return Zilja().also { rg = it } }
    /** zëri që nisi në korridor kalon në lift bashkë me personin, që të mos mbytet kur mbyllet dera */
    fun brenda(id: String) { val v = vo[id] ?: return; m?.ur { v.kan = 1 } }
    fun drop(id: String) { for (k in listOf("v_", "w_", "x_")) vb.remove(k + id) }
    private var kb: Premtim<Pcm>? = null; private var kn = -1
    /** kolla: skedar i vogël që merret kur duhet; f: femër */
    suspend fun kolla(f: Boolean, g: Double = 1.0, r: Double = 1.0, p: Double = .0, k: Boolean = false): Double { merr().await(); val b = if (m == null) null else (kb ?: pcm("kolla").also { kb = it }).await(); val l = kf[if (f) "f" else "m"] ?: return .0; kn = (kn + 1 + (R.r() * (l.size - 1)).toInt()) % l.size; val e = l[kn]; return luaj(b, e[0], e[1], g, r, p, k, .0) }
    fun mute(): Boolean { on = !on; m?.zeri(on); return on }
}
