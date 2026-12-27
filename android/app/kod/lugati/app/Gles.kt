// OpenGL ES 3.0 i telefonit: çdo thirrje shkon drejt te GLES30.
package lugati.app

import android.opengl.GLES30.*
import lugati.gl.Gl
import java.nio.Buffer

class Gles : Gl {
    private val i1 = IntArray(1)
    private fun nje(f: () -> Unit): Int { i1[0] = 0; f(); return i1[0] }
    private fun hiq(id: Int, f: () -> Unit) { if (id == 0) return; i1[0] = id; f() }

    override fun activeTexture(n: Int) = glActiveTexture(n)
    override fun bindTexture(t: Int, id: Int) = glBindTexture(t, id)
    override fun texParameteri(t: Int, p: Int, v: Int) = glTexParameteri(t, p, v)
    override fun texParameterf(t: Int, p: Int, v: Float) = glTexParameterf(t, p, v)
    override fun texImage2D(t: Int, l: Int, i: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer?) = glTexImage2D(t, l, i, w, h, 0, f, ty, b)
    override fun texSubImage2D(t: Int, l: Int, x: Int, y: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer) = glTexSubImage2D(t, l, x, y, w, h, f, ty, b)
    override fun generateMipmap(t: Int) = glGenerateMipmap(t)
    override fun genTexture() = nje { glGenTextures(1, i1, 0) }
    override fun deleteTexture(id: Int) = hiq(id) { glDeleteTextures(1, i1, 0) }
    override fun pixelStorei(p: Int, v: Int) = glPixelStorei(p, v)

    override fun program(vs: String, fs: String, attr: Array<String>): Int {
        fun kartele(lloji: Int, s: String): Int { val x = glCreateShader(lloji); glShaderSource(x, s); glCompileShader(x); glGetShaderiv(x, GL_COMPILE_STATUS, i1, 0); if (i1[0] == 0) { val l = glGetShaderInfoLog(x); glDeleteShader(x); throw Error("shader: $l") }; return x }
        val a = kartele(GL_VERTEX_SHADER, vs); val b = kartele(GL_FRAGMENT_SHADER, fs); val p = glCreateProgram(); glAttachShader(p, a); glAttachShader(p, b)
        attr.forEachIndexed { i, n -> glBindAttribLocation(p, i, n) }
        glLinkProgram(p); glGetProgramiv(p, GL_LINK_STATUS, i1, 0); val ok = i1[0] != 0; glDeleteShader(a); glDeleteShader(b)
        if (!ok) { val l = glGetProgramInfoLog(p); glDeleteProgram(p); throw Error("lidhja: $l") }
        return p
    }
    override fun deleteProgram(id: Int) = glDeleteProgram(id)
    override fun useProgram(id: Int) = glUseProgram(id)
    override fun getUniformLocation(p: Int, n: String) = glGetUniformLocation(p, n)
    override fun uniform1i(l: Int, v: Int) = glUniform1i(l, v)
    override fun uniform1f(l: Int, v: Float) = glUniform1f(l, v)
    override fun uniform2f(l: Int, a: Float, b: Float) = glUniform2f(l, a, b)
    override fun uniform3f(l: Int, a: Float, b: Float, c: Float) = glUniform3f(l, a, b, c)
    override fun uniform4f(l: Int, a: Float, b: Float, c: Float, d: Float) = glUniform4f(l, a, b, c, d)
    override fun uniform1fv(l: Int, n: Int, v: FloatArray) = glUniform1fv(l, n, v, 0)
    override fun uniform2fv(l: Int, n: Int, v: FloatArray) = glUniform2fv(l, n, v, 0)
    override fun uniform3fv(l: Int, n: Int, v: FloatArray) = glUniform3fv(l, n, v, 0)
    override fun uniform4fv(l: Int, n: Int, v: FloatArray) = glUniform4fv(l, n, v, 0)
    override fun uniformMatrix3fv(l: Int, v: FloatArray) = glUniformMatrix3fv(l, 1, false, v, 0)
    override fun uniformMatrix4fv(l: Int, v: FloatArray) = glUniformMatrix4fv(l, 1, false, v, 0)

