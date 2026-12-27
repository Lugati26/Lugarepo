// Pema e skenës: objekte, rrjeta, kocka, drita, kamera.
package lugati.m3

import kotlin.math.*

open class Object3D {
    @JvmField var name = ""
    @JvmField val position = Vector3()
    @JvmField val quaternion = Quaternion()
    @JvmField val rotation = Euler(quaternion)
    @JvmField val scale = Vector3(1.0, 1.0, 1.0)
    @JvmField val matrix = Matrix4()
    @JvmField val matrixWorld = Matrix4()
    @JvmField var matrixAutoUpdate = true
    @JvmField var visible = true
    @JvmField var castShadow = false
    @JvmField var receiveShadow = false
    @JvmField var frustumCulled = true
    @JvmField var renderOrder = 0
    /** shtresat: biti 0 krejt, biti 1 vetëm pasqyra, biti 2 vetëm kamera kryesore */
    @JvmField var layers = 1
    @JvmField var parent: Object3D? = null
    @JvmField val children = ArrayList<Object3D>()
    /** kockat: poza fillestare (q0, p0) dhe rrotullimi në hapësirën e modelit (w0) */
    @JvmField var q0: Quaternion? = null
    @JvmField var p0: Vector3? = null
    @JvmField var w0: Quaternion? = null
    /** 1: lëviz vetë, prandaj s'hyn te ambienti i pjekur */
    @JvmField var act = false
    @JvmField val ud = HashMap<String, Any?>()

    fun add(vararg o: Object3D): Object3D { for (x in o) { x.parent?.children?.remove(x); x.parent = this; children.add(x) }; return this }
    fun remove(vararg o: Object3D): Object3D { for (x in o) if (children.remove(x)) x.parent = null; return this }
    fun removeFromParent(): Object3D { parent?.remove(this); return this }
    fun clear(): Object3D { for (c in children) c.parent = null; children.clear(); return this }
    /** ndërron prindin pa e lëvizur objektin në botë */
    fun attach(o: Object3D): Object3D {
        updateWorldMatrix(true, false); val m = matrixWorld.clone().invert(); o.parent?.let { it.updateWorldMatrix(true, false); m.multiply(it.matrixWorld) }
        o.updateMatrix(); o.matrix.premultiply(m); o.matrix.decompose(o.position, o.quaternion, o.scale); add(o); o.updateWorldMatrix(false, true); return this
    }
    fun traverse(f: (Object3D) -> Unit) { f(this); var i = 0; while (i < children.size) { children[i].traverse(f); i++ } }
    fun updateMatrix() { matrix.compose(position, quaternion, scale) }
    open fun updateMatrixWorld(force: Boolean = false) {
        if (matrixAutoUpdate) updateMatrix()
        val p = parent; if (p == null) matrixWorld.copy(matrix) else matrixWorld.multiplyMatrices(p.matrixWorld, matrix)
        for (i in 0 until children.size) children[i].updateMatrixWorld(force)
    }
    fun updateWorldMatrix(prind: Boolean, femije: Boolean) {
        val p = parent; if (prind && p != null) p.updateWorldMatrix(true, false)
        if (matrixAutoUpdate) updateMatrix()
        if (p == null) matrixWorld.copy(matrix) else matrixWorld.multiplyMatrices(p.matrixWorld, matrix)
        if (femije) for (c in children) c.updateWorldMatrix(false, true)
    }
    fun getWorldPosition(v: Vector3): Vector3 { updateWorldMatrix(true, false); return v.setFromMatrixPosition(matrixWorld) }
    fun getWorldQuaternion(q: Quaternion): Quaternion { updateWorldMatrix(true, false); matrixWorld.decompose(_p, q, _s); return q }
    fun getWorldScale(v: Vector3): Vector3 { updateWorldMatrix(true, false); matrixWorld.decompose(_p, _q, v); return v }
    fun localToWorld(v: Vector3): Vector3 { updateWorldMatrix(true, false); return v.applyMatrix4(matrixWorld) }
    fun worldToLocal(v: Vector3): Vector3 { updateWorldMatrix(true, false); return v.applyMatrix4(_m.copy(matrixWorld).invert()) }
    fun rotateOnAxis(a: Vector3, t: Double): Object3D { quaternion.multiply(Quaternion().setFromAxisAngle(a, t)); return this }
    fun rotateX(t: Double) = rotateOnAxis(XA, t)
    fun rotateY(t: Double) = rotateOnAxis(YA, t)
    fun rotateZ(t: Double) = rotateOnAxis(ZA, t)
    fun lookAt(x: Double, y: Double, z: Double) = lookAt(Vector3(x, y, z))
    open fun lookAt(t: Vector3) { updateWorldMatrix(true, false); val m = Matrix4().lookAt(t, Vector3().setFromMatrixPosition(matrixWorld), YA); quaternion.setFromRotationMatrix(m); rrotPrind() }
    protected fun rrotPrind() { val p = parent ?: return; val m = Matrix4().extractRotation(p.matrixWorld); quaternion.premultiply(Quaternion().setFromRotationMatrix(m).invert()) }
    companion object {
        private val _p = Vector3(); private val _s = Vector3(); private val _q = Quaternion(); private val _m = Matrix4()
        val XA = Vector3(1.0, 0.0, 0.0); val YA = Vector3(0.0, 1.0, 0.0); val ZA = Vector3(0.0, 0.0, 1.0)
    }
}

