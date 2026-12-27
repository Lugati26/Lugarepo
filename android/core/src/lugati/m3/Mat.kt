// Matematika 3D: vektorë, kuaternionë, matrica, ngjyra. Emrat ndjekin three.js që skenat të lexohen njësoj.
package lugati.m3

import kotlin.math.*


fun cl(x: Double, a: Double, b: Double) = if (x < a) a else if (x > b) b else x
fun cl(x: Int, a: Int, b: Int) = if (x < a) a else if (x > b) b else x
fun hyp(x: Double, y: Double) = sqrt(x * x + y * y)
fun hyp(x: Double, y: Double, z: Double) = sqrt(x * x + y * y + z * z)
/** rastësia: gjithë loja merr nga ky burim, që provat të përsëriten njësoj */
object R { @JvmField var g = java.util.Random(); /** prova: rastësi e përsëritshme, e njëjta si në faqe */ @JvmField var lcg = 0L
    fun r(): Double = if (lcg != 0L) { lcg = lcg * 16807 % 2147483647; lcg / 2147483647.0 } else g.nextDouble() }
fun rnd(a: Double, b: Double) = a + R.r() * (b - a)

fun V(x: Double, y: Double, z: Double) = Vector3(x, y, z)
fun C(h: String) = Color(h)

class Vector2(@JvmField var x: Double = 0.0, @JvmField var y: Double = 0.0) {
    fun set(a: Double, b: Double): Vector2 { x = a; y = b; return this }
    fun copy(v: Vector2) = set(v.x, v.y)
    fun lerp(v: Vector2, k: Double) = set(x + (v.x - x) * k, y + (v.y - y) * k)
    fun length() = hyp(x, y)
}

