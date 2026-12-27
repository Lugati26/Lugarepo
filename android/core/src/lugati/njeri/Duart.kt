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
    private val U = p.B(pre + "UpperArm"); private val F_ = p.B(pre + "Forearm"); private val Hb = p.B(hN); @JvmField val u0 = at(pre + "UpperArm"); private val e0 = at(pre + "Forearm"); private val L1 = u0.distanceTo(e0); private val L2 = e0.distanceTo(h0)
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

/** krahu i djathtë kur dikush tregon diçka gjatë ecjes */
class Tregimi(p: Actor) { private val d = duart(p); private val R = d[1]; private var t = .0; private var k = .0; private var kT = .0; private var on = false; private val y = R.u0.y; private val G = Poza(null, V(-.20, y - .34, .27), n1(.42, .30, .86), n1(.52, .82, -.10), V(-.75, -.70, -.25), null, "kup")
    init { d.para.add { dt -> t += dt; k += (kT - k) * (1 - exp(-dt * 7)); if (R.k === G) { val a = sin(t * 5.1) * .6 + sin(t * 8.3 + 1) * .4; G.c!!.set(-.20 - .045 * a * k, y - .36 + .05 * k + .040 * sin(t * 6.4) * k, .26 + .045 * k + .02 * a * k); G.F!!.set(.42 - .22 * a * k, .30 + .22 * sin(t * 6.4 + .6) * k, .86).normalize() } } }
    fun nis() { t = .0; on = true; R.shko(G, .7); d[0].shko(QETE, .5) }
    fun fol(x: Boolean) { kT = if (x) 1.0 else .0 }
    fun ul() { if (!on) return; on = false; kT = .0; for (h in d.d) h.shko(QETE, .6) } }
