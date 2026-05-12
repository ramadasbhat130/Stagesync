package `in`.snapdreams.stagesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.snapdreams.stagesync.data.api.RetrofitClient
import `in`.snapdreams.stagesync.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OrganizerViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _organizers = MutableStateFlow<List<Organizer>>(emptyList())
    val organizers: StateFlow<List<Organizer>> = _organizers.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { load() }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val r = api.getOrganizers(perPage = 100)
                if (r.isSuccessful) _organizers.value = r.body()?.data ?: emptyList()
            } catch (_: Exception) {}
            _isLoading.value = false
        }
    }

    fun save(org: Organizer, editId: Int?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val r = if (editId != null) api.updateOrganizer(editId, org) else api.createOrganizer(org)
                if (r.isSuccessful) { load(); onSuccess() }
                else onError("Save failed")
            } catch (e: Exception) { onError(e.message ?: "Error") }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            try { val r = api.deleteOrganizer(id); if (r.isSuccessful) load() } catch (_: Exception) {}
        }
    }
}
