package app.marlboroadvance.mpvex.shiroikuma.cast

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import app.marlboroadvance.mpvex.R

/**
 * 白い熊 Cast: keeps the phone serving the video while the screen is off. The cast itself lives in
 * [CastSession]; this service only holds the process, the processor and the Wi-Fi awake, and shows
 * the notification with its "Stop casting".
 */
class CastService : Service() {
    private var wake: PowerManager.WakeLock? = null
    private var wifi: WifiManager.WifiLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { CastSession.stop(); stopSelf(); return START_NOT_STICKY }
        if (intent?.action == ACTION_END) { stopSelf(); return START_NOT_STICKY }
        val name = intent?.getStringExtra(EXTRA_NAME).orEmpty()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager?.createNotificationChannel(NotificationChannel(CHANNEL, getString(R.string.sk_cast_title), NotificationManager.IMPORTANCE_LOW))
        }
        val stop = PendingIntent.getService(this, 1, Intent(this, CastService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.sk_cast_casting_to, name))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, getString(R.string.sk_cast_stop), stop)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) startForeground(NOTIFICATION, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(NOTIFICATION, notification)
        if (wake == null) wake = runCatching {
            (getSystemService(Context.POWER_SERVICE) as PowerManager).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "mpvkakucho:cast").apply { setReferenceCounted(false); acquire(12 * 60 * 60 * 1000L) }
        }.getOrNull()
        if (wifi == null) wifi = runCatching {
            @Suppress("DEPRECATION")
            (applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager).createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "mpvkakucho:cast").apply { setReferenceCounted(false); acquire() }
        }.getOrNull()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        runCatching { wake?.release() }; wake = null
        runCatching { wifi?.release() }; wifi = null
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "sk_cast"
        private const val NOTIFICATION = 7310
        private const val ACTION_STOP = "shiroikuma.mpvkakucho.cast.STOP"
        private const val ACTION_END = "shiroikuma.mpvkakucho.cast.END"
        private const val EXTRA_NAME = "name"

        fun start(context: Context, name: String) {
            val i = Intent(context, CastService::class.java).putExtra(EXTRA_NAME, name)
            runCatching { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(i) else context.startService(i) }
        }
        /** Ends the service through a command of its own, so that it is never stopped before it has become a foreground service. */
        fun stop(context: Context) { runCatching { context.startService(Intent(context, CastService::class.java).setAction(ACTION_END)) } }
    }
}
