// Njerëzit: trupi me kocka, lëkura, sytë, mimika dhe lëvizjet e përziera. Port i human.js.
package lugati.njeri

import lugati.*
import lugati.m3.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.*

/** Çka e bën secilin person të veçantë. */
class Op(
    val z: Boolean = false, val f: Boolean = false, val inf: DoubleArray? = null, val bp: DoubleArray? = null, val mk: Boolean = false, val kembe: Boolean = false, val tint: String? = null, val cloth: String? = null,
    val cut: Boolean = false, val v: Boolean = false, val env: Double = .6, val breath: Double = 1.0, val blinks: Double = 1.0, val twitch: Double = 0.0)

class Inf { @JvmField val uInf = Vector4(); @JvmField val uTurn = Num(); @JvmField val uBP = Vector4(); @JvmField val uBA = Vector3(.085, .006, .005); @JvmField val uBB = Vector3(.016, .0022, .002); @JvmField val uBK = Vector4(0.0, 1.0, 0.0, 0.0) }
typealias Num = lugati.gl.Num

open class Human(@JvmField val h: Model, /** kush flet; te ata me pamje të vetën mbi një trup të përbashkët ndërrohet */ @JvmField var id: String, @JvmField val o: Op = Op()) {
    @JvmField val root = Group()
    @JvmField val bones: Array<Object3D>
    @JvmField val b = HashMap<String, Object3D>()
    @JvmField val sk: Skeleton
    @JvmField val inv: Array<Matrix4>
    @JvmField val mesh = LinkedHashMap<String, Mesh>()
    @JvmField val mats = ArrayList<Material>()
    @JvmField val tx = ArrayList<Tekstur>()
    @JvmField val mo = HashMap<String, Int>()
    @JvmField val w = FloatArray(h.mn.size)
    @JvmField val inf = Inf()
    /** materialet kryesore sipas pjesës, për ngjyrat që ndryshojnë */
    @JvmField val uTint = Color("#fff"); @JvmField val uCloth = Color("#fff")
    @JvmField var gone = false
    /** gjeometritë shtesë (flokë, syze, gjëra në dorë) që lirohen bashkë me personin */
    @JvmField val shtesa = ArrayList<Geometry>(); @JvmField val kurIkin = ArrayList<() -> Unit>()

