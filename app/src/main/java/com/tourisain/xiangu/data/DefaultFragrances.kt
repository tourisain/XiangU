package com.tourisain.xiangu.data

import android.content.Context
import java.io.File

/**
 * Ten launch records: five modern classics and five niche signatures.
 * They are only inserted once; deleting them never makes the archive refill.
 */
object DefaultFragrances {
    fun create(context: Context, now: Long = System.currentTimeMillis()): List<Fragrance> {
        val entries = listOf(
            Seed(
                name = "N°5",
                year = 1921,
                asset = "defaults/no5.jpg",
                house = "CHANEL",
                family = "醛花香",
                concentration = "EDP",
                sizeMl = 100,
                notes = "醛、橙花、依兰、五月玫瑰、茉莉、鸢尾、檀香、香草",
                review = "醛香与花束的经典结构，克制而永恒。",
                rating = 5
            ),
            Seed(
                name = "J’adore",
                year = 1999,
                asset = "defaults/jadore.jpg",
                house = "DIOR",
                family = "花果香",
                concentration = "EDP",
                sizeMl = 100,
                notes = "佛手柑、曼陀罗、依兰、大马士革玫瑰、茉莉、晚香玉、檀香、麝香",
                review = "金色花束，明亮、饱满，适合盛装时刻。",
                rating = 5
            ),
            Seed(
                name = "Shalimar",
                year = 1925,
                asset = "defaults/shalimar.jpg",
                house = "GUERLAIN",
                family = "东方琥珀",
                concentration = "EDP",
                sizeMl = 90,
                notes = "佛手柑、柠檬、鸢尾、茉莉、玫瑰、香草、零陵香豆、焚香、皮革",
                review = "香草与皮革的东方余温，像旧时代的客厅。",
                rating = 5
            ),
            Seed(
                name = "Terre d’Hermès",
                year = 2006,
                asset = "defaults/terre.jpg",
                house = "HERMÈS",
                family = "木质柑橘",
                concentration = "EDT",
                sizeMl = 100,
                notes = "橙、葡萄柚、胡椒、天竺葵、雪松、香根草、安息香、广藿香",
                review = "矿石般的柑橘与木质，干净、克制。",
                rating = 5
            ),
            Seed(
                name = "Aventus",
                year = 2010,
                asset = "defaults/aventus.jpg",
                house = "CREED",
                family = "果香木质",
                concentration = "EDP",
                sizeMl = 100,
                notes = "菠萝、黑加仑、苹果、佛手柑、桦木、广藿香、茉莉、麝香、橡苔、香草",
                review = "菠萝与桦木的开场，锋利而有力量。",
                rating = 5
            ),
            Seed(
                name = "Santal 33",
                year = 2011,
                asset = "defaults/santal.jpg",
                house = "LE LABO",
                family = "木质",
                concentration = "EDP",
                sizeMl = 100,
                notes = "豆蔻、鸢尾、紫罗兰、檀香、雪松、皮革、麝香、琥珀",
                review = "檀木、皮革与鸢尾，干燥而安静。",
                rating = 5
            ),
            Seed(
                name = "Gypsy Water",
                year = 2006,
                asset = "defaults/gypsy.jpg",
                house = "BYREDO",
                family = "木质芳香",
                concentration = "EDP",
                sizeMl = 100,
                notes = "佛手柑、柠檬、胡椒、杜松、焚香、松针、鸢尾、琥珀、香草、檀香",
                review = "杜松与焚香的清冷木质，带一点自由感。",
                rating = 4
            ),
            Seed(
                name = "Philosykos",
                year = 1996,
                asset = "defaults/philosykos.jpg",
                house = "DIPTYQUE",
                family = "木质绿意",
                concentration = "EDT",
                sizeMl = 100,
                notes = "无花果叶、无花果、无花果树汁、雪松、白麝香",
                review = "无花果叶的青绿与奶香，夏天最安静的一支。",
                rating = 5
            ),
            Seed(
                name = "Baccarat Rouge 540",
                year = 2014,
                asset = "defaults/br540.jpg",
                house = "MAISON FRANCIS KURKDJIAN",
                family = "琥珀花香",
                concentration = "EDP",
                sizeMl = 70,
                notes = "藏红花、茉莉、龙涎香、琥珀木、冷杉树脂、雪松",
                review = "藏红花、龙涎与雪松，甜咸交错的空气感。",
                rating = 5
            ),
            Seed(
                name = "Interlude Man",
                year = 2012,
                asset = "defaults/interlude.jpg",
                house = "AMOUAGE",
                family = "东方木质",
                concentration = "EDP",
                sizeMl = 100,
                notes = "牛至、乳香、琥珀、劳丹脂、皮革、沉香、广藿香、檀香、麝香",
                review = "牛至与乳香的重磅东方，深色、庄严。",
                rating = 4
            )
        )

        return entries.mapIndexed { index, seed ->
            val id = now + index
            val imagePath = FragranceImageStore.installAsset(context, seed.asset, id)
            Fragrance(
                id = id,
                name = seed.name,
                house = seed.house,
                family = seed.family,
                concentration = seed.concentration,
                sizeMl = seed.sizeMl,
                notes = seed.notes,
                review = seed.review,
                rating = seed.rating,
                year = seed.year,
                createdAt = now - index,
                imagePath = imagePath,
                imageTone = if (imagePath.isBlank()) 0 else FragranceImageStore.toneOfFile(imagePath)
            )
        }
    }

