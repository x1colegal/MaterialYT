import urllib.request
import re
import json

req = urllib.request.Request(
    "https://www.youtube.com/watch?v=hFTEUmi3oz4",
    headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36"}
)

try:
    with urllib.request.urlopen(req) as res:
        html = res.read().decode('utf-8')
        match = re.search(r'ytInitialPlayerResponse\s*=\s*(\{.+?\});', html)
        if match:
            data = json.loads(match.group(1))
            status = data.get("playabilityStatus", {}).get("status")
            print("WEB_HTML status:", status)
            if status == "OK":
                print("StreamingData:", "yes" if "streamingData" in data else "no")
                formats = data.get("streamingData", {}).get("formats", [])
                print("Formats:", len(formats))
        else:
            print("Not found")
except Exception as e:
    print("Error:", e)
