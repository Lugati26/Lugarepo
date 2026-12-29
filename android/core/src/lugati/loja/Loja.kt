// Rrjedha e lojës: nisja, katet, kush hyn e kush mbetet jashtë, zombitë te dera, fundi, menyja. Port i game.js.
package lugati.loja

import lugati.*
import lugati.bota.*
import lugati.m3.*
import lugati.njeri.*
import lugati.ui.*
import lugati.ze.*
import kotlin.math.*

fun interface Lev { fun hap(dt: Double) }

private val TOPIC: Map<String, List<String>> = linkedMapOf("who" to listOf("q1", "q1b"), "what" to listOf("q2", "q2b"), "bite" to listOf("q3", "q3b")).also { for (k in listOf("di", "ma", "ve", "fr", "sh", "ha", "du", "nu", "ps", "zh", "ku", "fy")) it[k] = listOf("q_$k") }
val GAZ = mapOf("smile" to 1.1, "squint" to .32, "browUp" to .28, "upUp" to .12); val FEAR = mapOf("browUp" to .55, "frown" to .28, "wide" to .18, "stretch" to .12); val CALM = mapOf("browUp" to .2, "frown" to .12); val RAGE = mapOf("jaw" to .85, "browDown" to .9, "sneer" to .8, "upUp" to .7, "lowDown" to .7, "stretch" to .35, "wide" to .4); val DEADF = mapOf("jaw" to .32, "upUp" to .3, "lowDown" to .35, "sneer" to .35, "browDown" to .5)
/** ngjyrat e veta: lëkura dhe rrobat */
private val PAMJA = mapOf<String, Pair<String?, String>>("zekri" to ("#e6c4ac" to "#4a5a3c"), "strategi" to (null to "#747474"), "hamiti" to ("#dcbf9f" to "#7d6a4e"), "xhaviti" to ("#e2c6ae" to "#8d9bb0"), "esati" to ("#dcb89a" to "#5a4a44"), "dreni" to (null to "#747474"))
private val VESHJA: Map<String, suspend (Actor) -> Unit> = mapOf("zekri" to { p -> sfond { lugati.njeri.zekri(p) }.await() }, "strategi" to { p -> p.larg = .08 }, "hamiti" to { p -> for (k in listOf("helmet", "tools")) p.mesh[k]?.visible = false; kapela(p, "#4a4234", true) }, "xhaviti" to { p -> kapela(p, "#2c3a31") }, "dreni" to { p -> p.larg = .05 })
private val EM = listOf("hamiti", "xhaviti"); private val EC = listOf("cima", "dreni")
/** dhoma anësore ku janë shkallët: ana dhe sa larg */
private val SHT = mapOf("banesa" to doubleArrayOf(-1.0, -6.4), "spital" to doubleArrayOf(-1.0, -4.9), "zyra" to doubleArrayOf(1.0, -5.6), "bodrum" to doubleArrayOf(-1.0, -6.6))
private val GATI = Regex("dera|forca|shtyn|genj|pyetje|koha|degjo|shkall|gjasa|lutja|vend|mjek|shenja|bateri|kush|rryma|shkrepsa|zeri|korridor")
/** ku rri secili në pamjen e fundit [majtas-djathtas, sa prapa lojtarit]; të llogaritura që edhe në telefon t'u shihet fytyra krejtve */
private val VF = arrayOf(-.50 to .36, .42 to .36, .26 to .82, -.25 to .83, .95 to .35, -.99 to .51, .85 to .83, -.88 to .98, -.50 to 1.35, .74 to 1.38, -.77 to 1.76, .63 to 2.02, .08 to 2.03, -.42 to 2.42, .98 to 2.45, .33 to 2.60)
fun lidh(L: List<String>) = if (L.size < 2) L.joinToString("") else L.dropLast(1).joinToString(", ") + " dhe " + L.last()
fun emri(id: String) = H[id]!!.emri
private fun kend(a: Double) = atan2(sin(a), cos(a))

class Loja(@JvmField val W: Bota, @JvmField val S: Zeri, @JvmField val U: Pamja) {
    @JvmField var G = Gj(); @JvmField var run = 0; @JvmField var cur: Actor? = null; @JvmField var shok: List<Actor> = emptyList(); @JvmField var ins: List<Actor> = emptyList(); @JvmField var act = Veprimet(); @JvmField var near = false; @JvmField var me: Actor? = null; @JvmField val movers = LinkedHashSet<Lev>()
    /** kush po del nga lifti ose ecën vetë; [gjithe] krejt figurat e krijuara, që asnjë të mos mbetet në memorie */
    @JvmField val dalin = LinkedHashSet<Actor>(); private val gjithe = LinkedHashSet<Actor>(); private var pamF: (() -> Unit)? = null; private var held = false; @JvmField var ndal = false
    @JvmField val D = Drita(this); @JvmField val BR = Brenda(this); @JvmField val TR = Terri(this); @JvmField val JH = ZeriPas(this); @JvmField val KR = Dalja(this); @JvmField val FN = Perfundimi(this)
    @JvmField var best: Pair<Int, Boolean>? = (lexo("zbritja2") as? Map<*, *>)?.let { m -> (m["n"] as? Number)?.toInt()?.takeIf { it >= 0 }?.let { it to (m["w"] == true) } }

    // ---------- pyetjet: zgjidhen ato që janë bërë më pak, që të mos përsëriten as mes njerëzve, as mes lojërave
    private val QHn = HashMap<String, Int>(); private val QHp = HashMap<String, List<String>>(); private var QHl: List<String> = emptyList()
    init { try { val q = lexoM("lugatiQ"); (q["n"] as? Map<*, *>)?.forEach { (k, v) -> QHn[k as String] = (v as Number).toInt() }; (q["p"] as? Map<*, *>)?.forEach { (k, v) -> QHp[k as String] = (v as List<*>).map { it as String } }; QHl = (q["l"] as? List<*>)?.map { it as String } ?: emptyList() } catch (e: Exception) { P.thuaj("pyetjet: $e") } }
    private class Pyetje(val k: String, val q: String)
    private fun questions(id: String): List<Pyetje> { val R = G.dita?.let { fara(it + id) }; fun sc(k: String) = R?.invoke() ?: ((QHn[k] ?: 0) + (if (k in QHl) 1.5 else .0) + (if (k in (QHp[id] ?: emptyList())) 2.0 else .0) + lugati.m3.R.r())
        return TOPIC.keys.filter { S.line(id, it) != null && (id == "zekri" || S.line(id, "z$it") != null) }.map { sc(it) to it }.sortedBy { it.first }.take(ve().pyet + (if (ka("genci")) 2 else 0)).map { val t = TOPIC[it.second]!!; Pyetje(it.second, if (R != null) t[(R() * t.size).toInt()] else pick(t)) } }
    private fun asks(id: String, k: String, first: Boolean) { QHn[k] = (QHn[k] ?: 0) + 1; if (first) { QHl = emptyList(); QHp[id] = emptyList() }; QHl = QHl + k; QHp[id] = (QHp[id] ?: emptyList()) + k; shkruaj("lugatiQ", mapOf("n" to QHn, "p" to QHp, "l" to QHl)) }

    // ---------- ndihmëset
    fun ve(): Vesht = VE[G.ve] ?: VE["normal"]!!
    fun ka(id: String) = id in G.saved
    /** sa veta në lift e kanë këtë aftësi */
    fun sa(k: String) = G.saved.count { AF[it]?.first == k }
    fun vend() = ve().vend + (if (ka("zekri")) 1 else 0) + G.vp
    fun <T> pick(a: List<T>): T = a[(R.r() * a.size).toInt()]
    fun chk(r: Int) { if (r != run) throw Ndal() }
    /** pret [s] sekonda të lojës; ndalet nëse nis një lojë tjetër */
    fun pritja(s: Double, r: Int = run): Premtim<Unit> { val p = Premtim<Unit>(); var t = .0; movers.add(object : Lev { override fun hap(dt: Double) { if (r != run) { movers.remove(this); p.jo(Ndal()); return }; t += dt; if (t >= s) { movers.remove(this); p.ok(Unit) } } }); return p }
    suspend fun sleep(s: Double, r: Int = run) = pritja(s, r).await()
    /** thirret çdo kuadër derisa të kthejë diçka */
    fun <T : Any> derisa(r: Int = run, fn: (Double) -> T?): Premtim<T> { val p = Premtim<T>(); movers.add(object : Lev { override fun hap(dt: Double) { if (r != run) { movers.remove(this); p.jo(Ndal()); return }; val v = try { fn(dt) } catch (e: Throwable) { movers.remove(this); p.jo(e); return }; if (v != null) { movers.remove(this); p.ok(v) } } }); return p }
    suspend fun <T : Any> merr(r: Int = run, fn: (Double) -> T?): T = derisa(r, fn).await()
    suspend fun until(r: Int = run, fn: (Double) -> Boolean) { derisa(r) { if (fn(it)) Unit else null }.await() }
    /** punë që ecën vetë, pa e pritur askush */
    fun vet(r: Int = run, fn: (Double) -> Boolean) { derisa(r) { if (fn(it)) Unit else null }.kap { if (it !is Ndal) Koha.gabim(it) } }
    fun sub(who: String?, txt: String, s: Double = 3.4) { U.kush = who?.ifEmpty { null }; U.titra = txt.replace("...", "…"); U.titraPo = true; U.titraT = s }
    fun tip(t: String, s: Double = 5.4) { U.tip = t; U.tipPo = true; U.tipT = s }
    fun hud() { U.kat = G.floor?.toString() ?: ""; U.brenda = G.saved.size; U.vende = vend(); U.plot = G.saved.size >= vend(); U.hp = max(.0, G.hp) }
    fun btn(vararg m: String) { U.ask.ka = "ask" in m; U.let.ka = "let" in m; U.shut.ka = "shut" in m; U.akte = m.isNotEmpty() }
    fun buzz(vararg v: Long) = P.dridhje(*v)
    /** pyetje e shpejtë me butona; kur kalon koha merret përgjigjja [def] */
    suspend fun zgjidh(L: List<Zgj?>, sek: Double, def: String, mx: Double = sek, tick: ((Double) -> Unit)? = null): String { var k: String? = null; var t = .0; val z = Zgjedhjet(L.filterNotNull()) { k = it }; U.zgj = z
        try { return merr { dt -> t += dt; tick?.invoke(dt); z.k = max(.0, 100 * (sek - t) / mx); k ?: if (t > sek) def else null } } finally { if (U.zgj === z) U.zgj = null } }

    // ---------- aktorët
    private val geoC = LinkedHashMap<String, Premtim<Model>>()
    private fun modeli(id: String): Premtim<Model> = sfond { parse(P.hap("m/$id.bin")) }
    /** modelet e fundit mbahen gati: më së shumti 7, lojtari gjithmonë */
    private fun geo(id: String): Premtim<Model> { geoC.remove(id)?.let { geoC[id] = it; return it }; val g = modeli(id); g.kap { geoC.remove(id) }; geoC[id] = g; if (geoC.size > 7) geoC.keys.firstOrNull { it != "ti" && it != id }?.let { geoC.remove(it) }; return g }
    private suspend fun ngarko(p: Actor) { for (t in LinkedHashSet(p.tx)) { if (p.gone) throw Ndal(); if (t.image != null && !W.V_.ngarkuar(t)) { W.V_.ngarko(t); fli(if (Bota.shpejt) .0 else 12.0) } } }
    /** programet e kartelës grafike bëhen gati një nga një, që pamja të mos ngecë kur figura del para lojtarit */
    private suspend fun gati3d(p: Actor) { val L = ArrayList<Mesh>(); p.root.traverse { if (it is Mesh) L.add(it) }; W.V_.gati(W.s, p.root); for (x in L) { if (p.gone) return; if (W.V_.programet(W.s, x)) fli(if (Bota.shpejt) .0 else 4.0) } }
    /** [vet]: model i vetëm për këtë figurë, se pamja ia ndryshon trupin */
    private suspend fun make(id: String, o: Op = Op(), r: Int = run, vet: Boolean = false): Actor { val g = (if (vet) modeli(id) else geo(id)).await(); chk(r); val p = Actor(g, id, o); gjithe.removeAll { it.gone }; gjithe.add(p); p.root.act = true; p.root.visible = false; p.root.position.set(.0, .0, -30.0); W.s.add(p.root); p.setEnv(null, 1.0)
        try { Premtim.gara(p.ready(), nis { fli(12e3) }).await() } catch (x: Throwable) { p.dispose(); throw x }; if (r != run) { p.dispose(); throw Ndal() }
        ngarko(p); gati3d(p); if (r != run) { p.dispose(); throw Ndal() }; return p }
    /** pamja e veçantë dhe duart llogariten në sfond, para se figura të shihet */
    private suspend fun vesh(p: Actor, r: Int, f: suspend (Actor) -> Unit) { f(p); if (r != run || p.gone) { p.dispose(); throw Ndal() }; p.setEnv(null, 1.0); Premtim.gara(p.ready(), nis { fli(12e3) }).await(); ngarko(p); gati3d(p); if (r != run) { p.dispose(); throw Ndal() } }
    private fun duart(p: Actor) { sfond { Duart(p) }.pastaj { p.duarG = it }.kap() }
    suspend fun human(e: Kat, r: Int = run, v: Boolean = false): Actor {
        val f = H[e.id]!!.f; val k = e.k == 'M'; val pm = PAMJA[e.id]; val o: Op
        if (k) { val w = if (G.i < 8) .95 else if (G.i < 15) .72 else .56; val q = doubleArrayOf(.22, .1, .0, .1); for (s in e.sg!!) SIGN[s]!!.v.forEachIndexed { i, x -> q[i] = max(q[i], x * w) }; o = Op(f = f, inf = q, bp = if (q[2] > .3) (if (f) doubleArrayOf(-.065, 1.445, .045, .085) else doubleArrayOf(-.075, 1.515, .05, .09)) else DoubleArray(4), blinks = .0, twitch = if (G.i < 8) 1.0 else .5, breath = .0) }
        else { val mk = e.k == 'F' || e.nj != null && e.nj != 0 && NJOLLA[e.id] != null; o = Op(f = f, v = v, tint = pm?.first, cloth = pm?.second, mk = mk, inf = if (e.k == 'F') doubleArrayOf(.0, .0, 1.0, .0) else null) }
        val p = make(MD(e.id), o, r)
        p.e = e; mkVendos(p, e); if (pm != null) p.id = e.id; VESHJA[e.id]?.let { vesh(p, r, it) }; p.inft = k; p.face = if (k) (if (G.i < 8) CALM + ("jaw" to .06) else CALM) else FEAR; if (!k && (e.id == "vrapuesja" || e.id == "shefi")) p.pant = true
        if (e.k == 'F') G.inf[e.id]?.let { BR.pamja(p, it.st) }; if (k && G.i < 15) p.tilt = rnd(.08, .2) * (if (R.r() < .5) 1 else -1); duart(p); return p }
    suspend fun beast(e: Kat, r: Int = run): Actor { val q = Z[e.id]!!; val z5 = e.id == "z5"; val z6 = e.id == "z6"; val z7 = e.id == "z7"
        val p = make(MD(e.id), Op(z = true, cut = true, blinks = .0, twitch = .8, f = q.f, tint = if (z5) "#8f9a94" else if (z7) "#b9c2ae" else null, cloth = if (z5) "#4b443b" else null, kembe = z6, inf = if (z6) doubleArrayOf(.0, .0, 1.0, .0) else null, bp = if (z6) doubleArrayOf(.105, .46, .03, .36) else null), r, z7)
        p.e = e; p.dead = true; p.face = DEADF; p.jr = .25; if (q.low) p.pm = 1.5
        if (z5) { p.id = "z5"; vesh(p, r) { sfond { lugati(it) }.await() }; p.twitch = .35; p.lookW = 1.0 }
        if (z7) { vesh(p, r) { jehona(it) }; p.twitch = .5; p.tilt = .22; p.face = mapOf("jaw" to .5, "lowDown" to .4, "stretch" to .3, "browUp" to .5) }; duart(p); return p }
    private suspend fun make1(e: Kat, r: Int): Actor { if (e.k == 'D') { KR.sende(e); val z = if (Z[e.z] != null) e.z!! else "z1"; val p = beast(kat('B', z), r); p.shoku = beast(kat('B', DYTI[z]!!), r); return p }
        val p = if (e.k == 'B') beast(e, r) else human(if (e.id == "xhaviti") kat('H', "hamiti") else e, r)
        if (e.id == "xhaviti") p.shoku = human(kat('H', "xhaviti"), r) else if (e.id == "cima") p.shoku = human(kat('H', "dreni"), r) else if (e.id == "esati") p.zombi = beast(kat('B', "z6"), r) else if (e.id == "strategi") p.tel = sfond { Telefoni(p, 1) }.await().lidh(); if (e.s2 == 2) p.thmi = merrFemijet(r); return p }

