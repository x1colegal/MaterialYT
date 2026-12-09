import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

# 1. Remove the Thread from onCreate
content = re.sub(r'\s*Thread \{ runCatching \{ PoTokenGenerator\.get\(this\) \} \}\.start\(\)', '', content)

# 2. Add PoTokenWebView composable
po_token_composable = """
@Composable
fun PoTokenWebView() {
    AndroidView(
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
                        // ignore, retry later or handle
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
        modifier = Modifier.size(1.dp).alpha(0f)
    )
}
"""

content = content.replace("@Composable\nfun App() {", po_token_composable + "\n@Composable\nfun App() {")

# Add it inside App()
content = content.replace("MaterialTheme(colorScheme = scheme) {", "MaterialTheme(colorScheme = scheme) {\n        PoTokenWebView()")

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)

with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'r') as f:
    po_content = f.read()

po_new = """package com.x1colegal.materialyt

import java.util.concurrent.CountDownLatch

object PoTokenGenerator {
    data class Result(val visitorData: String, val poToken: String)

    private var cachedResult: Result? = null
    private val latch = CountDownLatch(1)

    fun get(activity: android.app.Activity? = null): Result? {
        cachedResult?.let { return it }
        // Don't wait forever. If the UI generated it, great. Else, wait max 3 seconds.
        latch.await(3, java.util.concurrent.TimeUnit.SECONDS)
        return cachedResult
    }

    fun setCached(visitorData: String, poToken: String) {
        if (cachedResult == null) {
            AppLog.event("po_token generated visitor=${visitorData.take(5)}... token=${poToken.take(5)}...")
            cachedResult = Result(visitorData, poToken)
            latch.countDown()
        }
    }
}
"""

with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'w') as f:
    f.write(po_new)
