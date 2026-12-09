import re
with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'r') as f:
    content = f.read()

# Increase the timeout to 8 seconds instead of 3, because WebViews on phones can be slow!
replacement = """
                            if (!getPo()) {
                                var retries = 0;
                                var interval = setInterval(function() {
                                    if (getPo()) {
                                        clearInterval(interval);
                                    } else {
                                        retries++;
                                        if (retries >= 10) {
                                            clearInterval(interval);
                                            AndroidPoToken.onError("Timeout botguard");
                                        }
                                    }
                                }, 1000);
                            }
"""

content = re.sub(
    r'                            if \(\!getPo\(\)\) \{\n                                setTimeout\(function\(\) \{\n                                    if \(\!getPo\(\)\) AndroidPoToken\.onError\("Timeout botguard"\);\n                                \}, 3000\);\n                            \}',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'w') as f:
    f.write(content)
