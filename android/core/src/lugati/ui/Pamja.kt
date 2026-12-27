// Gjendja e ndërfaqes: çka duhet të shihet mbi lojën. Loja i ndërron vlerat, vizatimi (Vizato.kt) i lexon.
package lugati.ui

import kotlin.math.*

/** buton me tekst, i dukshëm ose i fikur */
class Bt(@JvmField var t: String = "", @JvmField var ka: Boolean = false, @JvmField var jo: Boolean = false)
/** një zgjedhje e shpejtë: çelësi, teksti, rreshti i vogël, a është e kuqe */
class Zgj(@JvmField val id: String, @JvmField var t: String, @JvmField val vogel: String? = null, @JvmField val kq: Boolean = false) { @JvmField var jo = false; @JvmField var po = false }
class Zgjedhjet(@JvmField val L: List<Zgj>, @JvmField val zgjedh: (String) -> Unit) { /** sa kohë ka mbetur, 0 deri 100 */ @JvmField var k = 100.0; @JvmField var dal = false; @JvmField var ngut = false; @JvmField var af = false }
/** kartela e atij që flet prapa derës */
class Kartele(@JvmField val id: String, @JvmField val emri: String, @JvmField val kush: String?, @JvmField val kq: Boolean, @JvmField val rreshti: String)
/** një person te fleta: rreshtat shtesë janë [ngjyra, teksti] */
class Person(@JvmField val id: String, @JvmField val rr: List<Pair<String, String>>, @JvmField val jo: Boolean = false)
class BtF(@JvmField val k: String, @JvmField val kq: Boolean, @JvmField val po: (List<String>) -> Boolean, @JvmField val t: (List<String>) -> String)
/** fleta e njerëzve në lift */
class Fleta(@JvmField val t: String, @JvmField val p: String?, @JvmField val L: List<Person>, @JvmField val n: Int, @JvmField val bt: List<BtF>, @JvmField val x: String, @JvmField val mbyll: (String?, List<String>) -> Unit) { @JvmField var z: List<String> = emptyList()
    fun prek(id: String) { z = if (id in z) z - id else (z + id).takeLast(n) } }

enum class Dg { PAUZA, VESHT, DITA, SHENJAT, FLETA, PROVA, AUTORET }
class Rresht(@JvmField val t: String, @JvmField val d: String, @JvmField val po: Boolean)

class Pamja {
    // ---------- shtresat
    @JvmField var err = false; @JvmField var hud = false; @JvmField var menu = false; @JvmField var fundi = false
    /** te skena e fundit shihen vetëm titrat */
    @JvmField var vetemTitra = false
    // ---------- gjatë lojës
    @JvmField var kat = ""; @JvmField var brenda = 0; @JvmField var vende = 6; @JvmField var plot = false; @JvmField var hp = 100.0; @JvmField var bat = 100; @JvmField var kuti = 0
    /** "Fike dritën" kur s'ka rrymë */
    @JvmField var drita: String? = null
    @JvmField val ask = Bt("Kush je ti?"); @JvmField val let = Bt("Lëre brenda"); @JvmField val shut = Bt("Mbylle derën"); @JvmField var akte = false
    @JvmField var zgj: Zgjedhjet? = null
    @JvmField var push = false; @JvmField var pushT = "SHTYJE DERËN!"; @JvmField var rf = .0
    @JvmField var tip = ""; @JvmField var tipPo = false; @JvmField var tipT = .0
    @JvmField var kush: String? = null; @JvmField var titra = ""; @JvmField var titraPo = false; @JvmField var titraT = .0
    @JvmField var krt: Kartele? = null
    /** trupi që kontrollohet me dritë: sa është parë secila pjesë, dhe ku u gjet diçka */
    @JvmField var trup = false; @JvmField val pj = HashMap<String, Double>(); @JvmField val pjK = HashSet<String>(); @JvmField var trupT = ""
    @JvmField var shenja: String? = null; @JvmField var shenjaPo = false
    // ---------- ekrani i fundit
    @JvmField var et = ""; @JvmField var ew = ""; @JvmField var es = 0; @JvmField var esl = ""; @JvmField var el = 0; @JvmField var ek = 0; @JvmField var emrat: List<String> = emptyList(); @JvmField var fitoi = false
    @JvmField var prape: String? = null; @JvmField var ktr: String? = null; @JvmField var ktrT: String? = null; @JvmField var ef = ""; @JvmField var esh: String? = null; @JvmField var dergo: String? = null; @JvmField var ere = true
    // ---------- menyja
    @JvmField var vazhdo: String? = null; @JvmField var nise: String? = null; @JvmField var niseT = "Nise liftin"; @JvmField var ngarkon: String? = "Po ngarkohet…"; @JvmField var ngark = .0; @JvmField var rekord = ""; @JvmField var vesht = "normal"; @JvmField var veshtN = "Normal"; @JvmField var ditaT = ""; @JvmField var zeri = true
    // ---------- dialogu i hapur
    @JvmField var dg: Dg? = null; @JvmField var pauzaT = ""; @JvmField var flete: Fleta? = null; @JvmField var kurMbyllet: (() -> Unit)? = null
    @JvmField var sh1 = ""; @JvmField var sh2 = ""; @JvmField var shL: List<Rresht> = emptyList(); @JvmField var fnL: List<Rresht> = emptyList()
    @JvmField var dtt = ""; @JvmField var dtp = ""; @JvmField var dtk: String? = null; @JvmField var dtm: String? = null; @JvmField var dts: String? = null; @JvmField var dtn = ""; @JvmField var dtnGo = true
    /** hap ose mbyll një dialog; mbyllja lajmëron atë që e hapi */
    fun hap(d: Dg) { dg = d }
    fun mbyll() { dg = null; val f = kurMbyllet; kurMbyllet = null; f?.invoke() }
}
