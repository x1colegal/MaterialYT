import urllib.request
import json

body = {
    "url": "https://www.youtube.com/watch?v=hFTEUmi3oz4",
    "vCodec": "h264",
    "vQuality": "1080",
    "aFormat": "best",
    "filenamePattern": "classic"
}

req = urllib.request.Request(
    "https://api.cobalt.tools/api/json",
    data=json.dumps(body).encode('utf-8'),
    headers={
        "Content-Type": "application/json",
        "Accept": "application/json"
    }
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        print(data.get("status"), data.get("url")[:50] if "url" in data else "")
except Exception as e:
    print("Error:", e)
