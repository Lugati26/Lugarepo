// Telefoni për lojën: skedarët, fotot, ruajtja, dridhja, dërgimi i rezultatit.
package lugati.app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Process
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import android.view.WindowManager
import lugati.Ngarkimi
import lugati.Platforma
import lugati.m3.Foto
import lugati.ui.Figure
import lugati.ui.Tabele
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class Pajisja(private val f: Filli, private val tingulli: Tingulli) : Platforma {
    private val akt get() = f.akt; private val ctx = f.akt.applicationContext
    private val am = ctx.assets; private val sp = ctx.getSharedPreferences("lugati", Context.MODE_PRIVATE); private val nr = AtomicInteger()
    private val ex = Executors.newFixedThreadPool((Runtime.getRuntime().availableProcessors() - 1).coerceIn(2, 3)) { r -> Thread({ Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT + 2); r.run() }, "sfond" + nr.incrementAndGet()).also { it.isDaemon = true } }
    private val vb: Vibrator? = if (Build.VERSION.SDK_INT >= 31) (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager?)?.defaultVibrator else @Suppress("DEPRECATION") (ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator?)

    override fun hap(u: String): ByteArray { Ngarkimi.lexuar(u); am.open(u).use { s -> var b = ByteArray(maxOf(1024, s.available())); var n = 0; while (true) { val k = s.read(b, n, b.size - n); if (k < 0) break; n += k; if (n == b.size) { val z = s.read(); if (z < 0) break; b = b.copyOf(n * 2); b[n++] = z.toByte() } }; return if (n == b.size) b else b.copyOf(n) } }
    override fun ka(u: String) = try { am.open(u).close(); true } catch (e: IOException) { false }

    private fun dekodo(b: ByteArray, s0: Int, drejt: Boolean): Bitmap { var s = s0
        while (true) { val o = BitmapFactory.Options(); o.inSampleSize = s; o.inPremultiplied = !drejt; o.inPreferredConfig = Bitmap.Config.ARGB_8888; o.inScaled = false
            try { val m = BitmapFactory.decodeByteArray(b, 0, b.size, o) ?: throw IOException("foto"); if (m.config == Bitmap.Config.ARGB_8888) return m; val q = m.copy(Bitmap.Config.ARGB_8888, false); m.recycle(); return q ?: throw IOException("foto") }
            catch (e: OutOfMemoryError) { if (s >= s0 * 4) throw e; Log.w("LUGATI", "pak memorie: fotoja zvogëlohet"); s *= 2; System.gc() } } }
    /** pikselat RGBA ashtu si janë në skedar, pa u shumëzuar me tejdukshmërinë */
    override fun foto(b: ByteArray, maxW: Int): Foto { var s = 1
        if (maxW != 0) { val o = BitmapFactory.Options(); o.inJustDecodeBounds = true; BitmapFactory.decodeByteArray(b, 0, b.size, o); if (maxW > 0) { while (o.outWidth / s > maxW) s *= 2 } else if (o.outWidth > -maxW) s = 2 }
        val m = dekodo(b, s, true); val px = ByteBuffer.allocateDirect(m.byteCount).order(ByteOrder.nativeOrder()); m.copyPixelsToBuffer(px); px.position(0); val f = Foto(m.width, m.height, px); m.recycle(); return f }
    override fun figure(b: ByteArray): Figure = FigAnd(dekodo(b, 1, false))
    override fun tabele(w: Int, h: Int): Tabele = TabeleAnd(w, h)
    /** punë që ende s'kanë mbaruar në sfond */
    @JvmField val punet = AtomicInteger()
    override fun sfond(f: () -> Unit) { punet.incrementAndGet(); ex.execute { try { f() } finally { punet.decrementAndGet() } } }

    override fun lexo(k: String): String? = sp.getString(k, null)
    override fun ruaj(k: String, v: String?) { val e = sp.edit(); if (v == null) e.remove(k) else e.putString(k, v); e.apply() }
    override fun dridhje(vararg ms: Long) { val v = vb ?: return; if (ms.isEmpty()) return; try { val p = LongArray(ms.size + 1); ms.copyInto(p, 1); if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(p, -1)) else @Suppress("DEPRECATION") v.vibrate(p, -1) } catch (e: RuntimeException) { Log.w("LUGATI", "dridhja", e) } }
    override fun ndaj(titulli: String, teksti: String) = akt.runOnUiThread { try { akt.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, titulli).putExtra(Intent.EXTRA_TEXT, teksti), null)) } catch (e: RuntimeException) { Log.w("LUGATI", "dërgimi", e) } }
    override fun zgjuar(po: Boolean) = akt.runOnUiThread { val f = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON; if (po) akt.window.addFlags(f) else akt.window.clearFlags(f); tingulli.merr(po) }
    /** madhësia e sipërfaqes ku vizatohet loja; telefoni e zmadhon vetë deri te skajet */
    override fun rezolucioni(w: Int, h: Int) = f.rezolucioni(w, h)
    override fun mbyll() = akt.runOnUiThread { akt.moveTaskToBack(true); Unit }
    override fun thuaj(s: String) { Log.i("LUGATI", s) }
}
