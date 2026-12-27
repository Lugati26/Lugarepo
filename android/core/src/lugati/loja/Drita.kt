// Drita e dorës: mbaje shtypur mbi trup dhe kërko shenja. Gjen kafshime e njolla në trup; sytë dhe fytyrën i shikon lojtari vetë.
package lugati.loja

import lugati.m3.*
import lugati.njeri.*
import kotlin.math.*

/** vendi i njollës: kocka dhe pika në hapësirën e saj, që shenja ta ndjekë lëvizjen */
class Njolla(@JvmField val b: Object3D, @JvmField val l: Vector3, @JvmField val z: String, @JvmField val an: Int)
// ngjyrat: skaji, mesi, a skuqet lëkura përreth
private class Ngj(val a: DoubleArray, val b: DoubleArray, val kq: Double = .0)
private val NG = mapOf("gjak" to Ngj(doubleArrayOf(.085, .006, .005), doubleArrayOf(.016, .0022, .002), 1.0), "miell" to Ngj(doubleArrayOf(.58, .54, .47), doubleArrayOf(.46, .43, .38)), "vaj" to Ngj(doubleArrayOf(.011, .010, .009), doubleArrayOf(.005, .005, .005)), "vere" to Ngj(doubleArrayOf(.105, .006, .022), doubleArrayOf(.048, .003, .012)), "djeg" to Ngj(doubleArrayOf(.25, .075, .045), doubleArrayOf(.13, .03, .02), 1.0), "vrag" to Ngj(doubleArrayOf(.34, .16, .13), doubleArrayOf(.22, .09, .075)), "pis" to Ngj(doubleArrayOf(.045, .035, .026), doubleArrayOf(.02, .016, .012)), "fashe" to Ngj(doubleArrayOf(.60, .58, .54), doubleArrayOf(.52, .50, .46)))
val PJESA = mapOf("dora" to "krah", "para" to "krah", "menga" to "krah", "krahu" to "krah", "kofsha" to "kemb", "kerciri" to "kemb", "barku" to "trup", "qafa" to "trup")

fun njolla(p: Actor, z: String, an: Int, ng: String = "gjak") {
    val s = if (an != 0) "R_" else "L_"; fun I(n: String) = p.inv[p.bones.indexOf(p.B(n))]
    fun E(n: String) = Vector3().setFromMatrixPosition(I(n).clone().invert())
    fun le(a: String, b: String, t: Double) = E(a).lerp(E(b), t)
    val g = p.mesh["body"]!!.geometry.position; val c: Vector3; val r: Double; val b: String
    // sipërfaqja e përparme e trupit në lartësinë y
    fun para(x: Double, y: Double): Double { var m = -1.0; var i = 0; while (i < g.size) { if (abs(g[i] - x) < .035 && abs(g[i + 1] - y) < .035) m = max(m, g[i + 2].toDouble()); i += 3 }; return if (m > -1) m else .1 }
    when (z) {
        "dora" -> { val h = E(s + "Hand"); c = h.clone().addScaledVector(h.clone().sub(E(s + "Forearm")).normalize(), .06); r = .07; b = s + "Hand" }
        "para" -> { c = le(s + "Forearm", s + "Hand", .6); r = .08; b = s + "Forearm" }
        "menga" -> { c = le(s + "Forearm", s + "Hand", .55); r = .095; b = s + "Forearm" }
        "krahu" -> { c = le(s + "UpperArm", s + "Forearm", .55); r = .09; b = s + "UpperArm" }
        "barku" -> { c = V(if (an != 0) -.10 else .10, 1.10, .0); c.z = para(c.x, c.y) - .01; r = .085; b = "Spine1" }
        "kofsha" -> { c = le(s + "Thigh", s + "Calf", .42); c.z = para(c.x, c.y) - .01; r = .085; b = s + "Thigh" }
        "kerciri" -> { c = le(s + "Calf", s + "Foot", .4); c.z = para(c.x, c.y) - .01; r = .075; b = s + "Calf" }
        else -> { val f = p.sx == "f"; c = if (f) V(-.065, 1.445, .045) else V(-.075, 1.515, .05); r = if (f) .085 else .09; b = "Neck" } }
    val u = p.inf; val n = NG[ng] ?: NG["gjak"]!!; val fa = ng == "fashe"; if (p.o.mk) { u.uBP.set(c.x, c.y, c.z, if (fa) r * .95 else r); u.uBA.set(n.a[0], n.a[1], n.a[2]); u.uBB.set(n.b[0], n.b[1], n.b[2]); u.uBK.set(n.kq, 1.0, if (fa) 1.0 else .0, .0) }
    p.nj = Njolla(p.B(b), c.clone().applyMatrix4(I(b)), z, if (an != 0) 1 else 0) }
