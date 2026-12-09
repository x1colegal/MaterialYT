import urllib.request
import re

req = urllib.request.Request(
    "https://m.youtube.com/",
    headers={"User-Agent": "Mozilla/5.0 (Linux; Android 10; Mobile Safari/537.36)"}
)

try:
    with urllib.request.urlopen(req) as res:
        html = res.read().decode('utf-8')
        match = re.search(r'ytcfg\.set\((\{.*?botguardData.*?\})\);', html)
        if match:
            print("FOUND ytcfg.set!")
        else:
            match2 = re.search(r'("botguardData"\s*:\s*\{[^\}]+\})', html)
            if match2:
                print("FOUND INSIDE:", html[max(0, html.find(match2.group(1))-100) : html.find(match2.group(1))+100])
except Exception as e:
    print("Error:", e)
