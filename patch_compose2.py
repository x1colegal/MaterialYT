import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

po_token_composable = """
@androidx.compose.runtime.Composable
fun PoTokenWebView() {
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { context ->
            android.webkit.WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36"
                
                addJavascriptInterface(object : Any() {
                    @android.webkit.JavascriptInterface
                    fun onTokenGenerated(visitorData: String, poToken: String) {
                        PoTokenGenerator.setCached(visitorData, poToken)
                    }
                    @android.webkit.JavascriptInterface
                    fun onError(msg: String) {
                    }
                }, "AndroidPoToken")
                
                webViewClient = object : android.webkit.WebViewClient() {
                    override fun onPageFinished(view: android.webkit.WebView, url: String) {
                        val script = \"\"\"
                            (function() {
                                try {
                                    if (!window.ytcfg) return;
                                    var visitorData = window.ytcfg.get('VISITOR_DATA');
                                    if (!visitorData) return;
                                    
                                    function getPo() {
                                        var bgClass = window.botguard && window.botguard.bg ? window.botguard.bg : (window._yt_botguard ? window._yt_botguard : null);
                                        if (bgClass) {
                                            var bg = new bgClass('AWAW');
                                            bg.invoke(function(poToken) {
                                                AndroidPoToken.onTokenGenerated(visitorData, poToken);
                                            }, true);
                                            return true;
                                        }
                                        return false;
                                    }
                                    
                                    if (!getPo()) {
                                        var retries = 0;
                                        var interval = setInterval(function() {
                                            if (getPo() || retries >= 15) {
                                                clearInterval(interval);
                                            }
                                            retries++;
                                        }, 1000);
                                    }
                                } catch(e) {}
                            })();
                        \"\"\".trimIndent()
                        view.evaluateJavascript(script, null)
                    }
                }
                loadUrl("https://www.youtube.com/embed/DFzC6Wsb3ys")
            }
        },
        modifier = androidx.compose.ui.Modifier.size(androidx.compose.ui.unit.dp(1f)).alpha(0f)
    )
}
"""

content = content.replace("class MainActivity : ComponentActivity() {", po_token_composable + "\nclass MainActivity : ComponentActivity() {")

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
