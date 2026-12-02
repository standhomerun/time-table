package com.pranoy.weddingcheck

import com.pranoy.weddingcheck.data.Ceremony
import com.pranoy.weddingcheck.data.checkpointTemplates
import com.pranoy.weddingcheck.data.checkpointsFor
import com.pranoy.weddingcheck.data.firstGapWarning
import com.pranoy.weddingcheck.data.gapMinutesToNextShoot
import com.pranoy.weddingcheck.data.gapTermText
import com.pranoy.weddingcheck.data.nextCeremony
import com.pranoy.weddingcheck.data.shootStartOffsetMinutes
import com.pranoy.weddingcheck.data.warningText
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleRulesTest {
    @Test
    fun referenceDayIsShortByTwentyFiveMinutes() {
        val warning = firstGapWarning(
            listOf(
                Ceremony(floor = 5, time = "10:30"),
                Ceremony(floor = 7, time = "12:20"),
                Ceremony(floor = 5, time = "14:10"),
            ),
        )
        assertEquals(25L, warning?.shortageMinutes)
        assertEquals(LocalTime.of(10, 50), warning?.readyBy)
        assertEquals("시간 부족 25분 / 10시50분까지 다음 촬영준비 완료", warningText(warning!!))
    }

    @Test
    fun fifthFloorHallClosesSixtyFiveMinutesLater() {
        val close = checkpointTemplates.first { it.id == "hallClose" }
        assertEquals(65, close.offsetMinutes(5))
        assertEquals(60, close.offsetMinutes(7))
    }

    @Test
    fun wakeAndLeaveOnlyOnEarliestCeremony() {
        val day = listOf(
            Ceremony(floor = 7, time = "11:00"),
            Ceremony(floor = 5, time = "11:30"),
            Ceremony(floor = 5, time = "12:50"),
        )
        val firstOrange = checkpointsFor(day[0], day, marked = true)
        val firstPlain = checkpointsFor(day[0], day, marked = false)
        val laterOrange = checkpointsFor(day[2], day, marked = true).map { it.id }
        val laterPlain = checkpointsFor(day[2], day, marked = false).map { it.id }
        assertEquals(listOf("wake", "leave", "ceremony", "hallClose"), firstOrange.map { it.id })
        assertEquals(-150, firstOrange.first { it.id == "wake" }.offsetMinutes(7))
        assertEquals(-90, firstOrange.first { it.id == "leave" }.offsetMinutes(7))
        assertEquals("7층 예식시간 (촬영시작)", firstOrange.first { it.id == "ceremony" }.label(7))
        assertEquals(listOf("wake", "leave", "arrive", "styling", "ceremony", "hallClose"), firstPlain.map { it.id })
        assertEquals(-240, firstPlain.first { it.id == "wake" }.offsetMinutes(7))
        assertEquals(-180, firstPlain.first { it.id == "leave" }.offsetMinutes(7))
        assertEquals("대기실 도착 (촬영시작)", firstPlain.first { it.id == "arrive" }.label(7))
        assertEquals("7층 예식시간", firstPlain.first { it.id == "ceremony" }.label(7))
        assertEquals(listOf("ceremony", "hallClose"), laterOrange)
        assertEquals(listOf("arrive", "styling", "ceremony", "hallClose"), laterPlain)
    }

    @Test
    fun sameClockKeepsWakeOnLeftmostFloor() {
        val day = listOf(
            Ceremony(floor = 7, time = "12:20"),
            Ceremony(floor = 5, time = "12:20"),
        )
        assertEquals("wake", checkpointsFor(Ceremony(floor = 5, time = "12:20"), day, marked = true).first().id)
        assertEquals("arrive", checkpointsFor(Ceremony(floor = 7, time = "12:20"), day).first().id)
    }

    @Test
    fun orangeCeremonyHidesArrivalAndStyling() {
        val day = listOf(
            Ceremony(floor = 5, time = "11:30"),
            Ceremony(floor = 5, time = "12:50"),
        )
        val orange = checkpointsFor(day[1], day, marked = true).map { it.id }
        val plain = checkpointsFor(day[0], day, marked = false).map { it.id }
        assertEquals(listOf("ceremony", "hallClose"), orange)
        assertEquals(listOf("wake", "leave", "arrive", "styling", "ceremony", "hallClose"), plain)
    }

    @Test
    fun lineCeremonyUsesMorningOffsetsAndAddsPreShoot() {
        val day = listOf(
            Ceremony(floor = 5, time = "10:30"),
            Ceremony(floor = 7, time = "11:00"),
        )
        val lined = checkpointsFor(day[0], day, marked = true, line = true)
        val later = checkpointsFor(day[1], day, marked = false, line = true)
        assertEquals(listOf("wake", "leave", "preShoot", "ceremony", "hallClose"), lined.map { it.id })
        assertEquals(-240, lined.first { it.id == "wake" }.offsetMinutes(5))
        assertEquals(-180, lined.first { it.id == "leave" }.offsetMinutes(5))
        assertEquals(-90, lined.first { it.id == "preShoot" }.offsetMinutes(5))
        assertEquals("5층 선원판 촬영 (촬영시작)", lined.first { it.id == "preShoot" }.label(5))
        assertEquals("5층 예식시간", lined.first { it.id == "ceremony" }.label(5))
        assertEquals(listOf("wake", "leave", "preShoot", "styling", "ceremony", "hallClose"), later.map { it.id })
        assertEquals("7층 선원판 촬영 (촬영시작)", later.first { it.id == "preShoot" }.label(7))
    }

    @Test
    fun wideGapHasNoWarning() {
        val warning = firstGapWarning(
            listOf(
                Ceremony(floor = 5, time = "10:30"),
                Ceremony(floor = 5, time = "15:30"),
            ),
        )
        assertNull(warning)
    }

    @Test
    fun gapUsesHallCloseAndNextShootStart() {
        val current = Ceremony(floor = 5, time = "10:30")
        val next = Ceremony(floor = 5, time = "12:50")
        val day = listOf(current, next)
        assertEquals(next, nextCeremony(current, day))
        assertEquals(0, shootStartOffsetMinutes(marked = true, line = false))
        // 10:30 + 65 = 11:35 홀마감, 다음 원판만 촬영시작 12:50 → 75분
        assertEquals(75L, gapMinutesToNextShoot(current, next, nextMarked = true, nextLine = false))
        // 다음 일반/선원판 촬영시작 11:20 → -15분
        assertEquals(-15L, gapMinutesToNextShoot(current, next, nextMarked = false, nextLine = false))
        assertEquals(-15L, gapMinutesToNextShoot(current, next, nextMarked = true, nextLine = true))
        assertEquals("1시간15분텀", gapTermText(75))
        assertEquals("2시간50분텀", gapTermText(170))
        assertEquals("45분텀", gapTermText(45))
    }
}
