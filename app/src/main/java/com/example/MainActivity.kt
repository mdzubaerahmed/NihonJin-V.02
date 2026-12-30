package com.example

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import java.io.ByteArrayInputStream
import java.io.InputStream

/**
 * NihonJin updated version: the full web app (assets/www) runs in a WebView,
 * served from a virtual https origin so localStorage, fetch and the service
 * worker behave like the web version. Binary media (audio/images/video) is
 * stored base64-encoded (*.b64) in the repository and decoded here on the
 * fly; if CI decoded real files before building, those are served first.
 */
class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private var pendingAuthJs: String? = null

    // Google sign-in fix: OAuth is blocked inside WebView and nihonjin.local
    // is not an authorized Firebase domain. Sign-in happens in external
    // Chrome on mdzubaerahmed.github.io/auth.html; the Google ID token
    // returns via nihonjin://auth deep link and is injected into the page.
    private fun handleAuthIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "nihonjin" && data.host == "auth") {
            val token = data.getQueryParameter("idToken") ?: return
            val state = data.getQueryParameter("state") ?: ""
            val js = "window.__njAuthToken && window.__njAuthToken(" +
                org.json.JSONObject.quote(token) + "," + org.json.JSONObject.quote(state) + ")"
            pendingAuthJs = js
            if (::webView.isInitialized) webView.evaluateJavascript(js, null)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthIntent(intent)
    }

    private fun mimeFor(path: String): String = when {
        path.endsWith(".html") -> "text/html"
        path.endsWith(".js") -> "text/javascript"
        path.endsWith(".css") -> "text/css"
        path.endsWith(".json") -> "application/json"
        path.endsWith(".webmanifest") -> "application/manifest+json"
        path.endsWith(".svg") -> "image/svg+xml"
        path.endsWith(".png") -> "image/png"
        path.endsWith(".jpg") || path.endsWith(".jpeg") -> "image/jpeg"
        path.endsWith(".opus") -> "audio/ogg"
        path.endsWith(".mp4") -> "video/mp4"
        else -> "application/octet-stream"
    }

    private fun serveAsset(path: String): WebResourceResponse? {
        val assetPath = "www/" + path.trimStart('/')
        val stream: InputStream? = try {
            assets.open(assetPath)
        } catch (e: Exception) {
            null
        }
        if (stream != null) {
            return WebResourceResponse(mimeFor(path), "utf-8", stream)
        }
        // Fall back to base64-encoded media committed to the repository.
        return try {
            val b64 = assets.open("$assetPath.b64").bufferedReader().readText().trim()
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            WebResourceResponse(mimeFor(path), null, ByteArrayInputStream(bytes))
        } catch (e: Exception) {
            null
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        webView.setBackgroundColor(android.graphics.Color.rgb(241, 241, 241))
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = false
            allowContentAccess = false
        }
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url
                if (url.scheme == "nihonjin" && url.host == "auth-start") {
                    val state = url.getQueryParameter("state") ?: ""
                    val authUrl = "https://mdzubaerahmed.github.io/NihonJin/auth.html?state=" +
                        Uri.encode(state)
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(authUrl)))
                    return true
                }
                return false
            }

            override fun onPageFinished(view: WebView, url: String?) {
                pendingAuthJs?.let { view.evaluateJavascript(it, null) }
            }

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val url = request.url
                if (url.host == "nihonjin.local") {
                    val path = url.path ?: "/index.html"
                    return serveAsset(if (path == "/") "/index.html" else path)
                }
                return null
            }
        }
        setContentView(webView)
        webView.loadUrl("https://nihonjin.local/index.html")
        handleAuthIntent(intent)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // The web app keeps a history guard entry per screen (and an exit
        // Yes/No dialog at Home), so WebView back drives its back-stack.
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
