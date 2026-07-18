package com.example.broadcastmediaapp.ui

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import com.example.broadcastmediaapp.R
import com.example.broadcastmediaapp.databinding.FragmentAudioBinding
import java.util.Locale

class AudioFragment : Fragment() {

    private var _binding: FragmentAudioBinding? = null

    private val binding: FragmentAudioBinding
        get() = _binding!!

    private var mediaPlayer: MediaPlayer? = null

    private val progressHandler = Handler(Looper.getMainLooper())

    private val progressUpdater = object : Runnable {
        override fun run() {
            val player = mediaPlayer
            val currentBinding = _binding

            if (player != null && currentBinding != null) {
                currentBinding.audioSeekBar.progress =
                    player.currentPosition

                currentBinding.currentTimeTextView.text =
                    formatTime(player.currentPosition)

                if (player.isPlaying) {
                    progressHandler.postDelayed(
                        this,
                        PROGRESS_UPDATE_INTERVAL
                    )
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAudioBinding.inflate(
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

        initializeMediaPlayer()
        setupAudioButtons()
        setupSeekBar()
    }

    private fun initializeMediaPlayer() {
        try {
            mediaPlayer = MediaPlayer.create(
                requireContext(),
                R.raw.sample_audio
            )

            val player = mediaPlayer

            if (player == null) {
                showAudioError()
                return
            }

            binding.audioSeekBar.max = player.duration
            binding.audioSeekBar.progress = 0

            binding.currentTimeTextView.text =
                formatTime(0)

            binding.totalTimeTextView.text =
                formatTime(player.duration)

            binding.audioStatusTextView.text =
                getString(R.string.audio_status_ready)

            player.setOnCompletionListener {
                stopProgressUpdates()

                it.seekTo(0)

                binding.audioSeekBar.progress = 0
                binding.currentTimeTextView.text = formatTime(0)

                binding.audioStatusTextView.text =
                    getString(R.string.audio_status_completed)

                updateButtonStates()
            }

            player.setOnErrorListener { _, _, _ ->
                showAudioError()
                true
            }

            updateButtonStates()

        } catch (exception: Exception) {
            showAudioError()
        }
    }

    private fun setupAudioButtons() {
        binding.audioPlayButton.setOnClickListener {
            playAudio()
        }

        binding.audioPauseButton.setOnClickListener {
            pauseAudio()
        }

        binding.audioStopButton.setOnClickListener {
            stopAudio()
        }
    }

    private fun playAudio() {
        val player = mediaPlayer ?: return

        if (player.currentPosition >= player.duration) {
            player.seekTo(0)
        }

        player.start()

        binding.audioStatusTextView.text =
            getString(R.string.audio_status_playing)

        startProgressUpdates()
        updateButtonStates()
    }

    private fun pauseAudio() {
        val player = mediaPlayer ?: return

        if (!player.isPlaying) {
            return
        }

        player.pause()

        binding.audioStatusTextView.text =
            getString(R.string.audio_status_paused)

        stopProgressUpdates()
        updateProgressImmediately()
        updateButtonStates()
    }

    private fun stopAudio() {
        val player = mediaPlayer ?: return

        if (player.isPlaying) {
            player.pause()
        }

        player.seekTo(0)

        binding.audioSeekBar.progress = 0
        binding.currentTimeTextView.text = formatTime(0)

        binding.audioStatusTextView.text =
            getString(R.string.audio_status_stopped)

        stopProgressUpdates()
        updateButtonStates()
    }

    private fun setupSeekBar() {
        binding.audioSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        binding.currentTimeTextView.text =
                            formatTime(progress)
                    }
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {
                    // No action is required.
                }

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {
                    val newPosition =
                        seekBar?.progress ?: return

                    mediaPlayer?.seekTo(newPosition)

                    binding.currentTimeTextView.text =
                        formatTime(newPosition)
                }
            }
        )
    }

    private fun startProgressUpdates() {
        progressHandler.removeCallbacks(progressUpdater)
        progressHandler.post(progressUpdater)
    }

    private fun stopProgressUpdates() {
        progressHandler.removeCallbacks(progressUpdater)
    }

    private fun updateProgressImmediately() {
        val player = mediaPlayer ?: return

        binding.audioSeekBar.progress =
            player.currentPosition

        binding.currentTimeTextView.text =
            formatTime(player.currentPosition)
    }

    private fun updateButtonStates() {
        val currentBinding = _binding ?: return
        val player = mediaPlayer

        val playerAvailable = player != null
        val currentlyPlaying =
            playerAvailable && player?.isPlaying == true

        currentBinding.audioPlayButton.isEnabled =
            playerAvailable && !currentlyPlaying

        currentBinding.audioPauseButton.isEnabled =
            currentlyPlaying

        currentBinding.audioStopButton.isEnabled =
            playerAvailable
    }

    private fun showAudioError() {
        stopProgressUpdates()

        _binding?.audioStatusTextView?.text =
            getString(R.string.audio_status_error)

        _binding?.audioPlayButton?.isEnabled = false
        _binding?.audioPauseButton?.isEnabled = false
        _binding?.audioStopButton?.isEnabled = false
    }

    private fun formatTime(milliseconds: Int): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60

        return String.format(
            Locale.getDefault(),
            "%02d:%02d",
            minutes,
            seconds
        )
    }

    override fun onStop() {
        val player = mediaPlayer

        if (player?.isPlaying == true) {
            player.pause()

            _binding?.audioStatusTextView?.text =
                getString(R.string.audio_status_paused)
        }

        stopProgressUpdates()
        updateButtonStates()

        super.onStop()
    }

    override fun onDestroyView() {
        stopProgressUpdates()

        mediaPlayer?.release()
        mediaPlayer = null

        _binding = null

        super.onDestroyView()
    }

    companion object {
        private const val PROGRESS_UPDATE_INTERVAL = 500L
    }
}