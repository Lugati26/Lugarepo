// Vizatuesi: skena -> OpenGL ES 3.0. Hije nga elektriku, pasqyrë, HDR me zbutje skajesh, pastaj kamera me trup.
package lugati.gl

import lugati.m3.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.*

class Prog(val gl: Gl, val id: Int) { private val L = HashMap<String, Int>(); @JvmField var kalimi = -1L; fun l(n: String): Int = L[n] ?: gl.getUniformLocation(id, n).also { L[n] = it }
    fun f(n: String, v: Double) { val q = l(n); if (q >= 0) gl.uniform1f(q, v.toFloat()) }
    fun i(n: String, v: Int) { val q = l(n); if (q >= 0) gl.uniform1i(q, v) }
    fun v2(n: String, a: Double, b: Double) { val q = l(n); if (q >= 0) gl.uniform2f(q, a.toFloat(), b.toFloat()) }
    fun v3(n: String, v: Vector3) { val q = l(n); if (q >= 0) gl.uniform3f(q, v.x.toFloat(), v.y.toFloat(), v.z.toFloat()) }
    fun c3(n: String, c: Color) { val q = l(n); if (q >= 0) gl.uniform3f(q, c.r.toFloat(), c.g.toFloat(), c.b.toFloat()) }
    fun v4(n: String, v: Vector4) { val q = l(n); if (q >= 0) gl.uniform4f(q, v.x.toFloat(), v.y.toFloat(), v.z.toFloat(), v.w.toFloat()) }
    fun m4(n: String, m: FloatArray) { val q = l(n); if (q >= 0) gl.uniformMatrix4fv(q, m) }
}

/** Tabelë ku vizatohet: ngjyrë (HDR ose jo), thellësi, zbutje skajesh. */
class Cel(val gl: Gl, val w: Int, val h: Int, samples: Int, val thellesi: Boolean, val fmt: Int, val lloj: Int) {
    val tex = Tekstur().also { it.w = w; it.h = h }
    private var fbo = 0; private var ms = 0; private var rbC = 0; private var rbD = 0; val n = samples
    init {
        tex.id = gl.genTexture(); gl.bindTexture(K.TEXTURE_2D, tex.id); gl.texImage2D(K.TEXTURE_2D, 0, fmt, w, h, if (fmt == K.R11G11B10F) K.RGB else K.RGBA, lloj, null)
        for ((a, b) in listOf(K.MIN_FILTER to K.LINEAR, K.MAG_FILTER to K.LINEAR, K.WRAP_S to K.CLAMP, K.WRAP_T to K.CLAMP)) gl.texParameteri(K.TEXTURE_2D, a, b)
        fbo = gl.genFramebuffer(); gl.bindFramebuffer(K.FRAMEBUFFER, fbo); gl.framebufferTexture2D(K.FRAMEBUFFER, K.COLOR0, K.TEXTURE_2D, tex.id, 0)
        if (n > 0) { ms = gl.genFramebuffer(); gl.bindFramebuffer(K.FRAMEBUFFER, ms); rbC = gl.genRenderbuffer(); gl.bindRenderbuffer(rbC); gl.renderbufferStorageMultisample(n, fmt, w, h); gl.framebufferRenderbuffer(K.FRAMEBUFFER, K.COLOR0, rbC) }
        if (thellesi) { rbD = gl.genRenderbuffer(); gl.bindRenderbuffer(rbD); gl.renderbufferStorageMultisample(n, K.DEPTH24, w, h); gl.framebufferRenderbuffer(K.FRAMEBUFFER, K.DEPTH_ATT, rbD) }
    }
    val ok: Boolean get() { gl.bindFramebuffer(K.FRAMEBUFFER, if (n > 0) ms else fbo); return gl.checkFramebufferStatus(K.FRAMEBUFFER) == K.COMPLETE }
    fun lidh() { gl.bindFramebuffer(K.FRAMEBUFFER, if (n > 0) ms else fbo); gl.viewport(0, 0, w, h) }
    fun mbyll() {
        if (thellesi) gl.invalidateFramebuffer(K.FRAMEBUFFER, intArrayOf(K.DEPTH_ATT))
        if (n > 0) { gl.bindFramebuffer(K.READ_FB, ms); gl.bindFramebuffer(K.DRAW_FB, fbo); gl.blitFramebuffer(w, h, K.COLOR_BIT); gl.invalidateFramebuffer(K.READ_FB, intArrayOf(K.COLOR0)) }
    }
    fun liro() { gl.deleteTexture(tex.id); gl.deleteFramebuffer(fbo); if (ms != 0) gl.deleteFramebuffer(ms); if (rbC != 0) gl.deleteRenderbuffer(rbC); if (rbD != 0) gl.deleteRenderbuffer(rbD) }
}

private class GG { var vao = 0; var vbo = 0; var ibo = 0; var n = 0; var ty = 0; var ver = 0; var mo = 0; var moMap: IntArray? = null; var nv = 0 }

