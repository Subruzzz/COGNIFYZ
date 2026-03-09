package com.ravenguard.ui.settings

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ravenguard.data.local.ContactEntity
import com.ravenguard.databinding.ItemContactBinding

class ContactAdapter(
    private val onEdit: (ContactEntity) -> Unit,
    private val onDelete: (ContactEntity) -> Unit
) : RecyclerView.Adapter<ContactAdapter.Holder>() {
    private val items = mutableListOf<ContactEntity>()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(data: List<ContactEntity>) { items.apply { clear(); addAll(data) }; notifyDataSetChanged() }
    fun getAt(pos: Int) = items[pos]

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(private val b: ItemContactBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: ContactEntity) {
            b.txtName.text = item.name
            b.txtPhone.text = item.phoneNumber
            b.txtMessage.text = item.message
            b.btnEdit.setOnClickListener { onEdit(item) }
            b.btnDelete.setOnClickListener { onDelete(item) }
        }
    }
}