    /** Repairs image-less default records created by older versions. */
    fun attachMissingImages(context: Context, items: List<Fragrance>): List<Fragrance> {
        val assets = createSeeds().associateBy {
            it.name.trim().lowercase() to it.house.trim().lowercase()
        }
        var changed = false
        val updated = items.map { fragrance ->
            val key = fragrance.name.trim().lowercase() to fragrance.house.trim().lowercase()
            val seed = assets[key] ?: return@map fragrance
            var result = fragrance
            if (result.imagePath.isBlank() || !File(result.imagePath).exists()) {
                val path = FragranceImageStore.installAsset(context, seed.asset, result.id)
                if (path.isNotBlank()) {
                    result = result.copy(
                        imagePath = path,
                        imageTone = FragranceImageStore.toneOfFile(path)
                    )
                }
            }
            if (result.year == 0 && seed.year > 0) {
                result = result.copy(year = seed.year)
            }
            if (result != fragrance) changed = true
            result
        }
        return if (changed) updated else items
    }

    private fun createSeeds() = listOf(
        Seed("N°5", "CHANEL", "defaults/no5.jpg", year = 1921),
        Seed("J’adore", "DIOR", "defaults/jadore.jpg", year = 1999),
        Seed("Shalimar", "GUERLAIN", "defaults/shalimar.jpg", year = 1925),
        Seed("Terre d’Hermès", "HERMÈS", "defaults/terre.jpg", year = 2006),
        Seed("Aventus", "CREED", "defaults/aventus.jpg", year = 2010),
        Seed("Santal 33", "LE LABO", "defaults/santal.jpg", year = 2011),
        Seed("Gypsy Water", "BYREDO", "defaults/gypsy.jpg", year = 2006),
        Seed("Philosykos", "DIPTYQUE", "defaults/philosykos.jpg", year = 1996),
        Seed("Baccarat Rouge 540", "MAISON FRANCIS KURKDJIAN", "defaults/br540.jpg", year = 2014),
        Seed("Interlude Man", "AMOUAGE", "defaults/interlude.jpg", year = 2012)
    )

    private data class Seed(
        val name: String,
        val house: String,
        val asset: String = "",
        val family: String = "",
        val concentration: String = "",
        val sizeMl: Int = 0,
        val notes: String = "",
        val review: String = "",
        val rating: Int = 0,
        val year: Int = 0
    )
}