class Vizatues(val gl: Gl, val low: Boolean) {
    private val progs = HashMap<String, Prog>()
    private val gjeo = ArrayList<GG>()
    var aniso = 1; private set
    val hdr: Int; private val hdrLloj: Int; val samplesMax: Int
    /** numërimi i kuadrove dhe i kalimeve, që vlerat e përbashkëta të dërgohen një herë */
    @JvmField var kuadri = 0L; private var kalimi = 0L
    @JvmField var vizatime = 0; @JvmField var trekendsha = 0
    private val f16 = FloatArray(16); private val fVP = FloatArray(16); private val fV = FloatArray(16); private val fSM = FloatArray(16); private val mVP = Matrix4(); private val sm = Matrix4()
    private val bosh = Tekstur(); private val kubBosh = Tekstur(); private val hijeBosh: Int
    private var hFbo = 0; private var hTex = 0; private var hSize = 0; private var vaoBosh = 0
    private val opake = ArrayList<Vz>(); private val tejd = ArrayList<Vz>(); private val dritat = ArrayList<PointLight>(); private var spot: SpotLight? = null
    private class Vz(val o: Mesh) { @JvmField var z = 0.0 }

    init {
        gl.pixelStorei(K.UNPACK_ALIGNMENT, 1); gl.pixelStorei(K.PACK_ALIGNMENT, 1)
        val ext = gl.getString(K.EXTENSIONS); if (ext.contains("texture_filter_anisotropic")) aniso = gl.getInteger(K.MAX_ANISO).coerceIn(1, 16)
        samplesMax = gl.getInteger(K.MAX_SAMPLES)
        // HDR: 16 bit nëse kartela e lejon, përndryshe 11-11-10, në fund 8 bit
        var f = K.RGBA16F; var t = K.HALF_FLOAT
        if (!provoje(f, t)) { f = K.R11G11B10F; t = K.HALF_FLOAT; if (!provoje(f, t)) { f = K.RGBA8; t = K.UBYTE } }
        hdr = f; hdrLloj = t
        bosh.image = Foto(1, 1, bb(4).put(byteArrayOf(-1, -1, -1, -1)).also { it.position(0) }); bosh.mip = false
        kubBosh.kub = true; kubBosh.kubW = 1; kubBosh.kubet = Array(6) { bb(4) }
        hijeBosh = gl.genTexture(); gl.bindTexture(K.TEXTURE_2D, hijeBosh); hijeTex(1); vaoBosh = gl.genVertexArray()
    }
    private fun provoje(f: Int, t: Int): Boolean { val c = Cel(gl, 4, 4, 0, false, f, t); val ok = c.ok; c.liro(); while (gl.getError() != 0) { /* pastro */ }; return ok }
    private fun bb(n: Int): ByteBuffer = ByteBuffer.allocateDirect(n).order(ByteOrder.nativeOrder())
    private fun hijeTex(s: Int) { gl.texImage2D(K.TEXTURE_2D, 0, K.DEPTH24, s, s, K.DEPTH_COMPONENT, K.UINT, null)
        for ((a, b) in listOf(K.MIN_FILTER to K.LINEAR, K.MAG_FILTER to K.LINEAR, K.WRAP_S to K.CLAMP, K.WRAP_T to K.CLAMP, K.COMPARE_MODE to K.COMPARE_REF, K.COMPARE_FUNC to K.LEQUAL)) gl.texParameteri(K.TEXTURE_2D, a, b) }

    fun cel(w: Int, h: Int, samples: Int, thellesi: Boolean): Cel { var n = min(samples, samplesMax); while (true) { val c = Cel(gl, w, h, n, thellesi, hdr, hdrLloj); if (n == 0 || c.ok) return c; c.liro(); n /= 2; if (n == 1) n = 0 } }
    fun cel8(w: Int, h: Int, thellesi: Boolean): Cel = Cel(gl, w, h, 0, thellesi, K.RGBA8, K.UBYTE)

    // ---------- teksturat
    fun ngarko(t: Tekstur) {
        if (t.kub) { val k = t.kubet ?: return; if (t.id == 0) t.id = gl.genTexture(); gl.bindTexture(K.TEXTURE_CUBE_MAP, t.id); val niv = k.size / 6
            for (l in 0 until niv) for (f in 0..5) { val b = k[l * 6 + f]; b.position(0); gl.texImage2D(K.CUBE_X + f, l, K.RGB9_E5, t.kubW shr l, t.kubW shr l, K.RGB, K.UINT_5999, b) }
            for ((a, b) in listOf(K.MIN_FILTER to (if (niv > 1) K.LINEAR_MIPMAP_LINEAR else K.LINEAR), K.MAG_FILTER to K.LINEAR, K.WRAP_S to K.CLAMP, K.WRAP_T to K.CLAMP, K.WRAP_R to K.CLAMP, K.MAX_LEVEL to niv - 1)) gl.texParameteri(K.TEXTURE_CUBE_MAP, a, b)
            t.kubet = null; t.ngarkuar = t.version; return }
        val i = t.image ?: return
        if (t.id == 0) t.id = gl.genTexture(); gl.bindTexture(K.TEXTURE_2D, t.id); i.px.position(0)
        if (t.w == i.w && t.h == i.h) gl.texSubImage2D(K.TEXTURE_2D, 0, 0, 0, i.w, i.h, K.RGBA, K.UBYTE, i.px)
        else { gl.texImage2D(K.TEXTURE_2D, 0, if (t.srgb) K.SRGB8_A8 else K.RGBA8, i.w, i.h, K.RGBA, K.UBYTE, i.px); t.w = i.w; t.h = i.h
            for ((a, b) in listOf(K.MIN_FILTER to (if (t.mip) K.LINEAR_MIPMAP_LINEAR else K.LINEAR), K.MAG_FILTER to K.LINEAR, K.WRAP_S to (if (t.repeat) K.REPEAT else K.CLAMP), K.WRAP_T to (if (t.repeat && !t.vetemS) K.REPEAT else K.CLAMP))) gl.texParameteri(K.TEXTURE_2D, a, b)
            if (t.mip && aniso > 1 && t.an > 1) gl.texParameterf(K.TEXTURE_2D, K.ANISO, min(aniso, t.an).toFloat()) }
        if (t.mip) gl.generateMipmap(K.TEXTURE_2D)
        t.ngarkuar = t.version; if (t.liro) t.image = null
    }
    fun ngarkuar(t: Tekstur) = t.id != 0 && t.ngarkuar == t.version
    fun hiq(t: Tekstur) { if (t.id != 0) { gl.deleteTexture(t.id); t.id = 0; t.w = 0; t.h = 0; t.ngarkuar = -1 } }
    private fun lidh(nj: Int, t: Tekstur?, kub: Boolean = false) {
        var x = t ?: if (kub) kubBosh else bosh
        gl.activeTexture(K.TEXTURE0 + nj)
        if (x.ngarkuar != x.version || x.id == 0) { if (x.image != null || x.kubet != null || x === kubBosh) ngarko(x) }
        if (x.id == 0) { x = if (kub) kubBosh else bosh; if (x.id == 0) { x.version = 1; ngarko(x) } }
        gl.bindTexture(if (kub) K.TEXTURE_CUBE_MAP else K.TEXTURE_2D, x.id)
    }

