// LUGATI për Android: një ekran i vetëm. Poshtë loja 3D (SurfaceView me OpenGL ES), sipër xhami me butonat dhe menynë.
package lugati.app

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.view.*
import android.widget.FrameLayout

class Aktiviteti : Activity(), SurfaceHolder.Callback {
    private lateinit var fusha: SurfaceView; private lateinit var xhami: Mbulesa; private lateinit var tingulli: Tingulli; lateinit var filli: Filli private set
    private var st = 0; private var sr = 0; private var sb = 0; private var sl = 0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b); volumeControlStream = AudioManager.STREAM_MUSIC
        if (Build.VERSION.SDK_INT >= 28) window.attributes = window.attributes.also { it.layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= 30) WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS else WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES }
        Shkronjat.hap(assets)
        fusha = SurfaceView(this); fusha.holder.setFormat(PixelFormat.RGBX_8888); fusha.holder.addCallback(this)
        xhami = Mbulesa(this); xhami.prekja = { filli.prekja(it) }; xhami.masa = { matu() }
        val k = FrameLayout(this); val f = FrameLayout.LayoutParams.MATCH_PARENT; k.addView(fusha, f, f); k.addView(xhami, f, f); k.setOnApplyWindowInsetsListener { _, i -> skajet(i); i }; setContentView(k)
        @Suppress("DEPRECATION") val para = lastNonConfigurationInstance as Filli?
        if (para != null) { filli = para; tingulli = para.tingulli; para.lidhu(this, xhami); if (!para.isAlive) gabim(); return }
        tingulli = Tingulli(this); filli = Filli(this, xhami, tingulli, lehte(), getString(R.string.versioni), applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0); tingulli.start(); filli.start()
    }

    /** pamja më e lehtë: telefon me pak memorie, ose loja u mbyll vetë para më pak se tri ditësh */
    private fun lehte(): Boolean { val p = getSharedPreferences("lugati", MODE_PRIVATE); val t = System.currentTimeMillis(); if (p.getString("lugatiP", null) != null) p.edit().putString("lugatiLehte", t.toString()).remove("lugatiP").apply()
        val a = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager; val m = ActivityManager.MemoryInfo(); a.getMemoryInfo(m); return a.isLowRamDevice || m.totalMem < 3_000_000_000L || a.largeMemoryClass < 256 || t - (p.getString("lugatiLehte", null)?.toLongOrNull() ?: 0L) in 0..259_200_000L }

    // ---------- ekrani i plotë
    private fun plote() {
        if (Build.VERSION.SDK_INT >= 30) { window.setDecorFitsSystemWindows(false); window.insetsController?.let { it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE; it.hide(WindowInsets.Type.systemBars()) } }
        else @Suppress("DEPRECATION") { window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION }
    }
    override fun onWindowFocusChanged(f: Boolean) { super.onWindowFocusChanged(f); if (f) plote() }
    private fun skajet(i: WindowInsets) {
        if (Build.VERSION.SDK_INT >= 30) { val q = i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()); sl = q.left; st = q.top; sr = q.right; sb = q.bottom }
        else { @Suppress("DEPRECATION") run { sl = i.systemWindowInsetLeft; st = i.systemWindowInsetTop; sr = i.systemWindowInsetRight; sb = i.systemWindowInsetBottom }
            if (Build.VERSION.SDK_INT >= 28) i.displayCutout?.let { sl = maxOf(sl, it.safeInsetLeft); st = maxOf(st, it.safeInsetTop); sr = maxOf(sr, it.safeInsetRight); sb = maxOf(sb, it.safeInsetBottom) } }
        matu()
    }
    private fun matu() { val w = xhami.width; val h = xhami.height; if (w <= 0 || h <= 0) return; val d = resources.displayMetrics.density.toDouble(); filli.masa(Masa(w / d, h / d, d, st / d, sr / d, sb / d, sl / d)) }

    /** ndërroi madhësia e shkronjave ose e pamjes te cilësimet e telefonit */
    override fun onConfigurationChanged(c: Configuration) { super.onConfigurationChanged(c); xhami.post { matu() } }

    // ---------- sipërfaqja e lojës
    override fun surfaceCreated(h: SurfaceHolder) {}
    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, he: Int) { if (Build.VERSION.SDK_INT >= 30) try { h.surface.setFrameRate(60f, Surface.FRAME_RATE_COMPATIBILITY_DEFAULT) } catch (_: RuntimeException) {}; filli.siperfaqja(h.surface, w, he) }
    override fun surfaceDestroyed(h: SurfaceHolder) { if (filli.akt === this) filli.paSiperfaqe() }
    fun siperfaqjaSa(w: Int, h: Int) = runOnUiThread { fusha.holder.setFixedSize(w, h) }

    // ---------- jeta e aplikacionit
    /** u hoqën kufjet: loja ndalet, që zëri të mos dalë papritur nga altoparlanti */
    private val kufjet = object : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) = filli.humbiZerin() }
    override fun onStart() { super.onStart(); filli.aktiv(true); registerReceiver(kufjet, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)) }
    override fun onResume() { super.onResume(); plote(); tingulli.jashte(false); filli.pushim(false) }
    override fun onPause() { filli.pushim(true); tingulli.jashte(true); getSharedPreferences("lugati", MODE_PRIVATE).edit().remove("lugatiP").apply(); super.onPause() }
    override fun onStop() { unregisterReceiver(kufjet); filli.aktiv(false); super.onStop() }
    /** telefoni po e rihap pamjen (p.sh. temë e re): loja kalon te ekrani i ri, e ndalur aty ku ishte */
    @Deprecated("Deprecated in Java") override fun onRetainNonConfigurationInstance(): Any = filli
    override fun onDestroy() { if (isChangingConfigurations) { super.onDestroy(); return }; filli.mbaro(); tingulli.mbaro(); super.onDestroy(); Process.killProcess(Process.myPid()) }
    @Deprecated("Deprecated in Java") override fun onBackPressed() = filli.prapa()

    /** telefoni nuk e hap dot lojën */
    fun gabim() = runOnUiThread { if (!isFinishing) AlertDialog.Builder(this).setMessage(R.string.gabim).setPositiveButton(R.string.dil) { _, _ -> finish() }.setCancelable(false).show() }
    /** karta grafike e humbi krejt: aplikacioni niset prej fillimit */
    fun rinis() = runOnUiThread { packageManager.getLaunchIntentForPackage(packageName)?.component?.let { startActivity(Intent.makeRestartActivityTask(it)) }; Runtime.getRuntime().exit(0) }
}
