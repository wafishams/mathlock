package com.mathlock.kids

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.mathlock.kids.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPrefs.init(applicationContext)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
        refreshStats()
    }

    private fun setupListeners() {
        binding.btnGrantAccessibility.setOnClickListener {
            Toast.makeText(this, "ابحث عن MathLock واضغط عليه ← Allow", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        binding.btnGrantOverlay.setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")))
        }
        binding.btnOpenSettings.setOnClickListener { showPinDialog() }
        binding.switchEnable.setOnCheckedChangeListener { _, checked ->
            AppPrefs.isEnabled = checked
            Toast.makeText(this,
                if (checked) "✅ الحماية مفعّلة" else "⛔ الحماية متوقفة",
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshStatus() {
        val accessOk  = isAccessibilityOn()
        val overlayOk = Settings.canDrawOverlays(this)

        binding.ivAccessStatus.setImageResource(
            if (accessOk) R.drawable.ic_check else R.drawable.ic_close)
        binding.ivOverlayStatus.setImageResource(
            if (overlayOk) R.drawable.ic_check else R.drawable.ic_close)

        binding.btnGrantAccessibility.visibility = if (accessOk) View.GONE else View.VISIBLE
        binding.btnGrantOverlay.visibility       = if (overlayOk) View.GONE else View.VISIBLE

        val allOk = accessOk && overlayOk
        binding.cardStatus.setCardBackgroundColor(
            if (allOk) getColor(R.color.success_bg) else getColor(R.color.warning_bg))
        binding.tvStatusTitle.text = if (allOk) "✅ كل شيء يعمل!" else "⚠️ يحتاج إعداد"

        binding.switchEnable.isChecked = AppPrefs.isEnabled
        binding.switchEnable.isEnabled = allOk
    }

    private fun refreshStats() {
        val group = AgeGroup.fromAge(AppPrefs.childAge)
        binding.tvChildInfo.text   = "${AppPrefs.childName}  •  ${group.emoji} ${group.label}"
        binding.tvTotalSolved.text = AppPrefs.totalSolved.toString()
        binding.tvTodaySolved.text = AppPrefs.todaySolved.toString()
        binding.tvBestStreak.text  = AppPrefs.bestStreak.toString()
        binding.tvTimerInfo.text   = "سؤال كل ${AppPrefs.timerIntervalMinutes} دقيقة"
    }

    private fun showPinDialog() {
        val input = android.widget.EditText(this).apply {
            hint = "أدخل رمز الوالدين"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle("🔐 رمز الوالدين")
            .setView(input)
            .setPositiveButton("دخول") { _, _ ->
                if (input.text.toString() == AppPrefs.parentPin)
                    startActivity(Intent(this, SettingsActivity::class.java))
                else
                    Toast.makeText(this, "رمز خاطئ ❌", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun isAccessibilityOn(): Boolean {
        return try {
            val enabled = Settings.Secure.getString(
                contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
            enabled.contains(packageName)
        } catch (_: Exception) { false }
    }
}
