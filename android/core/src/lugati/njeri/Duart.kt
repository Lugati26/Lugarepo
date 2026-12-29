// Duart: secila shkon te një pozë (xhepi, dera, goja…) ndërsa trupi lëviz vetë. Port i pjesës së duarve nga cifti.js.
package lugati.njeri

import lugati.bota.Bota
import lugati.m3.*
import kotlin.math.*

typealias Gishta = Array<DoubleArray>
private fun g5(a: DoubleArray, b: DoubleArray, c: DoubleArray, d: DoubleArray, e: DoubleArray): Gishta = arrayOf(a, b, c, d, e)
private fun d(vararg x: Double) = x
/** gishtat: [e para, e dyta, e treta nyje, anash, (gishti i madh: kthimi)] */
private val GI0: Map<String, Gishta> = mapOf(
    "cig" to g5(d(.10, .22, .25, .05, .30), d(.16, .34, .22, .0), d(.24, .42, .28, .0), d(.50, .74, .46, .0), d(.62, .82, .48, -.01)), "kuti" to g5(d(.05, .18, .22, .35, .55), d(.42, .55, .35, .02), d(.46, .60, .40, .0), d(.52, .66, .42, .0), d(.60, .70, .45, -.02)),
    "shkr" to g5(d(-.08, .05, .42, .10, .42), d(.92, 1.18, .62, .02), d(1.0, 1.28, .70, .0), d(1.06, 1.32, .72, .0), d(1.10, 1.32, .75, -.02)), "marr" to g5(d(.25, .35, .30, .30, .55), d(.55, .60, .25, .03), d(.62, .66, .32, .0), d(.72, .74, .40, .0), d(.80, .78, .42, .0)),
    "xhep" to g5(d(.1, .1, .1, .0, .0), d(.12, .16, .1, .0), d(.12, .18, .1, .0), d(.14, .2, .1, .0), d(.16, .2, .1, .0)), "kup" to g5(d(.10, .20, .20, .05, .35), d(.26, .34, .22, .02), d(.28, .36, .24, .0), d(.30, .38, .26, .0), d(.34, .40, .28, -.03)),
    "gisht" to g5(d(.42, .62, .50, .10, .70), d(.02, .07, .05, .02), d(1.12, 1.38, .80, .0), d(1.18, 1.42, .80, .0), d(1.22, 1.42, .80, -.02)), "kapje" to g5(d(.0, .10, .10, .0, .15), d(.12, 1.18, .42, .03), d(.14, 1.26, .44, .0), d(.16, 1.26, .44, .0), d(.18, 1.20, .42, -.03)),
    "hapur" to g5(d(-.05, .06, .08, .22, .1), d(.08, .12, .09, .07), d(.1, .14, .1, .02), d(.12, .16, .11, -.04), d(.14, .18, .12, -.11)), "pese" to g5(d(-.14, -.04, -.04, .4, -.05), d(.0, .03, .03, .15), d(.0, .03, .03, .04), d(.01, .03, .03, -.09), d(.03, .04, .03, -.23)), "tre" to g5(d(.55, .72, .55, .02, .92), d(.02, .06, .05, .11), d(.01, .05, .04, .0), d(.05, .08, .06, -.1), d(1.12, 1.36, .78, -.02)),
    "kthetra" to g5(d(-.10, .25, .30, .10, .25), d(.18, .62, .40, .05), d(.22, .70, .42, .0), d(.26, .72, .42, -.02), d(.30, .70, .40, -.05)), "qete" to g5(d(.08, .18, .20, .02, .22), d(.20, .32, .20, .01), d(.26, .38, .24, .0), d(.32, .42, .27, .0), d(.38, .44, .28, -.01)))
fun n1(x: Double, y: Double, z: Double) = V(x, y, z).normalize()

/** Poza e një dore: kocka b (null: rrënja), vendi c ose wp (në botë), F kah gishtat, N kah pëllëmba, bërryli, cila pikë e dorës bie te vendi, gishtat. */
class Poza(@JvmField val b: String? = null, @JvmField val c: Vector3? = null, @JvmField val F: Vector3? = null, @JvmField val N: Vector3? = null, @JvmField val pole: Vector3? = null, @JvmField val g: String? = null, @JvmField val fg: String? = null, @JvmField val vetGishtat: Boolean = false, @JvmField val wp: (() -> Vector3)? = null)
val QETE = Poza(vetGishtat = true, fg = "qete")

class Gisht(@JvmField val k: Int, @JvmField val N: List<String>, @JvmField val P: List<Vector3>, @JvmField val ax: Vector3, @JvmField val B: List<Quaternion>)
class Fk { @JvmField val R = arrayOf(Quaternion(), Quaternion(), Quaternion()); @JvmField val J = arrayOf(Vector3(), Vector3(), Vector3(), Vector3()) }

