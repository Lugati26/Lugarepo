// Qinani e Xhaviti: duart me cigare e shkrepsë, flaka, tymi. Port i cifti.js.
package lugati.njeri

import lugati.bota.Bota
import lugati.bota.Zjarr
import lugati.gl.Num
import lugati.m3.*
import kotlin.math.*

const val LEN = .082; const val RC = .0039 // cigarja: gjatësia, rrezja

/** vendi i gojës: vija mes buzëve, pak në cep */
fun goja(p: Human, s: Double = 1.0): Vector3 { val P = p.h.pjesa("head").g.position; val n = P.size / 3; var nz = -9.0; var ny = .0; for (i in 0 until n) if (abs(P[i * 3]) < .02 && P[i * 3 + 1] > 1.4 && P[i * 3 + 2] > nz) { nz = P[i * 3 + 2].toDouble(); ny = P[i * 3 + 1].toDouble() }
    val pr = ArrayList<DoubleArray>(); var y = ny - .060; while (y < ny - .020) { var z = -9.0; for (i in 0 until n) if (abs(P[i * 3] - s * .010) < .007 && abs(P[i * 3 + 1] - y) < .0022) z = max(z, P[i * 3 + 2].toDouble()); pr.add(doubleArrayOf(y, z)); y += .002 }
    var b: DoubleArray? = null; var bd = -1.0; for (i in 2 until pr.size - 2) { val u = pr.subList(max(0, i - 5), i).maxOf { it[1] }; val d = pr.subList(i + 1, min(pr.size, i + 6)).maxOf { it[1] }; val k = min(u, d) - pr[i][1]; if (pr[i][1] > -1 && k > bd) { bd = k; b = pr[i] } }
    return if (b != null) V(s * .010, b[0], pr.filter { abs(it[0] - b[0]) < .008 }.maxOf { it[1] } - .004) else V(s * .010, ny - .038, nz - .02 - .004) }

/** cigarja: x nga 0 te maja e filtrit deri te LEN te thëngjilli */
class Cigare { @JvmField val g = Group(); private val G = ArrayList<Geometry>(); @JvmField val th = Material.std("#160603", 1.0); @JvmField val hiri: Mesh
    private fun cy(r: Double, l: Double, x: Double, m: Material): Mesh { val q = Forma.cilinder(r, r, l, 14); q.rotateZ(PI / 2); q.translate(x, .0, .0); G.add(q); val e = Mesh(q, m); e.castShadow = true; e.frustumCulled = false; g.add(e); return e }
    init { cy(RC, .024, .012, Material.std("#b9783c", .8)); cy(RC * .98, LEN - .024, .024 + (LEN - .024) / 2, Material.std("#d9d6cd", .9)); hiri = cy(RC * .90, .005, LEN + .0022, Material.std("#5d5a57", 1.0)); th.emissive.set("#ff3d08"); th.emissiveIntensity = .0; cy(RC * .93, .0026, LEN - .0002, th); hiri.visible = false }
    fun liro() { g.removeFromParent(); G.forEach { hiqGjeo(it) } } }
private fun send(p: Actor, g: Group, q: Geometry, m: Material, x: Double, y: Double, z: Double): Mesh { val e = Mesh(q, m); e.position.set(x, y, z); e.castShadow = true; e.frustumCulled = false; p.mats.add(m); g.add(e); p.shtesa.add(q); return e }
/** kutia: kapaku i hapur, tri cigare dalin pak */
private fun kutia(p: Actor): Group { val g = Group(); fun bx(a: Double, b: Double, c: Double, x: Double, y: Double, z: Double, n: String, r: Double) = send(p, g, Forma.kuti(a, b, c), Material.std(n, r), x, y, z)
    bx(.022, .066, .055, .0, -.010, .0, "#e4e1d8", .55); bx(.0225, .026, .0555, .0, -.020, .0, "#8e1f22", .5); bx(.022, .004, .055, -.017, .034, .0, "#e4e1d8", .55).rotation.z = .9; for ((z, h) in listOf(-.016 to .004, -.002 to .016, .014 to .006)) bx(.0078, .02, .0078, .002, .022 + h, z, "#b9783c", .8); return g }
