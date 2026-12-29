package app.marlboroadvance.mpvex.shiroikuma

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Lifecycle
import app.marlboroadvance.mpvex.shiroikuma.cast.CastSession
import app.marlboroadvance.mpvex.shiroikuma.voice.VoiceSession
import app.marlboroadvance.mpvex.ui.player.PlayerActivity
import `is`.xyz.mpv.MPVLib
import `is`.xyz.mpv.Utils
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * The `screen_state` automation method — which video is on the screen and where it stands, as a
 * link that opens it there again — and the taking of such a link.
 *
 * 自由作業盤 takes a screenshot and asks the app in front what it shows; the answer becomes the
 * link kept with the picture, and 白い熊 書類管理 opens it with
 * `Intent(ACTION_VIEW, Uri.parse(url)).setPackage(<this app>)`.
 *
 * ## The link
 *
 * `shiroikuma-mpvkakucho://open?file=<path>&t=<seconds>` for a file on the phone,
 * `shiroikuma-mpvkakucho://open?url=<address>&t=<seconds>` for a stream. The address of a stream
 * travels inside our own link rather than with a `t` of its own: a parameter added to somebody
 * else's address goes to their server, which may refuse it or serve something else.
 *
 * ## What gets no link
 *
 * It answers from what is on the screen now and starts nothing. No player in front, nothing loaded,
 * sound alone (a memo is not a video), a file of a network connection of this app (it plays through
 * an address that lives only as long as the player) and a file known only by a `content://` address
 * all answer `ERROR:<why>`, which the caller reads as “no link”. This app has no private mode, so
 * `private` is never sent. Nothing is recorded anywhere.
 *
 * ## Threads
 *
 * `call()` arrives on a binder thread; the player is read on the main thread. The binder thread
 * waits at most [TIMEOUT_MS] and then answers `ERROR:busy` rather than hold the caller.
 */
object ScreenState {

    const val METHOD = "screen_state"

    const val SCHEME = "shiroikuma-mpvkakucho"
    private const val HOST = "open"
    private const val PARAM_FILE = "file"
    private const val PARAM_ADDRESS = "url"
    private const val PARAM_AT = "t"

    /** On the intent a link was turned into: the place to start at, in whole seconds. */
    const val EXTRA_AT = "shiroikuma.mpvkakucho.extra.LINK_AT"

    private const val TIMEOUT_MS = 1500L
    private const val MAX_LINK = 4000

    /** Runs on the binder thread. */
    fun call(): Bundle {
        val answer = AtomicReference<Bundle>()
        val done = CountDownLatch(1)
        Handler(Looper.getMainLooper()).post {
            answer.set(runCatching { read() }.getOrElse { error(it.javaClass.simpleName) })
            done.countDown()
        }
        try {
            if (!done.await(TIMEOUT_MS, TimeUnit.MILLISECONDS)) return error("busy")
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            return error("interrupted")
        }
        return answer.get() ?: error("no answer")
    }

    /** Main thread. */
    private fun read(): Bundle {
        val player = PlayerActivity.shown()
        if (player == null || !player.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            return error("no video on the screen")
        }
        if (VoiceSession.audio) return error("no video on the screen")
        // While a cast runs the phone's own player stands still: the place is the TV's.
        val seconds = (if (CastSession.active) CastSession.position.toInt() else MPVLib.getPropertyInt("time-pos"))
            ?: return error("no video on the screen")
        val (file, address) = player.mediaForLink()
        val url = link(file, address, seconds.coerceAtLeast(0))
            ?: return error("this video has no address that lasts")
        if (url.length > MAX_LINK) return error("the link is too long")
        return Bundle().apply {
            putString(AutomationProvider.KEY_RESULT, "OK")
            putString("kind", "video")
            putString("title", player.getTitleForControls())
            putString("url", url)
        }
    }

    /** The link for a file on the phone or for a stream; null where there is neither. */
    fun link(file: String?, address: String?, seconds: Int): String? {
        val builder = Uri.Builder().scheme(SCHEME).authority(HOST)
        when {
            file != null -> builder.appendQueryParameter(PARAM_FILE, file)
            address != null -> builder.appendQueryParameter(PARAM_ADDRESS, address)
            else -> return null
        }
        return builder.appendQueryParameter(PARAM_AT, seconds.toString()).build().toString()
    }

    fun isLink(intent: Intent?): Boolean =
        intent?.action == Intent.ACTION_VIEW && intent.data?.scheme == SCHEME

    /**
     * The intent the player understands, made from a link of ours: the file or the stream as its
     * data, the place in [EXTRA_AT]. Null where the link names nothing this app would have written
     * — a stream is taken only with a scheme mpv plays, never `file`, `content` or `data`.
     */
    fun open(intent: Intent): Intent? = runCatching {
        val link = intent.data ?: return null
        if (link.host != HOST) return null
        val file = link.getQueryParameter(PARAM_FILE)
        val address = link.getQueryParameter(PARAM_ADDRESS)
        val target = when {
            !file.isNullOrBlank() && file.startsWith("/") -> Uri.fromFile(File(file))
            !address.isNullOrBlank() -> Uri.parse(address).takeIf {
                it.scheme in Utils.PROTOCOLS && it.scheme != "file" && it.scheme != "content" && it.scheme != "data"
            }
            else -> null
        } ?: return null
        Intent(Intent.ACTION_VIEW, target).apply {
            setPackage(intent.`package`)
            component = intent.component
            putExtra(EXTRA_AT, link.getQueryParameter(PARAM_AT)?.toIntOrNull()?.coerceAtLeast(0) ?: 0)
        }
    }.getOrNull()

    private fun error(why: String) =
        Bundle().apply { putString(AutomationProvider.KEY_RESULT, "ERROR:$why") }
}
