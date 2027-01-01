package com.huzaifa.newsrewards

import android.content.Context

class AppPrefs(context: Context) {

    private val sp = context.getSharedPreferences("news_rewards_sp", Context.MODE_PRIVATE)

    var coins: Int
        get() = sp.getInt("coins", 0)
        set(value) = sp.edit().putInt("coins", value).apply()

    var newsSubscribed: Boolean
        get() = sp.getBoolean("topic_news", false)
        set(value) = sp.edit().putBoolean("topic_news", value).apply()

    var darkMode: Boolean
        get() = sp.getBoolean("dark_mode", false)
        set(value) = sp.edit().putBoolean("dark_mode", value).apply()

    fun saveAlert(title: String, body: String) {
        sp.edit()
            .putString("last_title", title)
            .putString("last_body", body)
            .apply()
    }

    fun lastTitle(): String? = sp.getString("last_title", null)
    fun lastBody(): String? = sp.getString("last_body", null)
}
