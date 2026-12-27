// Zëri prapa derës: dikush që e ke lënë jashtë trokit dhe lutet. A është vërtet ai, apo një zombi që i imiton zërat?
package lugati.loja

import lugati.*
import lugati.m3.*
import lugati.njeri.*
import lugati.ui.*
import kotlin.math.*

class ZeriPas(private val L: Loja) {
    /** t 1: i vërteti, 2: imituesi; ku: jashte, lift, pa (ende i pa takuar); i: kati ku mbeti */
    class Kush(@JvmField val id: String, @JvmField val t: Int, @JvmField val ku: String, @JvmField val i: Int = 0)
    private val W = L.W; private val S = L.S; private val U = L.U; @JvmField var z: Kush? = null
    private fun ka2(id: String) = S.line(id, "r1") != null && S.line(id, "r2") != null
    /** kush flet: i vërteti është dikush që mbeti jashtë dhe s'kthehet vetë më vonë; i rremi merr zërin e kujtdo që e njeh lojtari
     *  (edhe të atyre që u lanë jashtë të kafshuar); kur s'ka mbetur askush jashtë, zëri i vërtetë është i dikujt që s'është takuar ende */
    fun zgjidhe(e: Kat): Kush { val q = kush(e); z = q; return q }
    private fun kush(e: Kat): Kush { val G = L.G; val dk = if (G.test != null) emptyList() else G.deck; val v = dk.drop(G.i + 1); val pr = dk.take(G.i); fun <T> nj(a: List<T>): T? { val i = (L.rasti() * a.size).toInt(); return a.getOrNull(i) }; fun lir(id: String) = H[id] != null && ka2(id) && id !in G.saved
        val J = G.jashte.filter { lir(it.id) }; val T_ = J.filter { x -> v.none { it.id == x.id } && pr.none { it.id == x.id && it.k == 'M' } }; val K = pr.withIndex().filter { (_, q) -> q.k == 'M' && lir(q.id) && J.none { it.id == q.id } }.map { (i, q) -> Jasht(q.id, i) }; val A = J + K; val B = G.saved.filter { ka2(it) }
        if (e.t == 1) { if (T_.isNotEmpty()) { val x = nj(T_)!!; return Kush(x.id, 1, "jashte", x.i) }
            // vjen para radhës së vet; në vend të tij, më poshtë pret një zombi
            fun nb(i: Int) = listOf(i - 1, i + 1).count { j -> dk.getOrNull(j)?.k.let { it == 'B' || it == 'D' || it == 'J' } }
            val R = dk.withIndex().filter { (i, q) -> i > G.i + 1 && q.k == 'H' && !q.again && !q.dr && q.id !in VEQ && q.id != "vajza" && q.id != "vrapuesja" && q.id != "puntori" && lir(q.id) }; val mn = R.minOfOrNull { nb(it.index) }; val x = nj(R.filter { nb(it.index) == mn })
            if (x != null) { G.deck = dk.toMutableList().also { it[x.index] = kat('B', nj(listOf("z1", "z2", "z3", "z4"))!!) { kl = x.value.kl } }; return Kush(x.value.id, 1, "pa") } }
        if (A.isNotEmpty() && (B.isEmpty() || L.rasti() < .72)) { val x = nj(A)!!; return Kush(x.id, 2, "jashte", x.i) }
        if (B.isNotEmpty()) return Kush(nj(B)!!, 2, "lift")
        val U = H.keys.filter { id -> ka2(id) && v.none { it.id == id } }; return Kush(nj(U.ifEmpty { listOf("roja") })!!, 2, "pa") }
    /** kartela me fytyrën dhe çka dihet për të; në "Nata e fundit" duhet mbajtur mend */
    private fun kartela(z: Kush) { U.krt = Kartele(z.id, emri(z.id), if (L.G.ve != "nata") KUSH[z.id] else null, z.ku == "lift", if (z.ku == "jashte") "E le jashtë në katin ${N0 - z.i}" else if (z.ku == "lift") "Është këtu, në lift" else "Nuk e ke takuar") }
    private suspend fun trokit(n: Int, g: Double = 1.0) { for (i in 0 until n) { S.play(listOf("kn1", "kn2", "kn3"), 1.2 * g, k = true); W.shake = max(W.shake, .22); W.off[0] = .5; L.sleep(.1); W.off[0] = .0; L.sleep(.34) } }
    /** goditje e fortë në derë kur e pyet krijesën; kthen true kur dera thyhet */
    private fun godit(): Boolean { val t = L.dem(4.2); W.dent(.45); W.off = doubleArrayOf(.4, .4); W.shake = .65; S.zo("dz", 1.0); L.buzz(35); leshoje { L.sleep(.11); W.off = doubleArrayOf(.0, .0) }; L.cara(); L.hud(); return t }
    private val PY = listOf(Triple("q1", "who", "ek"), Triple("q3", "bite", "ek3"), Triple("im2", "hi", "ev"))
    suspend fun kati(p: Actor, e: Kat, r: Int) {
        val G = L.G; val z = z!!; val P = p.root.position; val f = z.t == 2; val b = Z["z7"]!!; val nm = emri(z.id)
        suspend fun fol(k: String) { val l = S.say(z.id, k, if (z.id == "zekri") 1.7 else 1.25, true); L.chk(r); if (l == null) return; L.sub("Prapa derës", l.t, l.d + 1); p.say(l); L.sleep(l.d + .15) }
        P.set(.0, .0, if (f) -1.35 else -1.15); p.root.rotation.y = .0; p.root.visible = true; p.look = null; p.play(if (f) "z_idle" else "nerv", .0); p.known = true; S.muffle(.42); S.loop("dread", .14, 1.0)
        try {
            L.sleep(.5); trokit(2); kartela(z); fol(if (f && z.ku != "lift") "r2" else "r1")
            if (G.keshille("J")) L.tip(if (G.ve == "nata") "Mbaj mend kush ishte. A përputhet çka thotë?" else "Krahasoje çka tha me kartelën.", 5.0)
            if (z.ku == "lift") { val q = L.ins.firstOrNull { it.e!!.id == z.id }; L.sleep(.25); if (q != null) { W.yaw = if (q.root.position.x > 0) -.55 else .55; W.tI = 8.0; q.look = null; q.face = mapOf("browUp" to .9, "wide" to .7, "frown" to .4); L.talk(q, "kt", clip = "plead") } else { val l = S.say(z.id, "kt", 1.0); L.chk(r); if (l != null) { L.sub(nm, l.t, l.d + .8); L.sleep(l.d + .1) } }; W.yaw = .0; W.tI = 15.0 }
            else if (L.ka("gruaja")) L.tip(if (f) "Drita: ky zë është i rremë!" else "Drita: ky zë është i vërtetë.", 4.5)
            val Q = if (z.ku == "pa") PY.take(2) else PY; val mx = (23 + (if (L.ka("valbona")) 9 else 0)) * L.ve().koha; var py = 0; var t = mx; var k: String; var nz = 3.0
            while (true) { val q = Q.getOrNull(py)
                k = L.zgjidh(listOf(q?.let { Zgj("pyet", S.line("ti", it.first)!!.t) }, Zgj("hap", "Hape derën"), Zgj("jo", "Mos e hap", kq = true)), t, "vone", mx) { dt -> t -= dt; nz -= dt; if (nz < 0) { nz = 2.2 + R.r() * 2.6; if (R.r() < .5) leshoje { trokit(1, .8) } else L.zo(null, listOf("gz", "gz", "sz"), .18 + .10 * py) } }
                if (k != "pyet") break; q!!; py++; G.pye++; L.talk(null, q.first, gap = .2); fol(if (f) q.third else q.second); t -= 1.5; if (f && py > 1) { L.sleep(.15); L.zo(p, "hz", 1.0); if (godit()) { U.krt = null; L.breach(p, b.n); return } }; if (t < 3) t = 3.0 }
            U.krt = null
            if (k == "hap") {
                S.loop("dread", if (f) .3 else .0, 1.0); S.muffle(.0); W.hallT = .8; W.flick = if (f) .2 else .03
                if (f) { G.q = false; W.tI = 24.0; L.doors(.0, 1.25); W.zoom = .35; val l = S.say(z.id, "ev", 1.2, true); L.chk(r); if (l != null) { L.sub("$nm?", l.t, 1.6); p.say(l) }; L.sleep(1.15); S.cut(z.id); p.sp = null; W.zoom = .0; L.assault(p, b.v, b.hits, b.n, true); S.loop("dread", .0, 2.0); return }
                p.face = mapOf("browUp" to .8, "smile" to .35); W.tI = 24.0; L.doors(.0); var c: String? = null
                if (G.saved.size >= L.vend()) { val act = L.act; act.let = L.lejo(1) { c = "let" }; act.shut = { c = "shut" }; act.ask = null; U.let.jo = false; L.btn("let", "shut"); var w = .0; L.until { dt -> w += dt; w > 30 || c != null }; L.btn() } else c = "let"
                if (c == "let") { L.zbresin(r, p); L.hyn(p, kat('H', z.id) { again = z.ku == "jashte" }, "fast"); L.doors(1.0); S.muffle(1.0); S.loop("lift", .6); L.tip("Ishte vërtet $nm. Mirë që e hape.", 4.0); if (z.ku == "jashte") L.arrit("kthimi"); return }
                L.doors(1.0); S.muffle(1.0); largohet(p, nm, z); return }
            if (f) { // nuk iu hap: tërbohet dhe e godet derën
                if (k == "jo") L.talk(null, "im1", gap = .1); S.cut(z.id); S.muffle(.6); p.face = mapOf("jaw" to .9, "sneer" to .8, "stretch" to .4, "browDown" to .5); p.fcS = 8.0; P.z = -.9; p.play("z_bang", .2, 1.5); L.zo(p, "rz", 1.3); L.siege(p, b, 1, b.n + " e imiton zërin e atyre që i njeh. Nuk të mashtroi."); L.arrit("jehona"); return }
            if (k == "jo") L.talk(null, L.pick(listOf("no1", "no2")), gap = .0); fol("no"); largohet(p, nm, z)
        } finally { U.krt = null } }
    /** i vërteti mbeti jashtë edhe herën e dytë */
    private suspend fun largohet(p: Actor, nm: String, z: Kush) { L.G.q = false; S.loop("dread", .0, 2.0); S.muffle(1.0); trokit(2, 1.1); S.vr("hu", 5, 1.1, k = true); L.zo(null, "rz", .75, .25); L.zo(null, "mz", .7, .8); p.root.visible = false; if (z.ku == "jashte") L.tip("Ishte vërtet $nm. Prapë mbeti jashtë.", 4.5) else L.humb(kat('H', z.id), "Ishte vërtet $nm. E humbe."); L.sleep(1.7) }
}
