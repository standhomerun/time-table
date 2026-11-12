package com.pranoy.weddingcheck.data

object VenueCatalog {
    data class Floor(val number: Int, val times: List<String>)

    val floors = listOf(
        Floor(
            number = 5,
            times = listOf("10:30", "11:30", "12:50", "14:10", "15:30", "16:50", "18:10", "19:30"),
        ),
        Floor(
            number = 7,
            times = listOf("10:00", "11:00", "12:20", "13:40", "15:00", "16:20", "17:40", "19:00"),
        ),
    )
}
