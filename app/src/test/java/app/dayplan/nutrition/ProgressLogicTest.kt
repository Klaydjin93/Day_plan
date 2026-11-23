package app.dayplan.nutrition

import app.dayplan.nutrition.domain.Goal
import app.dayplan.nutrition.domain.WeightPoint
import app.dayplan.nutrition.domain.Weights
import app.dayplan.nutrition.domain.Zone
import app.dayplan.nutrition.domain.bar
import app.dayplan.nutrition.domain.label
import app.dayplan.nutrition.domain.parseDecimal
import app.dayplan.nutrition.domain.remainder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProgressLogicTest {

    private val kcal = Goal(2200.0)
    private val fat = Goal(60.0)

    @Test
    fun barScaleEndsAtPlusTenPercent() {
        val k = kcal.bar(2200.0)
        assertEquals(1f / 1.1f, k.marker, 1e-4f)
        assertEquals(0.95f / 1.1f, k.corridorStart, 1e-4f)
        assertEquals(1.05f / 1.1f, k.corridorEnd, 1e-4f)
        assertEquals(1f / 1.1f, k.fill, 1e-4f)
        assertEquals(Zone.OK, k.zone)
        assertEquals(1f, kcal.bar(3000.0).fill, 0f)
        assertEquals(Zone.OVER, kcal.bar(3000.0).zone)
        assertEquals(0f, kcal.bar(0.0).fill, 0f)
    }

    @Test
    fun remainderTexts() {
        assertEquals("осталось 640 ккал", kcal.remainder(1560.0, "ккал"))
        assertEquals("почти, осталось 160 ккал", kcal.remainder(2040.0, "ккал"))
        assertEquals("в цели", kcal.remainder(2250.0, "ккал"))
        assertEquals("чуть сверх цели, +5 г", fat.remainder(65.0, "г"))
        assertEquals("сверх цели +10 г", fat.remainder(70.0, "г"))
    }

    @Test
    fun labels() {
        assertEquals("2200", kcal.label())
        assertEquals("60", fat.label())
    }

    @Test
    fun weightAverages() {
        val d = LocalDate.parse("2026-11-22")
        val pts = listOf(
            WeightPoint(d.minusDays(9), 90.0), // вне 7 дней
            WeightPoint(d.minusDays(6), 82.0),
            WeightPoint(d.minusDays(3), 82.4),
            WeightPoint(d, 82.2),
        )
        val r = Weights.rolling7(pts, d)
        assertEquals(3, r.count)
        assertEquals(82.2, r.kg!!, 1e-9)
        assertFalse(r.thin)
        val w = Weights.week(pts, LocalDate.parse("2026-11-16"))
        assertEquals(LocalDate.parse("2026-11-22"), w.to)
        assertEquals(3, w.count)
        val empty = Weights.rolling7(emptyList(), d)
        assertNull(empty.kg)
        assertTrue(empty.thin)
    }

    @Test
    fun decimalsFromPhoneKeyboard() {
        assertEquals(82.4, parseDecimal("82,4")!!, 0.0)
        assertEquals(1000.0, parseDecimal(" 1 000 ")!!, 0.0)
        assertNull(parseDecimal("abc"))
        assertNull(parseDecimal(""))
    }
}
