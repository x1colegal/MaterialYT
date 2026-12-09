import urllib.request
import re

req = urllib.request.Request("https://www.youtube.com/embed/DFzC6Wsb3ys", headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36"})
with urllib.request.urlopen(req) as res:
    html = res.read().decode('utf-8')

if "botguard" in html:
    print("Botguard script is in HTML!")
else:
    print("No botguard script in embed HTML!")