class Dora(@JvmField val p: Actor, @JvmField val i: Int) {
    private fun at(q: String) = Vector3().setFromMatrixPosition(p.lind(q)); private fun rot(q: String) = Quaternion().setFromRotationMatrix(p.lind(q))
    private val m4 = Matrix4(); private val q1 = Quaternion(); private val q2 = Quaternion(); private val q3 = Quaternion(); private val rq = Quaternion(); private val A = Vector3(); private val D = Vector3(); private val PL = Vector3(); private val el = Vector3(); private val hw = Vector3(); private val ud = Vector3(); private val fd = Vector3()
    @JvmField val s = if (i == 1) -1.0 else 1.0; private val pre = if (i == 1) "R_" else "L_"; private val hN = pre + "Hand"
    @JvmField val h0 = at(hN); private val kn = at(pre + "Finger2"); @JvmField val f: Vector3 = kn.clone().sub(h0).normalize(); @JvmField val t: Vector3 = at(pre + "Finger1").sub(at(pre + "Finger4")).let { it.addScaledVector(f, -it.dot(f)).normalize() }; @JvmField val n: Vector3 = if (i == 1) Vector3().crossVectors(t, f) else Vector3().crossVectors(f, t)
    @JvmField val HB = rot(hN); private val fr = basis(n, f).invert().multiply(HB)
    @JvmField val FG: List<Gisht> = (0..4).map { k -> val N = listOf("", "1", "2").map { pre + "Finger" + k + it }; val P = N.map { at(it) }.toMutableList(); P.add(P[2].clone().add(P[2].clone().sub(P[1]).multiplyScalar(if (k != 0) .95 else 1.0))); val d = P[2].clone().sub(P[1]).normalize(); val d0 = P[1].clone().sub(P[0]).normalize()
        Gisht(k, N, P, if (k != 0) Vector3().crossVectors(d, n).normalize() else Vector3().crossVectors(d0, at(pre + "Finger1").sub(P[0]).addScaledVector(n, .03)).normalize(), N.map { rot(it) }) }
    /** gishtat për një pozë: rrotullimet dhe nyjet në hapësirën e trupit */
    fun fk(F: Gisht, a: DoubleArray, o: Fk = Fk()): Fk { val R = o.R; val J = o.J; J[0].copy(F.P[0]); R[0].setFromAxisAngle(n, a[3] * (if (F.k != 0) s else 1.0)); if (F.k == 0) R[0].multiply(q1.setFromAxisAngle(f, a[4] * s)); R[0].multiply(q1.setFromAxisAngle(F.ax, a[0])); R[1].copy(R[0]).multiply(q1.setFromAxisAngle(F.ax, a[1])); R[2].copy(R[1]).multiply(q1.setFromAxisAngle(F.ax, a[2])); for (j in 0..2) J[j + 1].copy(F.P[j + 1]).sub(F.P[j]).applyQuaternion(R[j]).add(J[j]); return o }
    @JvmField val GI = HashMap(GI0); @JvmField val gC: Vector3; @JvmField val gA: Vector3; @JvmField val pinch: Vector3; @JvmField val pal: Vector3; @JvmField val kut: Vector3; @JvmField val shk: Vector3; @JvmField val nyje: Vector3; @JvmField var maja: Vector3? = null
    private fun mes(L: List<Vector3>) = L.fold(Vector3()) { a, b -> a.add(b) }.multiplyScalar(1.0 / L.size)
    init {
        fun kopje(q: String): Gishta = Array(5) { GI0[q]!![it].copyOf() }
        // cigarja mes gishtit tregues e të mesit: gishtat hapen aq sa e zënë pa e shpuar
        val cg = kopje("cig"); var c1 = Vector3(); var c2 = Vector3(); for (k in 0 until 14) { val a = fk(FG[1], cg[1]); val b = fk(FG[2], cg[2]); c1 = a.J[1].clone().lerp(a.J[2], .80); c2 = b.J[1].clone().lerp(b.J[2], .62); val e = a.J[2].clone().sub(a.J[1]).normalize(); val g = c2.clone().sub(c1); g.addScaledVector(e, -g.dot(e)); val w = g.length() - .0236; if (abs(w) < .0003) break; cg[1][3] -= w * 7; cg[2][3] += w * 7 }
        val fa = fk(FG[1], cg[1]); val ed = fa.J[2].clone().sub(fa.J[1]).normalize(); gC = c1.clone().add(c2).multiplyScalar(.5); gA = n.clone().applyQuaternion(fa.R[1]); gA.addScaledVector(ed, -gA.dot(ed)).normalize() // gA: kah filtri (ana e pëllëmbës)
        val pv = kopje("marr"); val M0 = GI0["marr"]!!; val o1 = Fk(); val o2 = Fk(); val L0 = listOf(0 to 0, 0 to 1, 0 to 3, 0 to 4, 1 to 0, 1 to 1, 1 to 2)
        fun maj(): Array<Vector3> { val a = fk(FG[0], pv[0], o1).J; val b = fk(FG[1], pv[1], o2).J; return arrayOf(a[2].clone().lerp(a[3], .72), b[2].clone().lerp(b[3], .72), a[3].clone().sub(a[2]).normalize(), b[3].clone().sub(b[2]).normalize()) }
        fun gabim(): Double { val (a, b, u, v) = maj(); val d = a.clone().sub(b); val l = d.length(); var e = ((l - .0225) / .004).pow(2) + (d.dot(t) / l).pow(2) * 3 + (u.dot(v) - .45).pow(2) * .6; for ((k, j) in L0) e += (pv[k][j] - M0[k][j]).pow(2) * 1.2; return e }
        run { var e = gabim(); var sp = .16; while (sp > .004) { repeat(5) { for ((k, j) in L0) for (z in doubleArrayOf(-sp, sp)) { pv[k][j] += z; val m = gabim(); if (m < e) e = m else pv[k][j] -= z } }; sp *= .6 } }
        pinch = maj().let { it[0].add(it[1]).multiplyScalar(.5) }; pal = h0.clone().lerp(kn, .80).addScaledVector(n, .012)
        kut = mes((1..3).map { fk(FG[it], GI0["kuti"]!![it]).J[2] }).addScaledVector(n, .022); shk = mes((1..3).map { fk(FG[it], GI0["shkr"]!![it]).J[1] }).addScaledVector(n, .016).addScaledVector(f, -.012)
        // dora rrafsh në derë: çdo nyje drejtohet në rrafshin e pëllëmbës, gishtat pak të hapur
        val nd = n.clone().addScaledVector(f, .14).normalize(); val rr: Gishta = Array(5) { q -> val F = FG[q]; val b = (0..2).map { j -> asin(cl(F.P[j + 1].clone().sub(F.P[j]).normalize().dot(nd), -1.0, 1.0)) }; if (q != 0) d(.05 - b[0], b[0] - b[1] - .02, b[1] - b[2] - .01, d(.0, .10, .02, -.07, -.17)[q]) else d(-.12, -.05, -.05, .20, -.10) }
        // gishti i madh: në të njëjtin rrafsh me të tjerët dhe i hapur anash, që të mos futet në derë
        run { val hf = (1..3).sumOf { fk(FG[it], rr[it]).J[2].dot(nd) } / 3; val a0 = rr[0].copyOf(); fun er(): Double { val J = fk(FG[0], rr[0], o1).J; val d = J[3].clone().sub(J[1]).normalize(); var e = ((J[1].dot(nd) - hf) / .010).pow(2) * .5 + ((J[2].dot(nd) - hf) / .004).pow(2) + ((J[3].dot(nd) - hf) / .004).pow(2) + (atan2(d.dot(t), d.dot(f)) - .80).pow(2) * 6; for (j in 0..4) e += (rr[0][j] - a0[j]).pow(2) * .5; return e }
            var e = er(); var sp = .3; while (sp > .004) { repeat(5) { for (j in 0..4) for (z in doubleArrayOf(-sp, sp)) { val v0 = rr[0][j]; rr[0][j] = cl(v0 + z, -.9, .9); val m = er(); if (m < e) e = m else rr[0][j] = v0 } }; sp *= .65 } }
        nyje = mes((1..4).map { fk(FG[it], GI0["kapje"]!![it]).J[1] }); GI["cig"] = cg; GI["marr"] = pv; GI["rrafsh"] = rr
    }
    private val U = p.B(pre + "UpperArm"); private val F_ = p.B(pre + "Forearm"); @JvmField val Hb = p.B(hN); @JvmField val u0 = at(pre + "UpperArm"); private val e0 = at(pre + "Forearm"); private val L1 = u0.distanceTo(e0); private val L2 = e0.distanceTo(h0)
    private val bU: Quaternion; private val bF: Quaternion; private val relH = rot(pre + "Forearm").invert().multiply(HB); private val Cl = p.b[pre + "Clavicle"]
    init { val ub = e0.clone().sub(u0).normalize(); val fb = h0.clone().sub(e0).normalize(); val hb = Vector3().crossVectors(ub, fb); if (hb.length() < .04) hb.crossVectors(ub, V(.0, .0, 1.0)); hb.normalize(); bU = basis(hb, ub).invert().multiply(rot(pre + "UpperArm")); bF = basis(hb, fb).invert().multiply(rot(pre + "Forearm")) }
    private fun setW(b: Object3D, q: Quaternion, w: Double) { b.parent!!.getWorldQuaternion(q3).invert().multiply(q); b.quaternion.slerp(q3, w); b.updateMatrixWorld(true) }
    private fun krahu(W: Vector3, q: Quaternion, pole: Vector3, w: Double) { val sc = p.root.scale.x; val l1 = L1 * sc; val l2 = L2 * sc; U.getWorldPosition(A)
        if (Cl != null) { val r = ss(.74, 1.02, A.distanceTo(W) / (l1 + l2)) * .30 * w; if (r > .002) { Cl.getWorldPosition(PL); ud.copy(A).sub(PL).normalize(); fd.copy(W).sub(PL).normalize(); hw.crossVectors(ud, fd); if (hw.length() > .05) { q1.setFromAxisAngle(hw.normalize(), min(r, ud.angleTo(fd))); Cl.getWorldQuaternion(q2); setW(Cl, q2.premultiply(q1).clone(), 1.0); U.getWorldPosition(A) } } }
        D.copy(W).sub(A); val d = cl(D.length(), .10, (l1 + l2) * .992); D.normalize(); PL.copy(pole).addScaledVector(D, -pole.dot(D)).normalize(); val ca = cl((l1 * l1 + d * d - l2 * l2) / (2 * l1 * d), -1.0, 1.0); el.copy(D).multiplyScalar(l1 * ca).addScaledVector(PL, l1 * sqrt(1 - ca * ca)); ud.copy(el).normalize(); fd.copy(D).multiplyScalar(d).sub(el).normalize(); hw.crossVectors(ud, fd).normalize()
        val uq = basis(hw, ud).multiply(bU); val fq = basis(hw, fd).multiply(bF); q1.copy(fq).multiply(relH).invert().premultiply(q); val k = q1.x * fd.x + q1.y * fd.y + q1.z * fd.z; var an = 2 * atan2(k, q1.w); if (an > PI) an -= 2 * PI; if (an < -PI) an += 2 * PI
        fq.premultiply(q2.setFromAxisAngle(fd, an * .62)); uq.premultiply(q2.setFromAxisAngle(ud, an * .10)); setW(U, uq, w); setW(F_, fq, w); setW(Hb, q, w) }
    /** grupi i dorës, ku varen sendet */
    @JvmField var grup = Group()
    // gjendja: nga poza e vjetër (e ngrirë në hapësirën e trupit) te e reja
    @JvmField var k: Poza? = null; private var u = 1.0; private var du = .4; @JvmField var w = .0; private var w0 = .0; private var w1 = .0; private val P = Vector3(); private val q = Quaternion(); private val pole = V(.0, -1.0, .0); private val Pf = Vector3(); private val qf = Quaternion(); private val pf = V(.0, -1.0, .0); private var fg: String? = null; private var ff: Gishta? = null; private var gw = .0; private var gw0 = .0; private var ark = .0; private var cur: Gishta = GI0["xhep"]!!; private val fkT = Fk()
    fun pika(g: String?): Vector3 = when (g) { "gC" -> gC; "pinch" -> pinch; "pal" -> pal; "nyje" -> nyje; "kut" -> kut; "shk" -> shk; "maja" -> maja!!; else -> h0 }
    fun shko(k: Poza?, du: Double = .45, ark: Double = .0) { Pf.copy(P); qf.copy(q); pf.copy(pole); w0 = w; this.k = k; w1 = if (k != null && !k.vetGishtat) 1.0 else .0; u = .0; this.du = du; this.ark = ark; ff = cur; gw0 = gw; fg = k?.fg }
    fun hap(dt: Double) { u = min(1.0, u + dt / du); val u = ss(.0, 1.0, this.u); w = w0 + (w1 - w0) * u; gw = gw0 + ((if (fg != null) 1.0 else .0) - gw0) * u; p.root.getWorldQuaternion(rq)
        val T = if (fg != null) GI[fg!!]!! else ff ?: cur; val fr0 = ff ?: T; cur = Array(5) { i -> DoubleArray(T[i].size) { j -> fr0[i][j] + (T[i][j] - fr0[i][j]) * u } }
        if (w > .001) { val k = this.k; if (k != null && (k.c != null || k.wp != null)) { val b = k.b?.let { p.B(it) }; val Bq = if (b != null) Quaternion().setFromRotationMatrix(m4.multiplyMatrices(b.matrixWorld, p.inv[p.bones.indexOf(b)])) else rq.clone(); val F = k.F!!.clone().applyQuaternion(Bq); val N = k.N!!.clone().applyQuaternion(Bq); val qn = basis(N, F).multiply(fr)
                val c = if (k.wp != null) k.wp.invoke().clone() else if (b != null) k.c!!.clone().applyMatrix4(m4) else k.c!!.clone().applyMatrix4(p.root.matrixWorld); val g = pika(k.g).clone().sub(h0).multiplyScalar(p.root.scale.x).applyQuaternion(q1.copy(HB).invert()).applyQuaternion(qn); val Pn = c.sub(g); val pl = k.pole!!.clone()
                // në hapësirën e rrënjës, që poza e vjetër të udhëtojë me trupin
                p.root.worldToLocal(Pn); val ql = rq.clone().invert().multiply(qn)
                if (w0 > .02) { P.lerpVectors(Pf, Pn, u); q.slerpQuaternions(qf, ql, u); pole.lerpVectors(pf, pl, u) } else { P.copy(Pn); q.copy(ql); pole.copy(pl) }; if (ark != .0) { val z = sin(PI * u) * ark; P.x += s * z * .4; P.z += z } }
            krahu(p.root.localToWorld(P.clone()), rq.clone().multiply(q), pole.clone().applyQuaternion(rq), w) }
        val gw = gw * (1 - p.telW[i]); if (gw > .001) for (F in FG) { val c = cur[F.k]; val z = .020 * sin(p.t * .9 + F.k * 1.7 + i * 2) * (if (fg == "qete") 1.0 else .35); val R = fk(F, if (c.size > 4) d(c[0] + z, c[1] + z, c[2], c[3], c[4]) else d(c[0] + z, c[1] + z, c[2], c[3]), fkT).R; for (j in 0..2) { val bn = p.B(F.N[j]); val l = (if (j != 0) R[j - 1].clone().multiply(F.B[j - 1]) else HB.clone()).invert().multiply(R[j]).multiply(F.B[j]); bn.quaternion.slerp(l, gw) } }
        Hb.updateMatrixWorld(true) }
    fun grip(k: String): Vector3 = grup.localToWorld(pika(k).clone())
    fun varu() { grup = onBone(p, hN) }
}
/** Dy duart e një personi. Llogaritja bëhet te krijimi (mund të bëhet në sfond); [lidh] e fut në lëvizje. */
class Duart(@JvmField val p: Actor) { @JvmField val d = arrayOf(Dora(p, 0), Dora(p, 1)); @JvmField val para = ArrayList<(Double) -> Unit>(); @JvmField val pas = ArrayList<(Double) -> Unit>(); @JvmField val mes = ArrayList<(Double) -> Unit>()
    operator fun get(i: Int) = d[i]
    fun lidh(): Duart { p.duar = this; d[0].varu(); d[1].varu(); val up = p.upd; p.upd = { dt, c -> for (i in 0 until para.size) para[i](dt); up(dt, c); p.root.updateMatrixWorld(true); for (i in 0 until mes.size) mes[i](dt); d[0].hap(dt); d[1].hap(dt); p.root.updateMatrixWorld(true); for (i in 0 until pas.size) pas[i](dt) }; return this } }
