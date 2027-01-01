package com.huzaifa.newsrewards

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.messaging.FirebaseMessaging
import com.huzaifa.newsrewards.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: AppPrefs

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private val alertReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val t = intent?.getStringExtra(NewsMessagingService.EXTRA_TITLE) ?: return
            val b = intent.getStringExtra(NewsMessagingService.EXTRA_BODY).orEmpty()
            showAlertCard(t, b)
        }
    }

    private val askNotif = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        refreshPermissionText()
        toast(if (ok) "Notifications enabled" else "Notifications denied")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = AppPrefs(this)

        initThemeButton()
        initNewsList()
        initTopicButtons()
        initAds()
        refreshCoins()
        refreshPermissionText()

        prefs.lastTitle()?.let { showAlertCard(it, prefs.lastBody().orEmpty()) }
        handleLaunchIntent(intent)
        requestNotifPermissionIfNeeded()

        FirebaseMessaging.getInstance().token.addOnSuccessListener {
            Log.d("FCM", "deviceToken=$it")
        }
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this,
            alertReceiver,
            IntentFilter(NewsMessagingService.ACTION_ALERT),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(alertReceiver)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun initThemeButton() {
        binding.btnTheme.text = if (prefs.darkMode) "Light" else "Dark"
        binding.btnTheme.setOnClickListener {
            val next = !prefs.darkMode
            prefs.darkMode = next
            AppCompatDelegate.setDefaultNightMode(
                if (next) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    private fun initNewsList() {
        binding.rvStories.layoutManager = LinearLayoutManager(this)
        binding.rvStories.isNestedScrollingEnabled = false
        binding.rvStories.adapter = StoryAdapter(StoryData.list) { s ->
            MaterialAlertDialogBuilder(this)
                .setTitle(s.title)
                .setMessage("${s.summary}\n\nBy ${s.author} · ${s.city}")
                .setPositiveButton("Close", null)
                .show()
        }
    }

    private fun initTopicButtons() {
        refreshTopicLabel()

        binding.btnSubscribe.setOnClickListener {
            binding.btnSubscribe.isEnabled = false
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_NEWS)
                .addOnCompleteListener { task ->
                    binding.btnSubscribe.isEnabled = true
                    if (task.isSuccessful) {
                        prefs.newsSubscribed = true
                        refreshTopicLabel()
                        toast("Subscribed to news")
                    } else {
                        toast("Could not subscribe")
                    }
                }
        }

        binding.btnUnsubscribe.setOnClickListener {
            binding.btnUnsubscribe.isEnabled = false
            FirebaseMessaging.getInstance().unsubscribeFromTopic(TOPIC_NEWS)
                .addOnCompleteListener { task ->
                    binding.btnUnsubscribe.isEnabled = true
                    if (task.isSuccessful) {
                        prefs.newsSubscribed = false
                        refreshTopicLabel()
                        toast("Unsubscribed from news")
                    } else {
                        toast("Could not unsubscribe")
                    }
                }
        }
    }

    private fun refreshTopicLabel() {
        binding.tvTopic.text =
            if (prefs.newsSubscribed) "Topic 'news': Subscribed" else "Topic 'news': Not subscribed"
    }

    private fun initAds() {
        MobileAds.initialize(this) {
            binding.adBanner.loadAd(AdRequest.Builder().build())
            loadInterstitial()
            loadRewarded()
        }

        binding.btnInterstitial.setOnClickListener {
            val ad = interstitialAd
            if (ad != null) {
                ad.show(this)
            } else {
                toast("Loading ad...")
                loadInterstitial()
            }
        }

        binding.btnRewarded.setOnClickListener {
            val ad = rewardedAd
            if (ad != null) {
                ad.show(this) { item ->
                    val reward = if (item.amount > 0) item.amount else COINS_PER_REWARD
                    prefs.coins += reward
                    refreshCoins()
                    toast("+$reward coins saved")
                }
            } else {
                toast("Loading rewarded ad...")
                loadRewarded()
            }
        }
    }

    private fun loadInterstitial() {
        binding.btnInterstitial.isEnabled = false
        binding.btnInterstitial.text = "Loading..."

        InterstitialAd.load(
            this,
            getString(R.string.test_interstitial_id),
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    binding.btnInterstitial.isEnabled = true
                    binding.btnInterstitial.text = "Interstitial Ad"

                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            // reload next ad right after dismiss
                            loadInterstitial()
                        }

                        override fun onAdFailedToShowFullScreenContent(err: AdError) {
                            interstitialAd = null
                            loadInterstitial()
                        }
                    }
                }

                override fun onAdFailedToLoad(err: LoadAdError) {
                    interstitialAd = null
                    binding.btnInterstitial.isEnabled = true
                    binding.btnInterstitial.text = "Retry Ad"
                }
            }
        )
    }

    private fun loadRewarded() {
        binding.btnRewarded.isEnabled = false
        binding.btnRewarded.text = "Loading..."

        RewardedAd.load(
            this,
            getString(R.string.test_rewarded_id),
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    binding.btnRewarded.isEnabled = true
                    binding.btnRewarded.text = "Earn +25 Coins"

                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            rewardedAd = null
                            loadRewarded()
                        }

                        override fun onAdFailedToShowFullScreenContent(err: AdError) {
                            rewardedAd = null
                            loadRewarded()
                        }
                    }
                }

                override fun onAdFailedToLoad(err: LoadAdError) {
                    rewardedAd = null
                    binding.btnRewarded.isEnabled = true
                    binding.btnRewarded.text = "Retry Reward"
                }
            }
        )
    }

    private fun refreshCoins() {
        binding.tvCoins.text = "${prefs.coins} Coins"
    }

    private fun requestNotifPermissionIfNeeded() {
        // API 33+ runtime permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            askNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun refreshPermissionText() {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        binding.tvPermission.text = if (granted) "Alerts: On" else "Alerts: Off"
    }

    private fun handleLaunchIntent(intent: Intent?) {
        val t = intent?.getStringExtra(NewsMessagingService.EXTRA_TITLE) ?: return
        val b = intent.getStringExtra(NewsMessagingService.EXTRA_BODY).orEmpty()
        prefs.saveAlert(t, b)
        showAlertCard(t, b)
    }

    private fun showAlertCard(title: String, body: String) {
        binding.cardAlert.visibility = View.VISIBLE
        binding.tvAlertTitle.text = title
        binding.tvAlertBody.text = body
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        private const val TOPIC_NEWS = "news"
        private const val COINS_PER_REWARD = 25
    }
}
