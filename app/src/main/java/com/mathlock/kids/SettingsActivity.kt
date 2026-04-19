package com.mathlock.kids

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.mathlock.kids.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPrefs.init(applicationContext)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "⚙️ إعدادات الوالدين"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        loadCurrentSettings()
        setupListeners()
    }

    private fun loadCurrentSettings() {
        binding.etChildName.setText(AppPrefs.childName)
        binding.seekerAge.progress   = AppPrefs.childAge - 4   // range 4-18
        binding.tvAgeDisplay.text    = ageLabel(AppPrefs.childAge)
        binding.seekerTimer.progress = timerToProgress(AppPrefs.timerIntervalMinutes)
        binding.tvTimerDisplay.text  = timerLabel(AppPrefs.timerIntervalMinutes)
        binding.seekerQuestions.progress = AppPrefs.questionsToUnlock - 1
        binding.tvQuestionsDisplay.text  = "${AppPrefs.questionsToUnlock} سؤال"
        binding.etNewPin.hint        = "رمز الوالدين الحالي: ${AppPrefs.parentPin}"
    }

    private fun setupListeners() {
        // Age seeker
        binding.seekerAge.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, p: Int, u: Boolean) {
                val age = p + 4
                binding.tvAgeDisplay.text = ageLabel(age)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        // Timer seeker (values: 5, 10, 15, 20, 30, 45, 60 min)
        binding.seekerTimer.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, p: Int, u: Boolean) {
                binding.tvTimerDisplay.text = timerLabel(progressToTimer(p))
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        // Questions to unlock seeker (1-5)
        binding.seekerQuestions.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, p: Int, u: Boolean) {
                binding.tvQuestionsDisplay.text = "${p + 1} سؤال"
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        binding.btnSave.setOnClickListener { saveSettings() }
    }

    private fun saveSettings() {
        val name = binding.etChildName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(this, "أدخل اسم الطفل", Toast.LENGTH_SHORT).show()
            return
        }

        AppPrefs.childName          = name
        AppPrefs.childAge           = binding.seekerAge.progress + 4
        AppPrefs.timerIntervalMinutes = progressToTimer(binding.seekerTimer.progress)
        AppPrefs.questionsToUnlock  = binding.seekerQuestions.progress + 1

        val newPin = binding.etNewPin.text.toString().trim()
        if (newPin.length == 4 && newPin.all { it.isDigit() }) {
            AppPrefs.parentPin = newPin
        }

        Toast.makeText(this, "✅ تم الحفظ!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun ageLabel(age: Int): String {
        val group = AgeGroup.fromAge(age)
        return "$age سنوات  •  ${group.emoji} ${group.label}"
    }

    private val timerValues = listOf(5, 10, 15, 20, 30, 45, 60)
    private fun timerToProgress(min: Int) = timerValues.indexOf(min).coerceAtLeast(0)
    private fun progressToTimer(p: Int) = timerValues.getOrElse(p) { 10 }
    private fun timerLabel(min: Int) = when {
        min < 60  -> "كل $min دقيقة"
        else      -> "كل ساعة"
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
