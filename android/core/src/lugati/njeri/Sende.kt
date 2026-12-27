// Pamja e veçantë e disa personave: shamia e Strategit, kapelat, lecka e Jehonës. Port i strategi.js, cifti.js dhe jehona.js.
package lugati.njeri

import lugati.*
import lugati.m3.*
import kotlin.math.*

/** kulmet e kokës dhe të flokëve në pozën e modelit */
private fun kokat(p: Human) = p.h.parts.filter { it.k == "head" || it.k == "opacity" }.map { it.g.position }
private fun rrjete(pos: ArrayList<Float>, uv: ArrayList<Float>?, ix: ArrayList<Int>) = Geometry().also { it.position = pos.toFloatArray(); if (uv != null) it.uv = uv.toFloatArray(); it.index = ix.toIntArray(); it.computeVertexNormals() }
private fun ArrayList<Float>.v(x: Double, y: Double, z: Double) { add(x.toFloat()); add(y.toFloat()); add(z.toFloat()) }
private fun ArrayList<Float>.u(x: Double, y: Double) { add(x.toFloat()); add(y.toFloat()) }

/** rrezja e kokës bashkë me flokët në çdo drejtim, që shamia ose kapela të shtrihet fort mbi kokë */
private fun rrezet(src: List<FloatArray>, E: DoubleArray, NA: Int, NR: Int, cy: Double, zc: Double, kufi: Double, rMax: Double, lemim: Int): Array<DoubleArray> {
    var m = 0; for (P in src) m += P.size / 3; val D = FloatArray(m * 4); var n = 0
    for (P in src) for (i in 0 until P.size / 3) { val x = P[i * 3].toDouble(); val y = P[i * 3 + 1] - cy; val z = P[i * 3 + 2] - zc; val r = hyp(x, y, z); if (y > -.05 && r > .05 && r < rMax) { D[n++] = (x / r).toFloat(); D[n++] = (y / r).toFloat(); D[n++] = (z / r).toFloat(); D[n++] = r.toFloat() } }
    var G = Array(NR + 1) { k -> DoubleArray(NA) { j -> val a = j.toDouble() / NA * PI * 2; val f = E[j] + (PI / 2 - E[j]) * k / NR; val x = (sin(a) * cos(f)).toFloat(); val y = sin(f).toFloat(); val z = (cos(a) * cos(f)).toFloat(); val kf = kufi.toFloat(); var q = 0f; var i = 0
        while (i < n) { if (D[i + 3] > q && D[i] * x + D[i + 1] * y + D[i + 2] * z > kf) q = D[i + 3]; i += 4 }; if (q == 0f) .095 else q.toDouble() } }
    repeat(lemim) { val A = G; G = Array(NR + 1) { k -> DoubleArray(NA) { j -> (A[k][j] * 2 + A[k][(j + 1) % NA] + A[k][(j + NA - 1) % NA] + A[max(0, k - 1)][j] + A[min(NR, k + 1)][j]) / 6 } } }
    val c = G[NR].sum() / NA; G[NR].fill(c); return G }
/** maja e kokës dhe thellësia e saj në lartësinë [ul] nën majë */
private fun koka(M: List<FloatArray>, P: FloatArray, ul: Double): Triple<Double, Double, Double> { var top = -9.0; for (q in M) for (i in 1 until q.size step 3) top = max(top, q[i].toDouble()); val y0 = top - ul; var z0 = 9.0; var z1 = -9.0; for (i in 0 until P.size / 3) if (abs(P[i * 3 + 1] - y0) < .015) { z0 = min(z0, P[i * 3 + 2].toDouble()); z1 = max(z1, P[i * 3 + 2].toDouble()) }; return Triple(top, z0, z1) }

