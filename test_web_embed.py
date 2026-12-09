import urllib.request
import json
import uuid

video_id = "3LNSO04_f9Y"

client_context = {
    "clientName": "WEB_EMBED",
    "clientVersion": "1.20241001.00.00",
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
    headers={
        "Content-Type": "application/json", 
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36",
        "Referer": "https://www.youtube.com/embed/" + video_id
    }
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("WEB_EMBED status:", status)
        if status == "OK":
            print("StreamingData:", "yes" if "streamingData" in data else "no")
            formats = data.get("streamingData", {}).get("formats", [])
            print("Formats:", len(formats))
except Exception as e:
    print("Error:", e)
