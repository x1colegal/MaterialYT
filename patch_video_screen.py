import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

replacement = """
            if (extracted.isNotEmpty()) {
                audioStreams = extracted.filter { it.audio }.map { PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio) }
                selectedAudio = selectAudioStream(audioStreams, audioCodec)
                availableStreams = extracted.filter { !it.audio && it.height > 0 }.map { PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, it.videoOnly) }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                val details = YouTubeRepository.videoDetails(videoId)
                if (details != null) {
                    val duration = details.durationSeconds
                    if (duration > 0 && duration < 80) isShortVideo = true
                }
                selectVideoStream(availableStreams, codec, quality)?.let { stream ->
                    selectedStream = stream
                    loaded = true
                    error = null
                }
            }
            if (!loaded) error = "No playable streams found"
        }.onFailure { e ->
            AppLog.failure("player repository streams video=$videoId", e)
            error = e.message ?: "Failed to load video streams"
        }
    }
"""

content = re.sub(
    r'            if \(extracted\.isNotEmpty\(\)\) \{.*?\n        \}\n    \}',
    replacement.strip() + "\n    }",
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