class Vector3(@JvmField var x: Double = 0.0, @JvmField var y: Double = 0.0, @JvmField var z: Double = 0.0) {
    fun set(a: Double, b: Double, c: Double): Vector3 { x = a; y = b; z = c; return this }
    fun setScalar(s: Double) = set(s, s, s)
    fun setX(v: Double): Vector3 { x = v; return this }
    fun setY(v: Double): Vector3 { y = v; return this }
    fun setZ(v: Double): Vector3 { z = v; return this }
    fun copy(v: Vector3) = set(v.x, v.y, v.z)
    fun clone() = Vector3(x, y, z)
    fun add(v: Vector3) = set(x + v.x, y + v.y, z + v.z)
    fun sub(v: Vector3) = set(x - v.x, y - v.y, z - v.z)
    fun addVectors(a: Vector3, b: Vector3) = set(a.x + b.x, a.y + b.y, a.z + b.z)
    fun subVectors(a: Vector3, b: Vector3) = set(a.x - b.x, a.y - b.y, a.z - b.z)
    fun addScaledVector(v: Vector3, s: Double) = set(x + v.x * s, y + v.y * s, z + v.z * s)
    fun multiply(v: Vector3) = set(x * v.x, y * v.y, z * v.z)
    fun multiplyScalar(s: Double) = set(x * s, y * s, z * s)
    fun divideScalar(s: Double) = multiplyScalar(1 / s)
    fun negate() = set(-x, -y, -z)
    fun dot(v: Vector3) = x * v.x + y * v.y + z * v.z
    fun lengthSq() = x * x + y * y + z * z
    fun length() = sqrt(lengthSq())
    fun normalize(): Vector3 { val l = length(); return divideScalar(if (l == 0.0) 1.0 else l) }
    fun setLength(l: Double) = normalize().multiplyScalar(l)
    fun lerp(v: Vector3, k: Double) = set(x + (v.x - x) * k, y + (v.y - y) * k, z + (v.z - z) * k)
    fun lerpVectors(a: Vector3, b: Vector3, k: Double) = set(a.x + (b.x - a.x) * k, a.y + (b.y - a.y) * k, a.z + (b.z - a.z) * k)
    fun cross(v: Vector3) = crossVectors(this, v)
    fun crossVectors(a: Vector3, b: Vector3): Vector3 {
        val ax = a.x; val ay = a.y; val az = a.z; val bx = b.x; val by = b.y; val bz = b.z
        return set(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx)
    }
    fun distanceToSquared(v: Vector3): Double { val dx = x - v.x; val dy = y - v.y; val dz = z - v.z; return dx * dx + dy * dy + dz * dz }
    fun distanceTo(v: Vector3) = sqrt(distanceToSquared(v))
    fun angleTo(v: Vector3): Double {
        val d = sqrt(lengthSq() * v.lengthSq()); if (d == 0.0) return PI / 2
        return acos(cl(dot(v) / d, -1.0, 1.0))
    }
    fun reflect(n: Vector3): Vector3 { val d = 2 * dot(n); return set(x - n.x * d, y - n.y * d, z - n.z * d) }
    fun applyQuaternion(q: Quaternion): Vector3 {
        val vx = x; val vy = y; val vz = z; val qx = q.x; val qy = q.y; val qz = q.z; val qw = q.w
        val tx = 2 * (qy * vz - qz * vy); val ty = 2 * (qz * vx - qx * vz); val tz = 2 * (qx * vy - qy * vx)
        return set(vx + qw * tx + qy * tz - qz * ty, vy + qw * ty + qz * tx - qx * tz, vz + qw * tz + qx * ty - qy * tx)
    }
    fun applyAxisAngle(a: Vector3, t: Double) = applyQuaternion(Quaternion().setFromAxisAngle(a, t))
    fun applyMatrix4(m: Matrix4): Vector3 {
        val e = m.e; val a = x; val b = y; val c = z
        val w = 1 / (e[3] * a + e[7] * b + e[11] * c + e[15])
        return set((e[0] * a + e[4] * b + e[8] * c + e[12]) * w, (e[1] * a + e[5] * b + e[9] * c + e[13]) * w, (e[2] * a + e[6] * b + e[10] * c + e[14]) * w)
    }
    /** vetëm rrotullimi e shkalla, pa zhvendosje, pastaj njësuar */
    fun transformDirection(m: Matrix4): Vector3 {
        val e = m.e; val a = x; val b = y; val c = z
        return set(e[0] * a + e[4] * b + e[8] * c, e[1] * a + e[5] * b + e[9] * c, e[2] * a + e[6] * b + e[10] * c).normalize()
    }
    fun setFromMatrixPosition(m: Matrix4) = set(m.e[12], m.e[13], m.e[14])
    fun setFromMatrixColumn(m: Matrix4, i: Int) = set(m.e[i * 4], m.e[i * 4 + 1], m.e[i * 4 + 2])
    fun setFromMatrixScale(m: Matrix4) = set(hyp(m.e[0], m.e[1], m.e[2]), hyp(m.e[4], m.e[5], m.e[6]), hyp(m.e[8], m.e[9], m.e[10]))
    fun fromArray(a: FloatArray, o: Int = 0) = set(a[o].toDouble(), a[o + 1].toDouble(), a[o + 2].toDouble())
    fun fromArray(a: DoubleArray, o: Int = 0) = set(a[o], a[o + 1], a[o + 2])
    fun project(c: Camera) = applyMatrix4(c.matrixWorldInverse).applyMatrix4(c.projectionMatrix)
    override fun toString() = "(%.4f, %.4f, %.4f)".format(x, y, z)
}

class Vector4(@JvmField var x: Double = 0.0, @JvmField var y: Double = 0.0, @JvmField var z: Double = 0.0, @JvmField var w: Double = 0.0) {
    fun set(a: Double, b: Double, c: Double, d: Double): Vector4 { x = a; y = b; z = c; w = d; return this }
    fun copy(v: Vector4) = set(v.x, v.y, v.z, v.w)
}

