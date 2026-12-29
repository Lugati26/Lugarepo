// Rregullat e lojës: personat, vështirësia, aftësitë, radha e kateve, gjasat nga shkallët, fundet, shenjat e fituara, loja e ditës.
// E njëjta radhë dhe e njëjta rastësi si te faqja, prandaj loja e ditës del njësoj në telefon dhe në shfletues.
package lugati.loja

import lugati.*
import lugati.njeri.*
import kotlin.math.*

class Pers(@JvmField val emri: String, @JvmField val f: Boolean)

val H: Map<String, Pers> = linkedMapOf("puntori" to Pers("Besimi", false), "biznesi" to Pers("Arditi", false), "plaku" to Pers("Xha Rexhepi", false), "plaka" to Pers("Nana Hyrë", true), "studenti" to Pers("Liridoni", false), "vrapuesja" to Pers("Vesa", true), "gruaja" to Pers("Drita", true), "roja" to Pers("Agroni", false), "infermierja" to Pers("Sara", true), "shefi" to Pers("Fatmiri", false), "mjeku" to Pers("Dr. Iliri", false), "vajza" to Pers("Mira", true), "blerimi" to Pers("Blerimi", false), "teuta" to Pers("Teuta", true), "genci" to Pers("Genci", false), "valbona" to Pers("Valbona", true), "faruku" to Pers("Faruku", false), "linda" to Pers("Linda", true), "arberi" to Pers("Arbëri", false), "zekri" to Pers("Zekri", false), "strategi" to Pers("Strategi", false), "hamiti" to Pers("Qinan", false), "xhaviti" to Pers("Xhavit", false), "esati" to Pers("Esati", false), "cima" to Pers("Cima", false), "dreni" to Pers("Dreni", false))
/** kush është secili: shkruhet në kartelë dhe duhet mbajtur mend kur dikush flet prapa derës */
val KUSH = mapOf("puntori" to "Mirëmbajtësi i dyerve", "biznesi" to "Punon në zyrën 14", "plaku" to "Banon këtu dyzet vjet", "plaka" to "Banore, të gjithë i thonë nana", "studenti" to "Banon me shokët", "vrapuesja" to "Ishte në palestër", "gruaja" to "Nga banesa 7", "roja" to "Roja, këtu prej tre vjetësh", "infermierja" to "Infermiere në klinikë", "shefi" to "Ka furrë buke", "mjeku" to "Mjek, erdhi për një vizitë", "vajza" to "Studente", "blerimi" to "Taksist", "teuta" to "Mësuese, banon në fund të korridorit", "genci" to "Avokat", "valbona" to "Punon në recepsion", "faruku" to "Dikur ushtar", "linda" to "Ishte në festë te një shoqe", "arberi" to "Elektricist", "zekri" to "Të gjithë e njohin", "strategi" to "Flet vazhdimisht në telefon", "hamiti" to "Erdhi me Xhavitin", "xhaviti" to "Erdhi me Qinanin", "esati" to "I iku një zombi me këmbë të lënduara", "cima" to "Erdhi me Drenin", "dreni" to "Erdhi me Cimën")
class Shenje(@JvmField val v: DoubleArray, @JvmField val fjalia: String, @JvmField val shkurt: String)
/** shenjat e infeksionit: zbehje, vena, kafshim, sy */
val SIGN: Map<String, Shenje> = linkedMapOf("sy" to Shenje(doubleArrayOf(0.1, 0.1, 0.0, 1.0), "Sytë i kishte të zbardhur.", "Sytë i ka të zbardhur"), "vena" to Shenje(doubleArrayOf(0.25, 1.0, 0.0, 0.2), "Venat e zeza i dukeshin në qafë dhe në fytyrë.", "Vena të zeza në fytyrë"), "kafsh" to Shenje(doubleArrayOf(0.2, 0.25, 1.0, 0.15), "Kishte një kafshim në qafë.", "Kafshim në qafë"), "lekura" to Shenje(doubleArrayOf(1.0, 0.3, 0.0, 0.2), "Lëkura ishte e hirtë, si e vdekur.", "Lëkura e hirtë"))
class Zo(@JvmField val d: Double, @JvmField val n: String, @JvmField val c: String, @JvmField val r: Double, @JvmField val v: Double, @JvmField val hits: Int, @JvmField val idle: String? = null, @JvmField val m: String? = null, @JvmField val low: Boolean = false, @JvmField val f: Boolean = false, @JvmField val big: Boolean = false, @JvmField val say: Double = .0, @JvmField val vet: Boolean = false)
val Z: Map<String, Zo> = mapOf("z1" to Zo(5.0, "Vrapuesi", "z_run", 0.66, 3.7, 2, idle = "z_hunch"), "z2" to Zo(4.0, "Zvarranikja", "z_crawl", 3.1, 2.1, 2, low = true, f = true), "z3" to Zo(6.0, "Kasapi", "z_walk", 2.1, 1.75, 3, idle = "z_angry", big = true), "z4" to Zo(5.0, "E zeza e katit", "z_run", 0.6, 3.3, 2, idle = "z_creep", f = true), "z5" to Zo(5.0, "Lugati", "z_run", 0.82, 4.6, 2, m = "z3", say = 3.2), "z6" to Zo(3.0, "Zombi i çalë", "z_drag", 1.35, 0.56, 2, idle = "z_drag", m = "z1", vet = true), "z7" to Zo(4.0, "Jehona", "z_run", 0.6, 3.2, 2, idle = "z_creep", m = "z4", f = true, vet = true))
private val MDX = mapOf("zekri" to "genci", "hamiti" to "puntori", "xhaviti" to "plaku", "esati" to "blerimi")
fun MD(id: String): String = Z[id]?.m ?: MDX[id] ?: id
val DYTI = mapOf("z1" to "z2", "z2" to "z1", "z3" to "z1", "z4" to "z2")
fun MS(e: Kat): List<String> = if (e.k == 'D') listOf(MD(e.z!!), MD(DYTI[e.z]!!)) else if (e.id == "xhaviti") listOf("plaku", "puntori") else if (e.id == "esati") listOf("blerimi", "z1") else if (e.id == "cima") listOf("cima", "dreni") else if (e.s2 == 2) listOf("strategi", "femija1", "femija2") else listOf(MD(e.id))
/** VEQ: secili ka skenën ose kohën e vet; VET: një skedar zëri, pa pyetje */
val VEQ = listOf("zekri", "strategi", "puntori", "xhaviti", "esati", "cima"); val ME_TJETRIN = listOf("hamiti", "dreni"); val VET = setOf("strategi", "xhaviti", "esati", "cima"); const val N0 = 24; const val NP = 14
/** sa kate për çdo lloj: H njeri i shëndoshë (dy herë vijnë dy bashkë), F e fsheh kafshimin, M i infektuar, B zombi, D dalje në korridor, J zë prapa derës; dr: kate pa rrymë */
class Sasi(val H: Int = 10, val F: Int = 2, val M: Int = 4, val B: Int = 4, val D: Int = 2, val J: Int = 2, val dr: Int = 2)