fun duart(p: Actor): Duart = p.duar ?: (p.duarG ?: Duart(p)).lidh()

/** punë që presin pak, sipas kohës së personit */
class Pritje { private class P(var t: Double, val f: () -> Unit); private val L = ArrayList<P>(); fun pas(t: Double, f: () -> Unit) { L.add(P(t, f)) }
    fun hap(dt: Double) { var i = L.size; while (i-- > 0) { val q = L[i]; q.t -= dt; if (q.t <= 0) { L.removeAt(i); q.f() } } } }
private fun buza(W: Bota) = (1 - W.shut) * .62 + W.gap * (.5 + .5 * W.shut)

/** Kush e mban derën: të dy pëllëmbët rrafsh në fletën e saj; ndjekin fletën kur mbyllet, kur gropohet e kur dridhet. */
class Mbajtja(val p: Actor, val W: Bota) { private val d = duart(p); private var s = 1.0; private var dt = .0; private val L = doubleArrayOf(.03 * (R.r() - .5), .03 * (R.r() - .5)) /* secili i vë duart pak ndryshe */; private val n = booleanArrayOf(false, false); private val w = arrayOf(Vector3(), Vector3())
    private fun wp(i: Int): Vector3 { val mb = i == (if (s > 0) 0 else 1); val e = buza(W); val a = max(.25, min(.38, e + .10)); val x = s * (if (mb) a else min(.57, a + .31)); val y = (d[i].u0.y - (if (mb) .13 else .05) + L[i]) * p.root.scale.x; val z = W.faqja(x, y) + .010; val k = w[i]; if (!n[i]) { n[i] = true; return k.set(x, y, z) }; k.y = y; k.x += (x - k.x) * (1 - exp(-dt * 20)); k.z += (z - k.z) * (1 - exp(-dt * (if (z > k.z) 70 else 16))); return k }
    private val P = Array(2) { i -> val h = d[i]; Poza(null, null, V(h.s * .16, 1.0, .14).normalize(), V(.0, .0, 1.0), V(h.s * .42, -1.0, -.15), "pal", "rrafsh") { wp(i) } }
    // kush pi cigare e lë në gojë sa e mban derën, pastaj e merr prapë në dorë
    private val pr = Pritje(); private var on = false; private fun C(): Cifti? = p.shoket?.takeIf { it.B === d && it.cig.g.visible }
    init { d.para.add { t -> dt = t; pr.hap(t) } }
    fun ngjit(s_: Double, u: Double = .38) { s = s_; on = true; n.fill(false); val c = C(); d[0].shko(P[0], u); if (c != null) { d[1].shko(c.P.goja, .34); pr.pas(.36) { c.neGoje(); if (on) d[1].shko(P[1], u) } } else d[1].shko(P[1], u + .07) }
    fun lesho(u: Double = .55) { on = false; val c = C(); d[0].shko(QETE, u); if (c != null) { d[1].shko(c.P.goja, .45); pr.pas(.47) { if (!on) { c.neDore(); d[1].shko(c.P.lir, .6) } } } else d[1].shko(QETE, u) } }

/** Zombi: gishtat rreth buzës së fletëve kur e hap derën, ose një dorë që kërkon nëpër të çarë. */
class Kapja(val p: Actor, val W: Bota) { private val d = duart(p); private var y = 1.3; private var yT = 1.3; private var t = .0; private var on = false; private val pr = Pritje(); private val w = arrayOf(Vector3(), Vector3(), Vector3())
    init { d.para.add { dt -> t += dt; y += (yT - y) * (1 - exp(-dt * 7)); pr.hap(dt) } }
    private val K = Array(2) { i -> val h = d[i]; Poza(null, null, n1(h.s * .10, .06, 1.0), V(h.s, .0, .0), V(h.s * .9, .25, -.35), "nyje", "kapje") { w[i].set(h.s * (buza(W) - .013), y + (if (i == 1) .07 else .0) + .012 * sin(t * (if (i == 1) 8 else 9)), -.050) } }
    private fun g(fg: String, wp: () -> Vector3) = Poza(null, null, n1(.05, -.10, 1.0), n1(1.0, .05, .0), V(-.6, -.7, -.2), "pal", fg, false, wp)
    private val G = g("kthetra") { val o = 2 * W.gap; val k = cl((o - .05) / .09, .0, 1.0); w[2].set(min(.0, -o / 2 + .034), y + .07 * sin(t * 2.1) + .02 * sin(t * 5.3), -.085 + .17 * k + .025 * sin(t * 3.7)) }
    private val G0 = g("xhep") { w[2].set(min(.0, -W.gap + .034), y, -.25) } // para se të hyjë: dora e drejtë, para vrimës
    fun kap(Y: Double) { y = Y; yT = Y; for (i in 0..1) d[i].shko(K[i], .22) }
    fun fut(Y: Double) { yT = Y; if (on) return; on = true; y = Y; d[1].shko(G0, .18); pr.pas(.20) { if (on) d[1].shko(G, .26) } }
    fun lesho(u: Double = .25) { if (on) { on = false; d[1].shko(G0, .20); pr.pas(.21) { if (!on) d[1].shko(null, .2) }; if (d[0].k != null) d[0].shko(null, u) } else for (h in d.d) if (h.k != null) h.shko(null, u) } }

