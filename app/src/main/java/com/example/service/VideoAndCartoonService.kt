package com.example.service

import com.example.R
import com.example.config.PunePulseConfig
import com.example.model.CartoonItem
import com.example.model.CivicUpdate
import com.example.model.EmergencyHelpline
import com.example.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class VideoAndCartoonService(private val newsService: NewsService) {

    private val client = HttpClientProvider.client

    suspend fun fetchPuneVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        val results = supervisorScope {
            PunePulseConfig.YOUTUBE_CHANNELS.map { channel ->
                async {
                    fetchYoutubeChannelVideos(channel)
                }
            }.awaitAll()
        }
        results.flatten()
            .sortedByDescending { it.publishedAtMillis }
            .take(18)
    }

    private fun fetchYoutubeChannelVideos(channel: PunePulseConfig.YouTubeSource): List<VideoItem> {
        return try {
            val req = Request.Builder()
                .url(PunePulseConfig.youtubeChannelRss(channel.channelId))
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseYoutubeAtom(xml, channel)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseYoutubeAtom(xml: String, channel: PunePulseConfig.YouTubeSource): List<VideoItem> {
        val list = mutableListOf<VideoItem>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = false
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))

            var eventType = parser.eventType
            var insideEntry = false
            var videoId = ""
            var title = ""
            var published = ""
            var thumbUrl = ""

            while (eventType != XmlPullParser.END_DOCUMENT) {
                val tag = parser.name?.lowercase().orEmpty()
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (tag == "entry") {
                            insideEntry = true
                            videoId = ""
                            title = ""
                            published = ""
                            thumbUrl = ""
                        } else if (insideEntry) {
                            when (tag) {
                                "yt:videoid" -> videoId = parser.nextTextSafe()
                                "title" -> title = parser.nextTextSafe()
                                "published" -> published = parser.nextTextSafe()
                                "media:thumbnail" -> {
                                    thumbUrl = parser.getAttributeValue(null, "url").orEmpty()
                                }
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        if (tag == "entry" && insideEntry) {
                            insideEntry = false
                            if (videoId.isNotBlank() && title.isNotBlank()) {
                                val thumb = thumbUrl.ifBlank { "https://i.ytimg.com/vi/$videoId/hqdefault.jpg" }
                                list += VideoItem(
                                    id = videoId,
                                    videoId = videoId,
                                    title = title.trim(),
                                    channelName = channel.channelName,
                                    thumbnailUrl = thumb,
                                    publishedAtMillis = parseIsoMillis(published),
                                    language = channel.language
                                )
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
        }
        return list.take(4)
    }

    suspend fun fetchCartoons(): List<CartoonItem> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        // Featured original Maharashtra & Pune political/civic cartoons
        val curated = listOf(
            CartoonItem(
                id = "cartoon_amrutulya_0",
                titleEn = "Ajay's Amrutulya & The Metro Debate ☕",
                titleMr = "अमृततुल्य चहा आणि पुणे मेट्रोची चर्चा ☕",
                captionEn = "Pune senior citizens and college students debating election promises over cutting chai: 'They're building the track, but where's the destination?!'",
                captionMr = "पुणेरी कट्ट्यावर कटिंग चहा पिताना चर्चा: 'मेट्रोचे पिलर तर उभे राहिले, पण स्टेशन कधी होणार?!'",
                sourceHandle = "@shivsena • @punerikatta_official",
                sourceUrl = "https://www.instagram.com/explore/tags/punerikatta/",
                localDrawableId = R.drawable.img_cartoon_puneri_katta_1796539661571,
                tag = "Puneri Satire",
                publishedAtMillis = now - 5 * 60 * 1000L
            ),
            CartoonItem(
                id = "cartoon_assembly_1",
                titleEn = "Maharashtra Assembly Mic Wars 🎙️",
                titleMr = "विधानसभेतील माइक युद्ध आणि व्यंगचित्र 🎙️",
                captionEn = "When every party brings 14 mics to explain the same Pune ring road promise.",
                captionMr = "पुणे रिंग रोडच्या एकाच घोषणेसाठी जेव्हा प्रत्येक पक्ष १४ माइक घेऊन येतो!",
                sourceHandle = "@shivsena • @marathi_cartoons",
                sourceUrl = "https://www.instagram.com/shivsena/",
                localDrawableId = R.drawable.img_cartoon_assembly_1796537179012,
                tag = "Political Satire",
                publishedAtMillis = now - 25 * 60 * 1000L
            ),
            CartoonItem(
                id = "cartoon_metro_2",
                titleEn = "Pune Traffic vs Pune Metro 🚇",
                titleMr = "पुणे ट्रॅफिक विरुद्ध मेट्रो एक्स्प्रेस 🚇",
                captionEn = "Hinjewadi & FC Road scooter riders watching Metro glide above peak-hour gridlock.",
                captionMr = "ट्रॅफिक जाममधून वर बघत पुणेकर म्हणतात: मेट्रोच भारी बुवा!",
                sourceHandle = "@punecitymemes",
                sourceUrl = "https://www.instagram.com/explore/tags/punememes/",
                localDrawableId = R.drawable.img_cartoon_metro_1796537177960,
                tag = "Pune Civic",
                publishedAtMillis = now - 55 * 60 * 1000L
            ),
            CartoonItem(
                id = "cartoon_monsoon_3",
                titleEn = "Pune Monsoon & Cutting Chai ☕",
                titleMr = "पुणेरी पाऊस आणि गरमागरम कटिंग चहा ☕",
                captionEn = "Rain or waterlogging, a true Punekar protects the cutting chai first.",
                captionMr = "पाऊस कितीही पडो, खऱ्या पुणेकरासाठी कटिंग चहाची सुरक्षा आधी!",
                sourceHandle = "@marathi_cartoons",
                sourceUrl = "https://www.instagram.com/explore/tags/marathicartoons/",
                localDrawableId = R.drawable.img_cartoon_monsoon_1796537177548,
                tag = "Pune Culture",
                publishedAtMillis = now - 90 * 60 * 1000L
            ),
            CartoonItem(
                id = "cartoon_marmik_4",
                titleEn = "Marmik Weekly Political Caricature 🚩",
                titleMr = "मार्मिक साप्ताहिक राजकीय फटकारे 🚩",
                captionEn = "Sharp satirical commentary on Maharashtra political coalitions and seat-sharing equations.",
                captionMr = "महाराष्ट्र राजकारणातील युती आणि जागावाटपावर मार्मिक व्यंगचित्राचा टोकदार वार!",
                sourceHandle = "@marmikweekly • @shivsenaubtofficial",
                sourceUrl = "https://www.instagram.com/shivsenaubtofficial/",
                localDrawableId = R.drawable.img_cartoon_assembly_1796537179012,
                tag = "Marmik Satire",
                publishedAtMillis = now - 110 * 60 * 1000L
            ),
            CartoonItem(
                id = "cartoon_mns_5",
                titleEn = "Raj Thackeray Civic Satire & Pune Potholes 🚧",
                titleMr = "राज ठाकरे व्यंगचित्र शैली व पुणेरी खड्डे 🚧",
                captionEn = "Expressive caricature art on PMC pre-monsoon road repairs and flyover timelines.",
                captionMr = "पुणे महापालिकेच्या रस्ते दुरुस्ती आणि उड्डाणपुलांच्या डेडलाइन्सवर तिरकस भाष्य!",
                sourceHandle = "@mns_adhikrut",
                sourceUrl = "https://www.instagram.com/mns_adhikrut/",
                localDrawableId = R.drawable.img_cartoon_metro_1796537177960,
                tag = "Civic Satire",
                publishedAtMillis = now - 130 * 60 * 1000L
            )
        )

        // Also pull live political cartoon stories from diverse public RSS & cartoon websites
        val liveCartoonStories = try {
            val articles = supervisorScope {
                PunePulseConfig.CARTOON_RSS_FEEDS.map { feedUrl ->
                    async {
                        fetchCartoonRssItems(feedUrl)
                    }
                }.awaitAll().flatten().distinctBy { it.title.lowercase() }
            }
            supervisorScope {
                articles.take(24).mapIndexed { idx, item ->
                    async {
                        val resolvedImg = item.imageUrl ?: newsService.resolveOgImage(item.url)
                        val fallbackDrawable = when (idx % 4) {
                            0 -> R.drawable.img_cartoon_puneri_katta_1796539661571
                            1 -> R.drawable.img_cartoon_assembly_1796537179012
                            2 -> R.drawable.img_cartoon_metro_1796537177960
                            else -> R.drawable.img_cartoon_monsoon_1796537177548
                        }
                        CartoonItem(
                            id = "rss_cartoon_${item.id}",
                            titleEn = item.title,
                            titleMr = item.title,
                            captionEn = item.description.ifBlank { "Political cartoon & satire coverage from ${item.sourceName}." },
                            captionMr = item.description.ifBlank { "${item.sourceName} कडील राजकीय व्यंगचित्र बातमी." },
                            sourceHandle = item.sourceName,
                            sourceUrl = item.url,
                            imageUrl = resolvedImg,
                            localDrawableId = if (resolvedImg == null) fallbackDrawable else null,
                            tag = "Live Satire",
                            publishedAtMillis = item.publishedAtMillis
                        )
                    }
                }.awaitAll()
            }
        } catch (_: Exception) {
            emptyList()
        }

        (curated + liveCartoonStories).distinctBy { it.id }.sortedByDescending { it.publishedAtMillis }
    }

    private fun fetchCartoonRssItems(url: String): List<com.example.model.NewsArticle> {
        return try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                val factory = XmlPullParserFactory.newInstance()
                val parser = factory.newPullParser()
                parser.setInput(StringReader(xml))
                val items = mutableListOf<com.example.model.NewsArticle>()
                var event = parser.eventType
                var inside = false
                var title = ""
                var link = ""
                var desc = ""
                var source = "Cartoon Desk"
                var imgUrl: String? = null
                while (event != XmlPullParser.END_DOCUMENT) {
                    val tag = parser.name?.lowercase().orEmpty()
                    if (event == XmlPullParser.START_TAG) {
                        when (tag) {
                            "item", "entry" -> {
                                inside = true; title = ""; link = ""; desc = ""; source = "Cartoon Desk"; imgUrl = null
                            }
                            "title" -> if (inside) title = parser.nextTextSafe()
                            "link" -> if (inside) {
                                val href = parser.getAttributeValue(null, "href")
                                link = if (!href.isNullOrBlank()) href else parser.nextTextSafe()
                            }
                            "description", "content:encoded", "content", "summary" -> if (inside) {
                                val raw = parser.nextTextSafe()
                                if (imgUrl == null) {
                                    val m = Regex("""<img[^>]+(?:data-src|src)=["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(raw)
                                    val found = m?.groupValues?.getOrNull(1)
                                    if (!found.isNullOrBlank() && found.startsWith("http") && !found.contains("s2/favicons")) {
                                        imgUrl = found
                                    }
                                }
                                if (desc.isBlank()) {
                                    desc = android.text.Html.fromHtml(raw, android.text.Html.FROM_HTML_MODE_COMPACT)
                                        .toString().replace(Regex("\\s+"), " ").trim().take(220)
                                }
                            }
                            "media:content", "media:thumbnail", "enclosure" -> if (inside && imgUrl == null) {
                                val candidate = parser.getAttributeValue(null, "url")
                                if (!candidate.isNullOrBlank() && candidate.startsWith("http")) {
                                    imgUrl = candidate
                                }
                            }
                            "source" -> if (inside) {
                                val s = parser.nextTextSafe()
                                if (s.isNotBlank()) source = s
                            }
                        }
                    } else if (event == XmlPullParser.END_TAG && (tag == "item" || tag == "entry") && inside) {
                        inside = false
                        if (title.isNotBlank() && link.isNotBlank()) {
                            val cleanTitle = android.text.Html.fromHtml(title, android.text.Html.FROM_HTML_MODE_COMPACT)
                                .toString().substringBeforeLast(" - ").trim()
                            val cleanSource = if (source == "Cartoon Desk" && title.contains(" - ")) {
                                title.substringAfterLast(" - ").trim().ifBlank { source }
                            } else source
                            items += com.example.model.NewsArticle(
                                id = link.hashCode().toString(),
                                title = cleanTitle,
                                description = desc,
                                url = link.trim(),
                                imageUrl = imgUrl,
                                sourceName = cleanSource,
                                publishedAtMillis = System.currentTimeMillis(),
                                areaTagEn = "Pune",
                                areaTagMr = "पुणे",
                                category = com.example.model.NewsCategory.POLITICS,
                                language = "en"
                            )
                        }
                    }
                    event = parser.next()
                }
                items.take(6)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun XmlPullParser.nextTextSafe(): String {
        return try {
            if (next() == XmlPullParser.TEXT) {
                val res = text.orEmpty()
                nextTag()
                res
            } else ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun parseIsoMillis(dateStr: String): Long {
        if (dateStr.isBlank()) return System.currentTimeMillis()
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ENGLISH).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(dateStr.trim())?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }
}

object CivicExtrasProvider {
    val emergencyHelplines = listOf(
        EmergencyHelpline("112", "National Emergency (All-in-One)", "राष्ट्रीय आपत्कालीन सेवा", "🚨"),
        EmergencyHelpline("100", "Pune Police Control", "पुणे पोलिस नियंत्रण कक्ष", "👮"),
        EmergencyHelpline("101", "PMC Fire Brigade", "अग्निशमन दल", "🚒"),
        EmergencyHelpline("108", "Emergency Ambulance", "रुग्णवाहिका (१०८)", "🚑"),
        EmergencyHelpline("1091", "Women Helpline", "महिला हेल्पलाइन", "🛡️")
    )

    val metroAndTransitLinks = listOf(
        CivicUpdate(
            titleEn = "Pune Metro Route & Fare Map",
            titleMr = "पुणे मेट्रो मार्ग आणि तिकीट दर",
            detailEn = "PCMC ↔ Swargate (Purple) & Vanaz ↔ Ramwadi (Aqua). Live timings & WhatsApp ticket guide.",
            detailMr = "पिंपरी-स्वारगेट आणि वनाझ-रामवाडी मार्गिका वेळापत्रक व तिकीट माहिती.",
            area = "Pune Metro",
            tag = "Metro",
            actionUrl = "https://www.punemetrorail.org/"
        ),
        CivicUpdate(
            titleEn = "PMPML Live Bus & Pass Portal",
            titleMr = "पीएमपीएमएल बस पास आणि वेळापत्रक",
            detailEn = "Daily ₹40/₹50 passes, Airport Express buses, and Hinjewadi IT Park shuttle routes.",
            detailMr = "दैनिक पास, विमानतळ एक्सप्रेस आणि हिंजवडी आयटी पार्क बस सेवा.",
            area = "PMPML",
            tag = "Bus",
            actionUrl = "https://pmpml.org/"
        ),
        CivicUpdate(
            titleEn = "PMC Water Supply & Tanker Portal",
            titleMr = "पुणे महापालिका पाणीपुरवठा व टँकर",
            detailEn = "Check Thursday maintenance closures & ward-wise water supply timings.",
            detailMr = "गुरुवारची पाणीकपात दुरुस्ती कामे आणि प्रभागनिहाय पाणी वेळापत्रक.",
            area = "PMC Water",
            tag = "Water",
            actionUrl = "https://www.pmc.gov.in/en/water-supply"
        )
    )

    val upcomingEvents = listOf(
        CivicUpdate(
            titleEn = "Ashadhi Wari — Alandi & Dehu Palkhi",
            titleMr = "आषाढी वारी — आळंदी व देहू पालखी सोहळा",
            detailEn = "Sant Dnyaneshwar Maharaj (Alandi) & Sant Tukaram Maharaj (Dehu) Palkhi routes, traffic diversions & Pune halt updates.",
            detailMr = "संत ज्ञानेश्वर महाराज (आळंदी) आणि संत तुकाराम महाराज (देहू) पालखी मार्ग आणि वाहतूक बदल.",
            area = "Alandi / Dehu",
            tag = "Wari 🚩"
        ),
        CivicUpdate(
            titleEn = "Pune Ganeshotsav Heritage Walk",
            titleMr = "पुणे गणेशोत्सव मानचे पाच गणपती दर्शन",
            detailEn = "Kasba Ganpati, Tambdi Jogeshwari, Guruji Talim, Tulshibaug & Kesariwada procession & metro late-night hours.",
            detailMr = "कसबा, तांबडी जोगेश्वरी, गुरुजी तालीम, तुळशीबाग व केसरीवाडा मिरवणूक व मेट्रो सेवा.",
            area = "Pune City",
            tag = "Festival 🪔"
        ),
        CivicUpdate(
            titleEn = "Sawai Gandharva Bhimsen Mahotsav",
            titleMr = "सवाई गंधर्व भीमसेन महोत्सव",
            detailEn = "Pune's iconic classical music festival schedules, passes & venue parking advisories.",
            detailMr = "पुण्यातील सुप्रसिद्ध शास्त्रीय संगीत महोत्सव वेळापत्रक आणि पार्किंग माहिती.",
            area = "Pune",
            tag = "Culture 🎶"
        )
    )
}
