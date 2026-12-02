package com.pranoy.weddingcheck.data

import java.time.Duration
import java.time.LocalTime

/** 다음 예식 시작 이 시간 전까지 다음 촬영 준비를 끝내야 한다. */
const val PREP_LEAD_MINUTES = 90L

/** 예식 시작 후 정리와 이동에 잡는 시간. 준비 마감까지 이만큼이 안 남으면 부족으로 본다. */
const val WRAP_UP_MINUTES = 45L

data class CheckpointTemplate(
    val id: String,
    val offsetMinutes: (floor: Int) -> Int,
    val label: (floor: Int) -> String,
)

val checkpointTemplates = listOf(
    CheckpointTemplate("wake", { -240 }) { "기상" },
    CheckpointTemplate("leave", { -180 }) { "집에서 출발" },
    CheckpointTemplate("arrive", { -90 }) { "대기실 도착 (촬영시작)" },
    CheckpointTemplate("styling", { -45 }) { "연출마감" },
    CheckpointTemplate("ceremony", { 0 }) { floor -> "${floor}층 예식시간" },
    CheckpointTemplate("hallClose", { floor -> if (floor == 5) 65 else 60 }) { floor -> "${floor}층홀 마감" },
)

private val firstCeremonyOnly = setOf("wake", "leave")
private val preShoot = CheckpointTemplate("preShoot", { -90 }) { floor -> "${floor}층 선원판 촬영" }

/** 기상·출발은 맨 왼쪽, 또는 선원판 예식에 둔다. 오렌지는 -150/-90, 선원판은 -240/-180과 선원판 촬영 -90. */
fun checkpointsFor(
    ceremony: Ceremony,
    day: List<Ceremony>,
    marked: Boolean = false,
    line: Boolean = false,
): List<CheckpointTemplate> {
    val earliest = day.minWithOrNull(compareBy({ it.time }, { it.floor }))
    val lead = earliest == null || earliest.key == ceremony.key
    val steps = checkpointTemplates.mapNotNull { step ->
        if (step.id in firstCeremonyOnly && !lead && !line) return@mapNotNull null
        if (step.id == "arrive" && (marked || line)) return@mapNotNull null
        if (marked && step.id == "styling") return@mapNotNull null
        when {
            step.id == "wake" && marked && !line -> step.copy(offsetMinutes = { -150 })
            step.id == "leave" && marked && !line -> step.copy(offsetMinutes = { -90 })
            step.id == "ceremony" && marked && !line ->
                step.copy(label = { floor -> "${floor}층 예식시간 (촬영시작)" })
            else -> step
        }
    }
    if (!line) return steps
    val shoot = preShoot.copy(label = { floor -> "${floor}층 선원판 촬영 (촬영시작)" })
    val at = steps.indexOfFirst { it.id == "leave" }.let { index ->
        if (index >= 0) index + 1 else steps.indexOfFirst { it.id == "ceremony" }.coerceAtLeast(0)
    }
    return steps.toMutableList().apply { add(at, shoot) }
}

/** 원판만이면 예식시간, 그 외(일반·선원판)는 -90분 지점이 촬영시작. */
fun shootStartOffsetMinutes(marked: Boolean, line: Boolean): Int =
    if (marked && !line) 0 else -90

fun hallCloseOffsetMinutes(floor: Int): Int = if (floor == 5) 65 else 60

fun nextCeremony(current: Ceremony, day: List<Ceremony>): Ceremony? {
    val sorted = day.sortedWith(compareBy({ it.time }, { it.floor }))
    val index = sorted.indexOfFirst { it.key == current.key }
    return if (index in 0 until sorted.lastIndex) sorted[index + 1] else null
}

/** 현재 예식 홀 마감 ~ 다음 예식 촬영시작까지의 분. */
fun gapMinutesToNextShoot(
    current: Ceremony,
    next: Ceremony,
    nextMarked: Boolean,
    nextLine: Boolean,
): Long {
    val close = LocalTime.parse(current.time)
        .plusMinutes(hallCloseOffsetMinutes(current.floor).toLong())
    val shoot = LocalTime.parse(next.time)
        .plusMinutes(shootStartOffsetMinutes(nextMarked, nextLine).toLong())
    return Duration.between(close, shoot).toMinutes()
}

fun gapTermText(minutes: Long): String {
    val sign = if (minutes < 0) "-" else ""
    val abs = kotlin.math.abs(minutes)
    val hours = abs / 60
    val mins = abs % 60
    val body = when {
        hours > 0L && mins > 0L -> "${hours}시간${mins}분"
        hours > 0L -> "${hours}시간"
        else -> "${mins}분"
    }
    return "$sign${body}텀"
}

data class GapWarning(
    val shortageMinutes: Long,
    val readyBy: LocalTime,
)

fun firstGapWarning(ceremonies: List<Ceremony>): GapWarning? {
    val sorted = ceremonies.sortedWith(compareBy({ it.time }, { it.floor }))
    for (index in 0 until sorted.lastIndex) {
        val current = LocalTime.parse(sorted[index].time)
        val next = LocalTime.parse(sorted[index + 1].time)
        if (!next.isAfter(current)) continue
        val readyBy = next.minusMinutes(PREP_LEAD_MINUTES)
        val available = Duration.between(current, readyBy).toMinutes()
        val shortage = WRAP_UP_MINUTES - available
        if (shortage > 0) {
            return GapWarning(shortageMinutes = shortage, readyBy = readyBy)
        }
    }
    return null
}

fun warningText(warning: GapWarning): String {
    val ready = "${warning.readyBy.hour}시%02d분".format(warning.readyBy.minute)
    return "시간 부족 ${warning.shortageMinutes}분 / ${ready}까지 다음 촬영준비 완료"
}

fun formatClock(time: LocalTime): String = "%02d:%02d".format(time.hour, time.minute)

fun formatOffset(minutes: Int): String = if (minutes > 0) "+${minutes}분" else "${minutes}분"
