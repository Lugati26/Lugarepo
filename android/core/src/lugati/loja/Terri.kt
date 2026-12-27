// Ikja e rrymës: kati është krejt i errët. Nga larg nuk shihet kush vjen, vetëm dëgjohet: njeriu thërret, zombi rrënkon.
// Drita e dorës arrin pak metra, harxhon baterinë dhe i nxit zombitë; mund të fiket.
package lugati.loja

import lugati.*
import lugati.bota.*
import lugati.m3.*
import lugati.njeri.*
import kotlin.math.*

class Terri(private val L: Loja) {
    private val W = L.W; private val S = L.S; private val U = L.U; @JvmField var on = false; private var n = 0; private var nd = .0; private var arb = false
    private fun teksti() { U.drita = if (!on) null else if (W.torchOn) "Fike dritën" else "Ndize dritën" }
    private fun pyetja() = S.line("ti", "dr2")?.t ?: "Kush është aty?"
    /** sa sekonda ka qenë ndezur drita në këtë kat */
    val ndez get() = if (arb) 99.0 else nd
    fun drita(v: Boolean? = null) { if (!on) return; W.torchOn = v ?: !W.torchOn; S.play("click", .6); teksti() }
    fun hap(dt: Double) { if (on && W.torchOn) nd += dt }
    /** rryma ndalet sapo të ndalet lifti */
    suspend fun ndalet(r: Int) { val k = ++n; val G = L.G; W.flick = .75; S.vr("fl", 2, 1.0); L.sleep(.55, r); on = true; nd = .0; arb = false; W.flick = .0; W.powerT = .0; W.hallT = .0; W.terr = true; W.torchOn = false; teksti(); S.play("snap", 1.0); S.loop("buzz", .0, .1); S.loop("boil", .0, .3); S.loop("room", .05, .6); S.loop("dread", .10, 2.0); W.redT = .30; W.shake = .35; L.buzz(45)
        L.sleep(.75, r); W.torchOn = true; S.play("click", .6); teksti(); L.talk(null, "dr1", gap = .1)
        if (L.ka("hamiti")) { val q = L.ins.firstOrNull { it.e!!.id == "hamiti" }; S.play("click", .4); W.zj = Zjarr(if (q != null) V(q.root.position.x * .78, 1.22, .22) else V(-.42, 1.25, .15), .0); L.vet { dt -> val z = W.zj; if (k != n || !on || z == null) true else { z.k = min(15.0, z.k + dt * 20); false } }; if (G.keshille("Q")) L.tip("Qinani e ndezi shkrepsën.", 3.0) }
        else if (G.keshille("T")) L.tip("Dëgjo kush po vjen. Drita i nxit zombitë dhe harxhon baterinë.", 6.0)
        if (L.ka("arberi")) leshoje { L.sleep(rnd(5.0, 7.0)); if (k == n && on) { arb = true; kthe("Arbëri e ktheu rrymën.") } } }
    /** rryma kthehet: vetë kur mbyllet dera, ose nga Arbëri */
    fun kthe(t: String? = null) { if (!on) return; on = false; n++; W.terr = false; W.zj = null; W.powerT = 1.0; W.hallT = 1.0; W.redT = .0; W.flick = .05; W.torchOn = true; teksti(); S.vr("fl", 2, .7); S.loop("buzz", .05); S.loop("room", .16); S.loop("dread", .0, 1.5); if (t != null) L.tip(t, 3.5) }
    fun pastro() { on = false; n++; W.terr = false; teksti() }
    /** njeriu nga larg: a ka folur, dhe pyetja e lojtarit në errësirë */
    class Larg { @JvmField var tha = false; @JvmField var pyet: () -> Unit = {} }
    /** njeriu nga larg: thërret vetë, ose përgjigjet kur e pyet; i infektuari hesht dhe rrënkon ulët. [fund]: lojtari vendosi ose loja u ndal */
    fun larg(p: Actor, e: Kat, fund: () -> Boolean): Larg { val inf = p.inft; val lie = inf && e.gj != 0; var py = false; val Q = Larg()
        suspend fun fol(k: String) { Q.tha = true; if (inf && !lie) L.zo(p, "bz", .8); L.talk(p, k, .85) }
        U.ask.t = pyetja(); U.ask.jo = false
        leshoje { L.sleep(rnd(2.4, 3.6)); if (Q.tha || py || fund()) return@leshoje; if (inf && !lie) L.zo(p, "bz", .9) else fol("hi") }
        Q.pyet = { if (!py && !fund()) { py = true; U.ask.jo = true; leshoje { S.cut(e.id); L.talk(null, "dr2", gap = .15); if (fund()) return@leshoje; p.known = !(inf && !lie); fol(if (inf && !lie) "zwho" else "who") } } }; return Q }
    /** zombi në terr: së pari vetëm hapat, pastaj fryma, pastaj rrënkimet; sulmon më shpejt kur e sheh dritën ose kur e thërret */
    suspend fun zombi(p: Actor, e: Kat) {
        val q = Z[e.id]!!; val P = p.root.position; val ec = if (q.low) "z_crawl" else "z_walk"; val cp = p.clip(ec)!!; val wv = cp.v * (p.leg * 100 / cp.leg); val v = if (q.low) .85 else .72; var c = false; var py = false; var sd = .0; var nz = rnd(1.5, 2.2); var ng = .0; var k = 0; val T = rnd(5.2, 7.6)
        P.set(rnd(-.3, .3), .0, -9.8); p.root.rotation.y = .0; p.root.visible = true; p.look = null; p.lookW = .8; p.play(ec, .0, v / wv); p.root.updateMatrixWorld(); L.doors(.0, 1.1)
        val act = L.act; act.shut = { c = true }; act.let = {}; act.ask = { if (!py && !c) { py = true; U.ask.jo = true; ng += .35; leshoje { L.talk(null, "dr2", gap = .1); if (!c) L.zo(p, "gz", 1.35) } } }
        U.ask.t = pyetja(); U.ask.jo = false; U.let.jo = true; L.btn("ask", "let", "shut")
        L.until { dt -> ng += dt * (if (W.torchOn) 1.0 else .55) / T; P.z += v * dt; P.x *= 1 - dt * .2; sd += v * dt; if (sd > .52) { sd = .0; L.step(p, .9) }
            nz -= dt; if (nz < 0) { nz = if (k++ > 0) rnd(.9, 1.7) else rnd(.8, 1.2); L.zo(p, if (k == 1) listOf("bz") else listOf("gz", "gz", "bz", "hz"), if (k == 1) 1.0 else 1.15) }
            c || ng >= 1 || P.z > -2.7 }
        S.loop("dread", .30, 1.0); if (!c) L.zo(p, "rz", 1.2); L.assault(p, q.v, q.hits, q.n, !c, c); S.loop("dread", .0, 2.0) }
}
