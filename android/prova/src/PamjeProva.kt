// Foto të krejt ekranit (loja 3D bashkë me ndërfaqen) në madhësi të ndryshme: pamje <gjerësia>x<lartësia>@<dpr>[+skajet] <emrat…>
package lugati.prova

import lugati.*
import lugati.bota.*
import lugati.loja.*
import lugati.m3.*
import lugati.ui.*
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.*

private fun eHap(m: String, low: Boolean): Pair<Loja, Vizato> { val q = Regex("([\\d.]+)x([\\d.]+)@([\\d.]+)(?:\\+([\\d.]+),([\\d.]+),([\\d.]+),([\\d.]+))?").matchEntire(m)!!.groupValues; val iw = q[1].toDouble(); val ih = q[2].toDouble(); val dpr = q[3].toDouble(); lugati.njeri.Q.low = low
    val W = Bota(GLD, low).also { it.iw = iw; it.ih = ih; it.dpr = dpr; it.size() }; val L = Loja(W, lugati.ze.Zeri(null), Pamja()); GLD.ekran(W.R!!.w, W.R!!.h); return L to Vizato(L, "27.12.2026, 08:15").also { it.iw = iw; it.ih = ih; it.dpr = dpr; if (q[4].isNotEmpty()) { it.st = q[4].toDouble(); it.sr = q[5].toDouble(); it.sb = q[6].toDouble(); it.sl = q[7].toDouble() } } }

class Ekrani private constructor(m: String, p: Pair<Loja, Vizato>) : Ekran(p.first, p.second) {
    constructor(m: String, low: Boolean = System.getProperty("low") != null) : this(m, eHap(m, low))
    private val dpr = V.dpr; val emri = m.replace('@', '_').replace('.', '_').substringBefore('+')
    override fun leter(): Kanavace = KanDesk(BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB_PRE))
    override fun hapi(dt: Double) { while (PL.punet.get() > 0) { Koha.puno(Koha.tani); if (PL.punet.get() > 0) Thread.sleep(0, 200000) }; Koha.puno(Koha.tani + dt * 1000); L.frame(dt); V.hap(dt) }
    override fun foto(n: String) { W.skip = false; repeat(3) { hapi(.02) }; val w = (iw * dpr).roundToInt(); val h = (ih * dpr).roundToInt(); val im = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE); val g = im.createGraphics(); g.color = java.awt.Color.BLACK; g.fillRect(0, 0, w, h); if (!U.menu) { g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.drawImage(GLD.foto(), 0, 0, w, h, null) }; g.dispose()
        val k = KanDesk(im); k.shkalle(dpr, dpr); val t0 = System.nanoTime(); V.vizato(k); koheV = System.nanoTime() - t0; zonat(n)
        val o = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); o.createGraphics().drawImage(im, 0, 0, null); ImageIO.write(o, "png", File(DAL, "e_${emri}_$n.png")) }
    fun fotoM(n: String) { val w = (iw * dpr).roundToInt(); val h = (ih * dpr).roundToInt(); val im = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE); val k = KanDesk(im); k.shkalle(dpr, dpr); V.vizato(k); ImageIO.write(im, "png", File(DAL, "e_${emri}_$n.png")) }
}

fun pamjeProva(a: List<String>) { val E = Ekrani(a[0]); val L = E.L; println("${E.emri} pamja 3D ${E.W.R!!.w}x${E.W.R!!.h}")
    val p = nis { L.nise() }; var n0 = 0; if ("menu0" in a) { while (Ngarkimi.n.get() < 18 && n0++ < 4000) { Koha.puno(Koha.tani); E.V.hap(.005); Thread.sleep(0, 100000) }; E.fotoM("menu0") }
    while (!p.perfundoi && n0++ < 20000) E.hapi(); println("skedarë të lexuar deri te menyja: ${Ngarkimi.n.get()}")
    skenat(E, a.drop(1)); System.exit(0) }
