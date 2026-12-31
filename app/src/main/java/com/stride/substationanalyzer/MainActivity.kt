package com.stride.substationanalyzer

import android.content.Context
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    inner class LicBridge(private val ctx: Context) {
        private val prefs = ctx.getSharedPreferences("stride_lic_prefs_v3", Context.MODE_PRIVATE)

        private fun hwDeviceId(): String {
            val aid = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "DEV0000"
            val clean = aid.replace(Regex("[^A-Za-z0-9]"), "").uppercase().takeLast(6).padStart(6, '0')
            return "SITE-$clean"
        }

        @JavascriptInterface
        fun getLicenseJson(): String {
            val saved = prefs.getString("lic_json", null)
            if (saved != null && saved.isNotBlank()) {
                return saved
            }
            val now = System.currentTimeMillis()
            val threeMonthsMs = 90L * 24L * 60L * 60L * 1000L
            val obj = JSONObject()
            obj.put("deviceId", hwDeviceId())
            obj.put("expiresAt", now + threeMonthsMs)
            obj.put("usedCodes", org.json.JSONArray())
            val initStr = obj.toString()
            prefs.edit().putString("lic_json", initStr).apply()
            return initStr
        }

        @JavascriptInterface
        fun saveLicenseJson(jsonStr: String) {
            prefs.edit().putString("lic_json", jsonStr).apply()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        val s: WebSettings = webView.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.allowFileAccess = true
        s.loadWithOverviewMode = true
        s.useWideViewPort = true
        webView.addJavascriptInterface(LicBridge(this), "AndroidLicBridge")
        webView.webViewClient = WebViewClient()
        webView.loadUrl("file:///android_asset/index.html")
        setContentView(webView)
    }
}
