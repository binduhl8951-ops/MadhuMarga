package com.example.madhumarga.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madhumarga.data.model.Hive
import com.example.madhumarga.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

class HiveViewModel : ViewModel() {

    private val repository = FirestoreRepository()

    private val _hives = MutableLiveData<List<Hive>>(emptyList())
    val hives: LiveData<List<Hive>> = _hives

    private val _lowActivityHiveName = MutableLiveData<String?>(null)
    val lowActivityHiveName: LiveData<String?> = _lowActivityHiveName

    fun loadHives() {
        viewModelScope.launch {
            val list = repository.getHives()
            _hives.value = list
            checkForLowActivity(list)
        }
    }

    private suspend fun checkForLowActivity(hives: List<Hive>) {
        for (hive in hives) {
            val latest = repository.getLatestInspection(hive.id)
            if (latest?.activityLevel == "Low") {
                _lowActivityHiveName.value = hive.name
                return
            }
        }
        _lowActivityHiveName.value = null
    }
}
