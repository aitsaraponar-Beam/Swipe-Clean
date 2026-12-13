package app.swipeclean

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Screen { Home, Swipe, Review }

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("stats", Context.MODE_PRIVATE)

    var screen by mutableStateOf(Screen.Home)
        private set
    var loading by mutableStateOf(false)
        private set
    var all by mutableStateOf<List<MediaItem>>(emptyList())
        private set

    // ---- filters (Home) ----
    var selectedYear by mutableStateOf<Int?>(null)
        private set
    var monthStart by mutableStateOf(1)
        private set
    var monthEnd by mutableStateOf(12)
        private set
    /** Empty = every album. */
    var selectedAlbums by mutableStateOf<Set<Long>>(emptySet())
        private set

    // ---- swipe session ----
    var queue by mutableStateOf<List<MediaItem>>(emptyList())
        private set
    var index by mutableStateOf(0)
        private set
    val basket = mutableStateListOf<MediaItem>()
    private val history = ArrayDeque<Pair<MediaItem, Boolean>>()
    var canUndo by mutableStateOf(false)
        private set

    var savedBytes by mutableLongStateOf(prefs.getLong("savedBytes", 0L))
        private set
    var cleanedCount by mutableLongStateOf(prefs.getLong("cleanedCount", 0L))
        private set

    fun load() {
        if (loading) return
        loading = true
        viewModelScope.launch {
            val items = withContext(Dispatchers.IO) {
                MediaRepository.loadAll(getApplication<Application>().contentResolver)
            }
            all = items
            loading = false
        }
    }

    // ---- derived lists for Home ----
    val years: List<Pair<Int, Int>>
        get() = all.groupingBy { it.year }.eachCount().toList().sortedByDescending { it.first }

    private fun matchesDate(m: MediaItem): Boolean =
        (selectedYear == null || m.year == selectedYear) && m.month in monthStart..monthEnd

    val albums: List<Album>
        get() = all.filter(::matchesDate)
            .groupBy { it.bucketId }
            .map { (id, list) -> Album(id, list.first().bucketName, list.size) }
            .sortedByDescending { it.count }

    val filtered: List<MediaItem>
        get() = all.filter { matchesDate(it) && (selectedAlbums.isEmpty() || it.bucketId in selectedAlbums) }

    fun pickYear(year: Int?) {
        selectedYear = year
        selectedAlbums = emptySet()
    }

    /** First tap picks one month, a second tap on a later/earlier month makes a range. */
    fun tapMonth(m: Int) {
        when {
            monthStart == monthEnd && m > monthStart -> monthEnd = m
            monthStart == monthEnd && m < monthStart -> monthStart = m
            else -> { monthStart = m; monthEnd = m }
        }
    }

    fun wholeYear() { monthStart = 1; monthEnd = 12 }

    fun toggleAlbum(id: Long) {
        selectedAlbums = if (id in selectedAlbums) selectedAlbums - id else selectedAlbums + id
    }

    fun clearAlbums() { selectedAlbums = emptySet() }

    // ---- swipe session ----
    fun startSwiping() {
        val inBasket = basket.map { it.id }.toSet()
        queue = filtered.filter { it.id !in inBasket }
        index = 0
        history.clear()
        canUndo = false
        screen = Screen.Swipe
    }

    val current: MediaItem? get() = queue.getOrNull(index)

    fun swipe(delete: Boolean) {
        val item = current ?: return
        if (delete) basket += item
        history.addLast(item to delete)
        canUndo = true
        index++
        if (index >= queue.size) screen = if (basket.isEmpty()) Screen.Home else Screen.Review
    }

    fun undo() {
        val (item, wasDelete) = history.removeLastOrNull() ?: return
        if (wasDelete) basket.remove(item)
        index = (index - 1).coerceAtLeast(0)
        canUndo = history.isNotEmpty()
        screen = Screen.Swipe
    }

    fun removeFromBasket(item: MediaItem) { basket.remove(item) }

    fun openReview() { screen = Screen.Review }

    fun goHome() { screen = Screen.Home }

    fun backToSwipeOrHome() {
        screen = if (current != null) Screen.Swipe else Screen.Home
    }

    /** Called after the system dialog confirmed moving [trashed] to the trash. */
    fun onTrashed(trashed: List<MediaItem>) {
        val ids = trashed.map { it.id }.toSet()
        val bytes = trashed.sumOf { it.size }
        savedBytes += bytes
        cleanedCount += trashed.size
        prefs.edit().putLong("savedBytes", savedBytes).putLong("cleanedCount", cleanedCount).apply()
        basket.removeAll { it.id in ids }
        all = all.filter { it.id !in ids }
        queue = queue.filter { it.id !in ids }
        history.clear()
        canUndo = false
        index = index.coerceAtMost(queue.size)
        screen = Screen.Home
    }
}