    // ---------- gjeometria
    private fun gg(g: Geometry): GG {
        var q = g.gpu as GG?
        if (q == null) { q = GG(); q.vao = gl.genVertexArray(); q.vbo = gl.genBuffer(); q.ibo = gl.genBuffer(); g.gpu = q; gjeo.add(q) }
        if (q.ver != g.version) { mbush(g, q); q.ver = g.version }
        return q
    }
    private var tmp = bb(1 shl 20)
    private fun mbush(g: Geometry, q: GG) {
        val n = g.n; val no = g.normal; val uv = g.uv; val u1 = g.uv1; val co = g.color; val si = g.skinIndex; val sw = g.skinWeight
        val st = 12 + 8 + 8 + (if (u1 != null) 8 else 0) + (if (co != null) 12 else 0) + (if (si != null) 8 else 0); val bytes = n * st
        if (tmp.capacity() < bytes) tmp = bb(bytes + bytes / 4); val b = tmp; b.clear(); val p = g.position
        for (i in 0 until n) {
            b.putFloat(p[i * 3]).putFloat(p[i * 3 + 1]).putFloat(p[i * 3 + 2])
            if (no != null) { b.putShort(sn(no[i * 3])).putShort(sn(no[i * 3 + 1])).putShort(sn(no[i * 3 + 2])).putShort(0) } else b.putLong(0L)
            if (uv != null) b.putFloat(uv[i * 2]).putFloat(uv[i * 2 + 1]) else b.putLong(0L)
            if (u1 != null) b.putFloat(u1[i * 2]).putFloat(u1[i * 2 + 1])
            if (co != null) b.putFloat(co[i * 3]).putFloat(co[i * 3 + 1]).putFloat(co[i * 3 + 2])
            if (si != null) { b.put(si, i * 4, 4); b.put(sw!!, i * 4, 4) }
        }
        b.flip(); gl.bindVertexArray(q.vao); gl.bindBuffer(K.ARRAY_BUFFER, q.vbo); gl.bufferData(K.ARRAY_BUFFER, bytes, b, if (g.dinamike) K.DYNAMIC_DRAW else K.STATIC_DRAW)
        var o = 0; gl.enableVertexAttribArray(0); gl.vertexAttribPointer(0, 3, K.FLOAT, false, st, o); o += 12; gl.enableVertexAttribArray(1); gl.vertexAttribPointer(1, 3, K.SHORT, true, st, o); o += 8; gl.enableVertexAttribArray(2); gl.vertexAttribPointer(2, 2, K.FLOAT, false, st, o); o += 8
        if (u1 != null) { gl.enableVertexAttribArray(3); gl.vertexAttribPointer(3, 2, K.FLOAT, false, st, o); o += 8 }
        if (co != null) { gl.enableVertexAttribArray(4); gl.vertexAttribPointer(4, 3, K.FLOAT, false, st, o); o += 12 }
        if (si != null) { gl.enableVertexAttribArray(5); gl.vertexAttribIPointer(5, 4, K.UBYTE, st, o); o += 4; gl.enableVertexAttribArray(6); gl.vertexAttribPointer(6, 4, K.UBYTE, true, st, o); o += 4 }
        if (q.ver == 0 || !g.dinamike) { // indekset
            val ix = g.index.let { if (it.isEmpty()) IntArray(n) { k -> k } else it }; q.n = ix.size; b.clear(); val v16 = n <= 65535; val ib = ix.size * (if (v16) 2 else 4); if (tmp.capacity() < ib) tmp = bb(ib + ib / 4); val c = tmp; c.clear()
            if (v16) for (k in ix) c.putShort(k.toShort()) else for (k in ix) c.putInt(k); c.flip(); q.ty = if (v16) K.USHORT else K.UINT; gl.bindBuffer(K.ELEMENT_ARRAY, q.ibo); gl.bufferData(K.ELEMENT_ARRAY, ib, c, K.STATIC_DRAW) }
        g.morphs?.let { m -> // format e fytyrës: një teksturë me zhvendosjet e çdo kulmi
            val me = m.indices.filter { m[it] != null }; q.moMap = IntArray(m.size) { me.indexOf(it) }; q.nv = n; if (me.isNotEmpty()) { val h = (me.size * n + 1023) / 1024; val nb = 1024 * h * 16; if (tmp.capacity() < nb) tmp = bb(nb); val c = tmp; c.clear(); val fb: FloatBuffer = c.asFloatBuffer()
                for (k in me) { val d = m[k]!!; for (i in 0 until n) { fb.put(d[i * 3]).put(d[i * 3 + 1]).put(d[i * 3 + 2]).put(0f) } }; while (fb.position() < 1024 * h * 4) fb.put(0f)
                if (q.mo == 0) q.mo = gl.genTexture(); gl.activeTexture(K.TEXTURE0); gl.bindTexture(K.TEXTURE_2D, q.mo); c.position(0); gl.texImage2D(K.TEXTURE_2D, 0, K.RGBA16F, 1024, h, K.RGBA, K.FLOAT, c); dataTex() } }
        gl.bindVertexArray(0)
    }
    private fun sn(f: Float): Short = (f * 32767f).let { if (it > 32767f) 32767 else if (it < -32767f) -32767 else it.toInt() }.toShort()
    private fun dataTex() { for ((a, b) in listOf(K.MIN_FILTER to K.NEAREST, K.MAG_FILTER to K.NEAREST, K.WRAP_S to K.CLAMP, K.WRAP_T to K.CLAMP)) gl.texParameteri(K.TEXTURE_2D, a, b) }
    fun hiq(g: Geometry) { val q = g.gpu as GG? ?: return; gl.deleteVertexArray(q.vao); gl.deleteBuffer(q.vbo); gl.deleteBuffer(q.ibo); if (q.mo != 0) gl.deleteTexture(q.mo); gjeo.remove(q); g.gpu = null }
    fun hiq(s: Skeleton) { if (s.tex != 0) { gl.deleteTexture(s.tex); s.tex = 0; s.kuadri = -1 } }
    private val kb = bb(256 * 48)
    private fun kockat(s: Skeleton) {
        gl.activeTexture(K.TEXTURE0 + 9)
        if (s.kuadri == kuadri && s.tex != 0) { gl.bindTexture(K.TEXTURE_2D, s.tex); return }
        s.update(); s.kuadri = kuadri; val w = s.bones.size * 3; kb.clear(); kb.asFloatBuffer().put(s.data); kb.position(0)
        if (s.tex == 0) { s.tex = gl.genTexture(); gl.bindTexture(K.TEXTURE_2D, s.tex); gl.texImage2D(K.TEXTURE_2D, 0, K.RGBA32F, w, 1, K.RGBA, K.FLOAT, kb); dataTex() } else { gl.bindTexture(K.TEXTURE_2D, s.tex); gl.texSubImage2D(K.TEXTURE_2D, 0, 0, 0, w, 1, K.RGBA, K.FLOAT, kb) }
    }