class Group : Object3D()
class Bone : Object3D()

open class Mesh(@JvmField var geometry: Geometry, @JvmField var material: Material) : Object3D() {
    /** peshat e formave të fytyrës */
    @JvmField var morph: FloatArray? = null
    /** thirret pak para vizatimit në kamerën kryesore */
    @JvmField var paraVizatimit: ((Camera) -> Unit)? = null
}

class Sprite(m: Material) : Mesh(Forma.plan(1.0, 1.0), m)

class SkinnedMesh(g: Geometry, m: Material) : Mesh(g, m) { @JvmField var skeleton: Skeleton? = null; fun bind(s: Skeleton) { skeleton = s } }

class Skeleton(@JvmField val bones: Array<Object3D>, inv: Array<Matrix4>) {
    private val I = Array(inv.size) { i -> inv[i].e.copyOf() }
    /** tre rreshta (3x4) për çdo kockë, gati për kartelën grafike */
    @JvmField val data = FloatArray(bones.size * 12)
    @JvmField var tex = 0
    @JvmField var kuadri = -1L
    fun update() {
        var o = 0
        for (k in bones.indices) {
            val a = bones[k].matrixWorld.e; val b = I[k]
            for (r in 0..2) {
                val a0 = a[r]; val a1 = a[4 + r]; val a2 = a[8 + r]; val a3 = a[12 + r]
                data[o++] = (a0 * b[0] + a1 * b[1] + a2 * b[2]).toFloat(); data[o++] = (a0 * b[4] + a1 * b[5] + a2 * b[6]).toFloat()
                data[o++] = (a0 * b[8] + a1 * b[9] + a2 * b[10]).toFloat(); data[o++] = (a0 * b[12] + a1 * b[13] + a2 * b[14] + a3).toFloat()
            }
        }
    }
}

class Scene : Object3D() { @JvmField var environment: Tekstur? = null; @JvmField var environmentIntensity = 1.0; @JvmField var background = Color(0.0, 0.0, 0.0) }

open class Camera : Object3D() {
    @JvmField val projectionMatrix = Matrix4()
    @JvmField val matrixWorldInverse = Matrix4()
    @JvmField val up = Vector3(0.0, 1.0, 0.0)
    override fun updateMatrixWorld(force: Boolean) { super.updateMatrixWorld(force); matrixWorldInverse.copy(matrixWorld).invert() }
    override fun lookAt(t: Vector3) { updateWorldMatrix(true, false); quaternion.setFromRotationMatrix(Matrix4().lookAt(Vector3().setFromMatrixPosition(matrixWorld), t, up)); rrotPrind() }
}

class PerspectiveCamera(@JvmField var fov: Double = 50.0, @JvmField var aspect: Double = 1.0, @JvmField var near: Double = .1, @JvmField var far: Double = 2000.0) : Camera() {
    init { updateProjectionMatrix() }
    fun updateProjectionMatrix() { val t = near * tan(PI / 180 * .5 * fov); val h = 2 * t; val w = aspect * h; projectionMatrix.makePerspective(-.5 * w, .5 * w, t, t - h, near, far) }
}

open class Light(c: String, @JvmField var intensity: Double) : Object3D() { @JvmField val color = Color(c) }
class PointLight(c: String, i: Double, @JvmField var distance: Double, @JvmField var decay: Double) : Light(c, i)
class SpotLight(c: String, i: Double, @JvmField var distance: Double, @JvmField var angle: Double, @JvmField var penumbra: Double, @JvmField var decay: Double) : Light(c, i) {
    @JvmField val target = Object3D(); @JvmField var map: Tekstur? = null; @JvmField var mapSize = 1024
    @JvmField val shadowCam = PerspectiveCamera(50.0, 1.0, .12, 14.0); @JvmField var bias = 0.0; @JvmField var normalBias = 0.0
}

enum class Ane { PARA, PRAPA, DYJA }

