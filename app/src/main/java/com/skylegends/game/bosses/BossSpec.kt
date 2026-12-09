package com.skylegends.game.bosses

import android.graphics.Color

/** Each boss's signature attack — [Boss] dispatches on this instead of every boss sharing one
 * formula. Ordered roughly simplest → most complex, matching the campaign's difficulty curve;
 * [FINAL_MIX] (the last boss) layers two other patterns into one volley. */
enum class BossAttackPattern { AIMED_FAN, TWIN_CANNON, BULLET_RAIN, SWEEP_ARC, SPIRAL_BURST, PINCER_AIMED, MINEFIELD, FINAL_MIX }

/** The hull silhouette a boss is drawn as. [Boss] builds a completely different procedural
 * shape (and shape-specific surface detail) per value, so no two bosses read as the same
 * craft — a capital-ship WEDGE, a flying-SAUCER, a stingray MANTA, a horned CRESCENT, a
 * three-pronged TRIDENT, a legged SPIDER star, a hollow RING station, a spherical ORB
 * battlestation, a faceted CRYSTAL, a lumpy organic HIVE, a spiked SOLAR corona, and a
 * gaping MAW. */
enum class BossHullShape { WEDGE, SAUCER, MANTA, CRESCENT, TRIDENT, SPIDER, RING, ORB, CRYSTAL, HIVE, SOLAR, MAW }

/**
 * Data-driven boss definition. [Boss] interprets these — attack *patterns* stay in code
 * (they're the interesting part), but identity, toughness and aggression are pure data so
 * each campaign sector gets a distinct, escalating encounter without new classes.
 */
data class BossSpec(
    val id: String,
    val displayName: String,
    val maxHp: Float,
    /** Multiplies attack cadence and bullet counts — higher = more aggressive. */
    val aggression: Float,
    /** Phase-1 core/weak-point colour; later phases still ramp amber → red as today. */
    val coreColor: Int,
    val pattern: BossAttackPattern,
    /** Scales the whole hull (and hitbox) — later bosses read as physically larger/more
     * imposing, not just tougher on a health bar. */
    val hullScale: Float,
    /** Which hand-built sprite composite (Boss.BOSS_LOOKS) this boss wears. */
    val lookIndex: Int = 0,
    /** Hue rotation (degrees) applied to the sprite hull — each repeat of the 24 boss designs
     * in sectors 25-100 wears a different colour scheme. */
    val hueShift: Float = 0f,
    /** Which procedural silhouette [Boss] draws this boss as. */
    val hullShape: BossHullShape,
    /** The boss's own base plating colour (it still shifts toward rage-red as HP drops),
     * so each hull reads with a distinct palette instead of every boss being reddish. */
    val hullColor: Int
)

