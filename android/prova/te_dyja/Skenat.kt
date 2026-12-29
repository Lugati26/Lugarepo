// Skenat e pamjes: çdo dritare e lojës hapet njësoj në kompjuter dhe brenda aplikacionit të provës.
package lugati.prova

import lugati.*
import lugati.bota.*
import lugati.loja.*
import lugati.m3.*
import lugati.njeri.Json
import lugati.njeri.obj
import lugati.ui.*
import kotlin.math.*

abstract class Ekran(@JvmField val L: Loja, @JvmField val V: Vizato) {
    @JvmField val W = L.W; @JvmField val U = L.U; @JvmField var koheV = 0L
    val iw get() = V.iw
    val ih get() = V.ih
    abstract fun hapi(dt: Double = .05)
    abstract fun foto(n: String)
    /** letër që nuk ruhet: vetëm sa për t'i ditur zonat e prekjes */
    abstract fun leter(): Kanavace
    fun ec(sek: Double) { W.skip = true; var t = .0; while (t < sek) { hapi(); t += .05 }; W.skip = false }
    fun derisa(max: Double = 60.0, f: () -> Boolean): Boolean { W.skip = true; var t = .0; while (!f() && t < max) { hapi(); t += .05 }; W.skip = false; return f() }
    fun zonat(n: String) { for (z in V.Z) if (z.f != null && (z.w < 40 || z.h < 40)) println("  $n: zonë e vogël ${z.id} ${z.w.toInt()}x${z.h.toInt()}"); for (z in V.Z) if (z.f != null && z.id !in listOf("sfondi") && (z.x < -1 || z.x + z.w > iw + 1)) println("  $n: jashtë ekranit ${z.id}") }
    /** shtyp butonin me këtë emër */
    fun shtyp(id: String): Boolean { V.vizato(leter()); val z = V.Z.lastOrNull { it.id == id }; if (z?.f == null) return false; val x = z.x + z.w / 2; val y = z.y + z.h / 2; if (V.Z.last { it.brenda(x, y) } !== z) { println("  $id është i mbuluar nga ${V.Z.last { it.brenda(x, y) }.id}"); return false }; V.poshte(1, x, y); hapi(.02); V.lart(1, x, y); hapi(.02); return true }
}
private fun println(s: String) = Mjedisi.shkruaj(s)

