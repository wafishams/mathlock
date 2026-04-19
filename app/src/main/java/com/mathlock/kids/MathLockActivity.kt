package com.mathlock.kids

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.mathlock.kids.databinding.ActivityMathLockBinding

class MathLockActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TARGET_PKG = "target_pkg"
        const val EXTRA_REASON     = "lock_reason"
        private const val MIN_UNLOCK_MS = 2 * 60 * 1000L
    }

    private lateinit var binding: ActivityMathLockBinding
    private lateinit var currentQuestion: MathQuestion
    private var targetPkg = ""
    private var wrongCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPrefs.init(applicationContext)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        binding = ActivityMathLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        targetPkg = intent.getStringExtra(EXTRA_TARGET_PKG) ?: ""
        val reason = intent.getStringExtra(EXTRA_REASON) ?: LockReason.APP_OPEN.name

        setupHeader(reason)
        loadQuestion()
        setupNumpad()
        animateEntrance()
    }

    private fun setupHeader(reason: String) {
        val group = AgeGroup.fromAge(AppPrefs.childAge)
        binding.tvChildName.text = "مرحباً ${AppPrefs.childName}! 👋"
        binding.tvAgeGroup.text = "${group.emoji} ${group.label}"
        binding.tvStreak.text = "🔥 ${AppPrefs.totalStreak}"
        binding.tvReason.text = when (reason) {
            LockReason.TIMER_INTERVAL.name -> "⏱ حان وقت التمرين! أجب لتكمل المشاهدة"
            else                           -> "🔒 حل المسألة لفتح التطبيق"
        }
        binding.tvTodaySolved.text = "${AppPrefs.todaySolved} ✅"
        binding.tvBestStreak.text  = "${AppPrefs.bestStreak} 🏆"
    }

    private fun loadQuestion() {
        currentQuestion = MathGenerator.generate(AppPrefs.childAge)
        binding.tvQuestion.text    = currentQuestion.display
        binding.tvQuestionEmoji.text = currentQuestion.emoji
        binding.etAnswer.setText("")
        binding.tvFeedback.text    = ""
        binding.tvFeedback.visibility = View.INVISIBLE

        try {
            binding.cardQuestion.setCardBackgroundColor(
                Color.parseColor(currentQuestion.colorHex))
        } catch (_: Exception) {}

        binding.cardQuestion.animate()
            .scaleX(1.04f).scaleY(1.04f).setDuration(120)
            .withEndAction {
                binding.cardQuestion.animate()
                    .scaleX(1f).scaleY(1f).setDuration(120).start()
            }.start()
    }

    private fun setupNumpad() {
        binding.btnCheck.setOnClickListener { checkAnswer() }
        binding.etAnswer.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                keyCode == KeyEvent.KEYCODE_ENTER) { checkAnswer(); true } else false
        }

        val numBtns = listOf(
            binding.btn1, binding.btn2, binding.btn3,
            binding.btn4, binding.btn5, binding.btn6,
            binding.btn7, binding.btn8, binding.btn9,
            binding.btn0
        )
        val digits = listOf("1","2","3","4","5","6","7","8","9","0")
        numBtns.forEachIndexed { i, btn ->
            btn.setOnClickListener {
                val cur = binding.etAnswer.text.toString()
                if (cur.length < 6) binding.etAnswer.setText(cur + digits[i])
            }
        }
        binding.btnDel.setOnClickListener {
            val cur = binding.etAnswer.text.toString()
            if (cur.isNotEmpty()) binding.etAnswer.setText(cur.dropLast(1))
        }
        binding.btnClear.setOnClickListener { binding.etAnswer.setText("") }
    }

    private fun checkAnswer() {
        val input = binding.etAnswer.text.toString().trim()
        val value = input.toIntOrNull()

        if (value == null) {
            showFeedback("اكتب رقمًا! 🔢", false)
            return
        }

        if (value == currentQuestion.answer) {
            onCorrect()
        } else {
            onWrong()
        }
    }

    private fun onCorrect() {
        wrongCount = 0
        AppPrefs.totalSolved++
        AppPrefs.todaySolved++
        AppPrefs.totalStreak++
        if (AppPrefs.totalStreak > AppPrefs.bestStreak)
            AppPrefs.bestStreak = AppPrefs.totalStreak

        showFeedback(MathGenerator.getSuccessMessage(AppPrefs.totalStreak), true)
        binding.tvStreak.text = "🔥 ${AppPrefs.totalStreak}"

        val unlockMs = maxOf(MIN_UNLOCK_MS,
            AppPrefs.timerIntervalMinutes * 60_000L / 2)
        AppPrefs.setTempUnlock(targetPkg, unlockMs)
        AppPrefs.lastUnlockTime = System.currentTimeMillis()

        // pulse animation on success
        ObjectAnimator.ofPropertyValuesHolder(
            binding.cardQuestion,
            PropertyValuesHolder.ofFloat("scaleX", 1f, 1.15f, 1f),
            PropertyValuesHolder.ofFloat("scaleY", 1f, 1.15f, 1f)
        ).apply { duration = 350; start() }

        spawnStars()
        binding.root.postDelayed({ finish() }, 1000)
    }

    private fun onWrong() {
        wrongCount++
        AppPrefs.totalStreak = 0
        binding.tvStreak.text = "🔥 0"
        showFeedback(MathGenerator.getWrongMessage(), false)

        // shake the card
        ObjectAnimator.ofFloat(binding.cardQuestion, "translationX",
            0f, -18f, 18f, -12f, 12f, -6f, 6f, 0f)
            .apply { duration = 450; start() }

        binding.etAnswer.setText("")

        if (wrongCount >= 3) {
            wrongCount = 0
            binding.tvFeedback.postDelayed({
                showFeedback("سؤال جديد! 🔄", true)
                binding.tvFeedback.postDelayed({ loadQuestion() }, 500)
            }, 800)
        }
    }

    private fun showFeedback(msg: String, positive: Boolean) {
        binding.tvFeedback.text = msg
        binding.tvFeedback.visibility = View.VISIBLE
        binding.tvFeedback.setTextColor(
            if (positive) 0xFF00E676.toInt() else 0xFFFF5252.toInt()
        )
    }

    private fun animateEntrance() {
        binding.mainContainer.alpha = 0f
        binding.mainContainer.translationY = 60f
        binding.mainContainer.animate()
            .alpha(1f).translationY(0f)
            .setDuration(380)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun spawnStars() {
        val stars = listOf("⭐","🌟","✨","🎉")
        repeat(4) { i ->
            val tv = TextView(this).apply {
                text = stars[i % stars.size]
                textSize = 22f
                alpha = 0f
            }
            binding.root.addView(tv)
            tv.x = (80 + i * 70).toFloat()
            tv.y = binding.btnCheck.y
            tv.animate()
                .alpha(1f).translationY(-350f).setStartDelay(i * 70L).setDuration(700)
                .withEndAction { binding.root.removeView(tv) }
                .start()
        }
    }

    // Block all hardware escape routes
    override fun onBackPressed() { /* intentionally empty */ }
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_HOME, KeyEvent.KEYCODE_APP_SWITCH,
        KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SEARCH -> true
        else -> super.onKeyDown(keyCode, event)
    }

    override fun onUserLeaveHint() { /* block home swipe */ }
}
