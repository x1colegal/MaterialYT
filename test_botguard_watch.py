import urllib.request
import re

req = urllib.request.Request(
    "https://www.youtube.com/watch?v=3LNSO04_f9Y",
    headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36"}
)

try:
    with urllib.request.urlopen(req) as res:
        html = res.read().decode('utf-8')
        if "botguard" in html:
            print("botguard found!")
        else:
            print("botguard NOT found!")
except Exception as e:
    print("Error:", e)
