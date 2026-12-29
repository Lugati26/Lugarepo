// Telefoni në dorë: gishtat mbyllen rreth tij derisa ta prekin (pa hyrë brenda), rri te veshi,
// dhe në fund të bisedës shikohet ekrani, zbret dhe futet në xhep. Port i telefoni.js.
package lugati.njeri

import lugati.m3.*
import kotlin.math.*

private const val TW = .0715; private const val TH = .149; private const val TD = .0084 // gjerësia, gjatësia, trashësia
/** largësia nga telefoni (kuti me cepa të rrumbullakosura); x trashësia, y gjatësia, z gjerësia */
private fun sdf(q: Vector3): Double { val r = .0035; val a = abs(q.x) - TD / 2 + r; val b = abs(q.y) - TH / 2 + r; val c = abs(q.z) - TW / 2 + r; return hyp(max(a, .0), max(b, .0), max(c, .0)) + min(.0, max(max(a, b), c)) - r }
/** kapja: vendi i telefonit në dorë dhe këndet e gishtave; rp, rq në hapësirën e dorës */
private class Kap(val q: Quaternion, val c: Vector3, val ang: List<DoubleArray>) { var rq = Quaternion(); var rp = Vector3() }
private val RUAJ = arrayOfNulls<List<Kap>>(2) // kapja llogaritet vetëm një herë për secilën dorë

