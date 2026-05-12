package `in`.snapdreams.stagesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.snapdreams.stagesync.data.api.RetrofitClient
import `in`.snapdreams.stagesync.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ConcertsUiState(
    val concerts: List<Concert> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val totalCount: Int = 0,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val searchQuery: String = "",
    val sortKey: String = "concert_date",
    val sortDir: String = "DESC",
    val statusFilter: String = ""
)

class ConcertViewModel : ViewModel() {
    private val api = RetrofitClient.api

    private val _state = MutableStateFlow(ConcertsUiState())
    val state: StateFlow<ConcertsUiState> = _state.asStateFlow()

    private val _calendarConcerts = MutableStateFlow<List<Concert>>(emptyList())
    val calendarConcerts: StateFlow<List<Concert>> = _calendarConcerts.asStateFlow()

    private val _allOrganizers = MutableStateFlow<List<Organizer>>(emptyList())
    val allOrganizers: StateFlow<List<Organizer>> = _allOrganizers.asStateFlow()

    val upcomingConcerts: StateFlow<List<Concert>> = _state.map { s ->
        val today = LocalDate.now().toString()
        s.concerts.filter { it.concertDate >= today }.sortedBy { it.concertDate }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init { loadConcerts(); loadAllOrganizers() }

    fun loadConcerts(page: Int = 1) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val s = _state.value
                val resp = api.getConcerts(
                    page = page, perPage = 50,
                    sort = s.sortKey, dir = s.sortDir,
                    search = s.searchQuery, status = s.statusFilter
                )
                if (resp.isSuccessful) {
                    val body = resp.body()!!
                    _state.update { it.copy(
                        concerts = body.data, totalCount = body.pagination.total,
                        currentPage = body.pagination.page, totalPages = body.pagination.pages,
                        isLoading = false
                    )}
                } else {
                    _state.update { it.copy(isLoading = false, error = "Failed to load concerts") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun loadCalendar(year: Int, month: Int) {
        viewModelScope.launch {
            try {
                val r = api.getCalendar(year, month)
                if (r.isSuccessful) _calendarConcerts.value = r.body() ?: emptyList()
            } catch (_: Exception) {}
        }
    }

    fun loadAllOrganizers() {
        viewModelScope.launch {
            try {
                val r = api.getAllOrganizers()
                if (r.isSuccessful) _allOrganizers.value = r.body() ?: emptyList()
            } catch (_: Exception) {}
        }
    }

    fun setSearch(q: String) { _state.update { it.copy(searchQuery = q) }; loadConcerts() }

    fun setSort(key: String) {
        val dir = if (_state.value.sortKey == key)
            (if (_state.value.sortDir == "DESC") "ASC" else "DESC") else "DESC"
        _state.update { it.copy(sortKey = key, sortDir = dir) }
        loadConcerts()
    }

    fun setStatusFilter(s: String) { _state.update { it.copy(statusFilter = s) }; loadConcerts() }

    fun saveConcert(concert: Concert, editId: Int?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val resp = if (editId != null) api.updateConcert(editId, concert)
                           else api.createConcert(concert)
                if (resp.isSuccessful) { loadConcerts(); onSuccess() }
                else onError(resp.errorBody()?.string() ?: "Save failed")
            } catch (e: Exception) { onError(e.message ?: "Network error") }
        }
    }

    fun deleteConcert(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val r = api.deleteConcert(id)
                if (r.isSuccessful) { loadConcerts(); onDone() }
            } catch (_: Exception) {}
        }
    }

    fun bulkSave(concerts: List<Concert>, onResult: (Int, List<String>) -> Unit) {
        viewModelScope.launch {
            try {
                val r = api.bulkSave(BulkSaveRequest(concerts))
                if (r.isSuccessful && r.body() != null) {
                    loadConcerts()
                    onResult(r.body()!!.saved, r.body()!!.errors)
                }
            } catch (e: Exception) { onResult(0, listOf(e.message ?: "Error")) }
        }
    }

    fun replicate(sourceId: Int, dates: List<String>, resetPayment: Boolean = true, onResult: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                val r = api.replicate(ReplicateRequest(sourceId, dates, resetPayment = if (resetPayment) 1 else 0))
                if (r.isSuccessful) { loadConcerts(); onResult(r.body()?.count ?: 0) }
            } catch (_: Exception) {}
        }
    }

    fun refresh() = loadConcerts(_state.value.currentPage)
}