    init {
        val M = Array(h.bw.size) { val q = h.bw[it]; Matrix4().set(q[0], q[3], q[6], q[9] / 100, q[1], q[4], q[7], q[10] / 100, q[2], q[5], q[8], q[11] / 100, .0, .0, .0, 1.0) }
        bones = Array(h.names.size) { Bone().also { q -> q.name = h.names[it] } }
        for (i in h.names.indices) { val q = bones[i]; val p = h.par[i]; val L = if (p < 0) M[i].clone() else M[p].clone().invert().multiply(M[i]); L.decompose(q.position, q.quaternion, q.scale); q.q0 = q.quaternion.clone(); q.p0 = q.position.clone(); q.w0 = Quaternion().setFromRotationMatrix(M[i]); if (p < 0) root.add(q) else bones[p].add(q); b[h.names[i]] = q }
        inv = Array(M.size) { M[it].clone().invert() }; sk = Skeleton(bones, inv); h.mn.forEachIndexed { i, n -> mo[n] = i }
        val d = "t/${id}_"; o.inf?.let { inf.uInf.set(it[0], it[1], it[2], it[3]) }; o.bp?.let { inf.uBP.set(it[0], it[1], it[2], it[3]) }
        val nj = o.mk; val kb = o.kembe || nj && o.inf == null /* njolla pa infeksion: vetëm te trupi */; if (nj && o.inf == null) inf.uInf.z = 1.0
        val iu = HashMap<String, Any?>(); iu["uInf"] = inf.uInf; iu["uTurn"] = inf.uTurn; iu["uBP"] = inf.uBP; if (nj) { iu["uBA"] = inf.uBA; iu["uBB"] = inf.uBB; iu["uBK"] = inf.uBK }
        if (o.inf != null && !kb) { val a = ctex("t/inf_a.webp"); val c = ctex("t/inf_b.webp", true); val n = ctex("t/inf_n.webp"); iu["iA"] = a; iu["iB"] = c; iu["iN"] = n; tx.add(a); tx.add(c); tx.add(n) }
        o.tint?.let { uTint.set(it) }; o.cloth?.let { uCloth.set(it) }
        for (p in h.parts) {
            val k = p.k; val m = Material(); m.envMapIntensity = o.env
            val u = HashMap<String, Any?>(iu); u["uSkin"] = Num(1.0); u["uTint"] = uTint; u["uCloth"] = if (k == "body") uCloth else Color("#fff")
            val df = ArrayList<String>(); if (k == "head") df.add("MHEAD"); if (nj && (k == "body" || o.inf != null)) df.add("MK")
            if (kb) { if (k == "body") { df.add("INFECT"); if (o.kembe) df.add("KEMBE") } } else if (o.inf != null) { df.add("INFECT"); if (k == "head") df.add("IHEAD") else if (k == "eye") df.add("IEYE") }
            fun lekure() { m.def.add("NJERI"); m.def.addAll(df); m.u = u }
            if (k == "eye") { m.map = ctex(d + "head.webp", true, 4, o.v); m.roughness = .07; m.envMapIntensity = 1.4; m.eye = true; if (o.inf != null && !kb) lekure() }
            else if (k == "opacity" || k == "glasses") { m.map = ctex("$d$k.webp", true, 4, o.v); m.roughness = .62; m.side = Ane.DYJA; m.alphaTest = .5 }
            else { m.map = ctex("$d$k.webp", true, 8, o.v); m.normalMap = ctex("$d${k}_n.webp", false, 4, o.v); m.roughnessMap = ctex("$d${k}_r.webp", false, 4, o.v); m.roughness = 1.0; if (o.cut && k == "head") m.alphaTest = .5; m.normalScale.set(1.0, -1.0); lekure() }
            for (t in listOf(m.map, m.normalMap, m.roughnessMap)) if (t != null) tx.add(t)
            val x = SkinnedMesh(p.g, m); x.frustumCulled = false; x.bind(sk); x.castShadow = true; x.receiveShadow = true; if (p.m) x.morph = w
            root.add(x); mesh[k] = x; mats.add(m)
            if (k == "opacity") { val m2 = m.clone(); m2.alphaTest = .02; m2.transparent = true; m2.depthWrite = false; val y = SkinnedMesh(p.g, m2); y.frustumCulled = false; y.bind(sk); y.receiveShadow = true; y.renderOrder = 2; if (p.m) y.morph = w; root.add(y); mats.add(m2); mesh["opacity2"] = y }
        }
    }
    fun setEnv(e: Tekstur?, i: Double = 1.0) { for (m in mats) { m.envMap = e; m.envMapIntensity = i * (if (m.eye) 1.5 else 1.0) } }
    fun ready(): Premtim<Unit> = Premtim.krejt(tx.mapNotNull { it.ready })
    open fun dispose() { if (gone) return; gone = true; root.removeFromParent(); tx.forEach(::dropTex); for (p in h.parts) hiqGjeo(p.g); shtesa.forEach { hiqGjeo(it) }; hiqSk(sk); kurIkin.forEach { it() } }
    /** matrica e kockës në pozën e modelit */
    fun lind(n: String) = inv[bones.indexOf(b[n]!!)].clone().invert()
}

/** Një klip i regjistruar: kuaternione për trupin (15 k/s) dhe gishtat (3 k/s). */
class Klip(val n: Int, val fps: Double, val v: Double, val g: Int, val q: ShortArray, val p: ShortArray, val f: ShortArray, val leg: Double) { val dur = n / fps }
object AN {
    @JvmField var c: Map<String, Klip> = emptyMap(); @JvmField var b: List<String> = emptyList(); @JvmField var f: List<String> = emptyList()
    private val ZR = setOf("z_idle", "z_angry", "z_run"); private var p: Premtim<Unit>? = null
    fun load(): Premtim<Unit> = p ?: sfond { lexo(P.hap("m/an.bin")) }.also { p = it }
    fun lexo(d: ByteArray) {
        val (h, o) = koka(d); val bb = ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN); val B = lst(h["b"]).map { it as String }; val F = lst(h["f"]).map { it as String }; val leg = obj(h["leg"]); val r = HashMap<String, Klip>(); val m = B.size; val f = F.size
        fun s(a: Int, n: Int) = ShortArray(n) { bb.getShort(a + it * 2) }
        for (x in lst(h["c"])) { val c = obj(x); val a = o + nri(c["o"]); val k = nri(c["k"]); val g = nri(c["g"]); val n = c["n"] as String
            r[n] = Klip(k, num(c["fps"]), num(c["v"]), g, s(a, k * m * 4), s(a + k * m * 8, k * 3), s(a + k * m * 8 + k * 6, g * f * 4), num(if (n in ZR) leg["zr"] else leg[n.substring(0, 1)])) }
        c = r; b = B; this.f = F
    }
}
private fun nl(A: ShortArray, i: Int, j: Int, w: Double, O: FloatArray, o: Int) {
    var x = A[i].toDouble(); var y = A[i + 1].toDouble(); var z = A[i + 2].toDouble(); var q = A[i + 3].toDouble(); var a = A[j].toDouble(); var b = A[j + 1].toDouble(); var c = A[j + 2].toDouble(); var d = A[j + 3].toDouble()
    if (x * a + y * b + z * c + q * d < 0) { a = -a; b = -b; c = -c; d = -d }; x += (a - x) * w; y += (b - y) * w; z += (c - z) * w; q += (d - q) * w; val l = 1 / sqrt(x * x + y * y + z * z + q * q); O[o] = (x * l).toFloat(); O[o + 1] = (y * l).toFloat(); O[o + 2] = (z * l).toFloat(); O[o + 3] = (q * l).toFloat() }