private val SHK_MAJA = V(.0, .044, .0)
private fun shkrepsa(p: Actor): Group { val g = Group(); val b = Forma.cilinder(.0105, .0105, .056, 18); b.scale(1.0, 1.0, .62); send(p, g, b, Material.std("#b3341f", .25).also { it.transparent = true; it.opacity = .92 }, .0, .0, .0); val k = Forma.cilinder(.0088, .0100, .014, 16); k.scale(1.0, 1.0, .62); send(p, g, k, Material.std("#c9ccd0", .25, .9), .0, .035, .0); val r = Forma.cilinder(.0034, .0034, .008, 12); r.rotateX(PI / 2); send(p, g, r, Material.std("#6e7074", .5, .8), .0, .0425, .0); return g }

/** Flaka dhe tymi: katrorë që shikojnë gjithmonë nga kamera, një vizatim i vetëm secila. */
class FlakaTymi(sk: Object3D) {
    private class Tym { val p = Vector3(); val v = Vector3(); var t = .0; var L = .0; var s = .0; var o = .0 }
    private val N = 26; private val pos = FloatArray(N * 12); private val al = FloatArray(N * 12); private val g = Geometry(); private val S: Mesh; @JvmField val flaka: Mesh; private val fg = Forma.plan(1.0, 1.0).also { it.translate(.0, .5, .0) }; private val uT = Num(); private val uK = Num(); private val L = arrayOfNulls<Tym>(N); private var nx = 0; @JvmField var k = .0; @JvmField var kT = .0; private val r = Vector3(); private val u = Vector3(); private val a = Vector3()
    init { val uv = FloatArray(N * 8); val ix = IntArray(N * 6); for (i in 0 until N) { floatArrayOf(0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f).copyInto(uv, i * 8); intArrayOf(i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3).copyInto(ix, i * 6); val sd = (R.r() * 9).toFloat(); for (j in 0..3) al[(i * 4 + j) * 3 + 1] = sd }
        g.position = pos; g.uv = uv; g.color = al; g.index = ix; g.dinamike = true; g.rrezja = 9.0
        val mS = Material(Material.SHADER); mS.transparent = true; mS.depthWrite = false; mS.color.setRGB(.20, .21, .22)
        mS.vs = "precision highp float;in vec3 aP;in vec2 aU;in vec3 aC;uniform mat4 uVP;out float a,s;out vec2 u;void main(){a=aC.x;s=aC.y;u=aU;gl_Position=uVP*vec4(aP,1.);}"
        mS.fs = "precision highp float;float h(vec2 p){p=fract(p*vec2(127.1,311.7));p+=dot(p,p+34.5);return fract(p.x*p.y);}float n(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h(i),h(i+vec2(1,0)),f.x),mix(h(i+vec2(0,1)),h(i+vec2(1,1)),f.x),f.y);}uniform vec3 uCol;in float a,s;in vec2 u;out vec4 o;void main(){vec2 q=u*2.-1.;float r=dot(q,q),k=n(u*3.2+s*7.)*.6+n(u*7.+s*3.)*.4;float e=a*(1.-smoothstep(.05,1.,r))*smoothstep(.12,.75,k+.25*(1.-r));if(e<.003)discard;o=vec4(uCol,e);}"
        S = Mesh(g, mS); S.frustumCulled = false; S.renderOrder = 6; S.visible = false; sk.add(S)
        val mF = Material(Material.SHADER); mF.transparent = true; mF.additive = true; mF.depthWrite = false; mF.u = hashMapOf("t" to uT, "k" to uK)
        mF.vs = "precision highp float;in vec3 aP;in vec2 aU;uniform mat4 uVP,uM;out vec2 u;void main(){u=aU;gl_Position=uVP*uM*vec4(aP,1.);}"
        mF.fs = "precision highp float;uniform float t,k;in vec2 u;out vec4 o;void main(){float y=u.y,x=(u.x-.5)*2.+sin(t*23.+y*5.)*.10*y+sin(t*41.)*.05*y;float w=.62*sqrt(max(0.,y*3.2))*pow(max(0.,1.-y),.72);float d=1.-smoothstep(w*.45,w+.02,abs(x));vec3 c=mix(vec3(5.2,2.6,.55),vec3(6.,1.5,.12),smoothstep(.35,1.,y));c=mix(vec3(.12,.35,1.6),c,smoothstep(.04,.24,y));o=vec4(c*d*k*smoothstep(0.,.05,y),1.);}"
        flaka = Mesh(fg, mF); flaka.frustumCulled = false; flaka.visible = false; flaka.renderOrder = 7; sk.add(flaka) }
    fun fryj(P: Vector3, D: Vector3, n: Int = 1, sz: Double = .03, op: Double = .34, sp: Double = .03, jt: Double = 1.9) { for (i in 0 until n) { val q = L[nx] ?: Tym().also { L[nx] = it }; nx = (nx + 1) % N; q.p.copy(P); q.v.copy(D).add(V((R.r() - .5) * sp, (R.r() - .5) * sp, (R.r() - .5) * sp)); q.t = -i * .045; q.L = jt * (.8 + R.r() * .5); q.s = sz * (.8 + R.r() * .4); q.o = op } }
    fun frame(dt: Double, cam: Camera, t: Double) { k += (kT - k) * (1 - exp(-dt * 22)); flaka.visible = k > .02; if (flaka.visible) { uT.v = t; uK.v = k * (.86 + .14 * sin(t * 37)); flaka.scale.set(.013 * (.6 + .4 * k), .036 * k * (1 + .10 * sin(t * 29)), 1.0); flaka.rotation.set(.0, atan2(cam.position.x - flaka.position.x, cam.position.z - flaka.position.z), .0) }
        r.setFromMatrixColumn(cam.matrixWorld, 0); u.setFromMatrixColumn(cam.matrixWorld, 1); var any = false; for (i in 0 until N) { val q = L[i]; if (q == null || q.t > q.L) { for (j in 0..3) al[(i * 4 + j) * 3] = 0f; if (q != null) for (j in 0 until 12) pos[i * 12 + j] = 0f; continue }; any = true; q.t += dt; val k = cl(q.t / q.L, .0, 1.0); if (q.t > 0) { q.v.multiplyScalar(exp(-dt * 2.1)); q.v.y += dt * .10; q.p.addScaledVector(q.v, dt); q.p.x += sin(q.t * 3.1 + i) * dt * .02 }; val s = q.s * (1 + k * 4.2); val o = if (q.t > 0) q.o * ss(.0, .10, k) * (1 - k).pow(1.4) else .0
            for (j in 0..3) { val X = if (j == 1 || j == 2) 1 else -1; val Y = if (j > 1) 1 else -1; a.copy(q.p).addScaledVector(r, X * s).addScaledVector(u, Y * s); pos[i * 12 + j * 3] = a.x.toFloat(); pos[i * 12 + j * 3 + 1] = a.y.toFloat(); pos[i * 12 + j * 3 + 2] = a.z.toFloat(); al[(i * 4 + j) * 3] = o.toFloat() } }
        S.visible = any; if (any) g.version++ }
    fun liro() { S.removeFromParent(); flaka.removeFromParent(); hiqGjeo(g); hiqGjeo(fg) } }

