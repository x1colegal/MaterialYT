import urllib.request
import re
import json
import traceback

video_id = "1EAg7X4u8R8"

try:
    req = urllib.request.Request("https://www.youtube.com/embed/DFzC6Wsb3ys", headers={"User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req) as res:
        html = res.read().decode('utf-8')
        base_js_path = re.search(r'(/s/player/[^"]+base\.js)', html)
        if base_js_path:
            base_js_url = "https://www.youtube.com" + base_js_path.group(1)
            req2 = urllib.request.Request(base_js_url, headers={"User-Agent": "Mozilla/5.0"})
            with urllib.request.urlopen(req2) as res2:
                js = res2.read().decode('utf-8')
                sts_match = re.search(r'signatureTimestamp:(\d+)', js)
                if sts_match:
                    sts = int(sts_match.group(1))
                    print("STS:", sts)
                    
                    client_context = {
                        "clientName": "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
                        "clientVersion": "2.0",
                        "clientScreen": "EMBED",
                        "platform": "TV",
                        "hl": "en",
                        "gl": "US",
                        "utcOffsetMinutes": 0
                    }

                    body = {
                        "context": {
                            "client": client_context,
                            "thirdParty": {
                                "embedUrl": "https://www.youtube.com/watch?v=" + video_id
                            }
                        },
                        "playbackContext": {
                            "contentPlaybackContext": {
                                "signatureTimestamp": sts,
                                "referer": "https://www.youtube.com/watch?v=" + video_id
                            }
                        },
                        "videoId": video_id,
                        "contentCheckOk": True,
                        "racyCheckOk": True
                    }

                    req3 = urllib.request.Request(
                        "https://www.youtube.com/youtubei/v1/player",
                        data=json.dumps(body).encode('utf-8'),
                        headers={"Content-Type": "application/json"}
                    )
                    with urllib.request.urlopen(req3) as res3:
                        data = json.loads(res3.read().decode('utf-8'))
                        status = data.get("playabilityStatus", {}).get("status")
                        print("TVHTML5_EMBED status:", status)
                        if status == "OK":
                            formats = data.get("streamingData", {}).get("formats", [])
                            print("Formats:", len(formats))
                            if formats: print(list(formats[0].keys()))
                else:
                    print("STS NOT FOUND")
        else:
            print("BASE JS NOT FOUND")
except Exception as e:
    traceback.print_exc()
