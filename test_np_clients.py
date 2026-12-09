import urllib.request
import json
import re

req = urllib.request.Request(
    "https://raw.githubusercontent.com/TeamNewPipe/NewPipeExtractor/v0.24.2/extractor/src/main/java/org/schabi/newpipe/extractor/services/youtube/extractors/YoutubeStreamExtractor.java",
    headers={"User-Agent": "Mozilla/5.0"}
)

try:
    with urllib.request.urlopen(req) as res:
        code = res.read().decode('utf-8')
        for line in code.split('\n'):
            if "clientName" in line or "client" in line or "ANDROID" in line or "WEB" in line or "TV" in line or "IOS" in line:
                print(line.strip()[:80])
except Exception as e:
    pass
