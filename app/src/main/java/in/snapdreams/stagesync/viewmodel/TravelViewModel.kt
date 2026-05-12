package `in`.snapdreams.stagesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.snapdreams.stagesync.data.api.RetrofitClient
import `in`.snapdreams.stagesync.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TravelViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _travels = MutableStateFlow<List<TravelPlan>>(emptyList())
    val travels: StateFlow<List<TravelPlan>> = _travels.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { load() }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val r = api.getTravels(perPage = 100)
                if (r.isSuccessful) _travels.value = r.body()?.data ?: emptyList()
            } catch (_: Exception) {}
            _isLoading.value = false
        }
    }

    fun save(travel: TravelPlan, editId: Int?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val r = if (editId != null) api.updateTravel(editId, travel) else api.createTravel(travel)
                if (r.isSuccessful) { load(); onSuccess() }
                else onError("Save failed")
            } catch (e: Exception) { onError(e.message ?: "Error") }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            try { val r = api.deleteTravel(id); if (r.isSuccessful) load() } catch (_: Exception) {}
        }
    }
}