    // ---------- lëvizja
    /** ec me shpejtësinë e vërtetë të lëvizjes; niset e ndalet gradualisht, jo në një çast */
    suspend fun walk(p: Actor, x: Double, z: Double, clip: String = "walk", rate: Double = 1.0, fc: Double? = null, run_: Double? = null) {
        val P = p.root.position; val id = ++p.mv; val c = p.play(clip, .28, rate); val v = run_ ?: max(.2, c.v * rate * (p.leg * 100 / c.leg)); p.sd = .0; var u = if (p.t - p.tv < .12) min(v, p.u) else .0; var ec = false
        until { dt -> if (id != p.mv || p.halt) return@until true; val dx = x - P.x; val dz = z - P.z; val d = hypot(dx, dz); if (d < .05) { if (fc == null && ec) { P.x += p.vx * dt; P.z += p.vz * dt }; return@until true }
            u = min(min(v, if (fc == null) v else .2 + sqrt(6.4 * max(.0, d - .04))), u + dt * max(4.5, v * 3)); val s = min(d, u * dt); ec = true; p.u = u; p.tv = p.t; p.rr = rate * max(.4, u / v); p.rate = p.rr; p.vx = dx / d * u; p.vz = dz / d * u; P.x += dx / d * s; P.z += dz / d * s; p.root.rotation.y += kend(atan2(dx, dz) - p.root.rotation.y) * min(1.0, dt * 7); p.sd += s; val L = max(.3, min(.8, v * .42)); if (p.sd > L) { p.sd = .0; if (!p.qete) step(p, v) }; false }
        if (id == p.mv && fc != null) turn(p, fc) }
    /** kthimi në vend: pak, trupi rrotullohet vetë; më shumë, kthehet me hapa */
    suspend fun turn(p: Actor, a: Double) { val id = p.mv; val n = abs(kend(a - p.root.rotation.y)); if (n > .3 && p.sx != "z" && !p.inft) { val E = hapi(p); val P = p.root.position; p.play("idle", .3); E.shko(P.x, P.z, a, Hapat.Os(T = .5 + .3 * n, n = if (n > 1) 4 else 2)); until { E.mbaroi || p.gone }; return }
        until { dt -> if (id != p.mv) return@until true; val q = kend(a - p.root.rotation.y); p.root.rotation.y += q * min(1.0, dt * 6); abs(q) < .05 || p.gone } }
    /** hapat e vegjël; te vendi i vet arrin duke u kthyer kah lojtari, jo duke u rrotulluar në vend */
    private fun hapi(p: Actor): Hapat = p.ec as? Hapat ?: Hapat(p) { q -> if (!q.qete) step(q, .2) }.also { p.ec = it }
    suspend fun zeVendin(p: Actor, s: Double, f: Double = .75, x: Double = s * .60, z: Double = .62) { val E = hapi(p); p.play("idle", .4); E.shko(x, z, -s * f, Hapat.Os(T = 1.2, n = 4, vx = p.vx, vz = p.vz)); until { E.mbaroi || p.gone } }
    fun step(p: Actor, v: Double) { val z = p.root.position.z; val g = cl(.16 + v * .1, .1, .55) / (1 + abs(z - W.pos.z) * .22); S.vr(if (z > -.1) "sm" else if (W.k == "zyra") "sc" else "st", if (z > -.1) 4 else if (W.k == "zyra") 4 else 6, g, rnd(.9, 1.1), cl(p.root.position.x * .5, -.6, .6), z < -.1) }
    /** zëri i zombit: secili e ka trashësinë e vet, forca sipas largësisë, ana sipas vendit */
    fun zo(p: Actor?, c: List<String>, g: Double = 1.0, d: Double = .0, k: Boolean? = null): Double { val id = p?.e?.id; val q = Z[id]; val P = p?.root?.position; val v = if (p != null) { if (p.zeri.isNaN()) p.zeri = (if (q?.big == true) .88 else if (q?.f ?: H[id]?.f ?: false) 1.12 else 1.0) * rnd(.95, 1.05); p.zeri } else 1.0
        return S.zo(pick(c), g * (if (P != null) cl(1.12 - abs(P.z - min(.0, W.pos.z)) * .055, .55, 1.1) else 1.0), v * rnd(.94, 1.06), if (P != null) cl(P.x * .6, -.6, .6) else rnd(-.4, .4), k ?: (P == null || P.z < -.1), d) }
    fun zo(p: Actor?, c: String, g: Double = 1.0, d: Double = .0, k: Boolean? = null) = zo(p, listOf(c), g, d, k)
    suspend fun doors(to: Double, s: Double = .9) { val r = run; S.play(if (to != .0) "close" else "open", .75); val a = W.door; var t = .0; until(r) { dt -> t += dt / s; val k = cl(t, .0, 1.0); W.door = a + (to - a) * k * k * (3 - 2 * k); t >= 1 }; if (to != .0 && TR.on) leshoje { sleep(.45); TR.kthe() } }
    /** flet një rresht: zë, buzë, titra; pa person flet lojtari */
    suspend fun talk(p: Actor?, key: String, g: Double = Double.NaN, gap: Double = .15, clip: String? = null, who: String? = null) { val id = p?.id ?: "ti"; val r = run; val k = p != null && p.root.position.z < -.12; p?.root?.updateMatrixWorld(); val l = S.say(id, key, if (g.isNaN()) (if (p != null) 1.05 else .95) else g, k, p != null && p.inft); chk(r); if (l == null) return
        sub(who ?: if (p != null) (if (p.known) H[id]!!.emri else "?") else "Ti", l.t, max(1.6, l.d + .7)); if (p != null) { p.say(l); if (clip != null) p.play(clip, .35) }; sleep(l.d + gap, r) }
    /** ndjek pjesët e një bisede sipas kohës së zërit */
    private class Pjeset(val l: Rreshti) { var t = .0; var n = -1; fun hap(dt: Double): Copez? { t = l.now?.invoke() ?: (t + dt); val L = l.s ?: return null; val i = L.indexOfLast { t >= it.a - .03 }; if (i > n) { n = i; return L[i] }; return null } }

    // ---------- pastrimi, radha
    private fun clearAll() { S.cut(); cur?.dispose(); cur = null; shok = emptyList(); ins = emptyList(); FL = emptyList(); dalin.clear(); W.zj = null; for (p in gjithe) if (p !== me) p.dispose(); gjithe.clear(); me?.let { gjithe.add(it) }; act = Veprimet(); near = false; btn(); D.ndal(); TR.pastro(); KR.hiq(); FN.pastro(); U.krt = null; W.insp = false; U.zgj = null; W.ndalu(); U.push = false; U.tipPo = false; U.titraPo = false; W.resetDoor(); W.dalja(false); W.dy = Double.NaN; pamF = null; W.torch.angle = .40; W.torch.color.set("#ffe9cf"); W.calm = false
        W.powerT = 1.0; W.redT = .0; W.pitch = .0; W.zoom = .0; W.torchOn = true; W.ride = false; W.yaw = .0; W.yawK = .0; W.hurt = .0; W.flick = .0; W.hallT = 1.0; W.tx = .0; W.ty = .0; W.tI = 30.0; W.dawnT = .0; W.mir = false; W.ex = 1.3; W.pos.set(.0, 1.63, KZ); W.pl[2].position.set(.0, 2.22, .95) }
    /** kush mbetet jashtë mund të kthehet: ose ende njeri (rasti i dytë), ose i kafshuar */
    private fun kthehet(e: Kat) { if (G.test != null || e.again || e.id in VEQ || rasti() > .7) return; val j = G.deck.indices.firstOrNull { it > G.i + 1 && G.deck[it].k == 'M' && !G.deck[it].again } ?: return; val m = rasti() < .5; val o = G.deck[j]; G.deck = G.deck.toMutableList().also { it[j] = (if (m) kat('M', e.id) { again = true; sg = listOf("kafsh", pick(listOf("vena", "sy", "lekura"))) } else kat('H', e.id) { again = true }).apply { dr = o.dr; kl = o.kl } } }
    fun humb(e: Kat, t: String) { G.q = false; for (id in if (e.id == "xhaviti") EM else if (e.id == "cima") EC else listOf(e.id)) if (G.jashte.none { it.id == id }) G.jashte = G.jashte + Jasht(id, G.i); if (!e.again) { G.lost++; kthehet(e) }; tip(t) }
    private fun themeAt(i: Int) = THEMES[(i / 2) % 4]
    /** shenjat që fitohen */
    fun arrit(k: String) = FN.arrit(k)

    // ---------- nisja
    suspend fun start(at: Boolean, test: String? = null, dt: String? = null) {
        val r = ++run; val c = if (at) G.cp else null; U.err = true; fli(300.0); if (r != run) return; clearAll(); val bt = BRT[test]
        if (test != null) { val d = radha().toMutableList(); d.first { it.id == "strategi" }.s2 = if (test == "s2") 1 else if (test == "s4") 2 else 0; val id = if (test == "s2" || test == "s4") "strategi" else test; var i = if (test == "s3") 12 else d.indexOfFirst { it.id == id }; if (test == "plot") { i = 9; d[i] = kat('H', "gruaja") }; if (bt != null) i = bt.first(d); if (i < 0) { i = 3; d[i] = kat(if (Z[id] != null) 'B' else 'H', id) }; G = Gj(); G.i = i; G.deck = d; G.test = test; bt?.second?.invoke(d)
            if (test == "plot") G.saved = perziej(listOf("biznesi", "plaku", "linda", "arberi", "teuta", "studenti", "shefi", "vrapuesja")).take(vend() - 2) + listOf("vajza", "roja") }
        else if (c != null) { G = Gj.nga(c); G.vp = 0; G.vp = max(0, G.saved.size - vend()); G.deck = radha(G.deck, G.i, RR, ve().gj, jo = G.saved + G.nxj + G.shk.map { it.id } + G.jashte.map { it.id }) }
        else if (dt != null) { G = Gj("normal"); G.dita = dt; G.deck = radha(emptyList(), 0, fara("lugati$dt"), ve().gj) } else { G = Gj(); G.deck = radha(emptyList(), 0, RR, ve().gj) }
        /* kush nuk e ka pa ende Strategin me fëmijët e takon në këtë lojë */ if (test == null && dt == null && lexo("lugatiFe") == null) G.deck.withIndex().firstOrNull { (i, e) -> i >= G.i && e.id == "strategi" && e.k == 'H' }?.value?.s2 = 2
        run { var k = 100.0; while (k > G.hp + 8) { W.dent(.6); k -= 14 } }; W.door = 1.0; W.leaves(.0); G.floor = N0 - G.i; W.show(G.floor!!, true); U.menu = false; U.fundi = false; U.hud = true; hud(); G.on = true; gjalle(true); P.zgjuar(true); S.loop("lift", .55); S.loop("room", .16); S.loop("buzz", .05); S.loop("dawn", .0); S.loop("dread", .0)
        try { S.merr().await(); chk(r)
            if (test != null) { U.err = false; liroMe(); if (test == "plot" || bt != null && G.saved.isNotEmpty()) { ktheju(G.saved.takeLast(2).map { it to true }, r); hud() }; if (test == "s3") strategiNeLift(r) else stop(r); if (ins.any { it.id == "zekri" }) zekriFlet(r); sleep(1.2); S.hush(); ++run; G.on = false; leshoje { menu() }; return }
            if (c == null) intro() else { ktheju(Gj.ins(c), r); U.err = false }; liroMe()
            while (G.i < N0) { if (G.i % 4 == 0 && !ve().pa && G.dita == null) { G.cp = obj(Json(json(G.mare(ins.map { it.e!!.id to it.told }))).lexo()); if (G.i != 0) Gj.ruaj(G.cp) }; G.q = true; val py = G.pye; stop(r); G.h += if (G.q) "1" else "0"; G.pq = if (G.pye == py) G.pq + 1 else 0; if (G.pq > 7) arrit("pyetje"); if (G.deck[G.i].dr && TR.ndez < 4) arrit("terr"); G.i++ }
            finish() }
        catch (e: Throwable) { if (e !is Ndal) { Koha.gabim(e); S.hush(); U.err = false; btn(); sub(null, "Diçka nuk u ngarkua.", 6.0); Koha.setTimeout(2500.0) { if (r == run) leshoje { menu() } } } }
    }
    /** provat: dikush që e fsheh kafshimin, dikush që ndryshon në lift, dalja, terri, zëri prapa derës. I pari e rregullon radhën dhe kthen katin, i dyti gjendjen */
    private val BRT: Map<String?, Pair<(MutableList<Kat>) -> Int, (List<Kat>) -> Unit>> = mapOf(
        "fsheh" to ({ d: MutableList<Kat> -> d[5] = kat('F', pick(listOf("mjeku", "vajza", "roja", "teuta"))) { an = if (R.r() < .5) 1 else 0; vk = pick(FSHEH[id]!!) }; 5 } to { _: List<Kat> -> }),
        "kolla" to ({ d: MutableList<Kat> -> d[4] = kat('F', pick(listOf("genci", "teuta", "biznesi", "gruaja"))) { vk = pick(FSHEH[id]!!); an = if (R.r() < .5) 1 else 0 }; d[6] = kat('H', "blerimi"); 6 } to { d: List<Kat> -> val f = d[4].id; G.saved = listOf("roja", f); G.kuti = 1; G.inf = linkedMapOf(f to Inf(4, 1)) }),
        "dalja" to ({ d: MutableList<Kat> -> d[10] = kat('D', "dalja") { z = pick(listOf("z1", "z3", "z4")); s = perziej(listOf("bat", "kuti", "vegla")) }; 10 } to { _: List<Kat> -> G.saved = listOf("roja", pick(listOf("plaku", "teuta"))); G.hp = 58.0; G.bat = 35.0 }),
        "terr" to ({ d: MutableList<Kat> -> val x = R.r(); d[8] = (if (x < .45) kat('B', pick(listOf("z1", "z2", "z3", "z4"))) else if (x < .85) kat('H', pick(listOf("blerimi", "linda", "arberi", "valbona"))) else kat('M', pick(listOf("blerimi", "linda"))) { sg = listOf("sy", "vena") }).apply { dr = true }; 8 } to { _: List<Kat> -> G.saved = listOf("roja", "genci") }),
        "zeri" to ({ d: MutableList<Kat> -> d[9] = kat('J', "z7") { t = if (R.r() < .4) 1 else 2 }; 9 } to { _: List<Kat> -> G.saved = listOf("roja", pick(listOf("plaku", "teuta"))); G.jashte = perziej(listOf("arberi", "linda", "mjeku", "vajza", "shefi", "blerimi")).take(2).mapIndexed { k, id -> Jasht(id, 2 + k * 3) } }),
        "zombi" to ({ d: MutableList<Kat> -> d[4] = kat('F', pick(listOf("genci", "vajza", "biznesi", "gruaja"))) { vk = pick(FSHEH[id]!!) }; d[8] = kat('H', "blerimi"); 8 } to { d: List<Kat> -> val f = d[4].id; G.saved = listOf("roja", f); G.inf = linkedMapOf(f to Inf(4, 3)) }))
    /** ata që ishin në lift kur u ruajt kati janë prapë brenda */
    private suspend fun ktheju(L: List<Pair<String, Boolean>>, r: Int) { var n = 0; for ((id, told) in L.takeLast(2)) { val s = if (n++ > 0) -1.0 else 1.0; val p = human(hyrja(id), r); p.setEnv(W.env0, .9); p.root.position.set(s * .6, .0, .62); p.root.rotation.y = -s * .75; p.root.visible = true; p.look = V(.0, 1.6, 1.3); p.face = CALM; p.known = true; p.told = told; p.play("idle", .0); ins = ins + p } }
    /** trupi i lojtarit dhe pasqyra duhen vetëm në fillim dhe në fund; ndërkohë lirohen nga memoria */
    private fun liroMe() { val m = me ?: return; gjithe.remove(m); m.dispose(); me = null; W.pq.cel?.liro(); W.pq.cel = null }
    /** lojtari e sheh veten në pasqyrë */
    private suspend fun intro() { val m = me ?: make("ti").also { me = it }; m.root.traverse { it.layers = 2 }; m.root.visible = true; m.setEnv(W.env0, 1.0); m.root.position.set(.0, .0, 1.02); m.root.rotation.y = .0; m.look = V(.0, 1.64, 2.9); m.face = mapOf("frown" to .08); m.play("idle", .0); W.pos.set(.0, 1.63, 1.0); W.yaw = PI; W.yawS = PI; W.torchOn = false; W.ride = true; W.mir = true; W.pl[2].position.set(.0, 2.05, 1.55)
        U.err = false; sleep(.9); val r = run; val l = S.say("ti", "intro", 1.0); chk(r); if (l != null) { m.say(l); sub("Ti", l.t, l.d + .8); sleep(l.d + .5) }; S.play("click"); W.torchOn = true; W.tI = 6.0; sleep(.35); W.yawK = 2.1; W.yaw = .0; run { val z0 = W.pos.z; var t = .0; until { dt -> t += dt; val k = cl((t - .25) / 1.2, .0, 1.0); W.pos.z = z0 + (KZ - z0) * k * k * (3 - 2 * k); t >= 1.7 } }; W.tI = 30.0; W.mir = false; W.yawK = .0; m.root.visible = false; W.pl[2].position.set(.0, 2.22, .95) }

    // ---------- Zekri: klipi me dy zëra; lifti zbret një kat dhe dera s'hapet derisa të kryhet. I pari është lojtari, i dyti Zekri; goja i lëviz vetëm kur flet ai
    private suspend fun zekriRide(q: Actor) { val r = run; val l = S.say(q.id, "ride", 1.35); chk(r); if (l == null) return; q.say(l); val n = Pjeset(l); until { dt -> n.hap(dt)?.let { s -> sub(if (s.kush != 0) "Zekri" else "Ti", s.t, s.b - s.a + .5); q.play(if (s.kush != 0 && s.b - s.a > .5) "talk2" else "idle", .3) }; n.t >= l.d + .15 } }
    private suspend fun zekriFlet(r: Int) { val q = ins.last { it.id == "zekri" }; q.told = true; W.ride = true; S.loop("lift", .22); S.loop("room", .05); S.muffle(1.0); sleep(.1); W.yaw = if (q.root.position.x > 0) -.48 else .48; W.tI = 6.0; sleep(.4); q.look = null; zekriRide(q); S.loop("lift", .6); S.loop("room", .16); q.play("idle", .5); W.yaw = .0; sleep(.5) }

