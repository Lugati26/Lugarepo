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
fun lojaBosh(low: Boolean = true): Loja { Mjedisi.hapi = ::hapiDesk; Mjedisi.kujtesa = { GB.sa() }; GB = GlBosh(); val b = PlatBosh(File(System.getProperty("asete"))); PL = b.q; P = b; UI.gjereF = { t, _, m -> t.length * m * .45 }; Bota.shpejt = true; lugati.njeri.Q.low = low; Koha.gabim = { e -> gabimet.add(e.toString() + " @ " + e.stackTrace.filter { "lugati" in it.className }.take(5).joinToString(" < ") { it.fileName + ":" + it.lineNumber }) }
    val W = Bota(GB.gl, low); W.iw = 390.0; W.ih = 844.0; W.dpr = 2.0; W.size(); W.skip = true; val L = Loja(W, lugati.ze.Zeri(null), Pamja()); val p = nis { L.nise() }; var n = 0; while (!p.perfundoi && n++ < 20000) hapi(L, .05); prit(p); return L }
/** një kuadër: ora ecën vetëm kur s'ka punë në sfond */
private fun hapiDesk(L: Loja, dt: Double) { while (PL.punet.get() > 0) { Koha.puno(Koha.tani); if (PL.punet.get() > 0) Thread.sleep(0, 200000) }; Koha.puno(Koha.tani + dt * 1000); L.frame(dt) }

fun robotProva(a: List<String>) {
    val st = a.getOrNull(0) ?: "mire"; val n = a.getOrNull(1)?.toInt() ?: 1; val ex = a.getOrNull(2) ?: "x"; val ve = a.getOrNull(3) ?: "normal"; val fr = a.getOrNull(4)?.toLong() ?: 1L; val gj = System.getProperty("shkurt") == null; val lim = (System.getProperty("sek") ?: "70").toDouble(); val T0 = System.nanoTime()
    R.g.setSeed(fr); val L = lojaBosh(); println("gati ${(System.nanoTime() - T0) / 1000000} ms, " + GB.sa()); val r = java.util.Random(fr); val T = LinkedHashSet<String>()
    if (ex == "skena") for (t in st.split(',')) { for (k in 0 until n) { val o = robot(L, "mire", "x", ve, r, null, { leshoje { L.start(false, t) } }, 400.0); o.tekste.forEach { T.add(it) }; println("$t: ${o.fund} koha ${Math.round(o.t)} s (${o.ms} ms) ${o.kate} ${o.mem}" + (if (o.gab.isNotEmpty()) " GABIM " + o.gab.take(5) else "")) } }
    else for (k in 0 until n) { if ((System.nanoTime() - T0) / 1e9 > lim) break; val o = robot(L, st, ex, ve, r, System.getProperty("dita")); T.addAll(o.tekste); shkruajRez(o, gj) }
    System.getProperty("tekste")?.let { f -> File(f).writeText(T.joinToString("\n")) }
    if (gabimet.isNotEmpty()) { println("GABIME ${gabimet.size}:"); gabimet.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(10).forEach { println("  ${it.value}x ${it.key}") } }; System.exit(0) }
