package com.x1colegal.materialyt

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class SavedGoogleAccount(
    val id: String,
    val name: String,
    val handle: String,
    val email: String = "",
    val avatarUrl: String,
    val youtubeCookies: String,
    val musicCookies: String,
    val googleCookies: String,
)

object GoogleAccountStore {
    private const val PREFS = "materialyt_accounts"
    private const val KEY_ACCOUNTS = "accounts_json"
    private const val KEY_ACTIVE_ID = "active_account_id"

    private fun prefs() = MaterialYtApp.instance.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun accounts(): List<SavedGoogleAccount> {
        val raw = prefs().getString(KEY_ACCOUNTS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val id = obj.optString("id").takeIf(String::isNotBlank) ?: return@mapNotNull null
                SavedGoogleAccount(
                    id = id,
                    name = obj.optString("name", "Account"),
                    handle = obj.optString("handle", ""),
                    email = obj.optString("email", ""),
                    avatarUrl = obj.optString("avatarUrl", ""),
                    youtubeCookies = obj.optString("youtubeCookies", ""),
                    musicCookies = obj.optString("musicCookies", ""),
                    googleCookies = obj.optString("googleCookies", ""),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun activeAccountId(): String? = prefs().getString(KEY_ACTIVE_ID, null)?.takeIf(String::isNotBlank)

    fun activeAccount(): SavedGoogleAccount? {
        val id = activeAccountId() ?: return null
        return accounts().firstOrNull { it.id == id }
    }

    private fun persist(list: List<SavedGoogleAccount>, activeId: String?) {
        val arr = JSONArray()
        list.forEach { acc ->
            arr.put(
                JSONObject()
                    .put("id", acc.id)
                    .put("name", acc.name)
                    .put("handle", acc.handle)
                    .put("email", acc.email)
                    .put("avatarUrl", acc.avatarUrl)
                    .put("youtubeCookies", acc.youtubeCookies)
                    .put("musicCookies", acc.musicCookies)
                    .put("googleCookies", acc.googleCookies)
            )
        }
        prefs().edit()
            .putString(KEY_ACCOUNTS, arr.toString())
            .apply {
                if (activeId.isNullOrBlank()) remove(KEY_ACTIVE_ID) else putString(KEY_ACTIVE_ID, activeId)
            }
            .apply()
    }

    private fun captureCurrentCookies(): Triple<String, String, String> {
        val cm = CookieManager.getInstance()
        val yt = cm.getCookie("https://www.youtube.com").orEmpty()
        val music = cm.getCookie("https://music.youtube.com").orEmpty()
        val google = cm.getCookie("https://accounts.google.com").orEmpty()
        return Triple(yt, music, google)
    }

    /** Persist latest cookies for the currently active account if signed in. */
    fun syncActiveCookies() {
        val activeId = activeAccountId() ?: return
        if (!YouTubeRepository.signedIn()) return
        val (yt, music, google) = captureCurrentCookies()
        if (yt.isBlank()) return
        val list = accounts().toMutableList()
        val idx = list.indexOfFirst { it.id == activeId }
        if (idx >= 0) {
            list[idx] = list[idx].copy(youtubeCookies = yt, musicCookies = music, googleCookies = google)
            persist(list, activeId)
        }
    }

    fun prepareForNewSignIn(clearCookies: Boolean = true) {
        syncActiveCookies()
        if (clearCookies) {
            clearWebViewSession()
            prefs().edit().remove(KEY_ACTIVE_ID).apply()
            YouTubeRepository.resetAccountSession()
        }
    }

    fun saveSignedInAccount(
        name: String,
        handle: String,
        email: String = "",
        avatarUrl: String,
        updateActiveIfMatched: Boolean = true,
    ): SavedGoogleAccount {
        val (yt, music, google) = captureCurrentCookies()
        val cleanName = name.trim().ifBlank { email.trim().ifBlank { handle.trim().ifBlank { "Account" } } }
        val cleanHandle = handle.trim()
        val cleanEmail = email.trim()
        val list = accounts().toMutableList()
        val activeId = activeAccountId()
        val existingIdx = when {
            updateActiveIfMatched && !activeId.isNullOrBlank() -> list.indexOfFirst { it.id == activeId }
            cleanEmail.isNotBlank() -> list.indexOfFirst { it.email.equals(cleanEmail, ignoreCase = true) }
            cleanHandle.isNotBlank() -> list.indexOfFirst { it.handle.equals(cleanHandle, ignoreCase = true) }
            else -> -1
        }
        val saved = if (existingIdx >= 0) {
            list[existingIdx].copy(
                name = cleanName,
                handle = cleanHandle.ifBlank { list[existingIdx].handle },
                email = cleanEmail.ifBlank { list[existingIdx].email },
                avatarUrl = avatarUrl.ifBlank { list[existingIdx].avatarUrl },
                youtubeCookies = yt,
                musicCookies = music,
                googleCookies = google,
            ).also { list[existingIdx] = it }
        } else {
            SavedGoogleAccount(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                handle = cleanHandle,
                email = cleanEmail,
                avatarUrl = avatarUrl,
                youtubeCookies = yt,
                musicCookies = music,
                googleCookies = google,
            ).also { list.add(it) }
        }
        persist(list, saved.id)
        return saved
    }

    fun switchTo(accountId: String): Boolean {
        val target = accounts().firstOrNull { it.id == accountId } ?: return false
        syncActiveCookies()
        clearWebViewSession()
        val cm = CookieManager.getInstance()
        applyCookieString(cm, "https://www.youtube.com", target.youtubeCookies)
        applyCookieString(cm, "https://music.youtube.com", target.musicCookies)
        applyCookieString(cm, "https://accounts.google.com", target.googleCookies)
        cm.flush()
        prefs().edit().putString(KEY_ACTIVE_ID, target.id).apply()
        YouTubeRepository.resetAccountSession()
        return true
    }

    fun signOutCurrent() {
        syncActiveCookies()
        clearWebViewSession()
        prefs().edit().remove(KEY_ACTIVE_ID).apply()
        YouTubeRepository.resetAccountSession()
    }

    fun removeAccount(accountId: String) {
        val list = accounts().filterNot { it.id == accountId }
        val wasActive = activeAccountId() == accountId
        val nextActive = if (wasActive) null else activeAccountId()
        persist(list, nextActive)
        if (wasActive) {
            clearWebViewSession()
            YouTubeRepository.resetAccountSession()
        }
    }

    private fun clearWebViewSession() {
        runCatching {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
        }
        runCatching { WebStorage.getInstance().deleteAllData() }
    }

    private fun applyCookieString(cm: CookieManager, url: String, rawCookies: String) {
        if (rawCookies.isBlank()) return
        val domain = when {
            url.contains("youtube.com") -> ".youtube.com"
            url.contains("google.com") -> ".google.com"
            else -> null
        }
        rawCookies.split(';').forEach { pair ->
            val trimmed = pair.trim()
            if (trimmed.isNotBlank() && '=' in trimmed) {
                val cookieValue = if (domain != null) "$trimmed; Domain=$domain; Path=/; Secure" else "$trimmed; Path=/; Secure"
                cm.setCookie(url, cookieValue)
            }
        }
    }
}

