package com.mathlock.kids

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

/**
 * First-run setup wizard. Guides the parent through:
 * 1. Child name & age
 * 2. Parent PIN
 * 3. Accessibility permission
 * 4. Overlay permission
 * Then launches MainActivity.
 */
class OnboardingActivity : AppCompatActivity() {

    private var currentStep = 0

    // Views
    private lateinit var stepIndicator: TextView
    private lateinit var stepTitle: TextView
    private lateinit var stepDesc: TextView
    private lateinit var btnAction: Button
    private lateinit var btnSkip: TextView
    private lateinit var inputContainer: LinearLayout
    private lateinit var etName: EditText
    private lateinit var seekAge: SeekBar
    private lateinit var tvAge: TextView
    private lateinit var etPin: EditText
    private lateinit var iconStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPrefs.init(applicationContext)

        // If already set up, go to main
        if (AppPrefs.isSetupDone) {
            startMain(); return
        }

        buildUI()
        showStep(0)
    }

    override fun onResume() {
        super.onResume()
        // When user returns from settings, auto-advance if permission granted
        if (currentStep == 2 && isAccessibilityOn()) showStep(3)
        if (currentStep == 3 && Settings.canDrawOverlays(this)) finishSetup()
    }

    private fun buildUI() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 100, 64, 64)
            setBackgroundColor(0xFF1A1033.toInt())
            layoutParams = android.view.ViewGroup.LayoutParams(-1, -1)
        }

        stepIndicator = TextView(this).apply {
            textSize = 12f; setTextColor(0xAAFFFFFF.toInt()); textAlignment = View.TEXT_ALIGNMENT_CENTER
        }
        root.addView(stepIndicator, lp(marginBottom = 16))

        iconStatus = TextView(this).apply {
            textSize = 52f; textAlignment = View.TEXT_ALIGNMENT_CENTER
        }
        root.addView(iconStatus, lp(marginBottom = 16))

        stepTitle = TextView(this).apply {
            textSize = 22f; setTextColor(0xFFFFFFFF.toInt())
            textAlignment = View.TEXT_ALIGNMENT_CENTER; typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        root.addView(stepTitle, lp(marginBottom = 12))

        stepDesc = TextView(this).apply {
            textSize = 14f; setTextColor(0xCCFFFFFF.toInt())
            textAlignment = View.TEXT_ALIGNMENT_CENTER; lineSpacingMultiplier = 1.4f
        }
        root.addView(stepDesc, lp(marginBottom = 28))

        // Input container (name + age + pin shown per step)
        inputContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        root.addView(inputContainer, lp(marginBottom = 20))

        etName = EditText(this).apply {
            hint = "اسم الطفل"; textSize = 16f
            setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0x88FFFFFF.toInt())
            setBackgroundColor(0x22FFFFFF)
            setPadding(24, 20, 24, 20)
        }

        tvAge = TextView(this).apply {
            textSize = 16f; setTextColor(0xFFFFFFFF.toInt()); setPadding(0, 8, 0, 8)
        }
        seekAge = SeekBar(this).apply { max = 14; progress = 4 }
        seekAge.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, p: Int, u: Boolean) {
                val age = p + 4
                val grp = AgeGroup.fromAge(age)
                tvAge.text = "العمر: $age سنوات  •  ${grp.emoji} ${grp.label}"
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        etPin = EditText(this).apply {
            hint = "رمز الوالدين (4 أرقام)"; textSize = 16f
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            maxLines = 1; filters = arrayOf(android.text.InputFilter.LengthFilter(4))
            setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0x88FFFFFF.toInt())
            setBackgroundColor(0x22FFFFFF)
            setPadding(24, 20, 24, 20)
        }

        btnAction = Button(this).apply {
            textSize = 16f; setTextColor(0xFF1A1033.toInt())
            setBackgroundColor(0xFF7C4DFF.toInt())
            setPadding(0, 20, 0, 20)
        }
        root.addView(btnAction, lp(marginBottom = 12))

        btnSkip = TextView(this).apply {
            text = ""; textSize = 13f; setTextColor(0x88FFFFFF.toInt())
            textAlignment = View.TEXT_ALIGNMENT_CENTER; visibility = View.GONE
        }
        root.addView(btnSkip, lp())

        setContentView(root)
    }

    private fun showStep(step: Int) {
        currentStep = step
        inputContainer.removeAllViews()
        inputContainer.visibility = View.GONE
        btnSkip.visibility = View.GONE

        when (step) {
            0 -> {
                stepIndicator.text = "الخطوة 1 من 4"
                iconStatus.text = "👋"
                stepTitle.text = "مرحباً! دعنا نعدّ MathLock"
                stepDesc.text = "أدخل اسم طفلك وعمره — التطبيق سيختار\nمستوى الأسئلة المناسب تلقائياً"
                inputContainer.visibility = View.VISIBLE
                inputContainer.addView(etName, lp(marginBottom = 12))
                val ageLbl = TextView(this).apply {
                    text = "العمر"; textSize = 13f; setTextColor(0xAAFFFFFF.toInt())
                }
                inputContainer.addView(ageLbl, lp(marginBottom = 4))
                inputContainer.addView(tvAge, lp(marginBottom = 4))
                val age = seekAge.progress + 4
                tvAge.text = "العمر: $age سنوات  •  ${AgeGroup.fromAge(age).emoji} ${AgeGroup.fromAge(age).label}"
                inputContainer.addView(seekAge, lp(marginBottom = 0))
                btnAction.text = "التالي ←"
                btnAction.setOnClickListener {
                    val name = etName.text.toString().trim()
                    if (name.isEmpty()) { toast("أدخل اسم الطفل"); return@setOnClickListener }
                    AppPrefs.childName = name
                    AppPrefs.childAge  = seekAge.progress + 4
                    showStep(1)
                }
            }
            1 -> {
                stepIndicator.text = "الخطوة 2 من 4"
                iconStatus.text = "🔐"
                stepTitle.text = "رمز الوالدين"
                stepDesc.text = "أدخل رمزًا سريًا من 4 أرقام\nلا يستطيع طفلك الدخول للإعدادات بدونه"
                inputContainer.visibility = View.VISIBLE
                inputContainer.addView(etPin, lp())
                btnAction.text = "حفظ الرمز ←"
                btnAction.setOnClickListener {
                    val pin = etPin.text.toString().trim()
                    if (pin.length != 4) { toast("الرمز يجب أن يكون 4 أرقام بالضبط"); return@setOnClickListener }
                    AppPrefs.parentPin = pin
                    showStep(2)
                }
                btnSkip.visibility = View.VISIBLE
                btnSkip.text = "استخدام الرمز الافتراضي: 1234"
                btnSkip.setOnClickListener { AppPrefs.parentPin = "1234"; showStep(2) }
            }
            2 -> {
                stepIndicator.text = "الخطوة 3 من 4"
                iconStatus.text = if (isAccessibilityOn()) "✅" else "⚙️"
                stepTitle.text = "خدمة إمكانية الوصول"
                stepDesc.text = "هذه الخدمة تسمح للتطبيق بمعرفة\nأي تطبيق يفتحه طفلك — ثم يوقفه\nبسؤال رياضي قبل السماح بالدخول"
                if (isAccessibilityOn()) {
                    btnAction.text = "ممتاز! التالي ←"
                    btnAction.setOnClickListener { showStep(3) }
                } else {
                    btnAction.text = "فتح إعدادات إمكانية الوصول"
                    btnAction.setOnClickListener {
                        toast("ابحث عن MathLock واضغط عليه ← Allow")
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                }
            }
            3 -> {
                stepIndicator.text = "الخطوة 4 من 4"
                iconStatus.text = if (Settings.canDrawOverlays(this)) "✅" else "🪟"
                stepTitle.text = "الظهور فوق التطبيقات"
                stepDesc.text = "هذا الإذن يسمح لشاشة التمرين\nبالظهور فوق يوتيوب وتيك توك\nوجميع التطبيقات"
                if (Settings.canDrawOverlays(this)) {
                    btnAction.text = "كل شيء جاهز! ابدأ ✓"
                    btnAction.setOnClickListener { finishSetup() }
                } else {
                    btnAction.text = "تفعيل الظهور فوق التطبيقات"
                    btnAction.setOnClickListener {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")))
                    }
                }
            }
        }
    }

    private fun finishSetup() {
        AppPrefs.isSetupDone = true
        AppPrefs.isEnabled   = true
        startMain()
    }

    private fun startMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun isAccessibilityOn(): Boolean {
        val key = "$packageName/.AppMonitorService"
        return try {
            val enabled = Settings.Secure.getString(contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
            enabled.contains(packageName)
        } catch (_: Exception) { false }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun lp(marginBottom: Int = 0) =
        LinearLayout.LayoutParams(-1, -2).also { it.bottomMargin = marginBottom }
}
