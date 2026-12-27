// Dalja në korridor: lojtari del vetë, merr çka mundet nga dyshemeja dhe kthehet para se të arrijnë zombitë.
// Koha niset me hapin e parë. Kamera ecën vërtet nëpër korridor; në kthim ecën mbrapsht dhe i sheh ata që vijnë.
package lugati.loja

import lugati.*
import lugati.m3.*
import lugati.bota.*
import lugati.njeri.*
import lugati.ui.*
import kotlin.math.*

private val GJ = mapOf("bat" to ("Bateria" to "+50%"), "kuti" to ("Ndihma e parë" to "+1"), "vegla" to ("Veglat" to "Dera +30%"))

/** një send në dysheme */
class Send(@JvmField val k: String) {
    @JvmField val g = Group(); @JvmField var x = .0; @JvmField var z = .0; /** u mor */ @JvmField var m = false; @JvmField var t = .0; @JvmField var p0: Vector3? = null; private val G = ArrayList<Geometry>(); private val T = ArrayList<Tekstur>(); @JvmField val sm: Material
    private fun cv(w: Int, h: Int, f: (Kanavace, Double, Double) -> Unit): Tekstur { val c = P.tabele(w, h); f(c, w.toDouble(), h.toDouble()); return fotoTex(c.foto()).also { T.add(it) } }
    private fun rr() = lugati.m3.R.r()
    private fun mes(c: Kanavace, t: String, x: Double, y: Double, f: Shkr, m: Double, b: Boje) = c.tekst(t, x - UI.gjere(t, f, m) / 2, y, f, m, b)
    /** gërvishtje, pluhur dhe skaje të ngrëna mbi ngjyrën */
    private fun vjet(g: Kanavace, w: Double, h: Double, n: Int) { for (i in 0 until n) { val x = rr() * w; val y = rr() * h; val a = rr() * 6.3; val l = 6 + rr() * w * .16; val e = rr() < .5; val o = .08 + rr() * .28; g.vije(Rruge().niset(x, y).vije(x + cos(a) * l, y + sin(a) * l), .6 + rr() * 1.6, Boje(if (e) rgba(255, 250, 240, o) else rgba(10, 8, 6, o)), false) }
        g.kuti(.0, .0, w, h, Boje.lin(.0, .0, .0, h, .0 to "#140e0800", .7 to "#140e081a", 1.0 to "#120c078c")); for (i in 0 until ceil(w * .9).toInt()) { val o = rr() * .35; val e = (rr() * 4).toInt(); val x = if (e < 2) rr() * w else if (e == 2) rr() * 5 else w - rr() * 5; val y = if (e < 2) (if (e == 1) h - rr() * 7 else rr() * 5) else rr() * h; g.kuti(x, y, 1 + rr() * 3, 1 + rr() * 3, Boje(rgba(22, 16, 10, o))) } }
    private fun M(c: String, r: Double = .55, m: Double = .0, map: Tekstur? = null) = Material.std(c, r, m, .7).also { it.map = map }
    private fun add(q: Geometry, m: Material, x: Double = .0, y: Double = .0, z: Double = .0, rx: Double = .0, ry: Double = .0, rz: Double = .0) { G.add(q); val o = Mesh(q, m); o.position.set(x, y, z); o.rotation.set(rx, ry, rz); o.castShadow = true; o.receiveShadow = true; g.add(o) }
    private fun C(r: Double, h: Double, n: Int = 14, r2: Double = r) = Forma.cilinder(r2, r, h, n)
    /** një kuti me fytyrë të vizatuar përpara, anash e lart me ngjyrën e vet */
    private fun kuti(w: Double, h: Double, d: Double, f: Material, c: String, r: Double, m: Double, y: Double) { val b = Forma.kuti(w, h, d); val ix = b.index!!; fun pj(i: IntArray) = Geometry().also { it.position = b.position; it.normal = b.normal; it.uv = b.uv; it.index = i }
    add(pj(ix.copyOfRange(0, 24) + ix.copyOfRange(30, 36)), M(c, r, m), .0, y); add(pj(ix.copyOfRange(24, 30)), f, .0, y) }
    init {
        val chrome = M("#b9bbbd", .28, .95); val zi = M("#17181a", .6); val B = Forma::kuti
        when (k) {
            "bat" -> { val f = M("#fff", .5, .1, cv(256, 360) { c, w, h -> c.kuti(.0, .0, w, h, boje("#1a1b1d")); c.kuti(.0, .0, w, h * .42, boje("#e0a513")); c.kuti(.0, h * .42, w, 16.0, boje("#c8281a")); mes(c, "6V", w / 2, h * .33, Shkr.S800, 104.0, boje("#14110c")); c.mbush(Rruge().niset(w * .56, h * .55).vije(w * .32, h * .77).vije(w * .47, h * .77).vije(w * .41, h * .94).vije(w * .68, h * .70).vije(w * .52, h * .70).mbyll(), boje("#f0e3c0")); vjet(c, w, h, 46) })
                kuti(.15, .20, .15, f, "#1c1d20", .5, .1, .10); add(B(.152, .012, .152), zi, .0, .204); for (x in doubleArrayOf(-.038, .038)) { add(C(.017, .034, 12, .007), chrome, x, .226); add(C(.02, .008), chrome, x, .212) } }
            "kuti" -> { val f = M("#fff", .42, .1, cv(384, 280) { c, w, h -> c.kuti(.0, .0, w, h, boje("#14804a")); val e = boje("#f4f3ea"); val x = w / 2; val y = h * .47; val a = 78.0; val b = 27.0; c.kuti(x - a, y - b, a * 2, b * 2, e); c.kuti(x - b, y - a, b * 2, a * 2, e); c.kutiVije(7.0, 7.0, w - 14, h - 14, 3.0, boje("#00000059")); mes(c, "NDIHMA E PARË", x, h - 24, Shkr.S700, 27.0, e); vjet(c, w, h, 60) })
                kuti(.36, .26, .13, f, "#126e40", .45, .1, .13); add(B(.364, .006, .134), zi, .0, .19); for (x in doubleArrayOf(-.11, .11)) add(B(.035, .045, .008), chrome, x, .19, .068); add(Forma.torus(.055, .009, 8, 16, PI), zi, .0, .26) }
            else -> { val f = M("#fff", .38, .35, cv(448, 200) { c, w, h -> c.kuti(.0, .0, w, h, boje("#a51c14")); c.kuti(.0, h * .30, w, 5.0, boje("#00000040")); mes(c, "VEGLA", w / 2, h * .74, Shkr.S800, 58.0, boje("#e8dcc4")); vjet(c, w, h, 110) })
                kuti(.46, .17, .21, f, "#97190f", .4, .35, .085); val s = M("#8c170e", .4, .35); add(B(.46, .022, .21), s, .0, .181); add(B(.40, .034, .13), s, .0, .207); for (x in doubleArrayOf(-.12, .12)) { add(B(.04, .06, .012), chrome, x, .165, .108); add(C(.007, .05, 8), chrome, x * .92, .246) }; add(C(.011, .25, 10), zi, .0, .27, .0, .0, .0, PI / 2)
                // çelësi rri jashtë, që të kuptohet prej larg çka është
                add(B(.20, .014, .026), chrome, .05, .231, .045, .0, .25); add(Forma.torus(.021, .009, 8, 14, 4.4), chrome, -.055, .231, .071, PI / 2, .0, .6) } }
        // shkëlqim i lehtë që sendi të gjendet me sy në gjysmëterr
        sm = Material(Material.SPRITE); sm.map = cv(64, 64) { c, w, _ -> c.kuti(.0, .0, w, w, Boje.rad(32.0, 32.0, 32.0, .03125 to "#fff0cdff", .2734 to "#ffe1aa59", 1.0 to "#ffdca000")) }; sm.additive = true; sm.transparent = true; sm.depthWrite = false; sm.opacity = .0; val sp = Sprite(sm); sp.scale.setScalar(.62); sp.position.y = .16; g.add(sp); G.add(sp.geometry); g.traverse { it.frustumCulled = false } }
    fun hiq() { g.removeFromParent(); G.forEach { hiqGjeo(it) }; T.forEach { hiqTex(it); it.image = null } }
}

