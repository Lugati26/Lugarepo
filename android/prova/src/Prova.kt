package lugati.prova

import lugati.*
import lugati.bota.*
import lugati.m3.*
import lugati.loja.*
import lugati.njeri.*
import lugati.ui.*
import java.io.File
import javax.imageio.ImageIO

lateinit var GLD: GlDesk; lateinit var PL: PlatDesk
val DAL: File get() = File(System.getProperty("dalja", "."))
fun ruajFoto(n: String) { ImageIO.write(GLD.foto(), "png", File(DAL, "$n.png")) }
/** e çon punën deri në fund: koha ecën vetëm kur sfondi është i lirë */
fun <T> prit(p: Premtim<T>, sek: Double = 120.0): T { val t0 = System.nanoTime(); while (!p.perfundoi) { val po = PL.punet.get(); Koha.puno(Koha.tani + (if (po > 0) .0 else 5.0)); if (!p.perfundoi && po > 0) Thread.sleep(1); if ((System.nanoTime() - t0) / 1e9 > sek) throw Error("nuk përfundoi") }; var e: Throwable? = null; p.kap { e = it }; Koha.puno(Koha.tani); e?.let { throw it }; @Suppress("UNCHECKED_CAST") return p.vlera as T }
fun nisGl() { GLD = GlDesk.hap(System.getProperty("gl") == "mesa"); PL = PlatDesk(File(System.getProperty("asete"))); P = PL; KanDesk.dosja = File(System.getProperty("shkronja")); UI.gjereF = { t, f, m -> KanDesk.shk(f, 100.0).getStringBounds(t, KanDesk.FRC).width * m / 100 }; Bota.shpejt = true; println(GLD.getString(0x1F01) + " | " + GLD.getString(0x1F02)) }
fun bota(iw: Double, ih: Double, dpr: Double, low: Boolean = false): Bota { val W = Bota(GLD, low); W.iw = iw; W.ih = ih; W.dpr = dpr; W.size(); GLD.ekran(W.R!!.w, W.R!!.h); prit(nis { W.load() }); return W }

fun main(a: Array<String>) {
    if (a.getOrNull(0) == "mp3") return mp3Prova(File(a[1]), File(a[2])); if (a.getOrNull(0) == "zeri") return zeriProva(); if (a.getOrNull(0) == "robot") return robotProva(a.drop(1))
    Koha.gabim = { it.printStackTrace(); if (System.getProperty("rreptë") != null) System.exit(1) }; nisGl()
    when (a.getOrNull(0)) {
        "pamje" -> pamjeProva(a.drop(1))
        "bota" -> { val W = bota(360.0, 640.0, 1.6)
            for (k in (a.getOrNull(1) ?: "banesa,spital,zyra,bodrum").split(',')) { prit(nis { W.theme(k) }); W.t = .0; W.door = .0; W.torchOn = true; W.yaw = .0; W.yawS = .0; W.pitS = .0; W.skip = true; repeat(40) { W.frame(.05) }; W.skip = false; val t0 = System.nanoTime(); W.frame(.05); GLD.finish(); println("$k ${(System.nanoTime() - t0) / 1000000} ms, vizatime ${W.V_.vizatime}, trekëndësha ${W.V_.trekendsha}, gabim GL ${GLD.getError()}"); ruajFoto("k_$k") }
            W.yaw = Math.PI; W.yawS = Math.PI; W.frame(.05); ruajFoto("k_pas"); W.yaw = .0; W.yawS = .0; W.door = 1.0; R.g.setSeed(5); repeat(5) { W.dent(.8) }; W.gap = .06; repeat(9) { W.skip = true; W.frame(.05) }; W.skip = false; W.frame(.05); ruajFoto("k_mbyllur") }
        "njer" -> njerProva(File(a[1]))
        "foto" -> njerFoto(a.getOrNull(1)?.split(',') ?: emptyList())
        "duar" -> duarProva(File(a[1]))
        "rreg" -> rregProva(File(a[1]))
        else -> println("bota")
    }
    System.exit(0)
}

