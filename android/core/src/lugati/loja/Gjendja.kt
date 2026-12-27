// Gjendja e një loje dhe ruajtja e saj.
package lugati.loja

import kotlin.math.*

/** i kafshuar brenda liftit: i0 kati ku hyri, st sa ka ndryshuar, di a e di lojtari */
class Inf(@JvmField val i0: Int, @JvmField var st: Int = 0, @JvmField var di: Boolean = false)
/** kush ka zbritur nga shkallët dhe a arriti */
class Zbritur(@JvmField val id: String, @JvmField val i: Int, @JvmField val ok: Boolean)
class Jasht(@JvmField val id: String, @JvmField val i: Int)

/** saved kush është në lift, jashte kush ka mbetur prapa derës, h si shkoi çdo kat, bat bateria, kuti ndihma e parë, nx kush zbret në katin tjetër, sher të shëruarit, nxj të kafshuarit që i nxori lojtari. */
class Gj(@JvmField var ve: String = veshtirsia()) {
    @JvmField var i = 0; @JvmField var saved: List<String> = emptyList(); @JvmField var lost = 0; @JvmField var hp = 100.0; @JvmField var killed = 0; @JvmField var shk: List<Zbritur> = emptyList(); @JvmField var jashte: List<Jasht> = emptyList(); @JvmField var h = ""; @JvmField var pye = 0; @JvmField var bat = 100.0
    @JvmField var kuti = if (ve == "lehte") 1 else 0; @JvmField var inf: MutableMap<String, Inf> = LinkedHashMap(); @JvmField var nx: List<String> = emptyList(); @JvmField var sher: List<String> = emptyList(); @JvmField var nxj: List<String> = emptyList(); @JvmField var fal: List<String> = emptyList(); @JvmField var deck: List<Kat> = emptyList()
    // ---------- gjatë lojës
    @JvmField var test: String? = null; @JvmField var dita: String? = null; @JvmField var ditaM: Dite? = null; /** loja e ruajtur, si tekst */ @JvmField var cp: Map<String, Any?>? = null; /** vende shtesë kur loja vazhdon me më shumë njerëz se sa ka vend */ @JvmField var vp = 0
    @JvmField var floor: Int? = null; @JvmField var on = false; /** a ishte vendimi i mirë */ @JvmField var q = true; /** kate rresht pa asnjë pyetje */ @JvmField var pq = 0; /** e çara e derës */ @JvmField var cara = .0; @JvmField var fit: List<String> = emptyList()
    /** kati ku ngec lifti */ @JvmField var ng = 0; @JvmField var nd = false; /** kush zbret kur lifti është plot */ @JvmField var zb: List<String>? = null; @JvmField var ndih: String? = null; @JvmField var lutur = false; @JvmField var sk = false; /** këshillat që u dhanë një herë */ @JvmField var ksh: Set<String> = emptySet(); @JvmField var rI = -1; @JvmField var rN = 0
    fun keshille(k: String): Boolean { if (k in ksh) return false; ksh = ksh + k; return true }

    fun mare(ins: List<Pair<String, Boolean>>): Map<String, Any?> = linkedMapOf("i" to i, "ve" to ve, "saved" to saved, "lost" to lost, "hp" to hp, "killed" to killed, "shk" to shk.map { mapOf("id" to it.id, "i" to it.i, "ok" to (if (it.ok) 1 else 0)) }, "jashte" to jashte.map { mapOf("id" to it.id, "i" to it.i) }, "h" to h, "pye" to pye, "bat" to bat, "kuti" to kuti,
        "inf" to inf.mapValues { mapOf("i0" to it.value.i0, "st" to it.value.st, "di" to (if (it.value.di) 1 else 0)) }, "nx" to nx, "sher" to sher, "nxj" to nxj, "fal" to fal, "deck" to deck.map { it.mare() }, "pq" to pq, "ng" to ng, "nd" to (if (nd) 1 else 0), "ndih" to ndih, "lutur" to (if (lutur) 1 else 0), "sk" to (if (sk) 1 else 0), "ksh" to ksh.toList(), "ins" to ins.map { listOf(it.first, if (it.second) 1 else 0) })

