package com.example.remotecamera

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private var imageCapture: ImageCapture? = null
    private var autoCaptureRequested = false
    private var keepServiceRunning = false
    private var captureStarted = false

    private val cameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startCaptureServiceIfRequested()
                startCamera()
            }
            else {
                Toast.makeText(this, "카메라 권한이 필요합니다.", Toast.LENGTH_LONG).show()
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        autoCaptureRequested = intent.getBooleanExtra(EXTRA_AUTO_CAPTURE, false)
        keepServiceRunning = intent.getBooleanExtra(EXTRA_START_SERVICE, false)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = if (autoCaptureRequested) "자동 촬영 진행 중 · 후면 카메라" else "후면 카메라 촬영"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(12, 18, 12, 18)
        }
        root.addView(title)

        previewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        root.addView(
            previewView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(16, 12, 16, 24)
        }

        val captureButton = Button(this).apply {
            text = "사진 촬영"
            setOnClickListener { takePhoto() }
        }
        val cancelButton = Button(this).apply {
            text = "취소"
            setOnClickListener { finish() }
        }
        actions.addView(cancelButton)
        actions.addView(captureButton)
        root.addView(actions)

        setContentView(root)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCaptureServiceIfRequested()
            startCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCaptureServiceIfRequested() {
        if (!keepServiceRunning) return
        val serviceIntent = Intent(this, CaptureService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture!!
                )

                if (autoCaptureRequested) {
                    previewView.postDelayed({
                        if (!isFinishing && !isDestroyed && lifecycle.currentState.isAtLeast(
                                androidx.lifecycle.Lifecycle.State.RESUMED
                            )
                        ) {
                            takePhoto()
                        }
                    }, 1500)
                }
            } catch (exception: Exception) {
                Toast.makeText(this, "후면 카메라를 시작할 수 없습니다: ${exception.message}", Toast.LENGTH_LONG).show()
                finish()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        if (captureStarted) return
        val capture = imageCapture ?: run {
            Toast.makeText(this, "카메라 준비 중입니다.", Toast.LENGTH_SHORT).show()
            return
        }
        captureStarted = true

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.KOREA)
            .format(Date())
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "RemoteCamera_$timestamp.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/RemoteCamera")
            }
        }

        val outputOptions = ImageCapture.OutputFileOptions.Builder(
            contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    Toast.makeText(
                        this@CameraActivity,
                        "사진을 Pictures/RemoteCamera에 저장했습니다.",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }

                override fun onError(exception: ImageCaptureException) {
                    captureStarted = false
                    Toast.makeText(
                        this@CameraActivity,
                        "사진 저장 실패: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    companion object {
        const val EXTRA_AUTO_CAPTURE = "extra_auto_capture"
        const val EXTRA_START_SERVICE = "extra_start_capture_service"
    }
}