class Dalja(private val L: Loja) {
    class Gjendje(@JvmField val T: Double, @JvmField val nd: Double) { @JvmField var t = .0; @JvmField var nis = false; @JvmField var ec = false; @JvmField var mk = .0; @JvmField var marr = 0; @JvmField var mb = false; @JvmField var v = .0; @JvmField var h = .0; @JvmField var k = 0; @JvmField var ul = .0; @JvmField var s: Send? = null }
    private class Zb(val p: Actor, val b: Zo, val z0: Double, val x: Double, val dy: Boolean) { val P = p.root.position; val wn = if (b.low) "z_crawl" else "z_walk"; val wv = p.clip(wn)!!.let { it.v * (p.leg * 100 / it.leg) }; var v = .0; var nz = .0; var sd = .0; var vr = false }
    private val W = L.W; private val S = L.S; private val U = L.U; @JvmField var R: List<Send> = emptyList(); @JvmField var qel: String? = null; @JvmField var st: Gjendje? = null; private val nd = Vector3(); private var zj: Zgjedhjet? = null
    fun hiq() { for (x in R) x.hiq(); R = emptyList(); qel = null; st = null; zj = null }
    /** sendet krijohen bashkë me zombitë, që të jenë gati para se të hapet dera; vendet ndërrohen çdo herë */
    fun sende(e: Kat) { hiq(); val K = e.s ?: listOf("bat", "kuti", "vegla"); val zz = doubleArrayOf(-2.5, -4.4, -6.4); val xx = doubleArrayOf(.46, -.30, .40); R = K.mapIndexed { i, k -> val x = Send(k); x.x = xx[i] * (if (k == "vegla") .9 else 1.0); x.z = zz[i]; x.g.position.set(x.x, .0, x.z); x.g.rotation.y = (if (x.x > 0) -1 else 1) * rnd(.10, .34); x.g.act = true; W.s.add(x.g); x } }
    /** prekja mbi një send në pamje e zgjedh atë */
    fun prek(x: Double, y: Double) { if (st == null) return; var b: Send? = null; var m = 66.0; for (q in R) { if (q.m) continue; nd.set(q.x, .16, q.z).project(W.c); if (nd.z > 1) continue; val d = hypot((nd.x + 1) / 2 * W.iw - x, (1 - nd.y) / 2 * W.ih - y); if (d < m) { m = d; b = q } }; if (b != null) zgjedh(b.k) }
    fun zgjedh(k: String) { val st = st ?: return; if (st.mb) return; if (k == "kthehu") { if (W.pos.z > 1.3 && !st.ec) { st.mb = true; return }; qel = "kthehu" } else if (R.any { it.k == k && !it.m } && (st.mk == .0 || st.mk > .42)) qel = k; st.nis = true; butonat() }
    private fun butonat() { val st = st ?: return; val jasht = st.nis && (W.pos.z < 1.3 || st.ec); val s = max(.0, ceil(st.T - st.t)).toInt(); for (b in zj?.L ?: return) if (b.id == "kthehu") b.t = if (jasht) "Kthehu në lift ($s)" else "Mbylle derën" else { val q = R.firstOrNull { it.k == b.id }; b.jo = q == null || q.m; b.po = qel == b.id } }
    /** efekti i sendit */
    private fun merr(st: Gjendje, k: String) { val G = L.G; st.marr++; if (k == "bat") { G.bat = min(100.0, G.bat + 50); S.play("click", 1.0); L.tip("Bateria: +50%", 2.6) }
        else if (k == "kuti") { G.kuti++; S.play("sm2", 1.0); L.tip("Ndihma e parë: +1", 2.6) }
        else { S.play("tool", .8); G.hp = min(100.0, G.hp + 30); W.resetDoor(); G.cara = .0; var i = 100.0; while (i > G.hp + 8) { W.dent(.5); i -= 14 }; L.cara(); L.tip("Veglat: dera +30%", 2.6) }
        L.buzz(20); L.hud(); if (st.marr == 1) leshoje { L.talk(null, "ko2", gap = .0) } }
    suspend fun kati(p: Actor, r: Int) {
        val G = L.G; val b = Z[p.e!!.id]!!; val q = p.shoku; val P = p.root.position; val C = W.pos; val ve = L.ve(); val kr = if (L.ka("vrapuesja") || L.ka("esati")) 7 else 0
        val st = Gjendje(floor(20 * ve.koha + .5) + kr, if (ve.koha < 1) 1.08 else 1.0); this.st = st; val A = ArrayList<Zb>(); A.add(Zb(p, b, -11.3, rnd(-.2, .2), false)); if (q != null) A.add(Zb(q, Z[q.e!!.id]!!, -11.85, if (A[0].x > 0) -.55 else .55, true))
        // rrinë në fund të korridorit me shpinë; i zgjon zhurma
        for (a in A) { a.P.set(a.x, .0, a.z0); a.p.root.rotation.y = if (a.dy) 2.5 else 3.6; a.p.root.visible = true; a.p.look = null; a.p.lookW = .0; a.p.play(if (a.b.low) "z_crawl" else "z_idle", .0, if (a.b.low) .12 else .8); a.nz = rnd(.5, 1.6); a.p.root.updateMatrixWorld() }
        W.hallT = .66; W.flick = .13; W.tI = 34.0; S.loop("dread", .12, 1.0); L.doors(.0, 1.1)
        val z = Zgjedhjet(R.map { Zgj(it.k, GJ[it.k]!!.first, GJ[it.k]!!.second) } + Zgj("kthehu", "Mbylle derën", kq = true)) { zgjedh(it) }; z.dal = true; zj = z; butonat(); U.zgj = z
        if (G.keshille("D")) L.tip("Dil e merri gjërat. Kthehu para se të arrijnë zombitë!", 6.0) else if (kr > 0) L.tip((if (L.ka("esati")) "Esati i njeh zombitë" else "Vesa e njeh rrugën") + ": 7 sekonda më shumë.", 4.0)
        var prit = .0; var sk = .0; var hb = .0; var zene: Zb? = null; var fol = false; var sh = false; var bz = false
        val mbar = L.merr { dt ->
            if (st.mb) return@merr "mbyll"; if (!st.nis) { prit += dt; if (prit > 14) st.nis = true } else st.t += dt; val t = st.t; val T_ = st.T; val k = cl(t / T_, .0, 1.2); z.k = max(.0, 100 - 100 * t / T_); z.ngut = T_ - t < 6; z.af = C.z < 1.2 && C.z - P.z < 4.2; sk -= dt; if (sk < 0) { sk = .2; butonat(); S.loop("dread", .12 + .20 * cl(k, .0, 1.0), .5) }
            // ---- lojtari
            val s = R.firstOrNull { it.k == qel }; val kt = qel == "kthehu"; val tx = if (kt) .0 else if (s != null) s.x * .5 else C.x; val tz = if (kt) 1.42 else if (s != null) s.z + .98 else C.z
            if (st.mk > 0) { st.mk += dt; st.v = .0; val x = st.s!!; if (st.mk > .40 && !x.m) { x.m = true; x.t = .0; merr(st, x.k) }; if (st.mk > .86) { st.mk = .0; if (qel == x.k) qel = null; if (R.all { it.m }) qel = "kthehu" } }
            else if (kt || s != null) { val dx = tx - C.x; val dz = tz - C.z; val d = hypot(dx, dz); if (!st.ec && d > .1) { st.ec = true; U.tipPo = false; if (!fol) { fol = true; if (L.ins.isNotEmpty()) leshoje { L.talk(null, "ko1", gap = .0) } } }
                st.v = min(min(if (kt) 1.95 else 1.65, st.v + dt * 5.5), sqrt(9 * d) + .12); val m = min(d, st.v * dt); if (d > 1e-4) { C.x += dx / d * m; C.z += dz / d * m }; st.h += m; if (st.h / .72 > st.k + 1) { st.k++; S.vr("st", 6, .36, rnd(.92, 1.08), k = true) }
                if (d < .05) { if (kt) { st.ec = false; return@merr if (R.all { it.m } || st.t > 0) "brenda" else null }; st.mk = .001; st.s = s } }
            else st.v = max(.0, st.v - dt * 8)
            val ul = if (st.mk > 0) sin(PI * cl(st.mk / .84, .0, 1.0)) else .0; st.ul += (ul - st.ul) * (1 - exp(-dt * 11)); C.y = 1.63 - .60 * st.ul - .026 * abs(sin(st.h / .72 * PI)) * cl(st.v / 1.6, .0, 1.0); W.pitch = (if (W.iw > W.ih) -.80 else -.72) * st.ul
            // ---- sendet: shkëlqejnë pak; kur merren, vijnë kah lojtari
            for (x in R) { if (x.m) { x.t += dt; val u = cl(x.t / .34, .0, 1.0); val p0 = x.p0 ?: x.g.position.clone().also { x.p0 = it }; nd.set(.10, -.34, -.42).applyQuaternion(W.c.quaternion).add(W.c.position); x.g.position.lerpVectors(p0, nd, u * u * (3 - 2 * u)); x.g.scale.setScalar(1 - .45 * u); x.sm.opacity = .0; if (x.t > .42) x.g.visible = false } else x.sm.opacity = (.16 + .12 * sin(W.t * 3 + x.z)) * (if (qel == x.k) 1.6 else 1.0) * (if (W.hf > .5) 1.0 else .6) }
            // ---- zombitë
            if (st.nis && !bz) { bz = true; L.zo(p, "gz", 1.3); W.flick = .4; leshoje { L.sleep(.4); W.flick = .13 } }
            for (a in A) { val d = C.z - a.P.z; val far = st.nis && t > (if (a.dy) 2.1 else .9); a.nz -= dt; if (a.nz < 0) { a.nz = if (st.nis) rnd(.7, 1.7) * (if (d < 4) .6 else 1.0) else rnd(1.6, 3.0); L.zo(a.p, if (d < 4) listOf("hz", "rz", "hz", "bz") else listOf("gz", "bz", "gz", "sz"), (if (st.nis) 1.15 else .6) * (if (d < 4) 1.15 else 1.0)) }
                if (!far) { a.v = .0; continue }; a.p.lookW = .8; val af = d < 2.6; val ng = t > T_; val mx = if (a.dy) .86 else 1.0; val v1 = if (ng) a.b.v * .92 else if (af) cl(a.b.v * .62, 1.4, 1.75) * st.nd else (.36 + .44 * k.pow(1.2)) * 20 / T_; a.v += (v1 * mx - a.v) * (1 - exp(-dt * (if (v1 > a.v) 2.6 else 4.0)))
                // i dyti rri pak prapa të parit
                val mz = if (a.dy) P.z - .9 else C.z - .62; val ec = if (a.P.z < mz) a.v * dt else .0; a.P.z += min(ec, max(.0, mz - a.P.z)); a.P.x += ((if (a.dy) a.x * .8 else C.x) - a.P.x) * dt * (if (d < 4) 1.2 else .12); val ry = a.p.root.rotation; ry.y += (atan2(sin(-ry.y), cos(-ry.y)) + cl(atan2(C.x - a.P.x, max(.5, d)), -.4, .4)) * min(1.0, dt * 3.2)
                if (a.v > 1.25 && !a.b.low) { if (!a.vr) { a.vr = true; a.p.face = mapOf("jaw" to .85, "browDown" to .9, "sneer" to .8, "upUp" to .7, "lowDown" to .7); a.p.fcS = 8.0; L.zo(a.p, "rz", 1.2) }; a.p.play(a.b.c, .25, a.b.r * a.v / a.b.v) } else a.p.play(a.wn, .35, max(.15, a.v / a.wv))
                a.sd += a.v * dt; if (a.sd > .62) { a.sd = .0; L.step(a.p, a.v) }; if (d < .98 && C.z < 1.2) zene = a }
            if (zene != null) return@merr "zene"; if (C.z > 1.15 && P.z > -1.05) return@merr "brenda"; W.tI = cl(10 + (C.z - P.z) * 5, 16.0, 34.0)
            val d1 = C.z - P.z; val rr = st.nis && (d1 < 4 || T_ - t < 6); if (rr) { hb -= dt; if (hb < 0) { hb = if (d1 < 3) .62 else .95; S.play("hb", .9); L.buzz(18) } }; if (rr && !sh && C.z < .4) { sh = true; W.flick = .34; if (kt || d1 < 4) leshoje { L.talk(null, "ko3", gap = .0) } }
            null }
        U.zgj = null; W.pitch = .0; val M3 = R.all { it.m }; val mor = st.marr
        if (mbar == "zene") { hiq(); val zn = zene!!; for (a in A) if (a !== zn) a.p.root.visible = false; L.cur = zn.p; S.loop("dread", .0, 2.0); L.kill(zn.p, zn.b.n + " të zuri në korridor.", "korridori"); return }
        C.set(.0, 1.63, 1.42); hiq()
        if (mbar == "mbyll") { L.doors(1.0, .9); S.muffle(1.0); S.loop("dread", .0, 2.0); q?.root?.visible = false; return }
        // brenda: dera mbyllet vetë; kush është afër arrin ta godasë
        val larg = C.z - P.z; if (larg > 5.6) { L.doors(1.0, .85); S.muffle(1.0); L.zo(null, listOf("gz", "rz"), .6); S.loop("dread", .0, 2.0) }
        else { if (q != null) leshoje { L.sleep(1.0); q.root.visible = false }; L.assault(p, b.v, max(1, b.hits - 1), b.n, false, larg > 3.6); S.loop("dread", .0, 2.0) }
        if (M3) L.arrit("duar"); if (mor == 0) L.tip("U ktheve pa asgjë.", 3.0) }
}