fun skenat(E: Ekran, a: List<String>) { val L = E.L; val U = E.U; val W = E.W; val G = { L.G }
    for (n in a) { val t0 = System.nanoTime(); try { when (n) {
        "menu0" -> {}
        "menu" -> { E.derisa(30.0) { E.V.K.gati() }; E.ec(9.0); E.foto(n) }
        "menuv" -> { shkruaj("zbritja2", "{\"n\":9,\"w\":1}"); shkruaj("zbritjaCP", G().also { it.i = 12 }.let { null }); E.L.U.rekord = "Rekordi yt: 9 nga 14 të shpëtuar."; U.vazhdo = "Kati 12"; U.niseT = "Fillo nga e para"; E.ec(7.0); E.foto(n) }
        "vesht" -> { E.shtyp("vsh"); E.foto(n); U.mbyll() }
        "dita" -> { E.shtyp("dit"); E.foto(n); U.mbyll() }
        "dita2" -> { U.dtt = "27 dhjetor"; U.dtp = "9 nga 14 të shpëtuar, dera 84%."; U.dtk = "111011110111110111111010"; U.dtm = "Loja e re vjen nesër. Ke luajtur 3 ditë rresht."; U.dts = "Dërgoja shokëve"; U.dtn = "Luaje prapë, pa rezultat"; U.dtnGo = false; U.hap(Dg.DITA); E.foto(n); U.mbyll() }
        "shenjat" -> { E.shtyp("shb"); E.foto(n); U.mbyll() }
        "prova" -> { E.shtyp("test"); E.foto(n); U.mbyll() }
        "autoret" -> { E.shtyp("cr"); E.foto(n); U.mbyll() }
        "dera" -> { L.begin(test = "zekri"); println("  gati " + E.derisa { U.akte }); E.ec(.5); E.foto(n); E.shtyp("ps"); println("  pauza ${U.dg}"); E.foto("pauza"); E.shtyp("pda"); E.derisa(20.0) { U.menu && !U.err } }
        "titra" -> { L.begin(test = "zekri"); E.derisa { U.akte }; E.shtyp("ask"); E.derisa(10.0) { U.titraPo && U.kush != "Ti" }; E.ec(.6); E.foto(n); E.derisa(30.0) { U.akte && !U.let.jo }; E.shtyp("let"); E.derisa(30.0) { U.titraPo && U.kush == "Zekri" }; E.ec(1.0); E.foto("titra2"); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "shty" -> { L.begin(test = "z5"); println("  gati " + E.derisa { U.akte || U.push }); E.derisa(60.0) { val c = L.cur; if (U.akte && !U.shut.jo && c != null && c.root.position.z > -2.4) L.act.shut?.invoke(); U.push }; E.ec(.4); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "trupi" -> { L.begin(test = "fsheh"); E.derisa { U.akte && U.trup }; E.V.vizato(E.leter()); E.V.poshte(1, E.iw * .5, E.ih * .3); var i = 0; E.derisa(40.0) { i++; E.V.leviz(1, E.iw * (.5 + .24 * sin(i * .06)), E.ih * (.25 + .4 * abs(sin(i * .013)))); U.trupT.isNotEmpty() }; E.foto(n); E.V.lart(1, .0, .0, true); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "kolla" -> { L.begin(test = "kolla"); println("  gati " + E.derisa { U.zgj != null }); E.ec(.6); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "dalja" -> { L.begin(test = "dalja"); println("  gati " + E.derisa { U.zgj?.dal == true }); E.ec(2.0); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "jehona" -> { L.begin(test = "zeri"); println("  gati " + E.derisa { U.zgj != null && U.krt != null }); E.ec(.4); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "terr" -> { L.begin(test = "terr"); println("  gati " + E.derisa { U.drita != null }); E.ec(2.5); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "plot" -> { L.begin(test = "plot"); E.derisa { U.akte && !U.let.jo }; E.shtyp("let"); println("  gati " + E.derisa(20.0) { U.dg == Dg.FLETA }); U.flete?.let { f -> E.shtyp("p_" + f.L[1].id) }; E.foto(n); U.mbyll(); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "lifti" -> { L.begin(test = "plot"); E.derisa { U.akte }; L.G.kuti = 1; E.shtyp("lif"); println("  fleta ${U.dg}"); U.flete?.let { f -> E.shtyp("p_" + f.L[0].id) }; E.foto(n); U.mbyll(); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "shenja" -> { L.begin(test = "zekri"); E.derisa { U.akte }; U.shenja = "Veshi i mirë"; U.shenjaPo = true; U.kuti0(L); E.ec(.4); E.foto(n); U.shenjaPo = false; L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "strategi1" -> { L.begin(test = "strategi"); println("  gati " + E.derisa { (L.cur?.tel?.k ?: 9.0) < .02 }); E.ec(.6); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "cima" -> { for (b in listOf("let", "shut")) { L.begin(test = "cima"); println("  gati " + E.derisa { (L.cur?.root?.position?.z ?: -99.0) > -4.2 }); E.foto("cima_${b}1"); println("  te dera " + E.derisa(30.0) { (L.cur?.root?.position?.z ?: -99.0) > -1.2 }); E.ec(1.5); E.foto("cima_${b}2"); E.shtyp(b); E.ec(3.0); E.foto("cima_${b}3"); if (b == "let") { /* zëri ka orën e vet: pritet me kohë të vërtetë */ val t0 = System.nanoTime(); while ((System.nanoTime() - t0) / 1e9 < 90 && !(U.menu && !U.err)) { val h = System.nanoTime(); E.hapi(); Thread.sleep(max(0L, 50 - (System.nanoTime() - h) / 1000000)) }; println("  zëri mbaroi pas ${(System.nanoTime() - t0) / 1000000} ms, menyja ${U.menu}") }; println("  menyja " + E.derisa(40.0) { U.menu && !U.err }) } }
        // Strategi me dy fëmijët: ardhja, dera, lifti; pastaj dera e mbyllur
        "femijet", "femijet2" -> { val T = if (n == "femijet") listOf(1.5, 4.2, 7.9, 9.5, 13.2) else listOf(3.2, 9.0); fun kush() = L.cur ?: L.ins.lastOrNull { it.id == "strategi" }
            fun zeri(mx: Double, f: () -> Boolean): Boolean { W.skip = true; val t0 = System.nanoTime(); var t = .0; while (!f()) { val h = System.nanoTime(); E.hapi(); t += .05; val vet = kush()?.sp?.l?.now != null; if (vet) Thread.sleep(max(0L, 50 - (System.nanoTime() - h) / 1000000)); if ((if (vet) (System.nanoTime() - t0) / 1e9 else t) > mx) { W.skip = false; return false } }; W.skip = false; return true }
            L.begin(test = "s4"); println("  gati " + E.derisa { U.akte }); for (t in T) { println("  $t " + zeri(150.0) { (kush()?.sp?.t ?: -1.0) >= t }); E.foto("${n}_$t") }
            println("  te dera " + E.derisa(20.0) { L.near }); E.ec(.4); E.foto("${n}_dera"); E.shtyp(if (n == "femijet") "let" else "shut")
            if (n == "femijet") { for (t in listOf(1.0, 2.0, 3.2, 4.6)) { E.ec(if (t < 1.1) 1.0 else if (t < 4) 1.1 else 1.4); E.foto("${n}_hyn$t") }; for (t in listOf(19.0, 21.8, 25.4, 28.3, 31.0)) { println("  lifti $t " + zeri(200.0) { (kush()?.sp?.t ?: 99.0) >= t }); E.ec(.0); E.foto("${n}_lift$t") }; println("  zëri mbaroi " + zeri(20.0) { kush()?.sp == null }); for ((t, m) in listOf(.35 to "gishti", 1.2 to "ulet", .8 to "veshet", .7 to "shikohen", 1.3 to "dera")) { E.ec(t); E.foto("${n}_fund_$m") } } else { E.ec(.5); E.foto("${n}_mbyll"); E.ec(1.6); E.foto("${n}_mbyll2") }
            println("  menyja " + zeri(200.0) { U.menu && !U.err }) }
        // lifti plot: Strategi zbret me fëmijët nga shkallët
        "shkalle" -> { L.begin(test = "plot"); println("  gati " + E.derisa { U.akte && !U.let.jo }); L.G.deck = L.G.deck.mapIndexed { i, e -> if (i == 2) Kat('H', "strategi").also { it.s2 = 2 } else if (e.id == "strategi") Kat('H', "arberi") else e }; L.G.saved = L.G.saved.dropLast(1) + "strategi"; E.shtyp("let"); println("  fleta " + E.derisa(20.0) { U.dg == Dg.FLETA }); U.flete?.let { f -> E.shtyp("p_strategi"); E.ec(.3); E.foto("${n}0"); f.mbyll("dil", f.z) }; var i = 0; for (t in listOf(2.6, .8, .8, .8, 1.0)) { E.ec(t); E.foto("$n${++i}") }; println("  titra: ${U.tip} | zbritur ${L.G.shk.map { it.id + it.ok }}"); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "strategi2" -> { L.begin(test = "s3"); println("  gati " + E.derisa { val q = L.ins.firstOrNull { it.id == "strategi" }; (q?.tel?.k ?: 9.0) < .02 && abs(W.yawS) > .4 }); E.ec(.3); E.foto(n); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "grup", "grupf" -> { val g = Gj("normal"); g.i = N0 - 1; g.saved = listOf("roja", "linda", "plaku", "vajza", "strategi"); g.deck = List(N0) { if (it == 3 && n == "grupf") Kat('H', "strategi").also { k -> k.s2 = 2 } else Kat('B', "z1") }; L.G.cp = obj(Json(json(g.mare(g.saved.takeLast(2).map { it to true }))).lexo()); L.begin(at = true)
            fun para() = E.derisa(60.0) { if (U.akte && !U.shut.jo && L.act.shut != null) L.act.shut?.invoke(); if (L.ins.any { it.shtyn }) return@derisa true; false }
            println("  mbajnë derën " + para()); E.ec(.6); E.foto("grup1"); val x = L.ins.firstOrNull { it.id == "strategi" }?.root?.position?.x ?: .0; W.yaw = if (x > 0) -.43 else .43; E.ec(.7); E.foto("grup2"); W.yaw = .0
            println("  dalja " + E.derisa(90.0) { L.act.push?.invoke(); if (U.akte && !U.shut.jo) L.act.shut?.invoke(); W.dawnT > .2 }); println("  grupi " + E.derisa(60.0) { W.calm }); E.ec(3.0); E.foto("grup3"); println("  fundi " + E.derisa(40.0) { U.fundi }); E.ec(1.0); E.foto("grup4"); L.dil(); E.derisa(20.0) { U.menu && !U.err } }
        "humb", "fit", "ditaf" -> { L.G = Gj().also { g -> g.deck = ArrayList(); g.i = if (n == "humb") 9 else 24; g.saved = listOf("arberi", "drita", "zekri", "esati", "linda", "strategi", "xhaviti").filter { it in H }; g.lost = 2; g.killed = if (n == "humb") 3 else 8; g.hp = 78.0; g.floor = if (n == "humb") 15 else 0; g.h = "1111011111"; if (n == "humb") { g.cp = null }; g.fit = listOf("dera90") ; if (n == "ditaf") { g.dita = "2026-12-27"; g.h = "111101111011111101111011" } }; U.menu = false; leshoje { L.over(n != "humb", if (n == "humb") "Zombi i çalë hyri para se të mbyllej dera." else "", if (n == "humb") "hyri" else "mire", if (n == "humb") kat('B', "z1") else null) }; println("  gati " + E.derisa(120.0) { U.fundi }); E.ec(2.0); E.foto(n); println("  ${U.et} | ${U.ew} | ${U.ef} | ${U.esh}"); E.shtyp("mny"); E.derisa(20.0) { U.menu && !U.err } }
        else -> println("s'ka $n") } } catch (e: Throwable) { println("GABIM te $n: $e"); Koha.gabim(e) }
        println("$n ${(System.nanoTime() - t0) / 1000000} ms, vizatimi ${E.koheV / 1000000} ms, menu ${U.menu}") } }
private fun Pamja.kuti0(L: Loja) { L.G.kuti = 2; kuti = 2; bat = 21 }