/** Një kat: çka pret pas derës. */
class Kat(@JvmField val k: Char, @JvmField val id: String) {
    @JvmField var again = false; @JvmField var sg: List<String>? = null; @JvmField var gj = 0; @JvmField var dr = false; @JvmField var kl = 0; @JvmField var vk: String? = null; @JvmField var an = 0; @JvmField var nj: Int? = null; @JvmField var z: String? = null; @JvmField var s: List<String>? = null; @JvmField var t = 0; /** Strategi: 0 dhe 1 dy bisedat në telefon, 2 me dy fëmijët e vet */ @JvmField var s2 = 0
    /** gjatë lojës: drita e gjeti kafshimin; plaga është pastruar */
    @JvmField var gjet = false; @JvmField var sh = false
    fun kopje(meDr: Boolean = true) = Kat(k, id).also { it.again = again; it.sg = sg; it.gj = gj; it.vk = vk; it.an = an; it.nj = nj; it.z = z; it.s = s; it.t = t; it.s2 = s2; it.gjet = gjet; it.sh = sh; if (meDr) { it.dr = dr; it.kl = kl } }
    fun mare(): Map<String, Any?> { val m = linkedMapOf<String, Any?>("k" to k.toString(), "id" to id); if (again) m["again"] = 1; sg?.let { m["sg"] = it }; if (gj != 0) m["gj"] = gj; if (dr) m["dr"] = 1; if (kl != 0) m["kl"] = kl; vk?.let { m["vk"] = it }; if (an != 0) m["an"] = an; nj?.let { m["nj"] = it }; z?.let { m["z"] = it }; s?.let { m["s"] = it }; if (t != 0) m["t"] = t; if (s2 != 0) m["s2"] = s2; if (gjet) m["gjet"] = 1; if (sh) m["sh"] = 1; return m }
    companion object { fun nga(m: Map<String, Any?>): Kat { fun n(q: String) = (m[q] as? Double)?.toInt() ?: 0
        return Kat((m["k"] as String)[0], m["id"] as String).also { it.again = n("again") != 0; it.sg = (m["sg"] as? List<*>)?.map { x -> x as String }; it.gj = n("gj"); it.dr = n("dr") != 0; it.kl = n("kl"); it.vk = m["vk"] as? String; it.an = n("an"); it.nj = if (m["nj"] != null) n("nj") else null; it.z = m["z"] as? String; it.s = (m["s"] as? List<*>)?.map { x -> x as String }; it.t = n("t"); it.s2 = n("s2"); it.gjet = n("gjet") != 0; it.sh = n("sh") != 0 } } }
}