fun nl2(O: FloatArray, P: FloatArray, o: Int, w: Double) {
    var x = O[o].toDouble(); var y = O[o + 1].toDouble(); var z = O[o + 2].toDouble(); var q = O[o + 3].toDouble(); var a = P[o].toDouble(); var b = P[o + 1].toDouble(); var c = P[o + 2].toDouble(); var d = P[o + 3].toDouble()
    if (x * a + y * b + z * c + q * d < 0) { a = -a; b = -b; c = -c; d = -d }; x += (a - x) * w; y += (b - y) * w; z += (c - z) * w; q += (d - q) * w; val l = 1 / sqrt(x * x + y * y + z * z + q * q); O[o] = (x * l).toFloat(); O[o + 1] = (y * l).toFloat(); O[o + 2] = (z * l).toFloat(); O[o + 3] = (q * l).toFloat() }
/** poza e klipit në çastin t: O = kuaternionet e trupit, të gishtave, pastaj vendi i legenit */
fun sample(c: Klip, t: Double, O: FloatArray): FloatArray {
    val m = AN.b.size; val f = AN.f.size; val x = ((t % c.dur) + c.dur) % c.dur * c.fps; val fx = floor(x); val i = fx.toInt() % c.n; val j = (i + 1) % c.n; val w = x - fx
    for (k in 0 until m) nl(c.q, (i * m + k) * 4, (j * m + k) * 4, w, O, k * 4)
    val y = x / 5; val a = floor(y).toInt() % c.g; val b = (a + 1) % c.g; val v = y - floor(y); for (k in 0 until f) nl(c.f, (a * f + k) * 4, (b * f + k) * 4, v, O, (m + k) * 4)
    val e = (m + f) * 4; for (k in 0..2) O[e + k] = ((c.p[i * 3 + k] + (c.p[j * 3 + k] - c.p[i * 3 + k]) * w) / 5000).toFloat(); return O }

private val _q = Quaternion(); private val _q2 = Quaternion(); private val _q3 = Quaternion(); private val _v = Vector3(); private val _v2 = Vector3(); private val _v3 = Vector3(); private val _v4 = Vector3()
val BX = Vector3(1.0, .0, .0); val BY = Vector3(.0, 1.0, .0); val BZ = Vector3(.0, .0, 1.0)
private val V0 = DoubleArray(14); private val IA = Vector3(); private val IB = Vector3(); private val IC = Vector3(); private val ID = Vector3(); private val IE = Vector3()
private val FK = arrayOf("jaw", "browUp", "browDown", "wide", "squint", "frown", "stretch", "smile", "upUp", "lowDown", "sneer", "blink")
private val HAP = doubleArrayOf(.0, .12, .2, .2, .3, .2, .12, .2, .25, 1.0, .62, .38, .72, .3)

/** shkalla e ecjeve me hapa të barazuar (o: zhvendosja që këmba e majtë të bjerë në të njëjtin çast) */
class SH(val c: Klip, val o: Double)
object Shkalla { private var sk: List<SH>? = null; var lg = IntArray(0); var lgs = BooleanArray(0)
    fun merr(): List<SH> { sk?.let { return it }; val all = AN.b + AN.f; val re = Regex("^Bip01$|Pelvis|Spine$|Thigh|Calf|Foot|Toe"); lg = all.indices.filter { re.containsMatchIn(all[it]) }.toIntArray(); lgs = BooleanArray(all.size) { it in lg }; val ix = all.indices.filter { "Thigh" in all[it] || "Calf" in all[it] }
        val A = FloatArray(all.size * 4 + 3); val K = 24; fun get(c: Klip, o: Double) = Array(K) { k -> sample(c, (k.toDouble() / K + o) * c.dur, A); FloatArray(ix.size * 4) { A[ix[it / 4] * 4 + it % 4] } }
        var ref: Array<FloatArray>? = null
        return listOf("m_walk", "m_fast", "m_run", "z_run").map { n -> val c = AN.c[n]!!; var o = .0; val r = ref; if (r != null) { var bd = 1e9; val P = get(c, .0); for (s in 0 until K) { var d = .0; for (k in 0 until K) { val x = P[(k + s) % K]; val y = r[k]; var j = 0; while (j < x.size) { d += 1 - abs(x[j] * y[j] + x[j + 1] * y[j + 1] + x[j + 2] * y[j + 2] + x[j + 3] * y[j + 3]); j += 4 } }; if (d < bd) { bd = d; o = s.toDouble() / K } } }; ref = get(c, o); SH(c, o) }.also { sk = it } } }
