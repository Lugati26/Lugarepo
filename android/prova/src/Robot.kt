// Robot që e luan lojën native pa ekran: robot <strategjia> <lojëra> <x|vazhdo> <lehte|normal|nata> [fara] ; strategjitë: mire, mbyll, hap, vone, rastesi, kap, lere, shero, flete
package lugati.prova

import lugati.*
import lugati.bota.*
import lugati.gl.*
import lugati.loja.*
import lugati.m3.*
import lugati.njeri.*
import lugati.ui.*
import java.io.File
import java.lang.reflect.Proxy

/** kartelë grafike e zbrazët: numëron vetëm çka mbetet pa u liruar */
class GlBosh { @JvmField val gjalle = HashMap<String, HashSet<Int>>(); private var n = 0
    val gl = Proxy.newProxyInstance(Gl::class.java.classLoader, arrayOf(Gl::class.java)) { _, m, a -> val e = m.name
        if (e.startsWith("gen") && e != "generateMipmap") { val i = ++n; gjalle.getOrPut(e.substring(3)) { HashSet() }.add(i); i } else if (e.startsWith("delete")) { gjalle[e.substring(6)]?.remove(a[0] as Int); null } else when (m.returnType) { Int::class.java -> if (e == "getError") 0 else if (e == "program") ++n else 1; Boolean::class.java -> true; String::class.java -> "bosh"; else -> null } } as Gl
    fun sa() = gjalle.entries.filter { it.value.isNotEmpty() }.joinToString(" ") { it.key + " " + it.value.size } }

lateinit var GB: GlBosh; private val BOSH = Foto(4, 4, java.nio.ByteBuffer.allocateDirect(64))
/** pajisje pa foto: teksturat janë 4x4, tabelat s'vizatojnë asgjë */
class PlatBosh(d: File, val q: PlatDesk = PlatDesk(d)) : Platforma by q { override fun foto(b: ByteArray, maxW: Int) = Foto(4, 4, java.nio.ByteBuffer.allocateDirect(64)); private val kn = Proxy.newProxyInstance(Tabele::class.java.classLoader, arrayOf(Tabele::class.java)) { _, m, _ -> if (m.name == "foto") Foto(4, 4, java.nio.ByteBuffer.allocateDirect(64)) else null } as Tabele; override fun tabele(w: Int, h: Int) = kn }
val gabimet = ArrayList<String>()
fun lojaBosh(low: Boolean = true): Loja { GB = GlBosh(); val b = PlatBosh(File(System.getProperty("asete"))); PL = b.q; P = b; UI.gjereF = { t, _, m -> t.length * m * .45 }; Bota.shpejt = true; lugati.njeri.Q.low = low; Koha.gabim = { e -> gabimet.add(e.toString() + " @ " + e.stackTrace.filter { "lugati" in it.className }.take(5).joinToString(" < ") { it.fileName + ":" + it.lineNumber }) }
    val W = Bota(GB.gl, low); W.iw = 390.0; W.ih = 844.0; W.dpr = 2.0; W.size(); W.skip = true; val L = Loja(W, lugati.ze.Zeri(null), Pamja()); val p = nis { L.nise() }; var n = 0; while (!p.perfundoi && n++ < 20000) hapi(L, .05); prit(p); return L }
/** një kuadër: ora ecën vetëm kur s'ka punë në sfond */
fun hapi(L: Loja, dt: Double) { while (PL.punet.get() > 0) { Koha.puno(Koha.tani); if (PL.punet.get() > 0) Thread.sleep(0, 200000) }; Koha.puno(Koha.tani + dt * 1000); L.frame(dt) }

class Rez(val st: String) { val kate = ArrayList<String>(); var t = .0; var jam = 0; var fund = "PA MBARUAR"; val gab = LinkedHashSet<String>(); var zg = 0; var plot = 0; var kthyer = 0; val jh = ArrayList<String>(); val kor = LinkedHashMap<Int, String>(); var emrat = ""; var flk = ""; var dl = 0; var ms = 0L; var mem = ""; val tekste = LinkedHashSet<String>() }