/** [i] 0 dora e majtë, 1 e djathta. Krijimi është punë e rëndë (sfond); [lidh] e fut në lëvizje. */
class Telefoni(@JvmField val p: Actor, @JvmField val i: Int) {
    private val s = if (i == 1) -1.0 else 1.0; private val pre = if (i == 1) "R_" else "L_"; private val hN = pre + "Hand"
    private fun at(n: String) = Vector3().setFromMatrixPosition(p.lind(n)); private fun rot(n: String) = Quaternion().setFromRotationMatrix(p.lind(n)); private fun idx(n: String) = p.bones.indexOf(p.B(n))
    // ---- dora në pozën bazë: f gishtat, t ana e gishtit të madh, n pëllëmba
    private val h0 = at(hN); private val kn = at(pre + "Finger2"); private val f = kn.clone().sub(h0).normalize(); private val t = at(pre + "Finger1").sub(at(pre + "Finger4")).let { it.addScaledVector(f, -it.dot(f)).normalize() }; private val n: Vector3 = if (i == 1) Vector3().crossVectors(t, f) else Vector3().crossVectors(f, t)
    private val own = HashMap<Int, ArrayList<Vector3>>(); private fun vs(m: String): List<Vector3> = own[idx(m)] ?: emptyList()
    init { val g = p.h.pjesa("body").g; val I = g.skinIndex!!; val W = g.skinWeight!!; for (j in 0 until g.n) { var b = 0; var w = 0; for (k in 0..3) { val x = W[j * 4 + k].toInt() and 255; if (x > w) { w = x; b = I[j * 4 + k].toInt() and 255 } }; own.getOrPut(b) { ArrayList() }.add(Vector3().fromArray(g.position, j * 3)) } }
    // ---- gishtat: kockat, maja dhe trashësia merren nga vetë rrjeta
    private class Gi(val k: Int, val N: List<String>, val P: List<Vector3>, val r: DoubleArray, val ax: Vector3, val B: List<Quaternion>)
    private val FG = (0..4).map { k -> val N = listOf("", "1", "2").map { pre + "Finger" + k + it }; val P = N.map { at(it) }.toMutableList(); val d = P[2].clone().sub(P[1]).normalize(); var far = .0; for (v in vs(N[2])) far = max(far, v.clone().sub(P[2]).dot(d)); P.add(P[2].clone().addScaledVector(d, far * .9))
        val r = DoubleArray(3) { j -> val a = P[j]; val e = P[j + 1].clone().sub(a); val l = e.length(); e.normalize(); val R = vs(N[j]).map { v -> val q = v.clone().sub(a); val u = q.dot(e); if (u > l * .2 && u < l * .85) q.addScaledVector(e, -u).length() else .0 }.filter { it != .0 }.sorted(); if (R.isNotEmpty()) R[(R.size * .7).toInt()] else .008 }
        val d0 = P[1].clone().sub(P[0]).normalize(); Gi(k, N, P, r, if (k != 0) Vector3().crossVectors(d, n).normalize() else Vector3().crossVectors(d0, at(pre + "Finger1").sub(P[0]).addScaledVector(n, .03)).normalize(), N.map { rot(it) }) }
    private val HB = rot(hN); private val HI = HB.clone().invert(); private val qa = Quaternion(); private val R = Array(3) { Quaternion() }; private val J = Array(4) { Vector3() }; private val tmp = Vector3()
    private fun fk(F: Gi, a: DoubleArray) { // a: [përkulja1, përkulja2, përkulja3, hapja, (rrotullimi i gishtit të madh)]
        R[0].setFromAxisAngle(n, a[3]); if (F.k == 0) R[0].multiply(qa.setFromAxisAngle(f, a[4])); R[0].multiply(qa.setFromAxisAngle(F.ax, a[0])); R[1].copy(R[0]).multiply(qa.setFromAxisAngle(F.ax, a[1])); R[2].copy(R[1]).multiply(qa.setFromAxisAngle(F.ax, a[2]))
        J[0].copy(F.P[0]); for (j in 0..2) J[j + 1].copy(F.P[j + 1]).sub(F.P[j]).applyQuaternion(R[j]).add(J[j]) }
    // ---- kapja: vendi i telefonit në dorë + këndet e gishtave që e prekin
    private fun kap(th: Double, cy: Double, cz: Double, gap: Double, edge: Double, prev: Kap?): Kap { // th: këndi i gishtave me telefonin; cy,cz: qendra larg nyjës së gishtit të mesit; edge: majat në buzë (1) a shtrirë në shpinë (0)
        val Y = f.clone().multiplyScalar(cos(th)).addScaledVector(t, sin(th)); val X = n.clone().negate(); val q = basis(X, Y); val qi = q.clone().invert(); val zf = sign(f.clone().addScaledVector(Y, -f.dot(Y)).applyQuaternion(qi).z).let { if (it == .0) 1.0 else it }; val Wz = V(.0, .0, zf).applyQuaternion(q); val c = kn.clone().addScaledVector(Y, cy).addScaledVector(Wz, cz); c.addScaledVector(n, -c.clone().sub(h0).dot(n))
        // shpina e telefonit mbi mishin e pëllëmbës
        val hs = ArrayList<Double>(); for (v in vs(hN) + (1..4).flatMap { vs(pre + "Finger" + it) }) { val l = v.clone().sub(c).applyQuaternion(qi); if (abs(l.y) < TH / 2 && abs(l.z) < TW / 2) hs.add(v.clone().sub(h0).dot(n)) }; val up = if (hs.isNotEmpty()) hs.max() - .0008 * (1 - edge) - .0025 * edge else .012; c.addScaledVector(n, up + TD / 2 + .0004 + gap)
        // cila anë e telefonit është kah majat e gishtave
        val ang = FG.map { F -> val eg = if (F.k > 1) edge else .0; val th_ = F.k == 0; val lim = if (th_) arrayOf(-.5 to .9, -.15 to .9, -.1 to 1.1, -.8 to .8, -.9 to .9) else arrayOf(-.18 to .5 + .85 * eg, .0 to .35 + 1.2 * eg, .0 to .3 + .85 * eg, -.16 to .16)
            fun cost(a: DoubleArray): Double { fk(F, a); var C = .0; for (j in 0..2) for (u in 0..4) { if (j == 0 && u < 2) continue; tmp.lerpVectors(J[j], J[j + 1], (u + .5) / 5).sub(c).applyQuaternion(qi); val r = F.r[j]; val d = sdf(tmp) - r - .0006; C += if (d < 0) d * d * 6e5 else d * d * (if (th_) (if (j == 2) 900 else 60) else if (eg > .5) (if (j == 2) 500 else 30) else if (j == 2) 1500 else 500)
                    // majat s'dalin përtej ekranit, se aty është faqja
                    val o = -tmp.x + r - TD / 2 - (if (th_) .004 else .0065); if (o > 0) C += o * o * 4e4 }
                tmp.copy(J[3]).sub(c).applyQuaternion(qi)
                if (th_) { val dz = tmp.z + zf * (TW / 2 + F.r[2]); val dy = tmp.y - (if (cy > .03) -.03 else .018); C += dz * dz * 2500 + dy * dy * 200 + tmp.x * tmp.x * 900 } else if (eg != .0) { val dz = tmp.z - zf * (TW / 2 + F.r[2] * .75); val dx = tmp.x - .0035; C += (dz * dz * 2600 + dx * dx * 2600) * eg }
                for (j in a.indices) { val (l, h) = lim[j]; if (a[j] < l) C += (l - a[j]).pow(2) * 40; if (a[j] > h) C += (a[j] - h).pow(2) * 40 }
                // gisht natyral: nyja e fundit përkulet së bashku me të mesmen
                if (!th_) { val e = a[2] - a[1] * .62; C += (a[1] * a[1] + a[2] * a[2]) * .02 * (1 - eg) + e * e * .09 + (a[3] - (2 - F.k) * .03).pow(2) * .6 } else C += (a[3] * a[3] + a[4] * a[4]) * .02; return C }
            var best = DoubleArray(0); var bc = 1e9; val st0 = if (prev != null) (if (th_) listOf(prev.ang[F.k]) else listOf(prev.ang[F.k], doubleArrayOf(.0, .05, .05, .0))) else if (th_) listOf(doubleArrayOf(.0, .2, .2, .0, .0), doubleArrayOf(.4, .2, .3, .3, .3), doubleArrayOf(.3, .3, .3, -.3, -.4), doubleArrayOf(.0, .1, .4, .4, -.4)) else listOf(doubleArrayOf(.0, .05, .05, .0), doubleArrayOf(.1, .3, .2, .0), doubleArrayOf(.4, .8, .5, .0))
            for (st in st0) { val a = st.copyOf(); var C = cost(a); var h = .25; var it = 0; while (it < 90 && h > .002) { it++; var ok = false; for (j in a.indices) for (g in doubleArrayOf(h, -h)) { val v = a[j]; a[j] = v + g; val D = cost(a); if (D < C) { C = D; ok = true } else a[j] = v }; if (!ok) h *= .6 }; if (C < bc) { bc = C; best = a } }; best }
        return Kap(q, c, ang) }
    private val GM: List<Kap>
    init { var b = RUAJ[i]; if (b == null) { val L = ArrayList<Kap>(); for (u in doubleArrayOf(.0, .25, .5, .75, 1.0)) L.add(kap(.66 + (.10 - .66) * u, .012 + .036 * u, .007 * (1 - u), .011 * (1 - u), 1 - u, L.lastOrNull())); b = L; RUAJ[i] = L }; GM = b.map { Kap(it.q, it.c, it.ang).also { G -> G.rq = HI.clone().multiply(G.q); G.rp = G.c.clone().sub(h0).applyQuaternion(HI) } } }
    // ---- vetë telefoni
    @JvmField val tel = Group(); private val scr = Material.std("#030405", .12).also { it.emissive.set("#7fa6d8"); it.emissiveIntensity = .9 }; private val body = Material.std("#1b1e24", .34, .55); private val gl = Material.std("#05060a", .08, .3)
    init { fun mk(w: Double, h: Double, d: Double, r: Double, m: Material): Mesh { val v = min(.0014, d * .3); val e = Forma.nxirre(Forma.rrumbull(w, h, r), d - 2 * v, v); e.translate(.0, .0, -d / 2 + v); e.rotateY(PI / 2); val x = Mesh(e, m); x.castShadow = true; x.frustumCulled = false; p.shtesa.add(e); tel.add(x); return x }
        mk(TW, TH, TD, .010, body); mk(TW - .005, TH - .005, .0006, .008, scr).position.x = -TD / 2; mk(.027, .031, .0018, .007, body).position.set(TD / 2 + .0006, .053, .017)
        for (y in doubleArrayOf(-.0065, .0065)) { val g = Forma.cilinder(.0052, .0052, .0014, 18); val l = Mesh(g, gl); l.rotation.z = PI / 2; l.position.set(TD / 2 + .0018, .053 + y, .017); p.shtesa.add(g); tel.add(l) }; tel.visible = false }
    // ---- te veshi (hapësira e kokës): këndi zgjidhet që telefoni t'i rrijë afër veshit e faqes
    private class E_(val sc: Double, val q: Quaternion, val c: Vector3); private class Pz(val b: String, val c: Vector3, val q: Quaternion, val pole: Vector3?)
    private val KE: Pz
    init { val hd = p.h.pjesa("head").g; val P = hd.position; var top = -9.0; for (j in 0 until hd.n) top = max(top, P[j * 3 + 1].toDouble()); val ear = Vector3(); val HV = ArrayList<Vector3>(); var mx = .0; for (j in 0 until hd.n) { val y = P[j * 3 + 1].toDouble(); val x = P[j * 3] * s; if (x > .02 && y > top - .26) HV.add(Vector3().fromArray(P, j * 3)); if (y < top - .10 && y > top - .17 && x > mx) { mx = x; ear.fromArray(P, j * 3) } }
        var E: E_? = null; for (k in 0..12) { val ti = -.05 + k * .03; val Y = V(s * ti, .83, -.555).normalize(); val q = basis(V(s, .0, .0), Y); val qi = q.clone().invert(); val c = V(.0, ear.y, ear.z).addScaledVector(Y, -.052); c.x = .0
            val X_ = V(1.0, .0, .0).applyQuaternion(q); var m = -9.0; var sum = .0; val H = ArrayList<Double>(); for (v in HV) { val l = v.clone().sub(c).applyQuaternion(qi); if (abs(l.y) < TH / 2 && abs(l.z) < TW / 2) { val e = if (v.distanceTo(ear) < .036) .006 else .0; val cap = if (v.y > top - .112) .0055 else .0; H.add(l.x - e + cap) } }; for (x in H) m = max(m, x); for (x in H) sum += m - x; val sc = sum / H.size; if (E == null || sc < E.sc) E = E_(sc, q, c.clone().addScaledVector(X_, m + TD / 2 + .0012)) }
        KE = Pz("Head", E!!.c, E.q, null) }
    // ---- pozat e tjera, në hapësirën e trupit: qendra, maja e telefonit, shpina e tij
    private val pel = at("Pelvis"); private val chest = at("Spine2"); private fun pz(b: String, c: Vector3, y: Vector3, x: Vector3, pole: Vector3) = Pz(b, c, basis(x, y), pole)
    private val K1 = pz("Spine2", V(s * .115, chest.y + .015, chest.z + .29), V(s * -.12, .80, .58), V(s * .10, -.60, .80), V(s * .75, -.65, -.15)); private val K2 = pz("Pelvis", V(s * .205, pel.y - .045, pel.z + .115), V(s * -.10, -.97, -.06), V(s * .90, -.06, .42), V(s * .55, .05, -.85)); private val K3 = pz("Pelvis", V(s * .130, pel.y - .175, pel.z + .060), V(s * -.02, -1.0, -.02), V(s * .93, .0, .36), V(s * .55, .05, -.85)); /** live: larg në dorë para fytyrës, ekrani kah ai */ private val KL = pz("Spine2", V(s * .085, chest.y + .135, chest.z + .385), V(s * -.06, .90, .43), V(s * .08, -.43, .90), V(s * .80, -.60, -.10)); private val pE = V(-s * .18, -.66, .72)
    // ---- krahu: bërryli në rrafshin e vet, rrotullimi i kyçit ndahet me parakrahun
    private val U = p.B(pre + "UpperArm"); private val F_ = p.B(pre + "Forearm"); private val Hb = p.B(hN); private val u0 = at(pre + "UpperArm"); private val e0 = at(pre + "Forearm"); private val l1 = u0.distanceTo(e0); private val l2 = e0.distanceTo(h0); private val bU: Quaternion; private val bF: Quaternion; private val relH = rot(pre + "Forearm").invert().multiply(HB)
    init { val ub = e0.clone().sub(u0).normalize(); val fb = h0.clone().sub(e0).normalize(); val hb = Vector3().crossVectors(ub, fb); if (hb.length() < .04) hb.crossVectors(ub, V(.0, .0, 1.0)); hb.normalize(); bU = basis(hb, ub).invert().multiply(rot(pre + "UpperArm")); bF = basis(hb, fb).invert().multiply(rot(pre + "Forearm")) }
    private val A = Vector3(); private val D = Vector3(); private val PL = Vector3(); private val el = Vector3(); private val hw = Vector3(); private val ud = Vector3(); private val fd = Vector3(); private val q1 = Quaternion(); private val q2 = Quaternion(); private val q3 = Quaternion()
    private fun setW(b: Object3D, q: Quaternion, w: Double) { b.parent!!.getWorldQuaternion(q3).invert().multiply(q); b.quaternion.slerp(q3, w); b.updateMatrixWorld(true) }
    private fun krahu(W: Vector3, q: Quaternion, pole: Vector3, w: Double) { U.getWorldPosition(A); D.copy(W).sub(A); val d = cl(D.length(), .10, (l1 + l2) * .992); D.normalize(); PL.copy(pole).addScaledVector(D, -pole.dot(D)).normalize(); val ca = cl((l1 * l1 + d * d - l2 * l2) / (2 * l1 * d), -1.0, 1.0); el.copy(D).multiplyScalar(l1 * ca).addScaledVector(PL, l1 * sqrt(1 - ca * ca)); ud.copy(el).normalize(); fd.copy(D).multiplyScalar(d).sub(el).normalize(); hw.crossVectors(ud, fd).normalize()
        val uq = basis(hw, ud).multiply(bU); val fq = basis(hw, fd).multiply(bF); q1.copy(fq).multiply(relH).invert().premultiply(q); val k = q1.x * fd.x + q1.y * fd.y + q1.z * fd.z; var an = 2 * atan2(k, q1.w); if (an > PI) an -= 2 * PI; if (an < -PI) an += 2 * PI
        fq.premultiply(q2.setFromAxisAngle(fd, an * .62)); uq.premultiply(q2.setFromAxisAngle(ud, an * .10)); setW(U, uq, w); setW(F_, fq, w); setW(Hb, q, w) }
    // ---- koha: 0 te veshi … S dora e lirë; kthimi (nxjerrja nga xhepi) është e njëjta rrugë mbrapsht
    private val S = 3.25; @JvmField var k = S; private var on = false; /** po bie zilja */ @JvmField var bie = false; /** u ngrit për t'u lajmëruar */ @JvmField var zgj = false; /** e mban para fytyrës dhe flet */ @JvmField var live = false; /** e shikon ekranin; false: shikon diku tjetër */ @JvmField var syte = true; private var tl = false
    fun vendos(v: Boolean, snap: Boolean = false) { on = v; zgj = v && bie; if (snap) k = if (v) (if (live) 1.05 else .0) else S }
    private val pc = Vector3(); private val pq = Quaternion(); private val a1 = Vector3(); private val b1 = Quaternion(); private val pole = Vector3(); private val rq = Quaternion(); private val m4 = Matrix4(); private val hp = Vector3(); private val hq = Quaternion(); private val eye = Vector3(); private val Grp = Vector3(); private val Grq = Quaternion()
    private fun pose(K: Pz, c: Vector3, q: Quaternion) { val b = p.B(K.b); m4.multiplyMatrices(b.matrixWorld, p.inv[p.bones.indexOf(b)]); c.copy(K.c).applyMatrix4(m4); q.setFromRotationMatrix(m4).multiply(K.q) }
    private fun mix(K: Pz, u: Double, arc: Double = .0) { pose(K, a1, b1); pc.lerp(a1, u); pq.slerp(b1, u); if (arc != .0) { val z = sin(PI * u) * arc; pc.addScaledVector(V(s * .6, .0, .8).applyQuaternion(rq), z) } }
    fun lidh(): Telefoni { val grup = onBone(p, hN); grup.add(tel); p.mats.add(body); p.mats.add(scr); p.mats.add(gl); val up = p.upd; val cla = p.B(pre + "Clavicle"); p.upd = { dt, cam -> hap(dt, cam, up, grup, cla) }; return this }
    private fun hap(dt: Double, cam: Vector3?, up: (Double, Vector3?) -> Unit, grup: Object3D, cla: Object3D) {
        val k0 = k; k = cl(k + (if (on) -dt * 1.15 else dt), .0, S); if (on && (bie || live) && k0 >= 1.05) k = max(k, 1.05) // sa bie zilja, e mban para fytyrës dhe e shikon
        if (k >= S) { p.eyeOn = null; p.telW[i] = .0; if (tl) { p.tilt = .0; tl = false }; tel.visible = false; return up(dt, cam) }
        p.eyeOn = if (k > .45 && k < (if (on) 2.2 else 1.35) && syte) tel.getWorldPosition(eye) else null; p.tilt = -s * .085 * (1 - ss(.0, .6, k)); tl = true; up(dt, cam); run { val c = 1 - ss(.1, .9, k); if (c > 0) { p.rotW(cla, V(.0, 1.0, .0), -s * .16 * c); p.rotW(cla, V(.0, .0, 1.0), s * .07 * c) } }; p.root.updateMatrixWorld(true); p.root.getWorldQuaternion(rq)
        // rruga: veshi → para gjoksit → mbi xhep → në xhep → dora del
        pose(KE, pc, pq); pole.copy(pE); val u1 = ss(.0, .72, k); val u2 = ss(1.2, 1.95, k); val u3 = ss(1.9, 2.3, k) - ss(2.5, 2.85, k)
        if (u1 > 0) { mix(if (live) KL else K1, u1, .05); pole.lerp(K1.pole!!, u1) }; if (u2 > 0) { mix(K2, u2, .07); pole.lerp(K2.pole!!, u2) }; if (u3 > 0) mix(K3, u3); pole.applyQuaternion(rq)
        val w = 1 - ss(2.75, S, k); val fw = w * (1 - ss(2.45, 2.9, k) * .8); p.telW[i] = fw; val g = ss(.95, 1.7, k) * 4; val gi = min(3, g.toInt()); val gu = g - gi; val a = GM[gi]; val b = GM[gi + 1]; Grp.lerpVectors(a.rp, b.rp, gu); Grq.slerpQuaternions(a.rq, b.rq, gu)
        hq.copy(pq).multiply(q1.copy(Grq).invert()); hp.copy(Grp).negate().applyQuaternion(hq).add(pc); krahu(hp, hq, pole, w)
        for (F in FG) { val x = a.ang[F.k]; val y = b.ang[F.k]; fk(F, DoubleArray(x.size) { x[it] + (y[it] - x[it]) * gu }); for (j in 0..2) { val bn = p.B(F.N[j]); if (j != 0) qa.copy(R[j - 1]).multiply(F.B[j - 1]) else qa.copy(HB); qa.invert().multiply(R[j]).multiply(F.B[j]); bn.quaternion.slerp(qa, fw) } }
        Hb.updateMatrixWorld(true)
        grup.updateMatrixWorld(true); tel.position.copy(Grp).applyQuaternion(HB).add(h0); tel.quaternion.copy(HB).multiply(Grq); tel.visible = k < 2.42; scr.emissiveIntensity = if (on && zgj) (if (bie) .75 + .35 * sin(p.t * 9) else .9 * ss(.0, .5, k) + .05) else .9 * (if (live && on) 1.0 else 1 - ss(.98, 1.04, k)); if (bie && k < 2.4) tel.position.x += sin(p.t * 190) * .0006; tel.updateMatrixWorld(true) }
}