/** Gishti tregues lart, dora e tundet përpara. */
class Qortimi(p: Actor) { private val d = duart(p); private val R = d[1]; private var t = .0; private val y = R.u0.y; private val G = Poza(null, V(-.12, y - .03, .33), V(.0, 1.0, .0), n1(.93, -.05, .36), V(-.55, -.85, -.1), null, "gisht")
    init { d.para.add { dt -> t += dt; if (R.k === G) { val a = sin(t * 15.5); val f = .42 + .26 * a; G.F!!.set(.10, cos(f), sin(f)); G.c!!.set(-.12 + .008 * a, y - .03 - .012 * a, .33 + .028 * a) } } }
    fun ngrit() { t = .0; R.shko(G, .26, .03); d[0].shko(QETE, .3) }
    fun ul() { for (h in d.d) h.shko(QETE, .4) } }

/** Sustë: e ndjek pikën e dhënë me inerci, pak e kalon dhe kthehet, si krahu i vërtetë. */
class Sust(private val n: Int, @JvmField var w: Double, private val z: Double) { @JvmField val x = DoubleArray(n); private val v = DoubleArray(n); @JvmField val T = DoubleArray(n); private val m = DoubleArray(n)
    fun nis(a: DoubleArray) { for (i in 0 until n) { x[i] = a[i]; T[i] = a[i]; m[i] = a[i]; v[i] = .0 } }
    fun hap(dt: Double) { val k = max(1, ceil(dt / .012).toInt()); val h = dt / k; val g = 1 - exp(-h * 28); for (j in 0 until k) for (i in 0 until n) { m[i] += (T[i] - m[i]) * g; v[i] += h * (w * w * (m[i] - x[i]) - 2 * z * w * v[i]); x[i] += v[i] * h } } }

/** Trupi i atij që flet ose dëgjon: [kthimi, përpara, anash, supet, koka poshtë, koka anash, koka e pjerrët]. */
class Trupi(private val p: Actor) { @JvmField val b = Sust(7, 8.5, .86); private val X = V(1.0, .0, .0); private val Y = V(.0, 1.0, .0); private val Z = V(.0, .0, 1.0); private var k = .0; private var kT = .0; private var tn = .0; private var tT = .0; private var t = .0; @JvmField var ba = .0; @JvmField var goditje = .0
    val kthimi: Double get() = b.x[0] * k
    fun nis() { kT = 1.0 }
    fun ul() { kT = .0 }
    fun vendos(a: DoubleArray? = null) { for (i in 1 until 7) b.T[i] = a?.getOrNull(i) ?: .0; b.T[0] = ba + (a?.getOrNull(0) ?: .0) }
    fun tund(x: Double) { tT = x }
    private val SHP = arrayOf("Spine" to .22, "Spine1" to .38, "Spine2" to .40)
    init { p.tors = { dt -> t += dt; k += (kT - k) * (1 - exp(-dt * 4)); tn += (tT - tn) * (1 - exp(-dt * 6)); b.hap(dt); if (k >= .002) { val x = b.x; for ((n, w) in SHP) { val s = p.B(n); p.rotW(s, Y, x[0] * w * k); p.rotW(s, X, (x[1] + goditje * .25) * w * k); p.rotW(s, Z, x[2] * w * k) }; if (abs(x[3]) > .002) { p.rotW(p.B("L_Clavicle"), Z, x[3] * k); p.rotW(p.B("R_Clavicle"), Z, -x[3] * k) } } }
        duart(p).mes.add { if (k >= .002) { val x = b.x; val n = (x[4] + goditje) * k; val a = (x[5] + tn * sin(t * 13)) * k; val q = p.B("Neck"); val h = p.B("Head"); p.rotW(q, X, n * .45); p.rotW(h, X, n * .55); p.rotW(q, Y, a * .4); p.rotW(h, Y, a * .6); p.rotW(h, Z, x[6] * k) } } } }

// Cima i tregon Drenit: secila fjali i ka lëvizjet e veta, të lidhura me sekondat e zërit.
/** Pozat e dorës së djathtë (e majta pasqyrohet), në hapësirën e gjoksit: vendi i kyçit nga supi, kah gishtat, kah pëllëmba, bërryli; pastaj gishtat. */
private class Pz(val g: String, vararg val a: Double)
private val PZ = mapOf(
    "rri" to Pz("qete", -.15, -.36, .255, .5, .14, .85, .64, .62, -.44, -.72, -.72, -.25),
    "prane" to Pz("hapur", -.13, -.21, .245, .84, .42, .34, -.35, -.1, -.93, -.72, -.68, -.1),
    "zemer" to Pz("rrafsh", -.108, -.195, .175, .95, .28, .02, -.03, -.12, -.99, -.72, -.68, -.05),
    "tre" to Pz("tre", -.17, .0, .285, .05, .99, .12, .62, -.06, .78, -.55, -.83, .05),
    "poshte" to Pz("gisht", -.1, -.21, .36, .28, -.45, .85, .55, -.72, -.42, -.75, -.62, -.2),
    "supet" to Pz("hapur", -.27, -.3, .25, -.3, .1, .95, .12, .98, -.08, -.7, -.7, -.3),
    "rruga1" to Pz("hapur", -.28, -.24, .24, -.1, .25, .96, .95, -.1, .12, -.7, -.7, -.3),
    "rruga2" to Pz("hapur", -.03, -.12, .4, .62, .22, .75, .72, -.25, -.55, -.78, -.6, -.1),
    "larg" to Pz("gisht", -.4, .06, .37, -.62, .35, .7, .3, -.85, .25, -.55, -.83, -.05),
    "anije1" to Pz("rrafsh", -.17, -.22, .33, .42, .05, .9, -.06, -.99, .08, -.8, -.58, -.15),
    "anije2" to Pz("rrafsh", .03, -.19, .39, .52, .08, .85, -.06, -.99, .12, -.82, -.55, -.1),
    "lart" to Pz("pese", -.27, .37, .23, -.1, .99, .06, .42, -.02, .9, -.75, -.62, .12),
    "ja" to Pz("gisht", .03, -.23, .37, .42, -.62, .66, .42, -.62, -.66, -.78, -.6, -.12),
    "kuti" to Pz("hapur", -.17, -.23, .35, .12, .14, .98, .98, -.05, -.12, -.76, -.62, -.18),
    "treni1" to Pz("rrafsh", -.17, -.17, .2, .25, .2, .95, .95, -.15, -.25, -.7, -.68, -.3),
    "treni2" to Pz("rrafsh", -.05, -.12, .42, .3, .12, .95, .94, -.18, -.28, -.76, -.62, -.12),
    "bashke" to Pz("rrafsh", -.07, -.2, .32, .3, .05, .95, -.05, -.98, .1, -.8, -.58, -.15),
    "krejt" to Pz("pese", -.44, -.13, .25, -.52, .12, .84, .05, -.93, .3, -.62, -.76, -.18),
    "vagona" to Pz("rrafsh", .03, -.2, .38, .22, .36, .91, .96, -.1, -.2, -.8, -.58, -.1),
    "phaa0" to Pz("kup", -.12, -.3, .28, .45, -.15, .88, .45, .25, -.85, -.74, -.66, -.2),
    "phaa1" to Pz("pese", -.38, .22, .3, -.42, .86, .28, .28, .22, .93, -.75, -.62, .05),
    "hapur" to Pz("hapur", -.3, -.26, .26, -.35, .18, .92, .2, .95, -.15, -.68, -.72, -.25),
    "kerc" to Pz("gisht", -.21, -.03, .31, .05, .95, .25, .93, -.05, .3, -.6, -.8, -.1),
    "hedh" to Pz("hapur", -.13, -.1, .3, .5, .2, .84, .25, -.95, .08, -.78, -.58, -.15),
    "jashte" to Pz("gisht", -.36, .02, .3, -.7, .16, .7, .22, -.95, .2, -.6, -.79, -.1),
    "fshij" to Pz("hapur", -.1, -.12, .33, .62, .05, .78, -.05, -.99, .05, -.8, -.58, -.12),
    "fshij2" to Pz("hapur", -.36, -.08, .27, -.3, .1, .95, .05, -.99, .1, -.66, -.74, -.18))