    // ---------- programet
    private fun prog(celes: String, vs: String, fs: String, def: Collection<String>): Prog = progs.getOrPut(celes) { val d = "#version 300 es\n" + def.joinToString("") { "#define $it\n" }; Prog(gl, gl.program(d + vs, d + fs, Shader.ATTR)) }
    // çdo bashkësi veçorish ka numrin e vet; programi i fundit mbahet te vetë materiali
    private val defNr = HashMap<String, Int>(); private val progK = HashMap<Long, Prog>()
    private fun programi(m: Material, o: Mesh, mo: Boolean, sh: Boolean, env: Boolean): Prog {
        var f = m.lloj; if (m.map != null) f = f or 4; if (m.map?.matr == true) f = f or 8; if (m.normalMap != null) f = f or 16; if (m.roughnessMap != null) f = f or 32; if (m.emissiveMap != null) f = f or 64; if (m.lightMap != null) f = f or 128; if (env) f = f or 256; if (m.alphaTest > 0) f = f or 512; if (m.transparent) f = f or 1024
        if (m.vertexColors) f = f or 2048; f = f or (m.side.ordinal shl 12); if (o is SkinnedMesh) f = f or (1 shl 14); if (mo) f = f or (1 shl 15); if (sh) f = f or (1 shl 16)
        if (m.defN < 0) m.defN = defNr.getOrPut(if (m.lloj == Material.SHADER) m.vs + m.fs else m.def.joinToString("+")) { defNr.size }
        val k = f.toLong() or (m.defN.toLong() shl 20); if (m.prK == k) return m.pr as Prog
        val p = progK.getOrPut(k) { prog("K$k", if (m.lloj == Material.SHADER) m.vs!! else Shader.VS, when (m.lloj) { Material.STD -> Shader.STD; Material.SHADER -> m.fs!!; else -> Shader.BAZE }, defs(m, o, mo, sh, env)) }
        m.prK = k; m.pr = p; return p }
    private fun defs(m: Material, o: Mesh, mo: Boolean, sh: Boolean, env: Boolean): List<String> { val d = ArrayList(m.def); if (m.map != null) d.add("MAP"); if (m.map?.matr == true) d.add("UVM"); if (m.normalMap != null) d.add("NOR"); if (m.roughnessMap != null) d.add("ORM"); if (m.emissiveMap != null) d.add("EMM"); if (m.lightMap != null) d.add("LMAP"); if (env) d.add("ENV")
        if (m.alphaTest > 0) d.add("ATEST"); if (m.transparent) d.add("TRANSP"); if (m.vertexColors) d.add("VCOL"); if (m.side == Ane.DYJA) d.add("DYJA"); if (m.side == Ane.PRAPA) d.add("FLIPN"); if (o is SkinnedMesh) d.add("SKIN"); if (mo) d.add("MORPH"); if (sh) d.add("SHAD"); if (m.lloj == Material.SPRITE) d.add("SPRITE"); return d }

