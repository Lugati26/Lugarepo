// I kafshuari brenda liftit: së pari kollitet, pastaj dridhet, pastaj hesht dhe zbehet, dhe në fund kthehet. Lojtari vendos a e nxjerr, a e shëron, a e lë.
package lugati.loja

import lugati.*
import lugati.m3.*
import lugati.njeri.*
import lugati.ui.*
import kotlin.math.*

/** si duket në secilën fazë: zbehja, venat, sytë */
private val PM = arrayOf(doubleArrayOf(.0, .0, .0), doubleArrayOf(.10, .05, .0), doubleArrayOf(.30, .22, .10), doubleArrayOf(.62, .66, .34))

class Brenda(private val L: Loja) {
    private val W = L.W; private val S = L.S
    /** pamja sipas fazës; thirret edhe kur figura e dikujt krijohet prapë */
    fun pamja(p: Actor, st: Int) { val m = PM[min(3, st)]; if (p.mesh["head"] == null) return; val u = p.inf.uInf; u.x = m[0]; u.y = m[1]; u.w = m[2]; p.twitch = if (st >= 2) .8 else .0; if (st >= 3) { p.pant = true; p.face = mapOf("jaw" to .05, "browDown" to .15, "frown" to .3); p.blinks = .3 } }
    /** kolla: trupi përkulet dhe dora shkon te goja */
    suspend fun kollitu(id: String, p: Actor?) { val f = H[id]!!.f; val x = if (p != null) cl(p.root.position.x * 1.1, -.7, .7) else L.pick(listOf(-.6, .6)); leshoje { S.kolla(f, if (p != null) 1.1 else .75, (if (f) 1.04 else .96) * rnd(.96, 1.05), x) }; if (p == null) { L.sleep(1.3); return }
        val i = if (R.r() < .5) 0 else 1; val F0 = p.face; val q = Vector3(); var t = .0; val F1 = F0 + mapOf("jaw" to .38, "squint" to .6, "browDown" to .55); p.face = F1
        L.until { dt -> t += dt; val g = cl(t / .22, .0, 1.0) * cl((1.75 - t) / .4, .0, 1.0); var b = .0; for (s in doubleArrayOf(.06, .42, .80)) { val e = (t - s - .05) / .085; b += exp(-e * e) }; p.lean = .20 * b + .05 * g; p.B("Head").getWorldPosition(q); val a = p.root.rotation.y; q.x += sin(a) * .13; q.z += cos(a) * .13; p.reach[i] = .94 * g * g * (3 - 2 * g); p.rt[i].copy(q); if (t > 1.2 && p.face !== F0) p.face = F0; t > 1.8 || p.gone }
        p.reach[i] = .0; p.lean = .0 }
    /** del përpara, mes lojtarit dhe derës, që të shihet mirë */
    private suspend fun para(id: String, r: Int): Pair<Actor, Boolean> { val p = L.ins.firstOrNull { it.e!!.id == id }; if (p == null) { val q = L.figura(id, r); q.look = null; return q to true }; W.yaw = if (p.root.position.x > 0) -.48 else .48; W.tI = 7.0; return p to false }
    private suspend fun kthehu(p: Actor, fsh: Boolean) { p.look = null; val s = p.ana; if (fsh) { L.prapa(p); return }; L.zeVendin(p, s); p.look = V(.0, 1.6, 1.3) }
    /** dikush u kollit ose po ndryshon: lojtari e sheh, e kontrollon me dritë dhe vendos */
    private suspend fun dyshim(id: String, st: Int, r: Int) {
        val G = L.G; val I = G.inf[id]; S.pre(id, 2); S.pre("ti", 2); val (p, fsh) = para(id, r); p.ana = if (p.root.position.x > 0) 1.0 else -1.0; if (I != null) pamja(p, st)
        if (!fsh) L.sleep(.35); if (st < 3) leshoje { kollitu(id, p) }; L.sleep(if (fsh) .1 else .8); leshoje { L.talk(null, if (st < 3) "kl1" else "kl2", gap = .0) }
        p.tel?.vendos(false); L.walk(p, .0, .10, "walk", 1.0, .0); W.yaw = .0; W.tI = 9.0; p.play(if (st == 3) "idle" else L.pick(listOf("nerv", "nerv2")), .4)
        if (st < 3) { L.sleep(.3); leshoje { L.talk(p, "kl") } } else { L.sub(emri(id), "…", 2.4); L.zo(p, "bz", .55); S.play("hb", .7) }
        if (L.ka("linda") && id != "linda" && I != null) { I.di = true; L.tip("Linda: " + emri(id) + " po ndryshon!", 4.0) } else if (G.keshille("L")) L.tip("Mbaje shtypur mbi trup dhe kontrolloje me dritë.", 5.0)
        L.D.nis(p, 1.32); val k = L.zgjidh(listOf(Zgj("nxirr", "Nxirre në katin tjetër", kq = true), if (G.kuti > 0) Zgj("ndihma", "Ndihma e parë (${G.kuti})") else null, Zgj("lere", "Lëre")), if (st < 3) 17.0 else 14.0, "lere") { dt -> if (st == 3 && R.r() < dt * .35) L.zo(p, "bz", .5) }; val pa = L.D.gjet; L.D.ndal(); if (I != null && pa) I.di = true
        if (k == "nxirr") { if (id !in G.nx) G.nx = G.nx + id; leshoje { L.talk(null, L.pick(listOf("nx1", "nx2")), gap = .0) }; p.face = mapOf("browUp" to .8, "frown" to .6); L.tip(emri(id) + " zbret në katin tjetër.", 3.0); L.sleep(.8) }
        else if (k == "ndihma") sheroj(id, p, r)
        kthehu(p, fsh); W.tI = 15.0 }
    /** ndihma e parë: plaga pastrohet dhe lidhet; te dikush i shëndoshë shkon kot */
    suspend fun sheroj(id: String, p: Actor, r: Int) { val G = L.G; val I = G.inf[id]; G.kuti--; L.hud(); L.talk(null, "nd1", gap = .1); S.play("sm2", .8); if (I == null) { L.talk(p, "kl", gap = .0); L.tip("Nuk kishte kafshim. Ndihma e parë shkoi kot.", 4.0); return }
        if (I.st < 3) L.talk(p, "rf", gap = .1); sheruar(id, p); G.fal = G.fal + id; L.arrit("mjeku"); var t = .0; val u = p.inf.uInf; val a = doubleArrayOf(u.x, u.y, u.w); L.vet(r) { dt -> t += dt; val k = 1 - cl(t / 1.6, .0, 1.0); u.x = a[0] * k; u.y = a[1] * k; u.w = a[2] * k; t > 1.6 }; p.twitch = .0; p.pant = false; p.face = mapOf("browUp" to .4, "smile" to .35); L.sleep(.5); L.talk(p, "fm", gap = .2); L.tip(emri(id) + " u shërua.", 3.5) }
    fun sheruar(id: String, p: Actor?) { val G = L.G; val e = L.hyrja(id); val I = G.inf.remove(id); e.sh = true; G.sher = G.sher + id; G.nx = G.nx - id; if (I != null) G.h = L.me1(G.h, I.i0); if (p?.nj != null) njolla(p, e.vk!!, e.an, "fashe") }
    /** kthehet në zombi: drita fiket dhe del para lojtarit */
    private suspend fun kthehet(id: String, r: Int) { var p = L.ins.firstOrNull { it.e!!.id == id }; if (p != null) { L.ins = L.ins - p; L.dalin.add(p) }; S.play("fa1", .6); if (p == null) p = L.figura(id, r); pamja(p, 3); val x = p.root.position.x; leshoje { kollitu(id, p) }; L.sleep(1.1); W.yaw = if (x > 0) -.43 else .43; W.tI = 7.0; L.sleep(.9); L.zo(p, "gz", .9); p.halt = true; p.twitch = 3.0; p.face = mapOf("jaw" to .6, "browDown" to .8, "wide" to .4); L.sleep(.8); L.D.ndal()
        S.play("snap"); W.powerT = .0; W.torchOn = false; W.ride = false; S.loop("lift", .0, .3); S.loop("buzz", .0, .1); W.yaw = .0; L.sleep(1.0); S.play("hb", 1.0); L.zo(p, "bz", 1.2, k = false); L.sleep(1.0); p.dead = true; p.inf.uTurn.v = 1.0; p.reach.fill(.0); p.lean = .0; p.root.position.set(.0, .0, .15); p.root.rotation.y = .0; L.dalin.remove(p); L.cur = p
        L.kill(p, emri(id) + " e kishte fshehur kafshimin.", "lifti") }
    /** thirret në çdo zbritje, para katit [e] */
    suspend fun rruga(e: Kat, r: Int) { val G = L.G; val I = G.inf; I.keys.removeAll { !L.ka(it) }
        G.ndih?.let { id -> G.ndih = null; if (L.ka(id) && G.kuti > 0) { S.pre(id, 2); S.pre("ti", 2); L.sleep(.5); val (p, fsh) = para(id, r); p.ana = if (p.root.position.x > 0) 1.0 else -1.0; L.walk(p, .0, .10, "walk", 1.0, .0); W.yaw = .0; W.tI = 9.0; p.play("idle", .4); sheroj(id, p, r); kthehu(p, fsh); W.tI = 15.0; return } }
        if (L.ka("mjeku")) { val id = I.keys.firstOrNull { it != "mjeku" && G.i - I[it]!!.i0 >= 1 }; if (id != null) { S.pre(id, 2); L.sleep(.7); S.play("sm1", .6); val p = L.ins.firstOrNull { it.e!!.id == id }; sheruar(id, p); if (p != null) pamja(p, 0); L.tip("Dr. Iliri gjeti një kafshim te " + emri(id) + " dhe e pastroi.", 5.0); L.sleep(.9); val l = S.say(id, "fm", .8); L.chk(r); if (l != null) { L.sub(emri(id), l.t, l.d + .6); p?.say(l); L.sleep(l.d + .3) }; return } }
        var ev: Pair<String, Int>? = null; for ((id, q) in I) { if (id in G.nx) continue; val st = min(4, floor((G.i - q.i0) * L.ve().hap + .001).toInt()); if (st > q.st && (ev == null || st > ev.second)) ev = id to st }
        if (ev != null) { I[ev.first]!!.st = ev.second; if (ev.second == 4) { kthehet(ev.first, r); return }; for (p in L.ins) if (p.e!!.id == ev.first) pamja(p, ev.second) }
        else if (e.kl != 0 && G.test == null) { val A = G.saved.filter { I[it] == null && it !in G.nx && S.line(it, "kl") != null }; if (A.isNotEmpty()) ev = A[(G.i * 7 + 3) % A.size] to e.kl }
        val (id, st) = ev ?: return; if (st > 1) { L.sleep(.5); dyshim(id, st, r); return }
        // herën e parë vetëm dëgjohet
        S.pre(id, 2); S.pre("ti", 2); L.sleep(.6); val p = L.ins.firstOrNull { it.e!!.id == id }; leshoje { kollitu(id, p) }; L.sleep(.7); val di = L.ka("linda") && I[id] != null; L.tip(if (di && id != "linda") "Linda: " + emri(id) + " po ndryshon!" else "Dikush në lift u kollit.", 4.0); if (di) I[id]!!.di = true
        if (L.zgjidh(listOf(Zgj("pyet", "Kush u kollit?"), Zgj("lere", "Lëre")), 6.0, "lere") == "pyet") dyshim(id, 1, r) }
    /** në kat dalin ata që i nxori lojtari */
    suspend fun nxirri(r: Int) { val G = L.G; val N = G.nx.filter { L.ka(it) }; if (N.isEmpty()) { G.nx = emptyList(); return }; W.flick = .03; L.doors(.0); for (id in N) { val Q = nis { L.figura(id, r) }.kap(); val p = Q.await(); W.yaw = if (p.root.position.x > 0) -.45 else .45; W.tI = 9.0; L.sleep(.5); W.yaw = .0; W.tI = 22.0; val keq = (G.inf[id]?.st ?: 0) > 2; val t = L.largo(id); L.zbret(id, r, Q, keq); L.tip(t.ifEmpty { emri(id) + " nuk ishte i kafshuar. Po zbret nga shkallët." }, 4.5) }; L.sleep(1.4) }
}
