import urllib.request
import re
import json
import traceback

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
            adaptive = data.get("streamingData", {}).get("adaptiveFormats", [])
            print("len", len(adaptive))
            for f in adaptive[:3]:
                if "signatureCipher" in f:
                    print("HAS CIPHER")
                elif "url" in f:
                    print("HAS URL")
                else:
                    print("NEITHER")
except Exception as e:
    traceback.print_exc()