// ---------- rastësia: e zakonshme, ose e njëjtë për krejt lojtarët (loja e ditës)
typealias Rast = () -> Double
val RR: Rast = { lugati.m3.R.r() }
fun fara(s: String): Rast { var h = 1779033703 xor s.length; for (c in s) { h = (h xor c.code) * 3432918353L.toInt(); h = (h shl 13) or (h ushr 19) }; h = (h xor (h ushr 16)) * 2246822507L.toInt(); h = (h xor (h ushr 13)) * 3266489909L.toInt(); h = h xor (h ushr 16)
    return { h += 0x6D2B79F5; var t = (h xor (h ushr 15)) * (1 or h); t = (t + (t xor (t ushr 7)) * (61 or t)) xor t; ((t xor (t ushr 14)).toLong() and 0xffffffffL) / 4294967296.0 } }
fun <T> perziej(a: List<T>, R: Rast = RR): MutableList<T> { val b = a.toMutableList(); for (i in b.size - 1 downTo 1) { val j = (R() * (i + 1)).toInt(); val x = b[i]; b[i] = b[j]; b[j] = x }; return b }
fun <T> nje(a: List<T>, R: Rast = RR): T = a[(R() * a.size).toInt()]

// ---------- vështirësia
/** vend: sa veta nxë lifti; dem: dëmi i derës; koha: sa pret kush është te dera; shty: sa vlen një shtytje; pyet: sa pyetje; gj: sa shpesh gënjejnë; bat: sa shpejt harxhohet bateria; hap: sa shpejt ndryshon i kafshuari në lift */
class Vesht(@JvmField val n: String, @JvmField val t: String, @JvmField val vend: Int, @JvmField val dem: Double, @JvmField val koha: Double, @JvmField val shty: Double, @JvmField val pyet: Int, @JvmField val gj: Double, @JvmField val bat: Double, @JvmField val hap: Double, @JvmField val pa: Boolean = false)
val VE: Map<String, Vesht> = linkedMapOf("lehte" to Vesht("Lehtë", "8 vende në lift, dera mban më shumë dhe ke më shumë kohë.", 8, 0.72, 1.35, 1.25, 5, 0.25, 0.7, 0.75), "normal" to Vesht("Normal", "6 vende në lift. Loja ruhet çdo 4 kate.", 6, 1.0, 1.0, 1.0, 4, 0.5, 1.0, 1.0), "nata" to Vesht("Nata e fundit", "5 vende, dera mban pak dhe loja nuk ruhet. Një jetë e vetme.", 5, 1.22, 0.82, 0.92, 3, 0.7, 1.3, 1.25, true))
/** aftësitë: lloji dhe çka shkruan në kartelë. Vlejnë sa kohë që personi është në lift */
val AF: Map<String, Pair<String, String>> = mapOf("puntori" to ("dera" to "E ndreq derën, pak edhe në çdo kat"), "mjeku" to ("mjek" to "I gjen dhe i shëron të kafshuarit në lift"), "roja" to ("forca" to "E mban derën fort: dëmtohet më pak"), "faruku" to ("forca" to "E mban derën fort: dëmtohet më pak"), "shefi" to ("shtyn" to "I fortë: dera kthehet më lehtë"), "xhaviti" to ("shtyn" to "I fortë: dera kthehet më lehtë"), "infermierja" to ("shenja" to "Të thotë ku ta drejtosh dritën dhe sjell një ndihmë të parë"), "teuta" to ("genj" to "E kap kur dikush gënjen"), "genci" to ("pyetje" to "Bën edhe dy pyetje më shumë"), "valbona" to ("koha" to "I qetëson njerëzit: ke më shumë kohë te dera"), "vajza" to ("degjo" to "Dëgjon a ka zombi në katin tjetër"), "strategi" to ("degjo" to "Merr lajme me telefon: a ka zombi në katin tjetër"), "gruaja" to ("zeri" to "E njeh zërin e rremë prapa derës"), "plaku" to ("shkall" to "I njeh shkallët: ata që zbresin kanë më shumë gjasa"), "blerimi" to ("shkall" to "Me taksi te shkallët: ata që zbresin kanë më shumë gjasa"), "biznesi" to ("gjasa" to "I njehson gjasat e secilit nga shkallët"), "plaka" to ("lutja" to "Një herë e ndal derën kur do të thyhej"), "studenti" to ("bateri" to "Ka bateri rezervë: drita zgjat më shumë"), "vrapuesja" to ("korridor" to "E shpejtë: 7 sekonda më shumë në korridor"), "esati" to ("korridor" to "I njeh zombitë: 7 sekonda më shumë në korridor"), "linda" to ("kush" to "E vëren kush po ndryshon brenda në lift"), "arberi" to ("rryma" to "E kthen rrymën kur ndalet"), "hamiti" to ("shkrepsa" to "Me shkrepsë sheh edhe pa rrymë"), "cima" to ("koha" to "Me fjalë i mban njerëzit: ke më shumë kohë te dera"), "dreni" to ("degjo" to "Hesht dhe dëgjon a ka zombi në katin tjetër"), "zekri" to ("vend" to "Ngjeshet te këndi: nuk zë vend në lift"))
/** sa gjasa ka dikush që zbret vetë nga shkallët; sa më poshtë të zbresë, aq më mirë */
private val SHK = mapOf("vrapuesja" to 0.62, "roja" to 0.58, "faruku" to 0.52, "studenti" to 0.52, "puntori" to 0.5, "arberi" to 0.48, "dreni" to 0.47, "esati" to 0.46, "cima" to 0.36, "xhaviti" to 0.45, "blerimi" to 0.44, "strategi" to 0.44, "vajza" to 0.42, "infermierja" to 0.42, "mjeku" to 0.4, "gruaja" to 0.38, "hamiti" to 0.38, "genci" to 0.35, "biznesi" to 0.34, "valbona" to 0.33, "teuta" to 0.33, "zekri" to 0.32, "linda" to 0.26, "shefi" to 0.18, "plaku" to 0.1, "plaka" to 0.06)
fun gjasa(id: String, i: Int, ndih: Boolean) = max(.04, min(.95, (SHK[id] ?: .4) + .42 * i / (N0 - 1) + (if (ndih) .16 else .0)))
// ---------- kafshimi i fshehur dhe njollat e pafajshme: [ana e trupit, ngjyra, çka gjen drita]
val FSHEH: Map<String, List<String>> = mapOf("biznesi" to listOf("dora", "qafa"), "plaku" to listOf("dora", "menga"), "plaka" to listOf("dora", "barku"), "studenti" to listOf("kofsha", "kerciri", "dora"), "vrapuesja" to listOf("krahu", "para"), "gruaja" to listOf("menga", "dora"), "roja" to listOf("menga", "dora"), "infermierja" to listOf("barku", "kofsha", "para"), "shefi" to listOf("menga", "kofsha"), "mjeku" to listOf("menga", "barku"), "vajza" to listOf("para", "kerciri"), "blerimi" to listOf("para", "krahu"), "teuta" to listOf("para", "kofsha"), "genci" to listOf("menga", "barku"), "valbona" to listOf("dora", "qafa"), "faruku" to listOf("dora", "qafa"), "linda" to listOf("menga", "kofsha"), "arberi" to listOf("menga", "kofsha"))
val NJOLLA: Map<String, Triple<String, String, String>> = mapOf("puntori" to Triple("para", "vaj", "Njollë e zezë në krah"), "plaka" to Triple("dora", "miell", "Diçka e bardhë në duar"), "shefi" to Triple("barku", "miell", "Diçka e bardhë në këmishë"), "infermierja" to Triple("barku", "gjak", "Gjak në uniformë"), "linda" to Triple("barku", "vere", "Njollë e kuqe në xhaketë"), "teuta" to Triple("dora", "miell", "Pluhur i bardhë në duar"), "arberi" to Triple("dora", "djeg", "Lëkurë e djegur në dorë"), "faruku" to Triple("dora", "vrag", "Vragë në dorë"), "roja" to Triple("barku", "pis", "Uniforma e grisur dhe e pistë"))
val VK = mapOf("dora" to "në dorë", "menga" to "në mëngë", "para" to "në krah", "krahu" to "afër supit", "barku" to "në brinjë", "kofsha" to "në kofshë", "kerciri" to "në kërci", "qafa" to "në qafë")
fun tekstK(z: String, ve: String) = if (ve == "nata") "Njollë e kuqe " + VK[z] else (if (z == "menga" || z == "barku" || z == "kofsha") "Gjak " else "Kafshim ") + VK[z]

