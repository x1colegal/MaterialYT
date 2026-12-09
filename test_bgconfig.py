import urllib.request
import re

req = urllib.request.Request(
    "https://m.youtube.com/",
    headers={"User-Agent": "Mozilla/5.0 (Linux; Android 10; Mobile Safari/537.36)"}
)

try:
    with urllib.request.urlopen(req) as res:
        html = res.read().decode('utf-8')
        if "BOTGUARD_EXPERIMENT_CONFIG" in html:
            print("BOTGUARD_EXPERIMENT_CONFIG YES")
        if "bg_program" in html:
            print("bg_program YES")
        if "program" in html:
            print("program YES")
except Exception as e:
    print("Error:", e)
