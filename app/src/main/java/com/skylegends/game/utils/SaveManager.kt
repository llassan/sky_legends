package com.skylegends.game.utils

import android.content.Context

/**
 * Persistent save via SharedPreferences. Holds meta-progression: spendable coins, best
 * score/level, which aircraft are unlocked & selected, per-upgrade levels, and audio
 * prefs. Versioned keys so the schema can migrate later.
 */
class SaveManager(context: Context) {
    private val prefs = context.getSharedPreferences("sky_legends_save", Context.MODE_PRIVATE)

    var bestScore: Int
        get() = prefs.getInt(KEY_BEST, 0)
        set(v) { prefs.edit().putInt(KEY_BEST, v).apply() }

    /** Spendable currency (also the lifetime bank — spent in hangar/upgrades). */
    var coins: Int
        get() = prefs.getInt(KEY_COINS, 0)
        set(v) { prefs.edit().putInt(KEY_COINS, v.coerceAtLeast(0)).apply() }

    /** 0-based index of the next campaign sector to play (0..sectorCount-1). */
    var campaignProgress: Int
        get() = prefs.getInt(KEY_CAMPAIGN, 0)
        set(v) { prefs.edit().putInt(KEY_CAMPAIGN, v).apply() }

    fun addCoins(n: Int) { coins += n }
    /** Spend [n] coins if affordable; returns true on success. */
    fun spend(n: Int): Boolean {
        if (coins < n) return false
        coins -= n
        return true
    }

    // --- Aircraft ---
    var selectedAircraft: String
        get() = prefs.getString(KEY_SELECTED, "vanguard") ?: "vanguard"
        set(v) { prefs.edit().putString(KEY_SELECTED, v).apply() }

    private fun unlockedSet(): MutableSet<String> {
        val csv = prefs.getString(KEY_UNLOCKED, "vanguard") ?: "vanguard"
        return csv.split(",").filter { it.isNotBlank() }.toMutableSet()
    }

    fun isUnlocked(id: String): Boolean = id == "vanguard" || unlockedSet().contains(id)

    fun unlock(id: String) {
        val s = unlockedSet(); s.add(id)
        prefs.edit().putString(KEY_UNLOCKED, s.joinToString(",")).apply()
    }

    // --- Upgrades ---
    /** [ship] = aircraft id for a per-ship upgrade, null for a pilot-wide perk. */
    fun upgradeLevel(id: String, ship: String?): Int {
        migrateUpgradesToPerShip()
        return prefs.getInt(upgradeKey(id, ship), 0)
    }
    fun setUpgradeLevel(id: String, ship: String?, level: Int) {
        prefs.edit().putInt(upgradeKey(id, ship), level).apply()
    }
    private fun upgradeKey(id: String, ship: String?) =
        if (ship == null) KEY_UP_PREFIX + id else "$KEY_UP_SHIP_PREFIX${ship}_$id"

    /** 1.2.1: ship boosts became per-aircraft. Levels bought before then (global) carry over to
     * every ship the player already owned, so nobody loses progress. Runs once. */
    private fun migrateUpgradesToPerShip() {
        if (prefs.getBoolean(KEY_UP_MIGRATED, false)) return
        val e = prefs.edit()
        for (stat in PER_SHIP_STATS) {
            val old = prefs.getInt(KEY_UP_PREFIX + stat, 0)
            if (old > 0) for (ship in unlockedSet() + "vanguard") e.putInt("$KEY_UP_SHIP_PREFIX${ship}_$stat", old)
        }
        e.putBoolean(KEY_UP_MIGRATED, true).apply()
    }

    // --- Audio prefs ---
    var musicOn: Boolean
        get() = prefs.getBoolean(KEY_MUSIC, true)
        set(v) { prefs.edit().putBoolean(KEY_MUSIC, v).apply() }
    var sfxOn: Boolean
        get() = prefs.getBoolean(KEY_SFX, true)
        set(v) { prefs.edit().putBoolean(KEY_SFX, v).apply() }

    companion object {
        private const val KEY_BEST = "best_score_v1"
        private const val KEY_COINS = "coins_v1"
        private const val KEY_CAMPAIGN = "campaign_progress_v1"
        private const val KEY_SELECTED = "aircraft_selected_v1"
        private const val KEY_UNLOCKED = "aircraft_unlocked_v1"
        private const val KEY_UP_PREFIX = "upgrade_v1_"          // pilot perks (and legacy global levels)
        private const val KEY_UP_SHIP_PREFIX = "upgrade_v2_"     // upgrade_v2_<ship>_<stat>
        private const val KEY_UP_MIGRATED = "upgrade_per_ship_migrated_v1"
        private val PER_SHIP_STATS = listOf("damage", "firerate", "armor", "shield")
        private const val KEY_MUSIC = "music_on_v1"
        private const val KEY_SFX = "sfx_on_v1"
    }
}
