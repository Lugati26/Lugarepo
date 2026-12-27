// OpenGL ES në kompjuter, pa ekran: ANGLE (SwiftShader) ose Mesa.
package lugati.prova

import lugati.gl.Gl
import org.lwjgl.egl.*
import org.lwjgl.opengles.*
import org.lwjgl.opengles.GLES30.*
import org.lwjgl.system.MemoryStack
import org.lwjgl.system.MemoryUtil.*
import java.nio.*

class GlDesk : Gl {
    /** sa skeda, buferë e shader-ë janë gjallë: prova kërkon rrjedhje memorie */
    @JvmField var tex = 0; @JvmField var buf = 0; @JvmField var vao = 0; @JvmField var fbo = 0; @JvmField var prog = 0
    override fun activeTexture(n: Int) = glActiveTexture(n); override fun bindTexture(t: Int, id: Int) = glBindTexture(t, id); override fun texParameteri(t: Int, p: Int, v: Int) = glTexParameteri(t, p, v); override fun texParameterf(t: Int, p: Int, v: Float) = glTexParameterf(t, p, v)
    private fun a(b: Buffer?): Long = when (b) { null -> NULL; is ByteBuffer -> memAddress(b); is FloatBuffer -> memAddress(b); is IntBuffer -> memAddress(b); is ShortBuffer -> memAddress(b); else -> throw Error("buferi") }
    override fun texImage2D(t: Int, l: Int, i: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer?) = nglTexImage2D(t, l, i, w, h, 0, f, ty, a(b)); override fun texSubImage2D(t: Int, l: Int, x: Int, y: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer) = nglTexSubImage2D(t, l, x, y, w, h, f, ty, a(b))
    override fun generateMipmap(t: Int) = glGenerateMipmap(t); override fun genTexture(): Int { tex++; return glGenTextures() }; override fun deleteTexture(id: Int) { tex--; glDeleteTextures(id) }; override fun pixelStorei(p: Int, v: Int) = glPixelStorei(p, v)
    private var nrK = 0
    override fun program(vs: String, fs: String, attr: Array<String>): Int {
        System.getProperty("karteles")?.let { d -> val n = "%03d".format(++nrK); java.io.File(d, "$n.vert").writeText(vs); java.io.File(d, "$n.frag").writeText(fs) }
        fun sh(t: Int, s: String): Int { val x = glCreateShader(t); glShaderSource(x, s); glCompileShader(x); if (glGetShaderi(x, GL_COMPILE_STATUS) == 0) { val l = glGetShaderInfoLog(x); throw Error("shader: $l\n" + s.lines().mapIndexed { i, r -> "${i + 1}: $r" }.filter { q -> Regex("0:(\\d+)").findAll(l).any { m -> kotlin.math.abs(m.groupValues[1].toInt() - q.substringBefore(':').toInt()) < 2 } }.joinToString("\n")) }; return x }
        val a = sh(GL_VERTEX_SHADER, vs); val b = sh(GL_FRAGMENT_SHADER, fs); val p = glCreateProgram(); glAttachShader(p, a); glAttachShader(p, b); attr.forEachIndexed { i, n -> glBindAttribLocation(p, i, n) }; glLinkProgram(p)
        if (glGetProgrami(p, GL_LINK_STATUS) == 0) throw Error("lidhja: " + glGetProgramInfoLog(p)); glDeleteShader(a); glDeleteShader(b); prog++; return p }
    override fun deleteProgram(id: Int) { prog--; glDeleteProgram(id) }; override fun useProgram(id: Int) = glUseProgram(id); override fun getUniformLocation(p: Int, n: String) = glGetUniformLocation(p, n)
    override fun uniform1i(l: Int, v: Int) = glUniform1i(l, v); override fun uniform1f(l: Int, v: Float) = glUniform1f(l, v); override fun uniform2f(l: Int, a: Float, b: Float) = glUniform2f(l, a, b); override fun uniform3f(l: Int, a: Float, b: Float, c: Float) = glUniform3f(l, a, b, c); override fun uniform4f(l: Int, a: Float, b: Float, c: Float, d: Float) = glUniform4f(l, a, b, c, d)
    private val fb = memAllocFloat(4096)
    private fun fb(v: FloatArray, n: Int): FloatBuffer { fb.clear(); fb.put(v, 0, n); fb.flip(); return fb }
    override fun uniform1fv(l: Int, n: Int, v: FloatArray) = glUniform1fv(l, fb(v, n)); override fun uniform2fv(l: Int, n: Int, v: FloatArray) = glUniform2fv(l, fb(v, n * 2)); override fun uniform3fv(l: Int, n: Int, v: FloatArray) = glUniform3fv(l, fb(v, n * 3)); override fun uniform4fv(l: Int, n: Int, v: FloatArray) = glUniform4fv(l, fb(v, n * 4))
    override fun uniformMatrix3fv(l: Int, v: FloatArray) = glUniformMatrix3fv(l, false, fb(v, 9)); override fun uniformMatrix4fv(l: Int, v: FloatArray) = glUniformMatrix4fv(l, false, fb(v, 16))
    override fun genVertexArray(): Int { vao++; return glGenVertexArrays() }; override fun bindVertexArray(id: Int) = glBindVertexArray(id); override fun deleteVertexArray(id: Int) { vao--; glDeleteVertexArrays(id) }; override fun genBuffer(): Int { buf++; return glGenBuffers() }; override fun bindBuffer(t: Int, id: Int) = glBindBuffer(t, id); override fun deleteBuffer(id: Int) { buf--; glDeleteBuffers(id) }
    override fun bufferData(t: Int, bytes: Int, b: Buffer, use: Int) = nglBufferData(t, bytes.toLong(), a(b), use); override fun bufferSubData(t: Int, o: Int, bytes: Int, b: Buffer) = nglBufferSubData(t, o.toLong(), bytes.toLong(), a(b))
    override fun vertexAttribPointer(i: Int, n: Int, ty: Int, norm: Boolean, stride: Int, off: Int) = glVertexAttribPointer(i, n, ty, norm, stride, off.toLong()); override fun vertexAttribIPointer(i: Int, n: Int, ty: Int, stride: Int, off: Int) = glVertexAttribIPointer(i, n, ty, stride, off.toLong()); override fun enableVertexAttribArray(i: Int) = glEnableVertexAttribArray(i)
    override fun drawElements(m: Int, n: Int, ty: Int, off: Int) = glDrawElements(m, n, ty, off.toLong()); override fun drawArrays(m: Int, a: Int, n: Int) = glDrawArrays(m, a, n)
    override fun enable(c: Int) = glEnable(c); override fun disable(c: Int) = glDisable(c); override fun cullFace(m: Int) = glCullFace(m); override fun depthFunc(f: Int) = glDepthFunc(f); override fun depthMask(b: Boolean) = glDepthMask(b); override fun colorMask(b: Boolean) = glColorMask(b, b, b, b); override fun blendFuncSeparate(a: Int, b: Int, c: Int, d: Int) = glBlendFuncSeparate(a, b, c, d); override fun polygonOffset(f: Float, u: Float) = glPolygonOffset(f, u)
    override fun viewport(x: Int, y: Int, w: Int, h: Int) = glViewport(x, y, w, h); override fun clearColor(r: Float, g: Float, b: Float, a: Float) = glClearColor(r, g, b, a); override fun clear(m: Int) = glClear(m)
    override fun genFramebuffer(): Int { fbo++; return glGenFramebuffers() }; override fun bindFramebuffer(t: Int, id: Int) = glBindFramebuffer(t, if (id == 0) ekrani else id); override fun deleteFramebuffer(id: Int) { fbo--; glDeleteFramebuffers(id) }; override fun framebufferTexture2D(t: Int, a: Int, tt: Int, id: Int, l: Int) = glFramebufferTexture2D(t, a, tt, id, l); override fun framebufferRenderbuffer(t: Int, a: Int, id: Int) = glFramebufferRenderbuffer(t, a, GL_RENDERBUFFER, id); override fun checkFramebufferStatus(t: Int) = glCheckFramebufferStatus(t)
    override fun genRenderbuffer() = glGenRenderbuffers(); override fun bindRenderbuffer(id: Int) = glBindRenderbuffer(GL_RENDERBUFFER, id); override fun deleteRenderbuffer(id: Int) = glDeleteRenderbuffers(id); override fun renderbufferStorageMultisample(s: Int, f: Int, w: Int, h: Int) = glRenderbufferStorageMultisample(GL_RENDERBUFFER, s, f, w, h)
    override fun blitFramebuffer(w: Int, h: Int, mask: Int) = glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, mask, GL_NEAREST); override fun invalidateFramebuffer(t: Int, a: IntArray) = glInvalidateFramebuffer(t, a); override fun drawBuffer(b: Int) = glDrawBuffers(b)
    override fun getString(n: Int) = glGetString(n) ?: ""; override fun getInteger(n: Int) = glGetInteger(n); override fun getError() = glGetError(); override fun readPixels(x: Int, y: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer) = nglReadPixels(x, y, w, h, f, ty, a(b)); override fun finish() = glFinish()
    /** "ekrani" i provës: një tabelë 8 bit */
    private var ekrani = 0; private var eT = 0; private var eW = 0; private var eH = 0
    fun ekran(w: Int, h: Int) { if (eW == w && eH == h) return; eW = w; eH = h; if (ekrani == 0) ekrani = glGenFramebuffers(); if (eT != 0) glDeleteTextures(eT); eT = glGenTextures(); glBindTexture(GL_TEXTURE_2D, eT); glTexStorage2D(GL_TEXTURE_2D, 1, GL_RGBA8, w, h); glBindFramebuffer(GL_FRAMEBUFFER, ekrani); glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, eT, 0) }
    fun foto(): java.awt.image.BufferedImage { glBindFramebuffer(GL_FRAMEBUFFER, ekrani); val b = memAlloc(eW * eH * 4); glReadPixels(0, 0, eW, eH, GL_RGBA, GL_UNSIGNED_BYTE, b); val im = java.awt.image.BufferedImage(eW, eH, java.awt.image.BufferedImage.TYPE_INT_RGB); val r = IntArray(eW)
        for (y in 0 until eH) { val o = (eH - 1 - y) * eW * 4; for (x in 0 until eW) { val i = o + x * 4; r[x] = ((b.get(i).toInt() and 255) shl 16) or ((b.get(i + 1).toInt() and 255) shl 8) or (b.get(i + 2).toInt() and 255) }; im.setRGB(0, y, eW, 1, r, 0, eW) }; memFree(b); return im }
    companion object {
        /** hap një kontekst GLES 3 pa dritare */
        fun hap(mesa: Boolean): GlDesk { MemoryStack.stackPush().use { s ->
            val d = if (mesa) { val f = EGL.getFunctionProvider(); val q = f!!.getFunctionAddress("eglGetPlatformDisplayEXT"); if (q != NULL) org.lwjgl.system.JNI.callPPP(0x31DD, NULL, NULL, q) else EGL10.eglGetDisplay(NULL) } else { val a = s.mallocPointer(7); for (x in longArrayOf(0x3203, 0x3450, 0x3209, 0x3487, 0x348F, 0x31DD, 0x3038)) a.put(x); a.flip(); EGL15.eglGetPlatformDisplay(0x3202, NULL, a) }
            check(d != NULL) { "egl display" }; val ma = s.mallocInt(1); val mi = s.mallocInt(1); check(EGL10.eglInitialize(d, ma, mi)) { "eglInitialize " + Integer.toHexString(EGL10.eglGetError()) }; EGL.createDisplayCapabilities(d, ma[0], mi[0]); EGL12.eglBindAPI(EGL12.EGL_OPENGL_ES_API)
            val cf = s.mallocPointer(1); val n = s.mallocInt(1); check(EGL10.eglChooseConfig(d, s.ints(EGL12.EGL_RENDERABLE_TYPE, 0x40, EGL10.EGL_SURFACE_TYPE, EGL10.EGL_PBUFFER_BIT, EGL10.EGL_RED_SIZE, 8, EGL10.EGL_NONE), cf, n) && n[0] > 0) { "config" }
            val c = EGL10.eglCreateContext(d, cf[0], EGL10.EGL_NO_CONTEXT, s.ints(EGL13.EGL_CONTEXT_CLIENT_VERSION, 3, EGL10.EGL_NONE)); check(c != NULL) { "kontekst" }; val sf = EGL10.eglCreatePbufferSurface(d, cf[0], s.ints(EGL10.EGL_WIDTH, 16, EGL10.EGL_HEIGHT, 16, EGL10.EGL_NONE)); check(EGL10.eglMakeCurrent(d, sf, sf, c)) { "makeCurrent" }
            GLES.createCapabilities() }; return GlDesk() }
    }
}