suspend fun merrModel(id: String): Model = sfond { parse(P.hap("m/$id.bin")) }.await()
/** krahason kockat me ato të lojës në faqe (njer.js) */
fun njerProva(f: File) { Q.low = true; prit(AN.load()); val J = obj(Json(f.readText()).lexo())
    for ((id, o) in listOf("arberi" to Op(), "teuta" to Op(f = true), "z1" to Op(z = true, cut = true, blinks = .0, twitch = .8), "strategi" to Op(cloth = "#747474"))) {
        val h = prit(nis { merrModel(id) }); val p = Actor(h, id, o); R.lcg = 12345; p.t = R.r() * 9; p.blinkT = 1 + R.r() * 2; p.twT = 1 + R.r() * 3; p.br = R.r() * 6; if (id == "strategi") p.larg = .08; val L = lst(J[id]).map { q -> lst(q).map { num(it) }.toDoubleArray() }; var k = 0; var mx = .0; var mw = .0; var kE = -1; var kn = ""; var shuma = .0
        fun ru() { val q = L[k]; p.root.updateMatrixWorld(true); p.bones.forEachIndexed { i, b -> for (c in 0..15) { val d = Math.abs(b.matrixWorld.e[c] - q[i * 16 + c]); shuma += d; if (d > mx) { mx = d; if (d > .003 && kE < 0) { kE = k; kn = b.name + "[" + c + "] " + b.matrixWorld.e[c] + " / " + q[i * 16 + c] } } } }; for (i in p.w.indices) { val d = Math.abs(p.w[i] - q[p.bones.size * 16 + i]); if (d > mw) { mw = d; if (d > .003 && kE < 0) { kE = k; kn = "w$i ${p.w[i]} / ${q[p.bones.size * 16 + i]}" } } }; k++ }
        fun u(n: Int, dt: Double = .05) { for (i in 0 until n) { p.update(dt, Vector3(.0, 1.6, 1.4)); ru() } }
        p.root.position.set(.1, .0, -2.0); p.root.rotation.y = .3; p.play("idle", .0); u(12); p.play("walk", .3); u(4); p.play("talk2", .35); u(6); p.face = mapOf("jaw" to .5, "browUp" to .4, "sneer" to .3); p.jr = .2; u(6); val v = doubleArrayOf(.0, .12, 9.0, .1, .25, .0, .22, .4, 12.0, .4, .6, 3.0); p.say(Fjali(v, .7, "0123456789876543210000")); u(16)
        p.say(Fjali(v, .7)); u(12); p.reach[0] = .8; p.rt[0].set(.4, 1.3, -1.5); u(4); p.reach[1] = .5; p.rt[1].set(-.2, 1.2, -1.6); p.tilt = .15; p.lean = .1; p.pant = true; u(6); p.reach.fill(.0); p.tilt = .0; p.lean = .0; p.pant = false; p.root.position.z = -.3; p.root.rotation.y = .0; p.muri = -.095; p.play("z_bang", .2); u(14); p.muri = Double.NaN
        if (id != "z1") { p.root.position.set(.3, .0, .5); p.root.rotation.y = -.4; val E = Hapat(p); p.ec = E; E.shko(-.6, .62, .75, Hapat.Os(T = 1.2, n = 4, vx = .2, vz = .3)); u(30); E.mbaj(-1.0, {}, .05, null); u(16); p.godit = true; u(20); E.kthehu(-1.0, false, .1); u(44); E.mbaj(-1.0, {}, .0, null); u(20); E.kthehu(-1.0, true, .0); u(20); p.play("walk", .28); p.mv++; u(12) }
        else { p.play("z_idle", .0); for (i in 0 until 70) { p.gait(.3 + 4.2 * Math.pow(i / 70.0, 2.3)); u(1) }; p.play("z_run", .12, 1.1); u(10) }
        println("$id: $k hapa, ndryshimi më i madh te kockat %.5f, te mimika %.5f, mesatarisht %.6f%s".format(mx, mw, shuma / k / p.bones.size / 16, if (kE >= 0) "  I PARI te hapi $kE: $kn" else "")); R.lcg = 0 }
}

