import urllib.request
import re

req = urllib.request.Request(
    "https://m.youtube.com/",
    headers={"User-Agent": "Mozilla/5.0 (Linux; Android 10; Mobile Safari/537.36)"}
)
with urllib.request.urlopen(req) as res:
    html = res.read().decode('utf-8')
    match = re.search(r'botguardData.*?globalName":"([^"]+)"', html)
    if match:
        global_name = match.group(1)
        print("globalName:", global_name)
    else:
        print("No globalName")
