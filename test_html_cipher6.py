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
        match = re.search(r'ytInitialPlayerResponse\s*=\s*(\{.*?\});var', html)
        if match:
            data = json.loads(match.group(1))
            formats = data.get("streamingData", {}).get("formats", [])
            adaptive = data.get("streamingData", {}).get("adaptiveFormats", [])
            print("Formats:", len(formats), "Adaptive:", len(adaptive))
            if adaptive:
                print("KEYS:", adaptive[0].keys())
                if "signatureCipher" in adaptive[0]: print("CIPHER YES")
                if "url" in adaptive[0]: print("URL YES")
        else:
            print("Regex not found")
except Exception as e:
    print("Error:", e)
