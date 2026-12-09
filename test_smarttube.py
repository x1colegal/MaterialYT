import urllib.request
import re

req = urllib.request.Request("https://raw.githubusercontent.com/yuliskov/SmartTube/master/common/src/main/java/com/liskovsoft/smartyoutubetv2/common/app/presenters/PlaybackPresenter.java", headers={"User-Agent": "Mozilla/5.0"})
try:
    with urllib.request.urlopen(req) as res:
        print(res.read().decode('utf-8')[:100])
except Exception as e:
    print("Error:", e)
