import urllib.request
import json
import uuid

video_id = "hFTEUmi3oz4"

client_context = {
    "clientName": "WEB",
    "clientVersion": "2.20231214.00.00",
    "hl": "en",
    "gl": "US",
}

body = {
    "context": {"client": client_context},
    "videoId": video_id
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("WEB status:", status)
        if status == "OK":
            formats = data.get("streamingData", {}).get("formats", [])
            print("Formats:", len(formats))
            if formats:
                print(list(formats[0].keys()))
except Exception as e:
    print("Error:", e)
