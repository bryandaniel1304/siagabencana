package app.siagabencana.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.siagabencana.data.Contact
import app.siagabencana.data.SafetyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SafetyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SafetyRepository(application)

    val kitChecked: StateFlow<Set<String>> = repository.kitChecked
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val contacts: StateFlow<List<Contact>> = repository.contacts
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun toggleKit(id: String) {
        viewModelScope.launch { repository.toggleKit(id) }
    }

    fun resetKit() {
        viewModelScope.launch { repository.resetKit() }
    }

    fun addContact(name: String, phone: String) {
        viewModelScope.launch { repository.addContact(name, phone) }
    }

    fun deleteContact(id: String) {
        viewModelScope.launch { repository.deleteContact(id) }
    }
}
