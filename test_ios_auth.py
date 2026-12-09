import urllib.request
import json
import uuid
import time

video_id = "1EAg7X4u8R8"

client_context = {
    "clientName": "IOS",
    "clientVersion": "20.05.1",
    "hl": "en",
    "gl": "US",
    "deviceMake": "Apple",
    "deviceModel": "iPhone16,2",
    "osName": "iOS",
    "osVersion": "18.7.2.22H124",
    "platform": "MOBILE"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id,
    "cpn": uuid.uuid4().hex[:16],
    "contentCheckOk": True,
    "racyCheckOk": True
}

# Fake SAPISIDHASH
t = int(time.time())
sapisid = "1234567890abcdef"
sapisidhash = f"{t}_abcdef1234567890"

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={
        "Content-Type": "application/json", 
        "User-Agent": "com.google.ios.youtube/20.05.1 (iPhone; U; CPU iOS 18_7_2 like Mac OS X)",
        "Authorization": f"SAPISIDHASH {sapisidhash}",
        "Cookie": f"SAPISID={sapisid}; __Secure-3PAPISID={sapisid};"
    }
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        print("Status:", data.get("playabilityStatus", {}).get("status"))
except urllib.error.HTTPError as e:
    print("HTTP Error:", e.code, e.read().decode('utf-8'))
except Exception as e:
    print("Error:", e)
