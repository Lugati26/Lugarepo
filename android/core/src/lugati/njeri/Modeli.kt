// Skedari i një personi: gjeometria, kockat, format e fytyrës; pastaj nëndarje e lëmuar që silueta të jetë e rrumbullakët.
package lugati.njeri

import lugati.*
import lugati.m3.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.*

class Pjese(val k: String, val g: Geometry, val m: Boolean)
class Model(val names: Array<String>, val par: IntArray, val bw: Array<DoubleArray>, val mn: Array<String>, val parts: List<Pjese>) {
    /** kopje me gjeometri të vetën, që dy figura të mos e ndajnë */
    fun pjesa(k: String) = parts.first { it.k == k }
}

/** Lexues i vogël i JSON-it: objekte -> Map, vargje -> List, numra -> Double. */
class Json(private val s: String) {
    private var i = 0
    fun lexo(): Any? { ws(); return when (s[i]) { '{' -> { i++; val m = LinkedHashMap<String, Any?>(); ws(); if (s[i] == '}') { i++; return m }; while (true) { ws(); val k = str(); ws(); i++; m[k] = lexo(); ws(); if (s[i++] == '}') break }; m }
        '[' -> { i++; val l = ArrayList<Any?>(); ws(); if (s[i] == ']') { i++; return l }; while (true) { l.add(lexo()); ws(); if (s[i++] == ']') break }; l }
        '"' -> str(); 't' -> { i += 4; true }; 'f' -> { i += 5; false }; 'n' -> { i += 4; null }
        else -> { val a = i; while (i < s.length && s[i] in "+-0123456789.eE") i++; s.substring(a, i).toDouble() } } }
    private fun ws() { while (s[i] == ' ' || s[i] == '\n' || s[i] == '\r' || s[i] == '\t') i++ }
    private fun str(): String { i++; val a = i; while (s[i] != '"' && s[i] != '\\') i++; if (s[i] == '"') return s.substring(a, i++); val b = StringBuilder(s.substring(a, i)); while (s[i] != '"') { if (s[i] == '\\') { i++; when (val c = s[i]) { 'n' -> b.append('\n'); 't' -> b.append('\t'); 'r' -> b.append('\r'); 'b' -> b.append('\b'); 'f' -> b.append('\u000c'); 'u' -> { b.append(s.substring(i + 1, i + 5).toInt(16).toChar()); i += 4 }; else -> b.append(c) } } else b.append(s[i]); i++ }; i++; return b.toString() }
}
@Suppress("UNCHECKED_CAST") fun obj(x: Any?) = x as Map<String, Any?>
@Suppress("UNCHECKED_CAST") fun lst(x: Any?) = x as List<Any?>
fun num(x: Any?) = (x as Number).toDouble()
fun nri(x: Any?) = (x as Number).toInt()

fun koka(b: ByteArray): Pair<Map<String, Any?>, Int> { val bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN); val hl = bb.getInt(0); return obj(Json(String(b, 4, hl, Charsets.UTF_8)).lexo()) to 4 + hl }

fun parse(b: ByteArray): Model {
    val (h, o) = koka(b); val bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN); val parts = ArrayList<Pjese>()
    for (q in lst(h["parts"])) { val p = obj(q); val g = Geometry(); val n = nri(p["n"]); val a = o + nri(p["p"]); val nn = o + nri(p["nn"]); val uv = o + nri(p["uv"]); val bi = o + nri(p["bi"]); val bw = o + nri(p["bw"]); val ix = o + nri(p["ix"]); val ni = nri(p["ni"])
        g.position = FloatArray(n * 3) { bb.getShort(a + it * 2) / 10000f }; g.normal = FloatArray(n * 3) { max(-1f, bb.getShort(nn + it * 2) / 32767f) }
        g.uv = FloatArray(n * 2) { val v = bb.getShort(uv + it * 2) / 16000f; if (it and 1 == 0) v else 1 - v }; g.skinIndex = b.copyOfRange(bi, bi + n * 4); g.skinWeight = b.copyOfRange(bw, bw + n * 4)
        g.index = IntArray(ni) { bb.getShort(ix + it * 2).toInt() and 0xffff }
        (p["m"] as List<*>?)?.let { m -> g.morphs = Array(m.size) { i -> val e = m[i]; if (e is List<*>) { val s = o + nri(e[0]); val k = (num(e[1]) / 12700).toFloat(); FloatArray(n * 3) { b[s + it] * k } } else null } }
        parts.add(Pjese(p["k"] as String, g, g.morphs != null)) }
    val r = Model(lst(h["names"]).map { it as String }.toTypedArray(), lst(h["par"]).map { nri(it) }.toIntArray(), lst(h["bw"]).map { x -> lst(x).map { num(it) }.toDoubleArray() }.toTypedArray(), lst(h["mn"]).map { it as String }.toTypedArray(), parts)
    smooth(r); for (p in parts) { p.g.qendra.set(.0, 1.0, .0); p.g.rrezja = 3.0 }; return r
}