class Quaternion(@JvmField var x: Double = 0.0, @JvmField var y: Double = 0.0, @JvmField var z: Double = 0.0, @JvmField var w: Double = 1.0) {
    fun set(a: Double, b: Double, c: Double, d: Double): Quaternion { x = a; y = b; z = c; w = d; return this }
    fun copy(q: Quaternion) = set(q.x, q.y, q.z, q.w)
    fun clone() = Quaternion(x, y, z, w)
    fun identity() = set(0.0, 0.0, 0.0, 1.0)
    fun invert() = set(-x, -y, -z, w)
    fun conjugate() = invert()
    fun dot(q: Quaternion) = x * q.x + y * q.y + z * q.z + w * q.w
    fun length() = sqrt(x * x + y * y + z * z + w * w)
    fun normalize(): Quaternion { val l = length(); return if (l == 0.0) identity() else set(x / l, y / l, z / l, w / l) }
    fun angleTo(q: Quaternion) = 2 * acos(abs(cl(dot(q), -1.0, 1.0)))
    fun setFromAxisAngle(a: Vector3, t: Double): Quaternion { val s = sin(t / 2); return set(a.x * s, a.y * s, a.z * s, cos(t / 2)) }
    fun multiply(q: Quaternion) = multiplyQuaternions(this, q)
    fun premultiply(q: Quaternion) = multiplyQuaternions(q, this)
    fun multiplyQuaternions(a: Quaternion, b: Quaternion): Quaternion {
        val ax = a.x; val ay = a.y; val az = a.z; val aw = a.w; val bx = b.x; val by = b.y; val bz = b.z; val bw = b.w
        return set(ax * bw + aw * bx + ay * bz - az * by, ay * bw + aw * by + az * bx - ax * bz, az * bw + aw * bz + ax * by - ay * bx, aw * bw - ax * bx - ay * by - az * bz)
    }
    fun setFromUnitVectors(f: Vector3, t: Vector3): Quaternion {
        var r = f.dot(t) + 1
        if (r < 1e-16) { r = 0.0; if (abs(f.x) > abs(f.z)) set(-f.y, f.x, 0.0, r) else set(0.0, -f.z, f.y, r) }
        else set(f.y * t.z - f.z * t.y, f.z * t.x - f.x * t.z, f.x * t.y - f.y * t.x, r)
        return normalize()
    }
    fun slerp(q: Quaternion, t: Double): Quaternion {
        if (t == 0.0) return this; if (t == 1.0) return copy(q)
        val ax = x; val ay = y; val az = z; val aw = w; var bx = q.x; var by = q.y; var bz = q.z; var bw = q.w
        var c = aw * bw + ax * bx + ay * by + az * bz
        if (c < 0) { bw = -bw; bx = -bx; by = -by; bz = -bz; c = -c }
        if (c >= 1.0) return set(ax, ay, az, aw)
        val s2 = 1 - c * c
        if (s2 <= 2.220446049250313e-16) { val s = 1 - t; return set(s * ax + t * bx, s * ay + t * by, s * az + t * bz, s * aw + t * bw).normalize() }
        val s = sqrt(s2); val h = atan2(s, c); val ra = sin((1 - t) * h) / s; val rb = sin(t * h) / s
        return set(ax * ra + bx * rb, ay * ra + by * rb, az * ra + bz * rb, aw * ra + bw * rb)
    }
    fun slerpQuaternions(a: Quaternion, b: Quaternion, t: Double) = copy(a).slerp(b, t)
    fun setFromEuler(x: Double, y: Double, z: Double, yxz: Boolean = false): Quaternion {
        val c1 = cos(x / 2); val c2 = cos(y / 2); val c3 = cos(z / 2); val s1 = sin(x / 2); val s2 = sin(y / 2); val s3 = sin(z / 2)
        return if (yxz) set(s1 * c2 * c3 + c1 * s2 * s3, c1 * s2 * c3 - s1 * c2 * s3, c1 * c2 * s3 - s1 * s2 * c3, c1 * c2 * c3 + s1 * s2 * s3)
        else set(s1 * c2 * c3 + c1 * s2 * s3, c1 * s2 * c3 - s1 * c2 * s3, c1 * c2 * s3 + s1 * s2 * c3, c1 * c2 * c3 - s1 * s2 * s3)
    }
    fun setFromRotationMatrix(m: Matrix4): Quaternion {
        val e = m.e; val m11 = e[0]; val m12 = e[4]; val m13 = e[8]; val m21 = e[1]; val m22 = e[5]; val m23 = e[9]; val m31 = e[2]; val m32 = e[6]; val m33 = e[10]
        val tr = m11 + m22 + m33
        return if (tr > 0) { val s = .5 / sqrt(tr + 1); set((m32 - m23) * s, (m13 - m31) * s, (m21 - m12) * s, .25 / s) }
        else if (m11 > m22 && m11 > m33) { val s = 2 * sqrt(1 + m11 - m22 - m33); set(.25 * s, (m12 + m21) / s, (m13 + m31) / s, (m32 - m23) / s) }
        else if (m22 > m33) { val s = 2 * sqrt(1 + m22 - m11 - m33); set((m12 + m21) / s, .25 * s, (m23 + m32) / s, (m13 - m31) / s) }
        else { val s = 2 * sqrt(1 + m33 - m11 - m22); set((m13 + m31) / s, (m23 + m32) / s, .25 * s, (m21 - m12) / s) }
    }
    override fun toString() = "(%.4f, %.4f, %.4f, %.4f)".format(x, y, z, w)
}

