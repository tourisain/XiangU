package com.tourisain.xiangu.data

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer
import java.util.Locale

data class PerfumeDetails(
    val name: String = "",
    val brand: String = "",
    val family: String = "",
    val concentration: String = "",
    val sizeMl: Int = 0,
    val notes: String = "",
    val description: String = "",
    val year: Int = 0
)

/**
 * Reads the selected product page and pulls the useful archive fields out of
 * JSON-LD, OpenGraph and the visible copy. Pages behind a challenge or without
 * usable data simply return the query fallback; they never invent facts.
 */
object PerfumeInfoFetcher {
    private const val UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    suspend fun fetch(
        pageUrl: String,
        fallbackTitle: String,
        fallbackQuery: String,
        fallbackDescription: String = ""
    ): PerfumeDetails = withContext(Dispatchers.IO) {
        val url = httpsUrl(pageUrl)
        val fallback = buildFallback(url, fallbackTitle, fallbackQuery, fallbackDescription)
        if (url.isBlank()) return@withContext fallback

        runCatching {
            val html = readPage(url)
            if (html.isBlank() || html.contains("Just a moment...") ||
                html.contains("cf-browser-verification")
            ) {
                return@runCatching fallback
            }

            val json = extractProduct(html)
            val og = metaMap(html)
            val pageTitle = cleanTitle(
                og["og:title"].orEmpty().ifBlank {
                    Regex(
                        "<title[^>]*>(.*?)</title>",
                        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
                    ).find(html)?.groupValues?.get(1)?.let(::plainText).orEmpty()
                }
            )
            val description = cleanDescription(
                json?.optString("description").orEmpty().ifBlank {
                    og["og:description"].orEmpty().ifBlank { og["description"].orEmpty() }
                }
            )
            val visible = plainText(html).take(120_000)
            val notes = extractNotes("$pageTitle $description $fallbackDescription $visible")
            val concentration = extractConcentration("$pageTitle $description $fallbackTitle")
            val sizeMl = extractSize("$pageTitle $description $fallbackTitle $visible")
            val year = extractYear(json, "$pageTitle $description $fallbackTitle")
            val brand = brandFrom(json, og, url)
                .ifBlank { detectBrand("$fallbackQuery $fallbackTitle $description") }
            val name = cleanTitle(json?.optString("name").orEmpty().ifBlank { pageTitle })
                .takeIf { it.length in 2..80 && !it.equals("home", ignoreCase = true) }
                .orEmpty()

            PerfumeDetails(
                name = name,
                brand = brand,
                family = inferFamily("$pageTitle $description $visible"),
                concentration = concentration,
                sizeMl = sizeMl,
                notes = notes,
                description = description,
                year = year
            ).merge(fallback)
        }.getOrElse { fallback }
    }

    private fun buildFallback(
        url: String,
        fallbackTitle: String,
        fallbackQuery: String,
        fallbackDescription: String
    ): PerfumeDetails {
        val text = "$fallbackQuery $fallbackTitle $fallbackDescription"
        return PerfumeDetails(
            name = fallbackQuery.ifBlank { cleanTitle(fallbackTitle) },
            brand = detectBrand(text).ifBlank { brandFrom(null, emptyMap(), url) },
            family = inferFamily(text),
            concentration = extractConcentration(text),
            sizeMl = extractSize(text),
            notes = extractNotes(text),
            description = cleanDescription(fallbackDescription),
            year = extractYear(null, text)
        )
    }

    private fun PerfumeDetails.merge(fallback: PerfumeDetails): PerfumeDetails = copy(
        name = name.ifBlank { fallback.name },
        brand = brand.ifBlank { fallback.brand },
        family = family.ifBlank { fallback.family },
        concentration = concentration.ifBlank { fallback.concentration },
        sizeMl = sizeMl.takeIf { it > 0 } ?: fallback.sizeMl,
        notes = notes.ifBlank { fallback.notes },
        description = description.ifBlank { fallback.description },
        year = year.takeIf { it > 0 } ?: fallback.year
    )

