package cn.local.adskip

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var serviceStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 28)
        }

        val title = TextView(this).apply {
            text = "开屏广告自动跳过助手"
            textSize = 24f
            setPadding(0, 0, 0, 20)
        }

        val intro = TextView(this).apply {
            text = "本应用在本机运行，不需要注册、登录或联网。启用无障碍服务后，会尝试识别并点击界面中明确标注的“跳过广告 / 跳过 / 关闭广告”按钮。"
            textSize = 16f
            setPadding(0, 0, 0, 18)
        }

        val warning = TextView(this).apply {
            text = "注意：不能保证兼容所有应用或所有广告。不会点击不明确的按钮，也不会绕过没有跳过入口的广告。"
            textSize = 14f
            setPadding(0, 0, 0, 22)
        }

        val settings = Button(this).apply {
            text = "打开无障碍设置并启用服务"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        }

        serviceStatus = TextView(this).apply {
            textSize = 18f
            setPadding(0, 24, 0, 0)
        }

        root.addView(title)
        root.addView(intro)
        root.addView(warning)

        root.addView(
            settings,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(serviceStatus)

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        refreshServiceStatus()
    }

    private fun refreshServiceStatus() {
        val expectedService = ComponentName(
            this,
            AdSkipAccessibilityService::class.java
        )

        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()

        val isEnabled = enabledServices
            .split(":")
            .mapNotNull { ComponentName.unflattenFromString(it) }
            .any { it == expectedService }

        if (isEnabled) {
            serviceStatus.text = "无障碍服务：已开启 ✓"
        } else {
            serviceStatus.text = "无障碍服务：未开启，请进入系统设置授权"
        }
    }
}