private val FY: Map<String, Map<String, Double>> = mapOf("a" to mapOf("browUp" to .55, "smile" to .35), "b" to mapOf("browUp" to .75, "wide" to .28, "smile" to .15), "c" to mapOf("browUp" to .9, "frown" to .3, "squint" to .1), "d" to mapOf("browUp" to .75, "squint" to .35, "smile" to .25), "e" to mapOf("browUp" to 1.0, "wide" to .6, "smile" to .35), "f" to mapOf("browUp" to .6, "squint" to .25, "smile" to .4), "g" to mapOf("browUp" to 1.0, "wide" to .7, "smile" to .55), "m" to mapOf("smile" to .85, "browUp" to .4, "squint" to .2), "p" to mapOf("smile" to .4, "browUp" to .7), "n" to mapOf("browDown" to .75, "frown" to .35, "sneer" to .3, "squint" to .2), "z" to mapOf("browDown" to .95, "frown" to .3, "sneer" to .55, "upUp" to .25, "wide" to .25), "s" to mapOf("browUp" to .9, "browDown" to .2, "frown" to .45, "wide" to .3, "sneer" to .2))
/** Një çast i tregimit: sekonda e zërit; dora e djathtë dhe e majta (null: si më parë, "": e lëshuar); zhvendosja; trupi [kthimi, përpara, anash, supet, koka poshtë, anash, e pjerrët]; fytyra; w shpejtësia e dorës; sy ku shikon; tund koka; vl vala. */
class Cast(val t: Double, val r: String?, val l: String?, val D: DoubleArray?, val b: DoubleArray? = null, val f: String? = null, val w: Double = 15.0, val sy: String? = null, val tund: Double = Double.NaN, val vl: Double = .0)
private val TR = arrayOf(
    Cast(-.05, "prane", "", d(.0, .0, .0), d(.0, .04, .02, .0, .0, .0, .04), "a"), Cast(.1, "zemer", null, d(.0, .0, .0), d(.02, .05, .02, .0, .05, .0, .05)),
    Cast(.33, null, null, d(.0, .005, .035)), Cast(.45, null, null, d(.0, .0, .0)),
    Cast(.67, null, null, d(-.01, .005, .045)), Cast(.8, null, null, d(.0, .0, .0), d(.04, .08, .03, .02, .12, .0, .05)),
    Cast(1.28, "rri", null, d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "a"), Cast(1.58, "tre", null, d(.0, .0, .0), d(.02, .02, .0, .0, -.04, .0, .0), "b"),
    Cast(1.78, null, null, d(.02, -.02, .055), d(.04, .05, .0, .0, .09, .0, .0)), Cast(1.93, null, null, d(.0, .0, .0), d(.02, .02, .0, .0, -.02, .0, .0)),
    Cast(2.02, null, null, d(.02, -.02, .055), d(.04, .05, .0, .0, .09, .0, .0)), Cast(2.14, null, null, d(.0, .0, .0)),
    Cast(2.22, null, null, d(.01, -.015, .04)), Cast(2.38, "poshte", null, d(.0, .0, .0), d(.0, .04, .0, .0, .0, .0, .03)),
    Cast(2.52, null, null, d(.0, -.055, .03), d(.02, .07, .0, .0, .12, .0, .03)), Cast(2.68, null, null, d(.0, .0, .0)),
    Cast(2.84, null, null, d(.0, -.05, .03)), Cast(3.1, "rri", null, d(.0, .0, .0), d(.0, .01, .0, .0, .0, .0, .0)),
    Cast(3.38, "supet", "supet", d(.0, .0, .0), d(.0, -.01, -.05, .14, -.03, .0, .13), "c"), Cast(3.7, null, null, d(.0, -.035, .02), d(.0, .01, -.05, .1, .06, .0, .13)),
    Cast(4.0, "rruga1", "", d(.0, .0, .0), d(-.08, .02, -.02, .0, .0, .0, .04), "a"), Cast(4.13, "rruga2", null, d(.0, .0, .0), d(.12, .06, .02, .0, .04, .0, .0), w = 9.0),
    Cast(4.62, null, null, d(.03, .03, .02), d(.12, .07, .02, .0, .1, .0, .0)), Cast(5.08, "larg", null, d(.0, .0, .0), d(-.1, -.04, -.03, .0, -.1, .0, -.07), "d", 13.0),
    Cast(5.46, null, null, d(-.02, .035, .05)), Cast(5.66, null, null, d(.0, .0, .0)),
    Cast(5.96, "anije1", null, d(.0, .0, .0), d(.0, .03, .0, .0, .0, .0, .05), "f"), Cast(6.26, "anije2", null, d(.0, .0, .0), d(.1, .05, .04, .0, .05, .0, .08), w = 7.0, vl = 1.0),
    Cast(6.86, "lart", null, d(.0, .0, .0), d(.0, -.06, -.03, .05, -.06, .0, -.04), "e", 10.5, "lart"), Cast(7.34, null, null, d(.0, .05, .03), d(.02, -.03, -.03, .05, .02, .0, .0), sy = ""),
    Cast(7.52, null, null, d(.0, .0, .0)), Cast(7.68, null, null, d(.0, .055, .03), d(.02, .0, -.03, .05, .1, .0, .0)),
    Cast(7.86, null, null, d(.0, .01, .0)), Cast(8.1, "rri", null, d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "a", 7.5),
    Cast(8.58, "ja", null, d(.0, .03, -.02), d(.06, .08, .02, .0, .03, .0, .05), "f", 14.0, "ja"), Cast(8.74, null, null, d(.0, -.04, .02), d(.04, .1, .02, .0, .12, .0, .05)),
    Cast(8.85, null, null, d(.0, .01, .0)), Cast(8.94, null, null, d(.0, -.045, .02), sy = ""),
    Cast(9.16, "kuti", "kuti", d(.03, .03, .0), d(.02, .05, .0, .0, .0, .0, .0), "b"), Cast(9.34, null, null, d(.03, -.035, .02), d(.02, .08, .0, .0, .1, .0, .0)),
    Cast(9.52, null, null, d(.02, .015, .0)), Cast(9.62, null, null, d(.02, -.03, .02)),
    Cast(9.84, null, null, d(-.1, .03, .0, 1.0), d(-.06, .05, -.02, .0, .0, .0, -.04)), Cast(9.98, null, null, d(-.11, -.045, .02, 1.0), d(-.06, .08, -.02, .0, .11, .0, -.04)),
    Cast(10.42, "rri", "", d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "a"), Cast(10.92, "treni1", null, d(.0, .0, .0), d(-.06, .02, .0, .0, -.03, .0, .0), "e"),
    Cast(11.12, "treni2", null, d(.0, .0, .0), d(.08, .1, .02, .0, .08, .0, .04), w = 11.0), Cast(11.5, null, null, d(.01, .02, .01)),
    Cast(11.86, null, null, d(-.02, -.01, -.05), d(.04, .08, .02, .03, -.02, .0, .09)), Cast(12.18, "bashke", "bashke", d(.0, .0, .0), d(.0, .05, .0, .0, .06, .0, .0), "d"),
    Cast(12.44, "krejt", "krejt", d(.0, .0, .0), d(.0, -.03, .0, .03, -.05, .0, .0), w = 11.0, tund = .07), Cast(12.86, null, null, d(.0, -.045, .0), d(.0, .01, .0, .0, .06, .0, .0)),
    Cast(13.12, null, null, d(.0, -.01, .0)), Cast(13.3, "vagona", "", d(.0, .03, .0), d(.08, .03, .02, .0, .0, .0, .03), "b", tund = .0),
    Cast(13.48, null, null, d(.0, -.045, .0), d(.08, .06, .02, .0, .09, .0, .03)), Cast(13.72, null, null, d(-.1, .045, .0), d(.02, .03, .0, .0, .0, .0, .0)),
    Cast(13.9, null, null, d(-.1, -.045, .0), d(.02, .06, .0, .0, .09, .0, .0)), Cast(14.1, null, null, d(-.2, .045, -.01), d(-.05, .03, -.02, .0, .0, .0, -.03)),
    Cast(14.26, null, null, d(-.2, -.045, -.01), d(-.05, .06, -.02, .0, .09, .0, -.03)), Cast(14.44, null, null, d(-.28, .02, -.03)),
    Cast(14.6, "phaa0", null, d(.0, .0, .0), d(.04, .08, .02, .0, .08, .0, .02), "e"), Cast(14.84, "phaa1", "hapur", d(.0, .0, .0), d(-.08, -.09, -.05, .08, -.17, .0, -.12), "g", 18.0),
    Cast(15.16, null, null, d(-.02, -.04, .02), w = 12.0, tund = .06), Cast(15.48, null, null, d(-.03, -.1, .02), d(-.04, -.03, -.03, .03, -.05, .0, -.08))
)
/** Strategi në live: telefoni është në të djathtën, flet vetëm e majta. Me djalin flet me të mirë, pastaj nervozohet me dikë në telefon. */
val LIVE = arrayOf(
    Cast(-.05, null, "", d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "a"), Cast(1.05, null, null, null, d(-.1, .02, .0, .0, .0, .0, -.04)), Cast(2.62, null, null, null, d(-.24, .03, .02, .0, -.04, .0, -.05), "m"),
    Cast(2.98, null, null, null, d(-.24, .05, .02, .0, .12, .0, -.05)), Cast(3.22, null, null, null, d(-.24, .03, .02, .0, -.02, .0, -.05)), Cast(3.95, null, null, null, d(-.24, .06, .02, .0, .14, .0, -.03)),
    Cast(4.25, null, null, null, d(-.24, .03, .02, .0, .0, .0, -.05)), Cast(4.7, null, null, null, d(-.24, .04, .02, .0, .07, .0, -.09)), Cast(5.18, null, null, null, d(-.24, .02, .03, .03, -.05, .0, -.12), "p"),
    Cast(6.02, null, null, null, d(.0, .04, .0, .0, .02, .0, .0), "n"), Cast(6.24, null, "kerc", d(.0, .0, .0), d(.03, .08, .0, .03, .05, .0, .03), "z", 14.0, tund = .05), Cast(6.52, null, null, d(.0, -.045, .04)),
    Cast(6.7, null, null, d(.0, .02, -.02)), Cast(6.88, null, null, d(.0, -.045, .04), d(.03, .1, .0, .03, .1, .0, .03)), Cast(7.06, null, null, d(.0, .02, -.02)),
    Cast(7.24, null, null, d(.0, -.045, .04)), Cast(7.62, null, "rri", d(.0, .0, .0), d(.0, .03, .0, .0, .0, .0, .0), "n", 9.0, tund = .0), Cast(8.02, null, "hapur", d(.0, .0, .0), d(.05, .04, .0, .05, -.04, .0, .05), "z"),
    Cast(8.4, null, null, d(.0, -.05, .03), d(.05, .07, .0, .03, .08, .0, .05)), Cast(8.72, null, null, d(.0, .0, .0)), Cast(9.04, null, null, d(.0, -.05, .03), d(.04, .08, .0, .02, .09, .0, .03)),
    Cast(9.36, null, null, d(.0, .0, .0)), Cast(9.7, null, "kerc", d(.0, .0, .0), d(.02, .09, .0, .0, .05, .0, .0), tund = .05), Cast(10.02, null, null, d(.0, -.05, .04)),
    Cast(10.22, null, null, d(.0, .02, -.02)), Cast(10.44, null, null, d(.0, -.05, .04)), Cast(10.85, null, "rri", d(.0, .0, .0), d(.0, .03, .0, .0, .0, .0, .0), "n", 9.0, tund = .0),
    Cast(11.5, null, "fshij", d(.0, .0, .0), d(-.04, .05, .0, .0, .02, .0, .0), "z"), Cast(11.8, null, "fshij2", d(.0, .0, .0), d(.08, .05, .0, .02, .07, .0, .03), w = 16.0), Cast(12.3, null, "fshij", d(.0, .0, .0), d(-.02, .05, .0, .0, .02, .0, .0)),
    Cast(12.66, null, "fshij2", d(.0, .0, .0), d(.08, .06, .0, .02, .08, .0, .03), w = 16.0), Cast(13.25, null, "kerc", d(.0, .0, .0), d(.02, .07, .0, .0, .06, .0, .0), w = 16.0, tund = .05), Cast(13.5, null, null, d(.0, -.05, .04)),
    Cast(13.7, null, null, d(.0, .02, -.02)), Cast(14.1, null, "rri", d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "n", 9.0, tund = .0), Cast(14.84, null, "kerc", d(.0, .0, .0), d(.03, .06, .0, .02, .02, .0, .03), "z", 9.0, tund = .05),
    Cast(15.14, null, null, d(.0, -.05, .04), d(.03, .08, .0, .02, .1, .0, .03)), Cast(15.36, null, null, d(.0, .02, -.02)), Cast(15.62, null, null, d(.0, -.05, .04)),
    Cast(15.86, null, "hapur", d(.0, .0, .0), d(.06, .05, .0, .05, -.03, .0, .05)), Cast(16.18, null, null, d(.0, -.05, .03), d(.06, .08, .0, .03, .09, .0, .05)), Cast(16.5, null, null, d(.0, .0, .0)),
    Cast(16.8, null, null, d(.0, -.05, .03)), Cast(17.1, null, "rri", d(.0, .0, .0), d(.0, .03, .0, .0, .0, .0, .0), "n", 9.0, tund = .0), Cast(17.34, null, "fshij", d(.0, .0, .0), d(-.05, .05, .0, .0, .02, .0, .0), "z"),
    Cast(17.58, null, "fshij2", d(.0, .0, .0), d(.08, .05, .0, .02, .09, .0, .03), w = 17.0), Cast(17.96, null, "fshij", d(.0, .03, .0), d(-.03, .05, .0, .0, .02, .0, .0)), Cast(18.22, null, "fshij2", d(.0, .03, .0), d(.09, .05, .0, .02, .09, .0, .03), w = 17.0),
    Cast(18.62, null, "fshij", d(.0, .06, .0), d(-.03, .05, .0, .0, .02, .0, .0)), Cast(18.9, null, "fshij2", d(-.05, .06, .0), d(.12, .04, .0, .03, .06, .0, .05), w = 17.0), Cast(19.55, null, "rri", d(.0, .0, .0), d(.0, .03, .0, .0, .0, .0, .0), "n", 9.0),
    Cast(19.78, null, "hapur", d(.0, .0, .0), d(.05, .05, .0, .04, .0, .0, .04), "z"), Cast(20.1, null, null, d(.0, -.05, .03), d(.05, .08, .0, .03, .1, .0, .04)), Cast(20.45, null, null, d(.0, .0, .0)),
    Cast(20.72, null, "poshte", d(-.1, .0, -.03), d(.06, .09, .0, .0, .06, .0, .04), w = 13.0), Cast(20.98, null, null, d(-.1, -.06, .0), d(.06, .11, .0, .0, .13, .0, .04)), Cast(21.24, null, null, d(-.1, .0, -.03)),
    Cast(21.5, null, null, d(-.1, -.06, .0)), Cast(21.95, null, "rri", d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "n", 9.0), Cast(22.7, null, "supet", d(.0, .0, .0), d(.06, -.02, .04, .14, -.05, .0, .14), "s", 13.0),
    Cast(23.1, null, null, d(.0, -.035, .02), d(.06, .0, .04, .12, .05, .0, .14)), Cast(23.55, null, "kerc", d(.0, .0, .0), d(.02, .07, .0, .0, .08, .0, .0), "z", tund = .05), Cast(23.86, null, null, d(.0, -.05, .04)),
    Cast(24.08, null, null, d(.0, .02, -.02)), Cast(24.34, null, null, d(.0, -.05, .04), d(.02, .09, .0, .0, .11, .0, .0)), Cast(24.6, null, null, d(.0, .02, -.02)),
    Cast(24.86, null, null, d(.0, -.05, .04)), Cast(25.2, null, "fshij", d(.0, .0, .0), d(-.04, .06, .0, .0, .03, .0, .0), tund = .0), Cast(25.48, null, "fshij2", d(.0, .0, .0), d(.08, .06, .0, .02, .09, .0, .03), w = 16.0),
    Cast(25.92, null, "poshte", d(-.1, .0, -.03), d(.06, .09, .0, .0, .05, .0, .04)), Cast(26.18, null, null, d(-.1, -.06, .0), d(.06, .11, .0, .0, .12, .0, .04)), Cast(26.62, null, "rri", d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "n", 9.0),
    Cast(27.14, null, "hedh", d(.0, .0, .0), d(-.08, .03, .0, .0, -.04, .0, -.03), "z", 13.0), Cast(27.4, null, "jashte", d(.0, .0, .0), d(.16, .02, .02, .03, .05, .0, .05), w = 19.0), Cast(27.86, null, null, d(.03, .0, -.03)),
    Cast(28.04, null, null, d(-.03, .01, .02), d(.16, .04, .02, .03, .1, .0, .05)), Cast(28.52, null, "kerc", d(.0, .0, .0), d(.02, .08, .0, .0, .06, .0, .0), tund = .05), Cast(28.8, null, null, d(.0, -.05, .04)),
    Cast(29.0, null, null, d(.0, .02, -.02)), Cast(29.24, null, null, d(.0, -.05, .04)), Cast(29.6, null, "rri", d(.0, .0, .0), d(.0, .03, .0, .0, .0, .0, .0), "n", 9.0, tund = .0),
    Cast(29.86, null, "fshij", d(.0, .0, .0), d(-.04, .05, .0, .0, .02, .0, .0), "z"), Cast(30.14, null, "fshij2", d(.0, .0, .0), d(.08, .05, .0, .02, .09, .0, .03), w = 16.0), Cast(30.6, null, "hapur", d(.0, .0, .0), d(.05, .04, .0, .05, -.02, .0, .05)),
    Cast(30.9, null, null, d(.0, -.05, .03), d(.05, .07, .0, .03, .08, .0, .05)), Cast(31.24, null, "hedh", d(.0, .0, .0), d(-.08, .03, .0, .0, -.04, .0, -.03), w = 11.0), Cast(31.76, null, "jashte", d(.0, .0, .0), d(.16, .02, .02, .03, .05, .0, .05), w = 19.0),
    Cast(32.2, null, null, d(.03, .0, -.03)), Cast(32.4, null, null, d(-.03, .01, .02), d(.16, .04, .02, .03, .1, .0, .05)), Cast(32.86, null, "poshte", d(-.1, .0, -.03), d(.05, .09, .0, .0, .05, .0, .03)),
    Cast(33.1, null, null, d(-.1, -.06, .0), d(.05, .11, .0, .0, .12, .0, .03)), Cast(33.45, null, "fshij", d(.0, .0, .0), d(-.05, .04, .0, .0, .0, .0, .0), "n"), Cast(33.92, null, "fshij2", d(-.06, .04, .0), d(.14, .03, .0, .03, .04, .0, .05), "z", 12.0),
    Cast(34.6, null, "supet", d(.0, .0, .0), d(.04, .0, .03, .1, .02, .0, .1), "s"), Cast(35.1, null, "rri", d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "n", 9.0), Cast(35.6, null, "hedh", d(.0, .0, .0), d(-.08, .03, .0, .0, -.04, .0, -.03), "z", 13.0),
    Cast(35.94, null, "jashte", d(.0, .0, .0), d(.16, .02, .02, .03, .05, .0, .05), w = 19.0), Cast(36.36, null, null, d(.03, .0, -.03)), Cast(36.56, null, null, d(-.03, .01, .02), d(.16, .04, .02, .03, .1, .0, .05)),
    Cast(37.0, null, "kerc", d(.0, .0, .0), d(.02, .08, .0, .0, .07, .0, .0), tund = .05), Cast(37.26, null, null, d(.0, -.05, .04)), Cast(37.46, null, null, d(.0, .02, -.02)),
    Cast(37.7, null, null, d(.0, -.05, .04)), Cast(38.1, null, "rri", d(.0, .0, .0), d(.0, .02, .0, .0, .0, .0, .0), "n", 8.0, tund = .0)
)
/** Fëmijët e tij sa flet ai: sekonda, cili (0 djali, 1 vajza), ku shikon (b babai, v njëri-tjetri, l lojtari, r rruga), fytyra, veshët (1 i mbulon, 0 i lëshon), trupi. */
class Fem(@JvmField val t: Double, @JvmField val i: Int, @JvmField val s: Char? = null, @JvmField val f: String? = null, @JvmField val m: Int = -1, @JvmField val b: DoubleArray? = null)
private val Tb = d(.24, .02, .0, .0, .0, .0, .0); private val Tm = d(.06, .06, .0, .1, .1, .0, .0); private val T0 = d(.0, .02, .0, .0, .0, .0, .0); private val Tr = d(.12, .01, .0, .1, .02, .0, .12)
val FEM = arrayOf(
    Fem(.0, 0, 'r', "q", b = T0), Fem(.0, 1, 'r', "q", b = T0), Fem(.55, 0, 'b', "b", b = Tb), Fem(1.25, 1, 'b', "q", b = d(.12, .02, .0, .0, .0, .0, .0)), Fem(3.4, 1, 'r'),
    Fem(4.9, 1, 'b', "b"), Fem(6.28, 0, 'b', "h", b = d(.16, -.04, .0, .05, .0, .0, .0)), Fem(6.46, 1, 'b', "h", b = d(.16, -.04, .0, .05, .0, .0, .0)), Fem(6.86, 0, 'v'), Fem(7.02, 0, f = "m", m = 1, b = Tm),
    Fem(7.3, 1, 'v'), Fem(7.46, 1, f = "m", m = 1, b = Tm), Fem(8.5, 0, 'b'), Fem(9.1, 1, 'b'), Fem(9.95, 0, 'v'),
    Fem(10.3, 1, 'v'), Fem(10.75, 0, 'r'), Fem(10.95, 1, 'r'), Fem(12.6, 0, 'b', "t", 0, Tb), Fem(13.6, 1, 'b', "t", 0, Tb),
    Fem(15.0, 0, 'l', "t", b = Tr), Fem(15.7, 1, 'l'), Fem(16.3, 0, 'v', "q", b = T0), Fem(16.75, 1, 'v', "q"), Fem(17.4, 0, 'b', "h", b = Tb),
    Fem(17.75, 0, f = "m", m = 1, b = Tm), Fem(17.95, 1, 'b', "h", b = Tb), Fem(18.35, 1, f = "m", m = 1, b = Tm), Fem(19.8, 0, 'l'), Fem(20.6, 1, 'v'),
    Fem(21.4, 0, 'v'), Fem(22.75, 0, 'b', "h", 0, Tb), Fem(23.05, 1, 'b', "h", 0, Tb), Fem(24.2, 0, f = "m", m = 1, b = Tm), Fem(24.55, 1, f = "m", m = 1, b = Tm),
    Fem(25.6, 1, 'l'), Fem(26.75, 0, 'v', "k", 0, T0), Fem(27.0, 1, 'v', "k", 0, T0), Fem(28.2, 0, 'b', "t", b = Tb), Fem(28.6, 1, 'l', "q", b = Tr),
    Fem(29.8, 1, 'b', "m", 1, Tm), Fem(30.6, 0, 'l', "t", b = Tr), Fem(31.8, 0, 'b', "m", 1, Tm), Fem(33.0, 1, 'v'), Fem(34.2, 1, 'b', "t", 0, Tb),
    Fem(34.6, 0, 'v', "k", 0, T0), Fem(35.2, 1, 'v', "k", b = T0), Fem(36.0, 0, 'b', "m", 1, Tm), Fem(36.25, 1, 'b', "m", 1, Tm), Fem(38.25, 0, 'l', "q", 0, T0),
    Fem(38.4, 1, 'l', "q", 0, T0)
)
/** fytyrat e tyre: q të qetë, b buzëqeshin, h habiten, m shtrëngojnë sytë, t të trishtuar, k qeshin */
val FF: Map<String, Map<String, Double>> = mapOf("q" to mapOf("smile" to .35, "browUp" to .15), "b" to mapOf("smile" to .95, "browUp" to .35, "squint" to .3), "h" to mapOf("browUp" to 1.0, "wide" to .9, "jaw" to .13, "frown" to .15), "m" to mapOf("squint" to 1.0, "browDown" to .5, "frown" to .85, "stretch" to .35, "blink" to .42), "t" to mapOf("browUp" to .9, "frown" to .8), "k" to mapOf("smile" to 1.35, "squint" to .8, "browUp" to .3))