    // ---------- Strategi: vjen duke folur në telefon; lojtari vetëm e lë brenda ose e mbyll derën.
    // Del vetëm një herë te dera, me njërin nga dy zërat (e.s2: 1 i dyti); nëse ka hyrë me të parin, më vonë lifti ngec dhe i bie telefoni
    private suspend fun strategiVjen(p: Actor, e: Kat) {
        val r = run; val P = p.root.position; val z0 = -8.6; val z1 = -.9; val afar = V(.75, 1.2, 2.4); val tel = p.tel!!; P.set(.1, .0, z0); p.root.rotation.y = .0; p.root.visible = true; p.known = true; p.look = afar; p.lookW = 1.0; p.face = CALM + ("browDown" to .3); p.play("idle", .0); tel.vendos(true, true); p.root.updateMatrixWorld(); S.gatit("strategi"); chk(r); doors(.0); S.loop("room", .05)
        var c: String? = null; act.let = lejo(1) { c = "let" }; act.shut = { c = "shut" }; act.ask = null; U.let.jo = false; btn("let", "shut")
        val l = S.say("strategi", if (e.s2 == 1) "biseda2" else "biseda", 1.5, true); val src = S.vs; if (r != run || l == null) { S.ndale(src); chk(r); return }
        p.say(l); val n = Pjeset(l); var fund = false
        // biseda në telefon vazhdon vetë, edhe kur ai hyn në lift
        val zeri = nis { until { dt -> if (fund) return@until true; n.hap(dt)?.let { s -> sub(if (s.kush != 0) "Strategi" else "Në telefon", s.t, min(6.0, s.b - s.a + .4)) }; n.t >= l.d }; fund = true; if (c != "shut") tel.vendos(false) }.kap { S.ndale(src) }
        val wc = p.clip("walk")!!; val wv = wc.v * p.leg * 100 / wc.leg; val v = 1.08; var go: Boolean? = null; var sd = .0; var w = .0 // hap normal; bisedën e vazhdon te dera
        until { dt -> val m = P.z < z1; if (go != m) { go = m; p.play(if (m) "walk" else "talk2", .4, if (m) v / wv else 1.0) }; if (m) { P.z = min(z1, P.z + v * dt); P.x *= 1 - dt * .15; sd += v * dt; if (sd > wv * wc.dur / 2) { sd = .0; step(p, v) } } else if (!near) { near = true; W.zoom = 1.0; W.tI = 22.0 }
            if (fund && !m && p.look != null) { p.look = null; p.play("nerv", .5) }; if (fund && !m) w += dt; c == "shut" || c == "let" && !m || w > 25 }
        near = false; btn(); W.zoom = .0; S.loop("room", .16)
        if (c == "let") { zbresin(r, p); hyn(p, e); p.told = true; if (e.s2 == 0) G.ng = min(N0 - 1, G.i + 2 + (R.r() * 4).toInt()); S.brenda("strategi"); if (!fund) p.look = V(.0, 1.45, -1.2); doors(1.0); S.muffle(1.0); if (!fund) { W.tI = 15.0; S.loop("lift", .22); zeri.await(); p.look = V(.0, 1.6, 1.3) }; S.loop("lift", .6); return }
        fund = true; S.ndale(src); p.sp = null; p.halt = true; p.look = null; p.play("idle", .4); p.face = mapOf("browUp" to 1.0, "frown" to .6); doors(1.0, 1.0); S.muffle(1.0); humb(e, "Strategi ishte njeri. E humbe."); sleep(.4); S.vr("hu", 5, k = true); zo(null, "rz", .75); zo(null, "mz", .7, .5); p.root.visible = false; sleep(1.5)
    }
    /** lifti ngec mes kateve, Strategit i bie telefoni në xhep, e nxjerr, lajmërohet dhe flet derisa të niset prapë */
    private suspend fun strategiNeLift(r: Int) {
        var q = ins.firstOrNull { it.id == "strategi" }; if (q == null) { q = human(kat('H', "strategi"), r); chk(r); q.setEnv(W.env0, .9); if (ins.size > 1) { val o = ins[0]; ins = ins.drop(1); prapa(o) }; val s = if (ins.isNotEmpty() && ins[0].root.position.x > 0) -1.0 else 1.0; q.root.position.set(s * .6, .0, .62); q.root.rotation.y = -s * .75; q.root.visible = true; q.face = CALM; q.known = true; q.told = true; q.play("idle", .0); ins = ins + q }
        S.gatit("strategi"); chk(r); val sx = if (q.root.position.x > 0) 1.0 else -1.0; val tel = q.tel ?: sfond { Telefoni(q, if (sx > 0) 1 else 0) }.await().also { chk(r); q.tel = it.lidh() }; sleep(1.0); W.ride = false; S.loop("lift", .0, .3); S.play("boom", .6); S.play("crk1", .5); W.shake = 1.0; W.flick = .5; buzz(80); tip("Lifti ngeci mes kateve."); sleep(1.1); W.flick = .06; S.loop("room", .05)
        // flet në telefon; lojtari e kthen kokën, e sheh një herë dhe kthehet kah dera
        val larg = V(sx * .1, 1.45, -1.2); q.look = larg; q.face = CALM + ("browDown" to .3)
        val zil = S.ring(); try { sleep(1.7); tel.bie = true; tel.vendos(true); until { if (tel.k < 2.35) zil.hap(); tel.k < 1.1 }; sleep(1.0) } finally { zil.ndal(); tel.bie = false }; S.play("click", .25); until { tel.k < .2 }
        val zg = rnd(3.0, 8.0); fun shiko(t: Double) { val a = t > .35 && t < .35 + zg; W.yaw = if (a) -sx * .48 else .0; W.yawK = if (a) 3.2 else 2.6; W.tI = if (a) 6.0 else 15.0; q.look = if (t > .35 + zg * .45 && t < .35 + zg * .45 + 1.6) null else larg } // lojtari e shikon 3 deri 8 sekonda
        val l = S.say("strategi", "biseda2", 1.15); chk(r); val src = S.vs
        if (l != null) { q.say(l); val n = Pjeset(l); var g = .0; try { until { dt -> val s = n.hap(dt); shiko(n.t); if (s != null) { sub(if (s.kush != 0) "Strategi" else "Në telefon", s.t, min(6.0, s.b - s.a + .4)); q.play(if (s.kush != 0) "talk2" else "idle", .4); g = n.t } else if (n.n >= 0 && l.s!![n.n].kush != 0 && n.t - g > 7) { g = n.t; q.play(pick(listOf("talk", "talk2", "plead")), .6) }; n.t >= l.d + .1 } } catch (x: Throwable) { S.ndale(src); throw x } }
        tel.vendos(false); q.play("idle", .5); q.look = V(.0, 1.6, 1.3); W.yaw = .0; W.yawK = .0; S.play("crk2", .4); W.shake = .6; W.ride = true; S.loop("lift", .6); S.loop("room", .16); tip("Lifti u nis prapë.", 2.5); sleep(.8) }

    // ---------- Qinani (id: hamiti) e Xhaviti: vijnë bashkë, ndalen në gjysmë të rrugës ta ndezin cigaren, pastaj vazhdojnë bisedën deri te dera. Dëgjohen vetëm ata dhe shkrepsa
    /** i njëjti rresht, me buzët vetëm te pjesët e njërit */
    private fun ndaj(l: Rreshti, k: Int): Rreshti { val s = l.s!!.filter { it.kush == k }; val v = ArrayList<Double>(); for (i in l.v.indices step 3) { val m = (l.v[i] + l.v[i + 1]) / 2; if (s.any { m >= it.a - .05 && m <= it.b + .05 }) { v.add(l.v[i]); v.add(l.v[i + 1]); v.add(l.v[i + 2]) } }; return Rreshti(l.o, l.d, v.toDoubleArray(), l.t, l.s, l.a, l.w).also { it.now = l.now } }
    private suspend fun ciftiVjen(p: Actor, e: Kat) {
        val r = run; val q = p.shoku!!; val P = p.root.position; val K = q.root.position; val A2 = listOf(p, q); val zN = -3.7; val zD = -1.05; var c: String? = null; var flet = 0; var fund = false; var sh = "tt"; var T0 = .0
        val C = Cifti(p, q, W.s, W); p.shoket = C; q.shoket = C; P.set(-.33, .0, -7.3); K.set(.33, .0, -7.42); for (w in A2) { w.root.visible = true; w.root.rotation.y = .0; w.known = true; w.qete = true; w.face = CALM; w.play("walk", .0, 1.0, if (w === p) .0 else .6); w.look = V(.0, 1.5, 3.0) }; shok = listOf(q); p.root.updateMatrixWorld(); q.root.updateMatrixWorld()
        // ku shikon secili: t tjetrin, p përpara, f flakën, l lojtarin
        val drejt = arrayOf(V(.0, .0, .0), V(.0, .0, .0)); val shiko = object : Lev { override fun hap(dt: Double) { if (r != run || p.gone || q.gone) { movers.remove(this); return }; T0 += dt; for (i in 0..1) { val w = A2[i]; val o = A2[1 - i]; val T = drejt[i]; when (sh[i]) { 'l' -> { w.look = null; continue }; 't' -> { o.B("Head").getWorldPosition(T); T.y += .05 }; 'f' -> T.copy(C.maja).setY(C.maja.y - .06); else -> T.set(w.root.position.x * .6, 1.42, w.root.position.z + 4) }; w.look = T } } }; movers.add(shiko)
        S.gatit("xhaviti"); chk(r); S.loop("room", .0); S.loop("buzz", .0); S.loop("boil", .0); doors(.0)
        act.let = lejo(2) { c = "let" }; act.shut = { c = "shut"; for (w in A2) { w.halt = true; w.mv++ } /* dera mbyllet menjëherë, edhe kur janë ende larg */ }; act.ask = null; U.let.jo = false; btn("let", "shut")
        fun ik() = c == "shut"
        suspend fun pr(f: (Double) -> Boolean) = until { dt -> ik() || f(dt) }
        suspend fun fol(key: String, seg: ((Int, Copez) -> Unit)? = null) { val l = S.say("xhaviti", key, 1.45, true); chk(r); if (l == null || ik()) return; p.say(ndaj(l, 0)); q.say(ndaj(l, 1)); val n = Pjeset(l); pr { dt -> n.hap(dt)?.let { s -> flet = s.kush; sub(emri(EM[s.kush]), s.t, min(4.0, s.b - s.a + .45)); seg?.invoke(n.n, s) }; n.t >= l.d } }
        suspend fun ec(w: Actor, x: Double, z: Double, a: Double? = null) { walk(w, x, z, "walk", .96, a); if (!w.halt) w.play("idle", .4) }
        suspend fun bashke(vararg f: suspend () -> Unit) = Premtim.krejt(f.map { nis(it) }).await()
        // rruga e parë: "Vallah bre Xhavit, po ta qes një cigare a"
        sh = "pp"; C.pas(1.0) { C.nxjerr() }; bashke({ fol("p1") { i, _ -> sh = if (i > 0) "tt" else "tp" } }, { ec(p, -.28, zN) }, { ec(q, .28, zN) })
        if (!ik()) { bashke({ turn(p, .95) }, { turn(q, -.95) }); sh = "tt"; W.zoom = .95; C.jep { if (!ik()) leshoje { S.say("xhaviti", "shkrepsa", 1.5, true) } }; var t = .0; pr { dt -> t += dt; sh = if (t > 1.2 && t < 4.3) "ff" else "tt"; q.face = if (t > 2.8 && t < 4.1) CALM + mapOf("squint" to .35, "browDown" to .25) else CALM; t > 4.7 }; W.zoom = .0 }
        // rruga e dytë: biseda vazhdon gjatë ecjes, te dera dhe, nëse hyjnë, në lift
        var zeri: Premtim<Unit>? = null; var ardhur = false; var brenda = false; var g = .0; fun gj() { if (ardhur && !brenda) A2.forEachIndexed { i, w -> w.play(if (i == flet && !fund) "talk2" else "idle", .45) } }; fun kthe() { W.yaw = if (flet != 0) -.48 else .48; W.yawK = 3.0; W.tI = 6.0 }
        if (!ik()) { sh = "tt"; zeri = nis { fol("p2") { i, s -> gj(); sh = if (s.kush != 0) "tt" else if (i % 3 == 2) "lt" else "tt"; if (i == 1 || i == 7) C.pi(); if (brenda) kthe() }; fund = true; if (!brenda) gj() }.kap(); pr { dt -> g += dt; g > .55 } }
        if (!ik()) { bashke({ ec(p, -.36, zD, .55) }, { ec(q, .36, zD, -.55) }); ardhur = true; gj(); near = true; W.zoom = .22; W.tI = 22.0; var w = .0; var k = .0
            pr { dt -> if (fund) { w += dt; k += dt; if (k > .1 && k - dt <= .1) sh = "ll"; if (k > 6.5) { k = .2; C.pi() } }; c == "let" || w > 25 } }
        near = false; btn(); W.zoom = .0; fun buze() { S.loop("room", .16); S.loop("buzz", .05) }
        if (c == "let") {
            if (G.zb != null) { C.pusho(); leshoje { walk(q, SHT[W.k]!![0] * -.98, -2.15, "walk", 1.0, .0); q.play("idle", .4) }; zbresin(r, p) }
            for (x in ins) prapa(x); ins = emptyList(); C.pusho(); sh = "pp"; brenda = true; S.brenda("xhaviti"); for (w in A2) { w.halt = false; w.setEnv(W.env0, .9) }
            suspend fun hy(w: Actor, s: Double) { walk(w, s * .20, .05, "walk", 1.0); zeVendin(w, s) }; bashke({ hy(p, -1.0) }, { sleep(.45); hy(q, 1.0) })
            cur = null; shok = emptyList(); ins = ins + p + q; for (w in A2) { w.told = true; w.qete = false }; G.saved = G.saved + EM; G.jashte = G.jashte.filter { it.id !in EM }; G.hp = min(100.0, G.hp + 4); hud(); doors(1.0); S.muffle(1.0)
            if (!fund) { S.loop("lift", .16); sh = "tt"; kthe(); zeri?.await(); sleep(.35) }
            movers.remove(shiko); for (w in A2) w.look = V(.0, 1.6, 1.3); W.yaw = .0; W.yawK = .0; W.tI = 15.0; S.loop("lift", .6); buze(); tip("Qinani dhe Xhaviti hynë bashkë.", 3.0); return }
        S.cut("xhaviti"); C.pusho(); C.ft.kT = .0; val was = P.z > -1.6; for (w in A2) { w.sp = null; w.halt = true; w.play("idle", .3); w.face = mapOf("browUp" to 1.0, "frown" to .6, "wide" to .5) }; sh = "ll"; doors(1.0, 1.0); S.muffle(1.0); buze()
        if (was) for (i in 0 until 3) { S.play(KN, 1.1, k = true); W.shake = .25; W.off[0] = .5; sleep(.42); W.off[0] = .0 }
        G.lost++; humb(e, "Qinani dhe Xhaviti ishin njerëz. I humbe të dy."); sleep(.4); S.vr("hu", 5, k = true); zo(null, "rz", .75); zo(null, "mz", .7, .5); p.root.visible = false; q.root.visible = false; sleep(1.5)
    }