/** Strategi: shami e plotë vjollcë mbi kokë, me nyje e bishta prapa. */
suspend fun strategi(p: Actor): Actor {
    val m = Material.std("#ffffff", .9); m.map = ctex("t/shami.webp", true, 8, false, true, true).also { p.tx.add(it) }; m.side = Ane.DYJA; p.mats.add(m)
    sfond {
        val src = kokat(p); val H = onBone(p, "Head"); val (top, z0, z1) = koka(src, src[0], .083); val y0 = top - .083; val zc = (z0 + z1) / 2; val NA = 96; val NR = 26; val cy = y0 - .03
        // buza: mbi ballë, pak më poshtë mbi veshë e në qafë
        val E = DoubleArray(NA) { val c = cos(it.toDouble() / NA * PI * 2); atan2(y0 - .022 + .010 * max(.0, c) - .030 * max(.0, -c).pow(1.5) - cy, .092) }
        val G = rrezet(src, E, NA, NR, cy, zc, .993, 99.0, 5)
        run { val pos = ArrayList<Float>(); val uv = ArrayList<Float>(); val ix = ArrayList<Int>(); for (k in -1..NR) for (j in 0..NA) { val a = j.toDouble() / NA * PI * 2; val K = max(0, k); val t = K.toDouble() / NR; val f = E[j % NA] + (PI / 2 - E[j % NA]) * t; val back = max(.0, -cos(a)); val n = (1 - t) * (.0012 * back * sin(t * 22 + abs(a - PI) * 5) + .0007 * sin(a * 9 + t * 13)); val R = G[K][j % NA] + (if (k < 0) -.004 else .0038 + n); pos.v(sin(a) * cos(f) * R, cy + sin(f) * R, zc + cos(a) * cos(f) * R); uv.u(j.toDouble() / NA, t) }
            for (k in 0..NR) for (j in 0 until NA) { val a = k * (NA + 1) + j; val b = a + NA + 1; ix.addAll(listOf(a, a + 1, b, b, a + 1, b + 1)) }; shto(p, H, rrjete(pos, uv, ix), m) }
        val fb = E[NA / 2] + .06; val zb = zc - cos(fb) * G[1][NA / 2] - .004; val yb = cy + sin(fb) * G[1][NA / 2]
        run { val g = Forma.sfere(1.0, 14, 10); g.scale(.014, .012, .009); val k = shto(p, H, g, m); k.receiveShadow = false; k.position.set(.0, yb, zb - .003) }
        for (s in doubleArrayOf(-1.0, 1.0)) { val pos = ArrayList<Float>(); val uv = ArrayList<Float>(); val ix = ArrayList<Int>(); val M = 10; for (i in 0..M) { val t = i.toDouble() / M; val w = .006 + .013 * t; val o = V(s * (.006 + .03 * t), yb - .115 * t, zb - .006 - .016 * sin(t * 2.6)); for (e in doubleArrayOf(-1.0, 1.0)) { pos.v(o.x + e * w * .9, o.y + e * s * w * .35, o.z + sin(t * 9 + e) * .003); uv.u((e + 1) * .03, t * .5) }; if (i < M) { val a = i * 2; ix.addAll(listOf(a, a + 1, a + 2, a + 2, a + 1, a + 3)) } }; shto(p, H, rrjete(pos, uv, ix), m) }
    }.await(); return p }
/** vizatimet e këmishës së Strategit: goditje furçe, hëna, rrufe, yje e sy, të trilluara për lojën */
fun vizatimi() = ctex("t/print.webp", false, 8, false, true)

