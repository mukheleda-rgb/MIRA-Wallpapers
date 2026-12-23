package com.mira.wallpapers

import org.junit.Assert.*
import org.junit.Test

class ScheduleSelectionTest {
    @Test fun indexWrapsAfterFavoritesChange() {
        assertEquals(1, ScheduleSelection.favoriteIndex(7, 3))
        assertEquals(2, ScheduleSelection.favoriteIndex(-1, 3))
        assertEquals(0, ScheduleSelection.nextIndex(2, 3))
    }

    @Test fun emptyListDoesNotAdvance() {
        assertNull(ScheduleSelection.favoriteIndex(7, 0))
        assertNull(ScheduleSelection.nextIndex(null, 0))
    }

    @Test fun originalPreviewAndFallbackAreOrderedAndDeduplicated() {
        assertEquals(
            listOf("https://example.org/original", "https://example.org/preview"),
            ScheduleSelection.candidateUrls(
                "https://example.org/original", " https://example.org/preview ",
                "https://example.org/original"
            )
        )
        assertEquals(
            listOf("https://example.org/fallback"),
            ScheduleSelection.candidateUrls("", "http://example.org/image", "https://example.org/fallback")
        )
    }
}