    /** përpilon që tash programet e një objekti (pamja dhe hija), që kuadri i parë me të të mos ngecë; kthen true kur u desh punë */
    fun programet(s: Scene, o: Mesh): Boolean { val m = o.material; val n = progs.size; val q = o.geometry.gpu as GG?; programi(m, o, o.morph != null && q != null && q.mo != 0, o.receiveShadow, m.lloj == Material.STD && (m.envMap ?: s.environment) != null)
        if (o.castShadow) { val d = ArrayList<String>(); if (o is SkinnedMesh) d.add("SKIN"); if (m.alphaTest > 0 && m.map != null) d.add("ATEST"); prog("H" + d.joinToString(""), Shader.VS, Shader.HIJE, d) }; return progs.size > n }
    private fun gjendja(m: Material) {
        if (m.side == Ane.DYJA) gl.disable(K.CULL_FACE) else { gl.enable(K.CULL_FACE); gl.cullFace(if (m.side == Ane.PRAPA) K.FRONT else K.BACK) }
        if (m.depthTest) gl.enable(K.DEPTH_TEST) else gl.disable(K.DEPTH_TEST); gl.depthMask(m.depthWrite)
        if (m.additive) { gl.enable(K.BLEND); gl.blendFuncSeparate(K.SRC_ALPHA, K.ONE, K.SRC_ALPHA, K.ONE) } else if (m.transparent) { gl.enable(K.BLEND); gl.blendFuncSeparate(K.SRC_ALPHA, K.ONE_MINUS_SRC_ALPHA, K.ONE, K.ONE_MINUS_SRC_ALPHA) } else gl.disable(K.BLEND)
        if (m.polygonOffset != 0.0) { gl.enable(K.POLYGON_OFFSET); gl.polygonOffset(m.polygonOffset.toFloat(), 0f) } else gl.disable(K.POLYGON_OFFSET)
    }
    private fun vizatoG(q: GG) { gl.bindVertexArray(q.vao); gl.drawElements(K.TRIANGLES, q.n, q.ty, 0); vizatime++; trekendsha += q.n / 3 }

    // ---------- kalimi i thellësisë nga elektriku
    private val moI = FloatArray(32)
    private fun morf(p: Prog, o: Mesh, q: GG) { val w = o.morph; val mp = q.moMap; var k = 0; if (w != null && mp != null) for (i in w.indices) { val x = w[i]; if (mp[i] < 0 || abs(x) < .002f) continue; if (k < 16) { moI[k * 2] = mp[i].toFloat(); moI[k * 2 + 1] = x; k++ } }
        p.i("uMoN", k); p.i("uMoV", q.nv); if (k > 0) gl.uniform2fv(p.l("uMoI[0]"), k, moI); gl.activeTexture(K.TEXTURE0 + 10); gl.bindTexture(K.TEXTURE_2D, q.mo) }
    private fun lidhje(p: Prog) { if (p.kalimi >= 0) return; for ((n, i) in NJESI) p.i(n, i) }

