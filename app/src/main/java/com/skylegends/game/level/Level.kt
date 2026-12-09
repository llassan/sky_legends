package com.skylegends.game.level

import com.skylegends.game.bosses.BossCatalog
import com.skylegends.game.bosses.BossSpec
import kotlin.random.Random

/** Enemy formations a wave can spawn in. */
enum class Formation { LINE, VEE, STREAM, LEFT_SWOOP, RIGHT_SWOOP }

/** One authored step of a level timeline. Levels are pure data — see [LevelLibrary]. */
sealed class Step {
    /** Pause the timeline for [seconds] before the next step. */
    data class Delay(val seconds: Float) : Step()
    /** Spawn [count] of [specId] in [formation]. Instantaneous. */
    data class Spawn(val specId: String, val count: Int, val formation: Formation) : Step()
    /** Block until every non-boss enemy is destroyed or off-screen. */
    object WaitClear : Step()
    /** Spawn [spec] and block until it dies — completes the level. */
    data class Boss(val spec: BossSpec) : Step()
}

data class Level(
    val index: Int,
    val name: String,
    val steps: List<Step>
)

/**
 * The campaign: 100 sectors, each a run of enemy waves ending in a boss. Sectors are
 * *generated* from a difficulty curve rather than hand-authored one by one — enemy types
 * unlock progressively, spawn density and pacing tighten, and each sector culminates in its
 * own [BossSpec] (see [BossCatalog]). Adding a 9th sector is a one-line change to [sectorNames].
 */
object LevelLibrary {

    private val sectorNames = listOf(
        "ORBITAL APPROACH", "CLOUD CITY SIEGE", "MONSOON FRONT", "IRON COASTLINE",
        "VOLCANIC RIDGE", "FROZEN ABYSS", "STRATOSPHERE BREACH", "THE LAST SKY",
        "SHATTERED MOON", "NEBULA GRAVEYARD", "SOLAR FURNACE", "THE RING WORLD",
        "EVENT HORIZON", "QUANTUM RIFT", "THE HIVE CORE", "GALACTIC THRONE",
        // Act II — the expanse beyond the throne. New enemy types (lancer, phantom, bomber)
        // join the roster here; difficulty keeps climbing but on a gentler slope (see below).
        "ABYSSAL GATE", "CRYSTAL VEIL", "STORM CITADEL", "ASHEN WASTES",
        "PHANTOM REACH", "THE SINGULARITY", "CORONA BLAZE", "THE FINAL DAWN",
        // Sectors 25-100: the deep campaign. Backdrops, themes and boss hulls cycle every
        // 24 sectors with a per-cycle colour shift (see Background.configure).
        "CRIMSON EXPANSE", "SILENT REACH", "BROKEN ARMADA", "SHADOW DRIFT", "IRON WASTES",
        "GOLDEN CRUCIBLE", "FROZEN BASTION", "BURNING GATEWAY", "HOLLOW CITADEL", "ASTRAL SPIRE",
        "SHATTERED HALO", "ENDLESS VORTEX", "SCARLET NEBULA", "OBSIDIAN ABYSS", "RADIANT CROWN",
        "SUNKEN FRONTIER", "SAVAGE CORRIDOR", "ELDRITCH EXPANSE", "CRIMSON ABYSS", "SILENT CROWN",
        "BROKEN FRONTIER", "SHADOW CORRIDOR", "IRON EXPANSE", "GOLDEN REACH", "FROZEN ARMADA",
        "BURNING DRIFT", "HOLLOW WASTES", "ASTRAL CRUCIBLE", "SHATTERED BASTION",
        "ENDLESS GATEWAY", "FORGOTTEN CITADEL", "SCARLET SPIRE", "OBSIDIAN HALO", "RADIANT VORTEX",
        "SUNKEN MAELSTROM", "SAVAGE NEBULA", "ELDRITCH ABYSS", "CRIMSON HALO", "SILENT VORTEX",
        "BROKEN MAELSTROM", "SHADOW NEBULA", "IRON ABYSS", "GOLDEN CROWN", "FROZEN FRONTIER",
        "BURNING CORRIDOR", "HOLLOW EXPANSE", "ASTRAL REACH", "SHATTERED ARMADA", "ENDLESS DRIFT",
        "FORGOTTEN WASTES", "SCARLET CRUCIBLE", "OBSIDIAN BASTION", "RADIANT GATEWAY",
        "SUNKEN CITADEL", "SAVAGE SPIRE", "ELDRITCH HALO", "CRIMSON BASTION", "SILENT GATEWAY",
        "BROKEN CITADEL", "SHADOW SPIRE", "IRON HALO", "GOLDEN VORTEX", "FROZEN MAELSTROM",
        "BURNING NEBULA", "HOLLOW ABYSS", "ASTRAL CROWN", "ENDLESS CORRIDOR", "FORGOTTEN EXPANSE",
        "SCARLET REACH", "OBSIDIAN ARMADA", "RADIANT DRIFT", "SUNKEN WASTES", "SAVAGE CRUCIBLE",
        "ELDRITCH BASTION", "CRIMSON ARMADA", "THE LAST LEGEND"
    )

