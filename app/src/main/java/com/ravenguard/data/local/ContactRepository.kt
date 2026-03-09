package com.ravenguard.data.local

class ContactRepository(private val dao: ContactDao) {
    fun getAllContacts() = dao.getAllContacts()
    suspend fun insertContact(contact: ContactEntity) = dao.insertContact(contact)
    suspend fun updateContact(contact: ContactEntity) = dao.updateContact(contact)
    suspend fun deleteContact(contact: ContactEntity) = dao.deleteContact(contact)
}
