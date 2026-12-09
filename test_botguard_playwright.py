import urllib.request
import re

req = urllib.request.Request("https://www.youtube.com/watch?v=hFTEUmi3oz4", headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0 Safari/537.36"})
html = urllib.request.urlopen(req).read().decode('utf-8')

bg_match = re.search(r'"bgConfig"', html)
if bg_match:
    print("Found bgConfig")
else:
    print("No bgConfig")