// ---------- radha e kateve: çdo lojë del ndryshe. a: radha e vjetër, n: sa kate janë kaluar (ato nuk preken), R: rastësia, gj: sa shpesh gënjejnë, M: sa nga secili lloj, jo: kush është takuar tashmë
private operator fun String.contains(e: Kat) = e.k in this
fun radha(a: List<Kat> = emptyList(), n: Int = 0, R: Rast = RR, gj: Double = .5, M: Sasi = Sasi(), jo: List<String> = emptyList()): List<Kat> {
    val met = a.take(n); val left = a.drop(n); val old = left.filter { it.again }; fun kush(e: Kat) = e !in "DJ"
    val used = ((met + old).filter { kush(it) }.map { it.id } + jo).toSet(); val pool = perziej(H.keys.filter { it !in VEQ && it !in ME_TJETRIN && it !in used }, R); var pi = 0
    fun nr(k: Char) = left.count { it.k == k && !it.again && it.id !in VEQ }
    fun mb(k: Char) = left.filter { it.k == k }.map { it.kopje(false) }
    val sp = if (a.isNotEmpty()) left.filter { it.id in VEQ && !it.again }.map { it.id } else VEQ; val Z4 = perziej(listOf("z1", "z2", "z3", "z4"), R); val nB = M.B - 1
    val h = if (a.isNotEmpty()) nr('H') else M.H - VEQ.size; val f = if (a.isNotEmpty()) nr('F') else M.F; val m = if (a.isNotEmpty()) nr('M') else M.M
    // zërat prapa derës: zakonisht njëri i vërtetë e tjetri i rremë, me radhë të rastit
    val t0 = (R() * 2).toInt(); val E = ArrayList<Kat>()
    fun merr(n: Int, k: Char) { repeat(n) { if (pi < pool.size) E.add(Kat(k, pool[pi++])) } }
    merr(h, 'H'); merr(f, 'F'); merr(m, 'M')
    if (a.isNotEmpty()) E.addAll(mb('B').filter { !it.again }) else { E.add(Kat('B', "z5")); for (i in 0 until nB) E.add(Kat('B', Z4[i])) }
    if (a.isNotEmpty()) E.addAll(mb('D')) else for (i in 0 until M.D) E.add(Kat('D', "dalja").also { it.z = Z4[(nB + i) % 4]; it.s = perziej(listOf("bat", "kuti", "vegla"), R) })
    if (a.isNotEmpty()) E.addAll(mb('J')) else for (i in 0 until M.J) E.add(Kat('J', "z7").also { it.t = (i + t0) % 2 + 1 })
    for (e in old) E.add(e.kopje(false)); for (id in sp) E.add(Kat('H', id).also { if (id == "strategi") it.s2 = (R() * 3).toInt() })
    // kati i parë një njeri i zakonshëm; Strategi me kohë që lifti të ngecë pas tij; Besimi kur dera ka nevojë; kush e fsheh kafshimin me kohë që të ndryshojë; pa tri të njëjta rresht
    val vD = IntArray(64); val vF = IntArray(64); val vJ = IntArray(64)
    fun prish(c: List<Kat>): Int { var g = 0; var nD = 0; var nF = 0; var nJ = 0
        for (j in c.indices) { val e = c[j]; val i = n + j; val p = if (j > 0) c[j - 1] else met.getOrNull(n - 1); val q = if (j > 1) c[j - 2] else if (j == 1) met.getOrNull(n - 1) else met.getOrNull(n - 2)
            when (e.k) { 'D' -> vD[nD++] = i; 'F' -> vF[nF++] = i; 'J' -> vJ[nJ++] = i; else -> {} }
            if (p != null && p.k == e.k && e in "BDFJ") g += 3; if (p != null && q != null && p.k == e.k && q.k == e.k) g++
            if (p != null && e in "BDJ" && p in "BDJ" && (q != null && q in "BDJ" || (e in "DJ" || p in "DJ") && e.k != p.k && !(e.k == 'B' && p.k == 'D'))) g++
            if (i == 0 && (e.k != 'H' || e.id in VEQ)) g += 9; if (i == 1 && e in "BDFJ") g += 4
            if (e.id == "strategi" && (i < 2 || i > N0 - 5)) g += 5; if (e.id == "zekri" && !e.again && (i < 1 || i > N0 - 3)) g += 4; if (e.id == "puntori" && !e.again && (i < 7 || i > 17)) g += 4; if ((e.id == "xhaviti" || e.id == "esati" || e.id == "cima") && (i < 2 || i > N0 - 2)) g += 4
            if (e.k == 'F' && (i < 2 || i > 18)) g += 5; if (e.k == 'D' && (i < 4 || i > 20)) g += 5; if (e.k == 'J' && (i < 6 || i > N0 - 2)) g += 5 }
        if (a.isEmpty()) { if (nD > 1 && (vD[1] - vD[0] < 7 || vD[0] > 9)) g += 4; if (nF > 1 && (vF[1] - vF[0] < 4 || vF[0] > 11)) g += 3; if (nJ > 1 && (vJ[1] - vJ[0] < 5 || vJ[0] > 13)) g += 3 }; return g }
    var d: List<Kat> = E; var bd = 1000000000; var z = 0
    while (z < 12 && bd != 0) { val c = perziej(E, R); var g = prish(c); var t = 0; while (t < 1200 && g != 0) { t++; val i = (R() * c.size).toInt(); val j = (R() * c.size).toInt(); if (i == j) continue; val x = c[i]; c[i] = c[j]; c[j] = x; val q = prish(c); if (q <= g) g = q else { val y = c[i]; c[i] = c[j]; c[j] = y } }; if (g < bd) { bd = g; d = c }; z++ }
    // krejt çka ndikon në vendim caktohet këtu, që loja e ditës të jetë e njëjtë për të gjithë
    d.forEachIndexed { j, e -> val i = n + j; if (e.k == 'M') { if (!e.again) { val s = perziej(SIGN.keys.toList(), R); e.sg = s.take(if (i < 10 || R() < .5) 2 else 1) }; e.gj = if (i > 11 && R() < gj) 1 else 0 }
        if (e.k == 'F' && e.vk == null) { e.vk = nje(FSHEH[e.id]!!, R); e.an = if (R() < .5) 1 else 0 }; if (e.k == 'H' && NJOLLA[e.id] != null && e.nj == null) { e.nj = if (e.id == "puntori" || R() < .72) 1 else 0; e.an = if (R() < .5) 1 else 0 } }
    // katet pa rrymë: njëri nga mesi, tjetri kah fundi
    val ndr = if (a.isNotEmpty()) left.count { it.dr } else M.dr; val nkl = if (a.isNotEmpty()) left.count { it.kl != 0 } else if (M.F != 0) 2 else 0
    if (ndr != 0) { var L = ArrayList<Int>(); val A = perziej(d.indices.filter { it + n > 4 && it + n < N0 - 1 && d[it] in "HBM" && d[it].id !in VEQ && d[it].id != "z5" }, R); for (kr in intArrayOf(6, 3, 0)) { L = ArrayList(); for (i in A) if (L.size < ndr && L.all { abs(it - i) > kr }) L.add(i); if (L.size == ndr) break }; for (i in L) d[i].dr = true }
    // edhe të shëndoshët kolliten nganjëherë (kl 1: vetëm dëgjohet, 2: pyetet menjëherë), që kolla të mos jetë gjithmonë shenjë
    if (nkl != 0) { val A = perziej((0 until 16).toList(), R).map { it + 6 - n }.filter { it >= 0 && it < d.size }; val x = A.getOrNull(0); val y = if (nkl > 1) A.firstOrNull { abs(it - x!!) > 5 } ?: A.getOrNull(1) else null; for (i in listOf(x, y)) if (i != null) d.getOrNull(i)?.let { it.kl = if (R() < .5) 1 else 2 } }
    val q = met + d; return if (q.size == N0) q else a }

