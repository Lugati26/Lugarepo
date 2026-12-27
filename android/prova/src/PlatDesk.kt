// Pajisja e provës: skedarët nga dosja, fotot me libwebp, vizatimi 2D me Java2D.
package lugati.prova

import lugati.*
import lugati.m3.Foto
import lugati.ui.*
import java.awt.*
import java.awt.geom.*
import java.awt.image.*
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors
import kotlin.math.*

class FigDesk(val im: BufferedImage) : Figure { override val w get() = im.width; override val h get() = im.height; override fun liro() {} }

class KanDesk(val im: BufferedImage) : Tabele {
    val g: Graphics2D = im.createGraphics().also { cil(it) }
    private class Gj(val t: AffineTransform, val c: Shape?, val a: Double); private val st = ArrayList<Gj>(); private var al = 1.0
    private fun cil(g: Graphics2D) { g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE); g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY) }
    override fun ruaj() { st.add(Gj(g.transform, g.clip, al)) }
    override fun kthe() { val s = st.removeAt(st.size - 1); g.transform = s.t; g.clip = s.c; al = s.a }
    override fun zhvendos(x: Double, y: Double) = g.translate(x, y); override fun rrotullo(a: Double) = g.rotate(a); override fun shkalle(x: Double, y: Double) = g.scale(x, y)
    private fun sh(x: Double, y: Double, w: Double, h: Double, r: Double): Shape { val q = min(r, min(w, h) / 2); return if (q > 0) RoundRectangle2D.Double(x, y, w, h, q * 2, q * 2) else Rectangle2D.Double(x, y, w, h) }
    override fun prerje(x: Double, y: Double, w: Double, h: Double, r: Double) { g.clip(sh(x, y, w, h, r)) }
    override fun alfa(a: Double) { al *= a.coerceIn(.0, 1.0) }
    private fun ng(c: Int) = Color((c shr 16) and 255, (c shr 8) and 255, c and 255, (((c ushr 24) * al) + .5).toInt().coerceIn(0, 255))
    private fun bj(b: Boje) { g.paint = when (b.lloj) { 0 -> ng(b.c); else -> { val f = b.nd!!.copyOf(); for (i in 1 until f.size) if (f[i] <= f[i - 1]) f[i] = f[i - 1] + 1e-4f; if (f.last() > 1f) for (i in f.indices) f[i] = f[i] / f.last(); val c = Array(f.size) { ng(b.ng!![it]) }; if (b.lloj == 1) LinearGradientPaint(Point2D.Double(b.x0, b.y0), Point2D.Double(b.x1, b.y1 + (if (b.x0 == b.x1 && b.y0 == b.y1) 1e-3 else .0)), f, c) else RadialGradientPaint(Point2D.Double(b.x0, b.y0), b.x1.toFloat(), f, c) } } }
    override fun kuti(x: Double, y: Double, w: Double, h: Double, b: Boje, r: Double) { bj(b); g.fill(sh(x, y, w, h, r)) }
    override fun kutiVije(x: Double, y: Double, w: Double, h: Double, tr: Double, b: Boje, r: Double) { bj(b); g.stroke = BasicStroke(tr.toFloat()); g.draw(sh(x, y, w, h, r)) }
    private fun turb(im: BufferedImage, s: Double): BufferedImage { val r = max(1, (s * 1.5).roundToInt()); val k = FloatArray(2 * r + 1); var z = 0f; for (i in k.indices) { k[i] = exp(-((i - r) * (i - r)) / (2 * s * s)).toFloat(); z += k[i] }; for (i in k.indices) k[i] /= z; val a = ConvolveOp(Kernel(k.size, 1, k), ConvolveOp.EDGE_ZERO_FILL, null).filter(im, null); return ConvolveOp(Kernel(1, k.size, k), ConvolveOp.EDGE_ZERO_FILL, null).filter(a, null) }
    private fun hijez(blur: Double, bounds: Rectangle2D, f: (Graphics2D) -> Unit) { // vizaton f të turbulluar
        val T = g.transform; val b = T.createTransformedShape(bounds).bounds; val s = blur / 2 * T.scaleX; val m = (s * 2 + 2).toInt(); b.grow(m, m); val c = b.intersection(Rectangle(-m, -m, im.width + 2 * m, im.height + 2 * m)); if (c.width <= 0 || c.height <= 0) return
        var q = BufferedImage(c.width, c.height, BufferedImage.TYPE_INT_ARGB_PRE); val h = q.createGraphics(); cil(h); h.translate(-c.x, -c.y); h.transform(T); f(h); h.dispose(); if (s > .3) q = turb(q, s); g.transform = AffineTransform(); g.drawImage(q, c.x, c.y, null); g.transform = T }
    override fun hije(x: Double, y: Double, w: Double, h: Double, r: Double, blur: Double, c: Int) = hijez(blur, Rectangle2D.Double(x, y, w, h)) { it.paint = ng(c); it.fill(sh(x, y, w, h, r)) }
    private fun rr(p: Rruge): Path2D = (p.kesh as? Path2D) ?: Path2D.Double().also { q -> var i = 0; val v = p.v; for (k in p.k) when (k) { 0 -> { q.moveTo(v[i], v[i + 1]); i += 2 }; 1 -> { q.lineTo(v[i], v[i + 1]); i += 2 }; 2 -> { q.curveTo(v[i], v[i + 1], v[i + 2], v[i + 3], v[i + 4], v[i + 5]); i += 6 }; else -> q.closePath() }; p.kesh = q }
    override fun mbush(p: Rruge, b: Boje) { bj(b); g.fill(rr(p)) }
    override fun vije(p: Rruge, tr: Double, b: Boje, rrumb: Boolean) { bj(b); g.stroke = BasicStroke(tr.toFloat(), if (rrumb) BasicStroke.CAP_ROUND else BasicStroke.CAP_BUTT, if (rrumb) BasicStroke.JOIN_ROUND else BasicStroke.JOIN_MITER); g.draw(rr(p)) }
    override fun figure(f: Figure, sx: Double, sy: Double, sw: Double, sh: Double, x: Double, y: Double, w: Double, h: Double) { val o = g.composite; val q = g.clip; val T = g.transform; if (al < 1) g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, al.toFloat()); g.clip(Rectangle2D.Double(x, y, w, h)); g.translate(x, y); g.scale(w / sw, h / sh); g.translate(-sx, -sy); g.drawImage((f as FigDesk).im, 0, 0, null); g.transform = T; g.clip = q; g.composite = o }
    override fun tekst(t: String, x: Double, y: Double, f: Shkr, m: Double, b: Boje, hije: Int, blur: Double, dy: Double) { val F = shk(f, m); if (hije != 0) { val r = F.getStringBounds(t, FRC); hijez(blur, Rectangle2D.Double(x + r.x, y + r.y + dy, r.width, r.height)) { it.font = F; it.paint = ng(hije); it.drawString(t, x.toFloat(), (y + dy).toFloat()) } }; bj(b); g.font = F; g.drawString(t, x.toFloat(), y.toFloat()) }
    override fun foto() = fotoNga(im)
    override fun pastro(x: Double, y: Double, w: Double, h: Double) { val o = g.composite; g.composite = AlphaComposite.Clear; g.fill(Rectangle2D.Double(x, y, w, h)); g.composite = o }
    override val pamje: Figure = FigDesk(im)
    companion object { val FRC = java.awt.font.FontRenderContext(null, true, true); lateinit var dosja: File; private val F = HashMap<Shkr, Font>(); private val M = HashMap<Pair<Shkr, Double>, Font>()
        fun shk(f: Shkr, m: Double): Font = M.getOrPut(f to m) { F.getOrPut(f) { fun t(n: String) = Font.createFont(Font.TRUETYPE_FONT, File(dosja, n))
            when (f) { Shkr.S500 -> t("SairaSemiCondensed-Medium.ttf"); Shkr.S700 -> t("SairaSemiCondensed-Bold.ttf"); Shkr.S800 -> t("SairaSemiCondensed-ExtraBold.ttf"); Shkr.VT -> t("VT323-Regular.ttf"); Shkr.MONO -> Font(Font.MONOSPACED, Font.BOLD, 10); else -> Font(Font.SANS_SERIF, Font.BOLD, 10) } }.deriveFont(m.toFloat()) }
        fun fotoNga(q: BufferedImage): Foto { val w = q.width; val h = q.height; val b = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder()); val r = q.getRGB(0, 0, w, h, null, 0, w); val o = ByteArray(w * h * 4); for (i in r.indices) { val c = r[i]; o[i * 4] = (c shr 16).toByte(); o[i * 4 + 1] = (c shr 8).toByte(); o[i * 4 + 2] = c.toByte(); o[i * 4 + 3] = (c ushr 24).toByte() }; b.put(o); b.position(0); return Foto(w, h, b) } }
}