/** Këndet e Euler-it, të lidhura me kuaternionin e një objekti: ndryshimi i njërit sheh tjetrin. */
class Euler(private val q: Quaternion) {
    private var ax = 0.0; private var ay = 0.0; private var az = 0.0
    private var qx = 0.0; private var qy = 0.0; private var qz = 0.0; private var qw = 1.0
    var yxz = false
    private fun lexo() {
        if (q.x == qx && q.y == qy && q.z == qz && q.w == qw) return
        val x = q.x; val y = q.y; val z = q.z; val w = q.w; val x2 = x + x; val y2 = y + y; val z2 = z + z; val m11 = 1 - (y * y2 + z * z2); val m12 = x * y2 - w * z2; val m13 = x * z2 + w * y2; val m21 = x * y2 + w * z2; val m22 = 1 - (x * x2 + z * z2); val m23 = y * z2 - w * x2; val m31 = x * z2 - w * y2; val m32 = y * z2 + w * x2; val m33 = 1 - (x * x2 + y * y2)
        if (yxz) {
            ax = asin(-cl(m23, -1.0, 1.0))
            if (abs(m23) < .9999999) { ay = atan2(m13, m33); az = atan2(m21, m22) } else { ay = atan2(-m31, m11); az = 0.0 }
        } else {
            ay = asin(cl(m13, -1.0, 1.0))
            if (abs(m13) < .9999999) { ax = atan2(-m23, m33); az = atan2(-m12, m11) } else { ax = atan2(m32, m22); az = 0.0 }
        }
        mbaj()
    }
    private fun mbaj() { qx = q.x; qy = q.y; qz = q.z; qw = q.w }
    private fun shkruaj() { q.setFromEuler(ax, ay, az, yxz); mbaj() }
    var x: Double get() { lexo(); return ax } set(v) { lexo(); ax = v; shkruaj() }
    var y: Double get() { lexo(); return ay } set(v) { lexo(); ay = v; shkruaj() }
    var z: Double get() { lexo(); return az } set(v) { lexo(); az = v; shkruaj() }
    fun set(a: Double, b: Double, c: Double): Euler { ax = a; ay = b; az = c; shkruaj(); return this }
    fun copy(o: Euler) = set(o.x, o.y, o.z)
}

