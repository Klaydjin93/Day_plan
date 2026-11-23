package app.dayplan.nutrition.domain

import app.dayplan.model.Nutrition

/**
 * Зона факта относительно цели — по ней красится прогресс-бар.
 * BELOW — недобор больше 10 % (серый), WARN — отклонение 5–10 % в любую сторону (жёлтый),
 * OK — в пределах ±5 % (зелёный), OVER — перебор больше 10 % (красный).
 */
enum class Zone { BELOW, WARN, OK, OVER }

/** Одна цель дня — просто число. Смысл «минимум / коридор / потолок» не используется (решение 23.11.2026). */
data class Goal(val value: Double) {

    /** Отклонение факта от цели в процентах: −12 — недобор 12 %, +3 — перебор 3 %. */
    fun deviationPct(actual: Double): Double = if (value <= 0) 0.0 else (actual - value) / value * 100

    fun zone(actual: Double): Zone {
        val d = deviationPct(actual)
        return when {
            d < -NEAR_PCT -> Zone.BELOW
            d > NEAR_PCT -> Zone.OVER
            d < -OK_PCT || d > OK_PCT -> Zone.WARN
            else -> Zone.OK
        }
    }

    companion object {
        const val OK_PCT = 5.0
        const val NEAR_PCT = 10.0
    }
}

data class DayGoals(
    val kcal: Goal,
    val protein: Goal,
    val fat: Goal,
    val carbs: Goal,
)

object GoalsMapper {
    /** Цели дня из плана. Поле targets в плане (смысл целей) читается, но больше не используется. */
    fun from(n: Nutrition) = DayGoals(
        kcal = Goal(n.kcal.toDouble()),
        protein = Goal(n.proteinG.toDouble()),
        fat = Goal(n.fatG.toDouble()),
        carbs = Goal(n.carbsG.toDouble()),
    )
}