/** Kapela: ndjek formën e kokës me flokët. [strehe]: kasketë e rrafshët, përndryshe e thurur me buzë të kthyer. */
suspend fun kapela(p: Actor, ngjyra: String, strehe: Boolean = false, balli: Double = .0, veshi: Double = .030): Actor {
    val bt = ctex(if (strehe) "t/pelhure.webp" else "t/thurje.webp", false, 4, false, true).also { p.tx.add(it) }
    fun mat(sc: Double, rx: Double, ry: Double): Material { val m = Material.std(ngjyra, .95); m.side = Ane.DYJA; if (sc > 0) { m.has("BUMP"); m.u = hashMapOf("uBm" to bt, "uBs" to Vector3(sc, rx, ry)) }; p.mats.add(m); return m }
    val m1 = if (strehe) mat(1.2, 14.0, 5.0) else mat(3.0, 16.0, 6.0); val m2 = if (strehe) mat(.0, .0, .0) else mat(4.0, 26.0, 1.0)
    sfond {
        val src = kokat(p); val H = onBone(p, "Head"); val (top, z0, z1) = koka(listOf(src[0]), src[0], .083); val y0 = top - .083; val zc = (z0 + z1) / 2; val cy = y0 - .03; val NA = 72; val NR = 24
        val E = DoubleArray(NA) { val c = cos(it.toDouble() / NA * PI * 2); atan2(y0 - .016 + balli * max(.0, c) - veshi * (1 - max(.0, c)).pow(1.4) - cy, .092) }; val G = rrezet(src, E, NA, NR, cy, zc, .990, .17, 6)
        fun pt(j: Double, t: Double, ex: Double): Vector3 { val J = ((j % NA) + NA) % NA; val j0 = J.toInt() % NA; val j1 = (j0 + 1) % NA; val x = J - J.toInt(); val a = J / NA * PI * 2; val u = cl(t, .0, 1.0); val e = E[j0] * (1 - x) + E[j1] * x; val f = e + (PI / 2 - e) * u - (if (t < 0) -t * .35 else .0); val k = u * NR; val i = min(NR - 1, k.toInt()); val w = k - i; fun g(q: Int) = G[q][j0] * (1 - x) + G[q][j1] * x
            val R = g(i) * (1 - w) + g(i + 1) * w + ex; return V(sin(a) * cos(f) * R, cy + sin(f) * R, zc + cos(a) * cos(f) * R) }
        fun cope(n: Int, rows: Int, m: Material, fn: (Double, Int) -> Vector3) { val pos = ArrayList<Float>(); val uv = ArrayList<Float>(); val ix = ArrayList<Int>(); for (k in 0 until rows) for (j in 0..n) { val v = fn(j.toDouble() * NA / n, k); pos.v(v.x, v.y, v.z); uv.u(j.toDouble() / n, k.toDouble() / (rows - 1)) }; for (k in 0 until rows - 1) for (j in 0 until n) { val a = k * (n + 1) + j; val b = a + n + 1; ix.addAll(listOf(a, a + 1, b, b, a + 1, b + 1)) }
            val g = rrjete(pos, uv, ix); val N = g.normal!!; for (k in 0 until rows) { val a = k * (n + 1) * 3; val b = a + n * 3; val x = (N[a] + N[b]).toDouble(); val y = (N[a + 1] + N[b + 1]).toDouble(); val z = (N[a + 2] + N[b + 2]).toDouble(); val l = hyp(x, y, z).let { if (it == .0) 1.0 else it }; for (o in intArrayOf(a, b)) { N[o] = (x / l).toFloat(); N[o + 1] = (y / l).toFloat(); N[o + 2] = (z / l).toFloat() } }; shto(p, H, g, m) }
        if (!strehe) { // e thurur, me buzë të kthyer dhe pak të lirë lart prapa
            cope(NA, NR + 1, m1) { j, k -> val t = k.toDouble() / NR; val v = pt(j, t, .0044 + .008 * ss(.35, .95, t) + .0009 * sin(j * 1.3 + t * 17) * sin(t * 9) * ss(.2, .6, t)); v.z -= .012 * ss(.45, 1.0, t); v }
            val h = .30; val L = arrayOf(-.03 to .0026, -.05 to .0072, -.02 to .0098, h * .5 to .0106, h * .92 to .0098, h to .0075, h * .98 to .0040); cope(NA * 2, L.size, m2) { j, k -> pt(j, L[k].first, L[k].second + (if (k in 2..4) .0007 * cos(j * PI * 2) else .0)) }
        } else { // kasketë e rrafshët: trupi i ulët mbi strehën e shkurtër
            cope(NA, NR + 1, m1) { j, k -> val t = k.toDouble() / NR; val a = j / NA * PI * 2; val v = pt(j, t, .0050 + .0060 * sin(PI * cl(t * 1.6, .0, 1.0)) + .003 * ss(.6, 1.0, t)); val f = max(.0, cos(a)); v.z += .016 * f * ss(.04, .30, t) * (1 - ss(.35, .95, t)); v.y -= .005 * f * ss(.15, .5, t) * (1 - ss(.6, 1.0, t)); v }
            cope(NA, 4, m1) { j, k -> pt(j, doubleArrayOf(-.03, -.03, .10, .13)[k], doubleArrayOf(.002, .0062, .0068, .004)[k]) }
            val n = 22; val pos = ArrayList<Float>(); val ix = ArrayList<Int>(); for (s in 0..1) for (k in 0..5) for (i in 0..n) { val u = i.toDouble() / n * 2 - 1; val kk = k / 5.0; val q = pt(u * NA * .150, .02, .005); val L = .050 * sqrt(max(.0, 1 - u * u * .96)) * kk; pos.v(q.x * (1 + .05 * kk), q.y - .012 * kk.pow(1.5) * (1 - .5 * u * u) + .006 - .010 * u * u * kk - (if (s == 1) .003 else .0), q.z + L) }
            val W = n + 1; for (s in 0..1) for (k in 0 until 5) for (i in 0 until n) { val a = s * 6 * W + k * W + i; val b = a + W; ix.addAll(if (s == 1) listOf(a, b, a + 1, b, b + 1, a + 1) else listOf(a, a + 1, b, b, a + 1, b + 1)) }; for (i in 0 until n) { val a = 5 * W + i; val b = a + 6 * W; ix.addAll(listOf(a, a + 1, b, b, a + 1, b + 1)) }
            shto(p, H, rrjete(pos, null, ix), m2) }
    }.await(); return p }