class PlatDesk(val asete: File, val nje: Boolean = false) : Platforma {
    private val ex = Executors.newFixedThreadPool(3) { Thread(it).also { t -> t.isDaemon = true } }; @JvmField val punet = java.util.concurrent.atomic.AtomicInteger()
    @JvmField val R = HashMap<String, String>(); @JvmField var dridhje = 0; @JvmField var ndarje: Pair<String, String>? = null; @JvmField var rw = 0; @JvmField var rh = 0
    override fun hap(u: String): ByteArray { Ngarkimi.lexuar(u); return File(asete, u).readBytes() }; override fun ka(u: String) = File(asete, u).exists()
    private fun lexoF(b: ByteArray): BufferedImage = javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(b)) ?: throw Error("foto")
    override fun foto(b: ByteArray, maxW: Int): Foto { val q = lexoF(b); var s = 1; if (maxW > 0) while (q.width / s > maxW) s *= 2; if (maxW < 0 && q.width > -maxW) s = 2; return KanDesk.fotoNga(if (s == 1) q else vogel(q, s)) }
    private fun vogel(q: BufferedImage, s: Int): BufferedImage { val w = q.width / s; val h = q.height / s; val r = q.getRGB(0, 0, q.width, q.height, null, 0, q.width); val o = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); for (y in 0 until h) for (x in 0 until w) { var a = 0; var c = 0; var d = 0; var e = 0; for (j in 0 until s) for (i in 0 until s) { val p = r[(y * s + j) * q.width + x * s + i]; a += p ushr 24; c += (p shr 16) and 255; d += (p shr 8) and 255; e += p and 255 }; val n = s * s; o.setRGB(x, y, ((a / n) shl 24) or ((c / n) shl 16) or ((d / n) shl 8) or (e / n)) }; return o }
    override fun figure(b: ByteArray): Figure { val q = lexoF(b); val o = BufferedImage(q.width, q.height, BufferedImage.TYPE_INT_ARGB_PRE); o.createGraphics().drawImage(q, 0, 0, null); return FigDesk(o) }
    override fun tabele(w: Int, h: Int): Tabele = KanDesk(BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE))
    override fun sfond(f: () -> Unit) { if (nje) { f(); return }; punet.incrementAndGet(); ex.execute { try { f() } finally { punet.decrementAndGet() } } }
    override fun lexo(k: String) = R[k]; override fun ruaj(k: String, v: String?) { if (v == null) R.remove(k) else R[k] = v }; override fun dridhje(vararg ms: Long) { dridhje++ }; override fun ndaj(titulli: String, teksti: String) { ndarje = titulli to teksti }; override fun zgjuar(po: Boolean) {}; override fun rezolucioni(w: Int, h: Int) { rw = w; rh = h }; override fun mbyll() {}; override fun thuaj(s: String) = println(s)
}
