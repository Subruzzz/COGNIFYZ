package com.ravenguard.ui.scan

import android.annotation.SuppressLint
import android.bluetooth.le.ScanResult
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ravenguard.databinding.ItemBleDeviceBinding

class ScanAdapter(private val onClick: (ScanResult) -> Unit) : RecyclerView.Adapter<ScanAdapter.Holder>() {
    private val items = mutableListOf<ScanResult>()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(list: List<ScanResult>) {
        items.clear(); items.addAll(list); notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemBleDeviceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(private val b: ItemBleDeviceBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: ScanResult) {
            b.deviceName.text = item.device.name ?: "Unknown"
            b.deviceMac.text = item.device.address
            b.deviceRssi.text = "RSSI: ${item.rssi}"
            b.root.setOnClickListener { onClick(item) }
        }
    }
}