/** Materiali: STD = fizik (ngjyrë, vrazhdësi, metal), BAZE = pa drita, SHADER = i shkruar vetë. */
class Material(@JvmField val lloj: Int = STD) {
    @JvmField val color = Color(); @JvmField var roughness = 1.0; @JvmField var metalness = 0.0
    @JvmField val emissive = Color(0.0, 0.0, 0.0); @JvmField var emissiveIntensity = 1.0; @JvmField var opacity = 1.0
    @JvmField var map: Tekstur? = null; @JvmField var normalMap: Tekstur? = null; @JvmField var roughnessMap: Tekstur? = null; @JvmField var emissiveMap: Tekstur? = null
    @JvmField var lightMap: Tekstur? = null; @JvmField var envMap: Tekstur? = null; @JvmField var envMapIntensity = 1.0
    @JvmField val normalScale = Vector2(1.0, 1.0)
    @JvmField var alphaTest = 0.0; @JvmField var transparent = false; @JvmField var depthWrite = true; @JvmField var depthTest = true; @JvmField var additive = false
    @JvmField var side = Ane.PARA; @JvmField var polygonOffset = 0.0; @JvmField var vertexColors = false
    /** kujtesë e lirë për skenat (p.sh. "lamp1", "cabl") */
    @JvmField var e: String? = null; @JvmField var eye = false
    /** veçoritë shtesë të shader-it (#define) dhe vlerat e tyre */
    @JvmField val def = sortedSetOf<String>()
    @JvmField var u: HashMap<String, Any?> = HashMap()
    @JvmField var vs: String? = null; @JvmField var fs: String? = null
    @JvmField var defN = -1; @JvmField var pr: Any? = null; @JvmField var prK = -1L
    fun has(d: String): Material { def.add(d); defN = -1; prK = -1; return this }
    fun clone(): Material { val m = Material(lloj); m.color.copy(color); m.roughness = roughness; m.metalness = metalness; m.emissive.copy(emissive); m.emissiveIntensity = emissiveIntensity; m.opacity = opacity; m.map = map; m.normalMap = normalMap; m.roughnessMap = roughnessMap; m.emissiveMap = emissiveMap
        m.lightMap = lightMap; m.envMap = envMap; m.envMapIntensity = envMapIntensity; m.normalScale.copy(normalScale); m.alphaTest = alphaTest; m.transparent = transparent; m.depthWrite = depthWrite; m.depthTest = depthTest; m.additive = additive; m.side = side; m.polygonOffset = polygonOffset
        m.vertexColors = vertexColors; m.e = e; m.eye = eye; m.def.addAll(def); m.u = u; m.vs = vs; m.fs = fs; return m }
    companion object { const val STD = 0; const val BAZE = 1; const val SHADER = 2; const val SPRITE = 3
        fun std(color: String = "#fff", roughness: Double = 1.0, metalness: Double = 0.0, env: Double = 1.0) = Material(STD).also { it.color.set(color); it.roughness = roughness; it.metalness = metalness; it.envMapIntensity = env }
        fun baze(color: String = "#fff") = Material(BAZE).also { it.color.set(color) }
    }
}

/** Pamja (piksela RGBA, pa u shumëzuar me tejdukshmërinë). */
class Foto(@JvmField val w: Int, @JvmField val h: Int, @JvmField val px: java.nio.ByteBuffer)

class Tekstur {
    @JvmField var image: Foto? = null; @JvmField var version = 0; @JvmField var srgb = false; @JvmField var an = 1; @JvmField var repeat = false; /** përsëritja vetëm anash, jo lart e poshtë */ @JvmField var vetemS = false; @JvmField var mip = true
    /** 1: rreshti i parë i fotos është poshtë (v=1 lart) */
    @JvmField var flipY = true
    @JvmField var id = 0; @JvmField var ngarkuar = 0; @JvmField var kub = false; @JvmField var w = 0; @JvmField var h = 0; @JvmField var bpx = 4
    /** zhvendosja dhe përsëritja e koordinatave */
    @JvmField val offset = Vector2(); @JvmField val rep = Vector2(1.0, 1.0); @JvmField var matr = false
    @JvmField var uses = 0; @JvmField var u: String? = null; @JvmField var err = false; @JvmField var ready: lugati.Premtim<Unit>? = null
    /** pas ngarkimit në kartelë, fotoja lirohet nga memoria */
    @JvmField var liro = false
    @JvmField var kubet: Array<java.nio.ByteBuffer>? = null; @JvmField var kubW = 0
}

