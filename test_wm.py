import re
with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'r') as f:
    content = f.read()

replacement = """        val activity = MainActivity.instance
        val webView = WebView(activity ?: MaterialYtApp.instance)
        
        // Attach to window so it isn't paused!
        if (activity != null) {
            val params = android.view.ViewGroup.LayoutParams(1, 1)
            activity.addContentView(webView, params)
            webView.alpha = 0f
        }"""

content = re.sub(
    r'        val webView = WebView\(MaterialYtApp\.instance\)',
    replacement,
    content
)

with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'w') as f:
    f.write(content)