/** Jehona: e verbër, me sy të lidhur me një leckë; flokët e veshët shtypen nën shirit. */
suspend fun jehona(p: Actor): Actor {
    val M = Material.std("#fff", .95); M.map = ctex("t/lecka.webp", true, 4, false, true).also { p.tx.add(it) }; M.side = Ane.DYJA; p.mats.add(M)
    sfond {
        val hd = p.h.pjesa("head").g.position; val n = hd.size / 3; val y0 = (Vector3().setFromMatrixPosition(p.lind("LEye")).y + Vector3().setFromMatrixPosition(p.lind("REye")).y) / 2; val g = onBone(p, "Head")
        // rrezja e kokës sipas këndit, në lartësinë e syve
        var zb = 9.0; var zf = -9.0; for (i in 0 until n) if (abs(hd[i * 3 + 1] - y0) < .03) { zb = min(zb, hd[i * 3 + 2].toDouble()); zf = max(zf, hd[i * 3 + 2].toDouble()) }; val zc = (zb + zf) / 2; val NA = 48; val PI2 = PI * 2
        fun rr(a: Double, y: Double): Double { var m = .0; for (i in 0 until n) { if (abs(hd[i * 3 + 1] - y) > .011) continue; val x = hd[i * 3].toDouble(); val z = hd[i * 3 + 2] - zc; val t = atan2(x, z) - a; if (abs(atan2(sin(t), cos(t))) < .10) m = max(m, hyp(x, z)) }; return if (m == .0) .08 else m }
        // rreshtat e shiritit: pak të rrudhur, që të mos duket si unazë; te veshët shiriti kalon drejt, veshi shtypet nën të
        val RW = 5; val hh = .021; val Q = Array(RW + 1) { j -> DoubleArray(NA + 1) { i -> rr(i.toDouble() / NA * PI2, y0 + .003 + hh - 2 * hh * j / RW) }.also { q -> for ((u, v) in listOf(9 to 18, 30 to 39)) for (i in u + 1 until v) q[i] = q[u] + (q[v] - q[u]) * (i - u) / (v - u) + .004 * sin(PI * (i - u) / (v - u)) } }
        fun RB(a: Double, y: Double): Double { val f = ((a / PI2 % 1 + 1) % 1) * NA; val i = f.toInt(); val t = f - i; val j = max(.0, min(RW.toDouble(), (y0 + .003 + hh - y) / (2 * hh) * RW)); val k = min(RW - 1, j.toInt()); val w = j - k; fun q(m: Int, x: Int) = Q[m][x % NA]
            return (q(k, i) * (1 - t) + q(k, i + 1) * t) * (1 - w) + (q(k + 1, i) * (1 - t) + q(k + 1, i + 1) * t) * w }
        run { val pos = ArrayList<Float>(); val uv = ArrayList<Float>(); val ix = ArrayList<Int>(); for (j in 0..RW) for (i in 0..NA) { val a = i.toDouble() / NA * PI2; var r = (Q[j][(i - 1 + NA) % NA] + Q[j][(i + 1) % NA]) / 2; r = max(max(r, Q[j][i % NA]), (Q[max(0, j - 1)][i % NA] + Q[min(RW, j + 1)][i % NA]) / 2) + .0028 + .0011 * sin(a * 5 + j * 1.7) + (if (j % 2 == 1) .0011 else .0); pos.v(sin(a) * r, y0 + .003 + hh - 2 * hh * j / RW + .0025 * sin(a * 3 + 1), zc + cos(a) * r); uv.u(.5 + (if (a > PI) a - PI2 else a) / PI2 * .92, 1 - j.toDouble() / RW) }
            for (j in 0 until RW) for (i in 0 until NA) { val a = j * (NA + 1) + i; val b = a + NA + 1; ix.addAll(listOf(a, b, a + 1, a + 1, b, b + 1)) }; shto(p, g, rrjete(pos, uv, ix), M) }
        for (q in p.h.parts) { if (q.k != "head" && q.k != "opacity") continue; val P = q.g.position; for (i in 0 until P.size / 3) { val y = P[i * 3 + 1].toDouble(); val e = abs(y - y0 - .003) - hh; if (e > .02) continue; val x = P[i * 3].toDouble(); val z = P[i * 3 + 2] - zc; val r = hyp(x, z); val m = RB(atan2(x, z), y) + .0006; val k = if (e <= .002) 1.0 else 1 - (e - .002) / .018; if (r > m) { val f = 1 + (m / r - 1) * k * k * (3 - 2 * k); P[i * 3] = (x * f).toFloat(); P[i * 3 + 2] = (zc + z * f).toFloat() } }; q.g.version++ }
        // tri skaje që varen anash fytyrës
        for ((s, L, w, kt) in listOf(doubleArrayOf(1.0, .24, .017, .0), doubleArrayOf(1.0, .17, .014, .35), doubleArrayOf(-1.0, .12, .012, .1))) { val a0 = s * (1.35 + kt); val P = ArrayList<Float>(); val U = ArrayList<Float>(); val I = ArrayList<Int>(); val N = 12; for (k in 0..N) { val t = k.toDouble() / N; val y = y0 - t * L; val r = rr(a0, max(y, y0 - .09)) + .008 + .01 * t; val a = a0 + .05 * sin(t * 5 + kt * 9); for (e in doubleArrayOf(-1.0, 1.0)) { P.v(sin(a) * r + cos(a) * e * w * (1 - .35 * t), y, zc + cos(a) * r - sin(a) * e * w * (1 - .35 * t) + .004 * sin(t * 9)); U.u(.08 + (e + 1) * .03 + kt * .1, 1 - t) }; if (k < N) { val h = k * 2; I.addAll(listOf(h, h + 1, h + 2, h + 2, h + 1, h + 3)) } }; shto(p, g, rrjete(P, U, I), M) }
    }.await()
    // rrobat e zbehura, lëkura si dyll
    for (m in p.mats) (m.u["uCloth"] as? Color)?.setRGB(2.5, 2.7, 2.75); p.root.scale.setScalar(1.12); return p }
