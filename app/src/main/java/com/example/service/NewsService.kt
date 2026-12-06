package com.example.service

import android.text.Html
import com.example.config.PunePulseConfig
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.PuneArea
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object HttpClientProvider {
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                    )
                    .header("Accept", "application/rss+xml, application/xml, text/xml, text/html, */*")
                    .build()
                chain.proceed(req)
            }
            .build()
    }
}

class NewsService {

    private val client = HttpClientProvider.client

    suspend fun fetchAllPuneNews(
        pinnedArea: PuneArea? = null,
        extraAreaQuery: PuneArea? = null
    ): List<NewsArticle> = withContext(Dispatchers.IO) {
        val areasToQuery = buildList {
            if (extraAreaQuery != null) add(extraAreaQuery)
            if (pinnedArea != null && pinnedArea.id != extraAreaQuery?.id) add(pinnedArea)
            PunePulseConfig.PRIMARY_QUERY_AREAS.forEach { area ->
                if (none { it.id == area.id }) add(area)
            }
        }.take(10)

        val fetchedLists = supervisorScope {
            val tasks = mutableListOf<kotlinx.coroutines.Deferred<List<NewsArticle>>>()

            areasToQuery.take(6).forEach { area ->
                tasks += async {
                    fetchRssFeed(
                        url = PunePulseConfig.googleNewsRssEn("${area.nameEn} Pune"),
                        fallbackSource = "Google News",
                        language = "en",
                        defaultArea = area
                    )
                }
                tasks += async {
                    fetchRssFeed(
                        url = PunePulseConfig.googleNewsRssMr("${area.nameMr} पुणे"),
                        fallbackSource = "Google News मराठी",
                        language = "mr",
                        defaultArea = area
                    )
                }
            }

            areasToQuery.take(4).forEach { area ->
                tasks += async {
                    fetchRssFeed(
                        url = PunePulseConfig.bingNewsRss("${area.nameEn} Pune"),
                        fallbackSource = "Bing News",
                        language = "en",
                        defaultArea = area
                    )
                }
            }

            PunePulseConfig.PUBLISHER_RSS_FEEDS.forEach { feed ->
                tasks += async {
                    fetchRssFeed(
                        url = feed.url,
                        fallbackSource = feed.name,
                        language = feed.language,
                        defaultArea = PunePulseConfig.PUNE_AREAS.first()
                    )
                }
            }

            if (PunePulseConfig.CURRENTS_API_KEY.isNotBlank()) {
                tasks += async {
                    fetchCurrentsApi(extraAreaQuery?.nameEn ?: "Pune")
                }
            }

            tasks.awaitAll()
        }

        val combined = fetchedLists.flatten()
        val puneFiltered = combined.filter { article ->
            mentionsPuneDistrict(article.title, article.description, article.sourceName)
        }
        val deduplicated = deduplicateArticles(puneFiltered)
        deduplicated.sortedByDescending { it.publishedAtMillis }
    }

    suspend fun fetchAreaSpecificNews(area: PuneArea): List<NewsArticle> = withContext(Dispatchers.IO) {
        val lists = supervisorScope {
            listOf(
                async {
                    fetchRssFeed(
                        url = PunePulseConfig.googleNewsRssEn("${area.nameEn} Pune"),
                        fallbackSource = "Google News",
                        language = "en",
                        defaultArea = area
                    )
                },
                async {
                    fetchRssFeed(
                        url = PunePulseConfig.googleNewsRssMr("${area.nameMr} पुणे"),
                        fallbackSource = "Google News मराठी",
                        language = "mr",
                        defaultArea = area
                    )
                },
                async {
                    fetchRssFeed(
                        url = PunePulseConfig.bingNewsRss("${area.nameEn} Pune"),
                        fallbackSource = "Bing News",
                        language = "en",
                        defaultArea = area
                    )
                }
            ).awaitAll()
        }
        val deduplicated = deduplicateArticles(lists.flatten())
        deduplicated.sortedByDescending { it.publishedAtMillis }
    }