    private fun hijet(s: Scene, c: Camera, l: SpotLight) {
        if (hSize != l.mapSize) { if (hTex != 0) gl.deleteTexture(hTex); if (hFbo == 0) hFbo = gl.genFramebuffer(); hTex = gl.genTexture(); gl.activeTexture(K.TEXTURE0 + 8); gl.bindTexture(K.TEXTURE_2D, hTex); hijeTex(l.mapSize); hSize = l.mapSize; gl.bindFramebuffer(K.FRAMEBUFFER, hFbo); gl.framebufferTexture2D(K.FRAMEBUFFER, K.DEPTH_ATT, K.TEXTURE_2D, hTex, 0); gl.drawBuffer(K.NONE) }
        val sc = l.shadowCam; val a = Vector3().setFromMatrixPosition(l.matrixWorld); val b = Vector3().setFromMatrixPosition(l.target.matrixWorld)
        sc.position.copy(a); val f = 2 * l.angle * 180 / PI; if (sc.fov != f || sc.far != l.distance) { sc.fov = f; sc.far = l.distance; sc.aspect = 1.0; sc.updateProjectionMatrix() }; sc.lookAt(b); sc.updateMatrixWorld(); mVP.multiplyMatrices(sc.projectionMatrix, sc.matrixWorldInverse); mVP.ne(fVP)
        sm.set(.5, .0, .0, .5, .0, .5, .0, .5, .0, .0, .5, .5, .0, .0, .0, 1.0).multiply(mVP); sm.ne(fSM)
        gl.bindFramebuffer(K.FRAMEBUFFER, hFbo); gl.viewport(0, 0, hSize, hSize); gl.depthMask(true); gl.clear(K.DEPTH_BIT); gl.disable(K.BLEND); gl.enable(K.DEPTH_TEST); gl.disable(K.POLYGON_OFFSET); kalimi++
        val ks = 1 or 4; frust(mVP)
        fun shko(o: Object3D) { if (!o.visible) return
            if (o is Mesh && o.castShadow && (o.layers and ks) != 0 && (!o.frustumCulled || brenda(o))) { val m = o.material; val q = gg(o.geometry); val at = m.alphaTest > 0 && m.map != null; val d = ArrayList<String>(); if (o is SkinnedMesh) d.add("SKIN"); if (at) d.add("ATEST")
                val p = prog("H" + d.joinToString(""), Shader.VS, Shader.HIJE, d); gl.useProgram(p.id); lidhje(p); if (p.kalimi != kalimi) { p.kalimi = kalimi; p.m4("uVP", fVP) }
                if (o is SkinnedMesh) kockat(o.skeleton!!) else { o.matrixWorld.ne(f16); p.m4("uM", f16) }; if (at) { p.f("uAT", m.alphaTest); lidh(0, m.map) }
                if (m.side == Ane.DYJA) gl.disable(K.CULL_FACE) else { gl.enable(K.CULL_FACE); gl.cullFace(if (m.side == Ane.PARA) K.FRONT else K.BACK) }; vizatoG(q) }
            for (i in 0 until o.children.size) shko(o.children[i]) }
        shko(s); gl.cullFace(K.BACK)
    }
    // gjashtë rrafshet e kamerës
    private val rr = DoubleArray(24)
    private fun frust(m: Matrix4) { val e = m.e; for (i in 0..5) { val k = i / 2; val s = if (i % 2 == 0) 1 else -1; val a = e[3] + s * e[k]; val b = e[7] + s * e[4 + k]; val c = e[11] + s * e[8 + k]; val d = e[15] + s * e[12 + k]; val l = hyp(a, b, c); rr[i * 4] = a / l; rr[i * 4 + 1] = b / l; rr[i * 4 + 2] = c / l; rr[i * 4 + 3] = d / l } }
    private val vq = Vector3()
    private fun brenda(o: Mesh): Boolean { val r0 = o.geometry.sfera(); val e = o.matrixWorld.e; vq.copy(o.geometry.qendra).applyMatrix4(o.matrixWorld); val r = r0 * sqrt(max(max(e[0] * e[0] + e[1] * e[1] + e[2] * e[2], e[4] * e[4] + e[5] * e[5] + e[6] * e[6]), e[8] * e[8] + e[9] * e[9] + e[10] * e[10])); for (i in 0..5) if (rr[i * 4] * vq.x + rr[i * 4 + 1] * vq.y + rr[i * 4 + 2] * vq.z + rr[i * 4 + 3] < -r) return false; return true }

    // ---------- pasqyra e liftit
    class Pasqyre(val w: Int, val h: Int, val samples: Int) { @JvmField val cam = Camera(); @JvmField var cel: Cel? = null; @JvmField val tm = Matrix4(); @JvmField var gati = false }
    private fun pasqyro(s: Scene, c: Camera, o: Mesh, q: Pasqyre) {
        q.gati = false; val rp = Vector3().setFromMatrixPosition(o.matrixWorld); val cp = Vector3().setFromMatrixPosition(c.matrixWorld); val rm = Matrix4().extractRotation(o.matrixWorld); val nn = Vector3(.0, .0, 1.0).applyMatrix4(rm)
        val v = Vector3().subVectors(rp, cp); if (v.dot(nn) > 0) return; v.reflect(nn).negate().add(rp); rm.extractRotation(c.matrixWorld); val la = Vector3(.0, .0, -1.0).applyMatrix4(rm).add(cp); val t = Vector3().subVectors(rp, la).reflect(nn).negate().add(rp)
        val k = q.cam; k.layers = 1 or 2; k.position.copy(v); k.up.set(.0, 1.0, .0).applyMatrix4(rm).reflect(nn); k.lookAt(t); k.updateMatrixWorld(); k.projectionMatrix.copy(c.projectionMatrix)
        q.tm.set(.5, .0, .0, .5, .0, .5, .0, .5, .0, .0, .5, .5, .0, .0, .0, 1.0).multiply(k.projectionMatrix).multiply(k.matrixWorldInverse).multiply(o.matrixWorld)
        // rrafshi i xhamit si kufi i afërt
        val nv = nn.clone().transformDirection(k.matrixWorldInverse); val pv = rp.clone().applyMatrix4(k.matrixWorldInverse); var cx = nv.x; var cy = nv.y; var cz = nv.z; var cw = -pv.dot(nv); val e = k.projectionMatrix.e
        val qx = (sign(cx) + e[8]) / e[0]; val qy = (sign(cy) + e[9]) / e[5]; val qw = (1 + e[10]) / e[14]; val f = 2 / (cx * qx + cy * qy - cz + cw * qw); cx *= f; cy *= f; cz *= f; cw *= f; e[2] = cx; e[6] = cy; e[10] = cz + 1 - .002; e[14] = cw
        val cel = q.cel ?: cel(q.w, q.h, q.samples, true).also { q.cel = it }; val pam = o.visible; o.visible = false; cel.lidh(); kalim(s, k, null, null); cel.mbyll(); o.visible = pam; q.gati = true
    }