private val NIV = mapOf("head" to 1, "body" to 1, "opacity" to 1, "eye" to 1, "helmet" to 1, "equipment" to 1)
private fun key(p: FloatArray, i: Int): Int = (floor(p[i * 3] * 5e3 + .5).toInt() * 73856093) xor (floor(p[i * 3 + 1] * 5e3 + .5).toInt() * 19349663) xor (floor(p[i * 3 + 2] * 5e3 + .5).toInt() * 83492791)
private fun smooth(h: Model) { // një nëndarje e lëmuar (Phong): normalet mblidhen edhe mes pjesëve që takohen
    val G = HashMap<Int, DoubleArray>()
    for (p in h.parts) { if (p.k == "opacity") continue; val a = p.g.position; val nn = p.g.normal!!; for (i in 0 until p.g.n) { val n = G.getOrPut(key(a, i)) { DoubleArray(3) }; for (c in 0..2) n[c] += nn[i * 3 + c].toDouble() } }
    for (n in G.values) { val l = hyp(n[0], n[1], n[2]).let { if (it == 0.0) 1.0 else it }; for (c in 0..2) n[c] /= l }
    for (p in h.parts) if ((NIV[p.k] ?: 0) > 0 && !(p.k == "opacity" && p.g.index.size > 9000) /* flokët e dendur s'kanë nevojë */) { val op = p.k == "opacity"; sub(p.g) { P, i -> if (op) null else G[key(P, i)] } }
}
private fun sub(g: Geometry, nOf: (FloatArray, Int) -> DoubleArray?) {
    val n = g.n; val I = g.index; val P = g.position; val E = HashMap<Long, Int>(I.size); val ea = IntArray(I.size); val eb = IntArray(I.size); var ne = 0; val out = IntArray(I.size * 4)
    fun mid(a: Int, b: Int): Int { val k = if (a < b) a.toLong() * 65536 + b else b.toLong() * 65536 + a; return E.getOrPut(k) { ea[ne] = a; eb[ne] = b; n + ne++ } }
    var o = 0; var t = 0; while (t < I.size) { val a = I[t]; val b = I[t + 1]; val c = I[t + 2]; val x = mid(a, b); val y = mid(b, c); val z = mid(c, a); for (v in intArrayOf(a, x, z, x, b, y, z, y, c, x, y, z)) out[o++] = v; t += 3 }
    val e = ne; val N = n + e; val np = P.copyOf(N * 3); val m = DoubleArray(3)
    for (i in 0 until e) { val a = ea[i]; val b = eb[i]; val na = nOf(P, a); val nb = nOf(P, b); for (c in 0..2) m[c] = (P[a * 3 + c].toDouble() + P[b * 3 + c]) / 2
        if (na != null && nb != null) { var da = 0.0; var db = 0.0; for (c in 0..2) { da += (m[c] - P[a * 3 + c]) * na[c]; db += (m[c] - P[b * 3 + c]) * nb[c] }; val al = .72 * cl((na[0] * nb[0] + na[1] * nb[1] + na[2] * nb[2] - .2) / .4, .0, 1.0); for (c in 0..2) m[c] -= al * (da * na[c] + db * nb[c]) / 2 }
        for (c in 0..2) np[(n + i) * 3 + c] = m[c].toFloat() }
    fun avg(s: FloatArray, k: Int, nrm: Boolean): FloatArray { val r = s.copyOf(N * k); for (i in 0 until e) { val q = (n + i) * k; var l = 0.0; for (c in 0 until k) { val v = (s[ea[i] * k + c] + s[eb[i] * k + c]) / 2; r[q + c] = v; l += v * v }; if (nrm) { val f = (1 / sqrt(l).let { if (it == 0.0) 1.0 else it }).toFloat(); for (c in 0 until k) r[q + c] *= f } }; return r }
    val si = g.skinIndex!!; val sw = g.skinWeight!!; val SI = si.copyOf(N * 4); val SW = sw.copyOf(N * 4); val B = IntArray(8); val W = IntArray(8)
    for (i in 0 until e) { var k = 0; for (v in intArrayOf(ea[i], eb[i])) for (c in 0..3) { val w = sw[v * 4 + c].toInt() and 255; if (w == 0) continue; val b = si[v * 4 + c].toInt() and 255; var q = 0; while (q < k && B[q] != b) q++; if (q == k) { B[k] = b; W[k++] = w } else W[q] += w }
        for (a in 1 until k) { val w = W[a]; val b = B[a]; var j = a - 1; while (j >= 0 && W[j] < w) { W[j + 1] = W[j]; B[j + 1] = B[j]; j-- }; W[j + 1] = w; B[j + 1] = b }
        val kk = min(4, k); var tt = 0; for (j in 0 until kk) tt += W[j]; var r = 255; for (c in 0 until kk) { val w = if (c == kk - 1) r else floor(W[c].toDouble() / tt * 255 + .5).toInt(); val q = max(0, min(r, w)); SI[(n + i) * 4 + c] = B[c].toByte(); SW[(n + i) * 4 + c] = q.toByte(); r -= q } }
    g.position = np; g.normal = avg(g.normal!!, 3, true); g.uv = avg(g.uv!!, 2, false); g.skinIndex = SI; g.skinWeight = SW; g.index = out
    g.morphs = g.morphs?.let { a -> Array(a.size) { i -> a[i]?.let { avg(it, 3, false) } } }; g.version++
}
