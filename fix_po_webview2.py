import re

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

# Replace the script in onPageFinished
new_script = """val script = \"\"\"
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
                        \"\"\".trimIndent()"""

content = re.sub(
    r'val script = """[\s\S]*?""".trimIndent\(\)',
    new_script,
    content
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
