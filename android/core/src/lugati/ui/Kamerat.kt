// Kamerat e menysë: korridor i zbrazët + zombi veç e veç që hyjnë rastësisht (kurrë i njëjti dy herë rresht), prandaj pamja s'ka fund dhe nuk përsëritet.
// Çdo 5-10 sekonda ndërrohet vetëm një kamerë, rastësisht; pamja e re përgatitet fshehtas që zombitë të jenë tashmë në lëvizje.
package lugati.ui

import lugati.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Random
import kotlin.math.*

/** një klip i lexuar: kornizat janë copa WebP me vend, kohë dhe mënyrë vizatimi */
class Klip(b: ByteArray) {
    @JvmField val b = b; @JvmField val w: Int; @JvmField val h: Int; private val baza: Int
    /** për çdo kornizë: fillimi, gjatësia, x, y, gjerësia, lartësia, ms, fshihet pas, pa përzierje */
    @JvmField val k: Array<IntArray>
    init { val n = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN).getInt(0); baza = 4 + n; val s = String(b, 4, n, Charsets.UTF_8); fun nr(q: String) = Regex("\"$q\"\\s*:\\s*(\\d+)").find(s)!!.groupValues[1].toInt()
    w = nr("w"); h = nr("h"); k = Regex("\\[([\\d,\\s]+)]").findAll(s.substring(s.indexOf("\"k\""))).map { m -> m.groupValues[1].split(',').map { it.trim().toInt() }.toIntArray() }.toList().toTypedArray() }
    fun copa(i: Int): ByteArray = b.copyOfRange(baza + k[i][0], baza + k[i][0] + k[i][1])
}

/** e luan një klip në dy tabela: njëra shihet, tjetra përgatitet në sfond */
private class Luajtes(private val k: Klip, private val r: Double, private val lak: Boolean, private val T: Array<Tabele>) {
    @JvmField var para: Tabele? = null; /** ajo që shihej para kësaj: ekrani mund ta ketë ende në dorë, prandaj nuk preket */ private var parap: Tabele? = null; private var i = -1; private var t = .0; private var ms = .0; private var prapa: Tabele? = null; private var punon = false; @JvmField var fund = false; private var fshi: IntArray? = null
    init { pergatit() }
    private fun pergatit() { val j = i + 1; val x = if (j >= k.k.size) { if (!lak) { fund = true; return }; 0 } else j; val f = k.k[x]; val nga = para; val te = T.first { it !== nga && it !== parap }; val q = if (x == 0) null else fshi; punon = true
        P.sfond { var g: Figure? = null; try { g = P.figure(k.copa(x)) } catch (e: Throwable) { P.thuaj("klip: $e") }
            te.pastro(.0, .0, k.w.toDouble(), k.h.toDouble()); if (x > 0 && nga != null) te.figure(nga.pamje, .0, .0, k.w.toDouble(), k.h.toDouble(), .0, .0, k.w.toDouble(), k.h.toDouble()); if (q != null) te.pastro(q[2].toDouble(), q[3].toDouble(), q[4].toDouble(), q[5].toDouble())
            if (f[8] == 1) te.pastro(f[2].toDouble(), f[3].toDouble(), f[4].toDouble(), f[5].toDouble()); g?.let { te.figure(it, .0, .0, it.w.toDouble(), it.h.toDouble(), f[2].toDouble(), f[3].toDouble(), f[4].toDouble(), f[5].toDouble()); it.liro() }
            Koha.ngaJashte { punon = false; prapa = te; i = x; fshi = if (f[7] == 1) f else null } } }
    /** kthen true kur u ndërrua korniza */
    fun hap(dt: Double): Boolean { t += dt; val p = prapa; if (p == null || t < ms) return false; t = if (para == null) .0 else min(t - ms, 200.0); parap = para; para = p; prapa = null; ms = k.k[i][6] * r; pergatit(); return true }
    fun krejt() = !punon
}

