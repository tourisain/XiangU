package com.tourisain.xiangu.data

data class Fragrance(
    val id: Long,
    val name: String,
    val house: String = "",
    val family: String = "",
    val concentration: String = "",
    val sizeMl: Int = 0,
    val year: Int = 0,
    val notes: String = "",
    val description: String = "",
    val review: String = "",
    val rating: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val imagePath: String = "",
    val imageTone: Int = 0
) {
    val subtitle: String
        get() = listOf(house, family).filter { it.isNotBlank() }.joinToString("  ·  ")

    val detailMeta: String
        get() = listOf(
            concentration.trim().uppercase().takeIf { it.isNotBlank() },
            sizeMl.takeIf { it > 0 }?.let { "$it ML" },
            year.takeIf { it in 1900..2100 }?.toString()
        ).filterNotNull().joinToString("   ·   ")
}

enum class SortOrder(val label: String, val storageKey: String) {
    RECENT("最近", "recent"),
    NAME("名称", "name"),
    HOUSE("品牌", "house");

    companion object {
        fun fromStorage(value: String?): SortOrder =
            entries.firstOrNull { it.storageKey == value } ?: RECENT
    }
}

fun List<Fragrance>.sortedBy(order: SortOrder): List<Fragrance> = when (order) {
    SortOrder.RECENT -> sortedByDescending { it.createdAt }
    SortOrder.NAME -> sortedBy { it.name.lowercase() }
    SortOrder.HOUSE -> sortedWith(compareBy({ it.house.lowercase() }, { it.name.lowercase() }))
}
