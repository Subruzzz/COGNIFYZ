package com.ravenguard.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ravenguard.RavenGuardApp
import com.ravenguard.data.local.ContactEntity
import com.ravenguard.data.local.ContactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ContactRepository((application as RavenGuardApp).db.contactDao())
    val contacts = repo.getAllContacts().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addContact(name: String, phone: String, message: String) {
        if (contacts.value.size >= 5) return
        viewModelScope.launch { repo.insertContact(ContactEntity(name = name, phoneNumber = phone, message = message)) }
    }

    fun update(contact: ContactEntity) = viewModelScope.launch { repo.updateContact(contact) }
    fun delete(contact: ContactEntity) = viewModelScope.launch { repo.deleteContact(contact) }
}