    /** First 0-based sector of Act II. Sectors before it keep their original tuning exactly. */
    const val ACT_TWO_START = 16
    /** Sectors per art cycle (painted backdrops / themes / boss looks repeat after this). */
    const val ART_CYCLE = 24

    /** Enemy hull multiplier: 1x through sector 24, then +2.5% per sector (2.9x at 100). This is
     * what keeps the deep campaign climbing once spawn counts have hit their caps. */
    fun enemyHpMultiplier(tier: Int): Float = 1f + (tier - (ART_CYCLE - 1)).coerceAtLeast(0) * 0.025f

    val levels: List<Level> = sectorNames.indices.map { tier -> buildSector(tier) }

    fun level(index: Int): Level = levels[(index - 1).coerceIn(0, levels.size - 1)]

    private fun buildSector(tier: Int): Level {
        val rnd = Random(4200 + tier)

        // Enemy roster unlocks progressively across the campaign.
        val roster = buildList {
            add("scout"); add("dart")
            if (tier >= 1) { add("weaver"); add("kamikaze") }
            if (tier >= 2) add("gunship")
            if (tier >= 3) add("turret")
            if (tier >= ACT_TWO_START) { add("lancer"); add("phantom") }
            if (tier >= ACT_TWO_START + 2) add("bomber")
        }

        // Act I ramps fast; Act II flattens the raw counts (more bodies stops being fun past
        // ~20 per formation) and gets harder through tougher enemy types instead.
        val actTwo = (tier - (ACT_TWO_START - 1)).coerceIn(0, ART_CYCLE - ACT_TWO_START + 1)
        val waveCount = minOf(3 + (tier / 2), 10)                 // 3 waves early → 10 cap
        val density = 1f + minOf(tier, ACT_TWO_START - 1) * 0.22f + actTwo * 0.06f
        val pace = (1.5f - tier * 0.09f).coerceAtLeast(0.55f)     // delay multiplier, shrinks

        val steps = mutableListOf<Step>(Step.Delay(1.2f * pace))
        repeat(waveCount) { wave ->
            steps += buildWave(roster, tier, wave, density, rnd)
            steps += Step.WaitClear
            steps += Step.Delay((0.8f + wave * 0.15f) * pace)
        }
        steps += Step.Boss(BossCatalog.forSector(tier))

        return Level(index = tier + 1, name = sectorNames[tier], steps = steps)
    }

    private fun buildWave(roster: List<String>, tier: Int, wave: Int, density: Float, rnd: Random): List<Step> {
        val out = mutableListOf<Step>()
        val early = roster.take(2)                                // scout/dart, always present
        val late = roster.drop(2)                                 // unlocked as tier increases
        fun n(base: Int) = (base * density).toInt().coerceAtLeast(base)

        when (wave % 3) {
            0 -> {
                out += Step.Spawn(early[0], n(5), Formation.LINE)
                if (late.isNotEmpty()) out += Step.Spawn(late.random(rnd), n(2), Formation.VEE)
            }
            1 -> {
                out += Step.Spawn(early[1], n(4), Formation.RIGHT_SWOOP)
                out += Step.Spawn(early[0], n(4), Formation.LEFT_SWOOP)
                if (tier >= 1) out += Step.Spawn("kamikaze", n(3), Formation.STREAM)
            }
            else -> {
                out += Step.Spawn(early[0], n(6), Formation.VEE)
                if (late.isNotEmpty()) out += Step.Spawn(late[wave % late.size], n(2), Formation.LINE)
                if (tier >= 3) out += Step.Spawn("turret", 1, Formation.LINE)
            }
        }
        // Act II: every wave also brings one of the new elite types.
        if (tier >= ACT_TWO_START) {
            val elite = when (wave % 3) {
                0 -> "lancer"
                1 -> "phantom"
                else -> if (tier >= ACT_TWO_START + 2) "bomber" else "lancer"
            }
            val formation = when (elite) {
                "phantom" -> Formation.STREAM
                "bomber" -> Formation.LINE
                else -> if (wave % 2 == 0) Formation.LEFT_SWOOP else Formation.RIGHT_SWOOP
            }
            val count = when (elite) {
                "bomber" -> minOf(1 + (tier - ACT_TWO_START) / 3, 3)
                else -> minOf(2 + (tier - ACT_TWO_START) / 2, 6)
            }
            out += Step.Spawn(elite, count, formation)
        }
        return out
    }
}
