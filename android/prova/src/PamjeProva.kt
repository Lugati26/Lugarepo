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

class Ekrani(m: String, low: Boolean = System.getProperty("low") != null) {
    private val q = Regex("([\\d.]+)x([\\d.]+)@([\\d.]+)(?:\\+([\\d.]+),([\\d.]+),([\\d.]+),([\\d.]+))?").matchEntire(m)!!.groupValues; val iw = q[1].toDouble(); val ih = q[2].toDouble(); val dpr = q[3].toDouble(); val W = Bota(GLD, low).also { it.iw = iw; it.ih = ih; it.dpr = dpr; it.size() }; val L = Loja(W, lugati.ze.Zeri(null), Pamja()); val V = Vizato(L, "27.12.2026, 08:15").also { it.iw = iw; it.ih = ih; it.dpr = dpr; if (q[4].isNotEmpty()) { it.st = q[4].toDouble(); it.sr = q[5].toDouble(); it.sb = q[6].toDouble(); it.sl = q[7].toDouble() } }
    val U = L.U; val emri = m.replace('@', '_').replace('.', '_').substringBefore('+'); var vizatime = 0; var koheV = 0L
    init { GLD.ekran(W.R!!.w, W.R!!.h); lugati.njeri.Q.low = low }
    fun hapi(dt: Double = .05) { while (PL.punet.get() > 0) { Koha.puno(Koha.tani); if (PL.punet.get() > 0) Thread.sleep(0, 200000) }; Koha.puno(Koha.tani + dt * 1000); L.frame(dt); if (V.hap(dt)) vizatime++ }
    fun ec(sek: Double) { W.skip = true; var t = .0; while (t < sek) { hapi(); t += .05 }; W.skip = false }
    fun derisa(max: Double = 60.0, f: () -> Boolean): Boolean { W.skip = true; var t = .0; while (!f() && t < max) { hapi(); t += .05 }; W.skip = false; return f() }
    fun foto(n: String) { W.skip = false; repeat(3) { hapi(.02) }; val w = (iw * dpr).roundToInt(); val h = (ih * dpr).roundToInt(); val im = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE); val g = im.createGraphics(); g.color = java.awt.Color.BLACK; g.fillRect(0, 0, w, h); if (!U.menu) { g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.drawImage(GLD.foto(), 0, 0, w, h, null) }; g.dispose()
        val k = KanDesk(im); k.shkalle(dpr, dpr); val t0 = System.nanoTime(); V.vizato(k); koheV = System.nanoTime() - t0; for (z in V.Z) if (z.f != null && (z.w < 40 || z.h < 40)) println("  $n: zonë e vogël ${z.id} ${z.w.toInt()}x${z.h.toInt()}"); for (z in V.Z) if (z.f != null && z.id !in listOf("sfondi") && (z.x < -1 || z.x + z.w > iw + 1)) println("  $n: jashtë ekranit ${z.id}")
        val o = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); o.createGraphics().drawImage(im, 0, 0, null); ImageIO.write(o, "png", File(DAL, "e_${emri}_$n.png")) }
    fun fotoM(n: String) { val w = (iw * dpr).roundToInt(); val h = (ih * dpr).roundToInt(); val im = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE); val k = KanDesk(im); k.shkalle(dpr, dpr); V.vizato(k); ImageIO.write(im, "png", File(DAL, "e_${emri}_$n.png")) }
    /** shtyp butonin me këtë emër */
    fun shtyp(id: String): Boolean { V.vizato(KanDesk(BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB_PRE))); val z = V.Z.lastOrNull { it.id == id }; if (z?.f == null) return false; val x = z.x + z.w / 2; val y = z.y + z.h / 2; if (V.Z.last { it.brenda(x, y) } !== z) { println("  $id është i mbuluar nga ${V.Z.last { it.brenda(x, y) }.id}"); return false }; V.poshte(1, x, y); hapi(.02); V.lart(1, x, y); hapi(.02); return true }
}

