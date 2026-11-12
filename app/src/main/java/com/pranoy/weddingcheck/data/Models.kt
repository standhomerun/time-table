package com.pranoy.weddingcheck.data

data class Ceremony(
    val floor: Int,
    val time: String,
    val memo: String = "",
    val photoUris: List<String> = emptyList(),
) {
    val key: String get() = "$floor@$time"
}

data class DaySchedule(
    val selected: List<Ceremony>,
    val focusedKey: String?,
    val pickerExpanded: Boolean = true,
    val markedKeys: Set<String> = emptySet(),
    val lineKeys: Set<String> = emptySet(),
) {
    val focused: Ceremony?
        get() = selected.firstOrNull { it.key == focusedKey } ?: selected.firstOrNull()

    companion object {
        fun sample(): DaySchedule {
            val items = listOf(
                Ceremony(
                    floor = 5,
                    time = "10:30",
                    memo = "조금 일찍도착할것,\n신부 예민한편.",
                ),
                Ceremony(floor = 7, time = "12:20"),
                Ceremony(floor = 5, time = "14:10"),
            )
            return DaySchedule(
                selected = items,
                focusedKey = items.first().key,
            )
        }
    }
}
