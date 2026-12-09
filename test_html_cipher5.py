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
            adaptive = data.get("streamingData", {}).get("adaptiveFormats", [])
            if adaptive:
                # print all keys of the first adaptive format
                print("KEYS:", adaptive[0].keys())
                if "signatureCipher" in adaptive[0]:
                    print("CIPHER FOUND:", adaptive[0]["signatureCipher"])
                if "url" in adaptive[0]:
                    print("URL FOUND:", adaptive[0]["url"])
except Exception as e:
    pass
