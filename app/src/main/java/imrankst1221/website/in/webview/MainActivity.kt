package imrankst1221.website.`in`.webview
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import java.io.ByteArrayInputStream

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var isDarkMode = false

    private val adDomains = listOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "ads.yahoo.com",
        "adnxs.com",
        "popads.net"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        val urlInput = findViewById<EditText>(R.id.urlInput)
        val btnGo = findViewById<Button>(R.id.btnGo)
        val btnDarkMode = findViewById<Button>(R.id.btnDarkMode)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url.toString()
                for (adDomain in adDomains) {
                    if (url.contains(adDomain)) {
                        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream("".toByteArray()))
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }
        }

        webView.loadUrl("https://www.google.com")

        btnGo.setOnClickListener {
            var query = urlInput.text.toString().trim()
            if (query.isNotEmpty()) {
                if (!query.startsWith("http://") && !query.startsWith("https://")) {
                    query = if (query.contains(".")) "https://$query" else "https://www.google.com/search?q=$query"
                }
                webView.loadUrl(query)
            }
        }

        btnDarkMode.setOnClickListener {
            isDarkMode = !isDarkMode
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(webView.settings, isDarkMode)
                Toast.makeText(this, if (isDarkMode) "تم تفعيل الوضع الليلي" else "تم إيقاف الوضع الليلي", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "جهازك لا يدعم التعتيم التلقائي للمواقع", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
