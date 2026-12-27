// Zëri: mikseri i lojës llogarit mostrat në një fill të vetin, AudioTrack i dërgon te altoparlanti.
package lugati.app

import android.content.Context
import android.media.*
import android.os.Build
import android.os.Process
import android.util.Log
import lugati.ze.Mikser
import lugati.ze.Q

class Tingulli(ctx: Context) : Thread("zeri") {
    private val am = ctx.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val hz = (am.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull() ?: 48000).let { if (it in 44100..48000) it else 48000 }
    @JvmField val m = Mikser(hz)
    private val o = Object(); private var loja = false; private var jashte = true; private var fund = false
    /** sa herë nuk arriti zëri me kohë (për provë) */
    @JvmField @Volatile var shk = 0
    @Volatile private var tr: AudioTrack? = null; @Volatile private var zero = 0L
    private val ts = AudioTimestamp(); private var tsOk = false; private var tsF = 0L; private var tsN = 0L; private var tsPyet = 0L; @Volatile private var nisur = 0L; private var fundit = .0

    init { m.degjohet = { degjohet() }; isDaemon = true }

    /** loja u ndal (pauza) */
    fun prit(v: Boolean) = synchronized(o) { loja = v; o.notifyAll() }
    /** aplikacioni nuk është para syve */
    fun jashte(v: Boolean) = synchronized(o) { jashte = v; o.notifyAll() }
    fun mbaro() = synchronized(o) { fund = true; o.notifyAll() }
    private val hesht get() = loja || jashte

    private fun hap(): AudioTrack {
        val fm = AudioFormat.Builder().setSampleRate(hz).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build(); val at = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        val mn = maxOf(0, AudioTrack.getMinBufferSize(hz, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT)); val b = AudioTrack.Builder().setAudioAttributes(at).setAudioFormat(fm).setTransferMode(AudioTrack.MODE_STREAM).setBufferSizeInBytes(maxOf(mn, Q * 4 * 10))
        if (Build.VERSION.SDK_INT >= 26) b.setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
        val t = b.build(); if (t.state != AudioTrack.STATE_INITIALIZED) { t.release(); throw IllegalStateException("AudioTrack") }
        // fillon me pak vonesë; po u shkëput zëri, zgjatet
        t.setBufferSizeInFrames(maxOf(mn / 4, Q * 4)); zero = m.tani; tsOk = false; return t
    }

    override fun run() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO); val b = ShortArray(Q * 2); var gab = 0; var luan = false; var nr = 0
        while (true) {
            synchronized(o) { if (hesht && !fund) { if (luan) { try { tr?.pause() } catch (e: IllegalStateException) { Log.w("LUGATI", "zëri", e) }; luan = false }; while (hesht && !fund) o.wait() } }
            if (fund) break
            try {
                val t = tr ?: hap().also { tr = it; shk = 0; luan = false }
                if (!luan) { tsOk = false; nisur = System.nanoTime(); t.play(); luan = true }
                m.hap(b); var i = 0; while (i < b.size) { val n = t.write(b, i, b.size - i); if (n < 0) throw IllegalStateException("write $n"); i += n; if (n == 0 && hesht) break }
                gab = 0; if (++nr % 64 == 0) { val u = t.underrunCount; if (u > shk) { shk = u; val f = t.bufferSizeInFrames; if (f < t.bufferCapacityInFrames) t.setBufferSizeInFrames(f + Q * 2) } }
            } catch (e: RuntimeException) { Log.w("LUGATI", "zëri", e); tr?.let { try { it.release() } catch (_: RuntimeException) {} }; tr = null; luan = false; if (++gab > 5) sleep(1000) else sleep(50) }
        }
        tr?.release(); tr = null
    }

    /** sekondat e mikserit që po dëgjohen tash; goja e atyre që flasin shkon pas kësaj ore */
    private fun degjohet(): Double { val t = tr ?: return m.koha; if (hesht) return fundit; val w = m.tani; val n = System.nanoTime(); var f: Long
        try { if (n - tsPyet > 300_000_000L) { tsPyet = n; if (t.getTimestamp(ts) && ts.framePosition > 0 && ts.nanoTime > nisur) { tsOk = true; tsF = ts.framePosition; tsN = ts.nanoTime } }
            f = zero + if (tsOk) tsF + (n - tsN) * hz / 1_000_000_000L else t.playbackHeadPosition.toLong() and 0xffffffffL } catch (e: IllegalStateException) { return m.koha }
        if (f > w) f = w; if (f < w - hz) f = w - Q * 4; fundit = f.toDouble() / hz; return fundit }

    // të drejtat e zërit: muzika tjetër ndalet sa luhet; kur vjen një thirrje, loja ndalet
    private var fok = false; private var kerkesa: AudioFocusRequest? = null; @JvmField @Volatile var humbi: (() -> Unit)? = null
    private val veshi = AudioManager.OnAudioFocusChangeListener { if (it == AudioManager.AUDIOFOCUS_LOSS || it == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) { fok = false; humbi?.invoke() } }
    @Suppress("DEPRECATION") fun merr(po: Boolean) { if (po == fok) return; fok = po; try {
        if (Build.VERSION.SDK_INT >= 26) { val k = kerkesa ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setOnAudioFocusChangeListener(veshi).build().also { kerkesa = it }; if (po) am.requestAudioFocus(k) else am.abandonAudioFocusRequest(k) }
        else if (po) am.requestAudioFocus(veshi, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN) else am.abandonAudioFocus(veshi) } catch (e: RuntimeException) { Log.w("LUGATI", "zëri", e) } }
}
