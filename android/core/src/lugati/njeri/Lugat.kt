// Lugati: flokët e gjata, eshtrat nga shpina, kthetrat dhe sytë që i shtohen një zombi. Zekri: mustaqet.
package lugati.njeri

import lugati.m3.*
import kotlin.math.*

/** Rrjetë që mblidhet pak nga pak, me ngjyrë për çdo kulm. */
class Rrj { val p = ArrayList<Float>(4096); val c = ArrayList<Float>(4096); val i = ArrayList<Int>(4096); val n get() = p.size / 3
    fun k(x: Double, y: Double, z: Double, r: Double, g: Double, b: Double) { p.add(x.toFloat()); p.add(y.toFloat()); p.add(z.toFloat()); c.add(r.toFloat()); c.add(g.toFloat()); c.add(b.toFloat()) }
    fun ndertoj() = Geometry().also { it.position = p.toFloatArray(); it.color = c.toFloatArray(); it.index = i.toIntArray(); it.computeVertexNormals() } }

fun shto(p: Human, g: Object3D, geo: Geometry, m: Material): Mesh { p.shtesa.add(geo); val x = Mesh(geo, m); x.castShadow = true; x.receiveShadow = true; x.frustumCulled = false; g.add(x); return x }

fun lugati(p: Actor): Actor {
    val hd = p.h.pjesa("head").g; val P = hd.position; val n = hd.n
    fun mat(r: Double) = Material.std("#fff", r).also { it.side = Ane.DYJA; it.vertexColors = true; p.mats.add(it) }
    fun at(q: String) = Vector3().setFromMatrixPosition(p.lind(q))
    val hair = mat(.42); val bone = mat(.6); val claw = mat(.35)
    // forma e kokës: rrezja sipas këndit dhe lartësisë, që flokët të bien përreth e jo përmes saj
    var top = -9.0; var z0 = 9.0; var z1 = -9.0; for (i in 0 until n) top = max(top, P[i * 3 + 1].toDouble()); for (i in 0 until n) if (P[i * 3 + 1] > top - .13) { z0 = min(z0, P[i * 3 + 2].toDouble()); z1 = max(z1, P[i * 3 + 2].toDouble()) }
    val zc = (z0 + z1) / 2; val NA = 28; val RR = HashMap<Int, Double>(); fun rn(x: Double) = floor(x + .5).toInt()
    fun kb(a: Double, y: Double) = ((rn(a / (PI * 2) * NA) + NA) % NA) * 1000 + rn((top - y) * 100)
    for (i in 0 until n) { val x = P[i * 3].toDouble(); val z = P[i * 3 + 2] - zc; val k = kb(atan2(x, z), P[i * 3 + 1].toDouble()); RR[k] = max(RR[k] ?: .0, hyp(x, z)) }
    fun rad(a: Double, y: Double): Double { var r = .0; for (d in doubleArrayOf(.0, -.22, .22)) for (e in doubleArrayOf(.0, .01, -.01)) r = max(r, RR[kb(a + d, y + e)] ?: .0); return r }
    run { val roots = (0 until n).filter { val y = P[it * 3 + 1]; val f = P[it * 3 + 2] - zc; y > top - (if (f > .03) .045 else .085) }; val q = Rrj()
        for (s in 0 until 560) { val i = roots[(R.r() * roots.size).toInt()]; val x = P[i * 3].toDouble(); val y0 = P[i * 3 + 1].toDouble(); val z = P[i * 3 + 2] - zc; var a = atan2(x, z) + rnd(-.12, .12); val front = cos(a) > .55; if (front && R.r() < .66) a += sign(if (x == .0) 1.0 else x) * .55
            val L = if (front) rnd(.16, .34) else rnd(.26, .46); val M = 20; val w = rnd(.0016, .0042); val lift = rnd(.003, .013); val b = q.n; val c = if (R.r() < .16) .075 else .011; val wv = rnd(.0, 6.0); var r = hyp(x, z); var y = y0
            for (k in 0..M) { val t = k.toDouble() / M; val e = rad(a, y); r = max(r * (if (y < top - .2) .997 else 1.0), e + lift * min(1.0, .25 + t * 2.5) + .001); val aa = a + sin(t * 5 + wv) * .05 * t; val ww = w * (1 - t * .8) / max(.06, r); for (g in intArrayOf(-1, 1)) { val A = aa + g * ww; q.k(sin(A) * r, y, zc + cos(A) * r, c, c * .86, c * .74) }; if (k < M) { val h = b + k * 2; q.i.addAll(listOf(h, h + 1, h + 2, h + 2, h + 1, h + 3)) }; y -= if (y > top - .02) .0045 else if (y > top - .06) .011 else L / M * 1.1 } }
        shto(p, onBone(p, "Head"), q.ndertoj(), hair) }
    // gjemb eshtre i lakuar: trung i përgjakur, majë e thatë
    fun spike(o: Vector3, d: Vector3, up: Vector3, len: Double, w: Double, c0: DoubleArray, c1: DoubleArray): Geometry { val q = Rrj(); val M = 12; val K = 8; val sd = Vector3().crossVectors(d, up).normalize(); val c = o.clone(); val dir = d.clone().normalize(); val j = rnd(.0, 9.0)
        for (i in 0..M) { val t = i.toDouble() / M; val rr = w * (1 - t).pow(.75) * (1 + .22 * sin(t * 17 + j) * (1 - t)); val nn = Vector3().crossVectors(sd, dir).normalize(); for (k in 0 until K) { val a = k.toDouble() / K * PI * 2; val e = c.clone().addScaledVector(sd, cos(a) * rr).addScaledVector(nn, sin(a) * rr * .75); val h = cl(t * 2.6 + sin(a * 2 + i + j) * .25, .0, 1.0); val f = 1 - t * .35; q.k(e.x, e.y, e.z, (c0[0] + (c1[0] - c0[0]) * h) * f, (c0[1] + (c1[1] - c0[1]) * h) * f, (c0[2] + (c1[2] - c0[2]) * h) * f) }
            if (i < M) for (k in 0 until K) { val a = i * K + k; val b = i * K + (k + 1) % K; q.i.addAll(listOf(a, b, a + K, a + K, b, b + K)) }; dir.addScaledVector(up, 1.5 / M).normalize(); c.addScaledVector(dir, len / M) }
        return q.ndertoj() }
    val blood = doubleArrayOf(.09, .006, .005); val ivory = doubleArrayOf(.3, .25, .17)
    run { val g = onBone(p, "Spine2"); val s2 = at("Spine2"); val nk = at("Neck"); val h = nk.y - s2.y; for (s in doubleArrayOf(-1.0, 1.0)) for (i in 0..4) { val y = nk.y - .01 - i * h * .42; val o = V(s * (.045 + .022 * i), y, nk.z - .045 - .012 * sin(i.toDouble())); shto(p, g, spike(o, V(s * (.5 + i * .22), .55 - i * .2, -.75), V(s * .12, .62, .42 - i * .05), rnd(.92, 1.08) * doubleArrayOf(.30, .38, .36, .29, .2)[i], .0165 - .0012 * i, blood, ivory), bone) } }
    // kthetra në majat e gishtave
    for (s in listOf("L_", "R_")) for (q in p.h.names.filter { x -> x.startsWith(s + "Finger") && p.h.names.none { it != x && it.startsWith(x) } }) { val b = p.B(q); val a = at(q); val e = at(b.parent!!.name); val d = a.clone().sub(e).normalize(); shto(p, onBone(p, q), spike(a.clone().addScaledVector(d, .012), d, V(.0, -.25, .12), if (q.startsWith(s + "Finger0")) .045 else .075, .0062, doubleArrayOf(.05, .012, .01), doubleArrayOf(.012, .01, .009)), claw) }
    p.mesh["eye"]?.material?.let { it.emissive.set("#ff3a10"); it.emissiveIntensity = 3.0 }
    p.root.scale.setScalar(1.09); return p
}

