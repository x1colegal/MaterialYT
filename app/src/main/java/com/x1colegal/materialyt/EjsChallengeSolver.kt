package com.x1colegal.materialyt

import android.content.Context
import android.os.SystemClock
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executors

/** Solves YouTube `n` and `sig` challenges natively using Rust `ytdlp-ejs` (SWC + quickjs-oxide). */
object EjsChallengeSolver {
    private lateinit var appContext: Context
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "MaterialYT-EJS").apply { isDaemon = true }
    }
    private val preprocessedPlayers = object : LinkedHashMap<String, String>(4, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > 4
    }

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    private fun ejsDir(): File = File(appContext.filesDir, "ejs").apply { mkdirs() }
    private fun preprocessedDir(): File = File(ejsDir(), "preprocessed").apply { mkdirs() }

    private fun loadCachedPreprocessed(playerKey: String): String? {
        preprocessedPlayers[playerKey]?.let { return it }
        if (!::appContext.isInitialized) return null
        val file = File(preprocessedDir(), "$playerKey.js")
        if (!file.isFile) return null
        return runCatching { file.readText().takeIf { it.isNotBlank() } }.getOrNull()?.also {
            preprocessedPlayers[playerKey] = it
        }
    }

    private fun saveCachedPreprocessed(playerKey: String, preprocessed: String) {
        preprocessedPlayers[playerKey] = preprocessed
        if (!::appContext.isInitialized) return
        runCatching {
            val dir = preprocessedDir()
            File(dir, "$playerKey.js").writeText(preprocessed)
            val all = dir.listFiles()
                ?.filter { it.isFile && it.name.endsWith(".js") }
                ?.sortedByDescending { it.lastModified() }
                .orEmpty()
            all.drop(4).forEach { runCatching { it.delete() } }
        }
    }

    private fun clearPreprocessedCache() {
        preprocessedPlayers.clear()
        if (::appContext.isInitialized) {
            runCatching { preprocessedDir().listFiles()?.forEach { it.delete() } }
        }
    }

    fun solveN(playerJavaScript: String, challenge: String): String =
        solve(playerJavaScript, "n", challenge)

    fun solveSignature(playerJavaScript: String, signature: String): String =
        solve(playerJavaScript, "sig", signature)

    private fun solve(playerJavaScript: String, type: String, challenge: String): String {
        val playerKey = MessageDigest.getInstance("SHA-256")
            .digest(playerJavaScript.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return executor.submit<String> {
            fun runOnce(ignoreCache: Boolean): String {
                if (ignoreCache) clearPreprocessedCache()
                val startedAt = SystemClock.elapsedRealtime()
                val cachedPlayer = if (ignoreCache) null else loadCachedPreprocessed(playerKey)
                val input = JSONObject()
                    .put("type", if (cachedPlayer == null) "player" else "preprocessed")
                    .apply {
                        if (cachedPlayer == null) {
                            put("player", playerJavaScript)
                            put("output_preprocessed", true)
                        } else {
                            put("preprocessed_player", cachedPlayer)
                        }
                    }
                    .put(
                        "requests",
                        JSONArray().put(
                            JSONObject()
                                .put("type", type)
                                .put("challenges", JSONArray().put(challenge)),
                        ),
                    )

                val decoded = NativeEjsSolver.solve(input.toString())
                val result = JSONObject(decoded)
                if (result.optString("type") == "error") {
                    error(result.optString("error", "Native EJS failed to solve $type challenge"))
                }
                result.optString("preprocessed_player").takeIf(String::isNotBlank)?.let {
                    saveCachedPreprocessed(playerKey, it)
                }
                val response = result.getJSONArray("responses").getJSONObject(0)
                if (response.optString("type") != "result") {
                    error(response.optString("error", "Native EJS could not solve $type challenge"))
                }
                AppLog.event(
                    "Native EJS (SWC+QuickJS) solved type=$type cachedPlayer=${cachedPlayer != null} " +
                        "elapsed=${SystemClock.elapsedRealtime() - startedAt}ms",
                )
                return response.getJSONObject("data").getString(challenge)
            }
            try {
                runOnce(ignoreCache = false)
            } catch (firstError: Throwable) {
                AppLog.failure("Native EJS solve error ($type), retrying without cache", firstError)
                runOnce(ignoreCache = true)
            }
        }.get()
    }
}
