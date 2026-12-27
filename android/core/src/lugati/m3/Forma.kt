// Format e gatshme: plan, kuti, cilindër, sferë, torus, trup i ngritur nga një skicë.
package lugati.m3

import kotlin.math.*

object Forma {
    private class N { val p = ArrayList<Float>(); val n = ArrayList<Float>(); val u = ArrayList<Float>(); val i = ArrayList<Int>()
        fun k(x: Double, y: Double, z: Double, a: Double, b: Double, c: Double, s: Double, t: Double) { p.add(x.toFloat()); p.add(y.toFloat()); p.add(z.toFloat()); n.add(a.toFloat()); n.add(b.toFloat()); n.add(c.toFloat()); u.add(s.toFloat()); u.add(t.toFloat()) }
        val nr get() = p.size / 3
        fun g() = Geometry().also { it.position = p.toFloatArray(); it.normal = n.toFloatArray(); it.uv = u.toFloatArray(); it.index = i.toIntArray() } }

    fun plan(w: Double, h: Double, gx: Int = 1, gy: Int = 1): Geometry { val b = N(); val w2 = w / 2; val h2 = h / 2
        for (iy in 0..gy) { val y = iy * h / gy - h2; for (ix in 0..gx) b.k(ix * w / gx - w2, -y, 0.0, 0.0, 0.0, 1.0, ix.toDouble() / gx, 1 - iy.toDouble() / gy) }
        for (iy in 0 until gy) for (ix in 0 until gx) { val a = ix + (gx + 1) * iy; val c = ix + (gx + 1) * (iy + 1); val d = c + 1; val e = a + 1; b.i.addAll(listOf(a, c, e, c, d, e)) }
        return b.g() }

    fun kuti(w: Double, h: Double, d: Double): Geometry { val b = N()
        fun f(u: Int, v: Int, q: Int, ud: Int, vd: Int, W: Double, H: Double, D: Double) { val o = b.nr
            for (iy in 0..1) for (ix in 0..1) { val c = DoubleArray(3); val m = DoubleArray(3); c[u] = (ix * W - W / 2) * ud; c[v] = (iy * H - H / 2) * vd; c[q] = D / 2; m[q] = if (D > 0) 1.0 else -1.0; b.k(c[0], c[1], c[2], m[0], m[1], m[2], ix.toDouble(), 1.0 - iy) }
            b.i.addAll(listOf(o, o + 2, o + 1, o + 2, o + 3, o + 1)) }
        f(2, 1, 0, -1, -1, d, h, w); f(2, 1, 0, 1, -1, d, h, -w); f(0, 2, 1, 1, 1, w, d, h); f(0, 2, 1, 1, -1, w, d, -h); f(0, 1, 2, 1, -1, w, h, d); f(0, 1, 2, -1, -1, w, h, -d)
        return b.g() }

    fun cilinder(rt: Double, rb: Double, h: Double, rs: Int = 32, hs: Int = 1, hapur: Boolean = false, t0: Double = 0.0, tl: Double = PI * 2): Geometry { val b = N(); val h2 = h / 2; val sl = (rb - rt) / h; val R = ArrayList<IntArray>()
        for (y in 0..hs) { val v = y.toDouble() / hs; val r = v * (rb - rt) + rt; R.add(IntArray(rs + 1) { x -> val u = x.toDouble() / rs; val t = u * tl + t0; val s = sin(t); val c = cos(t); val l = hyp(s, sl, c); b.k(r * s, -v * h + h2, r * c, s / l, sl / l, c / l, u, 1 - v); b.nr - 1 }) }
        for (x in 0 until rs) for (y in 0 until hs) { val a = R[y][x]; val c = R[y + 1][x]; val d = R[y + 1][x + 1]; val e = R[y][x + 1]; if (rt > 0 || y != 0) b.i.addAll(listOf(a, c, e)); if (rb > 0 || y != hs - 1) b.i.addAll(listOf(c, d, e)) }
        if (!hapur) for (lart in listOf(true, false)) { val r = if (lart) rt else rb; if (r <= 0) continue; val sg = if (lart) 1.0 else -1.0; val c0 = b.nr
            for (x in 1..rs) b.k(0.0, h2 * sg, 0.0, 0.0, sg, 0.0, .5, .5); val c1 = b.nr
            for (x in 0..rs) { val t = x.toDouble() / rs * tl + t0; val c = cos(t); val s = sin(t); b.k(r * s, h2 * sg, r * c, 0.0, sg, 0.0, c * .5 + .5, s * .5 * sg + .5) }
            for (x in 0 until rs) if (lart) b.i.addAll(listOf(c1 + x, c1 + x + 1, c0 + x)) else b.i.addAll(listOf(c1 + x + 1, c1 + x, c0 + x)) }
        return b.g() }

    fun sfere(r: Double, ws: Int = 32, hs: Int = 16, p0: Double = 0.0, pl: Double = PI * 2, t0: Double = 0.0, tl: Double = PI): Geometry { val b = N(); val te = min(t0 + tl, PI); val G = ArrayList<IntArray>()
        for (iy in 0..hs) { val v = iy.toDouble() / hs; var uo = 0.0; if (iy == 0 && t0 == 0.0) uo = .5 / ws else if (iy == hs && te == PI) uo = -.5 / ws
            G.add(IntArray(ws + 1) { ix -> val u = ix.toDouble() / ws; val x = -cos(p0 + u * pl) * sin(t0 + v * tl); val y = cos(t0 + v * tl); val z = sin(p0 + u * pl) * sin(t0 + v * tl); val l = hyp(x, y, z); b.k(r * x, r * y, r * z, x / l, y / l, z / l, u + uo, 1 - v); b.nr - 1 }) }
        for (iy in 0 until hs) for (ix in 0 until ws) { val a = G[iy][ix + 1]; val c = G[iy][ix]; val d = G[iy + 1][ix]; val e = G[iy + 1][ix + 1]; if (iy != 0 || t0 > 0) b.i.addAll(listOf(a, c, e)); if (iy != hs - 1 || te < PI) b.i.addAll(listOf(c, d, e)) }
        return b.g() }