// ---------- memoria e telefonit
fun json(x: Any?): String = when (x) { null -> "null"; is Boolean -> x.toString(); is Double -> if (x == floor(x) && abs(x) < 1e15) x.toLong().toString() else x.toString(); is Number -> x.toString()
    is Map<*, *> -> x.entries.joinToString(",", "{", "}") { json(it.key.toString()) + ":" + json(it.value) }; is Collection<*> -> x.joinToString(",", "[", "]") { json(it) }
    else -> buildString { append('"'); for (c in x.toString()) when { c == '"' || c == '\\' -> { append('\\'); append(c) }; c == '\n' -> append("\\n"); c < ' ' -> append("\\u%04x".format(c.code)); else -> append(c) }; append('"') } }
fun lexo(k: String): Any? = try { P.lexo(k)?.let { Json(it).lexo() } } catch (e: Exception) { null }
fun shkruaj(k: String, v: Any?) { try { P.ruaj(k, json(v)) } catch (e: Exception) { P.thuaj("ruajtja: $e") } }
@Suppress("UNCHECKED_CAST") fun lexoM(k: String): MutableMap<String, Any?> = (lexo(k) as? Map<String, Any?>)?.toMutableMap() ?: LinkedHashMap()
fun veshtirsia(v: String? = null): String { if (v != null && VE[v] != null) shkruaj("lugatiV", v); val x = lexo("lugatiV") as? String ?: "normal"; return if (VE[x] != null) x else "normal" }