    suspend fun resolveOgImage(articleUrl: String): String? = withContext(Dispatchers.IO) {
        if (articleUrl.isBlank()) return@withContext null
        try {
            val request = Request.Builder().url(articleUrl).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val finalUrl = response.request.url.toString()
                val source = response.body?.source() ?: return@withContext null
                val buffer = okio.Buffer()
                var totalRead = 0L
                while (totalRead < 65536L) {
                    val read = source.read(buffer, 8192L)
                    if (read == -1L) break
                    totalRead += read
                }
                val html = buffer.readUtf8()
                extractMetaImage(html, finalUrl)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchArticleReaderContent(articleUrl: String): Pair<String, List<String>> =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder().url(articleUrl).get().build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext "" to emptyList()
                    val html = response.body?.string().orEmpty()
                    val title = Regex("""<title[^>]*>(.*?)</title>""", RegexOption.IGNORE_CASE)
                        .find(html)?.groupValues?.getOrNull(1)?.let(::cleanHtmlText).orEmpty()

                    val articleBlock = Regex("""<article[^>]*>(.*?)</article>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                        .find(html)?.groupValues?.getOrNull(1) ?: html

                    val paragraphs = Regex("""<p[^>]*>(.*?)</p>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                        .findAll(articleBlock)
                        .map { cleanHtmlText(it.groupValues[1]) }
                        .filter { text ->
                            text.length > 45 &&
                                !text.contains("cookie", ignoreCase = true) &&
                                !text.contains("subscribe", ignoreCase = true) &&
                                !text.contains("advertisement", ignoreCase = true) &&
                                !text.contains("all rights reserved", ignoreCase = true)
                        }
                        .distinct()
                        .take(18)
                        .toList()

                    title to paragraphs
                }
            } catch (_: Exception) {
                "" to emptyList()
            }
        }

