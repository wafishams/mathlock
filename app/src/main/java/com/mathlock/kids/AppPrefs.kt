package com.mathlock.kids

import android.content.Context
import android.content.SharedPreferences

object AppPrefs {

    private const val PREFS_NAME = "mathlock_prefs"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // ─── Child settings ───────────────────────────────────────────
    var childName: String
        get() = prefs.getString("child_name", "طفلي") ?: "طفلي"
        set(v) = prefs.edit().putString("child_name", v).apply()

    var childAge: Int
        get() = prefs.getInt("child_age", 8)
        set(v) = prefs.edit().putInt("child_age", v).apply()

    // ─── Lock behaviour ───────────────────────────────────────────
    var isEnabled: Boolean
        get() = prefs.getBoolean("is_enabled", true)
        set(v) = prefs.edit().putBoolean("is_enabled", v).apply()

    /** Minutes between periodic math checks while using phone */
    var timerIntervalMinutes: Int
        get() = prefs.getInt("timer_interval", 10)
        set(v) = prefs.edit().putInt("timer_interval", v).apply()

    /** How many correct answers unlock for one session */
    var questionsToUnlock: Int
        get() = prefs.getInt("questions_to_unlock", 1)
        set(v) = prefs.edit().putInt("questions_to_unlock", v).apply()

    // ─── Parent PIN ───────────────────────────────────────────────
    var parentPin: String
        get() = prefs.getString("parent_pin", "1234") ?: "1234"
        set(v) = prefs.edit().putString("parent_pin", v).apply()

    // ─── Stats ────────────────────────────────────────────────────
    var totalSolved: Int
        get() = prefs.getInt("total_solved", 0)
        set(v) = prefs.edit().putInt("total_solved", v).apply()

    var totalStreak: Int
        get() = prefs.getInt("total_streak", 0)
        set(v) = prefs.edit().putInt("total_streak", v).apply()

    var bestStreak: Int
        get() = prefs.getInt("best_streak", 0)
        set(v) = prefs.edit().putInt("best_streak", v).apply()

    var todaySolved: Int
        get() = prefs.getInt("today_solved_${todayKey()}", 0)
        set(v) = prefs.edit().putInt("today_solved_${todayKey()}", v).apply()

    private fun todayKey(): String {
        val cal = java.util.Calendar.getInstance()
        return "${cal.get(java.util.Calendar.YEAR)}_${cal.get(java.util.Calendar.DAY_OF_YEAR)}"
    }

    // ─── Temporary unlock map ─────────────────────────────────────
    /** Store temporary unlocks as "pkg:expiryMillis" comma-separated */
    fun setTempUnlock(pkg: String, durationMs: Long) {
        val expiry = System.currentTimeMillis() + durationMs
        val map = getTempUnlockMap().toMutableMap()
        map[pkg] = expiry
        val encoded = map.entries.joinToString(",") { "${it.key}:${it.value}" }
        prefs.edit().putString("temp_unlocks", encoded).apply()
    }

    fun isTempUnlocked(pkg: String): Boolean {
        val expiry = getTempUnlockMap()[pkg] ?: return false
        return System.currentTimeMillis() < expiry
    }

    private fun getTempUnlockMap(): Map<String, Long> {
        val raw = prefs.getString("temp_unlocks", "") ?: return emptyMap()
        if (raw.isEmpty()) return emptyMap()
        return raw.split(",").mapNotNull {
            val parts = it.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toLongOrNull() ?: 0L) else null
        }.toMap()
    }

    // ─── Whitelist (apps that never get locked) ───────────────────
    val defaultWhitelist = setOf(
        "com.mathlock.kids",
        "com.android.launcher",
        "com.google.android.launcher",
        "com.miui.home",
        "com.samsung.android.launcher",
        "com.huawei.android.launcher",
        "com.oneplus.launcher",
        "com.android.settings",
        "com.android.phone",
        "com.android.incallui"
    )

    fun isWhitelisted(pkg: String): Boolean =
        defaultWhitelist.any { pkg.contains(it) || it.contains(pkg) }

    // ─── Last unlock timer ────────────────────────────────────────
    var lastUnlockTime: Long
        get() = prefs.getLong("last_unlock_time", 0L)
        set(v) = prefs.edit().putLong("last_unlock_time", v).apply()

    fun isIntervalExpired(): Boolean {
        if (lastUnlockTime == 0L) return false
        val elapsed = System.currentTimeMillis() - lastUnlockTime
        return elapsed > (timerIntervalMinutes * 60 * 1000L)
    }
}

    var isSetupDone: Boolean
        get() = prefs.getBoolean("setup_done", false)
        set(v) = prefs.edit().putBoolean("setup_done", v).apply()
