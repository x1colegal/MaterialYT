import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

new_script = """val script = \"\"\"
                            (function() {
                                try {
                                    if (!window.ytcfg) return;
                                    var visitorData = window.ytcfg.get('VISITOR_DATA');
                                    if (!visitorData) return;
                                    
                                    function getPo() {
                                        var program = "";
                                        var bgConfig = window.ytcfg.get('BOTGUARD_EXPERIMENT_CONFIG');
                                        if (bgConfig && bgConfig.program) program = bgConfig.program;
                                        else {
                                            var vars = window.ytcfg.get('PLAYER_VARS');
                                            if (vars && vars.botguardData) {
                                                try {
                                                    program = JSON.parse(vars.botguardData).program;
                                                } catch(e){}
                                            }
                                        }
                                        if (!program) {
                                            // Fallback for embed
                                            program = "AWAW";
                                        }
                                        
                                        var globalName = "bg";
                                        if (bgConfig && bgConfig.globalName) globalName = bgConfig.globalName;
                                        
                                        var bgClass = null;
                                        if (window.botguard && window.botguard[globalName]) {
                                            bgClass = window.botguard[globalName];
                                        } else if (window[globalName]) {
                                            bgClass = window[globalName];
                                        } else if (window._yt_botguard) {
                                            bgClass = window._yt_botguard;
                                        } else if (window.botguard && window.botguard.bg) {
                                            bgClass = window.botguard.bg;
                                        }
                                        
                                        if (bgClass) {
                                            var bg = new bgClass(program);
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
                        \"\"\".trimIndent()"""

# We need to replace the old script definition
content = re.sub(r'val script = """[\s\S]*?""".trimIndent\(\)', new_script, content)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
