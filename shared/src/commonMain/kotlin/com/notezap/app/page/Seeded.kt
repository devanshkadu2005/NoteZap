package com.notezap.app.page

/**
 * Deterministic "randomness" seeded by a stable string (an element id, typically) so
 * the same page always lays out and wobbles identically — never wall-clock/position
 * seeded, per §8.3 "does not jump between renders".
 */
fun seededFloat(key: String): Float {
    var hash = 0
    for (c in key) {
        hash = (hash * 31 + c.code) and 0x7fffffff
    }
    // A cheap integer mix so nearby keys ("id:0", "id:1") don't produce nearby floats.
    val mixed = (hash xor (hash ushr 15)) * -0x61c88647
    return ((mixed and 0x7fffffff).toFloat() / 0x7fffffff.toFloat())
}

/** Same as [seededFloat] but in `[-1, 1)`, convenient for jitter/rotation. */
fun seededSigned(key: String): Float = seededFloat(key) * 2f - 1f
