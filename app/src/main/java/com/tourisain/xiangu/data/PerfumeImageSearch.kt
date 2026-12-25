package com.tourisain.xiangu.data

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.Normalizer
import kotlin.math.ceil

data class PerfumeImageResult(
    val title: String,
    val imageUrl: String,
    val thumbUrl: String,
    val pageUrl: String,
    val source: String = "",
    val site: String = "",
    val description: String = "",
    val relevance: Float = 0f
)

/**
 * Searches both a global engine (Bing) and a mainland-friendly engine (360).
 * Every candidate is scored before it reaches the UI: the title/page must
 * mention the requested perfume tokens and carry a real fragrance signal.
 * When nothing passes, the result list stays empty rather than showing noise.
 */
object PerfumeImageSearch {
    private const val UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val bingPattern = Regex("""m="(\{.*?\})"""", RegexOption.DOT_MATCHES_ALL)
    private val genericWords = setOf(
        "perfume", "parfum", "fragrance", "香水", "bottle", "spray", "edp", "edt",
        "extrait", "cologne", "eau", "de", "toilette", "for", "women", "men", "ml",
        "100", "50", "30", "75", "90", "200", "正品", "官方", "旗舰店", "图片", "价格"
    )
    private val perfumeSignal = Regex(
        "(?i)perfume|parfum|fragrance|香水|香调|淡香精|淡香水|浓香水|古龙水|" +
            "eau de|edp|edt|extrait|cologne"
    )
    private val junkTitle = Regex(
        "(?i)logo|icon|壁纸|wallpaper|矢量|素材|模特|runway|fashion show|" +
            "手袋|包包|女鞋|男鞋|彩妆|护肤|手机|汽车|地图|招聘|新闻|百科|" +
            "梦露|marilyn|rihanna|campaign|广告|明星|celebrity|actress|写真|海报|大片|" +
            "body lotion|shower gel|hair mist|after shave|deodorant|沐浴|身体乳|" +
            "洗发|护发|香皂|蜡烛|candle|soap|止汗|须后"
    )
    private val productSignal = Regex(
        "(?i)\\b\\d{2,4}\\s?ml\\b|eau de parfum|eau de toilette|edp|edt|" +
            "extrait|正品|专柜|淡香精|淡香水|浓香水|香精|香水瓶|" +
            "礼盒|套装|\\d+\\s?毫升"
    )
    private val productUrl = Regex(
        "(?i)/product|/products/|/p/|/dp/|item\\.|goods|detail|sku|shop|" +
            "fragrance|perfume|parfum"
    )
    private val trustedHosts = listOf(
        "chanel.", "dior.", "guerlain.", "hermes.", "creed", "lelabo", "byredo",
        "diptyque", "maisonfranciskurkdjian", "amouage", "sephora", "notino",
        "fragrantica", "parfumo", "luckyscent", "harrods", "selfridges",
        "nordstrom", "macys", "bloomingdales", "neimanmarcus", "saks",
        "cultbeauty", "lookfantastic", "douglas.", "flaconi", "marionnaud",
        "nocibe", "parfumdreams", "easycosmetic", "essenza-nobile",
        "jd.com", "tmall.com", "taobao.com", "suning.com", "vip.com", "nofm.net",
        "nosetime.com", "xssdcdn.com", "fimgs.net"
    )
    private val perfumeMediaHosts = listOf(
        "fimgs.net", "xssdcdn.com", "nosetime.com", "fragrantica", "parfumo"
    )

    suspend fun search(query: String): List<PerfumeImageResult> = withContext(Dispatchers.IO) {
        val text = query.trim()
        if (text.isEmpty()) return@withContext emptyList()

        coroutineScope {
            val bing = async { runCatching { searchBing(text) } }
            val china = async { runCatching { search360(text) } }
            val bingResult = bing.await()
            val chinaResult = china.await()
            if (bingResult.isFailure && chinaResult.isFailure) {
                throw bingResult.exceptionOrNull() ?: IOException("Image search failed")
            }
            val merged = bingResult.getOrDefault(emptyList()) +
                chinaResult.getOrDefault(emptyList())
            rankAndFilter(text, merged)
        }
    }

    private fun searchBing(query: String): List<PerfumeImageResult> {
        val encoded = URLEncoder.encode("$query perfume bottle", StandardCharsets.UTF_8.name())
        val url = "https://www.bing.com/images/search?q=$encoded" +
            "&cc=us&setlang=en&form=HDRSC2&first=1"
        val html = readText(url, "https://www.bing.com/")
        val results = ArrayList<PerfumeImageResult>(36)
        for (match in bingPattern.findAll(html)) {
            val decoded = runCatching {
                Html.fromHtml(match.groupValues[1], Html.FROM_HTML_MODE_LEGACY).toString().trim()
            }.getOrNull() ?: continue
            val json = runCatching { JSONObject(decoded) }.getOrNull() ?: continue
            val image = httpsUrl(json.optString("murl"))
            val thumb = httpsUrl(json.optString("turl")).ifBlank { image }
            val page = httpsUrl(json.optString("purl"))
            if (!image.startsWith("https://") || !thumb.startsWith("https://")) continue
            if (rejectImageUrl(image)) continue
            val title = decode(json.optString("t")).ifBlank { "香水图片" }
            val description = decode(json.optString("desc"))
            results += PerfumeImageResult(
                title = title,
                imageUrl = image,
                thumbUrl = thumb,
                pageUrl = page,
                source = "Bing",
                site = hostOf(page),
                description = description
            )
            if (results.size >= 36) break
        }
        return results
    }

    private fun search360(query: String): List<PerfumeImageResult> {
        val encoded = URLEncoder.encode("$query 香水", StandardCharsets.UTF_8.name())
        val url = "https://image.so.com/j?q=$encoded&pn=60&src=srp"
        val body = readText(url, "https://image.so.com/")
        val root = JSONObject(body)
        val list = root.optJSONArray("list") ?: return emptyList()
        val results = ArrayList<PerfumeImageResult>(40)
        for (index in 0 until list.length()) {
            val item = list.optJSONObject(index) ?: continue
            val width = item.optInt("width", 0)
            val height = item.optInt("height", 0)
            if (width in 1..199 || height in 1..199) continue
            val image = httpsUrl(item.optString("img").ifBlank {
                item.optString("downurl").ifBlank { item.optString("thumb") }
            })
            val thumb = httpsUrl(item.optString("thumb")).ifBlank { image }
            val page = httpsUrl(item.optString("link"))
            if (!image.startsWith("https://") || !thumb.startsWith("https://")) continue
            if (rejectImageUrl(image)) continue
            val site = item.optString("site")
            results += PerfumeImageResult(
                title = decode(item.optString("title")).ifBlank { "香水图片" },
                imageUrl = image,
                thumbUrl = thumb,
                pageUrl = page,
                source = "360",
                site = site.ifBlank { hostOf(page) },
                description = site
            )
            if (results.size >= 40) break
        }
        return results
    }

    private fun rankAndFilter(
        query: String,
        candidates: List<PerfumeImageResult>
    ): List<PerfumeImageResult> {
        val tokens = searchTokens(query)
        if (tokens.isEmpty()) return emptyList()
        val required = if (tokens.size <= 2) tokens.size else ceil(tokens.size * 0.75).toInt()
        val seen = HashSet<String>()
        return candidates.mapNotNull { result ->
            val haystack = canonical(
                "${result.title} ${result.description} ${result.pageUrl} ${result.site}"
            )
            if (!perfumeSignal.containsMatchIn(haystack)) return@mapNotNull null
            if (junkTitle.containsMatchIn(result.title)) return@mapNotNull null
            val pageHost = result.site.lowercase()
            val imageHost = hostOf(result.imageUrl).lowercase()
            val trusted = trustedHosts.any {
                pageHost.contains(it) || imageHost.contains(it)
            }
            val perfumeMedia = perfumeMediaHosts.any {
                pageHost.contains(it) || imageHost.contains(it)
            }
            val productLike = productSignal.containsMatchIn(haystack) ||
                (trusted && productUrl.containsMatchIn(result.pageUrl)) || perfumeMedia
            if (!productLike) return@mapNotNull null
            val matched = tokens.count { containsToken(haystack, it) }
            if (matched < required) return@mapNotNull null
            if (!seen.add(canonical(result.imageUrl))) return@mapNotNull null

            var score = matched.toFloat() / tokens.size * 5f
            if (haystack.contains(canonical(query))) score += 2f
            if (trusted) score += 2f
            if (productSignal.containsMatchIn(haystack)) score += 1f
            if (result.imageUrl.contains("logo", ignoreCase = true)) score -= 4f
            result.copy(relevance = score)
        }.filter { it.relevance >= 5.5f }
            .sortedByDescending { it.relevance }
            .take(30)
    }

    private fun searchTokens(query: String): List<String> {
        val normalized = canonical(query)
        val raw = normalized.split(' ', '，', ',', '、', '/')
            .map { it.trim() }
            .filter { it.length >= 2 && it !in genericWords && !it.all(Char::isDigit) }
        if (raw.isNotEmpty()) return raw.distinct()
        val stripped = normalized
            .removeSuffix("香水")
            .removeSuffix("perfume")
            .trim()
        return if (stripped.length >= 2) listOf(stripped) else emptyList()
    }

    private fun canonical(value: String): String {
        val withoutMarks = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
        return withoutMarks.lowercase()
            .replace("’", "")
            .replace("'", "")
            .replace("°", "o")
            .replace(Regex("[-–—_/]+"), "")
            .replace(".", "")
            .replace(Regex("(?<=[a-z])\\s+(?=\\d)"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun containsToken(haystack: String, token: String): Boolean {
        if (token.any { it.code in 0x3400..0x9FFF }) return haystack.contains(token)
        val pattern = Regex("(?<![a-z0-9])${Regex.escape(token)}(?![a-z0-9])")
        return pattern.containsMatchIn(haystack)
    }

    private fun rejectImageUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains(".svg") || lower.contains(".gif") ||
            lower.contains("logo") || lower.contains("sprite")
    }

    private fun readText(url: String, referer: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 20_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", UA)
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9,zh-CN;q=0.8")
        connection.setRequestProperty("Accept", "text/html,application/json,*/*")
        connection.setRequestProperty("Referer", referer)
        return try {
            if (connection.responseCode !in 200..299) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun decode(value: String): String = runCatching {
        Html.fromHtml(value, Html.FROM_HTML_MODE_LEGACY).toString().trim()
    }.getOrDefault(value).trim()

    private fun httpsUrl(value: String): String {
        if (value.isBlank()) return ""
        return if (value.startsWith("http://")) {
            "https://" + value.removePrefix("http://")
        } else {
            value
        }
    }

    private fun hostOf(url: String): String = runCatching {
        URL(url).host.orEmpty()
    }.getOrDefault("")
}
