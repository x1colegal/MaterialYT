import urllib.request
import json

client_context = {
    "clientName": "ANDROID_VR",
    "clientVersion": "1.52.26",
    "hl": "en",
    "gl": "US",
}

body = {
    "context": {"client": client_context},
    "videoId": "kA0D-4Avi3g"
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
        print("ANDROID_VR status:", status)
        if status == "OK":
            formats = data.get("streamingData", {}).get("formats", [])
            adaptive = data.get("streamingData", {}).get("adaptiveFormats", [])
            print("Formats:", len(formats), "Adaptive:", len(adaptive))
except Exception as e:
    print("Error:", e)