fun zekri(p: Actor): Actor {
    val g = p.h.pjesa("head").g; val P = g.position; val n = g.n; val H = onBone(p, "Head"); var nose = -9.0; var ny = .0
    for (i in 0 until n) if (abs(P[i * 3]) < .02 && P[i * 3 + 2] > nose && P[i * 3 + 1] > 1.4) { nose = P[i * 3 + 2].toDouble(); ny = P[i * 3 + 1].toDouble() }
    // mustaqet: fije që ndjekin buzën e sipërme
    fun sf(x: Double, y: Double): Double { var b = -9.0; for (i in 0 until n) if (abs(P[i * 3] - x) < .007 && abs(P[i * 3 + 1] - y) < .007) b = max(b, P[i * 3 + 2].toDouble()); return if (b > -9) b else nose - .03 }
    val q = Rrj(); for (s in doubleArrayOf(-1.0, 1.0)) for (i in 0 until 150) { val u = R.r(); val x0 = s * (.001 + u * .024); val y0 = ny - .016 - rnd(.0, .008) - u * .003; val L = rnd(.012, .019) + u * .004; val b = q.n; val c = if (R.r() < .3) .11 else .022; val zz = sf(x0, y0); val ze = sf(x0 + s * L * .8, y0 - L * .6)
        for (k in 0..4) { val t = k / 4.0; val x = x0 + s * L * .85 * t; val y = y0 - L * (.25 + u * .2) * t - L * .3 * t * t; val z = zz + (ze - zz) * t + .0012 + .0028 * sin(t * 2.6) * rnd(.7, 1.2); val w = .0011 * (1 - t * .75); q.k(x, y - w, z, c, c * .88, c * .76); q.k(x, y + w, z, c, c * .88, c * .76); if (k < 4) { val a = b + k * 2; q.i.addAll(listOf(a, a + 1, a + 2, a + 2, a + 1, a + 3)) } } }
    val m = Material.std("#fff", .7); m.side = Ane.DYJA; m.vertexColors = true; p.mats.add(m); shto(p, H, q.ndertoj(), m); return p
}
