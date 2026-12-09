import urllib.request
import json
import uuid

video_id = "hFTEUmi3oz4"
cpn = uuid.uuid4().hex[:16]

client_context = {
    "clientName": "MWEB",
    "clientVersion": "2.20231207.00.00",
    "hl": "en",
    "gl": "US",
    "deviceMake": "Samsung",
    "deviceModel": "SM-G975F",
    "osName": "Android",
    "osVersion": "10",
    "platform": "MOBILE"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id,
    "cpn": cpn
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0 (Linux; Android 10; SM-G975F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/80.0.3987.162 Mobile Safari/537.36"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("MWEB status:", status)
except Exception as e:
    print("Error:", e)
