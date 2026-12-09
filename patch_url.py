import re
with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'r') as f:
    content = f.read()

content = content.replace('"https://www.youtube.com/embed/DFzC6Wsb3ys"', '"https://www.youtube.com/"')
content = content.replace('var bg = new window.botguard.bg', 'var bg = new (window.botguard.bg || window._yt_botguard || window.botguard)(')

with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'w') as f:
    f.write(content)