    // ---------- Cima dhe Dreni: vijnë bashkë nga fundi i korridorit; Cima tregon gjithë rrugës, Dreni vetëm dëgjon e tund kokën
    private suspend fun cimaVjen(p: Actor, e: Kat) {
        val r = run; val q = p.shoku!!; val P = p.root.position; val K = q.root.position; val A2 = listOf(p, q); val zD = -1.05; var c: String? = null; var fund = false; var brenda = false; var ardhur = false; var pj = -1; var T0 = .0; var tj = .0; var po = false; var sy = false; var za = -9.0; var kt = false
        P.set(-.40, .0, -10.7); K.set(.40, .0, -10.52); for (w in A2) { w.root.visible = true; w.root.rotation.y = .0; w.known = true; w.qete = true; w.face = CALM; w.play("walk", .0, 1.0, if (w === p) .0 else .5) }; p.face = GAZ; shok = listOf(q); p.root.updateMatrixWorld(); q.root.updateMatrixWorld()
        val D = Tregimi(p, q); val Q = Trupi(q); val kP = V(.0, .0, .0); val kQ = V(.0, .0, .0); D.baza(.42); Q.ba = -.24
        // Cima i flet Drenit, jo neve: gjoksi e koka i rrinë kah ai, vetëm një herë e shikon rrugën para këmbëve.
        // Dreni e shikon Cimën, tund kokën pas çdo fjalie dhe e shikon lojtarin vetëm kur tregimi ka mbaruar
        val shiko = object : Lev { override fun hap(dt: Double) { if (r != run || p.gone || q.gone) { movers.remove(this); return }; T0 += dt; tj = max(.0, tj - dt)
            if (!kt && !brenda && P.z > zD - .22) { kt = true; D.baza(.16); Q.ba = -.10; Q.vendos() }
            val ec = !kt && !brenda; val t = D.syte(); if (t != null) kP.copy(t) else if (ec && za > 1.12 && za < 1.6) kP.set(P.x + .3, .3, P.z + 1.6) else { q.B("Head").getWorldPosition(kP); kP.y += .03 }; p.look = kP
            if (sy && fund && !brenda && T0 % 5.2 < 3.6) { q.look = null; q.lookS = .0; return }
            if (ec && (pj < 0 || T0 % 6.2 > 5.1)) kQ.set(K.x, .55, K.z + 2.5) else { p.B("Head").getWorldPosition(kQ); kQ.y += .02 }; if (tj > 0) kQ.y -= .34 * max(.0, sin((1.1 - tj) * PI * 2 / .55)); q.look = kQ; q.lookS = if (tj > 0) 11.0 else .0 } }; movers.add(shiko)
        S.gatit("cima"); chk(r); S.loop("room", .0); S.loop("buzz", .0); S.loop("boil", .0); doors(.0)
        act.let = lejo(2) { c = "let" }; act.shut = { c = "shut"; for (w in A2) { w.halt = true; w.mv++ } /* dera mbyllet menjëherë, edhe kur janë ende larg */ }; act.ask = null; U.let.jo = false; btn("let", "shut")
        fun ik() = c == "shut"
        suspend fun pr(f: (Double) -> Boolean) = until { dt -> ik() || f(dt) }
        fun kthe() { W.yaw = .48; W.yawK = 3.0; W.tI = 6.0 }
        suspend fun fol() { val l = S.say("cima", "rruga", 1.45, true); chk(r); if (l == null || ik()) return; p.say(l); D.nis(); Q.nis(); Q.vendos(); val n = Pjeset(l); pr { dt -> n.hap(dt)?.let { s -> po = false; sub("Cima", s.t, s.b - s.a + .45) }; pj = n.n; za = n.t; val s = l.s!!.getOrNull(n.n); if (s != null && !po && n.t > s.b + .05) { po = true; tj = 1.1; q.face = CALM + mapOf("browUp" to (if (pj % 3 == 2) .5 else .25), "smile" to (if (pj > 6) .35 else .1)) }; D.fol(n.t, dt, l.a); D.fytyra?.let { p.face = it }; n.t >= l.d } }
        suspend fun ec(w: Actor, x: Double, a: Double) { walk(w, x, zD, "walk", .93, a); if (!w.halt) w.play("idle", .4) }
        val zeri = nis { fol(); fund = true; D.ul(); p.face = GAZ + mapOf("smile" to 1.6, "jaw" to .10); if (ardhur && !brenda) p.play("idle", .5) }.kap()
        Premtim.krejt(listOf(nis { ec(p, -.42, 1.02) }, nis { ec(q, .42, -.62) })).await()
        if (!ik()) { ardhur = true; near = true; W.zoom = .22; W.tI = 22.0; var w = .0; pr { dt -> if (fund) { w += dt; sy = w > .5 }; c == "let" || w > 25 } }
        near = false; btn(); W.zoom = .0; fun buze() { S.loop("room", .16); S.loop("buzz", .05) }
        if (c == "let") {
            if (G.zb != null) { D.ngusht(.5); leshoje { walk(q, SHT[W.k]!![0] * -.98, -2.15, "walk", 1.0, .0); q.play("idle", .4) }; zbresin(r, p) }
            for (x in ins) prapa(x); ins = emptyList(); brenda = true; S.brenda("cima"); for (w in A2) { w.halt = false; w.setEnv(W.env0, .9) }
            // sa i tregon ende, në lift rrinë të kthyer kah njëri-tjetri; pastaj si të gjithë. Dreni hyn i pari, që Cima ta ketë para syve
            D.ngusht(.22); D.majta(false); if (!fund) { D.baza(.36); Q.ba = -.20; Q.vendos() }
            suspend fun hy(w: Actor, s: Double) { walk(w, s * .20, .05, "walk", 1.0); if (w === p) { D.baza(.12); if (!fund) kthe() } else { Q.ba = -.08; Q.vendos() }; zeVendin(w, s, if (fund) .75 else 1.2); if (w === p) { D.ngusht(.80); D.majta(true) } }
            Premtim.krejt(listOf(nis { sleep(.2); hy(q, 1.0) }, nis { sleep(1.05); hy(p, -1.0) })).await()
            cur = null; shok = emptyList(); ins = ins + p + q; for (w in A2) { w.told = true; w.qete = false }; G.saved = G.saved + EC; G.jashte = G.jashte.filter { it.id !in EC }; G.hp = min(100.0, G.hp + 4); hud(); doors(1.0); S.muffle(1.0)
            if (!fund) { S.loop("lift", .16); zeri.await(); sleep(.35) }
            movers.remove(shiko); D.fund(); Q.ul(); for (w in A2) if (abs(kend(w.root.rotation.y)) > 1) leshoje { turn(w, if (w === p) .75 else -.75) }; for (w in A2) { w.lookS = .0; w.look = V(.0, 1.6, 1.3) }; p.face = GAZ + ("smile" to .7); W.yaw = .0; W.yawK = .0; W.tI = 15.0; S.loop("lift", .6); buze(); tip("Cima dhe Dreni hynë bashkë.", 3.0); return }
        S.cut("cima"); D.fund(); Q.ul(); movers.remove(shiko); val was = P.z > -1.6; for (w in A2) { w.look = null; w.lookS = .0; w.sp = null; w.halt = true; w.play("idle", .3); w.face = mapOf("browUp" to 1.0, "frown" to .6, "wide" to .5) }; doors(1.0, 1.0); S.muffle(1.0); buze()
        if (was) for (i in 0 until 3) { S.play(KN, 1.1, k = true); W.shake = .25; W.off[0] = .5; sleep(.42); W.off[0] = .0 }
        G.lost++; humb(e, "Cima dhe Dreni ishin njerëz. I humbe të dy."); sleep(.4); S.vr("hu", 5, k = true); zo(null, "rz", .75); zo(null, "mz", .7, .5); p.root.visible = false; q.root.visible = false; sleep(1.5)
    }

    // ---------- Strategi me dy fëmijët e vet (e.s2: 2). Është në live: telefonin e mban para fytyrës, vajzën për dore. Djali e pyet a është mirë, ai i përgjigjet me të mirë,
    // pastaj nervozohet me dikë në telefon dhe fëmijët i mbulojnë veshët. Fëmijët janë gjithmonë mirë: nuk zënë vend në lift, nuk e mbajnë derën,
    // dalin nga pamja para katit tjetër dhe, po u mbyll dera, zbresin me të nga shkallët
    fun meFemije() = hyrja("strategi").s2 == 2
    fun emriF(id: String) = if (id == "strategi" && meFemije()) "Strategi me dy fëmijët" else emri(id)
    private suspend fun merrFemijet(r: Int, v: Boolean = false): List<Actor> { val L = ArrayList<Actor>(); for (id in listOf("femija1", "femija2")) { val k = make(id, Op(f = false, v = v), r); k.e = kat('H', id); k.known = true; k.fe = true; k.face = FF["q"]!!; if (!v) duart(k); L.add(k) }; return L }
    private var FL: List<Actor> = emptyList(); private fun femijetPrapa() { val L = FL; FL = emptyList(); for (k in L) if (!k.gone) prapa(k) }
    /** në lift, sa flet ai, pamja kthehet herë te ai (0), herë te fëmijët (1): sekonda dhe kush */
    // pas fjalës së fundit ai e mbyll live-in (deri në sekondën ULET), pastaj e ul telefonin dhe pamja shkon te fëmijët deri në MBYLLET
    private val PAMJE = arrayOf(17.8 to 1, 20.6 to 0, 24.3 to 1, 27.2 to 0, 32.75 to 1)
    private val ULET = 32.35
    private val MBYLLET = 34.7
    private suspend fun femijetVjen(p: Actor, e: Kat) {
        val r = run; val a = p.thmi[0]; val b = p.thmi[1]; val N3 = listOf(p, a, b); val sp = W.k == "spital"; val zN = -4.6; val v = 1.1; val EC_ = arrayOf("walk", "fast", "fast"); val sy = charArrayOf('r', 'r'); val tg = Array(3) { V(.0, .0, .0) }; val dr = doubleArrayOf(1.0, -1.0); var c: String? = null; var fund = false; var mb = false; var kth = false; var brenda = 0; var kb = 0; var tani = .0; var pk = 0
        // në spital majtas është karroca, në zyrë dollapët, në bodrum kutitë: rruga lakohet pak
        val X = if (sp) doubleArrayOf(.31, -.26, .87) else if (W.k == "bodrum") doubleArrayOf(-.03, -.58, .50) else doubleArrayOf(.0, -.57, .56); val XN = if (sp) doubleArrayOf(.33, -.31, .89) else if (W.k == "zyra") doubleArrayOf(.11, -.55, .73) else doubleArrayOf(.0, -.71, .62); val XD = doubleArrayOf(.0, -.68, .65); val ZD = doubleArrayOf(-1.22, -.98, -.97); val Z0 = doubleArrayOf(-10.7, -10.54, -10.63); val sh = N3.mapIndexed { i, w -> val k = w.clip(EC_[i])!!; k.v * w.leg * 100 / k.leg }
        N3.forEachIndexed { i, w -> w.root.position.set(X[i], .0, Z0[i]); w.root.visible = true; w.root.rotation.y = .0; w.known = true; w.qete = true; w.play(EC_[i], .0, v / sh[i], i * .37) }; shok = listOf(a, b)
        val tl = p.tel!!; tl.live = true; tl.vendos(true, true); p.gju = .45; p.pm = .26 // e ul kokën vetëm pak, që t'i shihet fytyra
        val ul = if (W.iw > W.ih) -.13 else .0 // në ekran të shtrirë pamja ulet pak, që teksti të mos i mbulojë fëmijët
        val D = Tregimi(p, a, LIVE); val Q = arrayOf(Trupi(a), Trupi(b)); val VS = arrayOf(Veshet(a), Veshet(b)); val dd = PerDore(p, b); dd.mbaj(); for (w in N3) w.root.updateMatrixWorld()
        // në ekran të gjerë shihen krejt; atëherë drita kthehet te ai që shikohet
        fun kthe(k: Int) { val q = 1 - .8 * cl((W.iw / W.ih - .46) / 1.1, .0, 1.0); val g = (1 - q) / .8; val f = k != 0; W.yaw = (if (f) .37 else -.48) * q; W.pitch = -.17 * g - (if (f) .13 * (1 - g) else .0); W.tx = (if (f) -.30 else .41) * g; W.ty = (if (f) -.10 else .14) * g; W.yawK = 3.0; W.tI = (if (f) 9 else 6) + 4 * g }
        // ai shikon te telefoni; djalin sa i përgjigjet dhe kur e mbaron live-in
        val shiko = object : Lev { override fun hap(dt: Double) { if (r != run || N3.any { it.gone }) { movers.remove(this); return }
            for (i in 0..1) { val k = if (i == 0) a else b; val m = sy[i]; if (m == 'l') { k.look = null; continue }; val T = tg[i]; if (m == 'r') T.set(k.root.position.x * .8, 1.1, k.root.position.z + 4) else { (if (m == 'b') p else if (i == 0) b else a).B("Head").getWorldPosition(T); T.y += if (m == 'b') .04 else .07 }; k.look = T }
            val dj = if (fund) !mb else tani > 2.5 && tani < 6.05; tl.syte = !(dj || fund); if (dj) { a.B("Head").getWorldPosition(tg[2]); tg[2].y += .06 }; p.look = if (dj) tg[2] else if (brenda != 0) V(.0, 1.6, 1.3) else null
            if (brenda == 2 && !mb) { val k = PAMJE.lastOrNull { tani >= it.first }?.second ?: 0; if (k != pk) { pk = k; kthe(k) } } } }; movers.add(shiko)
        S.gatit("femijet"); chk(r); S.loop("room", .0); S.loop("buzz", .0); S.loop("boil", .0); doors(.0)
        act.let = lejo(1) { c = "let" }; act.shut = { c = "shut"; for (w in N3) { w.halt = true; w.mv++ } /* dera mbyllet menjëherë, edhe kur janë ende larg */ }; act.ask = null; U.let.jo = false; btn("let", "shut")
        fun ik() = c == "shut"
        suspend fun pr(f: (Double) -> Boolean) = until { dt -> ik() || f(dt) }
        fun bej(x: Fem) { val i = x.i; if (x.s != null) sy[i] = x.s; if (x.f != null) (if (i == 0) a else b).face = FF[x.f]!!; if (x.m == 1) VS[i].mbulo() else if (x.m == 0) VS[i].lesho(); if (x.b != null) Q[i].vendos(x.b.copyOf().also { it[0] *= dr[i] }) }
        suspend fun fol() { val l = S.say("femijet", "live", 1.45, true); chk(r); if (l == null || ik()) return; if (G.test == null) shkruaj("lugatiFe", 1); p.say(ndaj(l, 0)); a.say(ndaj(l, 1)); D.nis(); for (q in Q) q.nis(); val n = Pjeset(l)
            pr { dt -> val s = n.hap(dt); tani = n.t; if (s != null && s.t.isNotEmpty()) sub(if (s.kush != 0) "Djali" else "Strategi", s.t, s.b - s.a + .45); while (kb < FEM.size && tani >= FEM[kb].t) bej(FEM[kb++]); if (tani > 6) dd.lesho(.35); D.fol(tani, dt, l.a); D.fytyra?.let { p.face = it }; tani >= ULET } }
        suspend fun ec(w: Actor, x: Double, z: Double, q: Double? = null) { val i = N3.indexOf(w); val m = w.mv + 1; walk(w, x, z, EC_[i], v / sh[i], q); if (!w.halt && q != null && w.mv == m) w.play("idle", .4) }
        fun kthehu() { if (kth) return; kth = true; for ((w, q) in listOf(p to -.75, a to .75, b to .6)) if (abs(kend(w.root.rotation.y - q)) > .2) leshoje { turn(w, q) } }
        // zëri mbaroi: ai e ul telefonin dhe kthehet kah fëmijët me të mirë; ata i lëshojnë veshët dhe shikohen
        val mbyllja = nis { fol(); fund = true; D.ul(); dd.lesho(); while (kb < FEM.size && FEM[kb].t < ULET) kb++; tani = ULET
            if (c != "shut") { tl.vendos(false); p.face = CALM + ("smile" to .4); if (brenda == 2) { kthehu(); S.loop("lift", .6) } }
            pr { dt -> tani += dt; while (kb < FEM.size && tani >= FEM[kb].t) bej(FEM[kb++]); tani >= MBYLLET }
            mb = true; if (c != "shut") { for (x in VS) x.lesho(); sy.fill('l'); a.face = FF["q"]!!; b.face = FF["q"]!!; for (q in Q) q.vendos(); p.face = CALM + ("smile" to .25) } }.kap()
        // në gjysmë të rrugës ndalet sa e merr zjarrmia; po u shtyp "Lëre brenda", vazhdon drejt
        var nd = false; Premtim.krejt(listOf(nis { ec(p, XN[0], zN, .0) }, nis { ec(a, XN[1], zN + .24, .35) }, nis { ec(b, XN[2], zN + .10, -.35) })).pastaj { nd = true }.kap(); pr { nd || c == "let" }
        if (!ik() && c != "let") { W.zoom = .7; W.pitch = ul * .5; pr { c == "let" || fund || tani > 10.8 } }; W.zoom = .0
        if (!ik()) { dd.lesho(.35); W.pitch = ul; suspend fun te(w: Actor, i: Int, q: Double) { if (sp) ec(w, X[i], -1.95); if (!ik()) ec(w, XD[i], ZD[i], q) }; Premtim.krejt(listOf(nis { te(p, 0, .0) }, nis { sleep(.12); if (!ik()) te(a, 1, .32) }, nis { sleep(.2); if (!ik()) te(b, 2, -.32) })).await() }
        if (!ik()) { near = true; W.zoom = if (W.iw < W.ih * .7) .06 else .22 /* në ekran të ngushtë duhet të zënë vend që të tre */; W.pitch = ul; W.tI = 22.0; var w = .0; pr { dt -> if (fund) w += dt; c == "let" || w > 25 } }
        near = false; btn(); W.zoom = .0; W.pitch = .0; fun buze() { S.loop("room", .16); S.loop("buzz", .05) }
        if (c == "let") {
            if (G.zb != null) { /* i lëshojnë rrugë atij që del */ val s = SHT[W.k]!![0]; for ((k, x, z) in listOf(Triple(if (s < 0) b else a, -s, -2.12), Triple(if (s < 0) a else b, -s * .34, -2.42))) leshoje { walk(k, x, z, "fast", 1.1, s * .3); k.play("idle", .4) }; zbresin(r, p) }
            for (x in ins) prapa(x); ins = emptyList(); brenda = 1; S.brenda("femijet"); dr[1] = 1.0; D.ngusht(.3) /* te dera krahun e mban afër trupit */; for (w in N3) { w.halt = false; w.setEnv(W.env0, .9) }
            suspend fun hy(w: Actor, x: Double, z: Double, f: Double, x0: Double) { walk(w, x0, .05, EC_[N3.indexOf(w)], if (w === p) 1.0 else 1.1); if (w === p && !fund) kthe(0); zeVendin(w, 1.0, f, x, z); if (w === p) D.ngusht(1.0) }
            // fëmijët hyjnë të parët
            Premtim.krejt(listOf(nis { hy(a, -.55, .86, if (fund) -.75 else -1.0, -.24) }, nis { sleep(.35); hy(b, -.27, .36, if (fund) -.6 else -.75, -.10) }, nis { sleep(1.15); hy(p, .60, .62, if (fund) .75 else 1.15, .22) })).await()
            cur = null; shok = emptyList(); ins = ins + p; FL = listOf(a, b); brenda = 2; for (k in FL) { dalin.add(k); k.qete = false }; p.told = true; p.qete = false; G.saved = G.saved + "strategi"; G.jashte = G.jashte.filter { it.id != "strategi" }; G.hp = min(100.0, G.hp + 2); hud(); doors(1.0); S.muffle(1.0)
            if (!fund) S.loop("lift", .16); mbyllja.await()
            movers.remove(shiko); D.fund(); p.pm = .6; p.gju = .0; for (q in Q) q.ul(); kthehu(); p.look = V(.0, 1.6, 1.3); a.look = null; b.look = null; W.yaw = .0; W.pitch = .0; W.tx = .0; W.ty = .0; W.yawK = 2.8; leshoje { sleep(1.5); if (W.yawK == 2.8) W.yawK = .0 } /* kthimi te dera i qetë */; W.tI = 15.0; S.loop("lift", .6); buze(); tip("Strategi hyri me dy fëmijët. Fëmijët nuk zënë vend.", 4.0); return }
        S.cut("femijet"); U.titraPo = false; D.fund(); for (q in Q) q.ul(); for (x in VS) x.lesho(.4); movers.remove(shiko); dd.lesho(); tl.syte = false; for (w in N3) { w.look = null; w.sp = null; w.halt = true; w.play("idle", .3) }; p.face = mapOf("browUp" to .9, "frown" to .4); a.face = FF["t"]!!; b.face = FF["t"]!!; doors(1.0, 1.0); S.muffle(1.0); buze()
        // askush nuk humb: babai i merr fëmijët dhe zbresin nga shkallët
        G.q = false; G.lost++; G.shk = G.shk + Zbritur("strategi", G.i, true); tip("Strategi i mori fëmijët dhe po zbresin nga shkallët.", 4.0); for (i in 0 until 7) { sleep(if (i > 0) .27 else .5); S.vr("st", 6, .34 - .04 * i, rnd(.95, 1.15), -.25, true) }; for (w in N3) w.root.visible = false; sleep(.8)
    }