    private fun fetchRssFeed(
        url: String,
        fallbackSource: String,
        language: String,
        defaultArea: PuneArea
    ): List<NewsArticle> {
        return try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseRssOrAtom(xml, fallbackSource, language, defaultArea)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchCurrentsApi(areaName: String): List<NewsArticle> {
        return try {
            val req = Request.Builder().url(PunePulseConfig.currentsApiUrl(areaName)).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val jsonStr = resp.body?.string().orEmpty()
                val root = JSONObject(jsonStr)
                val arr = root.optJSONArray("news") ?: return emptyList()
                val list = mutableListOf<NewsArticle>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = obj.optString("title").trim()
                    val link = obj.optString("url").trim()
                    if (title.isBlank() || link.isBlank()) continue
                    val desc = cleanHtmlText(obj.optString("description"))
                    val img = obj.optString("image").takeIf { it.startsWith("http") }
                    val published = parseDateMillis(obj.optString("published"))
                    val detectedArea = detectArea(title, desc) ?: PunePulseConfig.PUNE_AREAS.first()
                    val cat = detectCategory(title, desc, detectedArea)
                    list += NewsArticle(
                        id = stableId(link, title),
                        title = title,
                        description = desc,
                        url = link,
                        imageUrl = img,
                        sourceName = obj.optString("author").ifBlank { "Currents" },
                        publishedAtMillis = published,
                        areaTagEn = detectedArea.nameEn,
                        areaTagMr = detectedArea.nameMr,
                        category = cat,
                        language = "en"
                    )
                }
                list
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseRssOrAtom(
        xml: String,
        fallbackSource: String,
        language: String,
        defaultArea: PuneArea
    ): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = false
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var eventType = parser.eventType
            var insideItem = false
            var title = ""
            var link = ""
            var description = ""
            var pubDate = ""
            var sourceName = fallbackSource
            var imageUrl: String? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                val tag = parser.name?.lowercase().orEmpty()
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (tag == "item" || tag == "entry") {
                            insideItem = true
                            title = ""
                            link = ""
                            description = ""
                            pubDate = ""
                            sourceName = fallbackSource
                            imageUrl = null
                        } else if (insideItem) {
                            when (tag) {
                                "title" -> title = parser.nextTextSafe()
                                "link" -> {
                                    val rel = parser.getAttributeValue(null, "rel").orEmpty()
                                    val type = parser.getAttributeValue(null, "type").orEmpty()
                                    val href = parser.getAttributeValue(null, "href")
                                    if (rel == "enclosure" && type.startsWith("image") && !href.isNullOrBlank()) {
                                        if (imageUrl == null) imageUrl = href
                                    } else {
                                        link = if (!href.isNullOrBlank()) href else parser.nextTextSafe()
                                    }
                                }
                                "description", "summary", "content", "content:encoded" -> {
                                    val raw = parser.nextTextSafe()
                                    if (imageUrl == null) {
                                        imageUrl = extractImageFromHtmlFragment(raw)
                                    }
                                    if (description.isBlank() || tag == "description") {
                                        description = raw
                                    }
                                }
                                "pubdate", "published", "updated", "dc:date" -> {
                                    if (pubDate.isBlank()) pubDate = parser.nextTextSafe()
                                }
                                "source" -> {
                                    val src = parser.nextTextSafe()
                                    if (src.isNotBlank()) sourceName = src
                                }
                                "media:content", "media:thumbnail", "enclosure" -> {
                                    val candidate = parser.getAttributeValue(null, "url")
                                    val type = parser.getAttributeValue(null, "type").orEmpty()
                                    val medium = parser.getAttributeValue(null, "medium").orEmpty()
                                    if (!candidate.isNullOrBlank() &&
                                        candidate.startsWith("http") &&
                                        (type.isBlank() || type.startsWith("image") || medium == "image" || tag != "enclosure")
                                    ) {
                                        if (imageUrl == null) imageUrl = candidate
                                    }
                                }
                                "itunes:image" -> {
                                    val href = parser.getAttributeValue(null, "href")
                                    if (!href.isNullOrBlank() && href.startsWith("http") && imageUrl == null) {
                                        imageUrl = href
                                    }
                                }
                                "news:image", "image" -> {
                                    val imgText = parser.nextTextSafe()
                                    if (imgText.startsWith("http") && imageUrl == null) {
                                        imageUrl = imgText
                                    }
                                }
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        if ((tag == "item" || tag == "entry") && insideItem) {
                            insideItem = false
                            val cleanedTitle = cleanTitleWithSource(cleanHtmlText(title), sourceName)
                            val finalSource = extractSourceFromTitle(cleanHtmlText(title), sourceName)
                            val cleanedDesc = cleanHtmlText(description)
                            if (cleanedTitle.isNotBlank() && link.isNotBlank()) {
                                val detectedArea = detectArea(cleanedTitle, cleanedDesc) ?: defaultArea
                                val detectedLang = if (containsDevanagari(cleanedTitle)) "mr" else language
                                val cat = detectCategory(cleanedTitle, cleanedDesc, detectedArea)
                                articles += NewsArticle(
                                    id = stableId(link, cleanedTitle),
                                    title = cleanedTitle,
                                    description = cleanedDesc.take(360),
                                    url = link.trim(),
                                    imageUrl = imageUrl?.trim(),
                                    sourceName = finalSource,
                                    publishedAtMillis = parseDateMillis(pubDate),
                                    areaTagEn = detectedArea.nameEn,
                                    areaTagMr = detectedArea.nameMr,
                                    category = cat,
                                    language = detectedLang
                                )
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
        }
        return articles
    }

    private fun XmlPullParser.nextTextSafe(): String {
        return try {
            if (next() == XmlPullParser.TEXT) {
                val res = text.orEmpty()
                nextTag()
                res
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun extractImageFromHtmlFragment(html: String): String? {
        val patterns = listOf(
            Regex("""<img[^>]+data-src=["']([^"']+)["']""", RegexOption.IGNORE_CASE),
            Regex("""<img[^>]+data-lazy-src=["']([^"']+)["']""", RegexOption.IGNORE_CASE),
            Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        )
        for (regex in patterns) {
            val url = regex.find(html)?.groupValues?.getOrNull(1)?.trim()
            if (url != null && url.startsWith("http") &&
                !url.contains("googleusercontent.com/s2/favicons") &&
                !url.contains("1x1") &&
                !url.contains("pixel")
            ) {
                return url
            }
        }
        return null
    }

    private fun extractMetaImage(html: String, baseUrl: String): String? {
        val patterns = listOf(
            Regex("""<meta[^>]+property=["']og:image["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE),
            Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+property=["']og:image["']""", RegexOption.IGNORE_CASE),
            Regex("""<meta[^>]+name=["']twitter:image["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE),
            Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+name=["']twitter:image["']""", RegexOption.IGNORE_CASE)
        )
        for (regex in patterns) {
            val found = regex.find(html)?.groupValues?.getOrNull(1)?.trim()
            if (!found.isNullOrBlank()) {
                val resolved = when {
                    found.startsWith("http") -> found
                    found.startsWith("//") -> "https:$found"
                    else -> null
                }
                if (resolved != null && !resolved.contains("news.google.com") && !resolved.contains("gstatic.com")) {
                    return resolved
                }
            }
        }
        return null
    }

    private fun cleanHtmlText(raw: String): String {
        if (raw.isBlank()) return ""
        val decoded = Html.fromHtml(raw, Html.FROM_HTML_MODE_COMPACT).toString()
        return decoded.replace(Regex("\\s+"), " ").trim()
    }

    private fun cleanTitleWithSource(title: String, fallbackSource: String): String {
        val idx = title.lastIndexOf(" - ")
        if (idx > 20 && title.length - idx < 40) {
            return title.substring(0, idx).trim()
        }
        return title
    }

    private fun extractSourceFromTitle(title: String, currentSource: String): String {
        if (currentSource != "Google News" && currentSource != "Google News मराठी" && currentSource != "Bing News") {
            return currentSource
        }
        val idx = title.lastIndexOf(" - ")
        if (idx > 20 && title.length - idx < 40) {
            return title.substring(idx + 3).trim().ifBlank { currentSource }
        }
        return currentSource
    }

    private fun mentionsPuneDistrict(title: String, desc: String, source: String): Boolean {
        val hay = "$title $desc $source".lowercase()
        return PunePulseConfig.PUNE_FILTER_KEYWORDS.any { hay.contains(it) }
    }

    private fun detectArea(title: String, desc: String): PuneArea? {
        val hay = "$title $desc".lowercase()
        return PunePulseConfig.PUNE_AREAS.drop(1).firstOrNull { area ->
            hay.contains(area.nameEn.lowercase()) || hay.contains(area.nameMr)
        }
    }

    private fun detectCategory(title: String, desc: String, area: PuneArea): NewsCategory {
        val text = "$title $desc".lowercase()
        return when {
            text.containsAny("water cut", "water supply", "पाणीकपात", "पाणीपुरवठा", "पाणी बंद", "tanker", "khadakwasla") -> NewsCategory.WATER_CUT
            text.containsAny("traffic", "jam", "road closure", "metro", "pmpml", "expressway", "flyover", "वाहतूक", "कोंडी", "रस्ता बंद", "मेट्रो") -> NewsCategory.TRAFFIC
            text.containsAny("crime", "police", "arrest", "murder", "theft", "scam", "fir", "गुन्हा", "पोलिस", "अटक", "चोरी") -> NewsCategory.CRIME
            text.containsAny("bjp", "congress", "ncp", "shiv sena", "sena", "mla", "mp", "election", "pmc", "minister", "राजकारण", "शिवसेना", "भाजप", "निवडणूक", "महापालिका") -> NewsCategory.POLITICS
            text.containsAny("sppu", "university", "exam", "school", "college", "admission", "jee", "neet", "शिक्षण", "परीक्षा", "शाळा", "विद्यापीठ") -> NewsCategory.EDUCATION
            text.containsAny("job", "hiring", "recruitment", "vacancy", "it park", "layoff", "infosys", "tcs", "भरती", "नोकरी", "रोजगार") -> NewsCategory.JOBS
            text.containsAny("cricket", "ipl", "mca", "football", "marathon", "match", "tournament", "क्रीडा", "क्रिकेट", "स्पर्धा") -> NewsCategory.SPORTS
            text.containsAny("festival", "ganesh", "palkhi", "wari", "concert", "expo", "event", "उत्सव", "गणेशोत्सव", "पालखी", "वारी") -> NewsCategory.EVENTS
            area.zone == "PCMC" -> NewsCategory.PCMC
            area.zone == "Rural" -> NewsCategory.RURAL
            else -> NewsCategory.PUNE_CITY
        }
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }

    private fun containsDevanagari(text: String): Boolean =
        text.any { it in '\u0900'..'\u097F' }

    private fun deduplicateArticles(items: List<NewsArticle>): List<NewsArticle> {
        val kept = mutableListOf<NewsArticle>()
        val keptTokenSets = mutableListOf<Set<String>>()
        for (item in items) {
            val tokens = tokenizeTitle(item.title)
            var isDup = false
            for (i in keptTokenSets.indices) {
                if (titleSimilarity(tokens, keptTokenSets[i]) > 0.80) {
                    if (kept[i].imageUrl == null && item.imageUrl != null) {
                        kept[i] = item
                    }
                    isDup = true
                    break
                }
            }
            if (!isDup) {
                kept += item
                keptTokenSets += tokens
            }
        }
        return kept
    }

    private fun tokenizeTitle(title: String): Set<String> =
        title.lowercase()
            .replace(Regex("[^a-z0-9\\u0900-\\u097F\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length > 2 }
            .toSet()

    private fun titleSimilarity(a: Set<String>, b: Set<String>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val intersection = a.intersect(b).size.toDouble()
        val minSize = minOf(a.size, b.size).toDouble()
        return intersection / minSize
    }

    private fun parseDateMillis(dateStr: String): Long {
        if (dateStr.isBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd HH:mm:ss Z",
            "yyyy-MM-dd HH:mm:ss"
        )
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = sdf.parse(dateStr.trim())
                if (date != null) return date.time
            } catch (_: Exception) {
            }
        }
        return System.currentTimeMillis()
    }

    private fun stableId(url: String, title: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest("$url|$title".toByteArray())
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }
}
