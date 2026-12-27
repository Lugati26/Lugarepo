// Teksturat: dekodohen në sfond, hyjnë në kartelën grafike kur duhen, lirohen kur s'i do askush.
package lugati.njeri

import lugati.*
import lugati.m3.*

object Q { @JvmField var low = false }

/** rreshti i parë poshtë, siç i pret OpenGL */
fun permbys(f: Foto): Foto { val n = f.w * 4; val a = ByteArray(n); val b = ByteArray(n); val p = f.px; for (y in 0 until f.h / 2) { val i = y * n; val j = (f.h - 1 - y) * n; p.position(i); p.get(a); p.position(j); p.get(b); p.position(j); p.put(a); p.position(i); p.put(b) }; p.position(0); return f }

private val texC = HashMap<String, Tekstur>()
/** teksturë e ambientit; fotoja lexohet kur thirret [gjalle] dhe lirohet sapo hyn në kartelën grafike */
fun tex(u: String, srgb: Boolean = false, an: Int = 4, perser: Boolean = false, mip: Boolean = true, flip: Boolean = true): Tekstur = texC.getOrPut(u + srgb) { Tekstur().also { it.srgb = srgb; it.an = an; it.u = u; it.repeat = perser; it.mip = mip; it.flipY = flip; it.liro = true } }
/** e bën gati për përdorim: në kartelë, ose në memorie për ta ngarkuar */
fun gjalle(t: Tekstur): Premtim<Unit> {
    if (t.id != 0 || t.image != null) return Premtim.gati(Unit); t.ready?.let { return it }
    val r = Premtim<Unit>(); t.ready = r; r.kap(); val u = t.u ?: return r.also { it.ok(Unit) }
    sfond { val b = P.hap(u); val f = P.foto(b, if (Q.low && t.mip) -512 else 0); if (t.flipY) permbys(f) else f }.pastaj { t.image = it; t.version++; t.ready = null; r.ok(Unit) }.kap { t.ready = null; r.jo(it) }
    return r
}

private val NR = Regex("_[nr]\\.webp"); private val KOK = Regex("_head\\.webp|inf_[ab]"); private val JAK = "_jakne.webp"
private val cT = HashMap<String, Tekstur>()
/** teksturat e një personi; v: figurë që shihet nga larg (fundi i lojës), prandaj më e vogël */
fun ctex(u: String, srgb: Boolean = false, an: Int = 4, v: Boolean = false, vizatim: Boolean = false, vetemS: Boolean = false): Tekstur {
    val ck = if (v) "$u|v" else u; cT[ck]?.let { it.uses++; return it }
    val t = Tekstur(); t.srgb = srgb; t.an = an; t.uses = 1; t.flipY = vizatim; t.repeat = vizatim; t.vetemS = vetemS; t.liro = true; t.u = ck; cT[ck] = t
    val mw = if ((v || Q.low) && u.endsWith(JAK)) 1024 else if (v) (if (Q.low && NR.containsMatchIn(u)) 256 else 512) else if (vizatim) (if (Q.low) 1024 else 0) else if (Q.low) (if (KOK.containsMatchIn(u)) 1024 else 512) else 0
    val r = Premtim<Unit>(); t.ready = r; r.kap()
    sfond { val f = P.foto(P.hap(u), mw); if (vizatim) permbys(f) else f }.pastaj { if (t.uses > 0) { t.image = it; t.version++ }; r.ok(Unit) }.kap { r.jo(it) }
    return t
}
/** kartela grafike që liron gjërat; e vendos bota kur niset vizatuesi */
var hiqTex: (Tekstur) -> Unit = {}
var hiqGjeo: (Geometry) -> Unit = {}
var hiqSk: (Skeleton) -> Unit = {}
fun dropTex(t: Tekstur) { if (--t.uses <= 0 && t.u != null) { cT.remove(t.u); hiqTex(t); t.image = null } }
/** pamje e vizatuar në çast (ekrani i kateve, tabela, letra) */
fun fotoTex(f: Foto, srgb: Boolean = true, an: Int = 4): Tekstur { val t = Tekstur(); t.srgb = srgb; t.an = an; t.image = permbys(f); t.version = 1; return t }
