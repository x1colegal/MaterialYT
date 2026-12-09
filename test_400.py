import urllib.request
import json
import uuid

video_id = "1EAg7X4u8R8"

client_context = {
    "clientName": "IOS",
    "clientVersion": "19.28.1",
    "hl": "en",
    "gl": "US",
    "deviceMake": "Apple",
    "deviceModel": "iPhone14,3",
    "osName": "iOS",
    "osVersion": "18.7.2",
    "platform": "MOBILE"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id, "contentCheckOk": True, "racyCheckOk": True,
    "cpn": uuid.uuid4().hex[:16]
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "com.google.ios.youtube/19.28.1 (iPhone; U; CPU iOS 18_7_2 like Mac OS X)"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        print("Status:", data.get("playabilityStatus", {}).get("status"))
except urllib.error.HTTPError as e:
    print("HTTP Error:", e.code, e.read().decode('utf-8'))
except Exception as e:
    print("Error:", e)
