// Si u krye loja: fundi, shenjat që fitohen dhe loja e ditës me rezultatin për shokët
package lugati.loja

import lugati.*
import lugati.m3.*
import lugati.njeri.*
import lugati.ui.*
import kotlin.math.*

const val FAQJA = "https://lugati26.github.io/Lugarepo/"
private fun disa(L: List<String>) = if (L.size < 4) lidh(L) else L.take(3).joinToString(", ") + " dhe ${L.size - 3}" + (if (L.size > 4) " të tjerë" else " tjetër")
fun siShkoi(q: Dite) = if (q.w) "${q.n} nga $NP të shpëtuar, dera ${q.hp}%" else "U ndale në katin ${q.k}"
/** kush doli, kush mbeti jashtë dhe a gënjeu dikush */
class Fitorja(@JvmField val k: String, @JvmField val why: String, @JvmField val n: Int, @JvmField val inf: List<String>, @JvmField val A: List<String>, @JvmField val J: List<String>, @JvmField val fal: List<String>)

class Perfundimi(private val L: Loja) {
    private val W = L.W; private val S = L.S; private val U = L.U; private val R = ArrayList<String>(); private var td = .0
    // ---------- shenjat
    private fun shto(k: String): Boolean { if (!fito(k)) return false; L.G.fit = L.G.fit + k; return true }
    /** shenja e re gjatë lojës: shfaqet sapo lifti të niset, që të mos e pengojë vendimin */
    fun arrit(k: String) { if (L.G.test == null && shto(k)) R.add(k) }
    fun tik(dt: Double) { if (td > 0) { td -= dt; if (td <= 0) U.shenjaPo = false } else if (R.isNotEmpty() && W.ride && U.hud && !U.akte && U.zgj == null && U.krt == null) { U.shenja = SHENJA[R.removeAt(0)]!!.first; U.shenjaPo = true; td = 4.0; S.play("ding", .3, 1.5) } }
    fun pastro() { R.clear(); td = .0; U.shenjaPo = false; U.vetemTitra = false }
    fun meny() { val q = dita(); U.ditaT = if (q != null) (if (q.w) "${q.n} nga $NP" else "Kati ${q.k}") else data(sot(), true) }
    // ---------- cili fund
    fun fitorja(): Fitorja { val G = L.G; val inf = G.saved.filter { G.inf[it] != null }; val A = G.shk.filter { it.ok }.map { it.id }; val dol = G.saved.filter { G.inf[it] == null } + A; val n = dol.size; val J = LinkedHashSet(G.jashte.map { it.id }).filter { H[it] != null && it !in dol && it !in inf }; val fal = G.fal.filter { it in dol }; val mb = NP - n
        val k = if (inf.isNotEmpty()) "infekt" else if (n >= NP) "krejt" else if (n == 0) "vetem" else if (J.size >= 5) "pas" else if (A.size >= 5) "shkallet" else if (fal.isNotEmpty()) "falje" else if (n > 7) "mire" else "humbje"
        val why = when (k) { "infekt" -> lidh(inf.map { emri(it) }) + (if (inf.size > 1) " e fshihnin kafshimin." else " e fshihte kafshimin."); "krejt" -> "Asnjë njeri nuk mbeti lart."; "vetem" -> "Dielli po lind, po askush nuk doli me ty."; "pas" -> disa(J.map { emri(it) }) + " trokitën kot. Tash po vijnë pas jush."; "shkallet" -> disa(A.map { emri(it) }) + " zbritën vetë dhe arritën te dalja."; "falje" -> emri(fal[0]) + " gënjeu për kafshimin. E shërove dhe doli gjallë."; else -> "Dielli po lind. " + (if (mb == 1) "Një njeri nuk doli." else "$mb njerëz nuk dolën.") }
        return Fitorja(k, why, n, inf, A, J, fal) }
    /** skena te dera e jashtme. [grup]: ata që dolën; [PJ]: ata që mbetën jashtë; [mes]: sa larg nga mesi rri pamja */
    suspend fun skena(F: Fitorja, r: Int, me: Actor, grup: List<Actor>, PJ: List<Actor>, mes: Double) { val C = W.pos; fun fig(id: String) = grup.firstOrNull { it.e?.id == id }
    val nd = Vector3(); U.vetemTitra = true; U.hud = true
        // kamera afrohet te fytyra e dikujt
        fun afro(p: Actor, zm: Double) { p.B("Head").getWorldPosition(nd); val dx = nd.x - C.x; val dz = nd.z - C.z; var y = atan2(-dx, -dz); if (y < 0) y += PI * 2; W.yaw = y + mes * (1 - .36 * zm); W.pitch = atan2(nd.y + .02 - C.y, hypot(dx, dz)); W.zoom = zm }
        // dhe hyn m metra më afër, që të shihet mirë çka po ndodh
        fun ofro(p: Actor, m: Double, s: Double) { val a = C.clone(); val d = p.B("Head").getWorldPosition(Vector3()).sub(C); d.y = .0; d.normalize().multiplyScalar(m); d.y = (1.95 - a.y) * .75; var t = .0; L.vet(r) { dt -> t += dt; val k = cl(t / s, .0, 1.0); C.copy(a).addScaledVector(d, k * k * (3 - 2 * k)); afro(p, 1.0); k >= 1 } }
        suspend fun thuaj(k: String, o: Double) { val l = S.say("ti", k, 1.2, true); L.chk(r); if (l != null) { me.say(l); L.sub("Ti", l.t, l.d + .9); L.sleep(l.d + o) } }
        if (F.n > 0 || F.inf.isNotEmpty()) thuaj("end2", .7) else L.sleep(1.0)
        if (F.k == "infekt") { val p = fig(F.inf[0]); if (p != null) { S.loop("dawn", .14, 1.4); S.loop("dread", .34, 1.4); leshoje { L.BR.kollitu(p.e!!.id, p) }; L.sleep(.8); ofro(p, .95, 1.5); L.sleep(.3); p.B("Head").getWorldPosition(nd); val s = nd.clone(); for (q in grup + me) if (q.e?.id !in F.inf) { q.look = s; q.face = mapOf("browUp" to .9, "wide" to .6, "frown" to .5, "jaw" to .12) }
            L.BR.pamja(p, 3); p.face = mapOf("jaw" to .05, "browDown" to .2, "frown" to .3); L.zo(p, "bz", .8, k = false); S.play("hb", .9); L.sleep(1.3); S.play("hb", 1.0)
            val I = F.inf.mapNotNull { fig(it) }; for (q in I) { q.dead = true; q.twitch = 3.0; q.fcS = 9.0; q.face = mapOf("jaw" to .75, "browDown" to .9, "sneer" to .8, "upUp" to .7, "lowDown" to .7, "wide" to .4); if (q.gt == null) q.play("z_angry", .25, 1.4) }; L.zo(p, "rz", 1.2, k = false); W.shake = .7; L.buzz(90, 50, 160); var t = .0; L.until { dt -> t += dt; for (q in I) q.inf.uTurn.v = cl(t / .7, .0, 1.0); t > 1.05 }
            S.play("snap"); U.err = true; L.sleep(.45); for (q in grup + me) if (q !in I) q.root.visible = false; for (q in I) { q.play("z_idle", .1); q.face = mapOf("jaw" to .3, "browDown" to .6, "sneer" to .4, "lowDown" to .3) }; W.hallT = .9; W.zoom = .25; S.play("hu2", .8, k = true) } }
        else if (F.k == "pas") { // trokasin prapa grupit; në fund të korridorit rrinë ata që i le jashtë
            val v = arrayOf(-.05 to -2.1, -.62 to -3.0, .60 to -2.7); PJ.forEachIndexed { i, p -> p.root.position.set(v[i].first, .0, v[i].second); p.root.rotation.y = PI; p.root.traverse { it.layers = 4 }; p.setEnv(null, 1.0); p.look = null; p.play("z_idle", .0, rnd(.7, .95)); p.tilt = rnd(.12, .24) * (if (i % 2 > 0) 1 else -1); p.dead = true; p.inf.uTurn.v = 1.0; L.dalin.add(p); p.root.visible = true }
            S.loop("dawn", .16, 1.6); S.loop("dread", .30, 1.4); for (i in 0 until 3) { S.play("kn${i + 1}", 1.35, k = true); W.shake = .16; L.sleep(.4) }
            for (q in grup + me) q.face = mapOf("browUp" to .8, "wide" to .5, "frown" to .45, "jaw" to .06); W.pitch = -.17; W.zoom = 1.0; W.flick = .35; W.calm = false; L.sleep(1.1); L.zo(null, "gz", .9); for (p in PJ) leshoje { L.walk(p, p.root.position.x * .8, p.root.position.z - 1.6, "z_walk", .8); p.play("z_idle", .4) }; L.sleep(.9); L.zo(null, "rz", 1.0); L.sleep(1.4) }
        else if (F.k == "falje") { val p = fig(F.fal[0]); if (p != null) { S.pre(p.e!!.id, 2); L.sleep(.3); ofro(p, .6, 1.3); p.known = true; p.look = null; p.face = mapOf("smile" to .9, "browUp" to .35, "squint" to .2); L.talk(p, "fm", gap = .7); W.zoom = .0 } }
        else if (F.k == "krejt" || F.k == "shkallet") { if (F.k == "krejt") { W.hallT = 2.1; var t = .0; L.vet { dt -> t += dt; W.dawnT = .16 * cl(t / 1.8, .0, 1.0); t > 1.8 } }; thuaj("fd1", 1.0) }
        else if (F.k == "vetem") { me.face = mapOf("frown" to .35, "browUp" to .3); S.loop("dawn", .22, 2.0); L.sleep(1.2); me.look = V(.9, 1.2, -3.0); L.sleep(1.6) }
        else L.sleep(.9)
        U.hud = false; U.vetemTitra = false }
    /** humbja: lojtari është për tokë dhe ai që e zuri rri mbi të. Kthen pamjen, që të llogaritet prapë kur kthehet telefoni */
    fun rrezik(p: Actor, k: String): () -> Unit { val ul = Z[p.e!!.id]?.low == true; val z = if (k == "korridori") -3.4 else 1.12; val hd = Vector3(); p.root.position.set(.0, .0, z - (if (ul) 1.72 else 1.95)); p.root.rotation.y = .0; p.root.visible = true; p.look = null; p.lookW = .95; p.play(if (ul) "z_crawl" else "z_idle", .0, if (ul) .14 else 1.0); W.hallT = if (k == "terri") .12 else .85; W.powerT = if (k == "terri") .0 else if (k == "dera") .12 else .4; W.redT = if (k == "terri") .22 else if (k == "dera") .6 else .12; W.flick = .2; W.torchOn = true; W.tI = if (ul) 24.0 else 42.0
        return { val q = W.iw / W.ih; val h = tan(W.fov * PI / 360); val C = W.pos; C.set(.0, if (ul) .24 else .40, z); p.update(.016, W.c.position); p.root.updateMatrixWorld(true); p.B("Head").getWorldPosition(hd); val y = if (q < 1) .0 else atan(.40 * h * q); W.yaw = y; W.yawS = y; W.tx = tan(y); W.pitch = atan2(hd.y + .06 - C.y, C.z - hd.z) - atan((if (ul) .34 else if (q < 1) .66 else .60) * h); W.pitS = W.pitch } }
    /** ekrani i fundit: a është fund i ri, çka u fitua, rezultati i ditës */
    fun mbaro(win: Boolean, k: String, n: Int, nA: Int) { val G = L.G; R.clear(); val iRi = fundi(k); val f = fundet(); val nF = FUND.keys.count { f[it] != null }
        if (win) { if (G.lost == 0 && n > 0) shto("jashte"); if (G.hp > 90) shto("dera90"); if (n >= NP) shto("krejt"); if (nA > 2) shto("shkallet"); if (G.ve == "nata") shto("nata") }; if (nF > 7) shto("fundet")
        U.ktr = null; U.ktrT = null; G.dita?.let { d -> val m = Dite(d, (G.h + (if (win) "" else "0")).take(N0), win, n, floor(G.hp + .5).toInt(), G.floor ?: 0, 0); val q = ruajDiten(m); G.ditaM = q; if (q.rr > 2) shto("dite"); U.ktr = m.h; if (q.h != m.h || q.n != m.n) U.ktrT = "Numërohet loja e parë e sotme: " + siShkoi(q) + "." }
        U.ef = (if (iRi) "Fund i ri. " else "") + "Ke parë $nF nga ${FUND.size} funde."; U.esh = if (G.fit.isEmpty()) null else (if (G.fit.size > 1) "Shenja të reja: " else "Shenjë e re: ") + G.fit.joinToString(", ") { SHENJA[it]!!.first } + "."; U.dergo = if (G.dita != null) "Dërgoja shokëve" else null; U.ere = G.dita == null }
    /** lista e shenjave dhe e fundeve */
    fun lista() { val a = fitimet(); val f = fundet(); U.sh1 = "Shenjat: ${SHENJA.keys.count { a[it] != null }} nga ${SHENJA.size}"; U.shL = SHENJA.map { (k, v) -> Rresht(v.first, v.second, a[k] != null) }; U.sh2 = "Fundet: ${FUND.keys.count { f[it] != null }} nga ${FUND.size}"; U.fnL = FUND.map { (k, v) -> Rresht(if (f[k] != null) v.first else "Ende pa u parë", v.second, f[k] != null) }; U.hap(Dg.SHENJAT) }
    // ---------- loja e ditës
    /** hapet dritarja e telefonit për t'ua dërguar shokëve */
    fun dergo(fundi: Boolean) { val q = (if (fundi) L.G.ditaM else dita()) ?: return; P.ndaj("LUGATI", rezultati(q, FAQJA)) }
    fun hapDiten() { val q = dita(); U.dtt = if (q != null) data(q.d, true).replaceFirstChar { it.uppercase() } else "Loja e ditës"; U.dtp = if (q != null) siShkoi(q) + "." else "Sot krejt lojtarët i kanë të njëjtit njerëz dhe të njëjtat kate. Numërohet vetëm loja e parë dhe nuk ruhet në mes."; U.dtk = q?.h; U.dtm = q?.let { "Loja e re vjen nesër." + (if (it.rr > 1) " Ke luajtur ${it.rr} ditë rresht." else "") }; U.dts = if (q != null) "Dërgoja shokëve" else null; U.dtn = if (q != null) "Luaje prapë, pa rezultat" else "Nise"; U.dtnGo = q == null; U.hap(Dg.DITA) }
    fun nisDiten() { U.mbyll(); L.begin(dt = sot()) }
}
