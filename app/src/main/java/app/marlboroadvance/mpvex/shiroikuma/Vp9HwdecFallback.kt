package app.marlboroadvance.mpvex.shiroikuma

import android.util.Log
import `is`.xyz.mpv.MPVLib

/**
 * Takes VP9 off the direct hardware path ("HW+", `hwdec=mediacodec`) by itself.
 *
 * On the Huawei Mate XT the hardware VP9 decoder hands out buffers that are larger than the
 * picture, and the direct (zero-copy) path does not apply the crop: a 960×720 VP9 file showed as a
 * small picture in the top left corner of a solid green plane. The same decoder is correct through
 * the copying path ("HW", `mediacodec-copy`) and so is software decoding (白い熊, 2026-12-13). A
 * decoder that opens and then shows a wrong picture never triggers mpv's own fallback list, so the
 * switch is made here, from the codec of the file.
 *
 * - Only when the FIRST choice in `hwdec` is the direct path. "HW" and "SW" are left alone.
 * - The switch happens once per file, when mpv announces the video codec. A decoder picked by hand
 *   afterwards (the decoder chip) stays until the next file.
 * - The previous value comes back with the next file that is not VP9 — but only while `hwdec`
 *   still holds what was set here, so a choice made by hand is never overwritten.
 */
object Vp9HwdecFallback {
  private const val TAG = "Vp9HwdecFallback"
  private const val DIRECT = "mediacodec"
  private const val FALLBACK = "mediacodec-copy,no"

  /** `hwdec` as it was before the switch; null while nothing is switched. */
  private var saved: String? = null

  /** Called with mpv's `video-format` (the codec name, e.g. "vp9", "h264") whenever it changes. */
  fun onVideoFormat(format: String) {
    if (format.isEmpty()) return
    try {
      val current = MPVLib.getPropertyString("hwdec") ?: return
      if (format == "vp9") {
        val first = current.split(',').first().trim()
        if (first == DIRECT || first == "auto") {
          saved = current
          MPVLib.setPropertyString("hwdec", FALLBACK)
          Log.e(TAG, "VP9: hwdec $current -> $FALLBACK")
        }
      } else {
        val previous = saved ?: return
        saved = null
        if (current == FALLBACK) MPVLib.setPropertyString("hwdec", previous)
      }
    } catch (e: Exception) {
      Log.e(TAG, "hwdec switch failed", e)
    }
  }
}