/** Cima i tregon shokut q (ose Strategi në live): duart, trupi, koka e fytyra ndjekin sekondat e zërit sipas listës ra. */
class Tregimi(private val p: Actor, private val q: Actor, private val ra: Array<Cast> = TR) { private val d = duart(p); @JvmField val B = Trupi(p); private val y = d[1].u0.y
    private class Krah(@JvmField val h: Dora) { @JvmField val s = -h.s; @JvmField val c = Sust(3, 15.0, .74); @JvmField val o = Sust(9, 12.5, .84); @JvmField val f = Sust(21, 15.0, .92); @JvmField var z: String? = null; @JvmField var D = d(.0, .0, .0); @JvmField var on = false; @JvmField val tr: Gishta = Array(5) { GI0["qete"]!![it].copyOf() }
        @JvmField val G = Poza("Spine2", V(.0, .0, .0), V(.0, .0, 1.0), V(h.s, .0, .0), V(h.s, -1.0, .0), null, "tr"); init { h.GI["tr"] = tr } }
    private val H = arrayOf(Krah(d[0]), Krah(d[1])); private var on = false; private var i = 0; private var k = 1.0; private var e = .0; private var es = .0; private var vl = .0; private var vT = .0; private var t0 = .0; private var sy: String? = null; private var mj = true; private val S = Vector3(); private val _t = Vector3(); @JvmField var fytyra: Map<String, Double>? = null
    private fun vendos(a: Krah, nis: Boolean = false) { val z = PZ[a.z]!!.a; val s = a.s; val r = PZ["rri"]!!.a; val u = a.D.size > 3; val C = d((r[0] + (z[0] + (if (u) .0 else a.D[0]) - r[0]) * k) * s + (if (u) a.D[0] * k else .0), y + r[1] + (z[1] + a.D[1] - r[1]) * k, r[2] + (z[2] + a.D[2] - r[2]) * k); val O = DoubleArray(9) { j -> if (j % 3 != 0) z[3 + j] else z[3 + j] * s }; val f = a.h.GI[PZ[a.z]!!.g]!!.flatMap { it.asList() }.toDoubleArray()
        if (nis) { a.c.nis(C); a.o.nis(O); a.f.nis(f) } else { C.copyInto(a.c.T); O.copyInto(a.o.T); f.copyInto(a.f.T) } }
    private fun hap(K: Cast) { for (j in 0..1) { val a = H[j]; var z = if (j == 0) K.l else K.r; if (j == 0 && !mj && z != null) z = ""
            if (z == "") { if (a.on) { a.on = false; a.h.shko(QETE, .55) }; a.z = null } else if (z != null) { a.z = z; a.D = d(.0, .0, .0) }; if (a.z == null) continue; if (K.D != null) a.D = K.D; val ri = !a.on; vendos(a, ri); if (ri) { a.on = true; a.h.shko(a.G, if (j == 1) .5 else .42) } }
        if (K.b != null) B.vendos(K.b); if (K.f != null) fytyra = FY[K.f]; vl = K.vl; for (a in H) a.c.w = K.w; if (K.sy != null) sy = K.sy.ifEmpty { null }; if (!K.tund.isNaN()) B.tund(K.tund) }
    init { d.para.add { dt -> t0 += dt; vT += (vl - vT) * (1 - exp(-dt * 6)); B.goditje = if (on) .055 * (e - es) else .0
        for (n in 0..1) { val a = H[n]; a.c.hap(dt); a.o.hap(dt); a.f.hap(dt); val c = a.c.x; val o = a.o.x; val G = a.G; val g = (e - es) * k * (if (a.z == "zemer") .15 else 1.0); G.c!!.set(c[0] + .004 * sin(t0 * 2.3 + n), c[1] - .022 * g + .005 * sin(t0 * 3.1 + n * 2) + .020 * vT * sin(t0 * 13), c[2] + .014 * g)
            // drejtimet jepen për gjoksin; bërryli për rrënjën, prandaj kthehet bashkë me trupin
            G.F!!.set(o[0], o[1] + .10 * vT * sin(t0 * 13 - 1), o[2]).normalize(); G.N!!.set(o[3], o[4], o[5]).normalize(); val t = B.kthimi; val cs = cos(t); val sn = sin(t); G.pole!!.set(o[6] * cs + o[8] * sn, o[7], -o[6] * sn + o[8] * cs); var m = 0; for (r in a.tr) for (j in r.indices) r[j] = a.f.x[m++] } } }
    fun nis() { on = true; i = 0; sy = null; k = 1.0; B.nis() }
    /** t: sekonda e zërit; a: forca e zërit (0–9, 25 herë në sekondë) */
    fun fol(t: Double, dt: Double, a: String?) { if (!on) return; val g = (a?.getOrNull(max(0, ((t + .05) * 25).toInt()))?.digitToIntOrNull() ?: 0) / 9.0; e += (g - e) * (1 - exp(-dt * (if (g > e) 26 else 10))); es += (e - es) * (1 - exp(-dt * 3)); while (i < ra.size && t + .06 >= ra[i].t) hap(ra[i++]) }
    /** ku shikon: null shoku; "lart" mbi kokën e shokut (sa i lartë është), "ja" aty ku tregon gishti */
    fun syte(): Vector3? { if (!on || sy == null) return null; if (sy == "lart") { q.B("Head").getWorldPosition(S); S.y += .62 } else { H[1].h.Hb.getWorldPosition(S); S.addScaledVector(_t.copy(H[1].G.F!!).applyQuaternion(p.root.quaternion), .3) }; return S }
    fun majta(x: Boolean) { mj = x; val a = H[0]; if (!x && a.on) { a.on = false; a.z = null; a.h.shko(QETE, .35) } }
    fun ngusht(x: Double) { k = x; for (a in H) if (a.on && a.z != null) vendos(a) }
    fun baza(x: Double) { val c = B.b.T[0] - B.ba; B.ba = x; B.b.T[0] = x + c }
    fun ul() { if (!on) return; on = false; e = .0; es = .0; vl = .0; sy = null; B.tund(.0); B.vendos(); for (a in H) if (a.on) { a.on = false; a.z = null; a.h.shko(QETE, .7) } }
    fun fund() { ul(); B.ul() } }