    override fun genVertexArray() = nje { glGenVertexArrays(1, i1, 0) }
    override fun bindVertexArray(id: Int) = glBindVertexArray(id)
    override fun deleteVertexArray(id: Int) = hiq(id) { glDeleteVertexArrays(1, i1, 0) }
    override fun genBuffer() = nje { glGenBuffers(1, i1, 0) }
    override fun bindBuffer(t: Int, id: Int) = glBindBuffer(t, id)
    override fun deleteBuffer(id: Int) = hiq(id) { glDeleteBuffers(1, i1, 0) }
    override fun bufferData(t: Int, bytes: Int, b: Buffer, use: Int) = glBufferData(t, bytes, b, use)
    override fun bufferSubData(t: Int, o: Int, bytes: Int, b: Buffer) = glBufferSubData(t, o, bytes, b)
    override fun vertexAttribPointer(i: Int, n: Int, ty: Int, norm: Boolean, stride: Int, off: Int) = glVertexAttribPointer(i, n, ty, norm, stride, off)
    override fun vertexAttribIPointer(i: Int, n: Int, ty: Int, stride: Int, off: Int) = glVertexAttribIPointer(i, n, ty, stride, off)
    override fun enableVertexAttribArray(i: Int) = glEnableVertexAttribArray(i)
    override fun drawElements(m: Int, n: Int, ty: Int, off: Int) = glDrawElements(m, n, ty, off)
    override fun drawArrays(m: Int, a: Int, n: Int) = glDrawArrays(m, a, n)

    override fun enable(c: Int) = glEnable(c)
    override fun disable(c: Int) = glDisable(c)
    override fun cullFace(m: Int) = glCullFace(m)
    override fun depthFunc(f: Int) = glDepthFunc(f)
    override fun depthMask(b: Boolean) = glDepthMask(b)
    override fun colorMask(b: Boolean) = glColorMask(b, b, b, b)
    override fun blendFuncSeparate(a: Int, b: Int, c: Int, d: Int) = glBlendFuncSeparate(a, b, c, d)
    override fun polygonOffset(f: Float, u: Float) = glPolygonOffset(f, u)
    override fun viewport(x: Int, y: Int, w: Int, h: Int) = glViewport(x, y, w, h)
    override fun clearColor(r: Float, g: Float, b: Float, a: Float) = glClearColor(r, g, b, a)
    override fun clear(m: Int) = glClear(m)

    override fun genFramebuffer() = nje { glGenFramebuffers(1, i1, 0) }
    override fun bindFramebuffer(t: Int, id: Int) = glBindFramebuffer(t, id)
    override fun deleteFramebuffer(id: Int) = hiq(id) { glDeleteFramebuffers(1, i1, 0) }
    override fun framebufferTexture2D(t: Int, a: Int, tt: Int, id: Int, l: Int) = glFramebufferTexture2D(t, a, tt, id, l)
    override fun framebufferRenderbuffer(t: Int, a: Int, id: Int) = glFramebufferRenderbuffer(t, a, GL_RENDERBUFFER, id)
    override fun checkFramebufferStatus(t: Int) = glCheckFramebufferStatus(t)
    override fun genRenderbuffer() = nje { glGenRenderbuffers(1, i1, 0) }
    override fun bindRenderbuffer(id: Int) = glBindRenderbuffer(GL_RENDERBUFFER, id)
    override fun deleteRenderbuffer(id: Int) = hiq(id) { glDeleteRenderbuffers(1, i1, 0) }
    override fun renderbufferStorageMultisample(s: Int, f: Int, w: Int, h: Int) = glRenderbufferStorageMultisample(GL_RENDERBUFFER, s, f, w, h)
    override fun blitFramebuffer(w: Int, h: Int, mask: Int) = glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, mask, GL_NEAREST)
    override fun invalidateFramebuffer(t: Int, a: IntArray) = glInvalidateFramebuffer(t, a.size, a, 0)
    override fun drawBuffer(b: Int) { i1[0] = b; glDrawBuffers(1, i1, 0) }

    override fun getString(n: Int): String = glGetString(n) ?: ""
    override fun getInteger(n: Int): Int = nje { glGetIntegerv(n, i1, 0) }
    override fun getError() = glGetError()
    override fun readPixels(x: Int, y: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer) = glReadPixels(x, y, w, h, f, ty, b)
    override fun finish() = glFinish()
}