object BossCatalog {
    private val names = listOf(
        "SENTINEL MK-I", "IRON WARDEN", "STORMBRINGER", "VOID REAPER",
        "CRIMSON JUDGE", "APEX PREDATOR", "OBLIVION WARD", "DREADNOUGHT PRIME",
        "MOON BREAKER", "GRAVE TITAN", "SOLAR TYRANT", "RING SOVEREIGN",
        "HORIZON DEVOURER", "QUANTUM SPECTER", "HIVE OVERMIND", "GALACTIC EMPEROR",
        "GATE KEEPER", "PRISM QUEEN", "THUNDER LORD", "ASH COLOSSUS",
        "WRAITH ARMADA", "SINGULARITY ENGINE", "CORONA KING", "DAWN ETERNAL",
        "NOVA WARDEN", "IRON TYRANT", "FROST COLOSSUS", "DREAD SERAPH", "SOLAR LEVIATHAN",
        "BLOOD OVERLORD", "OMEN HARBINGER", "VOID MARAUDER", "DUSK REAVER", "STORM SOVEREIGN",
        "HELL PHANTOM", "DOOM BEHEMOTH", "APEX EXECUTOR", "STAR SENTINEL", "PYRE DESPOT",
        "ASH ARBITER", "RIFT TITAN", "GRIM WRAITH", "CHAOS WARDEN", "NOVA TYRANT", "IRON COLOSSUS",
        "FROST SERAPH", "DREAD LEVIATHAN", "SOLAR OVERLORD", "BLOOD HARBINGER", "OMEN MARAUDER",
        "VOID REAVER", "DUSK SOVEREIGN", "STORM PHANTOM", "HELL BEHEMOTH", "DOOM EXECUTOR",
        "APEX DEVASTATOR", "ECLIPSE SENTINEL", "STAR DESPOT", "PYRE ARBITER", "ASH TITAN",
        "RIFT WRAITH", "GRIM WARDEN", "CHAOS TYRANT", "NOVA COLOSSUS", "IRON SERAPH",
        "FROST LEVIATHAN", "DREAD OVERLORD", "SOLAR HARBINGER", "BLOOD MARAUDER", "OMEN REAVER",
        "VOID SOVEREIGN", "DUSK PHANTOM", "STORM BEHEMOTH", "HELL EXECUTOR", "DOOM DEVASTATOR",
        "APEX SENTINEL", "ECLIPSE DESPOT", "STAR ARBITER", "PYRE TITAN", "ASH WRAITH",
        "RIFT WARDEN", "GRIM TYRANT", "CHAOS COLOSSUS", "NOVA SERAPH", "IRON LEVIATHAN",
        "FROST OVERLORD", "DREAD HARBINGER", "SOLAR MARAUDER", "BLOOD REAVER", "OMEN SOVEREIGN",
        "VOID PHANTOM", "DUSK BEHEMOTH", "STORM EXECUTOR", "HELL DEVASTATOR", "DOOM SENTINEL",
        "APEX DESPOT", "ECLIPSE ARBITER", "STAR TITAN", "PYRE WRAITH", "THE ETERNAL ONE"
    )
    private val coreColors = listOf(
        Color.rgb(120, 200, 255), Color.rgb(120, 255, 190), Color.rgb(200, 160, 255),
        Color.rgb(255, 190, 90), Color.rgb(255, 120, 160), Color.rgb(150, 255, 120),
        Color.rgb(255, 140, 220), Color.rgb(255, 90, 90),
        Color.rgb(200, 210, 220), Color.rgb(160, 120, 255), Color.rgb(255, 210, 70),
        Color.rgb(255, 230, 140), Color.rgb(120, 90, 255), Color.rgb(90, 255, 240),
        Color.rgb(160, 255, 90), Color.rgb(255, 180, 60),
        Color.rgb(80, 255, 220), Color.rgb(255, 150, 230), Color.rgb(190, 140, 255), Color.rgb(255, 140, 70),
        Color.rgb(200, 255, 230), Color.rgb(255, 80, 255), Color.rgb(255, 245, 180), Color.rgb(120, 220, 255)
    )
    private val patterns = listOf(
        BossAttackPattern.AIMED_FAN, BossAttackPattern.TWIN_CANNON, BossAttackPattern.BULLET_RAIN,
        BossAttackPattern.SWEEP_ARC, BossAttackPattern.SPIRAL_BURST, BossAttackPattern.PINCER_AIMED,
        BossAttackPattern.MINEFIELD, BossAttackPattern.FINAL_MIX
    )
    private val hullScales = listOf(
        0.88f, 0.95f, 1.0f, 1.04f, 1.08f, 1.1f, 1.14f, 1.2f,
        1.22f, 1.25f, 1.28f, 1.31f, 1.34f, 1.38f, 1.42f, 1.48f,
        // Act II plateaus in size (the screen is only so wide) — it escalates in firepower instead.
        1.4f, 1.42f, 1.44f, 1.46f, 1.46f, 1.48f, 1.5f, 1.52f
    )