/** Babai dhe vajza ecin dorë për dore: pëllëmbët takohen mes tyre, secili krah e gjen vetë rrugën. */
class PerDore(private val p: Actor, private val k: Actor) { private val A = duart(p)[0]; private val B = duart(k)[1]; private val y = B.u0.y - .115; private val C1 = Vector3(); private val C2 = Vector3(); private var on = false
    private fun mes(C: Vector3, z: Double): Vector3 { val a = p.root.position; val b = k.root.position; return C.set(a.x + (b.x - a.x) * .57, y + .006 * sin(p.t * 10.4), (a.z + b.z) / 2 + .10 + .02 * sin(p.t * 5.2) + z) }
    private val G1 = Poza(null, null, n1(.12, -.95, .28), n1(.25, .05, -.96), V(.35, -.1, -.95), "pal", "kup") { mes(C1, .010) }; private val G2 = Poza(null, null, n1(-.92, -.15, .35), n1(.30, -.05, .95), V(-.35, -.75, -.55), "pal", "kup") { mes(C2, -.010) }
    fun mbaj(u: Double = .01) { on = true; A.shko(G1, u); B.shko(G2, u) }
    fun lesho(u: Double = .5) { if (!on) return; on = false; if (A.k === G1) A.shko(QETE, u); if (B.k === G2) B.shko(QETE, u) } }