    companion object {
        private fun n(x: Any?, d: Double = .0) = (x as? Number)?.toDouble() ?: d
        private fun l(x: Any?): List<String> = (x as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        @Suppress("UNCHECKED_CAST") private fun m(x: Any?): Map<String, Any?> = x as? Map<String, Any?> ?: emptyMap()
        fun kush(c: Map<String, Any?>) = l(c["saved"]); fun kati(c: Map<String, Any?>) = n(c["i"]).toInt()
        fun ins(c: Map<String, Any?>): List<Pair<String, Boolean>> = (c["ins"] as? List<*>)?.mapNotNull { q -> val a = q as? List<*> ?: return@mapNotNull null; (a[0] as String) to (n(a[1]) != .0) } ?: kush(c).takeLast(2).map { it to true }
        fun nga(c: Map<String, Any?>): Gj { val v = c["ve"] as? String; val g = Gj(if (VE[v] != null) v!! else "normal"); g.i = n(c["i"]).toInt(); g.saved = l(c["saved"]); g.lost = n(c["lost"]).toInt(); val hp = n(c["hp"]); g.hp = max(60.0, if (hp == .0) 100.0 else hp); g.killed = n(c["killed"]).toInt()
            g.shk = (c["shk"] as? List<*>)?.map { val q = m(it); Zbritur(q["id"] as String, n(q["i"]).toInt(), n(q["ok"]) != .0) } ?: emptyList(); g.jashte = (c["jashte"] as? List<*>)?.map { val q = m(it); Jasht(q["id"] as String, n(q["i"]).toInt()) } ?: emptyList(); g.h = c["h"] as? String ?: ""; g.pye = n(c["pye"]).toInt(); g.bat = n(c["bat"], 100.0); g.kuti = n(c["kuti"]).toInt()
            g.inf = LinkedHashMap(m(c["inf"]).mapValues { val q = m(it.value); Inf(n(q["i0"]).toInt(), n(q["st"]).toInt(), n(q["di"]) != .0) }); g.nx = l(c["nx"]); g.sher = l(c["sher"]); g.nxj = l(c["nxj"]); g.fal = l(c["fal"]); g.deck = (c["deck"] as List<*>).map { Kat.nga(m(it)) }
            g.pq = n(c["pq"]).toInt(); g.ng = n(c["ng"]).toInt(); g.nd = n(c["nd"]) != .0; g.ndih = c["ndih"] as? String; g.lutur = n(c["lutur"]) != .0; g.sk = n(c["sk"]) != .0; g.ksh = l(c["ksh"]).toSet(); g.cp = c; return g }
        const val CK = "zbritjaCP"
        fun ruaj(c: Map<String, Any?>?) { if (c != null) shkruaj(CK, c) else lugati.P.ruaj(CK, null) }
        /** loja e ruajtur, vetëm nëse është e plotë dhe i njeh krejt personat */
        fun ruajtur(): Map<String, Any?>? { return try { val c = lexoM(CK); if (c.isEmpty()) return null; val i = kati(c); val g = nga(c); if (i > 0 && i < N0 && g.saved.all { H[it] != null } && g.jashte.all { H[it.id] != null } && g.shk.all { H[it.id] != null } && g.deck.size == N0 && g.deck.all { it.k == 'D' || (if (it.k == 'B' || it.k == 'J') Z[it.id] != null else H[it.id] != null) }) c else null } catch (e: Exception) { null } }
    }
}
/** çka bëjnë butonat në këtë çast */
class Veprimet { @JvmField var ask: (() -> Unit)? = null; @JvmField var let: (() -> Unit)? = null; @JvmField var shut: (() -> Unit)? = null; @JvmField var push: (() -> Unit)? = null }
/** si [radha]: një kat i ri me fushat e veta */
fun kat(k: Char, id: String, f: Kat.() -> Unit = {}) = Kat(k, id).apply(f)
