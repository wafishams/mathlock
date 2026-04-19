package com.mathlock.kids

import kotlin.random.Random

data class MathQuestion(
    val display: String,      // "7 + 5 = ?"
    val answer: Int,
    val ageGroup: AgeGroup,
    val emoji: String,        // decorative emoji
    val colorHex: String      // card accent color
)

enum class AgeGroup(val label: String, val emoji: String, val range: IntRange) {
    TINY("4 - 6 سنوات", "🐣", 4..6),
    JUNIOR("7 - 9 سنوات", "🦊", 7..9),
    MIDDLE("10 - 12 سنة", "🚀", 10..12),
    TEEN("13+ سنة", "🧠", 13..20);

    companion object {
        fun fromAge(age: Int) = values().firstOrNull { age in it.range } ?: MIDDLE
    }
}

object MathGenerator {

    private val emojiPool = listOf("⭐", "🌟", "🎯", "🏆", "🎮", "🎲", "🎪", "🌈", "🦋", "🐬")
    private val colors = listOf("#FF7043", "#7C4DFF", "#00BCD4", "#43A047", "#E91E63", "#FF8F00")

    fun generate(age: Int): MathQuestion {
        val group = AgeGroup.fromAge(age)
        val emoji = emojiPool.random()
        val color = colors.random()
        return when (group) {
            AgeGroup.TINY   -> generateTiny(group, emoji, color)
            AgeGroup.JUNIOR -> generateJunior(group, emoji, color)
            AgeGroup.MIDDLE -> generateMiddle(group, emoji, color)
            AgeGroup.TEEN   -> generateTeen(group, emoji, color)
        }
    }

    // ── 4-6 years: count up to 10, only + ──────────────────────────
    private fun generateTiny(g: AgeGroup, e: String, c: String): MathQuestion {
        val a = Random.nextInt(1, 6)
        val b = Random.nextInt(1, 6 - a + 1)
        val visual = buildVisualQuestion(a, b)
        return MathQuestion("$visual\n$a + $b = ?", a + b, g, e, c)
    }

    /** Build a simple visual like "🍎🍎 + 🍎 = ?" for young kids */
    private fun buildVisualQuestion(a: Int, b: Int): String {
        val fruits = listOf("🍎", "🌟", "🍕", "⚽", "🐱")
        val f = fruits.random()
        return f.repeat(a) + "  +  " + f.repeat(b)
    }

    // ── 7-9 years: + and - up to 50, intro × (2, 5, 10) ──────────
    private fun generateJunior(g: AgeGroup, e: String, c: String): MathQuestion {
        val type = Random.nextInt(3)
        return when (type) {
            0 -> { // addition up to 50
                val a = Random.nextInt(5, 30)
                val b = Random.nextInt(5, 50 - a)
                MathQuestion("$a + $b = ?", a + b, g, e, c)
            }
            1 -> { // subtraction, positive result
                val a = Random.nextInt(15, 50)
                val b = Random.nextInt(5, a)
                MathQuestion("$a - $b = ?", a - b, g, e, c)
            }
            else -> { // × table 2, 5, 10
                val tables = listOf(2, 5, 10)
                val t = tables.random()
                val b = Random.nextInt(2, 10)
                MathQuestion("$t × $b = ?", t * b, g, e, c)
            }
        }
    }

    // ── 10-12 years: full multiplication, division ─────────────────
    private fun generateMiddle(g: AgeGroup, e: String, c: String): MathQuestion {
        val type = Random.nextInt(4)
        return when (type) {
            0 -> { // addition up to 200
                val a = Random.nextInt(20, 120)
                val b = Random.nextInt(20, 100)
                MathQuestion("$a + $b = ?", a + b, g, e, c)
            }
            1 -> { // subtraction up to 200
                val a = Random.nextInt(50, 200)
                val b = Random.nextInt(10, a)
                MathQuestion("$a - $b = ?", a - b, g, e, c)
            }
            2 -> { // full multiplication table
                val a = Random.nextInt(3, 13)
                val b = Random.nextInt(3, 13)
                MathQuestion("$a × $b = ?", a * b, g, e, c)
            }
            else -> { // exact division
                val answer = Random.nextInt(3, 13)
                val divisor = Random.nextInt(2, 10)
                val dividend = answer * divisor
                MathQuestion("$dividend ÷ $divisor = ?", answer, g, e, c)
            }
        }
    }

    // ── 13+ years: mixed, squares, two-step ───────────────────────
    private fun generateTeen(g: AgeGroup, e: String, c: String): MathQuestion {
        val type = Random.nextInt(5)
        return when (type) {
            0 -> { // large addition
                val a = Random.nextInt(100, 500)
                val b = Random.nextInt(100, 500)
                MathQuestion("$a + $b = ?", a + b, g, e, c)
            }
            1 -> { // multiplication
                val a = Random.nextInt(6, 20)
                val b = Random.nextInt(6, 20)
                MathQuestion("$a × $b = ?", a * b, g, e, c)
            }
            2 -> { // square numbers
                val a = Random.nextInt(2, 13)
                MathQuestion("$a² = ?", a * a, g, e, c)
            }
            3 -> { // two-step: a × b + c
                val a = Random.nextInt(2, 10)
                val b = Random.nextInt(2, 10)
                val c2 = Random.nextInt(1, 15)
                MathQuestion("$a × $b + $c2 = ?", a * b + c2, g, e, c)
            }
            else -> { // percentage of round number
                val pcts = listOf(10, 20, 25, 50)
                val pct = pcts.random()
                val num = Random.nextInt(2, 20) * 10
                val ans = (num * pct) / 100
                MathQuestion("$pct% من $num = ?", ans, g, e, c)
            }
        }
    }

    /** Encouraging message on correct answer */
    fun getSuccessMessage(streak: Int): String = when {
        streak >= 10 -> listOf("أنت عبقري! 🧠", "رائع جداً! 🏆", "لا يُصدق! 🌟").random()
        streak >= 5  -> listOf("ممتاز! استمر! 🚀", "رهيب! ⭐", "أحسنت! 🎯").random()
        else         -> listOf("صحيح! 🎉", "أحسنت! 👏", "ممتاز! ⭐", "رائع! 🌈").random()
    }

    fun getWrongMessage(): String =
        listOf("حاول مرة أخرى! 💪", "قريب! فكّر أكثر 🤔", "لا تستسلم! 😊").random()
}