fun rregProva(f: File) { val L = ArrayList<String>(); fun ty(e: Kat) = listOf(e.k, e.id, if (e.again) 1 else 0, (e.sg ?: emptyList()).joinToString("+"), e.gj, if (e.dr) 1 else 0, e.kl, e.vk ?: "", e.an, e.nj ?: "", e.z ?: "", (e.s ?: emptyList()).joinToString("+"), e.t, if (e.s2) 1 else 0).joinToString(":")
    val t0 = System.nanoTime(); for (i in 0 until 120) { val r = fara("lugati$i"); val a = radha(emptyList(), 0, r, doubleArrayOf(.25, .5, .7)[i % 3]); L.add(a.joinToString(" ") { ty(it) }); val n = intArrayOf(4, 8, 12, 16, 20)[i % 5]; val c = a.map { it.kopje() }.toMutableList(); if (i % 2 == 1) for (j in n + 2 until minOf(n + 4, 24)) if (c[j].k == 'M') { val o = c[j]; c[j] = Kat(if (i % 4 == 1) 'H' else 'M', "arberi").also { it.again = true; if (i % 4 != 1) it.sg = listOf("kafsh", "sy"); it.dr = o.dr; it.kl = o.kl }; break }
        val b = radha(c, n, r, .5, Sasi(), if (i % 3 != 0) listOf("linda", "roja") else emptyList()); L.add(b.joinToString(" ") { ty(it) }); L.add(listOf(r(), r(), gjasa("roja", i % 24, i % 2 == 1), gjasa("plaka", i % 24, false)).joinToString(" ") { "%.9f".format(java.util.Locale.US, it) }) }
    val u = { y: Int, m: Int, d: Int, h: Int, q: Int -> java.util.GregorianCalendar(java.util.TimeZone.getTimeZone("UTC")).also { it.clear(); it.set(y, m, d, h, q) }.timeInMillis }; L.add(sot(u(2026, 11, 27, 23, 30))); L.add(sot(u(2026, 6, 1, 21, 59))); L.add(sot(u(2026, 6, 1, 22, 1))); L.add(data("2026-03-05")); L.add(data("2026-03-05", true))
    L.add(rezultati(Dite("2026-12-27", "1101011", false, 0, 0, 17, 0), "X").replace("\n", "|")); L.add(rezultati(Dite("2026-12-27", "110101111111111111111110", true, 9, 71, 0, 0), "X").replace("\n", "|"))
    val W = f.readText().split("\n"); var keq = 0; for (i in 0 until maxOf(W.size, L.size)) if (W.getOrNull(i) != L.getOrNull(i)) { if (keq++ < 3) { println("NDRYSHON rreshti $i"); println("  faqja  " + W.getOrNull(i)); println("  kotlin " + L.getOrNull(i)) } }; println("rregullat: ${L.size} rreshta, $keq ndryshime, ${(System.nanoTime() - t0) / 1000000} ms")
    // ruajtja
    val k = radha(); val s = json(k.map { it.mare() }); val b = lst(Json(s).lexo()).map { Kat.nga(obj(it)) }; println("ruajtja: " + (k.map { ty(it) } == b.map { ty(it) }) + ", " + (json(Json("""{"a":"b\"\\n ë","c":[1,2.5,null,true]}""").lexo())))
}

