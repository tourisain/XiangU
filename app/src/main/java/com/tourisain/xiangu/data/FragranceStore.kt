package com.tourisain.xiangu.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class FragranceStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext
        .getSharedPreferences("xiangu.collection", Context.MODE_PRIVATE)

    fun load(): List<Fragrance> {
        val raw = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    fromJson(item)?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    /** Adds the ten launch records once, including for existing installs. */
    fun seedDefaultsIfNeeded(existing: List<Fragrance>): List<Fragrance> {
        var current = existing
        if (!prefs.getBoolean(KEY_DEFAULTS_SEEDED, false)) {
            val known = existing.map {
                it.name.trim().lowercase() to it.house.trim().lowercase()
            }.toSet()
            val missing = DefaultFragrances.create(appContext).filterNot {
                (it.name.trim().lowercase() to it.house.trim().lowercase()) in known
            }
            current = existing + missing
            save(current)
            prefs.edit().putBoolean(KEY_DEFAULTS_SEEDED, true).commit()
        }
        val repaired = DefaultFragrances.attachMissingImages(appContext, current)
        if (repaired != current) save(repaired)
        return repaired
    }

    fun save(items: List<Fragrance>) {
        val array = JSONArray()
        items.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_ITEMS, array.toString()).commit()
    }

    var sortOrder: SortOrder
        get() = SortOrder.fromStorage(prefs.getString(KEY_SORT, null))
        set(value) {
            prefs.edit().putString(KEY_SORT, value.storageKey).apply()
        }

    fun clear() {
        prefs.edit().remove(KEY_ITEMS).apply()
    }

    private fun Fragrance.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("house", house)
        put("family", family)
        put("concentration", concentration)
        put("sizeMl", sizeMl)
        put("year", year)
        put("notes", notes)
        put("description", description)
        put("review", review)
        put("rating", rating)
        put("createdAt", createdAt)
        put("imagePath", imagePath)
        put("imageTone", imageTone)
    }

    private fun fromJson(json: JSONObject): Fragrance? {
        val name = json.optString("name").trim()
        if (name.isEmpty()) return null
        return Fragrance(
            id = json.optLong("id", System.currentTimeMillis()),
            name = name,
            house = json.optString("house"),
            family = json.optString("family"),
            concentration = json.optString("concentration"),
            sizeMl = json.optInt("sizeMl", 0).coerceAtLeast(0),
            year = json.optInt("year", 0).coerceIn(0, 2100),
            notes = json.optString("notes"),
            description = json.optString("description"),
            review = json.optString("review"),
            rating = json.optInt("rating", 0).coerceIn(0, 5),
            createdAt = json.optLong("createdAt", System.currentTimeMillis()),
            imagePath = json.optString("imagePath"),
            imageTone = json.optInt("imageTone", 0)
        )
    }

    private companion object {
        const val KEY_ITEMS = "items"
        const val KEY_SORT = "sort"
        const val KEY_DEFAULTS_SEEDED = "defaults_seeded_v1"
    }
}