class Ecja(@JvmField var v: Double, @JvmField val L: List<SH>, n: Int) { @JvmField var ph = .0; @JvmField var g = .0; @JvmField var S = 1.0; @JvmField var on = false; @JvmField val C = FloatArray(n); @JvmField val D = FloatArray(n) }
/** Fjalia që flitet: v = [fillimi, fundi, forma e gojës, ...], d zgjatja, a sa fort (25 për sekondë). */
open class Fjali(@JvmField val v: DoubleArray, @JvmField val d: Double, @JvmField val a: String? = null) { @JvmField var now: (() -> Double)? = null }
class Folja(@JvmField val l: Fjali, @JvmField var t: Double)
/** hapat dhe pesha e trupit; shih Hapat.kt */
interface Ecës { fun para(dt: Double); fun trup(dt: Double) }

/** Aktori: lëvizje e përzier + frymëmarrje, vështrim, pulitje, buzë, dridhje, duar. */
open class Actor(h: Model, id: String, o: Op = Op()) : Human(h, id, o) {
    @JvmField val sx = if (o.z) "z" else if (o.f) "f" else "m"
    @JvmField val nb: Array<Object3D> = (AN.b + AN.f).map { b[it]!! }.toTypedArray()
    @JvmField val A = FloatArray(nb.size * 4 + 3); private val B_ = FloatArray(nb.size * 4 + 3); private var sn = FloatArray(0)
    @JvmField var cl_: Klip? = null; private var ol: Klip? = null; @JvmField var t = rnd(.0, 9.0); @JvmField var at = .0; private var ot = .0; private var fd = 1.0; private var fs = .0; @JvmField var rate = 1.0; @JvmField var rr = 1.0; private var or_ = 1.0; private var os = false; private var ua = false
    @JvmField val leg = b["L_Calf"]!!.position.length() + b["L_Foot"]!!.position.length()
    @JvmField var blinkT = rnd(1.0, 3.0); @JvmField var bl = .0; @JvmField var yaw = .0; @JvmField var pit = .0; private var eyeY = .0; private var eyeP = .0; private var sacT = .0; private var sx0 = .0; private var sy0 = .0; private var hy = .0; private var hp = .0
    /** ku shikon: koka (look) dhe vetëm sytë/kryet me përparësi (eyeOn) */
    @JvmField var look: Vector3? = null; @JvmField var eyeOn: Vector3? = null; /** sa i mban telefoni gishtat e secilës dorë: aq hiqen pozat tjera (Duart.kt) */ @JvmField val telW = DoubleArray(2); @JvmField var lookW = 1.0; @JvmField var lookS = 5.0; @JvmField var pm = .6
    @JvmField var face: Map<String, Double> = emptyMap(); @JvmField val fc = DoubleArray(12); @JvmField var fcS = 5.0; @JvmField val vis = DoubleArray(14); @JvmField var sp: Folja? = null
    private var tw = .0; @JvmField var twT = rnd(1.0, 4.0); @JvmField var br = rnd(.0, 6.0); @JvmField var breath = o.breath; @JvmField var blinks = o.blinks; @JvmField var twitch = o.twitch; private var ta = .0; private var tb = .0
    @JvmField val reach = doubleArrayOf(.0, .0); @JvmField val rt = arrayOf(Vector3(), Vector3()); @JvmField var jr = .0; /** gjuha brenda kur bërtet */ @JvmField var gju = .0
    @JvmField var pant = false; /** sa anash i mban krahët, për mënga të trasha (radianë) */ @JvmField var larg = .0; @JvmField var lean = .0; @JvmField var tilt = .0; @JvmField var dead = false; @JvmField var gt: Ecja? = null; @JvmField var ec: Ecës? = null; @JvmField var mv = 0; @JvmField var godit = false
    /** faqja e jashtme e derës: as gishtat as koka s'kalojnë përmes saj */
    @JvmField var muri = Double.NaN
    // ---------- çka i duhet rrjedhës së lojës: kati i vet, ecja, zëri, kush e ka me vete
    @JvmField var e: lugati.loja.Kat? = null; @JvmField var halt = false; @JvmField var sd = .0; @JvmField var u = .0; @JvmField var tv = -9.0; @JvmField var vx = .0; @JvmField var vz = .0; /** ecën pa zhurmë */ @JvmField var qete = false; @JvmField var inft = false; @JvmField var known = false; @JvmField var told = false; /** trashësia e zërit */ @JvmField var zeri = Double.NaN
    @JvmField var tel: Telefoni? = null; @JvmField var mbaj: Mbajtja? = null; @JvmField var kapja: Kapja? = null; @JvmField var shtyn = false; @JvmField var shoku: Actor? = null; @JvmField var zombi: Actor? = null; /** fëmijët që vijnë me të; [fe] vetë është fëmijë; [th] fëmijët që po ngarkohen për të zbritur me të */ @JvmField var thmi: List<Actor> = emptyList(); @JvmField var fe = false; @JvmField var th: Premtim<List<Actor>>? = null; @JvmField var nj: lugati.loja.Njolla? = null; @JvmField var kapur = false; @JvmField var ana = 1.0
    private val iMo = IntArray(FK.size) { mo[FK[it]] ?: -1 }; private val iBlink = mo["blink"]!!; private val iJaw = mo["jaw"]!!
    fun B(n: String): Object3D = b[n]!!

