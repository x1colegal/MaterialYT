import urllib.request
import json
import uuid

videoId = "DFzC6Wsb3ys"
cpn = uuid.uuid4().hex[:16]
key = "AIzaSyAO_FJ2SlqU8Q4STEHLGCilw_Y9_11qcW8"

body = {
    "context": {
        "client": {
            "clientName": "IOS",
            "clientVersion": "19.33.2",
            "deviceMake": "Apple",
            "deviceModel": "iPhone16,2",
            "osName": "iOS",
            "osVersion": "18.0.0",
            "hl": "en",
            "gl": "US"
        }
    },
    "videoId": videoId,
    "cpn": cpn,
    "contentCheckOk": True,
    "racyCheckOk": True
}

req = urllib.request.Request(f"https://www.youtube.com/youtubei/v1/player?prettyPrint=false&key={key}", data=json.dumps(body).encode('utf-8'), headers={"Content-Type": "application/json", "User-Agent": "com.google.ios.youtube/19.33.2 (iPhone16,2; U; CPU iOS 18_0_0 like Mac OS X; en_US)", "X-YouTube-Client-Name": "5", "X-YouTube-Client-Version": "19.33.2"})
try:
    with urllib.request.urlopen(req) as res:
        data = res.read().decode('utf-8')
        code = res.getcode()
except urllib.error.HTTPError as e:
    data = e.read().decode('utf-8')
    code = e.code

print("HTTP", code)
obj = json.loads(data)
if "playabilityStatus" in obj:
    print("Status:", obj["playabilityStatus"].get("status"))
    print("Reason:", obj["playabilityStatus"].get("reason"))
print("Has streamingData:", "streamingData" in obj)
