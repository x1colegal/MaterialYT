import urllib.request
import json
import uuid

video_id = "1EAg7X4u8R8"
cpn = uuid.uuid4().hex[:16]

client_context = {
    "clientName": "ANDROID_VR",
    "clientVersion": "1.52.0",
    "hl": "en",
    "gl": "US",
    "deviceMake": "Oculus",
    "deviceModel": "Quest 3",
    "osName": "Android",
    "osVersion": "12L",
    "platform": "VR"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id,
    "cpn": cpn,
    "contentCheckOk": True,
    "racyCheckOk": True
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "com.google.android.apps.youtube.vr.oculus/1.52.0 (Linux; U; Android 12L; Quest 3 Build/SQ3A.220605.009.A1)"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("VR status:", status)
        if status == "OK":
            formats = data.get("streamingData", {}).get("formats", [])
            print("Formats:", len(formats))
            if formats: print(list(formats[0].keys()))
except Exception as e:
    print("Error:", e)