class Kamerat {
    /** klipi, kornizat (8 në sekondë), pamjet ku shkon (null = krejt), rruga e secilit trup: çdo sekondë x e largësia nga kamera */
    private class Kl(val n: String, val T: Double, val w: List<String>?, val P: List<List<DoubleArray>>) { val lak = n[0] == 'i' || n[0] == 'b'; var u = .0; var z = false; var g: Klip? = null }
    private class Akt(val c: Kl, val r: Double, val l: Luajtes, val t: Array<Tabele>) { var t0 = .0; var z = 1 }
    class Skene internal constructor(internal val k: Pllake, @JvmField val v: String) { @JvmField var kat = 0; @JvmField var bg: Figure? = null; internal val A = ArrayList<Any>(); internal var t = .0; internal var ti = .0; internal var po = false; internal var fund = false; internal var pr = false; /** sa e zezë është pamja kur dridhet drita */ @JvmField var err = .0
        @JvmField val kth = v[1] == 'B' || v[1] == 'D' }
    class Pllake { internal var s: Skene? = null; @JvmField var b = "Nuk ka sinjal"; @JvmField var ok = false; internal var zh = .0; @JvmField var lv = false; val skena get() = s }

    private val KL: List<Kl> = DHENA.split('|').map { s -> val q = s.split(' '); Kl(q[0], q[1].toInt() / 8.0, if (q[2] == "*") null else q[2].split(','), q.drop(3).map { p -> p.chunked(2).map { c -> doubleArrayOf(A0.indexOf(c[0]) * .06 - 2.7, A0.indexOf(c[1]) * .2) } }) }
    /** pamjet: vendi (b banesa, s spitali, z zyra, k bodrumi) dhe këndi i kamerës */
    private class Pm(val n: String) { var u = .0; var f: Figure? = null }
    private val PM = "bA bB bC bD sA sC sD zA zB zC zD kA kB kC kD".split(' ').map { Pm(it) }
    @JvmField val TL = Array(4) { Pllake() }
    private val SK = ArrayList<Skene>(); private val R = Random(); private val tab = ArrayList<Array<Tabele>>()
    /** ora e kamerave në ms; [on] ndërrohet sa herë hapet a mbyllet menyja */
    private var t = 1.0; private var on = 0; private var hapur = false; private var tk = .0; private class Pl(val t: Double, val on: Int, val f: () -> Unit); private val pl = ArrayList<Pl>()
    /** rritet sa herë ndërron diçka që shihet */
    @JvmField var brez = 0
    private fun rn(a: Double, b: Double) = a + R.nextDouble() * (b - a); private fun <T> nj(a: List<T>): T? = if (a.isEmpty()) null else a[R.nextInt(a.size)]
    private fun pas(ms: Double, f: () -> Unit) { pl.add(Pl(t + ms, on, f)) }
    // ku është secili trup i klipit pas u sekondash
    private fun vend(c: Kl, u: Double) = c.P.map { p -> val i = min(p.size - 1, max(0, u.toInt())); val a = p[i]; val b = p[min(p.size - 1, i + 1)]; val k = min(1.0, max(.0, u - i)); doubleArrayOf(a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k) }
    private fun koha(a: Akt, t: Double) = if (a.c.lak) .0 else (t - a.t0) / 1e3 / a.r
    private fun akt(s: Skene): List<Akt> { @Suppress("UNCHECKED_CAST") return s.A as List<Akt> }
    // a përplaset klipi c, po të nisej tani, me dikë që është në pamje
    private fun lire(s: Skene, c: Kl): Boolean { for (a in akt(s)) { var k = .0; while (k < (if (c.lak) 9.0 else c.T)) { val u = koha(a, t + k * 1e3); if (!a.c.lak && u > a.c.T) break; for (q in vend(c, k)) for (w in vend(a.c, u)) if (q[1] > 0 && w[1] > 0 && abs(q[0] - w[0]) < .55 && abs(q[1] - w[1]) < .75) return false; k += .4 } }; return true }
    // një klip pushon së paku 70 sekonda para se të shihet prapë, në cilëndo kamerë
    private fun pushuar(c: Kl) = c.g != null && !c.z && (c.u == .0 || t - c.u > 7e4)
    private fun gjalle(s: Skene) = akt(s).sumOf { if (it.c.lak) 0 else it.c.P.size }
    // klipi tjetër: vetëm nga ata që kanë kohë pa u parë
    private fun zgjidh(s: Skene, lak: Boolean): Kl? { val L = KL.filter { it.lak == lak && pushuar(it) && (it.w == null || s.v in it.w) && lire(s, it) }.sortedBy { it.u }; return nj(L.take(max(3, (L.size * .3).toInt()))) }
    private fun shto(s: Skene, c: Kl, f: ((() -> Unit) -> Unit)? = null) { c.z = true; val r = rn(.9, 1.13); val T = tab.removeLastOrNull() ?: Array(3) { P.tabele(320, 360) }; val l = Luajtes(c.g!!, r, c.lak, T); val my = on
        fun hyn() { if (my != on || s.fund) { c.z = false; ktheje(T, l) } else { val a = Akt(c, r, l, T); c.u = t; a.t0 = t; s.A.add(a); brez++ } }
        if (f != null) f { hyn() } else hyn() }
    // tabelat kthehen në përdorim pak më vonë, kur nuk shihen më askund
    private fun ktheje(T: Array<Tabele>, l: Luajtes) { pl.add(Pl(t + 900, -1) { if (tab.size < 12 && l.krejt()) tab.add(T) }) }
    private fun largo(s: Skene, a: Akt) { s.A.remove(a); a.c.z = false; a.c.u = t; ktheje(a.t, a.l); brez++ }
    // drita dridhet; në çastin krejt të zi dikush del ose zhduket
    private fun drita(s: Skene, f: () -> Unit) { var q = .0; for ((a, d) in listOf(.7 to 70.0, .1 to 60.0, 1.0 to 120.0, .35 to 50.0, .85 to 70.0, .0 to .0)) { pas(q) { if (!s.fund) { s.err = a; brez++; if (a == 1.0) f() } }; q += d } }
    private fun mbyll(s: Skene) { s.fund = true; for (a in akt(s).toList()) largo(s, a); SK.remove(s) }
    /** pamje e re për kamerën k, e padukshme derisa të ndërrohet */
    private fun sken(k: Pllake, gati: (Skene) -> Unit) { val my = on; val z = SK.map { it.v }; val L = PM.filter { p -> p.n !in z && (k.s == null || p.n[0] != k.s!!.v[0]) }.sortedBy { it.u }; val p = nj(L.take(6))!!; val v = p.n; val zene = SK.map { it.kat }; val s = Skene(k, v); s.t = t + rn(.0, 2200.0); s.ti = t + rn(9e3, 2e4)
        s.kat = nj((0..23).filter { "bszk"[(it shr 1) % 4] == v[0] }.map { 24 - it }.filter { it !in zene }) ?: 24; SK.add(s)
        fun hyn(f: Figure) { if (my != on) { SK.remove(s); return }; p.f = f; p.u = t; s.bg = f; if (R.nextDouble() < .4) zgjidh(s, true)?.let { shto(s, it) }; gati(s) }
        val f = p.f; if (f != null) hyn(f) else sfond { P.figure(P.hap("kam/$v.webp")) }.pastaj { hyn(it) }.kap { SK.remove(s); if (my == on) pas(2500.0) { sken(k, gati) } } }
    private fun ndrro(k: Pllake, s: Skene) { k.zh = t + 300; brez++; pas(130.0) { val v = k.s; k.s = s; s.po = true; if (v != null) mbyll(v); k.b = "Kati ${s.kat}"; k.ok = true; k.lv = false; brez++ } }
    // çdo çerek sekonde: kush hyn, kush doli, kush është përpara
    private fun tik() { for (s in SK.toList()) { if (s.bg == null || s.fund) continue; var af = false; for (a in akt(s).toList()) { val u = koha(a, t); if (!a.c.lak && u > a.c.T + .1) { largo(s, a); continue }; val d = vend(a.c, u).map { it[1] }.filter { it > .25 }.minOrNull() ?: 99.0; a.z = (200 - d * 10).roundToInt(); if (d > .6 && d < 3) af = true }
        if (s.po && s.k.lv != af) { s.k.lv = af; brez++ }
        if (t > s.t && !s.pr) { val c = if (gjalle(s) < 2) zgjidh(s, false) else null; if (c != null) { shto(s, c); s.t = t + rn(4e3, 11e3) } else s.t = t + 700 }
        if (s.po && t > s.ti && !s.pr) { val a = akt(s).firstOrNull { it.c.lak }; if (a != null) { drita(s) { if (a in s.A) largo(s, a) }; s.ti = t + rn(9e3, 2e4) } else { val c = zgjidh(s, true); if (c != null) shto(s, c) { h -> drita(s, h) }; s.ti = t + (if (c != null) rn(7e3, 14e3) else 4e3) } } } }
    // klipet lexohen pak nga pak: gjithmonë pesë të reja gati, tjerat vetëm kur duhen
    private fun ngarko() { val e = KL.filter { it.g == null }; if (e.isEmpty()) return; if (KL.count { pushuar(it) && !it.lak } >= 5) { pas(700.0) { ngarko() }; return }; val z = SK.map { it.v }
        val c = nj(if (R.nextDouble() < .35) e.filter { c -> c.w != null && z.any { it in c.w } } else e.filter { it.w == null }) ?: nj(e)!!; val my = on; sfond { Klip(P.hap("kam/${c.n}.klip")) }.pastaj { c.g = it; if (my == on) ngarko() }.kap { if (my == on) pas(3000.0) { ngarko() } } }
    private fun rreth() { val L = TL.toMutableList().also { it.shuffle(R) }; fun tjeter(f: Pllake?) { val T = t + rn(5e3, 1e4); val k = nj(TL.filter { it !== f })!!; sken(k) { s -> pas(max(.0, T - t)) { ndrro(k, s); tjeter(k) } } }
        fun pare(i: Int) { if (i > 3) { tjeter(null); return }; sken(L[i]) { s -> ndrro(L[i], s); pare(i + 1) } }; pare(0) }
    /** thirret çdo kuadër; [po]: a shihet menyja */
    fun hap(dt: Double, po: Boolean) { val ms = dt * 1000; t += ms
        if (po != hapur) { hapur = po; on++; if (!po) { for (s in SK.toList()) mbyll(s); SK.clear(); for (k in TL) { k.s = null; k.ok = false; k.zh = .0; k.lv = false; k.b = "Nuk ka sinjal" }; for (c in KL) { c.g = null; c.z = false }; for (p in PM) p.f = null; tab.clear(); pl.removeAll { it.on == -1 } } else { ngarko(); rreth() }; brez++ }
        if (!po) { pl.clear(); return }
        var i = 0; while (i < pl.size) { val p = pl[i]; if (p.on != -1 && p.on != on) { pl.removeAt(i); continue }; if (t >= p.t) { pl.removeAt(i); p.f(); i = 0; continue }; i++ }
        tk += ms; if (tk > 250) { tk = .0; tik() }; for (s in SK) for (a in akt(s)) if (a.l.hap(ms) && s.po) brez++ }
    /** kornizat e një skene sipas radhës, nga më e largëta */
    internal fun trupat(s: Skene): List<Figure> = akt(s).sortedBy { it.z }.mapNotNull { it.l.para?.pamje }
    fun zhurme(k: Pllake) = t < k.zh || !k.ok
    val ora get() = t
    /** a ka nisur ndonjë kamerë (për provat) */
    fun gati() = TL.all { it.ok }
    private companion object { const val A0 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
        const val DHENA = "a1 113 * h0h4h8hChFgJgNgQgUfYfcfffjeneq|a2 27 * i0iEiUilio|a3 70 * c4d9dEeJeOeTfYfdfifk|a4 107 * h0h4h8hBhFhIhMhPhThWhahehhhlhl|a5 94 * g2g6gAgEgIgLgPgTgXgbgfgjgl|b1 64 bB,sC UFUFUFUFUFUFUFUFUF|b2 68 bC UUUUUUUUUUUUUUUUUUUU|b3 68 zA,kC UZUZUZUZUZUZUZUZUZUZ|d1 68 bA,kA,sD 6QJQWQfOgKgGgCg8g4g3|d2 47 bA,kA,sD iiidiYhUaQKQAQ|d3 58 bD,kD,sA 6JIJVJfHgEhAh6h3h3|d4 74 bD,kD,sA jijejbiXiTiPiMZKNJAJAJ|d5 59 zB 9LMLYLgJgFgBg7g4g3|d6 41 zC 6OMObPeWedel|i1 68 * WVWVWVWVWVWVWVWVWVWV|i2 60 * VPVPVPVPVPVPVPVPVP|i3 72 * WLWLWLWLWLWLWLWLWLWL|i4 68 * ZYZYZYZYZYZYZYZYZYZY|m1 92 * gigegbgXgTgPgMhIhEhBh7h3h2|m2 79 * khkdjZjVjRjMiIiEiAh5h3|m3 109 * h1h4h8hChFhJhMhQiTiXiaieihilim|m4 27 * hkhbhLh2h0|m5 90 * ehedeafWfTfPfLgIgEgBg7h3h3|m6 106 * bhbdbabWbTbPbMcIcFcBc8c4c0c0c0 oqomoioeoanWnSnOnLnHnDn9n5m1m1 fyfufpflfhfcfYfUfPfLfHfCf8f4f4|m7 78 * mimemZmVmQmQmQmQmNm9m0|m8 36 * l0l9lKlXlllp|n1 33 * ghgTjGs2s0 lukijUiFh1|n2 34 * f2fGeUeidwdw k0k3kIkYknkn|n3 113 * hhieiaiWiTjPjLjHjEkAk6k2k0k0l0 nznwnrmnmjmemalWlSlNkJkFkAk6j2|r1 24 * kkkakGk0|r2 30 * dkebfOg9g1|r3 37 * bibXcHc1c0d0 moldkMj5i0h0 gwglhYiJj5j0|r4 45 * hihghdhZhQh7h0|r5 37 * lkkdkTjIi5i0|s1 131 * lhlelalXlTlQlMlKlKlKlKlKlJlFlBl7l3l2|s2 105 * gigegagXgTgPgLgKgKgKjJsNtato|s3 101 * chcdcZcVcRcNcJcFcBd7d3d0d0d0 mrmnmjmemamWmSlOlKlGlBl7l3l1|s4 88 * ocoZoVnSnPnLnInFmCm8m5m3 cpclcgccdXdTdOeKeFeBe6f3|w1 87 * didfdbdXdTdPdLdIdEdAd6d4|w2 107 * lilflcmZmWmSmPnMnJnFnCn9o6o2o2|w3 75 * hihehagVgRfMfIeDe9e4d4|w4 103 * gigfgcgYgVgSgOhLhHhEhBh7h4h2|w5 89 * eheefafWfTfPfLgIgEgAg7h4|w6 87 * mhmemalWkSkOkLjHiDi9h5h3|w7 90 * fhfdfagWgTgPgLhIhEhBh7h3h3|w8 85 * kgkckYjVjRjOjKiGiDi9i6h4" }
}