/** Pozat e duarve (s: ana), në hapësirën e trupit. */
class PozatC(a: Actor, b: Actor, A: Duart, B: Duart, gj: Vector3, gd: Vector3, pak: Group, maja: Vector3) { private val L = A[0]; private val R = A[1]
    private fun nT(T: Vector3, F: Vector3) = Vector3().crossVectors(T, F).normalize() // N nga ana e gishtit të madh (T) për dorën e djathtë
    private fun xh(p: Actor, h: Dora, fg: String = "xhep"): Poza { val s = h.s; val q = Vector3().setFromMatrixPosition(p.lind("Pelvis")); return Poza("Pelvis", V(s * .145, q.y - .115, q.z + .055), n1(-s * .05, -1.0, .05), n1(-s * .93, .0, -.36), V(s * .55, .05, -.85), "gC", fg) }
    private val mk = Vector3(); private val Fm = n1(.62, .22, .76); private val Fg = n1(.80, .58, .02)
    val xhL = xh(a, L); val xhR = xh(a, R); val xhLk = xh(a, L, "kuti"); val xhRs = xh(a, R, "shkr"); val mban = Poza(null, V(.15, 1.10, .29), n1(-.30, .25, .9), n1(-.85, .30, -.25), V(.6, -.8, -.2), "kut", "kuti")
    val ofron = Poza(null, V(.06, 1.16, .27), n1(.42, .16, .88), n1(-.80, .50, .35), V(.4, -.9, -.2), "kut", "kuti")
    val marr = Poza(null, null, Fm, nT(n1(-.05, .83, -.56), Fm), V(-.5, -.85, -.1), "pinch", "marr") { L.grup.localToWorld(L.kut.clone().add(V(.0, .043, .0).applyQuaternion(pak.quaternion))) }
    val ve = Poza("Head", gj.clone().addScaledVector(gd, .022), Fg, nT(gd.clone().negate(), Fg), V(-.62, -.78, .05), "pinch", "marr")
    val goja = Poza("Head", gj.clone().addScaledVector(gd, .017), n1(.66, .74, -.02), gd.clone().negate(), V(-.62, -.78, .05), "gC", "cig")
    val ndez = Poza(null, null, n1(.50, .20, .84), n1(.86, -.05, -.50), V(-.25, -1.0, -.12), "maja", "shkr") { mk.copy(maja).add(V(.0, -.028, .0)) }
    val mbroj = Poza("Head", gj.clone().addScaledVector(gd, LEN - .004).add(V(-.080, -.014, .010)), n1(.22, .66, .70), n1(1.0, -.05, -.25), V(-.6, -.8, .0), "pal", "kup")
    val ul = Poza(null, V(-.15, 1.17, .25), n1(.42, .70, .56), n1(.35, .25, -.90), V(-.55, -.85, -.1), "gC", "cig"); val lir = Poza(vetGishtat = true, fg = "cig"); val qete = Poza(vetGishtat = true, fg = "qete") }

