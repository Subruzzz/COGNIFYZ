package com.ravenguard.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.ravenguard.R
import com.ravenguard.data.local.ContactEntity
import com.ravenguard.databinding.FragmentSettingsBinding
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val vm by viewModels<SettingsViewModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = ContactAdapter(onEdit = { showContactDialog(it) }, onDelete = { vm.delete(it) })
        binding.recyclerContacts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerContacts.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch { vm.contacts.collect { adapter.submit(it) } }

        binding.fabAddContact.setOnClickListener { showContactDialog() }

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val item = adapter.getAt(viewHolder.bindingAdapterPosition)
                vm.delete(item)
                Snackbar.make(binding.root, "Contact deleted", Snackbar.LENGTH_SHORT).show()
            }
        }).attachToRecyclerView(binding.recyclerContacts)
    }

    private fun showContactDialog(editing: ContactEntity? = null) {
        val v = layoutInflater.inflate(R.layout.dialog_contact, null)
        val name = v.findViewById<EditText>(R.id.edtName)
        val phone = v.findViewById<EditText>(R.id.edtPhone)
        val message = v.findViewById<EditText>(R.id.edtMessage)
        editing?.let {
            name.setText(it.name)
            phone.setText(it.phoneNumber)
            message.setText(it.message)
        }
        AlertDialog.Builder(requireContext())
            .setTitle(if (editing == null) "Add Contact" else "Edit Contact")
            .setView(v)
            .setPositiveButton("Save") { _, _ ->
                if (editing == null) vm.addContact(name.text.toString(), phone.text.toString(), message.text.toString())
                else vm.update(editing.copy(name = name.text.toString(), phoneNumber = phone.text.toString(), message = message.text.toString()))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
