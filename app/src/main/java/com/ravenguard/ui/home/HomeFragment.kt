package com.ravenguard.ui.home

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.ravenguard.R
import com.ravenguard.databinding.FragmentHomeBinding
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val vm by viewModels<HomeViewModel>()
    private var testing = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnTestWearable.setOnClickListener {
            testing = !testing
            if (testing) vm.sendStartBuzzer() else vm.sendStopBuzzer()
            binding.btnTestWearable.text = if (testing) "Stop Testing" else "Test Wearable"
            it.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
            }.start()
        }
        binding.btnStopPanic.setOnClickListener { vm.stopPanic() }

        viewLifecycleOwner.lifecycleScope.launch {
            combine(vm.connectionState, vm.batteryLevel, vm.distance) { state, battery, distance ->
                Triple(state, battery, distance)
            }.collect {
                binding.txtConnection.text = "Connection Status: ${it.first}"
                binding.txtBattery.text = "Battery: ${it.second}%"
                binding.txtDistance.text = "Distance: ${"%.2f".format(it.third)} m"
                binding.connectionDot.setBackgroundResource(if (it.first == "Connected") R.drawable.status_dot_green else R.drawable.status_dot_red)
                binding.signalStrength.text = when {
                    it.third < 3 -> "Strong"
                    it.third < 7 -> "Medium"
                    else -> "Weak"
                }
                if (it.third > 10) triggerDistanceAlert()
                if (it.second < 20) binding.batteryWarning.isVisible = true
            }
        }
    }

    private fun triggerDistanceAlert() {
        val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        MediaPlayer.create(requireContext(), R.raw.alert_warning).start()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
