package com.example.broadcastmediaapp.ui

import android.util.Log
import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.broadcastmediaapp.R
import com.example.broadcastmediaapp.databinding.FragmentImageScaleBinding
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ImageScaleFragment : Fragment() {

    private var _binding: FragmentImageScaleBinding? = null

    private val binding: FragmentImageScaleBinding
        get() = _binding!!

    private lateinit var scaleGestureDetector: ScaleGestureDetector

    private var scaleFactor = MINIMUM_SCALE

    private var imageExecutor: ExecutorService? = null

    private val mainHandler by lazy {
        Handler(Looper.getMainLooper())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentImageScaleBinding.inflate(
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

        imageExecutor = Executors.newSingleThreadExecutor()

        setupPinchGesture()
        setupButtons()
        updateZoomLevel()

        loadImageFromInternet()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupPinchGesture() {

        scaleGestureDetector = ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {

                override fun onScale(
                    detector: ScaleGestureDetector
                ): Boolean {

                    scaleFactor *= detector.scaleFactor

                    scaleFactor = scaleFactor.coerceIn(
                        MINIMUM_SCALE,
                        MAXIMUM_SCALE
                    )


                    binding.internetImageView.pivotX =
                        detector.focusX

                    binding.internetImageView.pivotY =
                        detector.focusY

                    binding.internetImageView.scaleX =
                        scaleFactor

                    binding.internetImageView.scaleY =
                        scaleFactor

                    updateZoomLevel()

                    return true
                }
            }
        )

        binding.internetImageView.setOnTouchListener { _, motionEvent ->

            scaleGestureDetector.onTouchEvent(motionEvent)

            true
        }
    }

    private fun setupButtons() {

        binding.resetZoomButton.setOnClickListener {
            resetZoom()
        }

        binding.reloadImageButton.setOnClickListener {
            loadImageFromInternet()
        }
    }

    private fun loadImageFromInternet() {

        val executor = imageExecutor ?: return

        binding.loadingProgressBar.visibility = View.VISIBLE

        binding.imageStatusTextView.text =
            getString(R.string.loading_image)

        executor.execute {

            var connection: HttpURLConnection? = null

            try {

                val imageUrl = URL(IMAGE_URL)

                connection =
                    imageUrl.openConnection() as HttpURLConnection

                connection.apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECTION_TIMEOUT
                    readTimeout = READ_TIMEOUT
                    instanceFollowRedirects = true
                    doInput = true
                    useCaches = true

                    setRequestProperty(
                        "User-Agent",
                        "BroadcastMediaApp/1.0"
                    )

                    connect()
                }

                val responseCode = connection.responseCode

                if (responseCode !in 200..299) {
                    throw IOException(
                        "Image request failed: HTTP $responseCode"
                    )
                }

                val bitmap = connection.inputStream.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)
                } ?: throw IOException("Unable to decode image")

                mainHandler.post {

                    if (_binding == null || !isAdded) {
                        return@post
                    }

                    binding.internetImageView.setImageBitmap(bitmap)

                    binding.loadingProgressBar.visibility =
                        View.GONE

                    binding.imageStatusTextView.text =
                        getString(
                            R.string.image_loaded_successfully
                        )

                    resetZoom()
                }

            } catch (exception: Exception) {

                Log.e(
                    "ImageScale",
                    "Image download failed",
                    exception
                )

                mainHandler.post {

                    if (_binding == null || !isAdded) {
                        return@post
                    }

                    binding.loadingProgressBar.visibility =
                        View.GONE

                    binding.imageStatusTextView.text =
                        getString(R.string.image_load_failed)
                }

            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun resetZoom() {

        scaleFactor = MINIMUM_SCALE

        binding.internetImageView.apply {

            pivotX = width / 2f
            pivotY = height / 2f

            scaleX = scaleFactor
            scaleY = scaleFactor
        }

        updateZoomLevel()
    }

    private fun updateZoomLevel() {

        binding.zoomLevelTextView.text =
            getString(
                R.string.zoom_level_format,
                scaleFactor
            )
    }

    override fun onDestroyView() {

        imageExecutor?.shutdownNow()
        imageExecutor = null

        mainHandler.removeCallbacksAndMessages(null)

        _binding = null

        super.onDestroyView()
    }

    companion object {


        private const val IMAGE_URL =
            "https://www.gstatic.com/webp/gallery/1.jpg"

        private const val MINIMUM_SCALE = 1.0f
        private const val MAXIMUM_SCALE = 4.0f

        private const val CONNECTION_TIMEOUT = 15_000
        private const val READ_TIMEOUT = 15_000
    }
}