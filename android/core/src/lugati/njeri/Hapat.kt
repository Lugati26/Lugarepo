// Hapat e vegjël brenda liftit: këmbët rrinë të ngulura në dysheme, trupi kthehet dhe peshon mbi to.
// Kështu njerëzit afrohen te dera, e mbajnë me trup kur godet zombi dhe pastaj kthehen qetë në vendin e vet.
package lugati.njeri

import lugati.m3.*
import kotlin.math.*

fun ss(a: Double, b: Double, x: Double): Double { val y = cl((x - a) / (b - a), .0, 1.0); return y * y * (3 - 2 * y) }
fun s5(x: Double): Double { val y = cl(x, .0, 1.0); return y * y * y * (y * (6 * y - 15) + 10) }
fun kend(a: Double) = atan2(sin(a), cos(a))
private fun gunga(a: Double, c: Double, b: Double, x: Double) = ss(a, c, x) * (1 - ss(c, b, x))

class Hapat(private val p: Actor, private val zh: ((Actor) -> Unit)? = null) : Ecës {
    private class Hap(val a: Double, val b: Double, val P0: Vector3, val f0: Double, val P1: Vector3, val df: Double, val M: Vector3, val h: Double) { var z = false }
    private class Kemb(val i: Int, val T: Object3D, val C: Object3D, val F: Object3D, val G: Object3D, val l1: Double, val l2: Double, val iT: Quaternion, val iC: Quaternion, val iF: Quaternion, val mj: Vector3) {
        val o = Vector3(); val q = Quaternion(); val qg = Quaternion(); val P = Vector3(); var f = .0; var y = .0; var g = .0; var m = 1.0; val H = ArrayList<Hap>(); var y0 = .0 }
    private class Plan(val x0: Double, val z0: Double, val f0: Double, val x1: Double, val z1: Double, val df: Double, val ta: Double, val tb: Double, val T: Double, var fn: (() -> Unit)?, val tf: Double, val vx: Double, val vz: Double)
    /** o: von vonesa, T zgjatja, n hapat, para këmba e parë, qendr vendi i shputave, fn/tf çka bëhet rrugës, vx/vz shpejtësia që kishte */
    class Os(val von: Double = .0, val T: Double = 1.3, val n: Int = 4, val para: Int = -1, val qendr: Array<DoubleArray>? = null, val fn: (() -> Unit)? = null, val tf: Double = .5, val vx: Double = .0, val vz: Double = .0)

