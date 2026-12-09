import urllib.request

req = urllib.request.Request(
    "https://m.youtube.com/",
    headers={"User-Agent": "Mozilla/5.0 (Linux; Android 10; Mobile Safari/537.36)"}
)
with urllib.request.urlopen(req) as res:
    html = res.read().decode('utf-8')
    idx = html.find('"botguardData"')
    if idx != -1:
        start = max(0, idx - 150)
        end = min(len(html), idx + 50)
        print(html[start:end])
