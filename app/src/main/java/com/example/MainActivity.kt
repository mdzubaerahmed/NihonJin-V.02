package com.example

import android.annotation.SuppressLint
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
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // The web app keeps a history guard entry per screen (and an exit
        // Yes/No dialog at Home), so WebView back drives its back-stack.
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