/** Gjeometria: vargje numrash si te three.js (position, normal, uv, uv1, color, skinIndex, skinWeight). */
class Geometry {
    @JvmField var position = FloatArray(0); @JvmField var normal: FloatArray? = null; @JvmField var uv: FloatArray? = null; @JvmField var uv1: FloatArray? = null; @JvmField var color: FloatArray? = null
    @JvmField var skinIndex: ByteArray? = null; @JvmField var skinWeight: ByteArray? = null
    @JvmField var index = IntArray(0)
    /** format e fytyrës: zhvendosje për çdo kulm; null = s'ka ndryshim */
    @JvmField var morphs: Array<FloatArray?>? = null
    @JvmField var version = 1
    /** true: kulmet ndryshojnë shpesh (dera që gropohet) */
    @JvmField var dinamike = false
    @JvmField var qendra = Vector3(); @JvmField var rrezja = -1.0; @JvmField var gpu: Any? = null
    val n get() = position.size / 3
    fun sfera(): Double { if (rrezja < 0) { var x0 = 1e9; var y0 = 1e9; var z0 = 1e9; var x1 = -1e9; var y1 = -1e9; var z1 = -1e9; val p = position; var i = 0
        while (i < p.size) { x0 = min(x0, p[i].toDouble()); x1 = max(x1, p[i].toDouble()); y0 = min(y0, p[i + 1].toDouble()); y1 = max(y1, p[i + 1].toDouble()); z0 = min(z0, p[i + 2].toDouble()); z1 = max(z1, p[i + 2].toDouble()); i += 3 }
        qendra.set((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2); var r = 0.0; i = 0; while (i < p.size) { val dx = p[i] - qendra.x; val dy = p[i + 1] - qendra.y; val dz = p[i + 2] - qendra.z; r = max(r, dx * dx + dy * dy + dz * dz); i += 3 }; rrezja = sqrt(r) }; return rrezja }
    fun rillogarit(): Geometry { version++; rrezja = -1.0; return this }
    fun applyMatrix4(m: Matrix4): Geometry { val v = Vector3(); val p = position; for (i in 0 until n) { v.fromArray(p, i * 3).applyMatrix4(m); p[i * 3] = v.x.toFloat(); p[i * 3 + 1] = v.y.toFloat(); p[i * 3 + 2] = v.z.toFloat() }
        normal?.let { q -> val k = Matrix4().copy(m); k.setPosition(0.0, 0.0, 0.0); k.invert(); val e = k.e; for (i in 0 until n) { val x = q[i * 3].toDouble(); val y = q[i * 3 + 1].toDouble(); val z = q[i * 3 + 2].toDouble(); v.set(e[0] * x + e[1] * y + e[2] * z, e[4] * x + e[5] * y + e[6] * z, e[8] * x + e[9] * y + e[10] * z).normalize(); q[i * 3] = v.x.toFloat(); q[i * 3 + 1] = v.y.toFloat(); q[i * 3 + 2] = v.z.toFloat() } }
        return rillogarit() }
    fun translate(x: Double, y: Double, z: Double) = applyMatrix4(Matrix4().makeTranslation(x, y, z))
    fun rotateX(t: Double) = applyMatrix4(Matrix4().makeRotationX(t)); fun rotateY(t: Double) = applyMatrix4(Matrix4().makeRotationY(t)); fun rotateZ(t: Double) = applyMatrix4(Matrix4().makeRotationZ(t))
    fun scale(x: Double, y: Double, z: Double) = applyMatrix4(Matrix4().makeScale(x, y, z))
    fun computeVertexNormals(): Geometry {
        val q = FloatArray(position.size); val p = position; val a = Vector3(); val b = Vector3(); val c = Vector3(); val ab = Vector3(); val cb = Vector3()
        val m = if (index.isEmpty()) n else index.size; var i = 0
        while (i + 2 < m) { val x = if (index.isEmpty()) i else index[i]; val y = if (index.isEmpty()) i + 1 else index[i + 1]; val z = if (index.isEmpty()) i + 2 else index[i + 2]
            a.fromArray(p, x * 3); b.fromArray(p, y * 3); c.fromArray(p, z * 3); cb.subVectors(c, b); ab.subVectors(a, b); cb.cross(ab)
            for (k in intArrayOf(x, y, z)) { q[k * 3] += cb.x.toFloat(); q[k * 3 + 1] += cb.y.toFloat(); q[k * 3 + 2] += cb.z.toFloat() }; i += 3 }
        for (k in 0 until n) { val l = sqrt((q[k * 3] * q[k * 3] + q[k * 3 + 1] * q[k * 3 + 1] + q[k * 3 + 2] * q[k * 3 + 2]).toDouble()).let { if (it == 0.0) 1.0 else it }; for (j in 0..2) q[k * 3 + j] = (q[k * 3 + j] / l).toFloat() }
        normal = q; version++; return this
    }
}