class Matrix4 {
    @JvmField val e = doubleArrayOf(1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0)
    fun set(a: Double, b: Double, c: Double, d: Double, f: Double, g: Double, h: Double, i: Double, j: Double, k: Double, l: Double, m: Double, n: Double, o: Double, p: Double, q: Double): Matrix4 {
        e[0] = a; e[4] = b; e[8] = c; e[12] = d; e[1] = f; e[5] = g; e[9] = h; e[13] = i; e[2] = j; e[6] = k; e[10] = l; e[14] = m; e[3] = n; e[7] = o; e[11] = p; e[15] = q; return this
    }
    fun identity() = set(1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0)
    fun copy(m: Matrix4): Matrix4 { System.arraycopy(m.e, 0, e, 0, 16); return this }
    fun clone() = Matrix4().copy(this)
    fun multiply(m: Matrix4) = multiplyMatrices(this, m)
    fun premultiply(m: Matrix4) = multiplyMatrices(m, this)
    fun multiplyMatrices(A: Matrix4, B: Matrix4): Matrix4 {
        val a = A.e; val b = B.e
        val a11 = a[0]; val a12 = a[4]; val a13 = a[8]; val a14 = a[12]; val a21 = a[1]; val a22 = a[5]; val a23 = a[9]; val a24 = a[13]
        val a31 = a[2]; val a32 = a[6]; val a33 = a[10]; val a34 = a[14]; val a41 = a[3]; val a42 = a[7]; val a43 = a[11]; val a44 = a[15]
        val b11 = b[0]; val b12 = b[4]; val b13 = b[8]; val b14 = b[12]; val b21 = b[1]; val b22 = b[5]; val b23 = b[9]; val b24 = b[13]
        val b31 = b[2]; val b32 = b[6]; val b33 = b[10]; val b34 = b[14]; val b41 = b[3]; val b42 = b[7]; val b43 = b[11]; val b44 = b[15]
        e[0] = a11 * b11 + a12 * b21 + a13 * b31 + a14 * b41; e[4] = a11 * b12 + a12 * b22 + a13 * b32 + a14 * b42; e[8] = a11 * b13 + a12 * b23 + a13 * b33 + a14 * b43; e[12] = a11 * b14 + a12 * b24 + a13 * b34 + a14 * b44
        e[1] = a21 * b11 + a22 * b21 + a23 * b31 + a24 * b41; e[5] = a21 * b12 + a22 * b22 + a23 * b32 + a24 * b42; e[9] = a21 * b13 + a22 * b23 + a23 * b33 + a24 * b43; e[13] = a21 * b14 + a22 * b24 + a23 * b34 + a24 * b44
        e[2] = a31 * b11 + a32 * b21 + a33 * b31 + a34 * b41; e[6] = a31 * b12 + a32 * b22 + a33 * b32 + a34 * b42; e[10] = a31 * b13 + a32 * b23 + a33 * b33 + a34 * b43; e[14] = a31 * b14 + a32 * b24 + a33 * b34 + a34 * b44
        e[3] = a41 * b11 + a42 * b21 + a43 * b31 + a44 * b41; e[7] = a41 * b12 + a42 * b22 + a43 * b32 + a44 * b42; e[11] = a41 * b13 + a42 * b23 + a43 * b33 + a44 * b43; e[15] = a41 * b14 + a42 * b24 + a43 * b34 + a44 * b44
        return this
    }
    fun compose(p: Vector3, q: Quaternion, s: Vector3): Matrix4 {
        val x = q.x; val y = q.y; val z = q.z; val w = q.w; val x2 = x + x; val y2 = y + y; val z2 = z + z
        val xx = x * x2; val xy = x * y2; val xz = x * z2; val yy = y * y2; val yz = y * z2; val zz = z * z2; val wx = w * x2; val wy = w * y2; val wz = w * z2
        val sx = s.x; val sy = s.y; val sz = s.z
        e[0] = (1 - (yy + zz)) * sx; e[1] = (xy + wz) * sx; e[2] = (xz - wy) * sx; e[3] = 0.0
        e[4] = (xy - wz) * sy; e[5] = (1 - (xx + zz)) * sy; e[6] = (yz + wx) * sy; e[7] = 0.0
        e[8] = (xz + wy) * sz; e[9] = (yz - wx) * sz; e[10] = (1 - (xx + yy)) * sz; e[11] = 0.0
        e[12] = p.x; e[13] = p.y; e[14] = p.z; e[15] = 1.0; return this
    }
    fun decompose(p: Vector3, q: Quaternion, s: Vector3): Matrix4 {
        var sx = hyp(e[0], e[1], e[2]); val sy = hyp(e[4], e[5], e[6]); val sz = hyp(e[8], e[9], e[10])
        if (determinant() < 0) sx = -sx
        p.set(e[12], e[13], e[14]); val m = Matrix4().copy(this); val f = m.e; val a = 1 / sx; val b = 1 / sy; val c = 1 / sz
        f[0] *= a; f[1] *= a; f[2] *= a; f[4] *= b; f[5] *= b; f[6] *= b; f[8] *= c; f[9] *= c; f[10] *= c
        q.setFromRotationMatrix(m); s.set(sx, sy, sz); return this
    }
    fun determinant(): Double {
        val n11 = e[0]; val n12 = e[4]; val n13 = e[8]; val n14 = e[12]; val n21 = e[1]; val n22 = e[5]; val n23 = e[9]; val n24 = e[13]
        val n31 = e[2]; val n32 = e[6]; val n33 = e[10]; val n34 = e[14]; val n41 = e[3]; val n42 = e[7]; val n43 = e[11]; val n44 = e[15]
        return n41 * (n14 * n23 * n32 - n13 * n24 * n32 - n14 * n22 * n33 + n12 * n24 * n33 + n13 * n22 * n34 - n12 * n23 * n34) +
            n42 * (n11 * n23 * n34 - n11 * n24 * n33 + n14 * n21 * n33 - n13 * n21 * n34 + n13 * n24 * n31 - n14 * n23 * n31) +
            n43 * (n11 * n24 * n32 - n11 * n22 * n34 - n14 * n21 * n32 + n12 * n21 * n34 + n14 * n22 * n31 - n12 * n24 * n31) +
            n44 * (-n13 * n22 * n31 - n11 * n23 * n32 + n11 * n22 * n33 + n13 * n21 * n32 - n12 * n21 * n33 + n12 * n23 * n31)
    }
    fun invert(): Matrix4 {
        val n11 = e[0]; val n21 = e[1]; val n31 = e[2]; val n41 = e[3]; val n12 = e[4]; val n22 = e[5]; val n32 = e[6]; val n42 = e[7]
        val n13 = e[8]; val n23 = e[9]; val n33 = e[10]; val n43 = e[11]; val n14 = e[12]; val n24 = e[13]; val n34 = e[14]; val n44 = e[15]
        val t11 = n23 * n34 * n42 - n24 * n33 * n42 + n24 * n32 * n43 - n22 * n34 * n43 - n23 * n32 * n44 + n22 * n33 * n44
        val t12 = n14 * n33 * n42 - n13 * n34 * n42 - n14 * n32 * n43 + n12 * n34 * n43 + n13 * n32 * n44 - n12 * n33 * n44
        val t13 = n13 * n24 * n42 - n14 * n23 * n42 + n14 * n22 * n43 - n12 * n24 * n43 - n13 * n22 * n44 + n12 * n23 * n44
        val t14 = n14 * n23 * n32 - n13 * n24 * n32 - n14 * n22 * n33 + n12 * n24 * n33 + n13 * n22 * n34 - n12 * n23 * n34
        val det = n11 * t11 + n21 * t12 + n31 * t13 + n41 * t14
        if (det == 0.0) { e.fill(0.0); return this }
        val d = 1 / det
        e[0] = t11 * d
        e[1] = (n24 * n33 * n41 - n23 * n34 * n41 - n24 * n31 * n43 + n21 * n34 * n43 + n23 * n31 * n44 - n21 * n33 * n44) * d
        e[2] = (n22 * n34 * n41 - n24 * n32 * n41 + n24 * n31 * n42 - n21 * n34 * n42 - n22 * n31 * n44 + n21 * n32 * n44) * d
        e[3] = (n23 * n32 * n41 - n22 * n33 * n41 - n23 * n31 * n42 + n21 * n33 * n42 + n22 * n31 * n43 - n21 * n32 * n43) * d
        e[4] = t12 * d
        e[5] = (n13 * n34 * n41 - n14 * n33 * n41 + n14 * n31 * n43 - n11 * n34 * n43 - n13 * n31 * n44 + n11 * n33 * n44) * d
        e[6] = (n14 * n32 * n41 - n12 * n34 * n41 - n14 * n31 * n42 + n11 * n34 * n42 + n12 * n31 * n44 - n11 * n32 * n44) * d
        e[7] = (n12 * n33 * n41 - n13 * n32 * n41 + n13 * n31 * n42 - n11 * n33 * n42 - n12 * n31 * n43 + n11 * n32 * n43) * d
        e[8] = t13 * d
        e[9] = (n14 * n23 * n41 - n13 * n24 * n41 - n14 * n21 * n43 + n11 * n24 * n43 + n13 * n21 * n44 - n11 * n23 * n44) * d
        e[10] = (n12 * n24 * n41 - n14 * n22 * n41 + n14 * n21 * n42 - n11 * n24 * n42 - n12 * n21 * n44 + n11 * n22 * n44) * d
        e[11] = (n13 * n22 * n41 - n12 * n23 * n41 - n13 * n21 * n42 + n11 * n23 * n42 + n12 * n21 * n43 - n11 * n22 * n43) * d
        e[12] = t14 * d
        e[13] = (n13 * n24 * n31 - n14 * n23 * n31 + n14 * n21 * n33 - n11 * n24 * n33 - n13 * n21 * n34 + n11 * n23 * n34) * d
        e[14] = (n14 * n22 * n31 - n12 * n24 * n31 - n14 * n21 * n32 + n11 * n24 * n32 + n12 * n21 * n34 - n11 * n22 * n34) * d
        e[15] = (n12 * n23 * n31 - n13 * n22 * n31 + n13 * n21 * n32 - n11 * n23 * n32 - n12 * n21 * n33 + n11 * n22 * n33) * d
        return this
    }
    fun makeBasis(x: Vector3, y: Vector3, z: Vector3) = set(x.x, y.x, z.x, 0.0, x.y, y.y, z.y, 0.0, x.z, y.z, z.z, 0.0, 0.0, 0.0, 0.0, 1.0)
    fun makeRotationFromQuaternion(q: Quaternion) = compose(ZERO, q, UN)
    fun makeRotationX(t: Double): Matrix4 { val c = cos(t); val s = sin(t); return set(1.0, 0.0, 0.0, 0.0, 0.0, c, -s, 0.0, 0.0, s, c, 0.0, 0.0, 0.0, 0.0, 1.0) }
    fun makeRotationY(t: Double): Matrix4 { val c = cos(t); val s = sin(t); return set(c, 0.0, s, 0.0, 0.0, 1.0, 0.0, 0.0, -s, 0.0, c, 0.0, 0.0, 0.0, 0.0, 1.0) }
    fun makeRotationZ(t: Double): Matrix4 { val c = cos(t); val s = sin(t); return set(c, -s, 0.0, 0.0, s, c, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0) }
    fun makeTranslation(x: Double, y: Double, z: Double) = set(1.0, 0.0, 0.0, x, 0.0, 1.0, 0.0, y, 0.0, 0.0, 1.0, z, 0.0, 0.0, 0.0, 1.0)
    fun makeScale(x: Double, y: Double, z: Double) = set(x, 0.0, 0.0, 0.0, 0.0, y, 0.0, 0.0, 0.0, 0.0, z, 0.0, 0.0, 0.0, 0.0, 1.0)
    fun setPosition(x: Double, y: Double, z: Double): Matrix4 { e[12] = x; e[13] = y; e[14] = z; return this }
    fun setPosition(v: Vector3) = setPosition(v.x, v.y, v.z)
    fun extractRotation(m: Matrix4): Matrix4 {
        val f = m.e; val a = 1 / hyp(f[0], f[1], f[2]); val b = 1 / hyp(f[4], f[5], f[6]); val c = 1 / hyp(f[8], f[9], f[10])
        return set(f[0] * a, f[4] * b, f[8] * c, 0.0, f[1] * a, f[5] * b, f[9] * c, 0.0, f[2] * a, f[6] * b, f[10] * c, 0.0, 0.0, 0.0, 0.0, 1.0)
    }
    fun lookAt(eye: Vector3, target: Vector3, up: Vector3): Matrix4 {
        val z = Vector3().subVectors(eye, target); if (z.lengthSq() == 0.0) z.z = 1.0; z.normalize()
        val x = Vector3().crossVectors(up, z); if (x.lengthSq() == 0.0) { if (abs(up.z) == 1.0) z.x += .0001 else z.z += .0001; z.normalize(); x.crossVectors(up, z) }
        x.normalize(); val y = Vector3().crossVectors(z, x)
        e[0] = x.x; e[4] = y.x; e[8] = z.x; e[1] = x.y; e[5] = y.y; e[9] = z.y; e[2] = x.z; e[6] = y.z; e[10] = z.z; return this
    }
    fun makePerspective(l: Double, r: Double, t: Double, b: Double, n: Double, f: Double) =
        set(2 * n / (r - l), 0.0, (r + l) / (r - l), 0.0, 0.0, 2 * n / (t - b), (t + b) / (t - b), 0.0, 0.0, 0.0, -(f + n) / (f - n), -2 * f * n / (f - n), 0.0, 0.0, -1.0, 0.0)
    fun ne(a: FloatArray, o: Int = 0) { for (i in 0 until 16) a[o + i] = e[i].toFloat() }
    companion object { private val ZERO = Vector3(); private val UN = Vector3(1.0, 1.0, 1.0) }
}

