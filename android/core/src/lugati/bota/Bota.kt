// Lifti, korridoret, drita, kamera. Port i world.js; gjeometria e pjekur vjen nga skedarët (g/*.bin, b/*).
package lugati.bota

import lugati.*
import lugati.gl.*
import lugati.m3.*
import lugati.njeri.*
import lugati.ui.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.*

const val DW = .62; const val DH = 2.12; const val CW = .98; const val CD = 1.95; const val CH = 2.4
const val LK = DH + .13
val THEMES = listOf("banesa", "spital", "zyra", "bodrum")

private class Md(val t: String?, val c: String, val r: Double, val m: Double, val e: String? = null)
// materialet: [tekstura, ngjyra, vrazhdësia, metali]
private val M0 = mapOf("dark" to Md(null, "#1b1c1d", .7, .2), "trim" to Md(null, "#8d8f90", .34, .9), "chrome" to Md(null, "#b5b7b9", .16, 1.0), "white" to Md(null, "#cfcdc4", .6, .0), "void" to Md(null, "#050505", 1.0, .0), "rubber" to Md(null, "#161616", .8, .0), "frame" to Md("frame", "#ffffff", 1.0, .75), "exit" to Md(null, "#000", .5, .0, "exit"))
private val MAT = mapOf(
    "cab" to M0 + mapOf("floor" to Md("frame", "#6b6d70", 1.0, .3), "steel" to Md("steel", "#ffffff", 1.0, .92), "panel" to Md(null, "#000", .5, .0, "cabl"), "red" to Md(null, "#200", .5, .0, "red")),
    "banesa" to M0 + mapOf("floor" to Md("terrazzo", "#fff", .62, .0), "wall" to Md("wallb", "#fff", 1.0, .0), "dado" to Md("dadob", "#fff", 1.0, .0), "ceil" to Md("ceilb", "#fff", 1.0, .0), "door" to Md("door", "#fff", 1.0, .0), "jamb" to Md(null, "#4a2c17", .45, .0), "skirt" to Md(null, "#3a2a1c", .5, .0), "radi" to Md(null, "#c9c4b2", .42, .0), "meter" to Md("@meter", "#fff", .5, .2), "mat" to Md("rug", "#fff", 1.0, .0), "night" to Md("@night", "#000", .1, .0, "night")),
    "spital" to M0 + mapOf("floor" to Md("floors", "#fff", .5, .0), "wall" to Md("walls", "#fff", 1.0, .0), "dado" to Md("tile", "#fff", .75, .0), "ceil" to Md("oceil", "#fff", 1.0, .0), "hdoor" to Md("hdoor", "#fff", 1.0, .0), "hdoor2" to Md("hdoor", "#fff", 1.0, .0), "skirt" to Md(null, "#6f8a80", .4, .0), "rail" to Md(null, "#5f7f74", .35, .0), "cloth" to Md("cloth", "#fff", 1.0, .0), "bag" to Md(null, "#b9c4bd", .2, .0), "meter" to Md("@fire", "#fff", .4, .0)),
    "zyra" to M0 + mapOf("floor" to Md("carpet", "#fff", 1.0, .0), "wall" to Md("wallo", "#fff", 1.0, .0), "ceil" to Md("oceil", "#fff", 1.0, .0), "odoor" to Md("odoor", "#fff", 1.0, .0), "jamb" to Md(null, "#b9b6ad", .5, .0), "skirt" to Md(null, "#33363a", .5, .0), "glass" to Md(null, "#0a0d0f", .06, .2), "cabi" to Md("@cab", "#fff", .42, .5), "box" to Md("box", "#fff", 1.0, .0), "water" to Md(null, "#6d8fa3", .08, .1), "board" to Md("@board", "#fff", .5, .0), "sheet" to Md("@sheet", "#fff", .8, .0)),
    "bodrum" to M0 + mapOf("floor" to Md("floork", "#fff", 1.0, .0), "wall" to Md("wallk", "#fff", 1.0, .0), "ceil" to Md("ceilk", "#fff", 1.0, .0), "mdoor" to Md("mdoor", "#fff", 1.0, .35), "pipe" to Md("pipe", "#fff", 1.0, .5), "pipe2" to Md("rust", "#fff", 1.0, .3), "rust" to Md("rust", "#c8c0b8", 1.0, .4), "red2" to Md(null, "#7a1712", .45, .3), "meter2" to Md("@elec", "#fff", .5, .4), "box" to Md("box", "#cfc7bb", 1.0, .0)))
private val LAMP = Regex("^(tube|panel|bulb)\\d$")

/** Një fletë e derës: rrjetë që shtypet nga goditjet. */
class Flete(val s: Double, val w: Double, val h: Double, val X: Int, val Y: Int, val x: Mesh, val e: Mesh) : Object3D() { @JvmField val H = FloatArray((X + 1) * (Y + 1)) }
class Korridor(val k: String) { val g = Group(); val M = ArrayList<Mesh>(); var f = DoubleArray(8); var l: Tekstur? = null; var env: Tekstur? = null; var lamps: List<DoubleArray> = emptyList(); var p: Premtim<Unit>? = null; var d = false }
class Zjarr(val p: Vector3, var k: Double)

/** ku rri lojtari: afër murit të pasëm, që dera të mos jetë mbi të */
const val KZ = 1.76