    fun clip(n: String): Klip? = AN.c[n] ?: AN.c[sx + "_" + n] ?: AN.c["m_$n"]
    // kalimi te lëvizja tjetër; nëse ndërpritet një kalim i mëparshëm, niset nga poza e çastit, pa kërcim
    private fun nis() { os = fd < 1 && ua; if (os) { if (sn.size != A.size) sn = FloatArray(A.size); A.copyInto(sn) }; ol = cl_; ot = at; or_ = rr }
    fun play(n: String, fade: Double = .3, rate: Double = 1.0, at: Double = Double.NaN): Klip { val c = clip(n)!!; gt?.let { G -> val z = G.L.last(); if (G.v > 2.4) { cl_ = z.c; this.at = (G.ph + z.o) * z.c.dur; rr = 1.0 }; gt = null }; this.rate = rate; if (c === cl_) return c; nis(); cl_ = c; rr = rate; this.at = if (at.isNaN()) rnd(.0, c.dur) else at; fd = if (ol != null) .0 else 1.0; fs = if (fade != .0) 1 / fade else 99.0; return c }
    // nxitim pa prerje: nga ecja e rëndë te vrapi, hapat ndjekin shpejtësinë v (m/s) që këmbët të mos rrëshqasin
    fun gait(v: Double): Ecja { var g = gt; if (g == null) { val z = clip("z_walk"); if (cl_ != null) { nis(); fd = .0; fs = 1 / .55 }; cl_ = z; at = 8.68; rate = .0; rr = .0; g = Ecja(v, Shkalla.merr(), A.size); gt = g }; g.v = v; return g }
    private fun gaitPose(dt: Double, O: FloatArray) { val G = gt!!; val L = G.L; val C = G.C; val D = G.D; val n = nb; val m = n.size * 4; val sc = root.scale.x * leg * 100 / 79.57; val v = G.v; val vz = cl_!!.v * sc; at += dt * min(2.1, v / vz); sample(cl_!!, at, O)
        var i = 0; while (i < L.size - 2 && v > L[i + 1].c.v * sc) i++; val a = L[i]; val b = L[i + 1]; val w = cl((v / sc - a.c.v) / (b.c.v - a.c.v), .0, 1.0); val sa = a.c.v * a.c.dur; val sb = b.c.v * b.c.dur; val S = (sa + (sb - sa) * w) * sc; val LG = Shkalla.lg
        if (v > vz * 2.1 && !G.on) { G.on = true; var bd = 1e9; for (k in 0..31) { sample(a.c, (k / 32.0 + a.o) * a.c.dur, C); var d = .0; for (j in LG) d += 1 - abs(O[j * 4] * C[j * 4] + O[j * 4 + 1] * C[j * 4 + 1] + O[j * 4 + 2] * C[j * 4 + 2] + O[j * 4 + 3] * C[j * 4 + 3]); if (d < bd) { bd = d; G.ph = k / 32.0 } } }
        G.S = if (G.on) S else vz * 1.5; if (!G.on) return; G.ph += dt * v / S; G.g = min(1.0, G.g + dt * 6); val g = G.g * G.g * (3 - 2 * G.g); val z = L.last(); val u = cl((v / sc - 1.1) / 2.3, .0, 1.0) * g
        sample(a.c, (G.ph + a.o) * a.c.dur, C); sample(b.c, (G.ph + b.o) * b.c.dur, D); for (j in LG) { nl2(C, D, j * 4, w); nl2(O, C, j * 4, g) }; for (k in m until O.size) O[k] = (O[k] + (C[k] + (D[k] - C[k]) * w - O[k]) * g).toFloat()
        if (u > 0) { if (b !== z) sample(z.c, (G.ph + z.o) * z.c.dur, D); for (j in n.indices) if (!Shkalla.lgs[j]) nl2(O, D, j * 4, u * u * (3 - 2 * u)) } }
    fun say(line: Fjali?, t0: Double = .0) { sp = line?.let { Folja(it, -t0) } }
    /** rrotullim në hapësirën e personit */
    fun rotW(b: Object3D, ax: Vector3, a: Double, w: Double = 1.0) { b.parent!!.getWorldQuaternion(_q); root.getWorldQuaternion(_q2); _v.copy(ax).applyQuaternion(_q2).applyQuaternion(_q.invert()); b.quaternion.premultiply(_q3.setFromAxisAngle(_v, a * w)); b.updateMatrixWorld(true) }

