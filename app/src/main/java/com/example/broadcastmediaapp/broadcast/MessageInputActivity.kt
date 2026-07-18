package com.example.broadcastmediaapp.broadcast

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.broadcastmediaapp.R
import com.example.broadcastmediaapp.databinding.ActivityMessageInputBinding

class MessageInputActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessageInputBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityMessageInputBinding.inflate(layoutInflater)

        setContentView(binding.root)

        setupToolbar()
        setupNextButton()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.messageToolbar)

        supportActionBar?.apply {
            title = getString(R.string.enter_message_title)
            setDisplayHomeAsUpEnabled(true)
        }
    }

    private fun setupNextButton() {
        binding.nextButton.setOnClickListener {

            val enteredMessage =
                binding.messageEditText.text
                    .toString()
                    .trim()

            if (enteredMessage.isEmpty()) {
                binding.messageEditText.error =
                    getString(R.string.message_required)

                binding.messageEditText.requestFocus()
                return@setOnClickListener
            }

            val intent = Intent(
                this,
                CustomReceiverActivity::class.java
            ).apply {
                putExtra(
                    CustomReceiverActivity.EXTRA_MESSAGE,
                    enteredMessage
                )
            }

            startActivity(intent)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}