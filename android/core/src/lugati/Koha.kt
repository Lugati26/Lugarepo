// Koha dhe punët që presin: një radhë e vetme, krejt në fillin e lojës, si te shfletuesi.
package lugati

import java.util.PriorityQueue
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.coroutines.*

/** Ora e lojës dhe radha e punëve. Vetëm filli i lojës e thërret [puno]. */
object Koha {
    private class Pune(val t: Double, val nr: Long, val f: () -> Unit) : Comparable<Pune> { var hequr = false; override fun compareTo(other: Pune) = if (t != other.t) t.compareTo(other.t) else nr.compareTo(other.nr) }
    private val radha = PriorityQueue<Pune>()
    private val gjalle = HashMap<Int, Pune>()
    private val mikro = ArrayDeque<() -> Unit>()
    private val jashte = ConcurrentLinkedQueue<() -> Unit>()
    private var nr = 0L
    /** milisekonda, si performance.now() */
    @JvmField var tani = 0.0
    /** gabimet e papritura: prova i mbledh, aplikacioni i shkruan në regjistër */
    @JvmField var gabim: (Throwable) -> Unit = { it.printStackTrace() }

    fun setTimeout(ms: Double, f: () -> Unit): Int { val p = Pune(tani + maxOf(0.0, ms), ++nr, f); radha.add(p); val id = p.nr.toInt(); gjalle[id] = p; return id }
    fun clearTimeout(id: Int) { gjalle.remove(id)?.let { it.hequr = true; radha.remove(it) } }
    fun setInterval(ms: Double, f: () -> Unit): Int { val id = -(++nr).toInt(); fun tjeter() { val p = Pune(tani + ms, ++nr) { if (gjalle.containsKey(id)) { tjeter(); f() } }; gjalle[id] = p; radha.add(p) }; tjeter(); return id }
    fun mikro(f: () -> Unit) { mikro.addLast(f) }
    /** nga fillet tjera (dekodimi i fotove e zërave) */
    fun ngaJashte(f: () -> Unit) { jashte.add(f) }
    private fun bej(f: () -> Unit) { try { f() } catch (e: Throwable) { gabim(e) } }
    private fun mikrot() { while (true) { bej(mikro.removeFirstOrNull() ?: return) } }
    fun puno(ora: Double) {
        mikrot(); while (true) { bej(jashte.poll() ?: break); mikrot() }
        // kronometrat sipas radhës; ora ecën bashkë me ta, që pritjet zinxhir të mos vonohen
        while (true) { val p = radha.peek() ?: break; if (p.t > ora) break; radha.poll(); if (p.hequr) continue; gjalle.remove(p.nr.toInt()); if (p.t > tani) tani = p.t; bej(p.f); mikrot() }
        if (ora > tani) tani = ora
    }
    fun pastro() { radha.clear(); gjalle.clear(); mikro.clear(); jashte.clear() }
}

/** Premtim si Promise: zgjidhet një herë; kush e pret vazhdon në radhën tjetër të vogël. */
class Premtim<T> {
    private var gati = false; private var v: T? = null; private var g: Throwable? = null; private var cbs: ArrayList<() -> Unit>? = ArrayList(2)
    val perfundoi get() = gati
    val vlera: T? get() = v
    fun ok(x: T) { if (gati) return; gati = true; v = x; nis() }
    fun jo(e: Throwable) { if (gati) return; gati = true; g = e; nis() }
    private fun nis() { val c = cbs!!; cbs = null; for (f in c) Koha.mikro(f) }
    private fun kur(f: () -> Unit) { if (gati) Koha.mikro(f) else cbs!!.add(f) }
    @Suppress("UNCHECKED_CAST") fun pastaj(f: (T) -> Unit): Premtim<T> { kur { if (g == null) f(v as T) }; return this }
    fun kap(f: (Throwable) -> Unit = {}): Premtim<T> { kur { g?.let(f) }; return this }
    fun nefund(f: () -> Unit): Premtim<T> { kur(f); return this }
    @Suppress("UNCHECKED_CAST") suspend fun await(): T = suspendCoroutine { c -> kur { val e = g; if (e == null) c.resume(v as T) else c.resumeWithException(e) } }
    companion object {
        fun <T> gati(x: T) = Premtim<T>().also { it.ok(x) }
        fun krejt(l: Collection<Premtim<*>>): Premtim<Unit> { val p = Premtim<Unit>(); var n = l.size; if (n == 0) p.ok(Unit); for (x in l) { x.kur { val e = x.g; if (e != null) p.jo(e) else if (--n == 0) p.ok(Unit) } }; return p }
        /** i pari që përfundon */
        fun gara(vararg l: Premtim<*>): Premtim<Int> { val p = Premtim<Int>(); l.forEachIndexed { i, x -> x.kur { val e = x.g; if (e != null) p.jo(e) else p.ok(i) } }; return p }
    }
}

/** Nis një punë që pret; ecën menjëherë deri te pritja e parë, si një async function. */
fun <T> nis(f: suspend () -> T): Premtim<T> {
    val p = Premtim<T>()
    f.startCoroutine(object : Continuation<T> { override val context = EmptyCoroutineContext; override fun resumeWith(result: Result<T>) { result.fold({ p.ok(it) }, { p.jo(it) }) } })
    return p
}
/** Si [nis], por gabimi i papritur shkon te [Koha.gabim]; [Ndal] nuk është gabim. */
fun leshoje(f: suspend () -> Unit) { nis(f).kap { if (it !is Ndal) Koha.gabim(it) } }
/** ndërprerja e qëllimshme e një skene (loja u ndal ose nisi tjetra) */
class Ndal : RuntimeException("ndal", null, false, false)

suspend fun fli(ms: Double) = suspendCoroutine<Unit> { c -> Koha.setTimeout(ms) { c.resume(Unit) } }