    // ---------- Esati: ikën nga një zombi me këmbë të lënduara, i bërtet, dhe duhet lënë brenda e mbyllur dera para se të arrijë zombi
    private suspend fun esatiVjen(p: Actor, e: Kat) {
        val r = run; val z = p.zombi!!; val P = p.root.position; val K = z.root.position; val b = Z["z6"]!!; val zD = -.92; var c: String? = null; var on = true; var gr = 2.5; var sd = .0; val gi = Qortimi(p)
        P.set(-.26, .0, -7.6); K.set(.42, .0, -9.5); for (w in listOf(p, z)) { w.root.visible = true; w.root.rotation.y = .0 }; p.known = true; p.play("fast", .0); p.face = FEAR + ("wide" to .4); shok = listOf(z)
        val zc = z.clip("z_drag")!!; val zv = b.r * zc.v * z.leg * 100 / zc.leg; z.play("z_drag", .0, b.r, 1.0); val zl = V(.0, .0, .0); z.look = zl; z.face = DEADF; z.lookW = .8; p.root.updateMatrixWorld(); z.root.updateMatrixWorld()
        // zombi zvarritet pas tij gjithë kohës
        val zvarr = object : Lev { override fun hap(dt: Double) { if (r != run || z.gone || !on) { movers.remove(this); return }; val br = p in ins; val tx = if (br) .0 else P.x; val tz = if (br) .0 else P.z; K.z = min(K.z + zv * dt, -.62); K.x += ((if (K.z > -3) tx * .6 else .42) - K.x) * dt * .25; sd += zv * dt; if (sd > .42) { sd = .0; step(z, .5) }; (if (br) W.c else p.B("Head")).getWorldPosition(zl); z.reach[1] += ((if (tz - K.z < 2.2 && br || P.z - K.z < 2.2) .8 else .0) - z.reach[1]) * dt * 2; z.rt[1].set(K.x * .5, 1.42, K.z + .62); gr -= dt; if (gr < 0) { gr = rnd(1.6, 3.2); zo(z, listOf("gz", "gz", "hz", "bz"), .8) } } }; movers.add(zvarr)
        S.gatit("esati"); chk(r); S.loop("dread", .20, 1.0); doors(.0); act.let = { c = "let" }; act.shut = { c = "shut" }; act.ask = null; U.let.jo = false; btn("let", "shut"); tip("Esatin po e ndjek një zombi!", 4.0)
        val l = S.say("esati", "ik", 1.5, true); chk(r); if (l != null) p.say(l); val D_ = l?.d ?: 3.3; val m2 = l?.s?.getOrNull(1)?.a ?: 2.0; val anash = V(.0, .0, .0); var t = .0; var n = -1; var fz = 0; var s2 = .0; var w = .0; var kapur = false
        until { dt -> t = if (t < D_ && l?.now != null) l.now!!() else t + dt; if (l?.s != null && t < D_) { val i = l.s.indexOfLast { t >= it.a - .03 }; if (i > n) { n = i; val s = l.s[i]; sub("Esati", s.t, s.b - s.a + .5) } }
            var v = .0; var a = .0; val te = P.z >= zD
            if (t < m2 - .12) v = 1.5 else if (t < D_ + .1) { if (fz < 1) { fz = 1; p.play("nerv", .3); gi.ngrit() }; a = 1.95 } else if (!te) { if (fz < 2) { fz = 2; gi.ul(); p.play("fast", .25, 1.12) }; v = 1.7 }
            if (v != .0) { P.z = min(zD, P.z + v * dt); P.x *= 1 - dt * (if (P.z > -3) .7 else .12); s2 += v * dt; if (s2 > .74) { s2 = .0; step(p, v) } } else if (te && fz < 3) { fz = 3; p.play("pant", .35); near = true; W.zoom = .6; W.tI = 24.0 }
            p.root.rotation.y += kend(a - p.root.rotation.y) * min(1.0, dt * (if (fz == 1) 7 else 9))
            // shikon mbrapa mbi sup sa vrapon, zombin kur i bërtet, lojtarin te dera
            val mbrapa = fz == 0 && t > .15 && t < 1.35 || fz == 2 && (t * 1.1 % 1) < .35 || fz == 3 && (t % 3.4) < .9; if (fz == 1) z.B("Head").getWorldPosition(anash) else anash.set(P.x + 2, 1.6, P.z + .5); p.look = if (fz == 1 || mbrapa) anash else null; p.lookS = if (mbrapa || fz == 1) 9.0 else 6.0
            if (fz == 3) w += dt; if (P.z - K.z < .72 && fz == 3) { kapur = true; return@until true }; c == "shut" || c == "let" && fz == 3 }
        near = false; btn(); W.zoom = .0; gi.ul(); p.lookS = 5.0
        fun mbaro() { on = false; movers.remove(zvarr); z.reach.fill(.0); z.look = null; S.loop("dread", .0, 2.0) }
        if (c == "let") {
            S.brenda("esati"); p.look = null; hyn(p, e, "fast"); p.told = true; cur = z; shok = emptyList(); var mb = false; act.shut = { if (!mb) { mb = true; btn(); S.play("close", .8) } }; btn("shut"); tip("Zombi po vjen! Mbylle derën!", 4.0)
            until { dt -> if (mb) W.door = min(1.0, W.door + dt / .9); W.door >= 1 || K.z >= -.64 && W.door < .84 }; btn()
            if (W.door >= 1 && K.z < -1.7) { mbaro(); W.tI = 11.0; S.muffle(1.0); S.loop("lift", .6); sleep(.5); zo(z, "dz", .8); zo(z, "rz", 1.1, .15); tip("Esati shpëtoi. Zombi mbeti jashtë.", 3.5); sleep(.7); z.root.visible = false; return }
            mbaro(); assault(z, b.v, b.hits, b.n, !mb, false); return }
        if (kapur) { // zombi e zuri para derës
            W.flick = .0; W.hallT = .0; S.play("snap"); S.cut("esati"); sleep(.35); S.vr("hu", 5, 1.1, k = true); zo(z, "rz", .9); zo(z, "mz", .8, .35); sleep(.75); p.root.visible = false; G.lost++; G.q = false; tip("Vonove shumë. Zombi e zuri Esatin."); mbaro(); shok = emptyList(); cur = z; p.dispose(); K.set(.0, .0, -1.75); W.hallT = 1.0; sleep(.25); assault(z, b.v, b.hits, b.n, true); return }
        // e la jashtë
        S.cut("esati"); p.sp = null; p.face = mapOf("browUp" to 1.0, "wide" to .8, "frown" to .6, "stretch" to .5, "jaw" to .2); doors(1.0, 1.0); S.muffle(1.0); mbaro(); p.play("run", .2); for (i in 0 until 4) { sleep(if (i > 0) .34 else .5); S.play(KN, 1.15, k = true); W.shake = .25; W.off[0] = .5; sleep(.10); W.off[0] = .0 }
        humb(e, "Esati ishte njeri. E humbe."); sleep(.5); S.vr("hu", 5, 1.1, k = true); zo(z, "rz", .9, .25); zo(z, "mz", .8, .7); p.root.visible = false; z.root.visible = false; sleep(1.6)
    }

    // ---------- vendet në lift: kur është plot, lojtari zgjedh kush zbret nga shkallët
    fun hyrja(id: String): Kat = G.deck.withIndex().lastOrNull { (i, e) -> e.id == id && i <= G.i && e.k != 'M' && e.k != 'B' }?.value ?: kat('H', id)
    fun shkP(id: String) = if (id == "strategi" && meFemije()) 1.0 else gjasa(id, min(G.i, N0 - 1), G.saved.any { it != id && AF[it]?.first == "shkall" })
    private fun shkT(id: String): String { val p = shkP(id); return "Gjasat nga shkallët: " + (if (ka("biznesi") && id != "biznesi") "${(p * 100).roundToInt()}%" else if (p >= .66) "të mira" else if (p >= .42) "mesatare" else "të pakta") }
    private fun rreshtat(id: String): List<Pair<String, String>> { val L = ArrayList<Pair<String, String>>(); if (id == "strategi" && meFemije()) L.add("gj" to "Me dy fëmijët e vet"); if (G.inf[id]?.di == true) L.add("kq" to "I kafshuar " + mkKu(hyrja(id))); if (id in G.sher) L.add("gj" to "U shërua"); if (id in G.nx) L.add("kq" to "Zbret në katin tjetër"); L.add("gj" to shkT(id)); return L }
    /** hap fletën; loja ndalet derisa lojtari vendos */
    private suspend fun hapFleten(t: String, p: String?, bt: List<BtF>, n: Int = 1, x: String = "Mbylle", jo: (String) -> Person? = { null }): Pair<String, List<String>>? { if (ndal || !G.on) return null; val r = run; ngri(true); val q = Premtim<Pair<String, List<String>>?>()
        val f = Fleta(t, p, G.saved.reversed().map { jo(it) ?: Person(it, rreshtat(it)) }, n, bt, x) { k, z -> q.ok(if (k != null) k to z else null); U.mbyll() }; U.flete = f; U.hap(Dg.FLETA); U.kurMbyllet = { q.ok(null) }; val v = q.await(); U.flete = null; ngri(false); return if (r == run) v else null }
    private suspend fun kushZbret(m: Int): List<String>? = hapFleten("Lifti është plot", if (m > 1) "Duhen dy vende. Zgjidhi dy veta që zbresin nga shkallët." else "Zgjidhe kush zbret nga shkallët, që të hyjë tjetri.", listOf(BtF("dil", true, { it.size == m }) { z -> if (z.size == m) (if (m > 1) "Zbresin " else "Zbret ") + lidh(z.map { emri(it) }) else if (m > 1) "Zgjidh dy veta" else "Zgjidh dikë" }), m, "Kthehu") { if (it == "zekri") Person(it, listOf("" to "Po doli, nuk lirohet asnjë vend."), true) else null }?.takeIf { it.first == "dil" }?.second
    private var lejoPo = false
    /** butoni "Lëre brenda": kur s'ka vend, së pari zgjidhet kush zbret; po u kthye lojtari, vendimi mbetet i hapur */
    fun lejo(n: Int, ok: () -> Unit): () -> Unit = { leshoje { val m = G.saved.size + n - vend(); if (m <= 0) { G.zb = null; ok() } else if (!lejoPo) { lejoPo = true; val L = try { kushZbret(m) } finally { lejoPo = false }; if (L != null) { G.zb = L; ok() } } } }
    /** figura e dikujt që është në lift; kush rri prapa lojtarit ngarkohet prapë */
    suspend fun figura(id: String, r: Int): Actor { val th = if (id == "strategi" && meFemije()) nis { merrFemijet(r, true) }.kap() else null; val p = ins.firstOrNull { it.e!!.id == id }; if (p != null) { ins = ins - p; dalin.add(p); p.mbaj?.lesho(); p.shtyn = false; p.th = th; return p }
        val q = human(hyrja(id), r, true); chk(r); val s = if (ins.any { it.root.position.x > 0 }) -1 else 1; q.root.position.set(s * .55, .0, KZ + .42); q.root.rotation.y = PI; q.root.visible = true; q.setEnv(W.env0, .9); q.known = true; q.face = CALM; q.play("idle", .0); dalin.add(q); q.th = th; return q }
    /** del nga lifti dhe ecën te shkallët; kthehet sapo ka kaluar derën, ecjen e vazhdon vetë */
    suspend fun zbret(id: String, r: Int, Q: Premtim<Actor>, keq: Boolean) { val p = Q.await(); val ec = if (keq) "hurt" else "fast"; val TH = try { p.th?.await() } catch (x: Throwable) { null } ?: emptyList(); p.th = null; chk(r); val P = p.root.position; val (a, z) = SHT[W.k]!!; G.saved = G.saved - id; hud(); p.look = null; p.halt = false; if (!keq) { p.face = mapOf("browUp" to .7, "frown" to .45, "upUp" to .1); leshoje { talk(p, "dl", gap = .0) } } else zo(p, "bz", .8); sleep(.5); p.look = V(a * .8, 1.5, -9.0)
        suspend fun dil(w: Actor, v: Double) { val K = w.root.position; walk(w, cl(K.x * .3, -.22, .22), .02, ec, v); chk(r); w.setEnv(null, 1.0); leshoje { walk(w, a * .62, z + .55, ec, v); walk(w, a * 2.1, z, ec, v); w.root.visible = false; dalin.remove(w); w.dispose() }; until(r) { K.z < -1.75 || w.gone } }
        // fëmijët e Strategit i shkojnë menjëherë pas
        val s0 = if (P.x > 0) -1 else 1; Premtim.krejt(listOf(nis { dil(p, 1.0) }) + TH.mapIndexed { i, k -> nis { k.root.position.set((if (i > 0) -s0 else s0) * .52, .0, KZ + .42 + i * .2); k.root.rotation.y = PI; k.root.visible = true; k.setEnv(W.env0, .9); k.look = V(a * .8, 1.2, -9.0); k.face = FF["t"]!!; k.play("idle", .0); dalin.add(k); sleep(.45 + i * .5); dil(k, if (i > 0) 1.35 else 1.25) } }).await() }
    /** rastësia: në lojën e ditës varet nga kati dhe personi, që të jetë e njëjtë për të gjithë */
    fun rasti(k: String? = null): Double { val d = G.dita ?: return R.r(); if (G.rI != G.i) { G.rI = G.i; G.rN = 0 }; return fara(d + "|" + (k ?: "${G.i}|${G.rN++}"))() }
    /** kush zbret: i shëndoshi provon nga shkallët; i kafshuari s'arrin askund dhe lojtari e merr vesh çka fshihte */
    fun largo(id: String): String { val I = G.inf[id]; G.nx = G.nx - id; if (I == null) { G.shk = G.shk + Zbritur(id, G.i, rasti("sh$id") < shkP(id)); return "" }; G.inf.remove(id); arrit("kolla"); G.nxj = G.nxj + id; G.h = me1(G.h, I.i0); return emri(id) + " e fshihte kafshimin " + mkKu(hyrja(id)) + "." }
    /** kati [i] numërohet si vendim i mirë */
    fun me1(h: String, i: Int) = if (i < h.length) h.substring(0, i) + "1" + h.substring(i + 1) else h.take(i) + "1"
    suspend fun zbresin(r: Int, p: Actor?) { val L = G.zb; G.zb = null; if (L.isNullOrEmpty()) return; val a = SHT[W.k]!![0]; val F = L.map { id -> nis { figura(id, r) }.kap() }; btn(); W.zoom = .0; W.flick = .03; S.pre("ti", 2)
        if (p != null) { p.halt = false; if (p.tel == null) p.look = null; leshoje { walk(p, -a * .70, -1.42, "walk", 1.0, a * .35); p.play("idle", .4) } }
        if (Premtim.gara(F[0], pritja(.05)).await() == 0) { W.yaw = if (F[0].vlera!!.root.position.x > 0) -.45 else .45; W.tI = 9.0 }; talk(null, pick(listOf("dl1", "dl2")), gap = .0); W.yaw = .0; W.tI = 22.0
        var ks = ""; for ((i, id) in L.withIndex()) { val k = (G.inf[id]?.st ?: 0) > 2; ks += largo(id) + " "; zbret(id, r, F[i], k) }; ks = ks.trim(); tip(ks.ifEmpty { lidh(L.map { emriF(it) }) + (if (L.size > 1) " po zbresin" else " po zbret") + " nga shkallët." }, if (ks.isNotEmpty()) 4.5 else 3.0) }
    /** njeriu hyn dhe zë vend në lift */
    private fun vendi(): Double { val s = if (ins.isNotEmpty() && ins.last().root.position.x > 0) -1.0 else 1.0; val old = ins.firstOrNull { sign(it.root.position.x) == s }; if (old != null) { ins = ins - old; prapa(old) }; return s }
    /** lifti është i ngushtë: ai që ishte aty ecën prapa lojtarit, ku nuk shihet më */
    fun prapa(p: Actor) { S.drop(p.id); dalin.add(p); p.shtyn = false; p.mbaj?.lesho(); (p.ec as? Hapat)?.liro(); p.look = null; p.lookW = .0; p.halt = false; leshoje { try { walk(p, (if (p.root.position.x > 0) 1 else -1) * .72, CD - .3, "walk", 1.15) } catch (x: Ndal) { }; dalin.remove(p); p.dispose() } }
    suspend fun hyn(p: Actor, e: Kat, ec: String = "walk") { if (e.id != "strategi") leshoje { talk(null, pick(listOf("in1", "in2")), gap = .0) }; val side = vendi()
        p.halt = false; p.setEnv(W.env0, .9); walk(p, side * .14, .1, ec, 1.0); zeVendin(p, side); p.look = V(.0, 1.6, 1.3); cur = null; p.face = CALM; p.known = true; ins = ins + p; G.saved = G.saved + e.id; if (e.k == 'F' && !e.sh) G.inf[e.id] = Inf(G.i, 0, e.gjet); if (e.id == "infermierja" && !G.sk) { G.sk = true; G.kuti++ }; G.jashte = G.jashte.filter { it.id != e.id }; if (e.again) G.lost = max(0, G.lost - 1); G.hp = min(100.0, G.hp + 2); hud(); afTip(e.id) }
    /** çka di të bëjë kush sapo hyri */
    private fun afTip(id: String) { val a = AF[id]!!; if (GATI.containsMatchIn(a.first)) tip(emri(id) + ". " + a.second + ".", 4.5) }
    /** e çara e derës: hapet nga goditjet dhe mbetet qashtu qysh ka mbetur, edhe kur lifti zbret; vetëm Besimi e ndreq */
    fun cara(): Double { G.cara = max(G.cara, if (G.hp < 55) (55 - G.hp) / 55 * .075 else .0); W.gap = G.cara; return G.cara }
    private suspend fun stop(r: Int) {
        femijetPrapa(); val e = G.deck[G.i]; val fl = N0 - G.i; W.ride = true; W.yaw = .0; S.loop("lift", .6); S.muffle(1.0); if (ka("puntori") && ins.all { it.id != "puntori" || it.told }) { G.hp = min(100.0, G.hp + 3); G.cara = .0; hud() }; cara(); W.tI = 15.0
        val zp = if (e.k == 'J') JH.zgjidhe(e) else null; if ((e.k == 'B' || e.k == 'D' || zp?.t == 2) && G.i != 0) { val d = listOf("vajza", "dreni", "strategi").firstOrNull { ka(it) }; if (d != null) leshoje { sleep(1.4); tip((if (d != "strategi") emri(d) + " dëgjon rrënkime" else "Strategin e lajmëruan") + (if (e.k == 'D') ": në katin tjetër zombitë janë larg derës." else ": në katin tjetër ka zombi."), 4.0) } }
        val k = themeAt(G.i); val mk = nis { W.theme(k); chk(r); if (zp != null) (if (zp.t == 1) human(hyrja(zp.id), r) else beast(e, r)) else make1(e, r) }; ng++; mk.nefund { ng-- }.kap(); zerat(e, zp); S.pre("ti", 1); if (G.i != 0) S.pre("ti", 2); val nx = if (G.test != null) null else G.deck.getOrNull(G.i + 1)
        if (nx != null) { mk.pastaj { if (r == run) { for (m in MS(nx)) geo(m).kap(); zerat(nx, null) } }; val t = themeAt(G.i + 1); if (t != k) leshoje { W.corridor(t) } }
        if (G.i != 0 && G.i == G.ng) { G.ng = 0; strategiNeLift(r) }
        else if (ins.any { it.id == "zekri" && !it.told }) zekriFlet(r)
        else if (ins.any { !it.told }) { val q = ins.last { !it.told }; q.told = true; sleep(.8); W.yaw = if (q.root.position.x > 0) -.48 else .48; W.tI = 6.0; sleep(.75); q.look = null; talk(q, "ride", 1.0, clip = "talk2"); q.play("idle", .5)
            if (q.id == "puntori") { S.play("tool"); G.hp = min(100.0, G.hp + 35); W.resetDoor(); G.cara = .0; var i = 100.0; while (i > G.hp + 8) { W.dent(.5); i -= 14 }; hud(); tip("Besimi e rregulloi derën: +35%") }; W.yaw = .0; sleep(.5) }
        else { if (G.i > 2 && R.r() < .45) Koha.setTimeout(700.0) { if (r == run) S.play(listOf("fa1", "fa2", "cry", "crk1", "crk2"), .5) }; if (G.i > 0 && R.r() < .6) zo(null, listOf("gz", "gz", "rz", "hz", "dz", "sz"), rnd(.7, 1.1), rnd(.1, 1.2)); sleep(1.9) }
        if (G.saved.isNotEmpty() && (G.test == null || BRT[G.test] != null)) { BR.rruga(e, r); chk(r); W.tI = 15.0; W.yaw = .0 }
        until { W.ud != 1 }; G.floor = fl; W.show(fl, true); hud(); val wt = Koha.setTimeout(4500.0) { if (r == run) tip("Po ngarkohet kati…", 9.0) }; val p = try { mk.await() } finally { Koha.clearTimeout(wt) }; cur = p; chk(r); W.hallT = if (e.k == 'B') .55 else 1.0; W.flick = if (e.k == 'B') .45 else if (G.i > 14) .12 else .03; S.loop("boil", if (k == "bodrum") .22 else .0)
        until { W.mberrij() }; sleep(.35); W.ride = false; S.loop("lift", .0); S.play("ding", .7); W.show(fl); W.shake = .3; sleep(.5); S.muffle(.0); W.tI = 30.0; if (e.dr) TR.ndalet(r)
        if (e.k == 'J') JH.kati(p, e, r) else if (e.k == 'D') { shok = listOf(p.shoku!!); KR.kati(p, r) } else if (e.k == 'B') { if (e.dr) TR.zombi(p, e) else attack(p, e) } else if (e.id == "strategi") { if (e.s2 == 2) femijetVjen(p, e) else strategiVjen(p, e) } else if (e.id == "xhaviti") ciftiVjen(p, e) else if (e.id == "cima") cimaVjen(p, e) else if (e.id == "esati") esatiVjen(p, e) else { if (!e.dr) BR.nxirri(r); caller(p, e) }
        chk(r); TR.kthe(); sleep(.4); for (q in shok) q.dispose(); shok = emptyList(); cur?.let { it.dispose(); cur = null }; if (ins.none { it.id == e.id }) S.drop(e.id); if (e.s2 == 2) S.drop("femijet"); if (zp != null && ins.none { it.id == zp.id }) S.drop(zp.id)
    }
    /** zërat që duhen në një kat, merren para se të hapet dera */
    private fun zerat(e: Kat, z: ZeriPas.Kush?) { if (e.k == 'J') { if (z != null) { S.pre(z.id); S.pre(z.id, 2) } } else if (e.k == 'D') return else if (e.id in VET) S.pre(if (e.s2 == 2) "femijet" else e.id) else if (e.k != 'B') { S.pre(e.id); S.pre(e.id, 1) } else if (Z[e.id]!!.say > 0) S.pre(e.id) }

