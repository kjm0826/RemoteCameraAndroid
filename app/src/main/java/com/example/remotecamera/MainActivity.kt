package com.example.remotecamera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var numberInput: EditText
    private lateinit var statusText: TextView

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            updatePermissionStatus()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 56, 48, 32)
        }

        val title = TextView(this).apply {
            text = "원격 촬영 설정"
            textSize = 24f
        }
        root.addView(title)

        val description = TextView(this).apply {
            text = "촬영을 허용할 전화번호를 등록하세요. 해당 번호로 전화가 오면 촬영 요청 알림이 표시됩니다."
            textSize = 15f
            setPadding(0, 24, 0, 16)
        }
        root.addView(description)

        numberInput = EditText(this).apply {
            hint = "예: 01012345678"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
            setText(getSavedNumber())
        }
        root.addView(numberInput, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val saveButton = Button(this).apply {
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
        }
        root.addView(saveButton)

        val permissionButton = Button(this).apply {
            text = "필수 권한 허용"
            setOnClickListener { requestAppPermissions() }
        }
        root.addView(permissionButton)

        val cameraTestButton = Button(this).apply {
            text = "카메라 직접 테스트"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, CameraActivity::class.java))
            }
        }
        root.addView(cameraTestButton)

        statusText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }
        root.addView(statusText)

        val note = TextView(this).apply {
            text = "\n사용 방법\n1. 필수 권한을 허용합니다.\n2. 허용할 발신번호를 저장합니다.\n3. 등록된 번호로 전화하면 촬영 요청 알림이 표시됩니다.\n4. 알림을 열고 카메라 화면에서 직접 촬영합니다.\n\n전화번호 확인을 위해 전화 상태 및 통화기록 권한이 필요합니다. Android 정책 또는 기기 설정에서 통화기록 권한이 차단되면 발신번호를 확인할 수 없습니다."
            textSize = 13f
        }
        root.addView(note)

        setContentView(root)
        updatePermissionStatus()
        createNotificationChannel(this)
    }

    private fun requestAppPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG
        )
        if (Build.VERSION.SDK_INT >= 33) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun updatePermissionStatus() {
        val phone = hasPermission(Manifest.permission.READ_PHONE_STATE)
        val callLog = hasPermission(Manifest.permission.READ_CALL_LOG)
        val notifications = Build.VERSION.SDK_INT < 33 ||
            hasPermission(Manifest.permission.POST_NOTIFICATIONS)

        statusText.text = "전화 상태 권한: ${if (phone) "허용" else "미허용"}\n" +
            "발신번호 확인 권한: ${if (callLog) "허용" else "미허용"}\n" +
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
    }
}
