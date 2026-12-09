package com.x1colegal.materialyt

import android.content.Context
import android.os.SystemClock
import com.eclipsesource.v8.V8
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Runs the yt-dlp/ejs solver in an isolated native V8 runtime with 2-day & error-triggered updates. */
object EjsChallengeSolver {
    private const val LIB_URL = "https://github.com/yt-dlp/ejs/releases/latest/download/yt.solver.lib.min.js"
    private const val CORE_URL = "https://github.com/yt-dlp/ejs/releases/latest/download/yt.solver.core.min.js"
    private const val UPDATE_INTERVAL_MS = 2L * 24L * 60L * 60L * 1000L
    private const val ERROR_REFRESH_COOLDOWN_MS = 60_000L

    private lateinit var appContext: Context
    @Volatile private lateinit var libraryCode: String
    @Volatile private lateinit var solverCode: String
    @Volatile private var lastErrorRefreshAt = 0L
    private val refreshLock = Any()
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "MaterialYT-EJS").apply { isDaemon = true }
    }
    private var runtime: V8? = null
    private val preprocessedPlayers = object : LinkedHashMap<String, String>(4, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > 3
    }

    fun initialize(context: Context) {
        appContext = context.applicationContext
        val dir = ejsDir()
        val cachedLib = File(dir, "yt.solver.lib.min.js")
        val cachedCore = File(dir, "yt.solver.core.min.js")
        val loadedFromCache = cachedLib.isFile && cachedCore.isFile &&
            runCatching {
                val lib = cachedLib.readText()
                val core = cachedCore.readText()
                if (lib.isNotBlank() && core.isNotBlank()) {
                    libraryCode = lib
                    solverCode = core
                    true
                } else false
            }.getOrDefault(false)
        if (!loadedFromCache) {
            libraryCode = appContext.assets.open("yt.solver.lib.min.js").bufferedReader().use { it.readText() }
            solverCode = appContext.assets.open("yt.solver.core.min.js").bufferedReader().use { it.readText() }
        }
        val lastChecked = File(dir, "last_checked_ms").takeIf { it.isFile }?.runCatching { readText().trim().toLong() }?.getOrNull() ?: 0L
        if (System.currentTimeMillis() - lastChecked >= UPDATE_INTERVAL_MS) {
            Thread({
                runCatching { refreshFromGitHub(force = false) }
                    .onFailure { AppLog.failure("EJS periodic update", it) }
            }, "MaterialYT-EJS-Update").apply { isDaemon = true; start() }
        }
    }

    private fun ejsDir(): File = File(appContext.filesDir, "ejs").apply { mkdirs() }

    private fun refreshFromGitHub(force: Boolean): Boolean = synchronized(refreshLock) {
        if (!::appContext.isInitialized) return false
        val now = System.currentTimeMillis()
        if (force && now - lastErrorRefreshAt < ERROR_REFRESH_COOLDOWN_MS) return false
        val dir = ejsDir()
        val stampFile = File(dir, "last_checked_ms")
        if (!force) {
            val last = stampFile.takeIf { it.isFile }?.runCatching { readText().trim().toLong() }?.getOrNull() ?: 0L
            if (now - last < UPDATE_INTERVAL_MS) return false
        } else {
            lastErrorRefreshAt = now
        }
        val http = with(HttpBackend) {
            OkHttpClient.Builder().configurePostQuantumTls()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
        }
        fun fetch(url: String): String = http.newCall(Request.Builder().url(url).build()).execute().use { resp ->
            check(resp.isSuccessful) { "EJS download HTTP ${resp.code} for $url" }
            resp.body?.string()?.takeIf { it.isNotBlank() } ?: error("Empty EJS body for $url")
        }
        val newLib = fetch(LIB_URL)
        val newCore = fetch(CORE_URL)
        val changed = newLib != libraryCode || newCore != solverCode
        if (changed) {
            verifySolverScripts(newLib, newCore)
            File(dir, "yt.solver.lib.min.js").writeText(newLib)
            File(dir, "yt.solver.core.min.js").writeText(newCore)
            libraryCode = newLib
            solverCode = newCore
        }
        stampFile.writeText(now.toString())
        AppLog.event("EJS updated from GitHub changed=$changed force=$force libBytes=${newLib.length} coreBytes=${newCore.length}")
        return changed
    }

    private fun buildSolverScript(libJs: String, coreJs: String): String =
        "if(typeof globalThis==='undefined')var globalThis=this;\n" +
            "if(typeof structuredClone!=='function')var structuredClone=function(v,m){" +
            "if(v===null||typeof v!=='object')return v;" +
            "if(v instanceof RegExp)return new RegExp(v.source,v.flags);" +
            "if(v instanceof Date)return new Date(v.getTime());" +
            "m=m||new WeakMap();" +
            "if(m.has(v))return m.get(v);" +
            "if(Array.isArray(v)){var a=[];m.set(v,a);for(var i=0;i<v.length;i++)a[i]=structuredClone(v[i],m);return a;}" +
            "var o={};m.set(v,o);for(var k in v)if(Object.prototype.hasOwnProperty.call(v,k))o[k]=structuredClone(v[k],m);return o;" +
            "};\n" +
            "$libJs\n" +
            "var _ejsLib=(typeof lib!=='undefined'&&lib)?(lib.lib||lib.default||lib):{};\n" +
            "var meriyah=_ejsLib.meriyah,astring=_ejsLib.astring;\n" +
            "var require=function(id){if(_ejsLib&&id in _ejsLib)return _ejsLib[id];if(typeof lib!=='undefined'&&lib&&id in lib)return lib[id];throw Error('Unknown module: '+id);};\n" +
            "$coreJs\n" +
            "var _ejsJsc=(typeof jsc==='function')?jsc:(jsc&&typeof jsc.default==='function'?jsc.default:null);"

    private fun verifySolverScripts(libJs: String, coreJs: String) {
        val probe = V8.createV8Runtime()
        try {
            probe.executeVoidScript(buildSolverScript(libJs, coreJs))
            check(probe.executeBooleanScript("typeof _ejsJsc === 'function'")) {
                "Downloaded EJS missing jsc()"
            }
        } finally {
            runCatching { probe.release() }
        }
    }

    fun solveN(playerJavaScript: String, challenge: String): String =
        solve(playerJavaScript, "n", challenge)

    fun solveSignature(playerJavaScript: String, signature: String): String =
        solve(playerJavaScript, "sig", signature)

    private fun solve(playerJavaScript: String, type: String, challenge: String): String {
        val playerKey = MessageDigest.getInstance("SHA-256").digest(playerJavaScript.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return executor.submit<String> {
            fun runOnce(resetRuntime: Boolean): String {
                if (resetRuntime) {
                    runCatching { runtime?.release() }
                    runtime = null
                    preprocessedPlayers.clear()
                }
                val startedAt = SystemClock.elapsedRealtime()
                val cachedPlayer = preprocessedPlayers[playerKey]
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
                    .put("requests", JSONArray().put(JSONObject()
                        .put("type", type)
                        .put("challenges", JSONArray().put(challenge))))

                val v8 = runtime ?: V8.createV8Runtime().also {
                    it.executeVoidScript(buildSolverScript(libraryCode, solverCode))
                    runtime = it
                }
                val decoded = v8.executeStringScript("JSON.stringify(_ejsJsc($input));")
                    ?: error("EJS returned no result")
                val result = JSONObject(decoded)
                result.optString("preprocessed_player").takeIf(String::isNotBlank)?.let {
                    preprocessedPlayers[playerKey] = it
                }
                val response = result.getJSONArray("responses").getJSONObject(0)
                if (response.optString("type") != "result") {
                    error(response.optString("error", "EJS could not solve $type challenge"))
                }
                AppLog.event(
                    "EJS solved type=$type cachedPlayer=${cachedPlayer != null} elapsed=${SystemClock.elapsedRealtime() - startedAt}ms"
                )
                return response.getJSONObject("data").getString(challenge)
            }
            try {
                runOnce(resetRuntime = false)
            } catch (firstError: Throwable) {
                AppLog.failure("EJS solve error ($type), checking for solver update", firstError)
                val updated = runCatching { refreshFromGitHub(force = true) }
                    .onFailure { AppLog.failure("EJS error-triggered update", it) }
                    .getOrDefault(false)
                if (!updated) throw firstError
                runOnce(resetRuntime = true)
            }
        }.get()
    }
}
