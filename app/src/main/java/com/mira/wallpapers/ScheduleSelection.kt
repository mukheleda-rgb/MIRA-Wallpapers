package com.mira.wallpapers

/** Keeps repeat scheduling deterministic across retries and favorite-list changes. */
internal object ScheduleSelection {
    fun favoriteIndex(savedIndex: Int, count: Int): Int? =
        if (count > 0) Math.floorMod(savedIndex, count) else null

    fun nextIndex(index: Int?, count: Int): Int? =
        if (index != null && count > 0) (index + 1) % count else null

    fun candidateUrls(original: String, preview: String, fallback: String): List<String> =
        listOf(original, preview, fallback)
            .map(String::trim)
            .filter { it.startsWith("https://", ignoreCase = true) }
            .distinct()
}
