package com.planto.domain.recurrence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class RepetitionRuleTest {

	@Test
	fun testDaily() {
		val rule = Daily(1)
		val anchor = LocalDate.of(2026, 3, 2) // Monday
		val cal = CalendarSystem.GREGORIAN

		assertEquals(anchor, rule.nextAfter(anchor.minusDays(1), anchor, cal))
		assertEquals(anchor.plusDays(1), rule.nextAfter(anchor, anchor, cal))
		assertTrue(rule.occursOn(anchor, anchor, cal))
		assertTrue(rule.occursOn(anchor.plusDays(1), anchor, cal))
	}

	@Test
	fun testWeeklyMonWed() {
		val rule = Weekly(1, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
		val anchor = LocalDate.of(2026, 3, 2) // Monday
		val cal = CalendarSystem.GREGORIAN

		// Mon 2026-03-02
		assertEquals(anchor, rule.nextAfter(anchor.minusDays(1), anchor, cal))
		// Next after Mon 2026-03-02 is Wed 2026-03-04
		assertEquals(LocalDate.of(2026, 3, 4), rule.nextAfter(anchor, anchor, cal))
		// Next after Wed 2026-03-04 is Mon 2026-03-09
		assertEquals(LocalDate.of(2026, 3, 9), rule.nextAfter(LocalDate.of(2026, 3, 4), anchor, cal))
	}

	@Test
	fun testJalaliMonthly31Shahrivar() {
		val cal = CalendarSystem.JALALI
		// 31 Shahrivar 1402: gy=2023, gm=9, gd=22
		val anchor = LocalDate.of(2023, 9, 22)
		val rule = Monthly(1)

		// +1 month -> 30 Mehr 1402 (2023-10-22)
		val first = rule.nextAfter(anchor, anchor, cal)
		assertEquals(LocalDate.of(2023, 10, 22), first)

		// +2 months -> 30 Aban 1402 (2023-11-21)
		val second = rule.nextAfter(first!!, anchor, cal)
		assertEquals(LocalDate.of(2023, 11, 21), second)
	}

	@Test
	fun testJalaliYearly30EsfandNonLeap() {
		val cal = CalendarSystem.JALALI
		// 30 Esfand 1399 (leap year, 1399-12-30 -> 2021-03-20)
		val anchor = LocalDate.of(2021, 3, 20)
		val rule = Yearly(1)

		// Next year 1400 is non-leap (30 Esfand -> 29 Esfand 1400 -> 2022-03-20)
		val nextYear = rule.nextAfter(anchor, anchor, cal)
		assertEquals(LocalDate.of(2022, 3, 20), nextYear)
	}
}
