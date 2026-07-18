package com.example.broadcastmediaapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.example.broadcastmediaapp.R
import com.example.broadcastmediaapp.broadcast.BatteryActivity
import com.example.broadcastmediaapp.broadcast.MessageInputActivity
import com.example.broadcastmediaapp.databinding.FragmentBroadcastBinding

class BroadcastFragment : Fragment() {

    private var _binding: FragmentBroadcastBinding? = null

    private val binding: FragmentBroadcastBinding
        get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentBroadcastBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupBroadcastSpinner()
        setupProceedButton()
    }

    private fun setupBroadcastSpinner() {

        val spinnerAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.broadcast_types,
            android.R.layout.simple_spinner_item
        )

        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.broadcastSpinner.adapter = spinnerAdapter
    }

    private fun setupProceedButton() {

        binding.proceedButton.setOnClickListener {

            when (binding.broadcastSpinner.selectedItemPosition) {

                // Custom broadcast receiver
                0 -> {
                    val customIntent = Intent(
                        requireContext(),
                        MessageInputActivity::class.java
                    )

                    startActivity(customIntent)
                }

                // System battery notification receiver
                1 -> {
                    val batteryIntent = Intent(
                        requireContext(),
                        BatteryActivity::class.java
                    )

                    startActivity(batteryIntent)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}