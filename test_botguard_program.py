import urllib.request
import re

req = urllib.request.Request(
    "https://www.youtube.com/embed/DFzC6Wsb3ys",
    headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36"}
)

try:
    with urllib.request.urlopen(req) as res:
        html = res.read().decode('utf-8')
        match = re.search(r'program"\s*:\s*"([^"]+)"', html)
        if match:
            print("FOUND PROGRAM:", match.group(1)[:20])
        else:
            print("NOT FOUND")
except Exception as e:
    print("Error:", e)