    /** Vizaton skenën në [cel] (null = ekrani). */
    fun vizato(s: Scene, c: Camera, cel: Cel?, w: Int, h: Int, pasq: Mesh? = null, pq: Pasqyre? = null) {
        kuadri++; vizatime = 0; trekendsha = 0; s.updateMatrixWorld(); if (c.parent == null) c.updateMatrixWorld()
        dritat.clear(); spot = null; fun shko(o: Object3D) { if (!o.visible) return; if (o is PointLight) { if (o.intensity > 0) dritat.add(o) } else if (o is SpotLight) spot = o; for (i in 0 until o.children.size) shko(o.children[i]) }; shko(s)
        spot?.let { it.target.updateWorldMatrix(true, false); if (it.intensity > 0) { if (it.castShadow) hijet(s, c, it) } }
        mVP.multiplyMatrices(c.projectionMatrix, c.matrixWorldInverse); frust(mVP)
        if (pasq != null && pq != null && dukshem(pasq) && brenda(pasq)) pasqyro(s, c, pasq, pq)
        if (cel != null) cel.lidh() else { gl.bindFramebuffer(K.FRAMEBUFFER, 0); gl.viewport(0, 0, w, h) }
        kalim(s, c, pasq, pq); cel?.mbyll()
    }
    private fun dukshem(o: Object3D): Boolean { var x: Object3D? = o; while (x != null) { if (!x.visible) return false; x = x.parent }; return true }

    private val vv = Vector3(); private val v3 = Vector3(); private val fp = FloatArray(12); private val fc = FloatArray(12); private val fd = FloatArray(8)
    private fun kalim(s: Scene, c: Camera, pasq: Mesh?, pq: Pasqyre?) {
        kalimi++; gl.depthMask(true); gl.clearColor(s.background.r.toFloat(), s.background.g.toFloat(), s.background.b.toFloat(), 1f); gl.clear(K.COLOR_BIT or K.DEPTH_BIT)
        mVP.multiplyMatrices(c.projectionMatrix, c.matrixWorldInverse); mVP.ne(fVP); c.matrixWorldInverse.ne(fV); frust(mVP); val e = mVP.e; opake.clear(); tejd.clear()
        fun shko(o: Object3D) { if (!o.visible) return
            if (o is Mesh && (o.layers and c.layers) != 0 && (!o.frustumCulled || o is Sprite || brenda(o))) { val z = Vz(o); val m = o.matrixWorld.e; z.z = (e[2] * m[12] + e[6] * m[13] + e[10] * m[14] + e[14]) / (e[3] * m[12] + e[7] * m[13] + e[11] * m[14] + e[15]); if (o.material.transparent) tejd.add(z) else opake.add(z) }
            for (i in 0 until o.children.size) shko(o.children[i]) }
        shko(s)
        opake.sortWith { a, b -> if (a.o.renderOrder != b.o.renderOrder) a.o.renderOrder - b.o.renderOrder else a.z.compareTo(b.z) }
        tejd.sortWith { a, b -> if (a.o.renderOrder != b.o.renderOrder) a.o.renderOrder - b.o.renderOrder else b.z.compareTo(a.z) }
        for (z in opake) nje(s, c, z.o, pasq, pq); for (z in tejd) nje(s, c, z.o, pasq, pq)
        gl.depthMask(true); gl.disable(K.BLEND)
    }
    private fun nje(s: Scene, c: Camera, o: Mesh, pasq: Mesh?, pq: Pasqyre?) {
        val m = o.material; val q = gg(o.geometry); gjendja(m)
        if (o === pasq) { val p = prog("PASQ", Shader.VSP, Shader.PASQ, emptyList()); gl.useProgram(p.id); p.m4("uVP", fVP); o.matrixWorld.ne(f16); p.m4("uM", f16); pq!!.tm.ne(f16); p.m4("uTM", f16); p.i("tD", 0); lidh(0, if (pq.gati) pq.cel!!.tex else null); vizatoG(q); return }
        val mo = o.morph != null && q.mo != 0; val sh = o.receiveShadow && spot?.castShadow == true && spot!!.intensity > 0; val ev = if (m.lloj == Material.STD) (m.envMap ?: s.environment) else null
        val p = programi(m, o, mo, sh, ev != null)
        gl.useProgram(p.id); lidhje(p)
        if (p.kalimi != kalimi) { p.kalimi = kalimi; perbashket(p, c) }
        if (o is SkinnedMesh) kockat(o.skeleton!!) else { o.matrixWorld.ne(f16); p.m4("uM", f16) }
        if (mo) morf(p, o, q)
        p.c3("uCol", m.color); p.f("uOp", m.opacity); if (m.alphaTest > 0) p.f("uAT", m.alphaTest)
        if (m.map != null) { lidh(0, m.map); if (m.map!!.matr) { val t = m.map!!; gl.uniform4f(p.l("uUM"), t.offset.x.toFloat(), t.offset.y.toFloat(), t.rep.x.toFloat(), t.rep.y.toFloat()) } }
        if (m.lloj == Material.SPRITE) { c.projectionMatrix.ne(f16); p.m4("uPj", f16); val w = o.matrixWorld.e; p.v2("uSpS", hyp(w[0], w[1], w[2]), hyp(w[4], w[5], w[6])) }
        if (m.lloj == Material.STD) {
            p.f("uRo", m.roughness); p.f("uMe", m.metalness); gl.uniform3f(p.l("uEm"), (m.emissive.r * m.emissiveIntensity).toFloat(), (m.emissive.g * m.emissiveIntensity).toFloat(), (m.emissive.b * m.emissiveIntensity).toFloat())
            if (m.normalMap != null) { lidh(1, m.normalMap); p.v2("uNS", m.normalScale.x, m.normalScale.y) }; if (m.roughnessMap != null) lidh(2, m.roughnessMap); if (m.emissiveMap != null) lidh(3, m.emissiveMap); if (m.lightMap != null) lidh(4, m.lightMap)
            if (ev != null) { lidh(5, ev, true); p.f("uEI", if (m.envMap == null) s.environmentIntensity else m.envMapIntensity) }
        }
        if (m.u.isNotEmpty()) for ((k, v) in m.u) when (v) {
            is Vector4 -> p.v4(k, v); is Color -> p.c3(k, v); is Vector3 -> p.v3(k, v); is Num -> p.f(k, v.v); is Vector2 -> p.v2(k, v.x, v.y)
            is Tekstur -> { val nj = NJESI[k]; if (nj == null) p.i(k, 11); lidh(nj ?: 11, v) }
            is Array<*> -> { val l = p.l("$k[0]"); if (l >= 0) { for (i in 0..2) { val x = v[i]; if (x is Color) { fp[i * 3] = x.r.toFloat(); fp[i * 3 + 1] = x.g.toFloat(); fp[i * 3 + 2] = x.b.toFloat() } else { x as Vector3; fp[i * 3] = x.x.toFloat(); fp[i * 3 + 1] = x.y.toFloat(); fp[i * 3 + 2] = x.z.toFloat() } }; gl.uniform3fv(l, 3, fp) } }
        }
        vizatoG(q)
    }
    /** kamera dhe dritat: një herë për program në çdo kalim */
    private fun perbashket(p: Prog, c: Camera) {
        p.m4("uVP", fVP); p.m4("uV", fV); val vm = c.matrixWorldInverse
        val n = min(4, dritat.size); p.i("uPn", n); for (i in 0 until n) { val d = dritat[i]; vv.setFromMatrixPosition(d.matrixWorld).applyMatrix4(vm); fp[i * 3] = vv.x.toFloat(); fp[i * 3 + 1] = vv.y.toFloat(); fp[i * 3 + 2] = vv.z.toFloat(); fc[i * 3] = (d.color.r * d.intensity).toFloat(); fc[i * 3 + 1] = (d.color.g * d.intensity).toFloat(); fc[i * 3 + 2] = (d.color.b * d.intensity).toFloat(); fd[i * 2] = d.distance.toFloat(); fd[i * 2 + 1] = d.decay.toFloat() }
        if (n > 0) { p.l("uPp[0]").let { if (it >= 0) gl.uniform3fv(it, n, fp) }; p.l("uPc[0]").let { if (it >= 0) gl.uniform3fv(it, n, fc) }; p.l("uPd[0]").let { if (it >= 0) gl.uniform2fv(it, n, fd) } }
        val t = spot; if (t != null && t.intensity > 0) { vv.setFromMatrixPosition(t.matrixWorld); v3.setFromMatrixPosition(t.target.matrixWorld); v3.subVectors(vv, v3).transformDirection(vm); vv.applyMatrix4(vm); p.v3("uSp", vv); p.v3("uSd", v3); gl.uniform3f(p.l("uSc"), (t.color.r * t.intensity).toFloat(), (t.color.g * t.intensity).toFloat(), (t.color.b * t.intensity).toFloat())
            gl.uniform4f(p.l("uSk"), t.distance.toFloat(), t.decay.toFloat(), cos(t.angle).toFloat(), cos(t.angle * (1 - t.penumbra)).toFloat()); p.m4("uSM", fSM); p.f("uNB", t.normalBias); p.v2("uSB", t.bias, hSize.toDouble()); lidh(7, t.map); gl.activeTexture(K.TEXTURE0 + 8); gl.bindTexture(K.TEXTURE_2D, if (hTex != 0) hTex else hijeBosh) }
        else { gl.uniform4f(p.l("uSk"), 0f, 0f, 0f, 0f); gl.activeTexture(K.TEXTURE0 + 8); gl.bindTexture(K.TEXTURE_2D, hijeBosh) }
    }