    /** lëvizja e një kuadri; duart, telefoni e skenat e mbështjellin me të tyren */
    @JvmField var upd: (Double, Vector3?) -> Unit = { dt, cam -> baza(dt, cam) }
    fun update(dt: Double, cam: Vector3? = null) = upd(dt, cam)
    @JvmField var duar: Duart? = null; /** të llogaritura në sfond, ende pa u lidhur */ @JvmField var duarG: Duart? = null; @JvmField var shoket: Cifti? = null; /** kthimi e përkulja e trupit kur flet (Duart.kt) */ @JvmField var tors: ((Double) -> Unit)? = null
    private fun baza(dt: Double, cam: Vector3?) {
        ec?.para(dt); val n = nb; val O = A; val P = B_; t += dt; at += dt * rate; br += dt * (if (pant) 5.2 else 1.55); if (cl_ == null) play("idle"); if (gt != null) gaitPose(dt, O) else sample(cl_!!, at, O)
        val old = ol; if (fd < 1 && old != null) { fd = min(1.0, fd + dt * fs); ot += dt * (if (or_ == .0) 1.0 else or_); if (os) sn.copyInto(P) else sample(old, ot, P); val w = 1 - fd * fd * (3 - 2 * fd); for (i in n.indices) nl2(O, P, i * 4, w); for (i in n.size * 4 until O.size) O[i] = (O[i] + (P[i] - O[i]) * w).toFloat() }
        ua = true; for (i in n.indices) n[i].quaternion.set(O[i * 4].toDouble(), O[i * 4 + 1].toDouble(), O[i * 4 + 2].toDouble(), O[i * 4 + 3].toDouble())
        val e = n.size * 4; val k = leg * 100 / cl_!!.leg; val r = B("Bip01"); r.position.set(O[e] * k, O[e + 1] * k, O[e + 2] * k); root.updateMatrixWorld(true)
        val sp1 = B("Spine1"); val sp2 = B("Spine2"); val neck = B("Neck"); val head = B("Head")
        val bs = sin(br) * breath; rotW(sp1, BX, -bs * .012 * (if (pant) 2.4 else 1.0)); rotW(sp2, BX, -bs * .014 * (if (pant) 2.4 else 1.0)); if (lean != .0) rotW(sp1, BX, lean); ec?.trup(dt); tors?.invoke(dt) // ec: hapat dhe pesha e trupit; tors: lëvizja e trupit gjatë bisedës
        // dridhje e të infektuarve
        if (twitch != .0) { twT -= dt; if (twT < 0) { twT = rnd(.5, 3.4) / twitch; tw = 1.0; ta = rnd(-1.0, 1.0); tb = rnd(-.5, 1.0) }; tw *= exp(-dt * 7); val q = tw * sin(t * 46) * .5 + tw * .7; rotW(neck, BZ, q * .26 * ta); rotW(head, BY, q * .2 * tb); rotW(B("R_Clavicle"), BZ, q * .12) }
        if (tilt != .0) rotW(head, BZ, tilt)
        // vështrimi
        val tg = eyeOn ?: look ?: cam; var ty = .0; var tp = .0; if (tg != null && lookW != .0) { head.getWorldPosition(_v2); root.getWorldQuaternion(_q2); _v3.copy(tg).sub(_v2).applyQuaternion(_q2.invert()); ty = atan2(_v3.x, _v3.z); tp = atan2(_v3.y - .09, hyp(_v3.x, _v3.z)); if (abs(ty) > 1.9) ty = .0
            // drejtimi i kokës nga klipi
            head.getWorldQuaternion(_q); _v.set(.0, .0, 1.0).applyQuaternion(_q3.copy(head.w0!!).invert()).applyQuaternion(_q).applyQuaternion(_q2); val y0 = atan2(_v.x, _v.z); val p0 = asin(cl(_v.y, -1.0, 1.0)); hy = y0; hp = p0
            val dy = cl(ty - y0, -1.05, 1.05) * lookW; val dp = cl(tp - p0, -pm, pm) * lookW; val s = 1 - exp(-dt * (if (lookS > 0) lookS else 5.0)); yaw += (dy * .82 - yaw) * s; pit += (dp * .7 - pit) * s }
        else { val s = 1 - exp(-dt * 4); yaw -= yaw * s; pit -= pit * s }
        rotW(neck, BY, yaw * .4); rotW(neck, BX, -pit * .4); rotW(head, BY, yaw * .6); rotW(head, BX, -pit * .6)
        sacT -= dt; if (sacT < 0) { sacT = rnd(.5, 2.2); val a = if (dead) .0 else .05; sx0 = rnd(-a, a); sy0 = rnd(-a * .6, a * .6); if (R.r() < .18 && !dead) { sx0 *= 4; sacT = .45 } }
        run { val ey = cl((if (tg != null) ty - hy - yaw else .0) + sx0, -.42, .42); val ep = cl((if (tg != null) tp - hp - pit else .0) + sy0, -.26, .26); val s = 1 - exp(-dt * 28); eyeY += (ey - eyeY) * s; eyeP += (ep - eyeP) * s; for (q in SY) { val b = B(q); b.quaternion.copy(b.q0!!); rotE(b, eyeY, -eyeP) } }
        // krahët pak anash, që mënga e trashë të mos hyjë te çanta
        if (larg != .0) for (i in 0..1) { val w = 1 - min(1.0, reach[i]); if (w > 0) rotW(B(if (i == 1) "R_UpperArm" else "L_UpperArm"), BZ, if (i == 1) -larg else larg, w) }
        // duart drejt një pike
        for (i in 0..1) if (reach[i] > .01) ik(i, rt[i], reach[i])
        if (!muri.isNaN()) prit()
        // pulitja
        blinkT -= dt; if (blinkT < 0 && blinks > 0) { blinkT = rnd(1.6, 5.0) / blinks; if (R.r() < .15) blinkT = .28; bl = .0001 }; if (bl > 0) { bl += dt / .17; if (bl >= 1) bl = .0 }
        mouth(dt)
    }
    private fun zb(n: String): Double = b[n]?.getWorldPosition(_v2)?.z ?: -9.0
    // dera e mbyllur: as gishtat, as koka e atij jashtë nuk kalojnë përmes saj
    private fun prit() { val sc = root.scale.x; val o = zb("Head") + .14 * sc - muri; if (o > 0) { root.position.z -= o; root.updateMatrixWorld(true) }
        for (i in 0..1) { val s = if (i == 1) "R_" else "L_"; for (q in 0..3) { var m = max(zb(s + "Forearm") + .045 * sc, zb(s + "Hand") + .035 * sc); for (f in 0..4) { val a = zb(s + "Finger" + f + "1"); val c = zb(s + "Finger" + f + "2"); m = max(max(m, a + .014 * sc), max(c + .014 * sc, c + (c - a) * 1.05 + .010 * sc)) }; val d = m - muri; if (d <= .001) break; B(s + "Hand").getWorldPosition(_v4); _v4.z -= d + .002; ik(i, _v4, 1.0) } } }
    private fun rotE(b: Object3D, y: Double, p: Double) { b.parent!!.getWorldQuaternion(_q); _q.invert()
        // boshtet e kokës, jo të trupit
        val hd = B("Head"); hd.getWorldQuaternion(_q3); _q3.multiply(_q2.copy(hd.w0!!).invert()); val a = _v.set(.0, 1.0, .0).applyQuaternion(_q3).applyQuaternion(_q); val c = _v2.set(1.0, .0, .0).applyQuaternion(_q3).applyQuaternion(_q); b.quaternion.premultiply(_q2.setFromAxisAngle(a, y)).premultiply(_q2.setFromAxisAngle(c, p)) }
    private fun mouth(dt: Double) {
        val V = vis; var L: String? = null; var am = 1.0; V0.fill(.0)
        sp?.let { s -> s.t = s.l.now?.invoke() ?: (s.t + dt); val v = s.l.v; val t = s.t + .03; val m = if (s.l.a != null) .045 else .07; L = s.l.a; L?.let { a -> val i = max(0, (t * 25).toInt()); am = .5 + .075 * (if (i < a.length) a[i] - '0' else 0) }
            if (t > s.l.d + .15) sp = null else { var i = 0; while (i < v.size) { val a = v[i]; val b = v[i + 1]; val k = v[i + 2].toInt(); i += 3; if (k < 0 || t < a - m || t > b + m) continue; val x = min(1.0, (t - a + m) / (m + .02)) * min(1.0, (b + m - t) / (m + .02)); V0[k] = max(V0[k], max(.0, x)) } } }
        // p, b, m e mbyllin gojën krejt
        val cz = 1 - .85 * V0[0]; for (i in 1..13) V0[i] *= cz * (if (i > 8) am else 1.0)
        val s = 1 - exp(-dt * (if (L != null) 42 else 30)); val gn = if (L != null) .8 else if (dead) .55 else .64; var j = .0; for (i in 0..13) { V[i] += (V0[i] - V[i]) * s; w[i] = (V[i] * gn).toFloat(); j = max(j, V[i] * HAP[i]) }
        if (gju > 0) w[4] = max(w[4], (gju * w[9]).toFloat()) // kur bërtet: gjuha mbetet brenda, shihet hapësira nën dhëmbë
        val g = 1 - exp(-dt * fcS); for (i in FK.indices) { fc[i] += ((face[FK[i]] ?: .0) - fc[i]) * g; w[iMo[i]] = fc[i].toFloat() }
        w[iBlink] = max(fc[11], if (bl > 0) sin(bl * PI) * 1.05 else .0).toFloat(); w[iJaw] = min(1.0, fc[0] + j * .05).toFloat()
        val jb = B("MJaw"); jb.quaternion.copy(jb.q0!!); val op = fc[0] * .36 + j * .045; if (op > .002 || jr != .0) { val hd = B("Head"); hd.getWorldQuaternion(_q3); _q3.multiply(_q2.copy(hd.w0!!).invert()); jb.parent!!.getWorldQuaternion(_q).invert(); _v.set(1.0, .0, .0).applyQuaternion(_q3).applyQuaternion(_q); jb.quaternion.premultiply(_q2.setFromAxisAngle(_v, op)); if (jr != .0) { _v.set(.0, .0, 1.0).applyQuaternion(_q3).applyQuaternion(_q); jb.quaternion.premultiply(_q2.setFromAxisAngle(_v, jr * op)) } }
    }
    fun ik(i: Int, tgt: Vector3, w: Double) { // krah me dy kocka
        val s = if (i == 1) "R_" else "L_"; val U = B(s + "UpperArm"); val F = B(s + "Forearm"); val H = B(s + "Hand"); val a = U.getWorldPosition(IA); val b = F.getWorldPosition(IB); val c = H.getWorldPosition(IC); val l1 = a.distanceTo(b); val l2 = b.distanceTo(c); ID.copy(c).lerp(tgt, w).sub(a); val d = cl(ID.length(), .12, (l1 + l2) * .985); val dir = ID.normalize()
        // boshti i bërrylit: poshtë dhe jashtë
        root.getWorldQuaternion(_q3); IE.set(if (i == 1) -.55 else .55, -.8, -.25).applyQuaternion(_q3); IE.addScaledVector(dir, -IE.dot(dir)).normalize(); val ca = cl((l1 * l1 + d * d - l2 * l2) / (2 * l1 * d), -1.0, 1.0); val sa = sqrt(1 - ca * ca); val el = _v3.copy(a).addScaledVector(dir, l1 * ca).addScaledVector(IE, l1 * sa)
        aim(U, b.sub(a), _v.copy(el).sub(a)); U.updateMatrixWorld(true); F.getWorldPosition(IB); H.getWorldPosition(IC); aim(F, IC.sub(IB), _v.copy(a).addScaledVector(dir, d).sub(IB)); F.updateMatrixWorld(true)
    }
    companion object { private val SY = arrayOf("LEye", "REye")
        val VI = mapOf("PP" to 0, "FF" to 1, "TH" to 2, "DD" to 3, "KK" to 4, "CH" to 5, "SS" to 6, "nn" to 7, "RR" to 8, "aa" to 9, "E" to 10, "I" to 11, "O" to 12, "U" to 13) }
}
private fun aim(b: Object3D, from: Vector3, to: Vector3) { _q.setFromUnitVectors(from.normalize(), to.normalize()); b.parent!!.getWorldQuaternion(_q2); _q3.copy(_q2).invert().multiply(_q).multiply(_q2); b.quaternion.premultiply(_q3) }

/** baza me boshtin y të dhënë dhe x sa më afër */
fun basis(x0: Vector3, y0: Vector3): Quaternion { val y = y0.clone().normalize(); val x = x0.clone().addScaledVector(y, -x0.dot(y)).normalize(); return Quaternion().setFromRotationMatrix(Matrix4().makeBasis(x, y, Vector3().crossVectors(x, y))) }
/** grup në hapësirën e trupit që lëviz me kockën */
fun onBone(p: Human, n: String): Group { val b = p.b[n]!!; val g = Group(); g.matrixAutoUpdate = false; g.matrix.copy(p.inv[p.bones.indexOf(b)]); b.add(g); return g }