fun duarProva(f: File) { Q.low = true; val W = bota(200.0, 300.0, 1.0, true); prit(AN.load()); val J = obj(Json(f.readText()).lexo()); val cam = Vector3(.0, 1.6, 1.4)
    fun nisP(id: String, o: Op = Op()): Actor { val h = prit(nis { merrModel(id) }); val p = Actor(h, id, o); R.lcg = 777; p.t = R.r() * 9; p.blinkT = 1 + R.r() * 2; p.twT = 1 + R.r() * 3; p.br = R.r() * 6; W.s.add(p.root); return p }
    class K(val n: String) { val L = lst(J[n]); var k = 0; var mx = .0; var kE = -1; var kn = ""
        fun ru(vararg P: Actor) { val q = lst(L[k]); var o = 0; for (p in P) { p.root.updateMatrixWorld(true); for (b in p.bones) for (c in 0..15) { val d = Math.abs(b.matrixWorld.e[c] - num(q[o++])); if (d > mx) { mx = d; if (d > .003 && kE < 0) { kE = k; kn = p.id + " " + b.name + "[" + c + "] " + b.matrixWorld.e[c] + " / " + num(q[o - 1]) } } } }; k++ }
        fun fund() = println("$n: $k/${L.size} hapa, ndryshimi %.5f%s".format(mx, if (kE >= 0) "  I PARI te hapi $kE: $kn" else "")) }
    fun gj(n: String, p: Actor) { val L = ArrayList<DoubleArray>(); p.root.traverse { o -> if (o is Mesh && o !is SkinnedMesh) { val G = o.geometry; val P = G.position; val N = G.normal; val a = DoubleArray(9); a[0] = G.n.toDouble(); a[1] = G.index.size.toDouble(); for (i in 0 until G.n) { a[2] += P[i * 3]; a[3] += P[i * 3 + 1]; a[4] += P[i * 3 + 2]; a[5] += P[i * 3].toDouble() * P[i * 3 + 1] * (i % 7); if (N != null) { a[6] += N[i * 3].toDouble() * (i % 5); a[7] += N[i * 3 + 1].toDouble() * (i % 5); a[8] += N[i * 3 + 2].toDouble() * (i % 5) } }; L.add(a) } }
        val W2 = lst(J[n]); println("$n: ${L.size}/${W2.size} forma"); for (i in 0 until maxOf(L.size, W2.size)) { val x = L.getOrNull(i); val y = W2.getOrNull(i)?.let { lst(it).map { q -> num(q) } }; val keq = x == null || y == null || (0..8).any { Math.abs(x[it] - y[it]) > (if (it < 2) .1 else if (it < 6) .02 else .5) }; if (keq) println("   NDRYSHON $i\n     k " + x?.joinToString(" ") { "%.3f".format(it) } + "\n     w " + y?.joinToString(" ") { "%.3f".format(it) }) } }
    run { val p = nisP("arberi"); val t0 = System.nanoTime(); val t = Telefoni(p, 1).lidh(); println("telefoni ${(System.nanoTime() - t0) / 1000000} ms"); val k = K("tel"); p.play("idle", .0); t.vendos(true, true); fun u(n: Int) { for (i in 0 until n) { p.update(.05, cam); k.ru(p) } }; u(20); t.vendos(false); u(80); t.bie = true; t.vendos(true); u(40); t.bie = false; u(40); k.fund(); gj("g_tel", p) }
    run { val p = nisP("teuta", Op(f = true)); val t = Telefoni(p, 0).lidh(); val k = K("telM"); p.play("idle", .0); t.vendos(true, true); for (i in 0 until 20) { p.update(.05, cam); k.ru(p) }; t.vendos(false); for (i in 0 until 70) { p.update(.05, cam); k.ru(p) }; k.fund() }
    run { val p = nisP("strategi", Op(cloth = "#747474")); p.larg = .08; val t = Telefoni(p, 1).lidh(); val k = K("telS"); p.play("idle", .0); fun u(n: Int) { for (i in 0 until n) { p.update(.05, cam); k.ru(p) } }; u(20); t.vendos(true, true); u(20); t.vendos(false); u(80); t.vendos(true); u(40); p.play("walk", .2); u(20); k.fund(); gj("g_telS", p) }
    run { val p = nisP("roja"); val t0 = System.nanoTime(); val m = Mbajtja(p, W); println("duart ${(System.nanoTime() - t0) / 1000000} ms"); val k = K("dera"); W.door = .3; W.leaves(.02); p.play("idle", .0); p.root.position.set(.1, .0, .65); p.root.rotation.y = Math.PI; m.ngjit(-1.0); fun u(n: Int) { for (i in 0 until n) { p.update(.05, cam); k.ru(p) } }; for (i in 0 until 30) { W.door = minOf(1.0, W.door + .03); W.leaves(.05); u(1) }; m.lesho(); u(20); val q = Qortimi(p); q.ngrit(); u(25); q.ul(); u(12); k.fund() }
    run { val p = nisP("z1", Op(z = true, cut = true, blinks = .0, twitch = .8)); val z = Kapja(p, W); val k = K("kapja"); p.play("z_idle", .0); W.door = .2; W.leaves(.02); p.root.position.set(.0, .0, -.45); z.kap(1.35); fun u(n: Int) { for (i in 0 until n) { p.update(.05, cam); k.ru(p) } }; for (i in 0 until 25) { W.door = maxOf(.0, W.door - .01); W.leaves(.05); u(1) }; z.lesho(); u(10); W.door = 1.0; W.gap = .06; W.leaves(.02); z.fut(1.2); u(30); z.lesho(); u(16); W.gap = .0; W.leaves(.02); k.fund() }
    run { val a = nisP("puntori"); prit(nis { kapela(a, "#4a4234", true) }); val p = nisP("plaku"); prit(nis { kapela(p, "#2c3a31") }); gj("g_kapA", a); gj("g_kapB", p); a.root.position.set(.35, .0, -1.0); a.root.rotation.y = -.9; p.root.position.set(-.3, .0, -1.0); p.root.rotation.y = .9; a.play("idle", .0); p.play("idle", .0); R.lcg = 4242; val c = Cifti(a, p, W.s, W); val k = K("cifti"); var z = 0; fun u(n: Int) { for (i in 0 until n) { a.update(.05, cam); p.update(.05, cam); k.ru(a, p) } }; c.nxjerr(); u(24); c.jep { z++ }; u(110); c.pi(); u(70); c.pusho(); u(12); k.fund(); println("shkrepsa: $z herë"); a.dispose(); p.dispose() }
    run { val q = nisP("z4", Op(z = true, f = true)); val P0 = q.h.pjesa("head").g.position.copyOf(); prit(nis { jehona(q) }); gj("g_jeh", q); val P1 = q.h.pjesa("head").g.position; var d = .0; for (i in P0.indices) d += Math.abs(P1[i] - P0[i]); println("jehona: flokët %.3f / %.3f".format(d, num(J["jehD"]))); val l = nisP("z3", Op(z = true)); lugati(l); gj("g_lug", l); val z = nisP("genci"); zekri(z); gj("g_zek", z) }
}

