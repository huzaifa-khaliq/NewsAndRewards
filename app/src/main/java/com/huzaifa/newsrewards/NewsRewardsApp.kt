package com.huzaifa.newsrewards

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate

class NewsRewardsApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val prefs = AppPrefs(this)
        AppCompatDelegate.setDefaultNightMode(
            if (prefs.darkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
        setupChannel()
    }

    private fun setupChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            getString(R.string.notif_channel_id),
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.enableVibration(true)
        getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }
}
