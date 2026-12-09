import urllib.request
import json

client_context = {
    "clientName": "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
    "clientVersion": "2.0",
    "clientScreen": "EMBED",
    "hl": "en",
    "gl": "US"
}

body = {
    "context": {"client": client_context},
    "videoId": "hFTEUmi3oz4"
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("TVHTML5_EMBED status:", status)
except Exception as e:
    print("Error:", e)
