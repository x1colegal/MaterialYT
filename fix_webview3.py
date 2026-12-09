import re

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

# Replace settings for the hidden webview
content = re.sub(
    r'android\.webkit\.WebView\(context\)\.apply \{\n\s*settings\.javaScriptEnabled = true\n\s*settings\.domStorageEnabled = true\n\s*settings\.mediaPlaybackRequiresUserGesture = true',
    'android.webkit.WebView(context).apply {\n                    settings.javaScriptEnabled = true\n                    settings.domStorageEnabled = true\n                    settings.mediaPlaybackRequiresUserGesture = false',
    content
)

# Update URL
content = content.replace(
    'loadUrl("https://www.youtube.com/embed/1EAg7X4u8R8?autoplay=1")',
    'loadUrl("https://www.youtube.com/embed/1EAg7X4u8R8?autoplay=1&mute=1")'
)

# Move script injection to onPageStarted and onPageFinished
script_block = """
                webViewClient = object : android.webkit.WebViewClient() {
                    val interceptScript = \"\"\"
                        (function() {
                            if (window.__fetchIntercepted) return;
                            window.__fetchIntercepted = true;
                            var origFetch = window.fetch;
                            window.fetch = function() {
                                try {
                                    var url = arguments[0];
                                    var opts = arguments[1];
                                    if (url && typeof url === 'string' && url.indexOf('/youtubei/v1/player') !== -1 && opts && opts.body) {
                                        var bodyStr = typeof opts.body === 'string' ? opts.body : new TextDecoder().decode(opts.body);
                                        if (bodyStr.indexOf('poToken') !== -1) {
                                            var bodyObj = JSON.parse(bodyStr);
                                            if (bodyObj.serviceIntegrityDimensions && bodyObj.serviceIntegrityDimensions.poToken) {
                                                var poToken = bodyObj.serviceIntegrityDimensions.poToken;
                                                var visitorData = window.ytcfg ? window.ytcfg.get('VISITOR_DATA') : "";
                                                window.AndroidPoToken.onTokenGenerated(visitorData, poToken);
                                            }
                                        }
                                    }
                                } catch(e) {}
                                return origFetch.apply(this, arguments);
                            };
                            var origXHR = window.XMLHttpRequest.prototype.open;
                            window.XMLHttpRequest.prototype.open = function(method, url) {
                                this.__url = url;
                                return origXHR.apply(this, arguments);
                            };
                            var origXHRSend = window.XMLHttpRequest.prototype.send;
                            window.XMLHttpRequest.prototype.send = function(body) {
                                try {
                                    if (this.__url && this.__url.indexOf('/youtubei/v1/player') !== -1 && body && typeof body === 'string' && body.indexOf('poToken') !== -1) {
                                        var bodyObj = JSON.parse(body);
                                        if (bodyObj.serviceIntegrityDimensions && bodyObj.serviceIntegrityDimensions.poToken) {
                                            var poToken = bodyObj.serviceIntegrityDimensions.poToken;
                                            var visitorData = window.ytcfg ? window.ytcfg.get('VISITOR_DATA') : "";
                                            window.AndroidPoToken.onTokenGenerated(visitorData, poToken);
                                        }
                                    }
                                } catch(e) {}
                                return origXHRSend.apply(this, arguments);
                            };
                        })();
                    \"\"\".trimIndent()

                    override fun onPageStarted(view: android.webkit.WebView, url: String?, favicon: android.graphics.Bitmap?) {
                        view.evaluateJavascript(interceptScript, null)
                    }
                    override fun onPageFinished(view: android.webkit.WebView, url: String?) {
                        view.evaluateJavascript(interceptScript, null)
                    }
                }
"""

content = re.sub(
    r'webViewClient = object : android\.webkit\.WebViewClient\(\) \{[\s\S]*?\}\n\s*loadUrl\("https://www\.youtube\.com/embed/',
    script_block.strip() + '\n                loadUrl("https://www.youtube.com/embed/',
    content
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
