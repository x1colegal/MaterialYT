import urllib.request
import json
import uuid

video_id = "1EAg7X4u8R8"
cpn = uuid.uuid4().hex[:16]

client_context = {
    "clientName": "TVHTML5",
    "clientVersion": "7.20240424.00.00",
    "hl": "en",
    "gl": "US",
    "deviceMake": "LG",
    "deviceModel": "42LA660S-ZA",
    "osName": "WebOS",
    "osVersion": "4.0.0",
    "platform": "TV"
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
    headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0 (Web0S; Linux/SmartTV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.5735.243 Safari/537.36 WebAppManager"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("TVHTML5 status:", status)
except Exception as e:
    print("Error:", e)
