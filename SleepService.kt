package com.aadi.sleepguard

import android.accessibilityservice.AccessibilityService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.core.app.NotificationCompat

class SleepService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val waitMs = 2 * 60 * 1000L
    private val channelId = "sleepguard_channel"

    private val warnTask = Runnable {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (pm.isInteractive) {
            sendWarning()
            handler.postDelayed(lockTask, waitMs)
        }
    }

    private val lockTask = Runnable {
        pauseMedia()
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(this, AdminReceiver::class.java)
        if (dpm.isAdminActive(admin)) {
            dpm.lockNow()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        createChannel()
        restartTimer()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        restartTimer()
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(warnTask)
        handler.removeCallbacks(lockTask)
        super.onDestroy()
    }

    private fun restartTimer() {
        handler.removeCallbacks(warnTask)
        handler.removeCallbacks(lockTask)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(1)
        handler.postDelayed(warnTask, waitMs)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                channelId, "SleepGuard", NotificationManager.IMPORTANCE_HIGH
            )
            nm.createNotificationChannel(ch)
        }
    }

    private fun sendWarning() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val n = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("जाग रहे हो?")
            .setContentText("2 मिनट में फ़ोन लॉक हो जाएगा। स्क्रीन छूओ।")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()
        nm.notify(1, n)
    }

    private fun pauseMedia() {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE))
    }
}
