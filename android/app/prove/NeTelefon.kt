// Vetëm te APK-ja e provës. E luan lojën me robot ose i hap krejt dritaret një nga një, brenda aplikacionit të vërtetë:
//   am start -n io.github.lugati26.lugati/lugati.app.Aktiviteti --es prova robot --es st mire --es ve normal --ei n 1 --el fara 7 --ei viz 10
//   am start -n … --es prova skenat --es emrat menu,vesht,dera        (para çdo fotoje shkruan "FOTO emri" dhe pret)
package lugati.prova

import android.content.Intent
import android.util.Log
import lugati.*
import lugati.app.Filli
import lugati.app.Pajisja
import lugati.app.Regjistrues
import lugati.loja.Loja
import lugati.m3.R
import lugati.ui.Kanavace
import lugati.ui.Vizato

object NeTelefon {
    private class Mbyll : RuntimeException()
    private class NeEkran(private val f: Filli, L: Loja, V: Vizato, private val pushim: Long) : Ekran(L, V) {
        private val ltr = Regjistrues(1.0).also { it.nise(lugati.app.Lista()) }
        override fun leter(): Kanavace = ltr.also { it.nise(lugati.app.Lista()) }
        override fun hapi(dt: Double) { pritPunet(); if (!f.hapiProve(dt)) throw Mbyll() }
        override fun foto(n: String) { W.skip = false; repeat(3) { hapi(.02) }; zonat(n); val t = System.currentTimeMillis(); while (System.currentTimeMillis() - t < 400) { hapi(.0005); Thread.sleep(15) }; Log.i("LUGATI", "FOTO $n"); val u = System.currentTimeMillis(); while (System.currentTimeMillis() - u < pushim) { hapi(.0005); Thread.sleep(30) } }
    }
    private fun pritPunet() { val p = P as Pajisja; while (p.punet.get() > 0) { Koha.puno(Koha.tani); if (p.punet.get() > 0) Thread.sleep(1) } }

    @JvmStatic fun nis(f: Filli, L: Loja, V: Vizato, i: Intent) { val c = i.getStringExtra("prova") ?: return; val g0 = Koha.gabim; val gab = LinkedHashMap<String, Int>(); Koha.gabim = { e -> g0(e); val k = e.toString() + " @ " + e.stackTrace.filter { "lugati" in it.className }.take(5).joinToString(" < ") { it.methodName + ":" + it.lineNumber }; gab[k] = (gab[k] ?: 0) + 1 }
        Mjedisi.shkruaj = { s -> s.chunked(900).forEach { Log.i("LUGATI", "PROVA $it") } }; Mjedisi.kujtesa = { val r = Runtime.getRuntime(); "java ${(r.totalMemory() - r.freeMemory()) shr 20} MB, native ${android.os.Debug.getNativeHeapAllocatedSize() shr 20} MB" }
        val t0 = System.nanoTime(); val fr = i.getLongExtra("fara", 1); R.g.setSeed(fr)
        try { when (c) {
            "robot" -> { val viz = i.getIntExtra("viz", 10); var n = 0; Mjedisi.hapi = { l, dt -> pritPunet(); l.W.skip = n++ % viz != 0; if (!f.hapiProve(dt)) throw Mbyll() }; val r = java.util.Random(fr); val s = i.getStringExtra("skena"); val ve = i.getStringExtra("ve") ?: "normal"
                if (s != null) for (t in s.split(',')) { val o = robot(L, "mire", "x", ve, r, null, { leshoje { L.start(false, t) } }, 400.0); Mjedisi.shkruaj("$t: ${o.fund} koha ${o.t.toInt()} s (${o.ms} ms) ${o.kate} ${o.mem} ${if (o.gab.isEmpty()) "" else "GABIM " + o.gab.take(5)}") }
                else repeat(i.getIntExtra("n", 1)) { shkruajRez(robot(L, i.getStringExtra("st") ?: "mire", i.getStringExtra("extra") ?: "x", ve, r, i.getStringExtra("dita")), true) } }
            "skenat" -> skenat(NeEkran(f, L, V, i.getLongExtra("pushim", 2500)), i.getStringExtra("emrat")!!.split(','))
        } } catch (_: Mbyll) { return } finally { L.W.skip = false; Mjedisi.shkruaj("KRYER $c ${(System.nanoTime() - t0) / 1000000} ms, gabime ${gab.values.sum()} ${gab.entries.take(5)}") }
    }
}