/** ka një njollë të pafajshme */
fun Kat.njolle() = nj != null && nj != 0 && NJOLLA[id] != null
fun mkVendos(p: Actor, e: Kat) { if (e.k == 'F') njolla(p, e.vk!!, e.an, if (e.sh) "fashe" else "gjak") else if (e.njolle()) njolla(p, NJOLLA[e.id]!!.first, e.an, NJOLLA[e.id]!!.second) else if (e.k == 'M' && "kafsh" in e.sg!!) njolla(p, "qafa", 0) }
fun mkTeksti(e: Kat, ve: String) = if (e.k == 'F') (if (e.sh) "Plaga është e pastruar" else tekstK(e.vk!!, ve)) else if (e.k == 'M') SIGN["kafsh"]!!.shkurt else NJOLLA[e.id]!!.third
fun mkKu(e: Kat): String = if (e.k == 'F') VK[e.vk]!! else if (e.k == 'M') VK["qafa"]!! else VK[NJOLLA[e.id]!!.first]!!

class Drita(private val L: Loja) {
    private val W = L.W; private val U = L.U; private val o = Vector3(); private val d = Vector3(); private val v = Vector3(); private val q = Vector3(); private val q2 = Vector3(); private val a = Vector3()
    private val PT = mapOf("koke" to listOf("Head"), "trup" to listOf("Neck", "Spine2", "Spine1", "Pelvis"), "krahL" to listOf("L_UpperArm", "L_Forearm", "L_Hand"), "krahR" to listOf("R_UpperArm", "R_Forearm", "R_Hand"), "kembL" to listOf("L_Thigh", "L_Calf", "L_Foot"), "kembR" to listOf("R_Thigh", "R_Calf", "R_Foot"))
    @JvmField var p: Actor? = null; @JvmField var shtypur = false; private var gjNj = false; private var gjKoke = false; private var t = .0; private var tk = .0; private var zb = false; private var dr = 1.0
    val gjet get() = gjNj
    /** këndi mes rrezes dhe një pike */
    private fun kend(q: Vector3): Double { v.copy(q).sub(o); val l = v.length(); return acos(cl(v.dot(d) / l, -1.0, 1.0)) }
    /** fillon kontrolli i një personi; [dal]: sa larg është nga lojtari */
    fun nis(x: Actor, dal: Double = 2.28) { p = x; gjNj = false; gjKoke = false; t = .0; tk = .0; zb = false; shtypur = false; W.insD = dal; U.trup = true; U.trupT = ""; U.pj.clear(); U.pjK.clear() }
    fun ndal() { p = null; shtypur = false; W.insp = false; U.trup = false }
    fun shtyp(x: Boolean) { shtypur = x && p != null; if (shtypur && W.terr && !W.torchOn) L.TR.drita(true); if (shtypur && L.G.bat <= 0 && !zb) { zb = true; L.tip("Bateria u zbraz. Shikoje pa dritë.", 3.0) } }
    private fun harxho(dt: Double, sa: Double): Boolean { val G = L.G; G.bat = max(.0, G.bat - dt * sa * L.ve().bat * (if (L.ka("studenti")) .5 else 1.0)); return G.bat == .0 }
    fun hap(dt: Double) { val G = L.G; if (!G.on) return; if (W.terr && W.torchOn && G.bat > 0) { if (harxho(dt, .75)) L.tip("Bateria u zbraz.", 3.0) }; val p = p; val on = shtypur && p != null && !p.gone && G.bat > 0; W.insp = on
        if (on) { if (harxho(dt, 1.2)) { shtypur = false; L.S.play("click", .6); L.tip("Bateria u zbraz.", 3.0) } }
        // bateria e zbrazët: drita e zakonshme mbetet e dobët dhe dridhet
        dr += ((if (G.bat > 0) 1.0 else (.42 + .18 * sin(W.t * 9) * sin(W.t * 3.1)) * (if (W.terr) .55 else 1.0)) - dr) * min(1.0, dt * 6); W.batK = dr; U.bat = ceil(G.bat).toInt(); U.kuti = G.kuti; if (!on || W.insK < .6) return; p!!
        o.copy(W.torch.position); d.copy(W.torch.target.position).sub(o).normalize()
        for ((n, B) in PT) { var m = 9.0; var i = 0; for (b in B) { p.B(b).getWorldPosition(q); if (n == "koke") q.y += .09; m = min(m, kend(q)); if (i++ > 0) m = min(m, kend(q2.copy(a).lerp(q, .5))); a.copy(q) }; val k = U.pj[n] ?: .0; if (m < (if (n == "koke") .075 else .09) && k < 1) U.pj[n] = min(1.0, k + dt / .32)
            if (n == "koke" && p.e!!.k == 'M' && G.ve == "lehte") { tk = if (m < .075) tk + dt else .0; val s = p.e!!.sg!!.firstOrNull { it != "kafsh" }; if (tk > .9 && s != null && !gjKoke) { gjKoke = true; gjeti("koke", SIGN[s]!!.shkurt) } } }
        val nj = p.nj; if (nj != null && !gjNj) { q.copy(nj.l).applyMatrix4(nj.b.matrixWorld); t = if (kend(q) < .08) t + dt else max(.0, t - dt); if (t > .4) { gjNj = true; p.e!!.gjet = true; val j = PJESA[nj.z]!!; gjeti(if (j == "trup") j else j + (if (nj.an != 0) "R" else "L"), mkTeksti(p.e!!, G.ve)) } } }
    private fun gjeti(n: String, txt: String) { U.pjK.add(n); L.S.play("hb", 1.0); L.buzz(35); U.trupT = txt; val e = p!!.e!!; if (e.k == 'F' && !e.sh) L.arrit("syri") }
}
