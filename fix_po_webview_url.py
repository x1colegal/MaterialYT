import re

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

content = re.sub(
    r'loadUrl\("https://www\.youtube\.com/watch\?v=hFTEUmi3oz4"\)',
    'loadUrl("https://www.youtube.com/embed/1EAg7X4u8R8?autoplay=1")',
    content
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