fun robot(L: Loja, st: String, extra: String, vesht: String, r: java.util.Random, dita: String? = null, nga: (() -> Unit)? = null, maxT: Double = 4000.0): Rez {
    val U = L.U; val W = L.W; val o = Rez(st); val T0 = System.nanoTime(); fun rd() = r.nextDouble()
    shkruaj("lugatiV", vesht); if (dita == null) P.ruaj("zbritjaCP", null)
    if (nga != null) nga() else leshoje { L.start(false, null, dita) }; repeat(12) { hapi(L, .05) }; var i = -1; var dec = ""; var f = 0; var nearT = .0; var cont = 0; var flN: String? = null; var fk = HashSet<String>(); var zt = .0; var jpI = -1; var jpN = 0; var krI = -1; var krMd = 99.0; var krP = .0; var krR = false; val eR = HashMap<Kat, Double>(); val ePy = HashMap<Kat, Int>(); var nis = false
    fun pr(id: String) = U.zgj!!.zgjedh(id)
    while (o.t < maxT) { hapi(L, .05); o.t += .05; f++; val G = L.G; U.dg?.let { if (it != Dg.FLETA) o.gab.add("dialog $it") }; if (U.tipPo) o.tekste.add("T " + U.tip); if (U.titraPo) o.tekste.add("S " + (U.kush ?: "") + ": " + U.titra)
        for (p in listOfNotNull(L.cur) + L.shok + L.ins) if (p.root.position.x.isNaN() || p.root.position.z.isNaN()) o.gab.add("$i NaN ${p.id}")
        if (G.deck.isEmpty() || G.floor == null) continue
        val fl = U.flete
        if (U.dg == Dg.FLETA && fl != null && flN != null) { val x = flN!!; fl.prek(x); val k = fl.bt.firstOrNull { it.k == "ndihma" && it.po(fl.z) } ?: fl.bt.firstOrNull { it.k == "nxirr" }; o.flk += " " + x + ":" + k?.t?.invoke(fl.z); fk.add(x); flN = null; if (k != null) fl.mbyll(k.k, fl.z) else U.mbyll(); continue }
        if (st == "flete" && U.akte && U.dg == null) { val x = G.saved.firstOrNull { G.inf[it] != null && it !in fk }; if (x != null) { flN = x; L.lifti(); continue } }
        if (U.dg == Dg.FLETA && fl != null) { o.plot++; val N = fl.L.filter { !it.jo }.shuffled(r); val b = fl.bt.firstOrNull { it.k == "dil" }; for (x in N) { if (b == null || b.po(fl.z)) break; fl.prek(x.id) }; if (rd() < .12 || b == null || !b.po(fl.z)) { o.kthyer++; U.mbyll() } else fl.mbyll(b.k, fl.z); dec = ""; nearT = .2; continue }
        if (U.fundi) { o.emrat = U.emrat.joinToString(" / ") + " || shëruar ${G.sher.size} nxjerrë ${G.nxj.size} brenda ${G.inf.size} bat ${Math.round(G.bat)} kuti ${G.kuti} h ${G.h} | ${U.ef} ${U.esh ?: ""} | ${U.ktr ?: ""} ${U.ktrT ?: ""}"; o.fund = "${U.et} | ${U.ew} | ${U.es}/${U.el}/${U.ek}"; repeat(30) { hapi(L, .05) }; if (extra == "vazhdo" && U.prape != null && cont < 6) { cont++; o.kate.add("VAZHDO " + U.prape); L.begin(true); i = -1; repeat(12) { hapi(L, .05) }; continue }; break }
        if (U.menu && nis) { o.fund = "MENU"; break }; if (G.on) nis = true
        if (G.i != i && G.i < 24) { i = G.i; val sv = G.saved; val sh = G.shk.map { it.id }; val nd = G.deck.drop(i).filter { it.k in "HFM" && !it.again }.map { it.id }; if (sv.toSet().size != sv.size) o.gab.add("$i DYFISH $sv"); for (x in sh) if (x in sv) o.gab.add("$i NË LIFT DHE SHKALLË $x"); for (x in nd) if (x in sv || x in sh) o.gab.add("$i PRAPË PO VJEN $x"); if (nd.toSet().size != nd.size) o.gab.add("$i DY HERË NË RADHË $nd")
            val e = G.deck[i]; dec = ""; nearT = .0; o.kate.add("$i${e.k}${if (e.dr) "~" else ""}${if (e.kl != 0) "k" else ""} ${e.id}${if (e.s2) "*" else ""}${if (e.again) "+" else ""} hp${Math.round(G.hp)} sh${G.saved.size} in${L.ins.size} shk${G.shk.size}") }
        if (G.i > 23) continue; val e = G.deck[G.i]; val Z_ = U.zgj
        if (Z_ != null && Z_.dal) { val K = L.KR; val s = K.st; val cu = L.cur ?: continue; val d = W.pos.z - cu.root.position.z; if (krI != i) { krI = i; krMd = 99.0; krP = .5 + rd() * .7; krR = rd() < .5 }; krMd = minOf(krMd, d); o.kor[i] = "${e.z} marrë ${K.R.count { it.m }} koha %.1f/%.0f afër %.1f".format(s?.t ?: .0, s?.T ?: .0, krMd)
            krP -= .05; if (krP > 0 || s == null || s.mk > 0) continue; val M = K.R.filter { !it.m }; if (st == "vone") continue; if (st == "mbyll") { pr("kthehu"); krP = 9.0; continue }; if (st == "rastesi") { val B = Z_.L.filter { !it.jo }; pr(B[r.nextInt(B.size)].id); krP = .4 + rd() * 2; continue }
            if (K.qel != null) continue; krP = .3 + rd() * .8; val mj = if (st == "mire") M.isNotEmpty() && d > 4.6 else if (st == "hap") M.isNotEmpty() else M.size == 3; if (!mj) { pr("kthehu"); continue }; pr((if (krR && st == "mire") M.minByOrNull { it.z } else M.maxByOrNull { it.z })!!.k); continue }
        if (Z_ != null) { zt += .05; if (zt > .8 && Z_.L.isNotEmpty()) { zt = .0; o.zg++; val I = G.inf; val B = Z_.L; val keq = G.saved.any { (I[it]?.st ?: 0) > 0 }; fun h(k: String) = B.firstOrNull { it.id == k }
                if (h("hap") != null && h("jo") != null) { val z = L.JH.z!!; if (jpI != i) { jpI = i; jpN = 0 }; if (st == "vone") continue; val k = if (st == "rastesi") B[r.nextInt(B.size)] else if (jpN < (if (st == "mire") 3 else 1) && h("pyet") != null && st != "hap" && st != "mbyll") h("pyet") else if (st == "hap") h("hap") else if (st == "mbyll") h("jo") else if (z.t == 1) h("hap") else h("jo"); jpN++; if (k!!.id != "pyet") o.jh.add("$i ${z.id} ${z.ku}${if (z.t == 1) " i vërtetë" else " i rremë"} -> ${k.id}"); pr(k.id); continue }
                val k = if (st == "rastesi") B[r.nextInt(B.size)] else if (st == "hap" || st == "lere" || st == "flete") h("lere") else if (st == "shero") h("pyet") ?: h("ndihma") ?: h("lere") else h("pyet") ?: (if (keq) h("ndihma") ?: h("nxirr") else h("lere")); if (k != null) pr(k.id) }; continue }
        if (U.push) { if (dec != "push") { dec = "push"; o.jam++ }; if (f % 4 == 0 && !(st == "kap" && G.i > 15)) L.act.push?.invoke(); continue }
        if (U.drita != null && (st == "rastesi" || st == "shero") && rd() < .004) { L.TR.drita(); o.dl++ }
        if (!U.akte) { nearT = .0; continue }; nearT += .05; val a = L.act
        if (e.dr && !U.ask.jo && U.ask.ka && (st == "mire" || st == "rastesi") && nearT > .3 && (ePy[e] ?: 0) < 2) { ePy[e] = (ePy[e] ?: 0) + 1; a.ask?.invoke() } else if (st == "mire" && !U.ask.jo && U.ask.ka && nearT < 6 && rd() < .02) a.ask?.invoke()
        if (st == "mire" && L.D.p != null && !L.D.shtypur && nearT > 1) { L.prek(W.iw * (.35 + rd() * .3), W.ih * (.2 + rd() * .6)) } else if (L.D.shtypur && f % 10 == 0) L.aim(W.iw * (.35 + rd() * .3), W.ih * (.2 + rd() * .6))
        fun er() = eR.getOrPut(e) { rd() }
        val inf = if (e.k == 'J') L.JH.z!!.t != 1 else e.k != 'H' && !(e.k == 'F' && (er() > .3 || st == "lere" || st == "flete")); var w = if (inf) "shut" else "let"; var dl = if (inf) (if (e.k == 'B') .5 else 1.0) else 1.0; if (st == "mbyll") w = "shut"; if (st == "hap") w = "let"; if (st == "vone") dl = if (e.k == 'B') 3.0 else 1e9; if (st == "rastesi") { w = if (er() < .25) (if (inf) "let" else "shut") else w; dl = if (e.k == 'B') 1 + er() * 2.4 else 3.0 }
        if (e.k == 'B' || !U.let.ka) w = "shut"; if (st == "kap") { val cu = L.cur; if (e.k == 'H') w = if (G.i % 3 != 0) "let" else "shut" else if (e.k == 'M') { if (!(!L.near && nearT > 1 && !U.ask.ka)) continue; dl = .7 } else if (cu == null || cu.root.position.z < (if (e.id == "z3") -1.9 else -2.9)) continue else dl = .0 }
        val b = if (w == "let") U.let else U.shut; if (!b.jo && b.ka && nearT > dl) { (if (w == "let") a.let else a.shut)?.invoke(); nearT = if (w == "let" && G.saved.size >= L.vend()) -1.0 else -99.0 } }
    o.ms = (System.nanoTime() - T0) / 1000000; o.mem = GB.sa() + " lëvizje ${L.movers.size}"; return o }

