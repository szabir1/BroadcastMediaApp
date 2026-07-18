package com.example.broadcastmediaapp.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.broadcastmediaapp.R
import com.example.broadcastmediaapp.databinding.ActivityCustomReceiverBinding

class CustomReceiverActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomReceiverBinding

    private var receiverRegistered = false
    private var messageToBroadcast = ""


    private val customMessageReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context?, intent: Intent?) {

            if (intent?.action == ACTION_CUSTOM_MESSAGE) {

                val receivedMessage =
                    intent.getStringExtra(EXTRA_MESSAGE).orEmpty()

                binding.receiverStatusTextView.text =
                    getString(R.string.broadcast_received_successfully)

                binding.receivedMessageTextView.text =
                    getString(
                        R.string.received_message_format,
                        receivedMessage
                    )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityCustomReceiverBinding.inflate(layoutInflater)

        setContentView(binding.root)

        messageToBroadcast =
            intent.getStringExtra(EXTRA_MESSAGE).orEmpty()

        setupToolbar()
        displayOriginalMessage()
        setupSendAgainButton()
    }

    override fun onStart() {
        super.onStart()

        registerCustomReceiver()


        sendCustomBroadcast()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.customReceiverToolbar)

        supportActionBar?.apply {
            title = getString(R.string.custom_receiver_title)
            setDisplayHomeAsUpEnabled(true)
        }
    }

    private fun displayOriginalMessage() {
        binding.originalMessageTextView.text =
            getString(
                R.string.original_message_format,
                messageToBroadcast
            )
    }

    private fun registerCustomReceiver() {
        if (receiverRegistered) {
            return
        }

        val intentFilter =
            IntentFilter(ACTION_CUSTOM_MESSAGE)

        ContextCompat.registerReceiver(
            this,
            customMessageReceiver,
            intentFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        receiverRegistered = true
    }

    private fun sendCustomBroadcast() {
        val broadcastIntent =
            Intent(ACTION_CUSTOM_MESSAGE).apply {


                setPackage(packageName)

                putExtra(
                    EXTRA_MESSAGE,
                    messageToBroadcast
                )
            }

        sendBroadcast(broadcastIntent)
    }

    private fun setupSendAgainButton() {
        binding.sendAgainButton.setOnClickListener {
            binding.receiverStatusTextView.text =
                getString(R.string.waiting_for_broadcast)

            sendCustomBroadcast()
        }
    }

    override fun onStop() {
        if (receiverRegistered) {
            unregisterReceiver(customMessageReceiver)
            receiverRegistered = false
        }

        super.onStop()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {

        const val ACTION_CUSTOM_MESSAGE =
            "com.example.broadcastmediaapp.ACTION_CUSTOM_MESSAGE"

        const val EXTRA_MESSAGE =
            "com.example.broadcastmediaapp.EXTRA_MESSAGE"
    }
}