    // One distinct silhouette per sector. Where a shape repeats (16 sectors, 12 shapes) the
    // reappearances are far apart and wear a very different colour, so no two encounters read
    // as the same craft.
    private val hullShapes = listOf(
        BossHullShape.WEDGE, BossHullShape.SAUCER, BossHullShape.MANTA, BossHullShape.CRESCENT,
        BossHullShape.TRIDENT, BossHullShape.SPIDER, BossHullShape.MAW, BossHullShape.ORB,
        BossHullShape.CRYSTAL, BossHullShape.HIVE, BossHullShape.SOLAR, BossHullShape.RING,
        BossHullShape.MAW, BossHullShape.CRYSTAL, BossHullShape.HIVE, BossHullShape.ORB,
        BossHullShape.RING, BossHullShape.CRYSTAL, BossHullShape.MANTA, BossHullShape.WEDGE,
        BossHullShape.SPIDER, BossHullShape.ORB, BossHullShape.SOLAR, BossHullShape.TRIDENT
    )
    private val hullColors = listOf(
        Color.rgb(70, 90, 120), Color.rgb(95, 100, 110), Color.rgb(60, 80, 120), Color.rgb(80, 70, 105),
        Color.rgb(130, 60, 70), Color.rgb(80, 95, 65), Color.rgb(120, 120, 110), Color.rgb(70, 75, 85),
        Color.rgb(120, 140, 160), Color.rgb(90, 70, 110), Color.rgb(150, 80, 40), Color.rgb(160, 130, 60),
        Color.rgb(35, 35, 45), Color.rgb(90, 80, 160), Color.rgb(70, 120, 70), Color.rgb(180, 140, 50),
        Color.rgb(40, 100, 100), Color.rgb(170, 110, 150), Color.rgb(90, 60, 150), Color.rgb(90, 80, 75),
        Color.rgb(110, 140, 130), Color.rgb(120, 40, 120), Color.rgb(200, 170, 90), Color.rgb(80, 120, 190)
    )

    /** [tier] is the 0-based sector index. Hp, aggression, hull size, and pattern complexity
     * all escalate across the campaign, so later bosses are tougher in more than one way. The
     * eight attack patterns cycle for sectors beyond the eighth (the finale's [FINAL_MIX] lands
     * on the true last sector), while names, colours and hull sizes stay unique per sector. */
    private const val LOOKS = 24   // must match Boss.BOSS_LOOKS.size

    fun forSector(tier: Int): BossSpec {
        val t = tier.coerceIn(0, names.size - 1)
        return BossSpec(
            id = "boss_$t",
            displayName = names[t],
            // Act I (t <= 15) is unchanged; Act II keeps climbing on a gentler slope so the
            // late bosses stay beatable with maxed upgrades instead of turning into HP sponges.
            // Sectors 25+ add HP slowly and cap aggression, so bullet density stays dodgeable.
            maxHp = 1600f + minOf(t, 15) * 480f + (minOf(t, 23) - 15).coerceAtLeast(0) * 360f + maxOf(0, t - 23) * 150f,
            aggression = (0.75f + minOf(t, 15) * 0.11f + (minOf(t, 23) - 15).coerceAtLeast(0) * 0.06f +
                maxOf(0, t - 23) * 0.01f).coerceAtMost(3.2f),
            coreColor = coreColors[t % coreColors.size],
            // Beyond sector 24 the 24 boss designs repeat, so every pass re-pairs design and
            // attack pattern (look shifts by 5, pattern by 2 per pass → each design meets a
            // different pattern than last time) and re-tints the hull. The finale always mixes.
            pattern = if (t == names.size - 1) BossAttackPattern.FINAL_MIX
                else patterns[(t % LOOKS + (t / LOOKS) * 2) % patterns.size],
            lookIndex = (t % LOOKS + (t / LOOKS) * 5) % LOOKS,
            hueShift = if (t == names.size - 1) 160f else (t / LOOKS) * 100f,   // the finale gets its own scheme
            hullScale = if (t < hullScales.size) hullScales[t] else 1.4f + (t % 8) * 0.015f,
            hullShape = hullShapes[t % hullShapes.size],
            hullColor = hullColors[t % hullColors.size]
        )
    }
}