/** Skena e dyshes: a e jep dhe e ndez cigaren, b e merr dhe e pi. */
class Cifti(val a: Actor, val b: Actor, sk: Object3D, val W: Bota) {
    @JvmField val A = duart(a); @JvmField val B = duart(b); @JvmField val ft = FlakaTymi(sk); @JvmField val pak = kutia(a); @JvmField val shk = shkrepsa(a); @JvmField val cig = Cigare(); private val L = A[0]; private val R = A[1]; private val D = B[1]
    private val gj = goja(b, -1.0); private val gG = onBone(b, "Head"); private val gd = n1(-.10, -.10, 1.0); private val X1 = V(1.0, .0, .0); @JvmField val maja = Vector3(); @JvmField val P = PozatC(a, b, A, B, gj, gd, pak, maja)
    @JvmField var ndezur = false; @JvmField var thith = false; private var e = .0; @JvmField var fryn = .0; private var rr = Double.NaN; private var puna = false
    private fun ve(h: Dora, o: Group, c: Vector3, x: Vector3, y: Vector3) { h.grup.add(o); o.position.copy(c); o.quaternion.copy(basis(x, y)) }
    private fun tm(h: Dora) = h.n.clone().cross(h.f).multiplyScalar(if (h.i == 1) -1.0 else 1.0)
    fun neGoje() { gG.add(cig.g); cig.g.position.copy(gj).addScaledVector(gd, -.010); cig.g.quaternion.setFromUnitVectors(X1, gd) }
    fun neDore() { D.grup.add(cig.g); cig.g.position.copy(D.gC).addScaledVector(D.gA, .027); cig.g.quaternion.setFromUnitVectors(X1, D.gA.clone().negate()) }
    private fun neMaje(x: Double) { D.grup.add(cig.g); cig.g.position.copy(D.pinch).addScaledVector(D.t, x); cig.g.quaternion.setFromUnitVectors(X1, D.t.clone().negate()) }
    private class Q(var t: Double, val f: () -> Unit); private val Q_ = ArrayList<Q>(); fun pas(t: Double, f: () -> Unit) { Q_.add(Q(t, f)) }
    private val kr = doubleArrayOf(.0, .0); private val krT = doubleArrayOf(.0, .0); private var wt = .0; private var ft_ = .0; private val g0 = Vector3(); private val g1 = Vector3()
    init {
        // sendet në dorë: kutia lart kah gishti i madh, shkrepsa në grusht, cigarja mes dy gishtave
        ve(L, pak, L.kut, L.n, tm(L).addScaledVector(L.f, .55)); ve(R, shk, R.shk, R.n, tm(R)); R.maja = R.shk.clone().add(SHK_MAJA.clone().applyQuaternion(shk.quaternion)); pak.visible = false; shk.visible = false; cig.g.visible = false; neDore() // filtri del kah gishti i madh
        for (h in A.d + B.d) h.shko(P.qete, .01)
        // trupi: kush e ndez dhe kush e merr zjarrin përkulen pak njëri kah tjetri
        val qa = Quaternion(); val qb = Quaternion(); val ax = Vector3(); listOf(A to a, B to b).forEachIndexed { i, (d, p) -> d.mes.add { dt -> kr[i] += (krT[i] - kr[i]) * (1 - exp(-dt * 4.5)); val k = kr[i]; if (k >= .002) { p.root.getWorldQuaternion(qa); ax.set(1.0, .0, .0).applyQuaternion(qa); fun r(n: String, x: Double) { val o = p.b[n] ?: return; o.getWorldQuaternion(qb).premultiply(qa.setFromAxisAngle(ax, x)); o.parent!!.getWorldQuaternion(qa).invert().multiply(qb); o.quaternion.copy(qa); o.updateMatrixWorld(true) }; r("Spine1", k * .5); r("Spine2", k * .5); r("Head", -k * (if (i == 1) .35 else .8)) } } }
        // maja e cigares llogaritet nga koka e tij, para se dora e tjetrit ta kërkojë
        A.para.add { dt -> val go = ArrayList<Q>(); for (q in Q_) { q.t -= dt; if (q.t <= 0) go.add(q) }; if (go.isNotEmpty()) { go.sortBy { it.t }; for (q in go) { Q_.remove(q); q.f() } }; if (!rr.isNaN()) { rr += dt; neMaje(.012 + .020 * ss(.15, .6, rr)) }; maja.copy(gj).addScaledVector(gd, LEN - .012); gG.updateWorldMatrix(true, false); gG.localToWorld(maja) }
        B.pas.add { dt -> cig.g.updateWorldMatrix(true, true); e += ((if (ndezur) (if (thith) 9.0 else 1.6 + .5 * sin(b.t * 2.3)) else .0) - e) * (1 - exp(-dt * 5)); cig.th.emissiveIntensity = e; cig.hiri.visible = ndezur
            if (ndezur && cig.g.visible) { wt += dt; if (wt > .16) { wt = .0; ft.fryj(cig.g.localToWorld(g0.set(LEN + .004, .0, .0)), g1.set(.0, .13, .0), 1, .0065, .20, .012, 1.7) } }
            if (fryn > 0) { fryn -= dt; ft_ += dt; if (ft_ > .075) { ft_ = .0; gG.updateWorldMatrix(true, false); val m = gG.localToWorld(g0.copy(gj).setX(.0)); val d = gG.localToWorld(g1.copy(gj).setX(.0).add(V(.0, -.05, .62))).sub(m); ft.fryj(m, d, 1, .020, .30, .10, 1.6) } }
            ft.frame(dt, W.c, b.t); if (ft.k > .02) { ft.flaka.position.copy(R.grip("maja")); val z = W.zj; if (z != null && z.p === ft.flaka.position) z.k = ft.k else W.zj = Zjarr(ft.flaka.position, ft.k) } else W.zj = null }
        b.kurIkin.add { W.zj = null; cig.liro(); ft.liro() } }
    /** nxjerr kutinë ndërsa ecën */
    fun nxjerr() { L.shko(P.xhL, .42); pas(.5) { pak.visible = true; L.shko(P.mban, .55, .10) } }
    /** ia jep, ai e merr, ia ndez; [zeri] lëshohet kur prek gurin */
    fun jep(zeri: () -> Unit) { L.shko(P.ofron, .5); D.shko(P.marr, .62, .04); krT[0] = .06; krT[1] = .03; R.shko(P.xhR, .45)
        pas(.68) { cig.g.visible = true; neMaje(.012); rr = .0; D.shko(P.ve, .72, .05) }; pas(.74) { L.shko(P.xhLk, .62, .0) }; pas(.62) { shk.visible = true }; pas(.92) { R.shko(P.ndez, .82, .10); krT[0] = .19; krT[1] = .06 }; pas(1.34) { pak.visible = false; L.shko(P.xhL, .2) }
        pas(1.44) { rr = Double.NaN; neGoje(); D.shko(P.mbroj, .45, .03) }
        pas(1.75) { zeri(); pas(.07) { ft.k = .5 }; pas(.64) { ft.k = .6 }; pas(.70) { ft.kT = 1.0 }; pas(1.15) { ndezur = true; thith = true }; pas(2.18) { ft.kT = .0; thith = false; R.shko(P.xhRs, .70, .08); krT[0] = .0; krT[1] = .0 }; pas(2.12) { D.shko(P.goja, .42) }; pas(2.58) { neDore(); D.shko(P.ul, .65, .05) }; pas(2.92) { shk.visible = false; R.shko(P.xhR, .15) }; pas(3.08) { R.shko(P.qete, .6); L.shko(P.qete, .6) }; pas(2.95) { fryn = .8 } } }
    /** një thithje kur nuk flet */
    fun pi() { if (puna) return; puna = true; D.shko(P.goja, .7, .05); pas(.72) { thith = true }; pas(1.45) { thith = false }; pas(1.55) { D.shko(P.ul, .7, .04) }; pas(1.95) { fryn = .9 }; pas(3.2) { puna = false } }
    fun pusho() { krT[0] = .0; krT[1] = .0; for (h in A.d + B.d) if (h.k !== P.qete && h.k !== P.lir) h.shko(if (h === D && cig.g.visible) P.lir else P.qete, .5) } }