    // ---------- dikush pret
    private suspend fun caller(p: Actor, e: Kat) {
        val inf = p.inft; val F = e.k == 'F'; val r = run; val qs = questions(e.id); fun qt(n: Int) = S.line("ti", qs[n].q)!!.t
        var asked = 0; var choice: String? = null; var busy = false; val P = p.root.position; val terr = e.dr && TR.on; var tr: Terri.Larg? = null; P.set(rnd(-.35, .35), .0, if (terr) -9.6 else if (inf && G.i < 15) -6.3 else -7.4); p.root.rotation.y = .0; p.root.visible = true; p.play(if (inf) "hurt" else "walk", .0); if (W.door > .02) doors(.0)
        val lie = inf && e.gj != 0; fun L(k: String) = if (!inf || lie) k else "z$k"
        val rri = if (inf && !lie) listOf("idle") else listOf("nerv", "nerv2"); if (e.again) p.known = true
        act.shut = { choice = "shut" }; act.let = lejo(1) { choice = "let" }
        val pyet: () -> Unit = { leshoje { if (near && !busy && asked < qs.size && choice == null) { busy = true; val n = asked++; U.ask.jo = true
            try { G.pye++; asks(e.id, qs[n].k, n == 0); talk(null, qs[n].q, gap = .1); if (choice != null) return@leshoje; if (qs[n].k == "who") p.known = true; talk(p, L(qs[n].k), clip = if (inf) null else pick(listOf("talk", "talk2", "plead"))); if (choice == null) { p.play(pick(rri), .5); if ((lie || F && qs[n].k == "bite") && ka("teuta") && !p.kapur) { p.kapur = true; tip("Teuta: po gënjen!") } } } catch (x: Ndal) { }
            busy = false; if (asked < qs.size && choice == null) { U.ask.t = qt(asked); U.ask.jo = false } else if (asked >= qs.size) U.ask.t = "S’ka më pyetje" } } }
        act.ask = pyet; U.ask.t = qt(0); U.ask.jo = true; U.let.jo = true; near = false; if (terr) { tr = TR.larg(p, e) { choice != null || cur !== p || r != run }; act.ask = tr.pyet }; btn("ask", "let", "shut")
        if (e.again) tip(emri(e.id) + " u kthye. E pate lënë jashtë.") else if (G.i == 1) tip("Drita gjen kafshime në trup. Sytë dhe fytyrën shikoji vetë.", 7.0)
        val fast = !inf && (e.id == "vrapuesja" || e.id == "linda" || R.r() < .2)
        leshoje { walk(p, rnd(-.08, .08), -.86, if (inf && G.i < 15) "hurt" else if (fast) "run" else "walk", if (inf) .9 else 1.0, .0); if (choice != null || cur !== p || r != run) return@leshoje; if (terr) { act.ask = pyet; U.ask.t = qt(0); U.ask.jo = true }; p.play(if (p.pant) "pant" else rri[0], .4); near = true; W.zoom = 1.0; W.tI = 22.0; D.nis(p); if (G.i == 0) tip("Mbaje shtypur mbi trup dhe kërko shenja me dritë.", 8.0)
            else if (ka("infermierja")) leshoje { sleep(1.5); if (choice == null && cur === p) tip("Sara: " + (if (p.nj != null) "shikoje mirë " + mkKu(e) + "." else if (inf) "trupin e ka të pastër. Shikoja fytyrën." else "trupin e ka të pastër."), 4.0) }
            U.let.jo = false; busy = true; if (tr?.tha != true) talk(p, L("hi"), clip = if (inf) null else "plead"); if (choice == null && r == run) p.play(if (p.pant) "pant" else rri[0], .5); busy = false; if (choice == null) U.ask.jo = false }
        var t = .0; var wn = false; val lim = (if (inf) rnd(40.0, 48.0) else 58.0) * ve().koha + (if (ka("valbona")) 14 else 0) + (if (ka("cima")) 8 else 0) + (if (terr) 7 else 0)
        val c = merr { dt -> t += dt; if (!wn && t > lim - 13) { wn = true; tip("Vendos! Drita po shuhet.") }; if (t > lim - 6 && t < lim) W.flick = .5; if (near && !busy && !inf && R.r() < dt * .12) S.vr("pa", 3, .35, k = true); if (G.i > 1 && !busy && R.r() < dt * .045) zo(null, listOf("gz", "gz", "rz", "sz"), .17); if (near && inf && !busy && R.r() < dt * .16) zo(p, "bz", .6); choice ?: if (t > lim) "late" else null }
        val slowShut = t > lim - 6; S.cut(e.id); S.cut("ti"); p.sp = null; near = false; btn(); D.ndal(); W.zoom = .0; W.flick = .03; val was = P.z > -1.6
        if (c == "let") {
            zbresin(r, p); if (!inf) { if (F) G.q = false; hyn(p, e, "fast"); doors(1.0); S.muffle(1.0); S.loop("lift", .6); return }
            G.q = false; p.halt = false; leshoje { talk(null, pick(listOf("in1", "in2")), gap = .0) }; val side = vendi(); p.setEnv(W.env0, .9); walk(p, side * .14, .1, "hurt", 1.0); zeVendin(p, side); p.look = V(.0, 1.6, 1.3); doors(1.0); S.muffle(1.0); inside(p, e); return }
        if (c == "shut") {
            if (!inf) { p.halt = true; p.face = mapOf("browUp" to 1.0, "wide" to .8, "frown" to .6, "stretch" to .5, "jaw" to .2); if (!was) leshoje { talk(null, pick(listOf("no1", "no2")), gap = .0) }; leshoje { talk(p, "no", clip = "plead", who = emri(e.id)) }; doors(1.0, 1.0); S.muffle(1.0); if (was) { p.halt = false; for (i in 0 until 3) { S.play(KN, 1.1, k = true); W.shake = .25; W.off[0] = .5; sleep(.42); W.off[0] = .0 } }
                if (F) { sleep(.5); zo(null, "gz", .9); p.root.visible = false; tip(emri(e.id) + " e fshihte kafshimin " + mkKu(e) + ". Mirë bëre.", 4.5); sleep(1.7); return }
                humb(e, if (e.again) "Prapë e le jashtë: " + emri(e.id) + "." else emri(e.id) + " ishte njeri. E humbe."); sleep(.3); S.vr("hu", 5, 1.1, k = true); zo(null, "rz", .75, .25); zo(null, "mz", .7, .8); p.root.visible = false; sleep(1.6); return }
            val sh = SIGN[e.sg!![0]]!!.fjalia; if (R.r() < .2 && G.i < 9) { doors(1.0); S.muffle(1.0); G.killed++; tip((if (e.again) emri(e.id) + " ishte kafshuar jashtë. " else "E kape! ") + sh); sleep(1.2); return }
            assault(p, 2.2, 2, sh, false, !slowShut); return }
        if (inf) { tip("MBYLLE DERËN!"); assault(p, 2.8, 2, SIGN[e.sg!![0]]!!.fjalia, true); return }
        W.hallT = .0; W.flick = .0; S.play("snap"); sleep(.5); sub(emri(e.id), "JO—", 1.0); S.vr("hu", 5, k = true); zo(null, "rz", .85); zo(null, "mz", .7, .4); p.root.visible = false; sleep(.6); G.q = false; if (!e.again && !F) G.lost++; tip("Vonove shumë. Errësira e mori: " + emri(e.id) + "." + (if (F) " E fshihte kafshimin " + mkKu(e) + "." else "")); W.hallT = 1.0; doors(1.0, .8); S.muffle(1.0); sleep(.8)
    }
    /** i infektuari kthehet në zombi para syve */
    private suspend fun turnZ(p: Actor, quick: Boolean) { if (p.dead) return; p.dead = true; p.sp = null; p.tilt = .0; p.halt = true; zo(p, "mz", .6); if (!quick) zo(p, "rz", 1.1); p.twitch = 3.0; p.fcS = 9.0; p.face = RAGE; p.jr = .15; p.play("z_angry", .2, 1.6); var t = .0; val d = if (quick) .35 else .8; W.flick = .4; W.shake = .4; until { dt -> t += dt; p.inf.uTurn.v = cl(t / d, .0, 1.0); t >= d }; p.halt = false }
    /** Lugati: vjen ngadalë nga larg sa flet, pastaj vrapon */
    private suspend fun lugatAttack(p: Actor) {
        val b = Z["z5"]!!; val P = p.root.position; var shut = false; P.set(.0, .0, -10.9); p.root.rotation.y = .0; p.root.visible = true; p.look = null; p.lookW = 1.0; p.face = mapOf("jaw" to .05, "browDown" to .6, "wide" to .3); p.play("z_idle", .0, .8); p.root.updateMatrixWorld(); W.flick = .03; W.hallT = 1.15; fun drita() { val D = W.pos.z - P.z; W.tI = cl(26 * (D / 2.6).pow(2.3), 24.0, 650.0); W.torch.angle = cl(1.45 / D, .15, .40) }; drita(); val r = run; S.gatit("z5"); chk(r); doors(.0)
        act.shut = { if (!shut) { shut = true; btn(); S.play("close", .6) } }; btn("shut"); tip("Lugati! Mbylle derën para se ta kryejë fjalën!")
        val l = S.say("z5", "hi", 1.5, true); chk(r); if (l != null) p.say(l); val d = l?.d ?: b.say; var t = .0; var sd = .0
        // merr hov: niset zvarrë dhe nxiton pa u ndalë, që shpejtësinë e plotë ta arrijë bash kur mbaron zëri
        until { dt -> t = max(t, l?.now?.invoke() ?: (t + dt)); val k = cl(t / d, .0, 1.0); val v = .3 + (b.v - .3) * k.pow(2.3); val g = p.gait(v); drita(); p.lean = .02 + .15 * k * k * (3 - 2 * k); P.z += v * dt; sd += v * dt; if (sd > g.S / 2) { sd = .0; step(p, v) }; if (shut) W.door = min(1.0, W.door + dt / .9); t >= d }
        btn(); S.loop("dread", .30, 1.0); W.flick = .3; assault(p, b.v, b.hits, b.n, !shut, shut, ::drita); W.torch.angle = .40; S.loop("dread", .0, 2.0)
    }
    private suspend fun attack(p: Actor, e: Kat) {
        if (e.id == "z5") return lugatAttack(p)
        val b = Z[e.id]!!; val P = p.root.position; var shut = false; P.set(if (b.low) .1 else rnd(-.3, .3), .0, if (b.low) -7.4 else -9.2); p.root.rotation.y = .0; p.root.visible = true; p.look = null; p.lookW = .8; p.play(b.idle ?: b.c, .0, if (b.low) 1.4 else 1.0); p.root.updateMatrixWorld(); S.loop("dread", .30, 1.0); zo(p, "gz", 1.2); doors(.0); act.shut = { shut = true }; btn("shut"); if (G.i < 8) tip("Zombi! MBYLLE DERËN!") else leshoje { talk(null, "z1") }
        val w = rnd(1.1, 2.4); var t = .0; var nz = rnd(.2, .6); until { dt -> t += dt; nz -= dt; if (nz < 0) { nz = rnd(.6, 1.3); zo(p, listOf("gz", "gz", "hz", "bz"), 1.1) }; t > w || shut }; btn(); assault(p, b.v, b.hits, b.n, !shut); S.loop("dread", .0, 2.0)
    }
    /** kush arrin i pari: dera apo zombi. clean: lojtari vendosi me kohë, zombi s'e kap derën */
    suspend fun assault(p: Actor, v: Double, hits: Int, why: String, wait: Boolean, clean: Boolean = false, cdo: (() -> Unit)? = null) {
        val z = Z[p.e!!.id]; val low = z?.low == true; val P = p.root.position; var shut = !wait; var snd = false; var jam = false; fun go() { if (!snd) { snd = true; if (W.door < .5) S.play("close", .8) } }; act.shut = { shut = true; go() }; if (wait) btn("shut") else go()
        if (p.inft && !p.dead) leshoje { turnZ(p, true) }; p.face = RAGE; p.fcS = 8.0; zo(p, "rz", 1.25); var nz = rnd(.55, .9); p.mv++; p.halt = false; val far = P.z < -1.4; if (p.gt != null) p.gait(v) else if (far) p.play(z?.c ?: "z_run", .25, z?.r ?: .55) else p.play("z_bang", .2, 1.5); val edge = if (low) -1.05 else -.60; var grace = if (wait && !far) 1.5 else .0; W.tI = 20.0; p.sd = .0
        until { dt -> grace -= dt; cdo?.invoke(); val hold = (clean || grace > 0) && W.door < .84; P.z = min(if (hold) edge - .3 else edge, P.z + (if (far) v else .9) * dt); P.x *= 1 - dt * 2; p.root.rotation.y *= 1 - dt * 5; nz -= dt; if (nz < 0) { nz = rnd(.5, .95); zo(p, listOf("hz", "hz", "rz", "bz"), 1.05) }; p.sd += v * dt; if (p.sd > .7 && far) { p.sd = .0; step(p, v) }; if (shut) W.door = min(1.0, W.door + dt / .9); if (P.z >= edge && W.door < .84) { jam = true; return@until true }; P.z >= edge && W.door >= 1 || W.door >= 1 && P.z > -1.5 }
        btn(); W.torch.angle = .40
        if (jam) { // e kap derën me duar
            if (W.door < .25) { kill(p, if (p.e!!.k != 'M') "$why hyri para se të mbyllej dera." else why, "hyri"); return }
            W.door = .7; dem(7.0); ndihmo(true); W.dentY(.9, if (low) .6 else .0); S.zo("dz", 1.1); zo(p, "hz", 1.0); W.shake = 1.0; buzz(90); P.z = edge + .1; p.play(if (low) "z_crawl" else "z_angry", .15, if (low) 1.0 else 1.4); W.zoom = .4; leshoje { talk(null, "h2") }; tip("E kapi derën! Shtype shpejt ose mbaje shtypur.")
            U.push = true; U.pushT = "SHTYJE DERËN!"; val sh = ve().shty * (1 + .15 * sa("shtyn")); var f = .4; held = false; act.push = { f += .11 * sh; W.shake = max(W.shake, .35); buzz(12); if (R.r() < .4) S.vr("sm", 4, .4) }; var t = .0; var gr = .0; val Ka = p.kapja ?: Kapja(p, W).also { p.kapja = it }; Ka.kap(if (low) .62 else 1.32)
            val ok = merr { dt -> t += dt; gr += dt; f += dt * ((if (held) .42 * sh else .0) - .12 - (1 - G.hp / 100) * .12 - G.i * .002 + ins.size * .03); W.door = .60 + .36 * cl(f, .0, 1.0) + sin(t * 30) * .006; U.rf = cl(f, .0, 1.0); if (gr > 1) { gr = .0; zo(p, listOf("rz", "hz", "hz", "gz", "bz"), .95); if (R.r() < .6) zo(p, "sz", .8, rnd(.0, .5)); if (R.r() < .5) zo(p, "hz", .7, rnd(.35, .6)); if (dem(1.2)) return@merr "no" }; if (f >= 1) "ok" else if (f <= 0) "no" else null }; act.push = null
            U.push = false; W.zoom = .0; Ka.lesho(if (ok == "no") .25 else .04); if (ok == "no") { ndihmo(false, true); if (G.hp < 35) { breach(p, why); return }; kill(p, if (p.e!!.k != 'M') "$why e hapi derën me duar." else why, "hyri"); return }; W.door = 1.0; S.zo("dz", .9); hud() }
        W.door = 1.0; W.tI = 11.0; S.muffle(.75); P.z = if (low) -1.12 else -.88; P.x = .0; p.lean = .0; p.play(if (low) "z_crawl" else "z_bang", .2, if (low) 1.6 else 1.5); siege(p, z, hits, why)
    }
    /** dëmi i derës; njerëzit brenda e mbajnë me ty, prandaj me ta dera dëmtohet më pak. Kthen true kur dera thyhet */
    fun dem(n: Double): Boolean { G.hp = max(.0, G.hp - n * (1 + G.i * .02) * doubleArrayOf(1.3, .85, .52)[min(2, ins.size)] * ve().dem * .86.pow(sa("forca"))); if (G.hp < 1) { G.hp = .0; if (ka("plaka") && !G.lutur) { G.lutur = true; G.hp = 14.0; tip("Nana Hyrë u lut. Dera mbajti edhe një herë.", 4.0) } }; hud(); return G.hp == .0 }
    /** ata brenda afrohen te dera dhe e mbajnë me duar e me trup; pastaj kthehen në vend. frika: dera u hap, zmbrapsen */
    private fun ndihmo(on: Boolean, frika: Boolean = false) { var v = rnd(.0, .06); for (q in ins) { if (q.shtyn == on) continue; val s = if (q.root.position.x > 0) 1.0 else -1.0; val M = q.mbaj ?: Mbajtja(q, W).also { q.mbaj = it }; val E = hapi(q); q.shtyn = on; q.play("idle", .3)
            if (on) { q.face = mapOf("browDown" to .6, "squint" to .4, "stretch" to .4); E.mbaj(s, { if (q.shtyn) M.ngjit(s) }, v, ins.firstOrNull { it !== q }); v += rnd(.08, .16) } else { q.face = if (frika) mapOf("browUp" to 1.0, "wide" to .9, "frown" to .4, "stretch" to .5, "jaw" to .3) else CALM; M.lesho(if (frika) .3 else .5); E.kthehu(s, frika, if (frika) .0 else v + rnd(.08, .16)); v += rnd(.12, .25) } }
        if (on && ins.isNotEmpty() && !G.nd) { G.nd = true; tip(ins.joinToString(" dhe ") { emri(it.e!!.id) } + (if (ins.size > 1) " po e mbajnë" else " po e mban") + " derën me ty.") } }
    /** dera u mbyll me kohë: mban vetë, lojtari s'ka çka shtyn */
    suspend fun siege(p: Actor, b: Zo?, hits: Int, why: String) {
        val low = b?.low == true; val P1 = p.root.position; val me_ = ins.isNotEmpty(); W.redT = .35; ndihmo(true); S.loop("dread", .32, .6); if (me_) sleep(.5); val pd = p.e!!.id == "z7"
        for (i in 0 until hits) {
            sleep(if (me_) rnd(.75, 1.15) else rnd(.45, .85)); zo(p, listOf("hz", "hz", "rz", "gz"), 1.3); if (R.r() < .55) zo(p, "sz", 1.2, rnd(.2, .4)); if (R.r() < .4) zo(p, "bz", 1.1, rnd(.3, .5))
            val thye = dem(b?.d ?: 3.5); for (q in ins) q.godit = true; W.dentY(.4, if (low) rnd(.35, .9) else .0); W.off = doubleArrayOf(.4, .4); W.shake = .6; S.zo("dz", .9, rnd(.88, 1.1)); buzz(30); leshoje { sleep(.11); W.off = doubleArrayOf(.0, .0) }; if (thye) { ndihmo(false, true); p.kapja?.lesho(); breach(p, why); return }
            // e çara: nga ajo hyn vetëm dora që e zë vendi
            if (cara() >= .025) { if (!low) P1.z = -.66; (p.kapja ?: Kapja(p, W).also { p.kapja = it }).fut(if (low) rnd(.5, .75) else rnd(1.12, 1.42)) }; hud(); if (i == 0 && G.hp < 50) leshoje { talk(null, "h1") } }
        // e mbajnë derisa lifti të niset dhe zombi të mbetet lart
        sleep(if (me_) .95 else .3); p.kapja?.lesho(); sleep(if (W.gap >= .025) .42 else .1); TR.kthe(); W.redT = .0; W.ride = true; W.tI = 15.0; S.muffle(1.0); S.loop("lift", .6); S.loop("dread", .0, 2.0); sub(null, "Dera mbajti. Lifti po zbret.", 2.0); G.killed++; if (p.inft) tip((if (p.e!!.again) emri(p.e!!.id) + " ishte kafshuar jashtë. " else "Shenja: ") + why); zo(p, listOf("gz", "rz"), 1.3); if (R.r() < .6) zo(p, listOf("sz", "dz", "hz"), .8, rnd(.5, .9))
        var t = .0; until { dt -> t += dt; if (W.ud == 1) P1.y = W.kor.position.y; t > 1 && W.ud != 1 || t > 4.5 }; p.root.visible = false; if (me_) sleep(.35); ndihmo(false)
    }
    suspend fun breach(p: Actor, why: String) { leshoje { talk(null, "b1") }; zo(p, "rz", 1.2); sleep(.45); G.hp = .0; hud(); S.play("break", 1.2); S.zo("dz", 1.0); S.play("boom", 1.0); W.powerT = .05; W.redT = 1.0; W.broken = true; W.flyT = .0; W.shake = 2.2; buzz(200, 60, 200); W.zoom = .0; p.reach.fill(.0); sleep(.55); kill(p, if (p.e!!.k != 'M') "$why hyri brenda." else why, "dera") }
    private suspend fun inside(p: Actor, e: Kat) { S.loop("lift", .6); W.ride = true; sleep(1.5); W.yaw = if (p.root.position.x > 0) -.40 else .40; sleep(.6); if (p.inft) leshoje { talk(p, "zbite") }; sleep(1.6); S.play("snap"); W.powerT = .0; W.torchOn = false; W.ride = false; S.loop("lift", .0, .3); S.loop("buzz", .0, .1); W.yaw = .0; sleep(1.1); S.play("hb", 1.0); zo(p, "bz", 1.2, k = false); sleep(.95); S.play("hb", 1.1); zo(p, "gz", .7, k = false); sleep(.8); p.dead = true; p.inf.uTurn.v = 1.0; p.root.position.set(.0, .0, .15); p.root.rotation.y = .0; kill(p, SIGN[e.sg!![0]]!!.fjalia, "brenda") }
    suspend fun kill(p: Actor, why: String, kod0: String) {
        val kod = if (p.e?.id == "z7") "jehona" else if (W.terr && kod0 == "hyri") "terri" else kod0; btn(); U.push = false; U.tipPo = false; U.titraPo = false; W.hurt = .0; W.zoom = .0; W.torchOn = true; W.powerT = .3; W.redT = .8; W.yaw = .0; W.ride = false; W.tI = 7.5; W.flick = .0; W.tx = .0; W.ty = .0; W.aim.set(.0, .0); p.root.visible = true; p.halt = true; p.mv++; p.look = null; p.lookW = 1.0; p.lookS = 14.0; p.tilt = .12; p.dead = true; if (p.inft) p.inf.uTurn.v = 1.0; p.fcS = 16.0; p.face = RAGE + ("jaw" to 1.0); p.twitch = .0; p.play("z_run", .12, 1.1); p.setEnv(null, 1.0)
        if (W.door > .35 && !W.broken) W.door = .35; val P = p.root.position; val cz = W.pos.z; val z0 = max(P.z, cz - 2.32); val hp = V(.0, .0, .0); val hq = V(.0, .0, .0); var t = .0; P.x = W.pos.x; p.root.rotation.y = .0; zo(p, "kz", 1.2, k = false); zo(p, "rz", .6, .45, false); S.play("boom", .9); buzz(300, 80, 300); W.shake = 1.4; val low = Z[p.e!!.id]?.low == true
        until { dt -> t += dt; val k = cl(t / .36, .0, 1.0); P.z = z0 + (cz - .5 - z0) * k * k; W.pos.y += (1.63 - W.pos.y) * min(1.0, dt * 9); W.shake = max(W.shake, 1.25); p.B("Head").getWorldPosition(hp); val c = W.c.position; p.reach[0] = k; p.reach[1] = k; p.rt[0].set(c.x + .20, c.y - .20, c.z - .16); p.rt[1].set(c.x - .20, c.y - .24, c.z - .12); if (low) P.y = .0; W.pitch = atan2(hp.y + .07 - c.y, max(.3, c.z - hp.z)) * k; hq.copy(hp); hq.y += .13; hq.z += .1; W.c.worldToLocal(hq); val d = max(.25, -hq.z - .02); val u = 1 - exp(-dt * 11); W.tx += (cl(.16 + (hq.x - .16) / d, -.7, .7) - W.tx) * u; W.ty += (cl(-.13 + (hq.y + .16) / d, -.7, .7) - W.ty) * u; if (t > .5 && R.r() < dt * 7) zo(p, "mz", .9, k = false); t > 1.45 }
        S.hush(); val r = ++run; G.on = false; U.hud = false; U.err = true; val vr = p.e; Koha.setTimeout(900.0) { if (r == run) { if (G.test != null) leshoje { menu() } else { clearAll(); W.door = .0; over(false, why, kod, vr) } } }
    }