    private val Rr = p.root
    private fun rot(n: String) = Quaternion().setFromRotationMatrix(p.lind(n))
    private fun at(n: String) = Vector3().setFromMatrixPosition(p.lind(n))
    private val K = Array(2) { i -> val e = if (i == 1) "R_" else "L_"; val a = at(e + "Thigh"); val b = at(e + "Calf"); val c = at(e + "Foot"); Kemb(i, p.B(e + "Thigh"), p.B(e + "Calf"), p.B(e + "Foot"), p.B(e + "Toe0"), a.distanceTo(b), b.distanceTo(c), rot(e + "Thigh").invert(), rot(e + "Calf").invert(), rot(e + "Foot").invert(), at(e + "Toe0").sub(c)) }
    private var aktiv = false; private var id = -1; private var t = .0; private var pl: Plan? = null; private var w = .0; private var br = .0; private var brT = .0; private var ul = .0; private var sx = .0; private var sz = .0; private var kr = .0; private var krv = .0; private var fp = Double.NaN; private var kx = .0; private var kv = .0; private var sh = .0; private var shv = .0; private var imp = .0; private var fr = .0; private var pn = .0; private var ed = .0; private var e = 0; private val fr0 = p.breath; private var lk: Vector3? = null; private var sG = 0; private var sN = .0; private var shok: Actor? = null
    private val L = Vector3(); private val D = Vector3(); private val A = Vector3(); private val C0 = Vector3(); private val B0 = Vector3(); private val TT = Vector3(); private val PO = Vector3(); private val HX = Vector3(); private val d1 = Vector3(); private val d2 = Vector3(); private val m = Vector3(); private val q1 = Quaternion(); private val q2 = Quaternion(); private val qT = Quaternion(); private val qC = Quaternion(); private val qF = Quaternion()
    init { // qëndrimi i lirë i shputave siç është te klipi 'idle', në hapësirën e personit
        val n = p.nb; val O = FloatArray(p.A.size); val old = n.map { it.quaternion.clone() }; val r = p.B("Bip01"); val op = r.position.clone(); val c = p.clip("idle")!!; val j = n.size * 4; val k = p.leg * 100 / c.leg; sample(c, .0, O)
        n.forEachIndexed { i, b -> b.quaternion.set(O[i * 4].toDouble(), O[i * 4 + 1].toDouble(), O[i * 4 + 2].toDouble(), O[i * 4 + 3].toDouble()) }; r.position.set(O[j] * k, O[j + 1] * k, O[j + 2] * k); Rr.updateMatrixWorld(true)
        val I = Rr.matrixWorld.clone().invert(); val qr = Rr.getWorldQuaternion(Quaternion()).invert(); for (q in K) { q.o.setFromMatrixPosition(q.F.matrixWorld).applyMatrix4(I); q.F.getWorldQuaternion(q.q).premultiply(qr); q.G.getWorldQuaternion(q.qg).premultiply(qr); q.mj.applyQuaternion(q.q.clone().multiply(q.iF)) }
        n.forEachIndexed { i, b -> b.quaternion.copy(old[i]) }; r.position.copy(op); Rr.updateMatrixWorld(true)
    }
    // vendi i trupit në çastin u të rrugës (0–1)
    private fun rr(t: Double, l: Plan): DoubleArray { val s = cl((t - l.ta) / (l.tb - l.ta), .0, 1.0); val u = s5(s); val h = s * (1 - s).pow(3) * (1 + 3 * s); return doubleArrayOf(l.x0 + (l.x1 - l.x0) * u + l.vx * h, l.z0 + (l.z1 - l.z0) * u + l.vz * h, l.f0 + l.df * u) }
    private fun vend(g: DoubleArray, ox: Double, oz: Double): Vector3 { val c = cos(g[2]); val s = sin(g[2]); return Vector3(g[0] + ox * c + oz * s, .0, g[1] - ox * s + oz * c) }
    // plani: hapat me radhë, secila këmbë bie aty ku trupi do të jetë kur të peshojë mbi të
    private fun shko0(x: Double, z: Double, f: Double, o: Os) {
        val a = o.von; val T = o.T; val n = o.n; val ov = .18; val d = T / (n - (n - 1) * ov); val P = Rr.position; val a0 = doubleArrayOf(P.x, P.z, Rr.rotation.y)
        if (!aktiv) { Rr.updateMatrixWorld(true); w = .0; fp = Double.NaN; sx = .0; sz = .0; kr = .0; krv = .0; kx = .0; kv = .0; sh = .0; shv = .0; imp = .0; for (k in K) { k.P.setFromMatrixPosition(k.F.matrixWorld); k.y0 = max(.0, k.P.y - k.o.y * Rr.scale.x); k.P.setY(.0); k.f = a0[2]; k.y = .0; k.g = .0; k.m = 1.0 } } else for (k in K) k.y0 = k.y
        val ia = if (o.para >= 0) o.para else if (abs(K[0].y0 - K[1].y0) > .015) (if (K[0].y0 > K[1].y0) 0 else 1) else if (kend(f - a0[2]) > 0) 0 else 1 // e para niset këmba që është në ajër, ose ajo e anës nga kthehet
        aktiv = true; p.mv++; id = p.mv; t = .0; val l = Plan(a0[0], a0[1], a0[2], x, z, kend(f - a0[2]), if (o.vz != .0) a else a + .02 * T, a + .98 * T, a + T, o.fn, a + o.tf * T, o.vx * .98 * T, o.vz * .98 * T); pl = l
        val gp = Array(2) { K[it].P.clone() }; val gf = DoubleArray(2) { K[it].f }; for (k in K) k.H.clear()
        for (j in 0 until n) { val i = if (j % 2 == 1) 1 - ia else ia; val k = K[i]; val t0 = a + j * d * (1 - ov); val t1 = t0 + d; val fund = j >= n - 2; val c = o.qendr?.get(i); val g = if (fund) doubleArrayOf(x, z, a0[2] + l.df) else rr((t1 + a + (j + 2) * d * (1 - ov)) / 2, l)
            val P1 = if (fund && c != null) vend(g, c[0], c[1]) else vend(g, k.o.x * (if (fund) 1.0 else 1.2), k.o.z); val f1 = g[2] + (if (fund && c != null) c[2] else .0); val q = vend(rr((t0 + t1) / 2, l), k.o.x * 1.4, k.o.z)
            k.H.add(Hap(t0, t1, gp[i], gf[i], P1, kend(f1 - gf[i]), q.multiplyScalar(2.0).addScaledVector(gp[i], -.5).addScaledVector(P1, -.5), .03 + .035 * min(1.0, gp[i].distanceTo(P1) / .4))); gp[i] = P1; gf[i] = f1 }
    }
    // te dera: tre hapa të shpejtë, këmba e jashtme përpara e tjetra prapa, duart kapin derën (fn) sa të afrohet trupi
    fun mbaj(s: Double, fn: () -> Unit, von: Double = .0, tj: Actor? = null) { val j = if (s > 0) 1 else 0; val a = if (j == 1) -1.0 else 1.0; val q = Array(2) { doubleArrayOf() }; q[j] = doubleArrayOf(a * .115, .13, a * .12); q[1 - j] = doubleArrayOf(-a * .12, -.26, -a * .40); shok = tj; brT = 1.0; if (p.look !== L) { lk = p.look; p.look = L }; sG = 1; sN = rnd(1.2, 2.0); pn = rnd(.0, 9.0); shko0(s * .40, .44, PI, Os(T = rnd(.80, .90), n = 3, von = von, para = j, qendr = q, fn = fn, tf = .46)) }
    // mbrapsht në vend: shtyhet nga dera, kthehet nga mesi i liftit me katër hapa; frika: vetëm zmbrapset
    fun kthehu(s: Double, frika: Boolean = false, von: Double = .0) { val j = if (s > 0) 1 else 0; brT = .0; shok = null; if (frika) shko0(s * .66, .80, PI + s * .35, Os(T = .62, n = 2, para = j, von = von)) else { sG = 2; shko0(s * .60, .62, -s * .75, Os(T = rnd(1.25, 1.45), n = 4, para = j, von = von)) } }
    fun shko(x: Double, z: Double, f: Double, o: Os = Os()) { brT = .0; sG = 0; shok = null; if (p.look === L) p.look = lk; shko0(x, z, f, o) }
    fun liro() { if (!aktiv) return; id = -1; brT = .0; if (p.look === L) p.look = lk }
    val on get() = aktiv
    val mbaroi get() = pl == null
    override fun para(dt: Double) { if (!aktiv) return; ed += dt
        if (p.mv != id) { pl = null; brT = .0; if (p.look === L) p.look = lk; w -= dt / .16; if (w <= 0) { aktiv = false; w = .0; br = .0; p.breath = fr0 }; return }
        if (pl != null || brT != .0) w = min(1.0, w + dt / .10)
        val l = pl
        if (l != null) { t += dt; val g = rr(t, l); Rr.position.x = g[0]; Rr.position.z = g[1]; Rr.rotation.y = g[2]; if (l.fn != null && t >= l.tf) { val f = l.fn!!; l.fn = null; f() }
            for (k in K) { k.m = 1.0; k.y = .0; k.g = .0; for (h in k.H) { if (t < h.a) break; val s = (t - h.a) / (h.b - h.a); if (s >= 1) { k.P.copy(h.P1); k.f = h.f0 + h.df; if (!h.z) { h.z = true; zh?.invoke(p) }; continue }; val u = ss(.14, .93, s); val v = 1 - u; k.P.copy(h.P0).multiplyScalar(v * v).addScaledVector(h.M, 2 * u * v).addScaledVector(h.P1, u * u); k.f = h.f0 + h.df * ss(.08, .94, s); k.y = h.h * sin(PI * ss(.10, .97, s)); k.g = .50 * gunga(.0, .28, .66, s) - .10 * gunga(.55, .80, 1.0, s); k.m = 1 - gunga(.0, .35, 1.0, s) * .96 }; if (k.y0 != .0 && t < .16) k.y += k.y0 * (1 - ss(.0, .16, t)) }
            if (t >= l.T) { if (pl === l) pl = null; if (brT == .0 && sG == 2) sG = 0 } }
        else if (brT == .0) { w -= dt / .28; if (w <= 0 && abs(kr) < .004 && br < .004) { aktiv = false; w = .0; br = .0; p.breath = fr0; if (p.look === L) p.look = lk } else w = max(.0, w) }
        // sytë: te dera sa e mban, me ndonjë shikim te shoku; kur kthehet, koka shkon para trupit
        if (p.look === L) { val f = Rr.rotation.y; val q = pl; if (sG == 2 && q != null) { val u = s5((t + .34 - q.ta) / (q.tb - q.ta)); val a = q.f0 + q.df * u; L.set(Rr.position.x + sin(a) * 1.3, 1.36 + .2 * u, Rr.position.z + cos(a) * 1.3); if (t > q.T * .72) p.look = lk }
            else if (sG == 1) { val s = if (Rr.position.x > 0) 1.0 else -1.0; val sk = shok; sN -= dt; if (sN < 0) { e = if (e != 0) 0 else if (R.r() < .55 && sk != null && !sk.gone) 1 else 2; sN = if (e != 0) rnd(.5, .9) else rnd(1.4, 2.8) }; if (e == 1 && sk != null && !sk.gone && pl == null) sk.B("Head").getWorldPosition(L) else L.set(s * (if (e == 2) .30 else .13), if (e == 2) 1.62 else 1.40, -.07) } } }
    override fun trup(dt: Double) { if (!aktiv) return; val P = Rr.position; val f = Rr.rotation.y; val cs = cos(f); val sn = sin(f); val sc = Rr.scale.x; val N = max(1, ceil(dt / .009).toInt()); val h = dt / N
        br += (brT - br) * (1 - exp(-dt * (if (brT != .0) 6.5 else 5.0))); fr += ((if (brT != .0) 1 else 0) - fr) * (1 - exp(-dt * (if (brT != .0) 1.6 else .35))); p.breath = fr0 * (1 + .8 * fr); p.br += dt * 2.1 * fr
        // goditja: një shtytje e shkurtër prapa, pastaj trupi e kthen; pa dridhje
        if (p.godit) { p.godit = false; if (brT != .0) { imp = .72 * rnd(.85, 1.2); if (p.bl <= 0) p.bl = .0001 } }
        val v = if (fp.isNaN() || dt <= 0) .0 else cl(kend(f - fp) / dt, -7.0, 7.0); fp = f; var fl = f; pl?.let { fl = rr(t + .17, it)[2] }
        for (i in 0 until N) { val a = min(imp, h * 14); imp -= a; kv += a - h * (110 * kx + 15 * kv); kx += kv * h; krv += h * (170 * (fl - f - kr) - 18 * krv); kr += krv * h; shv += h * (60 * (-.055 * v - sh) - 8 * shv); sh += shv * h }
        val ef = br * (.5 * sin(ed * 2.0 + pn) + .5 * sin(ed * 3.1 + pn * 2)); val ej = br * sin(ed * 1.3 + pn * 3); val akt = max(br, if (pl != null) 1.0 else w)
        // pesha: legeni shkon mbi këmbën që mban
        var a = .0; var b = .0; var c = .0; for (k in K) { a += k.P.x * k.m; b += k.P.z * k.m; c += k.m }; a = a / c - P.x; b = b / c - P.z; val q = 1 - exp(-dt * 11); sx += ((a * cs - b * sn) * .34 * akt - sx) * q; sz += ((a * sn + b * cs) * .30 * akt - sz) * q
        val r = p.B("Bip01"); r.position.x += (sx + .004 * ej) / sc; r.position.z += (sz + br * .075 + .003 * ef - .55 * kx) / sc
        var fk = .0; c = .0; for (k in K) { val z = k.m * k.m + .05; fk += kend(k.f - f) * z; c += z }; fk = cl(fk / c, -.7, .7) * .62 * akt; r.updateMatrixWorld(true); p.rotW(p.B("Pelvis"), BY, fk); if (br > .01) p.rotW(p.B("Pelvis"), BX, .06 * br)
        // sa duhet ulur legeni që këmbët ta arrijnë dyshemenë; për këmbën e mbetur prapa ngrihet thembra, jo gjunjët
        val mi = .006 * (if (pl != null) 1 else 0) + .022 * br + .25 * max(.0, kx); var nev = mi * w; for (k in K) { A.setFromMatrixPosition(k.T.matrixWorld); val x = k.P.x - A.x; val z = k.P.z - A.z; val l = (k.l1 + k.l2) * sc * .994; val mx = k.o.y * sc + k.y + sqrt(max(.05, l * l - x * x - z * z)); val para = ss(-.02, .10, x * sin(k.f) + z * cos(k.f)); nev = max(nev, min(A.y - mx + .002, mi + .008 + .04 * para) * w * ss(.0, .5, k.m)) }
        ul += (nev - ul) * (1 - exp(-dt * (if (nev > ul) 26 else 9))); r.position.y -= ul / sc; r.updateMatrixWorld(true)
        val s1 = p.B("Spine1"); p.rotW(s1, BX, .155 * br + .035 * (if (pl != null && brT != .0) 1 - br else .0) + .008 * ef - 1.6 * kx); p.rotW(s1, BY, -fk + kr * .5); p.rotW(p.B("Spine2"), BY, kr * .5); if (abs(kx) > .0005) p.rotW(p.B("Neck"), BX, 1.25 * kx)
        if (abs(sh) > .002) { p.rotW(p.B("L_UpperArm"), BX, sh); p.rotW(p.B("R_UpperArm"), BX, -sh) }
        if (w > 0) for (k in K) kembe(k, fk + f) }
    // këmba me dy kocka: nga klipi (w=0) te gjurma (w=1), gjuri shikon mes legenit dhe shputës
    private fun vendos(b: Object3D, q: Quaternion) { b.parent!!.getWorldQuaternion(q2).invert(); b.quaternion.copy(q2.multiply(q)); b.updateMatrixWorld(true) }
    private fun kembe(k: Kemb, fl: Double) { val sc = Rr.scale.x; A.setFromMatrixPosition(k.T.matrixWorld); B0.setFromMatrixPosition(k.C.matrixWorld); C0.setFromMatrixPosition(k.F.matrixWorld); k.T.getWorldQuaternion(qT); k.C.getWorldQuaternion(qC); k.F.getWorldQuaternion(qF)
        val ry = q1.setFromAxisAngle(BY, k.f); m.copy(k.mj).multiplyScalar(sc).applyQuaternion(ry); val qk = ry.clone().multiply(k.q); val qg = ry.clone().multiply(k.qg); TT.set(k.P.x, k.o.y * sc + k.y, k.P.z)
        HX.set(m.z, .0, -m.x).normalize(); val mx = (k.l1 + k.l2) * sc * .994; fun them(g: Double) = D.copy(m).negate().applyQuaternion(q2.setFromAxisAngle(HX, g)).add(m).add(TT)
        var G = k.g; if (k.m > .3 && A.distanceTo(TT) > mx) { var a = .0; var b = .85; for (i in 0..6) { val c = (a + b) / 2; if (them(c).distanceTo(A) > mx) a = c else b = c }; G = max(G, b) }
        if (abs(G) > .001) { if (G > 0) TT.copy(them(G)); qk.premultiply(q2.setFromAxisAngle(HX, G)); qg.premultiply(q2.setFromAxisAngle(HX, G * (if (G > 0) .12 else 1.0))) }
        TT.lerpVectors(C0, TT.clone(), w); D.copy(TT).sub(A); val l1 = k.l1 * sc; val l2 = k.l2 * sc; val d = cl(D.length(), .2, (l1 + l2) * .9985); D.normalize()
        HX.copy(BX).applyQuaternion(q2.copy(qT).multiply(k.iT)); val a = fl + kend(k.f - fl) * .55; PO.crossVectors(D, HX).normalize().multiplyScalar(1 - w); PO.x += sin(a) * w; PO.z += cos(a) * w; PO.addScaledVector(D, -PO.dot(D)).normalize()
        val ca = cl((l1 * l1 + d * d - l2 * l2) / (2 * l1 * d), -1.0, 1.0); d1.copy(D).multiplyScalar(ca).addScaledVector(PO, sqrt(1 - ca * ca)); d2.copy(D).multiplyScalar(d).addScaledVector(d1, -l1).normalize(); val bo = Vector3().crossVectors(PO, D)
        vendos(k.T, basis(bo, d1).multiply(basis(HX, B0.clone().sub(A)).invert()).multiply(qT)); HX.copy(BX).applyQuaternion(q2.copy(qC).multiply(k.iC)); vendos(k.C, basis(bo, d2).multiply(basis(HX, C0.clone().sub(B0)).invert()).multiply(qC))
        vendos(k.F, qF.slerp(qk, w)); k.G.getWorldQuaternion(qF); vendos(k.G, qF.slerp(qg, w)) }
}
