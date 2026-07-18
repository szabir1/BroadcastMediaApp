package com.example.broadcastmediaapp.ui

import android.media.MediaPlayer
import android.net.Uri
import androidx.core.net.toUri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.MediaController
import androidx.fragment.app.Fragment
import com.example.broadcastmediaapp.R
import com.example.broadcastmediaapp.databinding.FragmentVideoBinding

class VideoFragment : Fragment() {

    private var _binding: FragmentVideoBinding? = null

    private val binding: FragmentVideoBinding
        get() = _binding!!

    private var videoPrepared = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoBinding.inflate(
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

        setupVideoPlayer()
        setupButtons()
    }

    private fun setupVideoPlayer() {

        videoPrepared = false
        updateButtons()

        binding.videoStatusTextView.text =
            getString(R.string.video_status_preparing)

        val videoUri =
            "android.resource://${requireContext().packageName}/${R.raw.sample_video}".toUri()

        val mediaController = MediaController(requireContext()).apply {
            setAnchorView(binding.videoView)
        }

        binding.videoView.setMediaController(mediaController)

        binding.videoView.setVideoURI(videoUri)

        binding.videoView.setOnPreparedListener { mediaPlayer ->

            videoPrepared = true

            mediaPlayer.setOnVideoSizeChangedListener { _, _, _ ->
                mediaController.setAnchorView(binding.videoView)
            }

            binding.videoStatusTextView.text =
                getString(R.string.video_status_ready)

            updateButtons()
        }

        binding.videoView.setOnCompletionListener {

            binding.videoView.seekTo(0)

            binding.videoStatusTextView.text =
                getString(R.string.video_status_completed)

            updateButtons()
        }

        binding.videoView.setOnErrorListener {
                _: MediaPlayer,
                what: Int,
                extra: Int ->

            Log.e(
                "VideoPlayer",
                "VideoView error: what=$what, extra=$extra"
            )

            videoPrepared = false

            binding.videoStatusTextView.text =
                getString(R.string.video_status_error)

            updateButtons()

            true
        }

        binding.videoView.requestFocus()
    }

    private fun setupButtons() {

        binding.videoPlayButton.setOnClickListener {

            if (!videoPrepared) {
                return@setOnClickListener
            }

            binding.videoView.start()

            binding.videoStatusTextView.text =
                getString(R.string.video_status_playing)

            updateButtons()
        }

        binding.videoPauseButton.setOnClickListener {

            if (!videoPrepared ||
                !binding.videoView.isPlaying
            ) {
                return@setOnClickListener
            }

            binding.videoView.pause()

            binding.videoStatusTextView.text =
                getString(R.string.video_status_paused)

            updateButtons()
        }

        binding.videoStopButton.setOnClickListener {

            if (!videoPrepared) {
                return@setOnClickListener
            }

            if (binding.videoView.isPlaying) {
                binding.videoView.pause()
            }

            binding.videoView.seekTo(0)

            binding.videoStatusTextView.text =
                getString(R.string.video_status_stopped)

            updateButtons()
        }
    }

    private fun updateButtons() {

        val currentBinding = _binding ?: return

        val isPlaying =
            videoPrepared && currentBinding.videoView.isPlaying

        currentBinding.videoPlayButton.isEnabled =
            videoPrepared && !isPlaying

        currentBinding.videoPauseButton.isEnabled =
            isPlaying

        currentBinding.videoStopButton.isEnabled =
            videoPrepared
    }

    override fun onStop() {

        if (_binding != null &&
            binding.videoView.isPlaying
        ) {
            binding.videoView.pause()
        }

        super.onStop()
    }

    override fun onDestroyView() {

        binding.videoView.stopPlayback()

        _binding = null

        super.onDestroyView()
    }
}