    private fun detectBrand(text: String): String {
        val haystack = normalized(text)
        val brands = listOf(
            "MAISON FRANCIS KURKDJIAN" to listOf("maison francis kurkdjian", "mfk", "弗朗西斯库尔吉安", "库尔吉安"),
            "LE LABO" to listOf("le labo", "勒莱柏"),
            "BYREDO" to listOf("byredo", "百瑞德"),
            "DIPTYQUE" to listOf("diptyque", "蒂普提克"),
            "AMOUAGE" to listOf("amouage", "爱慕"),
            "TOM FORD" to listOf("tom ford", "汤姆福特"),
            "JO MALONE" to listOf("jo malone", "祖玛珑", "祖马龙"),
            "YVES SAINT LAURENT" to listOf("yves saint laurent", "saint laurent", "ysl", "圣罗兰"),
            "GUERLAIN" to listOf("guerlain", "娇兰"),
            "HERMÈS" to listOf("hermes", "hermès", "爱马仕"),
            "CHANEL" to listOf("chanel", "香奈儿"),
            "DIOR" to listOf("dior", "迪奥"),
            "CREED" to listOf("creed", "信仰"),
            "ACQUA DI PARMA" to listOf("acqua di parma", "帕尔玛之水"),
            "PARFUMS DE MARLY" to listOf("parfums de marly", "玛丽之水"),
            "SERGE LUTENS" to listOf("serge lutens", "芦丹氏"),
            "FREDERIC MALLE" to listOf("frederic malle", "frédéric malle", "馥马尔"),
            "XERJOFF" to listOf("xerjoff", "杰尼亚"),
            "NISHANE" to listOf("nishane", "妮姗"),
            "PENHALIGON'S" to listOf("penhaligon", "潘海利根"),
            "MAISON MARGIELA" to listOf("maison margiela", "梅森马吉拉"),
            "ARMANI" to listOf("giorgio armani", "armani", "阿玛尼"),
            "PRADA" to listOf("prada", "普拉达"),
            "GUCCI" to listOf("gucci", "古驰"),
            "VERSACE" to listOf("versace", "范思哲"),
            "BURBERRY" to listOf("burberry", "博柏利"),
            "LANCÔME" to listOf("lancome", "lancôme", "兰蔻"),
            "GIVENCHY" to listOf("givenchy", "纪梵希"),
            "BVLGARI" to listOf("bvlgar", "宝格丽"),
            "CARTIER" to listOf("cartier", "卡地亚"),
            "CHLOÉ" to listOf("chloe", "chloé", "蔻依"),
            "CALVIN KLEIN" to listOf("calvin klein"),
            "RALPH LAUREN" to listOf("ralph lauren", "拉夫劳伦"),
            "DOLCE & GABBANA" to listOf("dolce", "gabbana", "杜嘉班纳"),
            "JEAN PAUL GAULTIER" to listOf("jean paul gaultier", "高缇耶"),
            "MUGLER" to listOf("mugler", "穆勒"),
            "KAYALI" to listOf("kayali", "凯莉"),
            "AESOP" to listOf("aesop", "伊索"),
            "LOEWE" to listOf("loewe", "罗意威")
        )
        return brands.firstOrNull { (_, aliases) ->
            aliases.any { alias -> haystack.contains(normalized(alias)) }
        }?.first.orEmpty()
    }