/** Ngjyra në hapësirë lineare; teksti "#rrggbb" lexohet si sRGB. */
class Color(@JvmField var r: Double = 1.0, @JvmField var g: Double = 1.0, @JvmField var b: Double = 1.0) {
    constructor(h: String) : this() { set(h) }
    fun set(a: Double, c: Double, d: Double): Color { r = a; g = c; b = d; return this }
    fun setRGB(a: Double, c: Double, d: Double) = set(a, c, d)
    fun setScalar(s: Double) = set(s, s, s)
    fun set(h: String): Color {
        val s = h.substring(1); val v = if (s.length == 3) s.map { "$it$it" }.joinToString("") else s
        val n = v.toInt(16); return set(lin((n shr 16 and 255) / 255.0), lin((n shr 8 and 255) / 255.0), lin((n and 255) / 255.0))
    }
    fun copy(c: Color) = set(c.r, c.g, c.b)
    fun clone() = Color(r, g, b)
    fun multiplyScalar(s: Double) = set(r * s, g * s, b * s)
    fun multiply(c: Color) = set(r * c.r, g * c.g, b * c.b)
    fun add(c: Color) = set(r + c.r, g + c.g, b + c.b)
    fun lerp(c: Color, k: Double) = set(r + (c.r - r) * k, g + (c.g - g) * k, b + (c.b - b) * k)
    companion object { fun lin(c: Double) = if (c < .04045) c * .0773993808 else (c * .9478672986 + .0521327014).pow(2.4) }
}
