import urllib.request

req = urllib.request.Request(
    "https://m.youtube.com/watch?v=dQw4w9WgXcQ",
    headers={"User-Agent": "Mozilla/5.0 (Linux; Android 10; Mobile Safari/537.36)"}
)
with urllib.request.urlopen(req) as res:
    html = res.read().decode('utf-8')
    idx = html.find('"botguard"')
    if idx != -1:
        start = max(0, idx - 150)
        end = min(len(html), idx + 50)
        print("FOUND", html[start:end])
    else:
        print("NOT FOUND")