// ---------- fundet e lojës: titulli dhe si gjendet (i shihet lojtarit te lista)
val FUND: Map<String, Pair<String, String>> = linkedMapOf("krejt" to ("Asnjë derë e mbyllur" to "Shpëtoji krejt të 14 njerëzit."), "mire" to ("Ia dole" to "Shpëtoji së paku 8 njerëz."), "humbje" to ("Ia dole, po me humbje" to "Dil i gjallë me pak njerëz."), "vetem" to ("Zbrite vetëm" to "Dil pa askënd."), "pas" to ("Ata pas derës" to "Lëri jashtë 5 ose më shumë njerëz të shëndoshë."), "falje" to ("Gënjeshtra e falur" to "Shëroje dikë që e ka fshehur kafshimin dhe nxirre jashtë."), "shkallet" to ("Takimi te dalja" to "Së paku 5 veta të shpëtojnë nga shkallët."), "infekt" to ("Infeksioni doli jashtë" to "Dil bashkë me dikë që është kafshuar."), "dera" to ("Dera u thye" to "Dera nuk mban më."), "hyri" to ("Hyri brenda" to "Zombi hyn para se të mbyllet dera."), "brenda" to ("E le brenda" to "Lëre brenda dikë që shihet se është infektuar."), "lifti" to ("U kthye në lift" to "Dikush në lift bëhet zombi."), "jehona" to ("Zëri i rremë" to "Hapja derën Jehonës."), "korridori" to ("Nuk u ktheve me kohë" to "Mbetu jashtë, në korridor."), "terri" to ("Në terr" to "Zombi të zë pa rrymë."))
// ---------- shenjat që fitohen
val SHENJA: Map<String, Pair<String, String>> = linkedMapOf("jashte" to ("Askush jashtë" to "Kryeje lojën pa e lënë jashtë asnjë njeri të shëndoshë."), "dera90" to ("Dera mbi 90%" to "Arrije katin zero me derën mbi 90%."), "krejt" to ("Të katërmbëdhjetët" to "Shpëtoji krejt të 14 njerëzit."), "syri" to ("Syri i mprehtë" to "Gjeje një kafshim të fshehur me prozhektor."), "mjeku" to ("Me kohë" to "Shëroje dikë para se të bëhet zombi."), "kolla" to ("Kolla e parë" to "Nxirre dikë të kafshuar nga lifti para se të ndryshojë."), "terr" to ("Pa dritë" to "Kaloje një kat pa rrymë me prozhektor të fikur."), "jehona" to ("Veshi i mirë" to "Njihe zërin e rremë dhe mos ia hap derën."), "kthimi" to ("Rasti i dytë" to "Hapja derën dikujt që e pate lënë jashtë."), "duar" to ("Duar plot" to "Merri krejt sendet në një dalje."), "shkallet" to ("Rruga tjetër" to "Tre veta të shpëtojnë nga shkallët në një lojë."), "pyetje" to ("Pa fjalë" to "Zbrit 8 kate pa bërë asnjë pyetje."), "nata" to ("Nata e fundit" to "Dil i gjallë në vështirësinë “Nata e fundit”."), "dite" to ("Tri ditë rresht" to "Luaje lojën e ditës tri ditë rresht."), "fundet" to ("Shumë funde" to "Shihi 8 funde të ndryshme."))
fun fitimet() = lexoM("lugatiA"); fun fundet() = lexoM("lugatiF")
/** kthen true vetëm herën e parë */
fun fito(k: String): Boolean { val a = fitimet(); if (a[k] != null || SHENJA[k] == null) return false; a[k] = System.currentTimeMillis().toDouble(); shkruaj("lugatiA", a); return true }
fun fundi(k: String): Boolean { val f = fundet(); val i = f[k] == null; f[k] = ((f[k] as? Double) ?: .0) + 1; shkruaj("lugatiF", f); return i }

