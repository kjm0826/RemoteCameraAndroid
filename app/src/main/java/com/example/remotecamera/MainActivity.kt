package com.example.remotecamera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var numberInput: EditText
    private lateinit var statusText: TextView
    private lateinit var autoCaptureCheck: CheckBox

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            updatePermissionStatus()
        }

    override fun onStart() {
        super.onStart()
        isVisibleToUser = true
    }

    override fun onStop() {
        isVisibleToUser = false
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 56, 48, 32)
        }

        root.addView(TextView(this).apply {
            text = "원격 촬영 설정"
            textSize = 24f
        })

        root.addView(TextView(this).apply {
            text = "촬영을 허용할 전화번호를 등록하세요. 자동 촬영은 앱 화면이 켜져 있고 아래 모드가 활성화된 동안에만 동작합니다."
            textSize = 15f
            setPadding(0, 24, 0, 16)
        })

        numberInput = EditText(this).apply {
            hint = "예: 01012345678"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            setText(getSavedNumber())
        }
        root.addView(numberInput, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        root.addView(Button(this).apply {
            text = "전화번호 저장"
            setOnClickListener {
                val normalized = normalize(numberInput.text.toString())
                if (normalized.length < 10) {
                    statusText.text = "전화번호를 올바르게 입력해 주세요."
                } else {
                    getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit().putString(KEY_ALLOWED_NUMBER, normalized).apply()
                    statusText.text = "등록된 번호를 저장했습니다."
                }
            }
        })

        autoCaptureCheck = CheckBox(this).apply {
            text = "자동 촬영 모드 활성화 (앱 화면이 켜져 있을 때)"
            isChecked = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_CAPTURE_ENABLED, false)
            setOnCheckedChangeListener { _, checked ->
                getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putBoolean(KEY_AUTO_CAPTURE_ENABLED, checked).apply()
                statusText.text = if (checked) {
                    "자동 촬영 모드가 켜졌습니다. 앱 화면을 열어 둔 상태에서만 자동 촬영됩니다."
                } else {
                    "자동 촬영 모드가 꺼졌습니다."
                }
            }
        }
        root.addView(autoCaptureCheck)

        root.addView(Button(this).apply {
            text = "필수 권한 허용"
            setOnClickListener { requestAppPermissions() }
        })

        root.addView(Button(this).apply {
            text = "카메라 직접 테스트"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, CameraActivity::class.java))
            }
        })

        statusText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }
        root.addView(statusText)

        root.addView(TextView(this).apply {
            text = "\n사용 방법\n1. 필수 권한을 허용합니다.\n2. 허용할 발신번호를 저장합니다.\n3. 자동 촬영 모드를 켜고 앱 화면을 열어 둡니다.\n4. 등록된 번호로 전화가 오면 전면 카메라가 열리고 자동 촬영됩니다.\n\n앱이 백그라운드이거나 화면이 꺼져 있으면 Android 보안 제한으로 자동 카메라 실행을 하지 않고 촬영 요청 알림만 표시합니다. 전화번호 확인에는 전화 상태 및 통화기록 권한이 필요합니다."
            textSize = 13f
        })

        setContentView(root)
        updatePermissionStatus()
        createNotificationChannel(this)
    }

    private fun requestAppPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= 33) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun updatePermissionStatus() {
        val phone = hasPermission(Manifest.permission.READ_PHONE_STATE)
        val callLog = hasPermission(Manifest.permission.READ_CALL_LOG)
        val camera = hasPermission(Manifest.permission.CAMERA)
        val notifications = Build.VERSION.SDK_INT < 33 ||
            hasPermission(Manifest.permission.POST_NOTIFICATIONS)

        statusText.text = "전화 상태 권한: ${if (phone) "허용" else "미허용"}\n" +
            "발신번호 확인 권한: ${if (callLog) "허용" else "미허용"}\n" +
            "카메라 권한: ${if (camera) "허용" else "미허용"}\n" +
            "알림 권한: ${if (notifications) "허용" else "미허용"}"
    }

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun getSavedNumber(): String =
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ALLOWED_NUMBER, "") ?: ""

    private fun normalize(value: String): String = value.filter { it.isDigit() }

    companion object {
        const val PREFS = "remote_camera_prefs"
        const val KEY_ALLOWED_NUMBER = "allowed_number"
        const val KEY_AUTO_CAPTURE_ENABLED = "auto_capture_enabled"
        @Volatile
        var isVisibleToUser: Boolean = false
    }
}