    // ---------- kalimet mbi krejt ekranin
    fun ekran(emri: String, fs: String, cel: Cel?, w: Int, h: Int, f: (Prog) -> Unit) {
        val p = prog(emri, Shader.VSQ, fs, emptyList()); if (cel != null) cel.lidh() else { gl.bindFramebuffer(K.FRAMEBUFFER, 0); gl.viewport(0, 0, w, h) }
        gl.useProgram(p.id); gl.disable(K.DEPTH_TEST); gl.disable(K.CULL_FACE); gl.disable(K.BLEND); gl.depthMask(false); f(p); gl.bindVertexArray(vaoBosh); gl.drawArrays(K.TRIANGLES, 0, 3); gl.depthMask(true)
    }
    fun tek(p: Prog, n: String, nj: Int, t: Tekstur) { p.i(n, nj); gl.activeTexture(K.TEXTURE0 + nj); gl.bindTexture(K.TEXTURE_2D, t.id) }
    /** përgatit programin e një objekti para se të duket, që pamja të mos ngecë */
    fun gati(s: Scene, o: Object3D) { o.traverse { x -> if (x is Mesh) { val m = x.material; for (t in listOf(m.map, m.normalMap, m.roughnessMap, m.emissiveMap, m.lightMap)) if (t != null && !ngarkuar(t) && t.image != null) ngarko(t); gg(x.geometry) } } }

    companion object { val NJESI = mapOf("uMap" to 0, "uNor" to 1, "uOrm" to 2, "uEmM" to 3, "uLM" to 4, "uEnv" to 5, "uPr" to 6, "uSMap" to 7, "uSh" to 8, "uKo" to 9, "uMo" to 10, "iA" to 11, "iB" to 12, "iN" to 13) }
}
/** numër që ndryshon, i lidhur me një uniform */
class Num(@JvmField var v: Double = 0.0)
