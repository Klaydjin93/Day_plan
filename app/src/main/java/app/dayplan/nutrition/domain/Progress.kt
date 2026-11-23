package app.dayplan.nutrition.domain

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Геометрия полосы цели, доли от 0 до 1. Правый край шкалы — цель +10 %:
 * всё, что дальше, уже красное, и полоса просто упирается в край.
 */
data class BarGeometry(
    val fill: Float,
    val marker: Float,
    /** Зелёный коридор ±5 % вокруг цели. */
    val corridorStart: Float,
    val corridorEnd: Float,
    val zone: Zone,
)

fun Goal.bar(actual: Double): BarGeometry {
    val scaleMax = (value * (1 + Goal.NEAR_PCT / 100)).coerceAtLeast(1e-9)
    fun frac(x: Double) = (x / scaleMax).toFloat().coerceIn(0f, 1f)
    return BarGeometry(
        fill = frac(actual),
        marker = frac(value),
        corridorStart = frac(value * (1 - Goal.OK_PCT / 100)),
        corridorEnd = frac(value * (1 + Goal.OK_PCT / 100)),
        zone = zone(actual),
    )
}

/** Подпись под полосой: сколько осталось или насколько вышли за цель. */
fun Goal.remainder(actual: Double, unit: String): String {
    fun n(x: Double) = "${abs(x).roundToInt()} $unit"
    val diff = actual - value
    return when (zone(actual)) {
        Zone.BELOW -> "осталось ${n(diff)}"
        Zone.WARN -> if (diff < 0) "почти, осталось ${n(diff)}" else "чуть сверх цели, +${n(diff)}"
        Zone.OK -> "в цели"
        Zone.OVER -> "сверх цели +${n(diff)}"
    }
}

/** Значение цели для подписи. */
fun Goal.label(): String = value.roundToInt().toString()
