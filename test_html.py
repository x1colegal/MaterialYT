import urllib.request
import re
import json

origin = "https://www.youtube.com"
videoId = "DFzC6Wsb3ys"
req = urllib.request.Request(f"{origin}/watch?v={videoId}")
with urllib.request.urlopen(req) as res:
    data = res.read().decode('utf-8')

match = re.search(r'ytInitialPlayerResponse\s*=\s*(\{.+?\});', data)
if match:
    obj = json.loads(match.group(1))
    print("Has streamingData:", "streamingData" in obj)
    if "playabilityStatus" in obj:
        print("Status:", obj["playabilityStatus"].get("status"))
        print("Reason:", obj["playabilityStatus"].get("reason"))
