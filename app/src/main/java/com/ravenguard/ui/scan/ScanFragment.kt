package com.ravenguard.ui.scan

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.ravenguard.databinding.FragmentScanBinding
import com.ravenguard.service.BleForegroundService

class ScanFragment : Fragment() {
    private var _binding: FragmentScanBinding? = null
    private val binding get() = _binding!!
    private val vm by viewModels<ScanViewModel>()

    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        vm.startScan()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = ScanAdapter {
            vm.saveMac(it.device.address)
            requireContext().startForegroundService(Intent(requireContext(), BleForegroundService::class.java).putExtra(BleForegroundService.EXTRA_MAC, it.device.address))
        }
        binding.recyclerDevices.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch { vm.devices.collect { adapter.submit(it) } }
        binding.btnScan.setOnClickListener { requestBleAndScan() }
    }

    private fun requestBleAndScan() {
        val perms = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        if (Build.VERSION.SDK_INT >= 33) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        requestPermission.launch(perms.toTypedArray())
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
