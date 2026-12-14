package com.aadi.sleepguard

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(48, 48, 48, 48)

        val title = TextView(this)
        title.text = "SleepGuard"
        title.textSize = 28f
        title.setTextColor(Color.BLACK)
        title.gravity = Gravity.CENTER

        val info = TextView(this)
        info.text = "रील देखते-देखते सो जाओ तो ये ऐप फ़ोन लॉक कर देगा।\n\nदोनों बटन दबाकर अनुमति दो।"
        info.textSize = 16f
        info.gravity = Gravity.CENTER
        info.setPadding(0, 32, 0, 32)

        val btn1 = Button(this)
        btn1.text = "1. सुगम्यता सेवा चालू करो"
        btn1.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        val btn2 = Button(this)
        btn2.text = "2. स्क्रीन लॉक की अनुमति दो"
        btn2.setOnClickListener {
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            intent.putExtra(
                DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                ComponentName(this, AdminReceiver::class.java)
            )
            startActivity(intent)
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(btn1)
        layout.addView(btn2)
        setContentView(layout)
    }
}