fun pamjeProva(a: List<String>) { val E = Ekrani(a[0]); val L = E.L; val U = E.U; val G = { L.G }; Vizato(L, ""); println("${E.emri} pamja 3D ${E.W.R!!.w}x${E.W.R!!.h}")
    val p = nis { L.nise() }; var n0 = 0; if ("menu0" in a) { while (Ngarkimi.n.get() < 18 && n0++ < 4000) { Koha.puno(Koha.tani); E.V.hap(.005); Thread.sleep(0, 100000) }; E.fotoM("menu0") }
    while (!p.perfundoi && n0++ < 20000) E.hapi(); println("skedarë të lexuar deri te menyja: ${Ngarkimi.n.get()}")
    for (n in a.drop(1)) { val t0 = System.nanoTime(); try { when (n) {
        "menu0" -> {}
        "menu" -> { E.derisa(30.0) { E.V.K.gati() }; E.ec(9.0); E.foto(n) }
        "menuv" -> { shkruaj("zbritja2", "{\"n\":9,\"w\":1}"); shkruaj("zbritjaCP", G().also { it.i = 12 }.let { null }); E.L.U.rekord = "Rekordi yt: 9 nga 13 të shpëtuar."; U.vazhdo = "Kati 12"; U.niseT = "Fillo nga e para"; E.ec(7.0); E.foto(n) }
        "vesht" -> { E.shtyp("vsh"); E.foto(n); U.mbyll() }
        "dita" -> { E.shtyp("dit"); E.foto(n); U.mbyll() }
        "dita2" -> { U.dtt = "27 dhjetor"; U.dtp = "9 nga 13 të shpëtuar, dera 84%."; U.dtk = "111011110111110111111010"; U.dtm = "Loja e re vjen nesër. Ke luajtur 3 ditë rresht."; U.dts = "Dërgoja shokëve"; U.dtn = "Luaje prapë, pa rezultat"; U.dtnGo = false; U.hap(Dg.DITA); E.foto(n); U.mbyll() }
        "shenjat" -> { E.shtyp("shb"); E.foto(n); U.mbyll() }
        "prova" -> { E.shtyp("test"); E.foto(n); U.mbyll() }
        "autoret" -> { E.shtyp("cr"); E.foto(n); U.mbyll() }
        "dera" -> { L.begin(test = "zekri"); println("  gati " + E.derisa { U.akte }); E.ec(.5); E.foto(n); E.shtyp("ps"); println("  pauza ${U.dg}"); E.foto("pauza"); E.shtyp("pda"); E.derisa(20.0) { U.menu && !U.err } }
        "titra" -> { L.begin(test = "zekri"); E.derisa { U.akte }; E.shtyp("ask"); E.derisa(10.0) { U.titraPo && U.kush != "Ti" }; E.ec(.6); E.foto(n); E.derisa(30.0) { U.akte && !U.let.jo }; E.shtyp("let"); E.derisa(30.0) { U.titraPo && U.kush == "Zekri" }; E.ec(1.0); E.foto("titra2"); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "shty" -> { L.begin(test = "z5"); println("  gati " + E.derisa { U.akte || U.push }); E.derisa(60.0) { val c = L.cur; if (U.akte && !U.shut.jo && c != null && c.root.position.z > -2.4) L.act.shut?.invoke(); U.push }; E.ec(.4); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "trupi" -> { L.begin(test = "fsheh"); E.derisa { U.akte && U.trup }; E.V.vizato(KanDesk(BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB_PRE))); E.V.poshte(1, E.iw * .5, E.ih * .3); var i = 0; E.derisa(40.0) { i++; E.V.leviz(1, E.iw * (.5 + .24 * sin(i * .06)), E.ih * (.25 + .4 * abs(sin(i * .013)))); U.trupT.isNotEmpty() }; E.foto(n); E.V.lart(1, .0, .0, true); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "kolla" -> { L.begin(test = "kolla"); println("  gati " + E.derisa { U.zgj != null }); E.ec(.6); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "dalja" -> { L.begin(test = "dalja"); println("  gati " + E.derisa { U.zgj?.dal == true }); E.ec(2.0); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "jehona" -> { L.begin(test = "zeri"); println("  gati " + E.derisa { U.zgj != null && U.krt != null }); E.ec(.4); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "terr" -> { L.begin(test = "terr"); println("  gati " + E.derisa { U.drita != null }); E.ec(2.5); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "plot" -> { L.begin(test = "plot"); E.derisa { U.akte && !U.let.jo }; E.shtyp("let"); println("  gati " + E.derisa(20.0) { U.dg == Dg.FLETA }); U.flete?.let { f -> E.shtyp("p_" + f.L[1].id) }; E.foto(n); U.mbyll(); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "lifti" -> { L.begin(test = "plot"); E.derisa { U.akte }; L.G.kuti = 1; E.shtyp("lif"); println("  fleta ${U.dg}"); U.flete?.let { f -> E.shtyp("p_" + f.L[0].id) }; E.foto(n); U.mbyll(); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "shenja" -> { L.begin(test = "zekri"); E.derisa { U.akte }; U.shenja = "Veshi i mirë"; U.shenjaPo = true; U.kuti0(L); E.ec(.4); E.foto(n); U.shenjaPo = false; L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "humb", "fit", "ditaf" -> { L.G = Gj().also { g -> g.deck = ArrayList(); g.i = if (n == "humb") 9 else 24; g.saved = listOf("arberi", "drita", "zekri", "esati", "linda", "strategi", "xhaviti").filter { it in H }; g.lost = 2; g.killed = if (n == "humb") 3 else 8; g.hp = 78.0; g.floor = if (n == "humb") 15 else 0; g.h = "1111011111"; if (n == "humb") { g.cp = null }; g.fit = listOf("dera90") ; if (n == "ditaf") { g.dita = "2026-12-27"; g.h = "111101111011111101111011" } }; U.menu = false; leshoje { L.over(n != "humb", if (n == "humb") "Zombi i çalë hyri para se të mbyllej dera." else "", if (n == "humb") "hyri" else "mire", if (n == "humb") kat('B', "z1") else null) }; println("  gati " + E.derisa(120.0) { U.fundi }); E.ec(2.0); E.foto(n); println("  ${U.et} | ${U.ew} | ${U.ef} | ${U.esh}"); E.shtyp("mny"); E.derisa(20.0) { U.menu && !U.err } }
        else -> println("s'ka $n") } } catch (e: Throwable) { println("GABIM te $n: $e"); e.printStackTrace() }
        println("$n ${(System.nanoTime() - t0) / 1000000} ms, vizatimi ${E.koheV / 1000000} ms, menu ${U.menu}") }
    System.exit(0) }
private fun Pamja.kuti0(L: Loja) { L.G.kuti = 2; kuti = 2; bat = 21 }
