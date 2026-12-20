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

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (isDarkMode) {
                    applyDarkMode(true)
                }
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
            applyDarkMode(isDarkMode)
            Toast.makeText(
                this,
                if (isDarkMode) "تم تفعيل الوضع الليلي" else "تم إيقاف الوضع الليلي",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun applyDarkMode(enable: Boolean) {
        val filter = if (enable) "invert(1) hue-rotate(180deg)" else "none"
        val bg = if (enable) "#121212" else "#ffffff"
        val js = """
            (function() {
                document.documentElement.style.filter = '$filter';
                document.documentElement.style.backgroundColor = '$bg';
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
