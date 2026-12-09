import urllib.request
import json
import uuid

video_id = "hFTEUmi3oz4"
cpn = uuid.uuid4().hex[:16]
sts = 20050

client_context = {
    "clientName": "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
    "clientVersion": "2.0",
    "clientScreen": "EMBED",
    "platform": "TV",
    "hl": "en",
    "gl": "US",
    "utcOffsetMinutes": 0
}

body = {
    "context": {
        "client": client_context,
        "thirdParty": {
            "embedUrl": "https://www.youtube.com/watch?v=" + video_id
        }
    },
    "playbackContext": {
        "contentPlaybackContext": {
            "signatureTimestamp": sts,
            "referer": "https://www.youtube.com/watch?v=" + video_id
        }
    },
    "videoId": video_id,
    "cpn": cpn,
    "contentCheckOk": True,
    "racyCheckOk": True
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
        if status == "OK":
            formats = data.get("streamingData", {}).get("formats", [])
            adaptive = data.get("streamingData", {}).get("adaptiveFormats", [])
            print("Formats:", len(formats), "Adaptive:", len(adaptive))
            if adaptive:
                print(list(adaptive[0].keys()))
except Exception as e:
    print("Error:", e)