class Bota(@JvmField val gl: Gl, @JvmField val low: Boolean) {
    @JvmField val V_ = Vizatues(gl, low)
    @JvmField val s = Scene(); @JvmField val c = PerspectiveCamera(66.0, 1.0, .04, 40.0); @JvmField val cab = Group(); @JvmField val kor = Group()
    @JvmField var t = .0; @JvmField var door = 1.0; @JvmField var gap = .0; @JvmField var broken = false; @JvmField var flyT = .0; @JvmField var off = doubleArrayOf(.0, .0); @JvmField var of = doubleArrayOf(.0, .0); @JvmField var ov = doubleArrayOf(.0, .0); @JvmField var shake = .0; @JvmField var yaw = .0; @JvmField var yawS = .0; @JvmField var yawK = .0; @JvmField var pitch = .0; @JvmField var pitS = .0; @JvmField var zoom = .0; @JvmField var zs = .0
    @JvmField val aim = Vector2(); @JvmField val aimS = Vector2(); @JvmField var torchOn = true; @JvmField var power = 1.0; @JvmField var powerT = 1.0; @JvmField var red = .0; @JvmField var redT = .0; @JvmField var hall = 1.0; @JvmField var hallT = 1.0; @JvmField var flick = .0; @JvmField var hurt = .0; @JvmField var ex = 1.3; @JvmField val pos = Vector3(.0, 1.63, KZ); @JvmField var dawnT = .0; @JvmField var ride = false; @JvmField var fov = 66.0; @JvmField var grain = 1.0; @JvmField var flash = .0
    @JvmField var pf = 1.0; @JvmField var hf = 1.0; @JvmField var hf2 = 1.0; @JvmField var shut = .0; @JvmField var calm = false; @JvmField var agim = false; @JvmField var mir = false; @JvmField var tI = 30.0; @JvmField var tx = .0; @JvmField var ty = .0; @JvmField var dy = Double.NaN; @JvmField var tD = 1.0; private var tDs = 1.0
    /** kontrolli me dritë, errësira, bateria, shkrepsa */
    @JvmField var insp = false; @JvmField var insK = .0; @JvmField var insD = 2.28; private var insA = false; @JvmField var terr = false; @JvmField var terrS = .0; @JvmField var batK = 1.0; @JvmField var zj: Zjarr? = null; private var zjk = false
    @JvmField val torch = SpotLight("#ffe9cf", .0, 14.0, .40, .85, 1.7)
    @JvmField val pl = Array(4) { PointLight(arrayOf("#ffe8c4", "#ffe8c4", "#eaf3ff", "#ff2a16")[it], .0, 9.0, 1.7) }
    @JvmField val cL = arrayOf(C("#000"), C("#000"), C("#000")); private val cLP = arrayOf(V(.0, 2.3, 1.0), V(.0, 1.3, -.6), V(.86, 2.35, .1)); private val cLS = V(1.0, 1.0, 1.0); private val cBox = arrayOf(V(-CW, .0, -.08), V(CW, CH, CD), V(.0, 1.35, 1.0))
    @JvmField val kL = arrayOf(C("#000"), C("#000"), C("#000")); private val kLP = arrayOf(V(.0, 2.6, -1.9), V(.0, 2.6, -5.3), V(.0, 1.9, .6)); private val kLS = V(1.0, 1.0, 1.0); private val kBox = arrayOf(V(-1.32, .0, -12.4), V(1.32, 2.72, -.34), V(.0, 1.35, -2.9))
    private val uC: HashMap<String, Any?> = hashMapOf("uL" to cL, "uLP" to cLP, "uLS" to cLS, "uBox" to cBox); private val uK: HashMap<String, Any?> = hashMapOf("uL" to kL, "uLP" to kLP, "uLS" to kLS, "uBox" to kBox)
    @JvmField val cache = HashMap<String, Korridor>(); private var lm: Map<String, DoubleArray> = emptyMap()
    @JvmField val cabM = ArrayList<Mesh>(); @JvmField var leaf: List<Flete> = emptyList(); @JvmField var env0: Tekstur? = null; @JvmField var k = "banesa"; @JvmField var kq: Korridor? = null; private var kc = arrayOf("#fff", "#fff"); @JvmField var kI = 1.0; private var thn = 0
    lateinit var mirror: Mesh; @JvmField val pq = Vizatues.Pasqyre(if (low) 512 else 1024, if (low) 512 else 900, if (low) 0 else 2)
    private lateinit var dT: Tekstur; private lateinit var bT: Tekstur; private var sn = -9
    /** ekrani: madhësia në njësi të ndërfaqes (dp), dendësia, dhe sipërfaqja e vërtetë në piksela */
    @JvmField var iw = 360.0; @JvmField var ih = 640.0; @JvmField var dpr = 2.0; @JvmField var sw = 0; @JvmField var sh = 0; @JvmField var pr = .0; @JvmField var pr0 = .0
    @JvmField var R: Cel? = null; private var a: Cel? = null; private var b: Cel? = null; private var c2: Cel? = null; private var d: Cel? = null
    /** prova: mos vizato; menyja: pamja është e mbuluar */
    @JvmField var skip = false; @JvmField var mbuluar = false

