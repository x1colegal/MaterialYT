import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

# Replace url
content = re.sub(
    r'loadUrl\("https://www\.youtube\.com/"\)',
    'loadUrl("https://www.youtube.com/watch?v=hFTEUmi3oz4")',
    content
)

# Add mediaPlaybackRequiresUserGesture
content = re.sub(
    r'settings\.domStorageEnabled = true',
    'settings.domStorageEnabled = true\n                settings.mediaPlaybackRequiresUserGesture = true',
    content
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