    fun torus(r: Double, tb: Double, rs: Int = 12, ts: Int = 48, arc: Double = PI * 2): Geometry { val b = N()
        for (j in 0..rs) for (i in 0..ts) { val u = i.toDouble() / ts * arc; val v = j.toDouble() / rs * PI * 2; val x = (r + tb * cos(v)) * cos(u); val y = (r + tb * cos(v)) * sin(u); val z = tb * sin(v); val a = x - r * cos(u); val c = y - r * sin(u); val l = hyp(a, c, z).let { if (it == 0.0) 1.0 else it }; b.k(x, y, z, a / l, c / l, z / l, i.toDouble() / ts, j.toDouble() / rs) }
        for (j in 1..rs) for (i in 1..ts) { val a = (ts + 1) * j + i - 1; val c = (ts + 1) * (j - 1) + i - 1; val d = (ts + 1) * (j - 1) + i; val e = (ts + 1) * j + i; b.i.addAll(listOf(a, c, e, c, d, e)) }
        return b.g() }

    /** ExtrudeGeometry për skica të mbyllura e të fryra: skaj [v], thellësi [d]; faqet janë të rrafshëta */
    fun nxirre(sk: List<Vector2>, d: Double, v: Double, seg: Int = 3): Geometry {
        var P = sk; if (P.size > 2 && P.first().x == P.last().x && P.first().y == P.last().y) P = P.dropLast(1); var ar = 0.0; for (i in P.indices) { val a = P[i]; val b = P[(i + 1) % P.size]; ar += a.x * b.y - b.x * a.y }; if (ar > 0) P = P.reversed(); val n = P.size
        val M = Array(n) { i -> val a = P[(i + n - 1) % n]; val p = P[i]; val b = P[(i + 1) % n]; val px = p.x - a.x; val py = p.y - a.y; val nx = b.x - p.x; val ny = b.y - p.y; val c = px * ny - py * nx
            if (abs(c) > 2.220446049250313e-16) { val pl = hyp(px, py); val nl = hyp(nx, ny); val ax = a.x - py / pl; val ay = a.y + px / pl; val bx = b.x - ny / nl; val by = b.y + nx / nl; val sf = ((bx - ax) * ny - (by - ay) * nx) / c; val tx = ax + px * sf - p.x; val ty = ay + py * sf - p.y; val l = tx * tx + ty * ty; val k = if (l <= 2) 1.0 else sqrt(l / 2); Vector2(tx / k, ty / k) }
            else { val l = hyp(px, py); Vector2(-py / l, px / l) } }
        val L = ArrayList<DoubleArray>(); fun shtrese(bs: Double, z: Double) { val r = DoubleArray(n * 3); for (i in 0 until n) { r[i * 3] = P[i].x + M[i].x * bs; r[i * 3 + 1] = P[i].y + M[i].y * bs; r[i * 3 + 2] = z }; L.add(r) }
        for (b in 0 until seg) { val t = b.toDouble() / seg; shtrese(v * sin(t * PI / 2) - v, -v * cos(t * PI / 2)) }; shtrese(0.0, 0.0); shtrese(0.0, d); for (b in seg - 1 downTo 0) { val t = b.toDouble() / seg; shtrese(v * sin(t * PI / 2) - v, d + v * cos(t * PI / 2)) }
        val o = ArrayList<Float>(); fun k(s: Int, i: Int) { for (j in 0..2) o.add(L[s][i * 3 + j].toFloat()) }; val z = L.size - 1
        for (i in 1 until n - 1) { k(0, i); k(0, i + 1); k(0, 0); k(z, 0); k(z, i + 1); k(z, i) }
        for (j in 0 until n) { val q = (j + n - 1) % n; for (s in 0 until z) { k(s, j); k(s, q); k(s + 1, j); k(s, q); k(s + 1, q); k(s + 1, j) } }
        return Geometry().also { it.position = o.toFloatArray(); it.index = IntArray(o.size / 3) { i -> i }; it.computeVertexNormals() } }
    /** drejtkëndësh me cepa të rrumbullakosur (kurbë kuadratike, 8 pjesë) */
    fun rrumbull(w: Double, h: Double, r: Double): List<Vector2> { val a = w / 2; val b = h / 2; val P = ArrayList<Vector2>(); fun p(x: Double, y: Double) { val l = P.lastOrNull(); if (l == null || l.x != x || l.y != y) P.add(Vector2(x, y)) }
        fun q(cx: Double, cy: Double, x: Double, y: Double) { val s = P.last(); val sx = s.x; val sy = s.y; for (i in 1..8) { val t = i / 8.0; val u = 1 - t; if (i == 8) p(x, y) else p(u * u * sx + 2 * u * t * cx + t * t * x, u * u * sy + 2 * u * t * cy + t * t * y) } }
        p(-a + r, -b); p(a - r, -b); q(a, -b, a, -b + r); p(a, b - r); q(a, b, a - r, b); p(-a + r, b); q(-a, b, -a, b - r); p(-a, -b + r); q(-a, -b, -a + r, -b); return P }
}