    // ---------- fundi: në katin zero dalin krejt ata që u shpëtuan: së pari dy që janë pranë lojtarit, pastaj një nga një ata që kishin kaluar prapa tij; në fund del edhe ai
    private suspend fun finish() {
        val r = run; val A = ins.takeLast(2); val N = LinkedHashSet(A.map { it.e!!.id } + G.saved.reversed()).toList(); val n = N.size; val NS = G.shk.filter { it.ok && it.id !in N }.map { it.id }; val NK = N + NS; val L = arrayOfNulls<Actor>(NK.size); val FU = FN.fitorja(); val iS = NK.indexOf("strategi"); val me2 = iS >= 0 && meFemije(); val nk = NK.size + (if (me2 && FU.k != "infekt") 2 else 0) /* me Strategin dalin edhe dy fëmijët e vet; kur dikush në grup ndryshon, ata kanë shkuar para */; var q: Premtim<*> = Premtim.gati(Unit); var fz = 1; W.ride = true; S.loop("lift", .6); S.muffle(1.0); cara(); W.tI = 15.0
        W.theme("banesa"); chk(r); if (me == null) me = make("ti", Op(), r); val me = me!!
        // figurat ngarkohen njëra pas tjetrës derisa të tjerët dalin; kush nuk arrin me ardhë nuk e ndal fundin
        fun <T> radhe(f: suspend () -> T): Premtim<T> { val para = q; val p = nis { val b = Premtim<Unit>(); para.nefund { b.ok(Unit) }; b.await(); f() }; p.kap(); q = p; return p }
        val F = arrayOfNulls<Premtim<Actor?>>(NK.size); fun mer(i: Int) { F[i] = radhe { try { human(hyrja(NK[i]), r, true).also { L[i] = it } } catch (x: Throwable) { chk(r); Koha.gabim(x); null } } }; val K = NK.indices.toList()
        fun merTh() = radhe { try { merrFemijet(r, true) } catch (x: Throwable) { chk(r); Koha.gabim(x); emptyList() } }
        var TH: Premtim<List<Actor>>? = if (me2 && iS < 2) merTh() else null; for (i in K.drop(2).take(4) + K.take(2) + K.drop(6)) { mer(i); if (me2 && i == iS && TH == null) TH = merTh() }
        val PJ_ = (if (FU.k == "pas") FU.J.take(if (lugati.njeri.Q.low) 2 else 3) else emptyList()).map { id -> radhe { try { human(kat('M', id) { sg = listOf("sy", "vena") }, r) } catch (x: Throwable) { chk(r); Koha.gabim(x); null } } }
        var sa = 12.0; suspend fun prit(p: Premtim<*>): Boolean { val t = W.t; val k = Premtim.gara(p, pritja(max(.1, sa))).await(); sa -= W.t - t; chk(r); return k == 0 } // krejt pritjet bashkë: më së shumti 12 sekonda
        sleep(1.2); until { W.ud != 1 }; G.floor = 0; W.show(0, true); hud(); W.llambat(1.25, "#ffe2b0", "#ffd79a"); W.hallT = 1.6; W.dalja(true); until { W.mberrij() }; sleep(.35); W.ride = false; W.tI = 30.0; W.show(0); S.loop("lift", .0); S.play("ding"); S.loop("dawn", .5, 2.0); S.loop("room", .0, 2.0); S.loop("boil", .0, 1.0); sleep(.6); S.muffle(.0); if (n > 0) talk(null, "end1", gap = .0); doors(.0, 1.6); W.dawnT = .0
        fun hije(p: Actor, v: Boolean) { for ((k, x) in p.mesh) if (k != "opacity2") x.castShadow = v }; val larg = V(.0, 1.5, -14.0)
        suspend fun del(p: Actor, i: Int) { val P = p.root.position; if (i >= A.size) { P.set(if (i % 2 == 1) .5 else -.5, .0, KZ + .42); p.root.rotation.y = PI; p.root.visible = true; p.setEnv(W.env0, .9); dalin.add(p) }; val s = if (P.x > 0) 1 else -1; p.look = larg; p.lookW = .7; p.face = mapOf("smile" to .5, "browUp" to .2)
            val v = if (p.fe) 1.3 else 1.0; walk(p, s * .27, .12, "fast", v); if (fz > 1) return; p.setEnv(null, 1.0); val w = nis { walk(p, s * rnd(.2, .42), -13.4, "fast", v) }; leshoje { until { P.z < -3.4 || fz > 1 }; if (fz < 2) hije(p, false) }; w.await(); if (fz < 2) { p.root.visible = false; val f = L.getOrNull(i); if (p !== f && f != null) { ins = ins - p; p.dispose() } } } // dy të parët kanë figurën e plotë: kur zhduken në dritë, i zë vendin figura e lehtë
        for (i in 0 until n) { val p = A.getOrNull(i) ?: (if (prit(F[i]!!)) F[i]!!.vlera else null) ?: continue; leshoje { del(p, i) }; tip(emriF(N[i]) + " doli. " + (i + 1) + " nga " + n, 2.4); if (me2 && i == iS && prit(TH!!)) TH.vlera!!.forEachIndexed { j, k -> sleep(.45); leshoje { del(k, 100 + j) } }; sleep(1.15) }
        // i fundit del lojtari: ecën kah drita
        var v = .0; var h = .0; var k = 0; until { dt -> v = min(1.5, v + dt * 1.5); W.pos.z -= v * dt; h += v * dt; W.pos.y = 1.63 - .024 * abs(sin(h / .72 * PI)); if (h / .72 > k + 1) { k++; S.vr("st", 6, .34, rnd(.92, 1.08), k = true) }; W.dawnT = cl((-2.4 - W.pos.z) / 3.1, .0, 1.0); W.dawnT >= 1 }; if (NS.isNotEmpty()) tip(lidh(NS.map { emriF(it) }) + (if (NS.size > 1) " arritën" else " arriti") + " nga shkallët.", 4.0); prit(Premtim.krejt(F.map { it!! })); fz = 2; val PJ = if (prit(Premtim.krejt(PJ_))) PJ_.mapNotNull { it.vlera } else emptyList(); sleep(.15)
        // te dera e jashtme, krejt bashkë në dritën e mëngjesit
        val B = NK.indices.mapNotNull { L[it] ?: A.getOrNull(it) }.filter { !it.gone }; val z0 = -8.75; val ST = B.firstOrNull { it.e!!.id == "strategi" }; val TF = if (ST != null && nk > NK.size && prit(TH!!)) TH.vlera!! else emptyList(); if (TF.isEmpty()) TH?.pastaj { for (k in it) if (!k.gone) k.dispose() }?.kap(); for (p in A) if (p !in B) p.dispose(); ins = emptyList(); U.hud = false; U.tipPo = false
        // në ekran të shtrirë grupi rri djathtas, që teksti i fundit të mos i mbulojë fytyrat
        val pf = { val a = W.iw / W.ih; val y = a < 1; val gj = a > 2; W.pos.set(.0, 2.3, z0 - (if (y) (if (nk < 3) 2.3 else if (nk < 5) 2.55 else 3.2) else if (nk < 5) 2.0 else if (gj) 2.6 else 3.0)); W.yaw = PI + (if (y) .0 else cl(atan(.355 * a) - (if (nk < 5) .25 else if (gj) .375 else .33), .0, .3)); W.yawS = W.yaw; W.pitch = -.36; W.pitS = -.36; W.zoom = if (y) .0 else .5; W.zs = W.zoom; W.tI = if (y) 46.0 else 40.0 }; pamF = pf; pf(); W.dy = -.2; W.torchOn = true; W.torch.angle = .72; W.torch.color.set("#ffdcb0"); W.calm = true; W.flick = .0; W.powerT = .8; W.door = .0; W.gap = .0
        fun vet(p: Actor) = p.root.traverse { it.layers = 4 }
        fun lart(p: Actor): Double { p.root.visible = true; p.root.position.set(.0, .0, -30.0); p.play("idle", .0); p.update(.016, W.c.position); return p.B("Head").getWorldPosition(V(.0, .0, .0)).y }
        fun para(p: Actor, x: Double, z: Double, s: Double, d: Double = 1.5, v: Double = 1.05, ec0: String = "walk") { val ec = if (!p.fe) ec0 else if (ec0 == "walk") "fast" else "run"; val a = atan2(-x, W.pos.z - z) + s; p.mv++; p.halt = false; p.look = null; p.lookW = .9; p.setEnv(null, 1.15); p.root.position.set(x, .0, z + d); p.root.rotation.y = a; val c = p.clip(ec)!!; val w = c.v * (p.leg * 100 / c.leg); p.play("idle", .0); leshoje { walk(p, x, z, ec, v / w, a, v); p.play("idle", .45) } }
        // fëmijët para, babai menjëherë pas tyre; të tjerët sipas gjatësisë
        val RF = B.map { lart(it) to it }.sortedBy { it.first }.map { it.second }.toMutableList(); val tS = rnd(.4, 1.0); if (TF.isNotEmpty()) { for (k in TF) lart(k); RF.remove(ST!!); RF.addAll(0, TF + ST) }
        fun vone(p: Actor) = (if (p.fe) "strategi" else p.e!!.id) in NS
        RF.forEachIndexed { i, p -> val g = if (nk < 3) 1.24 else 1.0; val (x, z) = VF[i]; dalin.add(p); p.qete = i % 3 > 0; hije(p, i < 6); vet(p); p.face = mapOf("smile" to rnd(1.0, 1.35), "squint" to rnd(.15, .35), "browUp" to rnd(.05, .25)); if (vone(p)) { p.root.visible = false; /* ata nga shkallët arrijnë pak më vonë, me vrap */ leshoje { sleep(if (TF.isNotEmpty() && (p === ST || p.fe)) tS else rnd(.4, 1.5)); p.root.visible = true; para(p, x * g, z0 + z, rnd(-.1, .1), 3.3, 1.95, "fast") } } else para(p, x * g, z0 + z, rnd(-.1, .1)) }
        show(me); vet(me); me.face = mapOf("smile" to .3); para(me, .0, z0, .0); var t = .0; vet { dt -> t += dt; W.dawnT = cl(1 - t / 1.5, .0, 1.0); t > 1.6 }; sleep(2.3); me.face = mapOf("smile" to 1.2, "squint" to .25, "browUp" to .1); FN.skena(FU, r, me, B + TF, PJ, W.yaw - PI); G.on = false; if (G.dita == null) Gj.ruaj(null); over(true, FU.why, FU.k)
    }
    private fun show(p: Actor) { p.root.visible = true; p.root.traverse { it.layers = 1 } }
    fun over(win: Boolean, why: String, kod: String, vr: Kat? = null) { val A = G.shk.filter { it.ok }.map { it.id }; val J = G.shk.filter { !it.ok }.map { it.id }; val KF = if (win) G.saved.filter { G.inf[it] != null } else emptyList(); val SV = G.saved - KF.toSet(); val n = SV.size + A.size; val b = best; if (win && (b == null || n > b.first || !b.second)) { best = max(n, b?.first ?: 0) to true; shkruaj("zbritja2", mapOf("n" to best!!.first, "w" to true)) }
        val fk = if (FUND[kod] != null) kod else if (win) "mire" else "hyri"; U.et = FUND[fk]!!.first; U.ew = if (win) why else "Kati ${G.floor}. $why"; U.es = if (win) n else G.saved.size; U.esl = if (win) "të shpëtuar" else "në lift"; U.el = G.lost; U.ek = G.killed
        U.emrat = ((if (win) listOf("Dolën me lift" to SV, "Arritën nga shkallët" to A, "Nuk arritën nga shkallët" to J, "Dolën të kafshuar" to KF) else listOf("Në lift ishin" to G.saved)) + ("Të kafshuar që i nxore" to G.nxj)).filter { it.second.isNotEmpty() }.map { (t, L) -> t + ": " + L.joinToString(", ") { if (win) emriF(it) else emri(it) } + "." }; val ck = G.cp?.let { Gj.kati(it) } ?: 0; U.prape = if (win || ck == 0 || ve().pa || G.dita != null) null else "Vazhdo nga kati " + (N0 - ck); FN.mbaro(win, fk, n, A.size); U.fundi = true; U.err = false; U.fitoi = win
        if (!win) { S.loop("room", .14); W.powerT = .1; W.hallT = .5; W.flick = .22; W.torchOn = false; val r = run; val q = vr ?: kat('B', "z3"); val B = Z[q.id] != null /* mbi lojtarin rri ai që e zuri */; leshoje { val p = if (B) beast(kat('B', q.id), r) else human(kat('M', q.id) { sg = listOf("sy", "vena") }, r); if (r != run) { p.dispose(); return@leshoje }; cur = p; p.dead = true; p.halt = true; if (!B) p.inf.uTurn.v = 1.0; if (q.id != "z7") p.face = DEADF; val f = FN.rrezik(p, fk); pamF = f; f() } } }

