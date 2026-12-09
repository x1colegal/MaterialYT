import urllib.request
import json
import uuid
import re

origin = "https://www.youtube.com"
req = urllib.request.Request(origin)
with urllib.request.urlopen(req) as res:
    bdata = res.read().decode('utf-8')
key = re.search(r'"INNERTUBE_API_KEY":"([^"]+)"', bdata).group(1)

videoId = "DFzC6Wsb3ys"
cpn = uuid.uuid4().hex[:16]

body = {
    "context": {
        "client": {
            "clientName": "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
            "clientVersion": "2.0",
            "deviceMake": "LG",
            "deviceModel": "42LA660S-ZA",
            "osName": "Tizen",
            "osVersion": "2.4.0",
            "hl": "en",
            "gl": "US",
            "clientScreen": "WATCH"
        }
    },
    "videoId": videoId,
    "cpn": cpn,
    "contentCheckOk": True,
    "racyCheckOk": True
}

req = urllib.request.Request(f"https://www.youtube.com/youtubei/v1/player?prettyPrint=false&key={key}", data=json.dumps(body).encode('utf-8'), headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0 (SMART-TV; Linux; Tizen 2.4.0) AppleWebkit/538.1 (KHTML, like Gecko) SamsungBrowser/1.1 TV Safari/538.1"})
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
