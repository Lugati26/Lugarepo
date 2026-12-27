// Vizatimi 2D: e njëjta pamje në Android (android.graphics.Canvas) dhe te prova në kompjuter (Java2D).
package lugati.ui

import kotlin.math.*

enum class Shkr { S500, S700, S800, VT, MONO, SANS7, SANS9 }

/** Bojë: një ngjyrë ARGB, ose kalim ngjyrash (linear x0,y0-x1,y1; rrethor x0,y0 me rreze x1). */
class Boje(@JvmField val c: Int = -1, @JvmField val lloj: Int = 0, @JvmField val x0: Double = .0, @JvmField val y0: Double = .0, @JvmField val x1: Double = .0, @JvmField val y1: Double = .0, @JvmField val ng: IntArray? = null, @JvmField val nd: FloatArray? = null) {
    companion object {
        fun lin(x0: Double, y0: Double, x1: Double, y1: Double, vararg s: Pair<Double, String>) = Boje(-1, 1, x0, y0, x1, y1, IntArray(s.size) { ngj(s[it].second) }, FloatArray(s.size) { s[it].first.toFloat() })
        fun rad(x: Double, y: Double, r: Double, vararg s: Pair<Double, String>) = Boje(-1, 2, x, y, r, .0, IntArray(s.size) { ngj(s[it].second) }, FloatArray(s.size) { s[it].first.toFloat() })
    }
}
private val NGJ = HashMap<String, Int>()
/** "#rgb", "#rgba", "#rrggbb", "#rrggbbaa" -> ARGB */
fun ngj(h: String): Int = NGJ.getOrPut(h) { val s = h.substring(1); val v = if (s.length <= 4) s.map { "$it$it" }.joinToString("") else s; if (v.length == 6) (0xff shl 24) or v.toInt(16) else (v.substring(6).toInt(16) shl 24) or v.substring(0, 6).toInt(16) }
fun rgba(r: Int, g: Int, b: Int, a: Double) = ((a * 255 + .5).toInt().coerceIn(0, 255) shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
fun boje(h: String) = Boje(ngj(h))

/** Rrugë e vizatueshme: komanda të thjeshta (0 niset, 1 vijë, 2 kurbë, 3 mbyllet). */
class Rruge {
    @JvmField val k = ArrayList<Int>(); @JvmField val v = ArrayList<Double>(); @JvmField var kesh: Any? = null; private var cx = .0; private var cy = .0; private var sx = .0; private var sy = .0
    fun niset(x: Double, y: Double): Rruge { k.add(0); v.add(x); v.add(y); cx = x; cy = y; sx = x; sy = y; return this }
    fun vije(x: Double, y: Double): Rruge { k.add(1); v.add(x); v.add(y); cx = x; cy = y; return this }
    fun kurbe(a: Double, b: Double, c: Double, d: Double, x: Double, y: Double): Rruge { k.add(2); v.addAll(listOf(a, b, c, d, x, y)); cx = x; cy = y; return this }
    fun mbyll(): Rruge { k.add(3); cx = sx; cy = sy; return this }
    /** hark rrethi (si canvas.arc), nga këndi a te b sipas orës */
    fun hark(x: Double, y: Double, rx: Double, ry: Double, a: Double, b: Double, lidh: Boolean = false, rrot: Double = .0): Rruge { val d = cl2(b - a); val n = max(1, ceil(abs(d) / (PI / 2) - 1e-6).toInt()); val s = d / n; val t = 4.0 / 3 * tan(s / 4); val cr = cos(rrot); val sr = sin(rrot)
        fun p(u: Double, w: Double) = doubleArrayOf(x + u * rx * cr - w * ry * sr, y + u * rx * sr + w * ry * cr)
        for (i in 0 until n) { val a0 = a + i * s; val a1 = a0 + s; val c0 = cos(a0); val s0 = sin(a0); val c1 = cos(a1); val s1 = sin(a1); val q = p(c0, s0); if (i == 0) { if (lidh && k.isNotEmpty()) vije(q[0], q[1]) else niset(q[0], q[1]) }; val e = p(c0 - t * s0, s0 + t * c0); val f = p(c1 + t * s1, s1 - t * c1); val g = p(c1, s1); kurbe(e[0], e[1], f[0], f[1], g[0], g[1]) }
        return this }
    private fun cl2(d: Double) = d.coerceIn(-2 * PI, 2 * PI)
    fun rreth(x: Double, y: Double, r: Double) = hark(x, y, r, r, .0, 2 * PI).mbyll()
    companion object {
        private val kesh = HashMap<String, Rruge>()
        /** lexon një "d" të SVG-së */
        fun svg(d: String): Rruge = kesh.getOrPut(d) { val r = Rruge(); val t = Regex("[a-zA-Z]|-?(?:\\d*\\.\\d+|\\d+)(?:e-?\\d+)?").findAll(d).map { it.value }.toList(); var i = 0; var c = 'M'; var px = .0; var py = .0
            fun n() = t[i++].toDouble()
            while (i < t.size) { if (t[i][0].isLetter()) c = t[i++][0]; val rel = c.isLowerCase(); val ox = if (rel) r.cx else .0; val oy = if (rel) r.cy else .0
                when (c.uppercaseChar()) { 'M' -> { r.niset(ox + n(), oy + n()); c = if (rel) 'l' else 'L' }; 'L' -> r.vije(ox + n(), oy + n()); 'H' -> r.vije(ox + n(), r.cy); 'V' -> r.vije(r.cx, oy + n())
                    'C' -> { val a = ox + n(); val b = oy + n(); val e = ox + n(); val f = oy + n(); r.kurbe(a, b, e, f, ox + n(), oy + n()); px = e; py = f; continue }
                    'S' -> { val k = r.k.lastOrNull() == 2; val a = if (k) 2 * r.cx - px else r.cx; val b = if (k) 2 * r.cy - py else r.cy; val e = ox + n(); val f = oy + n(); r.kurbe(a, b, e, f, ox + n(), oy + n()); px = e; py = f; continue }
                    'A' -> { val rx = n(); val ry = n(); val rot = n(); val la = n() != .0; val sw = n() != .0; r.harkSvg(rx, ry, rot * PI / 180, la, sw, ox + n(), oy + n()) }
                    'Z' -> r.mbyll(); else -> i++ } }
            r } }
    private fun harkSvg(rx0: Double, ry0: Double, f: Double, la: Boolean, sw: Boolean, x2: Double, y2: Double) { val x1 = cx; val y1 = cy; if (x1 == x2 && y1 == y2) return; var rx = abs(rx0); var ry = abs(ry0); val c = cos(f); val s = sin(f); val dx = (x1 - x2) / 2; val dy = (y1 - y2) / 2; val xp = c * dx + s * dy; val yp = -s * dx + c * dy
        val l = xp * xp / (rx * rx) + yp * yp / (ry * ry); if (l > 1) { rx *= sqrt(l); ry *= sqrt(l) }; val q = (if (la != sw) 1 else -1) * sqrt(max(.0, (rx * rx * ry * ry - rx * rx * yp * yp - ry * ry * xp * xp) / (rx * rx * yp * yp + ry * ry * xp * xp))); val cxp = q * rx * yp / ry; val cyp = -q * ry * xp / rx
        val mx = c * cxp - s * cyp + (x1 + x2) / 2; val my = s * cxp + c * cyp + (y1 + y2) / 2; val a = atan2((yp - cyp) / ry, (xp - cxp) / rx); var b = atan2((-yp - cyp) / ry, (-xp - cxp) / rx); if (sw && b < a) b += 2 * PI; if (!sw && b > a) b -= 2 * PI; hark(mx, my, rx, ry, a, b, true, f) }
}

/** Foto e gatshme për vizatim 2D. */
interface Figure { val w: Int; val h: Int; fun liro() }

interface Kanavace {
    fun ruaj(); fun kthe()
    fun zhvendos(x: Double, y: Double); fun rrotullo(a: Double); fun shkalle(x: Double, y: Double)
    fun prerje(x: Double, y: Double, w: Double, h: Double, r: Double = .0)
    /** tejdukshmëria për gjithçka që vjen më pas, derisa të kthehet gjendja */
    fun alfa(a: Double)
    fun kuti(x: Double, y: Double, w: Double, h: Double, b: Boje, r: Double = .0)
    fun kutiVije(x: Double, y: Double, w: Double, h: Double, tr: Double, b: Boje, r: Double = .0)
    /** hije e butë rreth një kutie të rrumbullakosur */
    fun hije(x: Double, y: Double, w: Double, h: Double, r: Double, blur: Double, c: Int)
    fun mbush(p: Rruge, b: Boje)
    fun vije(p: Rruge, tr: Double, b: Boje, rrumb: Boolean = true)
    fun figure(f: Figure, sx: Double, sy: Double, sw: Double, sh: Double, x: Double, y: Double, w: Double, h: Double)
    /** x: majtas, y: vija bazë; hije: ngjyra e hijes së shkronjave, blur, zhvendosja poshtë */
    fun tekst(t: String, x: Double, y: Double, f: Shkr, m: Double, b: Boje, hije: Int = 0, blur: Double = .0, dy: Double = .0)
}

/** Tabelë jashtë ekranit që bëhet teksturë. */
interface Tabele : Kanavace { fun foto(): lugati.m3.Foto
    /** e bën krejt të tejdukshme një pjesë */
    fun pastro(x: Double, y: Double, w: Double, h: Double)
    /** e njëjta tabelë si figurë, për ta vizatuar diku tjetër */
    val pamje: Figure }