/** Fëmija i mbulon veshët: pëllëmbët mbi veshë, gishtat lart e prapa, bërrylat përpara. */
class Veshet(p: Actor) { private val d = duart(p); private var on = false; private val K: List<Poza>
    init { val y = Vector3().setFromMatrixPosition(p.lind("LEye")).y; val X = d(.0, .0); for (q in p.h.parts) if (q.k == "head" || q.k == "opacity") { val P = q.g.position; for (i in 0 until q.g.n) { val x = P[i * 3].toDouble(); val z = P[i * 3 + 2]; if (abs(P[i * 3 + 1] - y) < .03 && z > -.045 && z < .03) { val s = if (x > 0) 0 else 1; X[s] = max(X[s], abs(x)) } } }
        K = d.d.mapIndexed { i, h -> Poza("Head", V(h.s * (X[i] + .005), y - .004, .010), n1(-h.s * .10, .80, -.58), n1(-h.s, -.04, .06), V(h.s * .62, -.62, .48), "pal", "hapur") } }
    fun mbulo(u: Double = .42) { if (on) return; on = true; d[0].shko(K[0], u, .03); d[1].shko(K[1], u * 1.12, .03) }
    fun lesho(u: Double = .6) { if (!on) return; on = false; d.d.forEachIndexed { i, h -> if (h.k === K[i]) h.shko(QETE, u) } } }
