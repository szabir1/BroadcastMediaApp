package com.example.broadcastmediaapp.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.broadcastmediaapp.R
import com.example.broadcastmediaapp.databinding.ActivityBatteryBinding

class BatteryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBatteryBinding

    private var receiverRegistered = false


    private val batteryReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context?, intent: Intent?) {

            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) {
                return
            }

            val batteryLevel = intent.getIntExtra(
                BatteryManager.EXTRA_LEVEL,
                -1
            )

            val batteryScale = intent.getIntExtra(
                BatteryManager.EXTRA_SCALE,
                -1
            )

            if (batteryLevel >= 0 && batteryScale > 0) {

                val batteryPercentage =
                    batteryLevel * 100 / batteryScale

                displayBatteryPercentage(batteryPercentage)

            } else {
                displayBatteryUnavailable()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBatteryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.batteryToolbar)

        supportActionBar?.apply {
            title = getString(R.string.battery_receiver_title)
            setDisplayHomeAsUpEnabled(true)
        }
    }

    override fun onStart() {
        super.onStart()

        registerBatteryReceiver()
    }

    private fun registerBatteryReceiver() {
        if (receiverRegistered) {
            return
        }

        val batteryFilter =
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)


        registerReceiver(
            batteryReceiver,
            batteryFilter
        )

        receiverRegistered = true
    }

    private fun displayBatteryPercentage(percentage: Int) {

        binding.batteryPercentageTextView.text =
            getString(
                R.string.battery_percentage_format,
                percentage
            )

        binding.batteryProgressBar.progress = percentage

        binding.batteryStatusTextView.text =
            getString(R.string.battery_broadcast_received)
    }

    private fun displayBatteryUnavailable() {

        binding.batteryPercentageTextView.text =
            getString(R.string.battery_unavailable)

        binding.batteryStatusTextView.text =
            getString(R.string.battery_information_failed)
    }

    override fun onStop() {

        if (receiverRegistered) {
            unregisterReceiver(batteryReceiver)
            receiverRegistered = false
        }

        super.onStop()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}