    // ---------- ekrani i parë: ai në lift
    private var mk = 0
    suspend fun menu() { val r = ++run; mk = 0; G.on = false; S.hush(); clearAll(); gjalle(false); P.zgjuar(false); U.hud = false; U.fundi = false; U.menu = true; U.rekord = best?.let { "Rekordi yt: ${it.first} nga $NP të shpëtuar." } ?: ""; W.show(N0); W.door = .0; menuPam(); W.torchOn = false; W.hallT = .55; W.flick = .10; W.ex = 1.6; W.pl[2].position.set(.35, 2.0, -.35)
        W.theme("banesa"); if (me == null) me = make("ti", Op(), r); chk(r); val m = me!!; show(m); m.setEnv(W.env0, 1.1); m.root.position.set(.0, .0, .36); m.root.rotation.y = PI; m.look = null; m.lookW = .9; m.face = mapOf("frown" to .08, "browDown" to .12); m.play("idle", .0)
        val c = Gj.ruajtur(); vsh(); U.vazhdo = c?.let { "Kati " + (N0 - Gj.kati(it)) }; U.niseT = if (c != null) "Fillo nga e para" else "Nise liftin"; U.nise = "Kati $N0"; U.ngarkon = null; FN.meny(); U.err = false }
    private fun menuPam() { val L = W.iw > W.ih * 1.15; W.pos.set(if (L) .42 else .0, 1.5, if (L) -1.75 else -1.62); W.yaw = PI; W.yawS = PI; W.pitch = if (L) -.03 else -.23; W.pitS = W.pitch }
    /** vështirësia: zgjidhet në meny dhe vlen për lojën e re */
    fun vsh(v: String? = null) { val x = veshtirsia(v); U.vesht = x; U.veshtN = VE[x]!!.n }

    // ---------- cikli
    private var slow = .0; private var fc = 0; /** sa ngarkime janë në punë */ @JvmField var ng = 0; private var ngr = 0; private val hv = V(.0, .0, .0)
    /** pauza: ndalet loja dhe zëri; hapet vetë kur del nga loja (thirrje, mesazh) */
    fun ngri(v: Boolean) { ndal = v; held = false; P.zgjuar(!v && G.on); S.prit(v) }
    fun pauz(v: Boolean) { if (v == ndal || v && (!G.on || !U.hud)) return; if (v) { U.pauzaT = if (G.dita != null) "Loja e ditës nuk ruhet. Nëse del, fillon prej fillimit." else if (ve().pa) "Kjo lojë nuk ruhet." else "Loja ruhet çdo 4 kate."; U.hap(Dg.PAUZA); U.kurMbyllet = { pauz(false) } } else if (U.dg == Dg.PAUZA) { U.kurMbyllet = null; U.mbyll() }; ngri(v) }
    fun frame(dt: Double) { if (ndal) return; if (U.titraT > 0) { U.titraT -= dt; if (U.titraT <= 0) U.titraPo = false }; if (U.tipT > 0) { U.tipT -= dt; if (U.tipT <= 0) U.tipPo = false }; for (f in movers.toTypedArray()) f.hap(dt); W.mbuluar = U.menu && ++mk > 45; if (W.mbuluar) return; val c = W.c.position; val mu = if (W.door > .975 && !W.broken) -.095 - W.gap * .36 else Double.NaN
        cur?.let { if (it.root.visible) jashte(it, dt, c, mu) }; for (p in shok) if (p.root.visible) jashte(p, dt, c, mu); for (p in ins) if (p.root.visible) p.update(dt, p.look ?: c); for (p in dalin.toTypedArray()) if (!p.gone) p.update(dt, c); me?.let { if (it.root.visible) it.update(dt, c) }
        val q = cur; if (q != null && q.root.visible && W.torchOn) { q.B("Head").getWorldPosition(hv); val d = hv.distanceTo(c); W.tD = if (d < 1.7) 1.0 else d; W.ty += ((if (d < 3.4) cl(atan2(hv.y - .07 - c.y, c.z - hv.z), -.5, .3) else .0) - W.ty) * min(1.0, dt * 4) } else { W.tD = 1.0; W.ty *= 1 - min(1.0, dt * 4) }
        D.hap(dt); TR.hap(dt); FN.tik(dt); W.frame(dt) }
    private fun jashte(p: Actor, dt: Double, c: Vector3, mu: Double) { p.muri = if (p.root.position.z < 0) mu else Double.NaN; p.update(dt, c) }
    /** kur telefoni nuk i mban 60 kuadro, pamja bëhet pak më e trashë; kur ka kohë të lirë, kthehet. [punë]: sa zgjati kuadri vërtet */
    fun shpejtesia(dt: Double) { if (ndal || W.mbuluar || ng > 0) return; if (++fc > 50) { slow = slow * .95 + dt * .05; if (slow < .019 && fc > 1500 && W.pr < W.pr0 && ngr < 2) { ngr++; W.pr = min(W.pr0, W.pr / .84); W.size(); fc = 0 } else if (slow > .036 && fc > 140 && W.pr > .75) { W.pr = max(.72, W.pr * .84); W.size(); fc = 0; slow = .0; if (W.pr < .95 && W.torch.mapSize > 512) W.torch.mapSize = 512 } } }

    // ---------- prekja dhe butonat
    fun aim(x: Double, y: Double) { W.aim.set(x / W.iw * 2 - 1, 1 - (y - (if (D.shtypur) 64 else 0)) / W.ih * 2) } /* gjatë kontrollit drita bie pak mbi gisht, që gishti të mos e mbulojë */
    fun prek(x: Double, y: Double) { if (D.p != null) D.shtyp(true); KR.prek(x, y); aim(x, y) }
    fun lesho() { held = false; D.shtyp(false) }
    fun shtyj() { held = true; act.push?.invoke() }
    /** madhësia e ekranit u ndërrua */
    fun masa(iw: Double, ih: Double, dpr: Double) { W.iw = iw; W.ih = ih; W.dpr = dpr; W.size(); if (U.menu) menuPam(); pamF?.invoke() }
    fun begin(at: Boolean = false, dt: String? = null, test: String? = null) { S.init().kap { Koha.gabim(it) }; leshoje { start(at, test, dt) } }
    fun vazhdo() { val c = Gj.ruajtur(); if (c != null) { G = Gj(); G.cp = c }; begin(c != null) }
    fun dil() { val m = G.on; G.on = false; if (U.dg == Dg.PAUZA) { U.kurMbyllet = null; U.mbyll() }; ngri(false); if (m) { S.hush(); leshoje { menu() } } }
    fun zeri() { val on = S.mute(); shkruaj("lugatiZe", if (on) null else "jo"); U.zeri = on }
    fun lifti() = leshoje { val L = G.saved; val q = hapFleten(if (L.isNotEmpty()) "Në lift, ${L.size} nga ${vend()}" else "Lifti është i zbrazët", if (L.isNotEmpty()) "Zgjidhe dikë për ta nxjerrë ose shëruar." else "Këtu shfaqen ata që i lë brenda. Secili di të bëjë diçka.", if (L.isEmpty()) emptyList() else listOf(BtF("nxirr", true, { it.size == 1 }) { z -> if (z.isNotEmpty() && z[0] in G.nx) "Le të rrijë" else "Nxirre në katin tjetër" }) + (if (G.kuti > 0) listOf(BtF("ndihma", false, { z -> z.size == 1 && z[0] !in G.sher }) { "Ndihma e parë (${G.kuti})" }) else emptyList())) ?: return@leshoje
        val id = q.second[0]; if (q.first == "ndihma") { G.ndih = id; tip("Ndihma e parë për " + emri(id) + " sapo të niset lifti.", 4.0) } else if (id in G.nx) { G.nx = G.nx - id; tip(emri(id) + " rri në lift.", 3.0) } else { G.nx = G.nx + id; tip(emri(id) + " zbret në katin tjetër.", 3.5) } }
    /** shënohet sa luhet: nëse telefoni e mbyll aplikacionin në mes të lojës, tri ditët tjera pamja është më e lehtë */
    fun gjalle(v: Boolean) = P.ruaj("lugatiP", if (v) "1" else null)
    suspend fun nise() { if (lexo("lugatiZe") == "jo") { S.on = false; S.m?.zeri(false, true); U.zeri = false }; W.pr0 = W.pr; Premtim.krejt(listOf(AN.load(), nis { W.load() })).await(); menu() }
    companion object { private val KN = listOf("kn1", "kn2", "kn3") }
}
