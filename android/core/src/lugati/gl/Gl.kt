// Thirrjet e OpenGL ES 3.0 që i duhen lojës. Android-i i lidh me GLES30, prova në kompjuter me ANGLE ose Mesa.
package lugati.gl

import java.nio.Buffer

interface Gl {
    fun activeTexture(n: Int); fun bindTexture(t: Int, id: Int); fun texParameteri(t: Int, p: Int, v: Int); fun texParameterf(t: Int, p: Int, v: Float)
    fun texImage2D(t: Int, l: Int, i: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer?); fun texSubImage2D(t: Int, l: Int, x: Int, y: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer)
    fun generateMipmap(t: Int); fun genTexture(): Int; fun deleteTexture(id: Int); fun pixelStorei(p: Int, v: Int)
    /** kthen programin ose hedh gabim me tekstin e kartelës */
    fun program(vs: String, fs: String, attr: Array<String>): Int; fun deleteProgram(id: Int); fun useProgram(id: Int); fun getUniformLocation(p: Int, n: String): Int
    fun uniform1i(l: Int, v: Int); fun uniform1f(l: Int, v: Float); fun uniform2f(l: Int, a: Float, b: Float); fun uniform3f(l: Int, a: Float, b: Float, c: Float); fun uniform4f(l: Int, a: Float, b: Float, c: Float, d: Float)
    fun uniform1fv(l: Int, n: Int, v: FloatArray); fun uniform2fv(l: Int, n: Int, v: FloatArray); fun uniform3fv(l: Int, n: Int, v: FloatArray); fun uniform4fv(l: Int, n: Int, v: FloatArray); fun uniformMatrix3fv(l: Int, v: FloatArray); fun uniformMatrix4fv(l: Int, v: FloatArray)
    fun genVertexArray(): Int; fun bindVertexArray(id: Int); fun deleteVertexArray(id: Int); fun genBuffer(): Int; fun bindBuffer(t: Int, id: Int); fun deleteBuffer(id: Int)
    fun bufferData(t: Int, bytes: Int, b: Buffer, use: Int); fun bufferSubData(t: Int, o: Int, bytes: Int, b: Buffer)
    fun vertexAttribPointer(i: Int, n: Int, ty: Int, norm: Boolean, stride: Int, off: Int); fun vertexAttribIPointer(i: Int, n: Int, ty: Int, stride: Int, off: Int); fun enableVertexAttribArray(i: Int)
    fun drawElements(m: Int, n: Int, ty: Int, off: Int); fun drawArrays(m: Int, a: Int, n: Int)
    fun enable(c: Int); fun disable(c: Int); fun cullFace(m: Int); fun depthFunc(f: Int); fun depthMask(b: Boolean); fun colorMask(b: Boolean); fun blendFuncSeparate(a: Int, b: Int, c: Int, d: Int); fun polygonOffset(f: Float, u: Float)
    fun viewport(x: Int, y: Int, w: Int, h: Int); fun clearColor(r: Float, g: Float, b: Float, a: Float); fun clear(m: Int)
    fun genFramebuffer(): Int; fun bindFramebuffer(t: Int, id: Int); fun deleteFramebuffer(id: Int); fun framebufferTexture2D(t: Int, a: Int, tt: Int, id: Int, l: Int); fun framebufferRenderbuffer(t: Int, a: Int, id: Int); fun checkFramebufferStatus(t: Int): Int
    fun genRenderbuffer(): Int; fun bindRenderbuffer(id: Int); fun deleteRenderbuffer(id: Int); fun renderbufferStorageMultisample(s: Int, f: Int, w: Int, h: Int)
    fun blitFramebuffer(w: Int, h: Int, mask: Int); fun invalidateFramebuffer(t: Int, a: IntArray); fun drawBuffer(b: Int)
    fun getString(n: Int): String; fun getInteger(n: Int): Int; fun getError(): Int; fun readPixels(x: Int, y: Int, w: Int, h: Int, f: Int, ty: Int, b: Buffer); fun finish()
}

object K {
    const val TEXTURE_2D = 0x0DE1; const val TEXTURE_CUBE_MAP = 0x8513; const val CUBE_X = 0x8515; const val TEXTURE0 = 0x84C0; const val MIN_FILTER = 0x2801; const val MAG_FILTER = 0x2800; const val WRAP_S = 0x2802; const val WRAP_T = 0x2803; const val WRAP_R = 0x8072
    const val NEAREST = 0x2600; const val LINEAR = 0x2601; const val LINEAR_MIPMAP_LINEAR = 0x2703; const val REPEAT = 0x2901; const val CLAMP = 0x812F; const val MAX_LEVEL = 0x813D; const val ANISO = 0x84FE; const val MAX_ANISO = 0x84FF
    const val COMPARE_MODE = 0x884C; const val COMPARE_FUNC = 0x884D; const val COMPARE_REF = 0x884E; const val LEQUAL = 0x0203; const val LESS = 0x0201; const val ALWAYS = 0x0207
    const val RGBA = 0x1908; const val RGBA8 = 0x8058; const val SRGB8_A8 = 0x8C43; const val RGBA16F = 0x881A; const val RGBA32F = 0x8814; const val RGB9_E5 = 0x8C3D; const val RGB = 0x1907; const val UINT_5999 = 0x8C3E; const val R11G11B10F = 0x8C3A
    const val DEPTH_COMPONENT = 0x1902; const val DEPTH24 = 0x81A6; const val DEPTH16 = 0x81A5; const val UBYTE = 0x1401; const val SHORT = 0x1402; const val USHORT = 0x1403; const val UINT = 0x1405; const val FLOAT = 0x1406; const val HALF_FLOAT = 0x140B
    const val ARRAY_BUFFER = 0x8892; const val ELEMENT_ARRAY = 0x8893; const val STATIC_DRAW = 0x88E4; const val DYNAMIC_DRAW = 0x88E8; const val TRIANGLES = 4; const val TRIANGLE_STRIP = 5
    const val CULL_FACE = 0x0B44; const val DEPTH_TEST = 0x0B71; const val BLEND = 0x0BE2; const val POLYGON_OFFSET = 0x8037; const val FRONT = 0x0404; const val BACK = 0x0405; const val NONE = 0
    const val ONE = 1; const val ZERO = 0; const val SRC_ALPHA = 0x0302; const val ONE_MINUS_SRC_ALPHA = 0x0303
    const val FRAMEBUFFER = 0x8D40; const val READ_FB = 0x8CA8; const val DRAW_FB = 0x8CA9; const val COLOR0 = 0x8CE0; const val DEPTH_ATT = 0x8D00; const val COMPLETE = 0x8CD5; const val COLOR_BIT = 0x4000; const val DEPTH_BIT = 0x100
    const val UNPACK_ALIGNMENT = 0x0CF5; const val PACK_ALIGNMENT = 0x0D05; const val EXTENSIONS = 0x1F03; const val RENDERER = 0x1F01; const val VERSION = 0x1F02; const val MAX_SAMPLES = 0x8D57
}