fun shkruajRez(o: Rez, gj: Boolean) { println("${o.st} | ${o.fund} | koha ${Math.round(o.t)} s (${o.ms} ms) | kapje dere ${o.jam} | ${o.mem}"); if (o.gab.isNotEmpty()) println("   GABIM " + o.gab.take(6).joinToString(" ; ")); if (!gj) return; if (o.kor.isNotEmpty()) println("   korridori: " + o.kor.entries.joinToString(", ") { "${it.key} ${it.value}" }); if (o.jh.isNotEmpty() || o.dl > 0) println("   jehona: ${o.jh.joinToString(", ")} | drita ${o.dl}"); println("   vendime në lift ${o.zg} fleta ${o.flk} zgjodhi ${o.plot} kthyer ${o.kthyer} | ${o.emrat}\n   ${o.kate.joinToString(" ; ")}") }

fun robotProva(a: List<String>) {
    val st = a.getOrNull(0) ?: "mire"; val n = a.getOrNull(1)?.toInt() ?: 1; val ex = a.getOrNull(2) ?: "x"; val ve = a.getOrNull(3) ?: "normal"; val fr = a.getOrNull(4)?.toLong() ?: 1L; val gj = System.getProperty("shkurt") == null; val lim = (System.getProperty("sek") ?: "70").toDouble(); val T0 = System.nanoTime()
    R.g.setSeed(fr); val L = lojaBosh(); println("gati ${(System.nanoTime() - T0) / 1000000} ms, " + GB.sa()); val r = java.util.Random(fr); val T = LinkedHashSet<String>()
    if (ex == "skena") for (t in st.split(',')) { for (k in 0 until n) { val o = robot(L, "mire", "x", ve, r, null, { leshoje { L.start(false, t) } }, 400.0); o.tekste.forEach { T.add(it) }; println("$t: ${o.fund} koha ${Math.round(o.t)} s (${o.ms} ms) ${o.kate} ${o.mem}" + (if (o.gab.isNotEmpty()) " GABIM " + o.gab.take(5) else "")) } }
    else for (k in 0 until n) { if ((System.nanoTime() - T0) / 1e9 > lim) break; val o = robot(L, st, ex, ve, r, System.getProperty("dita")); T.addAll(o.tekste); shkruajRez(o, gj) }
    System.getProperty("tekste")?.let { f -> File(f).writeText(T.joinToString("\n")) }
    if (gabimet.isNotEmpty()) { println("GABIME ${gabimet.size}:"); gabimet.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(10).forEach { println("  ${it.value}x ${it.key}") } }; System.exit(0) }