    init {
        c.layers = 1 or 4 /* 4: ata që pasqyra s'ka nevojë t'i vizatojë */; s.add(cab, kor)
        torch.castShadow = true; torch.mapSize = if (low) 512 else 1024; torch.bias = -.0006; torch.normalBias = .012; s.add(torch, torch.target); for (p in pl) s.add(p); pl[2].position.set(.0, 2.22, .95); pl[3].position.set(.8, 2.25, .15)
        hiqTex = { V_.hiq(it) }; hiqGjeo = { V_.hiq(it) }; hiqSk = { V_.hiq(it) }
    }
    suspend fun load() { if (lm.isEmpty()) lm = sfond { val h = obj(Json(String(P.hap("m/lm.json"), Charsets.UTF_8)).lexo()); h.mapValues { (_, v) -> lst(v).map { num(it) }.toDoubleArray() } }.await(); if (cabM.isEmpty()) cabin() }
    private fun btex(n: String) = tex("b/$n.webp", true, 4)
    private fun mat(T0: Map<String, Md>, k: String, lmT: Tekstur, u: HashMap<String, Any?>): Material {
        val d = T0[k] ?: T0[k.replace(Regex("\\d$"), "")] ?: Md(null, "#888", .6, .0); val e = if (LAMP.matches(k)) "lamp" + k.last() else d.e
        if (e != null) { val q = Material.baze("#000"); if (e == "night") { q.map = btex("night"); q.color.set("#fff") }; if (e == "exit") { q.map = btex("exit"); q.color.setScalar(1.6) }; q.e = e; return q }
        val m = Material.std(d.c, d.r, d.m); if (d.t != null) { if (d.t[0] == '@') m.map = btex(d.t.substring(1)) else { m.map = tex("t/e_${d.t}.webp", true, 8, true); m.normalMap = tex("t/e_${d.t}_n.webp", false, 4, true); m.has("NMR") } }
        m.lightMap = lmT; m.has("LIT"); m.u = u; return m }
    private fun build(k: String, b: ByteArray, lmT: Tekstur, u: HashMap<String, Any?>, grp: Object3D, R: ArrayList<Mesh>): Map<String, Any?> { val (h, o) = koka(b); val bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN)
        for (x in lst(h["m"])) { val q = obj(x); val n = nri(q["n"]); val ni = nri(q["ni"]); var p = o + nri(q["o"]); fun f(m: Int) = FloatArray(m) { bb.getFloat(p + it * 4) }.also { p += m * 4 }
            val g = Geometry(); g.position = f(n * 3); g.normal = f(n * 3); g.uv = f(n * 2); g.uv1 = f(n * 2); g.index = IntArray(ni) { bb.getInt(p + it * 4) }
            val nm = q["k"] as String; val w = Mesh(g, mat(MAT[k]!!, nm, lmT, u)); w.name = nm; w.receiveShadow = true; w.matrixAutoUpdate = false; grp.add(w); R.add(w) }
        return h }
    private fun lmTex(n: String) = tex("t/l_$n.webp", false, 1, false, false, false)
    /** ambienti i pjekur për pasqyrime: shtatë nivele kubi në RGB9E5 */
    private fun envTex(n: String): Premtim<Tekstur> = sfond { val b = P.hap("b/$n.env"); val L = ArrayList<ByteBuffer>(); var o = 4; val pl = b[1].toInt() == 1
        for (l in 0..6) { val w = 256 shr l; for (f in 0..5) { val d = ByteBuffer.allocateDirect(w * w * 4).order(ByteOrder.nativeOrder())
            if (l == 0 && !pl) { val r = ByteArray(w * 4); for (y in 0 until w) { for (x in 0 until w) System.arraycopy(b, o + ((y / 2) * (w / 2) + x / 2) * 4, r, x * 4, 4); d.put(r) }; o += w * w } else { d.put(b, o, w * w * 4); o += w * w * 4 }; d.position(0); L.add(d) }; if (l == 0 && !pl) o = 4 }
        Tekstur().also { it.kub = true; it.kubW = 256; it.kubet = L.toTypedArray(); it.version = 1 } }
    private suspend fun cabin() {
        val b = sfond { P.hap("g/cab.bin") }.await(); val l = lmTex("cab"); cLS.fromArray(lm["cab"]!!); val M = ArrayList<Mesh>(); build("cab", b, l, uC, cab, M); cabM.addAll(M)
        // dyert: rrjetë që shtypet nga goditjet
        val n = tex("t/e_steel_n.webp", false, 8, true); val cc = tex("t/e_steel.webp", true, 8, true)
        leaf = listOf(-1.0, 1.0).map { s -> val w = DW + .03; val h = DH + .02; val X = 22; val Y = 52; val g = Forma.plan(w, h, X, Y); g.dinamike = true; g.uv!!.let { u -> for (i in 0 until g.n) { u[i * 2] = (u[i * 2] * w + (if (s > 0) .31 else .0)).toFloat(); u[i * 2 + 1] = (u[i * 2 + 1] * h).toFloat() } }; g.qendra.set(.0, .0, .0); g.rrezja = 1.4
            val m = Material.std("#fff", 1.0, .86, 1.0); m.map = cc; m.normalMap = n; m.side = Ane.DYJA; m.has("NMR"); val x = Mesh(g, m); x.castShadow = true; x.receiveShadow = true; x.position.y = h / 2
            val e = Mesh(Forma.kuti(.012, h, .03), Material.std("#17181a", .75, .2)); e.position.set(-s * w / 2, h / 2, -.012); e.castShadow = true; Flete(s, w, h, X, Y, x, e).also { it.add(x, e); cab.add(it) } }
        // pasqyra
        mirror = Mesh(Forma.plan(1.64, 1.10), Material.baze()); mirror.position.set(.0, 1.46, CD - .006); mirror.rotation.y = PI; mirror.visible = false; cab.add(mirror)
        // ekrani i kateve dhe butonat
        dT = Tekstur().also { it.an = 1 }; val d = Mesh(Forma.plan(.47, .147), Material.baze("#fff").also { it.map = dT }); d.position.set(.0, 2.265, .0155); cab.add(d)
        bT = Tekstur().also { it.srgb = true; it.an = 1 }; val bm = Material.std("#fff", .4, .3); bm.map = bT; bm.emissiveMap = bT; bm.emissive.set("#fff"); bm.emissiveIntensity = .35; val q = Mesh(Forma.plan(.186, .95), bm); q.position.set(.81, 1.26, .0135); cab.add(q); show(24)
        env0 = envTex("cab").await(); for (m in cabM) if (m.material.lloj == Material.STD) { m.material.envMap = env0; m.material.envMapIntensity = 1.0 }; for (p in leaf) { p.x.material.envMap = env0; p.e.material.envMap = env0 }
        torch.map = tex("b/cookie.webp", true, 4); Premtim.krejt((tekst(cabM) + listOf(n, cc, torch.map!!)).map { gjalle(it) }).await()
    }
    suspend fun corridor(k: String): Korridor { // ndërton një korridor (një herë), pastaj e shfaq
        val q = cache.getOrPut(k) { Korridor(k) }
        if (q.p == null) { q.p = nis { val b = sfond { P.hap("g/$k.bin") }.await(); val l = lmTex(k); q.g.ud["k"] = k; val h = build(k, b, l, uK, q.g, q.M); q.f = lst(h["f"]).map { num(it) }.toDoubleArray(); q.l = l; q.lamps = lst(h["lamps"]).map { z -> lst(z).map { num(it) }.toDoubleArray() }; q.env = envTex(k).await(); for (m in q.M) if (m.material.lloj == Material.STD) { m.material.envMap = q.env; m.material.envMapIntensity = 1.0 }; decals(q) }.kap { cache.remove(k) } }
        q.p!!.await(); Premtim.krejt(tekst(q.M).map { gjalle(it) }).await(); return q }
    private fun tekst(M: List<Mesh>): Set<Tekstur> { val s = LinkedHashSet<Tekstur>(); for (x in M) for (t in listOf(x.material.map, x.material.normalMap, x.material.lightMap)) if (t?.u != null) s.add(t); return s }
    // teksturat hyjnë në kartelën grafike një nga një, që pamja të mos ngecë
    private suspend fun hyjne(M: List<Mesh>) { for (t in tekst(M)) if (t.image != null && !V_.ngarkuar(t)) { V_.ngarko(t); fli(if (shpejt) .0 else 16.0) } }
    // korridoret tjera lirohen nga memoria; kthehen prapë nga skedarët kur duhen
    private fun liro(k: String) { val p = tekst(cabM + cache[k]!!.M + leaf.map { it.x }); for ((j, q) in cache) if (j != k) for (t in tekst(q.M)) if (t !in p) { V_.hiq(t); t.image = null } }
    suspend fun theme(k: String) { val n = ++thn; val q = corridor(k); hyjne(q.M); iku(); if (n != thn) return; kor.clear(); kor.add(q.g); kLS.fromArray(lm[k]!!); this.k = k; kq = q
        kc = when (k) { "bodrum" -> arrayOf("#ffc887", "#ffc27c"); "banesa" -> arrayOf("#fff0d2", "#ffe9c6"); else -> arrayOf("#eaf4ff", "#e6f1ff") }; kI = if (k == "bodrum") 1.55 else if (k == "banesa") .66 else .60
        hall = 1.0; s.environment = q.env; s.environmentIntensity = .9; liro(k) }
    /** ngjyra e llambave ndërron (fundi i lojës) */
    fun llambat(i: Double, a: String, b: String) { kI = i; kc = arrayOf(a, b) }
    private fun decals(q: Korridor) { if (q.d) return; q.d = true; val F = q.f; fun u(x: Double, z: Double): DoubleArray { val a = (x + 1.32) / 2.64; val b = (-.34 - z) / 12.06; return doubleArrayOf(F[0] + (F[2] - F[0]) * a + (F[6] - F[0]) * b, F[1] + (F[3] - F[1]) * a + (F[7] - F[1]) * b) }
        fun put(n: String, x: Double, z: Double, w: Double, h: Double, r: Double) { val g = Forma.plan(w, h); val p = g.position; val l = FloatArray(8); val c = cos(r); val s = sin(r); for (i in 0..3) { val a = p[i * 3]; val b = p[i * 3 + 1]; val X = cl(x + a * c - b * s, -1.31, 1.31); val Z = z - a * s - b * c; p[i * 3] = X.toFloat(); p[i * 3 + 1] = .004f; p[i * 3 + 2] = Z.toFloat(); val e = u(X, Z); l[i * 2] = e[0].toFloat(); l[i * 2 + 1] = e[1].toFloat() }; g.uv1 = l; g.normal = floatArrayOf(0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f); g.rillogarit()
            val m = Material.std("#fff", .22); m.map = tex("t/d_$n.webp", true); m.transparent = true; m.depthWrite = false; m.polygonOffset = -2.0; m.lightMap = q.l; m.has("LIT"); m.u = uK; m.envMap = q.env; val o = Mesh(g, m); o.receiveShadow = true; o.renderOrder = 1; q.g.add(o); q.M.add(o) }
        when (q.k) { "banesa" -> { put("drag", .2, -3.4, .8, 2.6, .1); put("splat", -.7, -2.0, .9, .9, 1.0) }; "spital" -> { put("pool", -.55, -3.0, 1.0, 1.0, .0); put("drag", -.1, -5.0, .8, 2.8, -.25); put("splat", .8, -1.6, .7, .7, 2.0) }; "zyra" -> { put("drag", .5, -4.4, .8, 2.6, .3); put("splat", -.4, -2.4, 1.0, 1.0, .4) }; "bodrum" -> { put("pool", .4, -2.6, 1.1, 1.1, 1.0); put("drag", .1, -5.8, .8, 2.8, .12) } } }
    private fun lights() { // llambat -> hartat e dritës dhe dritat e gjalla
        val er = 1 - .58 * insK; val f = power * pf * (1 - .55 * insK); val h = hall * hf * er; val h2 = hall * hf2 * er; val R = red; val open = 1 - shut
        val sc = lm["cab"] ?: doubleArrayOf(1.0, 1.0, 1.0); cL[0].set("#e9f2ff").multiplyScalar(.62 / sc[0] * f); cL[1].set(kc[0]).multiplyScalar(.16 / sc[1] * h * open); cL[2].set("#ff1e0c").multiplyScalar(.75 / sc[2] * R)
        val ks = lm[k] ?: doubleArrayOf(1.0, 1.0, 1.0); kL[0].set(kc[0]).multiplyScalar(kI / ks[0] * h); kL[1].set(kc[1]).multiplyScalar(kI / ks[1] * h2); kL[2].set("#e9f2ff").multiplyScalar(.30 / ks[2] * f * open).add(_c.set("#ff1e0c").multiplyScalar(.25 / ks[2] * R * open))
        for (o in cabM) { val m = o.material; if (m.e == "cabl") m.color.set("#eaf2ff").multiplyScalar(3.2 * f + .004); if (m.e == "red") m.color.set("#ff2a12").multiplyScalar(5 * R + .02) }
        val q = kq; if (q != null) for (o in q.M) { val m = o.material; if (m.e == "lamp1") m.color.set(kc[0]).multiplyScalar(7 * h + .01); if (m.e == "lamp2") m.color.set(kc[1]).multiplyScalar(7 * h2 + .01) }
        val p = pl; p[0].color.set(kc[0]); p[0].position.set(.0, 2.55, -1.75); p[0].intensity = 11 * kI * h; p[1].color.set(kc[1]); p[1].position.set(.0, 2.55, -5.3); p[1].intensity = 12 * kI * h2; if (agim) { p[1].color.set("#ffdcb2"); p[1].position.set(.0, 1.5, -11.5); p[1].intensity = 24.0 }; p[2].intensity = 5.5 * f; p[3].intensity = 4 * R
        val z = zj; if (z != null) { p[3].position.copy(z.p); p[3].position.y += .03; p[3].color.set("#ff9a45"); p[3].intensity = .62 * z.k * (.9 + .1 * sin(t * 31)); zjk = true } else if (zjk) { zjk = false; p[3].position.set(.8, 2.25, .15); p[3].color.set("#ff2a16") }
        for (m in cabM) if (m.material.lloj == Material.STD) m.material.envMapIntensity = max(.02, f * .95); for (x in leaf) x.x.material.envMapIntensity = max(.03, f); if (q != null) for (m in q.M) if (m.material.lloj == Material.STD) m.material.envMapIntensity = h * .6 + h2 * .4; s.environmentIntensity = .95 * (h * .65 + h2 * .35) + .02 }
    fun leaves(dt: Double) { // vendosja e dyerve
        shut = cl(door, .0, 1.0); val c = shut; udheto(dt); val n = ceil(dt / .004).toInt(); val h = if (n > 0) dt / n else .0; for (i in 0..1) for (k in 0 until n) { ov[i] += h * (5600 * (off[i] - of[i]) - 46 * ov[i]); of[i] += ov[i] * h } // goditja: fleta lëkundet e qetësohet, nuk kërcen
        for (p in leaf) { val s = p.s; val w = p.w; val g = gap * (.5 + .5 * c); val o = of[if (s < 0) 0 else 1]; val x = s * (w / 2 + (1 - c) * DW + g); val z = -.066 - (if (s > 0) .004 else .0) + o * .02; p.rotation.set(.0, if (gap != .0) -s * gap * 1.1 else .0, .0); p.position.set(x, .0, z)
            if (broken) { val k = max(.0, flyT - (if (s > 0) .04 else .0)); val a = 1.42 * (1 - exp(-k * 3.6)) + .10 * exp(-k * 3) * sin(k * 26); val q = max(.0, k - .35); p.position.set(s * (DW + .05 - w / 2 * cos(a)), max(-.02, .012 * sin(k * 40) * exp(-k * 5)), -.066 + w / 2 * sin(a)); p.rotation.set(min(.10, k * .3), -s * a, s * min(.16, k * .55 + q * .2)) } }
        if (broken) flyT += dt }
    private fun rn(x: Double) = floor(x + .5).toInt()
    // faqja e brendshme e fletës në pikën (x,y), bashkë me gropat
    fun faqja(x: Double, y: Double): Double { val p = leaf[if (x < 0) 0 else 1]; val r = p.rotation.y; val dx = x - p.position.x; val I = rn((dx / cos(r) + p.w / 2) / p.w * p.X); val J = rn((1 - y / p.h) * p.Y); var m = .0; for (j in -2..2) for (i in -1..1) m = max(m, p.H[cl(J + j, 0, p.Y) * (p.X + 1) + cl(I + i, 0, p.X)].toDouble()); return p.position.z - dx * tan(r) + m }
    // ---------- pusi: kur dera e dëmtuar lë të çarë, shihet kati që ikën lart, muri i betonit dhe pastaj kati tjetër: për çdo numër kalon vetëm një kat
    private var pus: Group? = null; private var mur: Mesh? = null; private var prag: Mesh? = null; @JvmField var ud = 0; private var rv = .0; private var mb = false; private var yb = .0; private var mt = .0
    private fun pusi() { val t = tex("b/pusi.webp", true, 4, true); t.matr = true; gjalle(t); val g = Group(); val B = Material.std("#fff", .95, .0, .0); B.map = t; val m = Mesh(Forma.plan(1.5, 1.0), B); val p = Mesh(Forma.kuti(1.5, .07, .05), Material.std("#2f3133", .7, .25, .0)); for (x in listOf(m, p)) { x.position.z = -.165; x.receiveShadow = true; g.add(x) }; g.act = true; g.visible = false; s.add(g); pus = g; mur = m; prag = p; ud = 0; rv = .0 }
    fun ndalu() { ud = 0; rv = .0; mb = false; kor.position.set(.0, .0, .0); kor.visible = true; pus?.visible = false }
    // ud: 0 në kat, 1 kati ikën lart, 2 midis kateve, 3 po vjen kati tjetër
    private fun udheto(dt: Double) { val K = kor.position; if (!ride) mb = false; if (ud == 0) { if (!(ride && gap > 0 && shut > .97 && !broken && !mb) || dt == .0) return; if (pus == null) pusi(); ud = 1; rv = .0; yb = .0 }
        val v0 = 1.15; val a = .95; if (ud < 3) { val v = if (!ride) .0 else if (ud == 1) v0 else { mt += dt; max(.16, .42 * exp(-mt / 9)) } // sa më gjatë flitet, aq më ngadalë zbret: muri mes dy kateve nuk zgjatet pa fund
            rv += cl(v - rv, -(if (ride) .55 else 2.6) * dt, a * dt); if (ud == 1) { K.y += rv * dt; K.z = -.09 * min(1.0, K.y / .06); if (K.y > LK) { ud = 2; mt = .0; kor.visible = false; K.set(.0, .0, .0) } } }
        else { rv = max(.05, min(min(rv + a * dt, v0), sqrt(-2 * K.y))); K.y = min(.0, K.y + rv * dt); K.z = -.09 * min(1.0, -K.y / .06); if (K.y > -.002) { ndalu(); mb = true; return } }
        yb += rv * dt; val g = pus!!; val m = mur!!; val q = m.material.map!!; val ik = ud == 1; val vj = ud == 3; val y0 = if (vj) K.y + DH else -.5; val y1 = if (ik) K.y else 2.6; g.visible = gap > .001; m.scale.y = y1 - y0; m.position.y = (y0 + y1) / 2; q.rep.y = (y1 - y0) / 4; q.offset.y = ((y0 - yb) / 4) % 1; prag!!.visible = ik || vj; prag!!.position.y = if (ik) y1 - .036 else y0 + .036 }
    // kati i ri afrohet nga poshtë; kthehet true kur ka mbërritur
    fun mberrij(): Boolean { if (ud == 0 || gap <= 0) { ndalu(); mb = true; return true }; if (ud == 1) return false; if (ud == 2) { kor.position.set(.0, -LK, -.09); kor.visible = true; ud = 3 }; return kor.position.y > -.35 }
    private suspend fun iku() { while (ud == 1) fli(40.0) }
    // ---------- dalja: në katin zero dera e jashtme është e hapur dhe hyn drita e mëngjesit
    private var dl: Group? = null
    fun dalja(on: Boolean) { agim = on; if (!on) { dl?.visible = false; return }; var g = dl; if (g == null) { g = Group(); dl = g; val z = -12.24; val w = .74; val h = 2.22; val dk = Material.std("#15110d", .8, .0, .2); fun bx(a: Double, b: Double, c: Double, x: Double, y: Double, q: Double) { val m = Mesh(Forma.kuti(a, b, c), dk); m.position.set(x, y, q); g.add(m) }
            val q = Material.baze("#fff"); q.map = tex("b/agimi.webp", true, 4).also { gjalle(it) }; q.color.setScalar(4.2); val m = Mesh(Forma.plan(w * 2, h), q); m.position.set(.0, h / 2, z); g.add(m)
            bx(.10, h + .1, .2, -w - .05, h / 2 + .05, z - .02); bx(.10, h + .1, .2, w + .05, h / 2 + .05, z - .02); bx(w * 2 + .2, .12, .2, .0, h + .06, z - .02)
            // drita që bie në dysheme, mure e tavan; sa më larg derës, aq më pak
            val P = Rrj(); val N = 16; fun e(a: DoubleArray, b: DoubleArray, k: Double) { val o = P.n; for (i in 0..N) { val t = i.toDouble() / N; val d = t * 7.2; val f = k * exp(-d / 1.9) * (1 - t); for (r in listOf(a, b)) P.k(r[0], r[1], z + .02 + d, f, .72 * f, .40 * f); if (i < N) { val j = o + i * 2; P.i.addAll(listOf(j, j + 1, j + 2, j + 1, j + 3, j + 2)) } } }
            e(doubleArrayOf(-1.31, .009), doubleArrayOf(1.31, .009), .95); e(doubleArrayOf(-1.312, .0), doubleArrayOf(-1.312, 2.7), .36); e(doubleArrayOf(1.312, .0), doubleArrayOf(1.312, 2.7), .36); e(doubleArrayOf(-1.31, 2.705), doubleArrayOf(1.31, 2.705), .26)
            val l = Material.baze(); l.vertexColors = true; l.additive = true; l.transparent = true; l.depthWrite = false; l.side = Ane.DYJA; val x = Mesh(P.ndertoj(), l); x.renderOrder = 3; x.frustumCulled = false; g.add(x) }; g.visible = true; kor.add(g) } // pjesë e korridorit: te dera e çarë afrohet bashkë me katin
    fun dent(k: Double = 1.0, y: Double = Double.NaN) { // gërvishtje e fytyrës së derës nga një goditje
        val p = leaf[if (R_() < .5) 0 else 1]; val X = p.X; val Y = p.Y; val cx = rnd(.15, .85) * p.w; val cy = if (y.isNaN()) rnd(.95, 1.75) else y; val r = rnd(.09, .17) * (.8 + k * .4); val d = .035 * k * rnd(.7, 1.2); for (j in 0..Y) for (i in 0..X) { val x = i.toDouble() / X * p.w - cx; val q = (1 - j.toDouble() / Y) * p.h - cy; val l = hyp(x, q * .85) / r; p.H[j * (X + 1) + i] += (d * (exp(-l * l) - .28 * exp(-(l - 1.75) * (l - 1.75) * 3.5)) + d * .22 * exp(-l * .55) * sin(x * 42 + q * 18)).toFloat() }; relief(p) }
    /** si [dent], në lartësinë e dhënë; 0 = kudo */
    fun dentY(k: Double, y: Double) = dent(k, if (y == .0) Double.NaN else y)
    private fun R_() = lugati.m3.R.r()
    private fun relief(p: Flete) { val X = p.X; val Y = p.Y; val H = p.H; val g = p.x.geometry; val P = g.position; val N = g.normal!!; val n = X + 1; for (j in 0..Y) for (i in 0..X) { val k = j * n + i; val a = H[j * n + max(0, i - 1)]; val b = H[j * n + min(X, i + 1)]; val c = H[max(0, j - 1) * n + i]; val d = H[min(Y, j + 1) * n + i]; P[k * 3 + 2] = H[k]; val nx = (a - b) / (2 * p.w / X); val ny = (d - c) / (2 * p.h / Y); val l = hyp(nx, ny, 1.0); N[k * 3] = (nx / l).toFloat(); N[k * 3 + 1] = (ny / l).toFloat(); N[k * 3 + 2] = (1 / l).toFloat() }; g.version++ }
    fun resetDoor() { for (p in leaf) { p.H.fill(0f); relief(p) }; gap = .0; broken = false; flyT = .0; off = doubleArrayOf(.0, .0); of = doubleArrayOf(.0, .0); ov = doubleArrayOf(.0, .0) }
    // ---------- ekrani i kateve me shtatë vija dhe paneli i butonave
    fun show(n: Int, ar: Boolean = false) { val g = P.tabele(256, 80); g.kuti(.0, .0, 256.0, 80.0, boje("#0a0302"))
        fun dg(d: Int, x: Double) { val s = SEG[d]; fun L(a: Double, b: Double, c: Double, e: Double, o: Char) = g.vije(Rruge().niset(x + a, b + 10).vije(x + c, e + 10), 7.0, boje(if (o == '1') "#ff3a1c" else "#260a05"))
            L(5.0, .0, 27.0, .0, s[0]); L(1.0, 5.0, 1.0, 26.0, s[1]); L(31.0, 5.0, 31.0, 26.0, s[2]); L(5.0, 31.0, 27.0, 31.0, s[3]); L(1.0, 36.0, 1.0, 57.0, s[4]); L(31.0, 36.0, 31.0, 57.0, s[5]); L(5.0, 62.0, 27.0, 62.0, s[6]) }
        val q = max(0, n).toString().padStart(2, ' '); if (q[0] != ' ') dg(q[0] - '0', 108.0); dg(q[1] - '0', 162.0); if (ar) g.mbush(Rruge().niset(40.0, 20.0).vije(76.0, 20.0).vije(58.0, 60.0).mbyll(), boje("#ff3a1c")); dT.image = permbys(g.foto()); dT.version++
        if (sn != n) { sn = n; val b = P.tabele(256, 1280); b.kuti(.0, .0, 256.0, 1280.0, boje("#3c3e40")); for (i in 0..24) { val c = if (i == 0) 0 else (i - 1) % 2; val r = if (i == 0) 12 else 11 - (i - 1) / 2; val x = if (i == 0) 128.0 else 72.0 + c * 112; val y = 70.0 + r * 92; val on = i == n; b.mbush(Rruge().rreth(x, y, 36.0), boje("#17181a")); b.mbush(Rruge().rreth(x, y, 31.0), boje(if (on) "#ffb23e" else "#a9abac")); b.mbush(Rruge().rreth(x, y, 25.0), boje(if (on) "#fff1cf" else "#c4c6c7")); val s = i.toString(); b.tekst(s, x - UI.gjere(s, Shkr.SANS7, 27.0) / 2, y + 10, Shkr.SANS7, 27.0, boje("#161616")) }
            for (i in 0 until 260) { val r = R_() * 256 * .09; b.mbush(Rruge().hark(R_() * 256, R_() * 1280, r, r * (.3 + R_()), .0, 2 * PI, false, R_() * 3).mbyll(), Boje(rgba((30 + R_() * 40).toInt(), (24 + R_() * 30).toInt(), 16, R_() * .08))) }; bT.image = permbys(b.foto()); bT.version++ } }

    // ---------- madhësia e ekranit
    fun size() { val w = iw; val h = ih; if (pr == .0) pr = min(dpr, if (low) 1.25 else 1.6); val W = max(2, rn(w * pr)); val H = max(2, rn(h * pr)); val r = R; if (r != null && r.w == W && r.h == H && c.aspect == w / h) return; P.rezolucioni(W, H); c.aspect = w / h; fov = if (w / h < .75) 70.0 else if (w / h < 1.2) 60.0 else 50.0; c.updateProjectionMatrix()
        for (x in listOf(R, a, b, c2, d)) x?.liro(); R = V_.cel(W, H, if (low) 2 else 4, true); fun o(q: Int) = V_.cel(max(1, W shr q), max(1, H shr q), 0, false)
        a = o(2); b = o(2); c2 = o(4); d = o(4) }
    private fun s_(a: Double, b: Double, k: Double, dt: Double) = a + (b - a) * (1 - exp(-dt * k))
    fun frame(dt: Double) {
        t += dt; val t = t; power = s_(power, powerT, 14.0, dt); red = s_(red, redT, 6.0, dt); hall = s_(hall, hallT, 12.0, dt)
        // dridhja e neonëve
        fun nz(a: Double, b: Double) = sin(t * a) + sin(t * a * 1.7 + b) + sin(t * a * .43 + b * 2)
        pf = 1 - .02 * max(.0, nz(31.0, 1.0)) - (if (nz(1.9, .3) > 2.35) .55 * (if (sin(t * 70) > 0) 1 else 0) else .0); hf = 1 - .03 * max(.0, nz(27.0, 2.0)) - (if (flick > 0) (if (h1(floor(t * 17)) < flick) .92 else .0) else if (nz(1.3, 2.1) > 2.5) .6 * (if (sin(t * 61) > 0) 1 else 0) else .0); hf2 = 1 - .03 * max(.0, nz(23.0, 4.0)) - (if (h1(floor(t * 11) + 7) < .045 + flick * .7) .85 else .0)
        if (calm || agim) { pf = 1.0; hf = 1.0; hf2 = 1.0 }; leaves(dt); lights()
        // kamera
        val c = c; shake *= exp(-dt * 5.2); yawS = s_(yawS, yaw, if (yawK != .0) yawK else 4.0, dt); pitS = s_(pitS, pitch, 7.0, dt); zs = s_(zs, zoom, 2.6, dt); insK = s_(insK, if (insp) 1.0 else .0, if (insp) 7.0 else 4.0, dt); val iK = insK; aimS.lerp(aim, 1 - exp(-dt * (9 + 8 * iK))); val k = shake; val sw_ = .006; val rd = if (ride) .0022 else .0
        c.position.set(pos.x + sin(t * .9) * sw_ + rnd(-1.0, 1.0) * (.012 * k + rd * .3), pos.y + sin(t * 1.6) * sw_ * .9 + rnd(-1.0, 1.0) * (.014 * k + rd), pos.z + rnd(-1.0, 1.0) * .01 * k); val ay = -aimS.x * .10 * (1 - .8 * iK); val ap = aimS.y * .06; val iD = insD; val iF = cl(atan(1.18 / iD) * 114.6, 50.0, 72.0); val iP = atan2(.90 + .26 * cl(aimS.y, -1.0, 1.0) - c.position.y, iD)
        // kontrolli me dritë: pamja hapet sa të shihet krejt trupi dhe ndjek pak gishtin
        c.rotation.yxz = true; val ry = yawS + ay + sin(t * .7) * .005 + rnd(-1.0, 1.0) * .012 * k; c.rotation.set(pitS + ap * (1 - iK) + iP * iK + sin(t * 1.1 + 1) * .004 + rnd(-1.0, 1.0) * .014 * k, ry, sin(t * .5) * .004 + rnd(-1.0, 1.0) * .012 * k); val f = fov * (1 - .27 * zs) * (1 - iK) + iF * iK; if (abs(c.fov - f) > .02) { c.fov = f; c.updateProjectionMatrix() }; c.updateMatrixWorld()
        // elektriku i dorës
        val T = torch; val q = c.quaternion; T.position.set(if (calm) .9 else .16, if (calm) (if (dy.isNaN()) .75 else dy) else -.16, -.02).applyQuaternion(q).add(c.position); val dx = aimS.x * .30 + sin(t * 1.3) * .012 + tx; val dy_ = aimS.y * .42 + sin(t * 1.9) * .010 - .03 - .10 * terrS * (1 - iK) + ty; tDs = s_(tDs, if (tD == .0) 1.0 else tD, 9.0, dt); val D = tDs; T.target.position.set(dx * D, dy_ * D, -D)
        if (iK > .002) { val h = tan(c.fov * PI / 360); _v.set(aimS.x * h * c.aspect * iD, aimS.y * h * iD, -iD); T.target.position.lerp(_v, iK); T.angle = .40 - .285 * iK; insA = true } else if (insA) { insA = false; T.angle = .40 }; terrS = s_(terrS, if (terr) 1.0 else .0, 4.0, dt); val tr = terrS; T.distance = 14 - 6 * tr; if (tr > .002) { T.angle = (if (iK > .002) T.angle else .40) + .13 * tr * (1 - iK); insA = true }; T.target.position.applyQuaternion(q).add(c.position); T.intensity = if (torchOn) tI * (zs * -.35 * (1 - iK) + 1) * (1 + 1.9 * iK) * (1 + 1.9 * tr * (1 - iK)) * batK else .0
        if (skip || mbuluar) return; vizato(dt)
    }
    /** sa kuadro janë vizatuar */
    @JvmField var kuadro = 0L
    fun vizato(dt: Double) { val R = R ?: return; kuadro++; val a = a!!; val b = b!!; val c2 = c2!!; val d = d!!; mirror.visible = cos(yawS) < .2 || mir; V_.vizato(s, c, R, R.w, R.h, mirror, pq)
        fun P(t0: Tekstur, o: Cel, x: Double, y: Double, q: Double) = V_.ekran("TURB", Shader.TURBULL, o, o.w, o.h) { p -> V_.tek(p, "t", 0, t0); p.v2("d", x, y); p.f("b", q) }
        P(R.tex, a, 1.0 / a.w, .0, 1.0); P(a.tex, b, .0, 1.0 / a.h, .0); P(b.tex, c2, 1.5 / c2.w, .0, .0); P(c2.tex, d, .0, 1.5 / c2.h, .0); flash *= exp(-dt * 7)
        V_.ekran("FUND", Shader.FUND, null, if (sw > 0) sw else R.w, if (sh > 0) sh else R.h) { p -> V_.tek(p, "t", 0, R.tex); V_.tek(p, "b1", 1, b.tex); V_.tek(p, "b2", 2, d.tex); p.f("tm", t % 10); p.f("ex", ex); p.f("as", c.aspect); p.f("hu", hurt); p.f("fl", flash); p.f("dw", dawnT); p.f("gr", grain); p.v2("px", 1.0 / R.w, 1.0 / R.h) } }
    companion object { private val _c = Color(); private val _v = Vector3(); fun h1(n: Double): Double { val x = sin(n * 127.1) * 43758.5453; return x - floor(x) }
        /** prova: pa pushime mes ngarkimeve */
        @JvmField var shpejt = false
        private val SEG = arrayOf("1110111", "0010010", "1011101", "1011011", "0111010", "1101011", "1101111", "1010010", "1111111", "1111011") }
}
/** matja e shkronjave; platforma e plotëson */
object UI { @JvmField var gjereF: (String, Shkr, Double) -> Double = { t, _, m -> t.length * m * .5 }; fun gjere(t: String, f: Shkr, m: Double) = gjereF(t, f, m) }
