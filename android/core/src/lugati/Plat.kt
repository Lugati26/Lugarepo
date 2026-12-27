// Çka i duhet lojës nga pajisja: skedarët, fotot, ruajtja, dridhja. Android-i dhe prova e plotësojnë secili vetë.
package lugati

import lugati.m3.Foto
import lugati.ui.Figure
import lugati.ui.Tabele

interface Platforma {
    /** lexon një skedar të lojës (assets) */
    fun hap(u: String): ByteArray
    fun ka(u: String): Boolean
    /** dekodon webp/jpg/png në piksela RGBA. maxW > 0: jo më e gjerë se kaq; maxW < 0: përgjysmohet nëse është më e gjerë se |maxW| */
    fun foto(b: ByteArray, maxW: Int = 0): Foto
    /** e njëjta foto, gati për vizatim 2D */
    fun figure(b: ByteArray): Figure
    fun tabele(w: Int, h: Int): Tabele
    /** punë e rëndë jashtë fillit të lojës */
    fun sfond(f: () -> Unit)
    fun lexo(k: String): String?
    fun ruaj(k: String, v: String?)
    fun dridhje(vararg ms: Long)
    fun ndaj(titulli: String, teksti: String)
    /** ekrani nuk fiket sa po luhet */
    fun zgjuar(po: Boolean)
    /** kërkon sipërfaqe vizatimi me kaq piksela */
    fun rezolucioni(w: Int, h: Int)
    fun mbyll()
    fun thuaj(s: String)
}
lateinit var P: Platforma
/** sa skedarë të lojës janë lexuar deri tash, për shiritin e ngarkimit në meny */
object Ngarkimi { @JvmField val n = java.util.concurrent.atomic.AtomicInteger(); @JvmField var krejt = 36; fun lexuar(u: String) { if (!u.startsWith("kam/")) n.incrementAndGet() } }

/** Punë në sfond me përgjigje në fillin e lojës. */
fun <T> sfond(f: () -> T): Premtim<T> {
    val p = Premtim<T>()
    P.sfond { try { val x = f(); Koha.ngaJashte { p.ok(x) } } catch (e: Throwable) { Koha.ngaJashte { p.jo(e) } } }
    return p
}