/** njerëzit në të njëjtat poza e kamera si web2.js */
fun njerFoto(V: List<String>) { val W = bota(360.0, 640.0, 1.6); prit(AN.load()); prit(nis { W.theme("banesa") }); val L = ArrayList<Actor>(); val D = mapOf("jaw" to .32, "upUp" to .3, "lowDown" to .35, "sneer" to .35, "browDown" to .5)
    fun reset() { L.forEach { it.dispose() }; L.clear(); R.lcg = 0; W.pos.set(.0, 1.63, 1.42); W.pl[2].position.set(.0, 2.22, .95); W.ex = 1.3; W.hallT = 1.0; W.flick = .0; W.t = .0; W.door = .0; W.gap = .0; W.torchOn = true; W.yaw = .0; W.yawS = .0; W.pitch = .0; W.pitS = .0; W.mbuluar = false; W.mir = false; W.zj = null; W.skip = true; repeat(40) { W.frame(.05) } }
    fun nisP(id: String, o: Op = Op(), f: (suspend (Actor) -> Unit)? = null): Actor { R.lcg = 0; val h = prit(nis { merrModel(id) }); val p = Actor(h, id, o); W.s.add(p.root); p.setEnv(null, 1.0); prit(p.ready()); p.root.position.set(.0, .0, -1.15); R.lcg = 777; p.t = R.r() * 9; p.blinkT = 1 + R.r() * 2; p.twT = 1 + R.r() * 3; p.br = R.r() * 6; L.add(p); if (f != null) { prit(nis { f(p) }); prit(p.ready()); p.setEnv(null, 1.0) }; return p }
    fun u(n: Int) { for (i in 0 until n) for (p in L) p.update(.05, W.c.position) }
    val F = linkedMapOf<String, () -> Unit>(
        "arberi" to { val p = nisP("arberi"); W.pos.set(.0, 1.6, -.1); p.play("idle", .0); u(10) }, "linda" to { val p = nisP("linda", Op(f = true)); W.pos.set(.0, 1.55, -.1); p.play("idle", .0); p.face = mapOf("smile" to .6, "browUp" to .4); u(10) },
        "z1" to { val p = nisP("z1", Op(z = true, cut = true, blinks = .0, twitch = .8)); p.face = D; p.jr = .25; W.pos.set(.0, 1.55, -.1); p.play("z_idle", .0); u(10) }, "z2" to { val p = nisP("z2", Op(z = true, cut = true, blinks = .0, twitch = .8)); p.face = D; p.jr = .25; p.play("z_walk", .0); u(10) },
        "lugati" to { val p = nisP("z3", Op(z = true, cut = true, blinks = .0, twitch = .35, tint = "#8f9a94", cloth = "#4b443b")) { lugati(it) }; p.face = D; W.pos.set(.0, 1.5, .5); p.play("z_idle", .0); u(10) },
        "infekt" to { val p = nisP("arberi", Op(inf = doubleArrayOf(.9, .5, .3, .5), bp = doubleArrayOf(-.075, 1.515, .05, .09), blinks = .0, twitch = 1.0, breath = .0)); W.pos.set(.0, 1.6, -.1); p.play("idle", .0); u(10) },
        "strategi" to { val p = nisP("strategi", Op(cloth = "#747474")) { it.larg = .08 }; val t = Telefoni(p, 1).lidh(); t.vendos(true, true); W.pos.set(-.25, 1.6, -.15); W.yaw = -.18; W.yawS = -.18; p.play("idle", .0); u(14) },
        "cifti" to { val a = nisP("puntori", Op(tint = "#dcbf9f", cloth = "#7d6a4e")) { kapela(it, "#4a4234", true) }; val b = nisP("plaku", Op(tint = "#e2c6ae", cloth = "#8d9bb0")) { kapela(it, "#2c3a31") }; for (k in listOf("helmet", "tools")) a.mesh[k]?.visible = false; a.root.position.set(.35, .0, -1.0); a.root.rotation.y = -.9; b.root.position.set(-.3, .0, -1.0); b.root.rotation.y = .9; W.pos.set(.0, 1.5, .35); a.play("idle", .0); b.play("idle", .0); R.lcg = 4242; val c = Cifti(a, b, W.s, W); c.nxjerr(); u(24); c.jep { }; u(64) },
        "jehona" to { val p = nisP("z4", Op(z = true, f = true, cut = true, blinks = .0, twitch = .8, tint = "#b9c2ae")) { jehona(it) }; R.lcg = 999; p.face = D; W.pos.set(.0, 1.6, .05); p.play("z_idle", .0); u(10) }, "zekri" to { val p = nisP("genci", Op(tint = "#e6c4ac", cloth = "#4a5a3c")) { zekri(it) }; W.pos.set(.0, 1.6, -.1); p.play("idle", .0); u(10) },
        "pasqyra" to { val p = nisP("ti"); p.root.traverse { it.layers = 2 }; p.setEnv(W.env0, 1.0); p.root.position.set(.0, .0, 1.02); p.face = mapOf("frown" to .08); val q = nisP("linda", Op(f = true)); q.setEnv(W.env0, .9); q.root.position.set(.6, .0, .62); q.root.rotation.y = -.75; W.door = 1.0; W.pos.set(.0, 1.63, 1.0); W.yaw = Math.PI; W.yawS = Math.PI; W.torchOn = false; W.mir = true; W.pl[2].position.set(.0, 2.05, 1.55); p.play("idle", .0); q.play("idle", .0); u(10) },
        "gropa" to { R.lcg = 5; W.door = 1.0; W.pos.set(.0, 1.5, 1.2); repeat(5) { W.dent(.8) }; W.gap = .06; R.lcg = 0 },
        "dera" to { val p = nisP("roja"); p.setEnv(W.env0, .9); p.root.position.set(.5, .0, .62); p.root.rotation.y = Math.PI; W.door = .95; val m = Mbajtja(p, W); p.play("idle", .0); m.ngjit(1.0); u(20); W.pos.set(-.25, 1.6, 1.42) })
    for ((k, f) in F) { if (V.isNotEmpty() && k !in V) continue; reset(); f(); R.lcg = 0; W.skip = true; repeat(14) { W.frame(.05) }; W.skip = false; W.frame(.05); GLD.finish(); val e = GLD.getError(); println("$k: vizatime ${W.V_.vizatime}, trekëndësha ${W.V_.trekendsha}${if (e != 0) ", GABIM GL $e" else ""}"); ruajFoto("k_n_$k") }
}

