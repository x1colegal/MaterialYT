import re
with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    content = f.read()

# Remove fallback block 1
content = re.sub(
    r'        if \(finalStatus != "OK"\) \{\s*val npStreams = runCatching \{ newPipeStreams\(videoId\) \}\.onFailure \{ AppLog\.failure\("newpipe fallback video=\$videoId", it\) \}\.getOrNull\(\)\s*if \(!npStreams\.isNullOrEmpty\(\)\) \{\s*AppLog\.event\("player fallback to newPipeStreams video=\$videoId streams=\$\{npStreams\.size\}"\)\s*return npStreams\s*\}\s*\}',
    '',
    content
)

# Remove fallback block 2
content = re.sub(
    r'        if \(data == null\) \{\s*val npStreams = runCatching \{ newPipeStreams\(videoId\) \}\.onFailure \{ AppLog\.failure\("newpipe fallback video=\$videoId", it\) \}\.getOrNull\(\)\s*if \(!npStreams\.isNullOrEmpty\(\)\) \{\s*AppLog\.event\("player fallback to newPipeStreams \(missing streamingData\) video=\$videoId streams=\$\{npStreams\.size\}"\)\s*return npStreams\s*\}\s*error\("No streams available"\)\s*\}',
    '        if (data == null) error("No streams available")',
    content
)

# Remove fallback block 3
content = re.sub(
    r'        if \(streams\.isEmpty\(\)\) \{\s*val npStreams = runCatching \{ newPipeStreams\(videoId\) \}\.onFailure \{ AppLog\.failure\("newpipe fallback video=\$videoId", it\) \}\.getOrNull\(\)\s*if \(!npStreams\.isNullOrEmpty\(\)\) \{\s*AppLog\.event\("player fallback to newPipeStreams \(empty streams\) video=\$videoId streams=\$\{npStreams\.size\}"\)\s*return npStreams\s*\}\s*error\("YouTube returned only protected stream URLs"\)\s*\}',
    '        if (streams.isEmpty()) error("YouTube returned only protected stream URLs")',
    content
)

# Remove fallback block 4 (the one I just added)
content = re.sub(
    r'        if \(streams\.isEmpty\(\)\) \{\s*AppLog\.event\("player fallback to newPipeStreams video=\$videoId"\)\s*return newPipeStreams\(videoId\)\s*\}',
    '',
    content
)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'w') as f:
    f.write(content)