    private fun normalized(value: String): String {
        val withoutMarks = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
        return withoutMarks.lowercase(Locale.ROOT)
            .replace("’", "")
            .replace("'", "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun cleanDescription(value: String): String {
        val text = plainText(value)
        if (text.length < 12) return ""
        if (Regex("(?i)cookie|newsletter|sign up|free shipping|add to cart").containsMatchIn(text)) {
            return ""
        }
        return text.take(900)
    }

    private fun readPage(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 20_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", UA)
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9,zh-CN;q=0.8")
        connection.setRequestProperty("Accept", "text/html,application/xhtml+xml")
        return try {
            if (connection.responseCode !in 200..299) return ""
            val length = connection.contentLengthLong
            if (length > 3L * 1024 * 1024) return ""
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            text.take(3 * 1024 * 1024)
        } finally {
            connection.disconnect()
        }
    }

    private fun extractProduct(html: String): JSONObject? {
        val scripts = Regex(
            "<script[^>]*type=[\"']application/ld\\+json[\"'][^>]*>(.*?)</script>",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        for (match in scripts.findAll(html)) {
            val body = match.groupValues[1].trim()
            val parsed = runCatching { JSONObject(body) }.getOrNull()
                ?: runCatching { JSONArray(body) }.getOrNull()
            findProduct(parsed)?.let { return it }
        }
        return null
    }

    private fun findProduct(value: Any?): JSONObject? {
        when (value) {
            is JSONObject -> {
                val type = value.optString("@type").lowercase()
                if (type.contains("product")) return value
                if (value.has("brand") && value.has("name") &&
                    (value.has("description") || value.has("offers"))
                ) {
                    return value
                }
                for (key in value.keys()) {
                    findProduct(value.opt(key))?.let { return it }
                }
            }
            is JSONArray -> {
                for (index in 0 until value.length()) {
                    findProduct(value.opt(index))?.let { return it }
                }
            }
        }
        return null
    }

    private fun brandFrom(json: JSONObject?, og: Map<String, String>, pageUrl: String): String {
        val fromJson = json?.opt("brand")?.let { brand ->
            when (brand) {
                is JSONObject -> brand.optString("name")
                else -> brand.toString()
            }
        }.orEmpty()
        if (fromJson.isNotBlank()) return fromJson.trim().take(80)

        val fromMeta = og["product:brand"].orEmpty().ifBlank { og["brand"].orEmpty() }
        if (fromMeta.isNotBlank()) return fromMeta.trim().take(80)

        val host = runCatching { URL(pageUrl).host.lowercase(Locale.ROOT) }.getOrDefault("")
        return when {
            host.contains("chanel") -> "CHANEL"
            host.contains("dior") -> "DIOR"
            host.contains("guerlain") -> "GUERLAIN"
            host.contains("hermes") -> "HERMÈS"
            host.contains("creed") -> "CREED"
            host.contains("lelabo") -> "LE LABO"
            host.contains("byredo") -> "BYREDO"
            host.contains("diptyque") -> "DIPTYQUE"
            host.contains("kurkdjian") -> "MAISON FRANCIS KURKDJIAN"
            host.contains("amouage") -> "AMOUAGE"
            else -> ""
        }
    }

    private fun metaMap(html: String): Map<String, String> {
        val values = LinkedHashMap<String, String>()
        val tagPattern = Regex("<meta\\s+[^>]*>", RegexOption.IGNORE_CASE)
        val attrPattern = Regex(
            "([a-zA-Z:_-]+)\\s*=\\s*[\"']([^\"']*)[\"']",
            RegexOption.IGNORE_CASE
        )
        for (tag in tagPattern.findAll(html)) {
            val attrs = attrPattern.findAll(tag.value).associate {
                it.groupValues[1].lowercase(Locale.ROOT) to Html.fromHtml(
                    it.groupValues[2], Html.FROM_HTML_MODE_LEGACY
                ).toString()
            }
            val key = attrs["property"] ?: attrs["name"] ?: continue
            val content = attrs["content"] ?: continue
            if (content.isNotBlank()) values.putIfAbsent(key.lowercase(Locale.ROOT), content)
        }
        return values
    }

    private fun extractNotes(text: String): String {
        val top = findNote(text, "top|head", "前调|初调|头调")
        val heart = findNote(text, "heart|middle", "中调|心调")
        val base = findNote(text, "base", "后调|尾调|基调")
        val parts = buildList {
            top?.let { add("前调：$it") }
            heart?.let { add("中调：$it") }
            base?.let { add("后调：$it") }
        }
        if (parts.isNotEmpty()) return parts.joinToString("；").take(500)

        val notesOf = Regex(
            "(?i)(?:with\\s+)?notes?\\s+of\\s+([^.]{3,180})"
        ).find(text)?.groupValues?.get(1)
        if (notesOf != null) return cleanNote(notesOf)

        val generic = Regex(
            "(?i)(?:fragrance\\s+notes?|香调)\\s*[:：\\-–]?\\s*" +
                "([^\\n。.;|]{2,220})"
        ).find(text)?.groupValues?.get(1)
        return generic?.let(::cleanNote).orEmpty()
    }

    private fun findNote(text: String, english: String, chinese: String): String? {
        val en = Regex(
            "(?i)(?:$english)\\s*notes?\\s*[:：\\-–]\\s*([^\\n。.;|]{2,140})"
        ).find(text)?.groupValues?.get(1)
        if (en != null) return cleanNote(en)
        val cn = Regex(
            "(?:$chinese)\\s*[：:]\\s*([^\\n。；;|]{2,120})"
        ).find(text)?.groupValues?.get(1)
        return cn?.let(::cleanNote)
    }

    private fun cleanNote(value: String): String = value
        .replace(Regex("\\s+"), " ")
        .replace(
            Regex(
                "(?i)\\b(?:heart|middle|base|top|head)\\s*notes?.*$|" +
                    "\\b(?:fragrance style|the scoop|perfumers?|country|released|" +
                    "gender|concentration)\\b.*$"
            ),
            ""
        )
        .trim()
        .trimEnd('.', ';', '。', '；', ',', '，')
        .take(140)

    private fun extractConcentration(text: String): String {
        val match = Regex(
            "(?i)(eau de parfum|eau de toilette|extrait de parfum|parfum|cologne|edp|edt|" +
                "淡香精|淡香水|浓香水|古龙水)"
        ).find(text)?.groupValues?.get(1)?.lowercase(Locale.ROOT) ?: return ""
        return when {
            match.contains("toilette") || match == "edt" || match == "淡香水" -> "EDT"
            match.contains("extrait") -> "EXTRAIT"
            match == "parfum" || match == "浓香水" -> "PARFUM"
            match == "cologne" || match == "古龙水" -> "COLOGNE"
            else -> "EDP"
        }
    }

    private fun extractSize(text: String): Int {
        return Regex("(?i)(\\d{2,4})\\s?(?:ml|毫升)")
            .findAll(text)
            .mapNotNull { it.groupValues[1].toIntOrNull() }
            .filter { it in 5..1000 }
            .maxOrNull()
            ?: 0
    }

    private fun extractYear(json: JSONObject?, text: String): Int {
        val release = json?.optString("releaseDate").orEmpty()
        val fromJson = Regex("(19|20)\\d{2}").find(release)?.value?.toIntOrNull()
        if (fromJson != null) return fromJson
        return Regex("(?i)(?:launched|released|推出|上市)[^\\d]{0,20}((?:19|20)\\d{2})")
            .find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }

    private fun inferFamily(text: String): String {
        val rules = listOf(
            "木质" to Regex("(?i)woody|wood|sandal|cedar|vetiver|oud|檀|雪松|香根草|沉香|木质"),
            "花香" to Regex("(?i)floral|rose|jasmine|iris|tuberose|ylang|玫瑰|茉莉|鸢尾|晚香玉|依兰|花香"),
            "柑橘" to Regex("(?i)citrus|bergamot|orange|lemon|mandarin|grapefruit|柑橘|佛手柑|橙|柠檬"),
            "东方" to Regex("(?i)oriental|amber|vanilla|tonka|incense|东方|琥珀|香草|焚香"),
            "麝香" to Regex("(?i)musk|麝香"),
            "果香" to Regex("(?i)fruity|peach|apple|pineapple|berry|果香|桃|苹果|菠萝|莓"),
            "绿意" to Regex("(?i)green|fig leaf|galbanum|绿意|无花果叶|白松香"),
            "皮革" to Regex("(?i)leather|suede|皮革|麂皮"),
            "美食" to Regex("(?i)gourmand|caramel|chocolate|coffee|美食|焦糖|巧克力|咖啡"),
            "水生" to Regex("(?i)aquatic|marine|calone|水生|海洋"),
            "西普" to Regex("(?i)chypre|oakmoss|西普|橡苔"),
            "馥奇" to Regex("(?i)fougere|lavender|coumarin|馥奇|薰衣草|零陵香豆")
        )
        return rules.filter { it.second.containsMatchIn(text) }
            .map { it.first }
            .take(2)
            .joinToString(" · ")
    }

    private fun cleanTitle(value: String): String = plainText(value)
        .substringBefore(" | ")
        .substringBefore(" — ")
        .substringBefore(" – ")
        .replace(Regex("(?i)^(buy|shop|order|official)\\s+"), "")
        .trim()
        .take(100)

    private fun plainText(value: String): String {
        if (value.isBlank()) return ""
        val withoutScripts = value
            .replace(Regex("(?is)<script.*?</script>"), " ")
            .replace(Regex("(?is)<style.*?</style>"), " ")
            .replace(Regex("(?is)<[^>]+>"), " ")
        return Html.fromHtml(withoutScripts, Html.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun httpsUrl(value: String): String {
        if (value.isBlank()) return ""
        return if (value.startsWith("http://")) {
            "https://" + value.removePrefix("http://")
        } else {
            value
        }
    }
}