// ---------- loja e ditës: dita ndërrohet në mesnatë në Kosovë, për krejt lojtarët njësoj
private fun fmt(z: String) = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).also { it.timeZone = java.util.TimeZone.getTimeZone(z) }
var oraTani: () -> Long = { System.currentTimeMillis() }
fun sot(t: Long = oraTani()): String = fmt("Europe/Belgrade").format(java.util.Date(t))
fun data(d: String, v: Boolean = false): String { val (y, m, x) = d.split('-'); return if (v) x.removePrefix("0") + " " + arrayOf("janar", "shkurt", "mars", "prill", "maj", "qershor", "korrik", "gusht", "shtator", "tetor", "nëntor", "dhjetor")[m.toInt() - 1] else "$x.$m.$y" }
/** rezultati i lojës së ditës */
class Dite(@JvmField val d: String, @JvmField val h: String, @JvmField val w: Boolean, @JvmField val n: Int, @JvmField val hp: Int, @JvmField val k: Int, @JvmField val rr: Int) {
    fun mare() = linkedMapOf<String, Any?>("d" to d, "h" to h, "w" to (if (w) 1 else 0), "n" to n, "hp" to hp, "k" to k, "rr" to rr)
    companion object { fun nga(m: Map<String, Any?>): Dite? { val d = m["d"] as? String ?: return null; fun q(k: String) = (m[k] as? Double)?.toInt() ?: 0
        return Dite(d, m["h"] as? String ?: "", q("w") != 0, q("n"), q("hp"), q("k"), q("rr")) } } }
