import urllib.request
import json

client_context = {
    "clientName": "IOS",
    "clientVersion": "19.28.1",
    "hl": "en",
    "gl": "US",
    "deviceMake": "Apple",
    "deviceModel": "iPhone16,2",
    "osName": "iOS",
    "osVersion": "18.7.2.22H124"
}

body = {
    "context": {"client": client_context},
    "videoId": "hFTEUmi3oz4"
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "com.google.ios.youtube/19.28.1 (iPhone; U; CPU iOS 18_7_2 like Mac OS X)"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("IOS status:", status)
except Exception as e:
    print("Error:", e)