fun mp3Prova(d: File, o: File) { val L = d.listFiles()!!.filter { it.name.endsWith(".mp3") }.sortedBy { it.name }; var sek = .0; val t0 = System.nanoTime()
    for (f in L) { val p = lugati.ze.Mp3.zberthe(f.readBytes()); sek += p.gjatesia; val b = java.nio.ByteBuffer.allocate(p.s.size * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN); b.asShortBuffer().put(p.s); File(o, f.name.removeSuffix(".mp3") + ".pcm").writeBytes(b.array()) }
    val dt = (System.nanoTime() - t0) / 1e9; println("${L.size} skedarë, %.0f s tingull në %.2f s".format(sek, dt)) }

/** i njëjti varg si zeri.js, i ruajtur si dal/zeri_k.s16 */
fun zeriProva() { PL = PlatDesk(File(System.getProperty("asete"))); P = PL; val HZ = 48000; val T = 30; R.lcg = 4321; val m = lugati.ze.Mikser(HZ) { R.r() }; val S = lugati.ze.Zeri(m); prit(S.init()); prit(nis { while (S.zo("mz", .0) < 0) fli(10.0) }); for (i in listOf("ti", "puntori", "z5", "zekri")) prit(S.pre(i)); prit(nis { fli(300.0) }); R.lcg = 0
    val L = ArrayList<Pair<Double, () -> Unit>>(); fun at(t: Double, f: () -> Unit) { L.add(t to f) }; var rg: lugati.ze.Zeri.Zilja? = null; fun say(i: String, k: String, g: Double, kor: Boolean = false, z: Boolean = false) { val p = nis { S.say(i, k, g, kor, z) }; var n = 0; while (!p.perfundoi && n++ < 999) Koha.puno(Koha.tani) }
    at(.0) { R.lcg = 7; S.loop("lift", .5, .5); R.lcg = 0 }; at(.2) { S.play("ding") }; at(1.0) { S.play("open", .75) }; at(1.6) { S.play("close", .8, k = true) }; at(2.4) { S.muffle(1.0) }; at(2.6) { S.play("close", .8, k = true) }; at(3.6) { S.muffle(.0) }; at(4.0) { say("ti", "intro", 1.0) }; at(5.0) { S.play("bang1", 1.2, p = -.6, k = true) }; at(6.0) { S.play("ding", .3, 1.5) }
    at(7.0) { R.lcg = 99; S.zo("gz", 1.0, p = .4, kor = true); S.zo("rz", 1.2, kor = true); S.zo("hz", 1.0, .9) }; at(8.2) { S.loop("lift", .8, .5, 1.15) }; at(9.0) { say("puntori", "hi", 1.05, true) }; at(10.4) { S.brenda("puntori") }; at(11.0) { S.muffle(1.0) }; at(12.0) { for (i in 0 until 8) S.play(listOf("bang1", "bang2", "bang3", "boom", "break")[i % 5], 1.2, d = i * .05, k = i % 2 == 1) }; at(15.0) { rg = S.ring() }; at(17.0) { rg!!.hap() }; at(19.3) { rg!!.ndal() }; at(20.0) { S.muffle(.0) }; at(20.2) { say("z5", "hi", 1.5, true, true) }; at(24.0) { S.cut() }; at(25.0) { R.lcg = 8; S.loop("dread", .6, 1.0); R.lcg = 0 }; at(27.0) { S.hush() }; at(28.0) { S.mute() }
    val n = HZ * T / 512; val o = ShortArray(n * 1024); var j = 0; val t0 = System.nanoTime(); var mx = 0L; for (i in 0 until n) { while (j < L.size && Math.ceil(L[j].first * HZ / 512) <= i) L[j++].second(); val a = System.nanoTime(); m.hap(o, i * 1024); mx = maxOf(mx, System.nanoTime() - a) }; println("${T} s zë në ${(System.nanoTime() - t0) / 1000000} ms, copa më e ngadaltë %.2f ms".format(mx / 1e6)); val b = java.nio.ByteBuffer.allocate(o.size * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN); b.asShortBuffer().put(o); File(DAL, "zeri_k.s16").writeBytes(b.array()) }
