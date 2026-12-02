package com.mira.wallpapers

import androidx.lifecycle.ViewModel
import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class DiscoverUiState(
    val items: List<WallpaperItem> = emptyList(),
    val loading: Boolean = false,
    val failures: Map<String, String> = emptyMap(),
    val searched: Boolean = false,
    val loadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val page: Int = 0
)

internal class DiscoverViewModel : ViewModel() {
    private val _state = MutableStateFlow(DiscoverUiState())
    val state = _state.asStateFlow()
    val listState = LazyListState()

    private val cache = object : LinkedHashMap<String, DiscoverUiState>(16, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, DiscoverUiState>?): Boolean =
            size > 24
    }

    private var job: Job? = null
    private var moreJob: Job? = null
    private var activeKey: String? = null

    fun load(query: String, source: String, force: Boolean = false) {
        val term = query.trim().ifBlank { "nature" }
        val key = source + "|" + term.lowercase()
        if (!force && key == activeKey) return
        activeKey = key
        job?.cancel()
        moreJob?.cancel()
        moreJob = null

        val cached = if (force) null else cache[key]
        if (cached != null) {
            _state.value = cached
            return
        }

        _state.value = DiscoverUiState(loading = true)
        job = viewModelScope.launch {
            delay(350)
            try {
                val outcome = WallpaperRepository.searchDetailed(term, source)
                val result = DiscoverUiState(
                    items = outcome.items,
                    loading = false,
                    failures = outcome.failures,
                    searched = true,
                    hasMore = outcome.hasMore,
                    page = 0
                )
                if (outcome.failures.isEmpty() && outcome.items.isNotEmpty()) cache[key] = result
                _state.value = result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _state.value = DiscoverUiState(
                    loading = false,
                    failures = mapOf("الاتصال" to (error.message ?: "تعذر تحميل الصور")),
                    searched = true
                )
            }
        }
    }

    fun loadMore(query: String, source: String) {
        val current = _state.value
        if (current.loading || current.loadingMore || !current.hasMore) return
        val term = query.trim().ifBlank { "nature" }
        val key = source + "|" + term.lowercase()
        if (key != activeKey) return
        val nextPage = current.page + 1
        _state.value = current.copy(loadingMore = true)
        moreJob?.cancel()
        moreJob = viewModelScope.launch {
            try {
                val outcome = WallpaperRepository.searchDetailed(term, source, nextPage)
                if (activeKey != key) return@launch
                val latest = _state.value
                val merged = (latest.items + outcome.items)
                    .distinctBy { it.source + ":" + it.id }
                val result = DiscoverUiState(
                    items = merged,
                    loading = false,
                    failures = outcome.failures,
                    searched = true,
                    loadingMore = false,
                    hasMore = outcome.hasMore,
                    page = nextPage
                )
                _state.value = result
                if (outcome.failures.isEmpty() && merged.isNotEmpty()) cache[key] = result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (activeKey == key) _state.value = _state.value.copy(
                    loadingMore = false,
                    failures = _state.value.failures + ("تحميل المزيد" to (error.message ?: "تعذر تحميل المزيد"))
                )
            }
        }
    }
}
