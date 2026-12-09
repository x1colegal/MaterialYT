import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

replacement = """
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // Pre-generate po_token in background
        Thread { runCatching { PoTokenGenerator.get() } }.start()
"""

content = re.sub(
    r'    override fun onCreate\(savedInstanceState: Bundle\?\) \{\n        super\.onCreate\(savedInstanceState\)\n        instance = this\n        WindowCompat\.setDecorFitsSystemWindows\(window, false\)',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