private fun ditaRuajtur(): Dite? = (lexo("lugatiD") as? Map<*, *>)?.let { m -> Dite.nga(m.entries.associate { it.key.toString() to it.value }) }
fun dita(): Dite? = ditaRuajtur()?.takeIf { it.d == sot() }
/** numërohet vetëm loja e parë e ditës; rr: sa ditë rresht */
fun ruajDiten(o: Dite): Dite { val p = ditaRuajtur(); val d = o.d; if (p != null && p.d >= d) return if (p.d == d) p else Dite(o.d, o.h, o.w, o.n, o.hp, o.k, 1); val u = fmt("UTC"); val dje = u.format(java.util.Date(u.parse(d)!!.time + 43200000L - 86400000L)); val rr = if (p != null && p.d == dje) max(1, p.rr) + 1 else 1; val q = Dite(d, o.h, o.w, o.n, o.hp, o.k, rr); shkruaj("lugatiD", q.mare()); return q }
/** 24 katet në tri rreshta: vendim i mirë, gabim, kati pa u arritur */
fun rezultati(q: Dite, url: String): String { val s = q.h.map { if (it == '1') "🟩" else if (it == '0') "🟥" else "⬛" }; val R = listOf(0, 8, 16).joinToString("\n") { i -> s.drop(i).take(8).joinToString("") }; return "LUGATI, loja e ditës " + data(q.d) + "\n" + (if (q.w) "${q.n} nga $NP të shpëtuar, dera ${q.hp}%" else "U ndala në katin ${q.k}") + "\n" + R + "\n" + url }
