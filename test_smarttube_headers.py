import urllib.request
import re

req = urllib.request.Request("https://api.github.com/repos/yuliskov/SmartTube/git/trees/master?recursive=1", headers={"User-Agent": "Mozilla/5.0"})
try:
    with urllib.request.urlopen(req) as res:
        data = res.read().decode('utf-8')
        for line in data.split('\n'):
            if "player" in line.lower() and "request" in line.lower():
                print(line)
except Exception as e:
    pass
