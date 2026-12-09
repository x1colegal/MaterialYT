import re
with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'r') as f:
    content = f.read()

content = content.replace("fun get(): Result?", "fun get(activity: android.app.Activity? = null): Result?")
content = content.replace("generateAsync { result ->", "generateAsync(activity) { result ->")
content = content.replace("private fun generateAsync(callback: (Result?) -> Unit)", "private fun generateAsync(activity: android.app.Activity?, callback: (Result?) -> Unit)")

replacement = """        val webView = WebView(activity ?: MaterialYtApp.instance)
        
        // Attach to window so it isn't paused!
        if (activity != null) {
            val params = android.view.ViewGroup.LayoutParams(1, 1)
            activity.addContentView(webView, params)
            webView.alpha = 0f
        }"""

content = re.sub(
    r'        val activity = MainActivity\.instance\n        val webView = WebView\(activity \?\: MaterialYtApp\.instance\)\n        \n        // Attach to window so it isn\'t paused!\n        if \(activity \!\= null\) \{\n            val params = android\.view\.ViewGroup\.LayoutParams\(1, 1\)\n            activity\.addContentView\(webView, params\)\n            webView\.alpha = 0f\n        \}',
    replacement,
    content
)

with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'w') as f:
    f.write(content)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    main_content = f.read()
    
main_content = main_content.replace('Thread { runCatching { PoTokenGenerator.get() } }.start()', 'Thread { runCatching { PoTokenGenerator.get(this) } }.start()')

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(main_content)
