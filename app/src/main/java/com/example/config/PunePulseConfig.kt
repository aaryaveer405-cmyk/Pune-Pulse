package com.example.config

import com.example.model.PuneArea

/**
 * Central configuration file for Pune Pulse.
 * Edit API keys, RSS feeds, YouTube channels, and Cartoon sources here.
 */
object PunePulseConfig {

    // Optional Currents API key (leave blank to disable)
    const val CURRENTS_API_KEY: String = ""

    // Developer & Donate config
    const val APP_VERSION: String = "2.6.0"
    const val DEV_NAME: String = "Aaryaveer"
    const val DEV_INSTAGRAM_HANDLE: String = "aaryaveer_gargote"
    const val DEV_INSTAGRAM_URL: String = "https://instagram.com/aaryaveer_gargote"
    const val UPI_ID: String = "aaryaveer1@fam"
    const val UPI_HOLDER_NAME: String = "Aaryaveer"
    const val UPI_NOTE: String = "Support Pune Pulse"

    // Open-Meteo default coordinates (Pune City)
    const val DEFAULT_PUNE_LAT: Double = 18.5204
    const val DEFAULT_PUNE_LON: Double = 73.8567

    // Auto-refresh interval when app is open (15 minutes)
    const val REFRESH_INTERVAL_MS: Long = 15 * 60 * 1000L

    // Main RSS Templates
    fun googleNewsRssEn(query: String): String =
        "https://news.google.com/rss/search?q=${java.net.URLEncoder.encode(query, "UTF-8")}&hl=en-IN&gl=IN&ceid=IN:en"

    fun googleNewsRssMr(query: String): String =
        "https://news.google.com/rss/search?q=${java.net.URLEncoder.encode(query, "UTF-8")}&hl=mr-IN&gl=IN&ceid=IN:mr"

    fun bingNewsRss(query: String): String =
        "https://www.bing.com/news/search?q=${java.net.URLEncoder.encode(query, "UTF-8")}&format=rss"

    fun currentsApiUrl(area: String): String =
        "https://api.currentsapi.services/v1/search?keywords=${java.net.URLEncoder.encode(area, "UTF-8")}&language=en&apiKey=$CURRENTS_API_KEY"

    fun youtubeChannelRss(channelId: String): String =
        "https://www.youtube.com/feeds/videos.xml?channel_id=$channelId"

    data class FeedSource(
        val name: String,
        val url: String,
        val language: String // "en" or "mr"
    )

    // Verified & official Pune/Maharashtra publisher RSS feeds (failures are skipped gracefully)
    val PUBLISHER_RSS_FEEDS: List<FeedSource> = listOf(
        FeedSource("Punekar News", "https://www.punekarnews.in/feed/", "en"),
        FeedSource("Pune Mirror", "https://punemirror.com/feed/", "en"),
        FeedSource("Hindustan Times", "https://www.hindustantimes.com/feeds/rss/cities/pune-news/rssfeed.xml", "en"),
        FeedSource("Indian Express", "https://indianexpress.com/section/cities/pune/feed/", "en"),
        FeedSource("Times of India", "https://timesofindia.indiatimes.com/rssfeeds/-2128821991.cms", "en"),
        FeedSource("NDTV Cities", "https://feeds.feedburner.com/ndtvnews-cities-news", "en"),
        FeedSource("News18 Cities", "https://www.news18.com/commonfeeds/v1/eng/rss/cities.xml", "en"),
        FeedSource("Free Press Journal", "https://www.freepressjournal.in/stories.rss", "en"),
        FeedSource("Mid-Day Pune", "https://www.mid-day.com/Resources/midday/rss/pune-news.xml", "en"),
        FeedSource("Deccan Herald", "https://www.deccanherald.com/rss-feeds/india.xml", "en"),
        FeedSource("Lokmat", "https://www.lokmat.com/rss/pune-news/", "mr"),
        FeedSource("News18 लोकमत", "https://lokmat.news18.com/rss/pune.xml", "mr"),
        FeedSource("ABP माझा", "https://marathi.abplive.com/news/maharashtra/feed", "mr"),
        FeedSource("TV9 मराठी", "https://www.tv9marathi.com/maharashtra/pune/feed", "mr"),
        FeedSource("Zee 24 तास", "https://zeenews.india.com/marathi/maharashtra/pune.xml", "mr"),
        FeedSource("Maharashtra Times", "https://maharashtratimes.com/rssfeeds/4934144.cms", "mr"),
        FeedSource("Loksatta", "https://www.loksatta.com/pune/feed/", "mr"),
        FeedSource("Sakal", "https://www.esakal.com/rss", "mr"),
        FeedSource("Sakal Pune", "https://www.esakal.com/pune/rss", "mr"),
        FeedSource("Saam TV", "https://www.saamtv.com/rss", "mr")
    )

    data class YouTubeSource(
        val channelId: String,
        val channelName: String,
        val language: String
    )

    // English + Marathi Pune/Maharashtra news YouTube channels (add/edit channel IDs here)
    val YOUTUBE_CHANNELS: List<YouTubeSource> = listOf(
        YouTubeSource("UC1NF70XcVw4M95e6-L7f-uA", "ABP Majha", "mr"),
        YouTubeSource("UCeZZ45w8q53l092r-2W1lUQ", "TV9 Marathi", "mr"),
        YouTubeSource("UCVbsFo8aCgvIRIO9RYwsQMA", "Saam TV", "mr"),
        YouTubeSource("UCaN8oO12-P8S-w2W9n_k8xQ", "Zee 24 Taas", "mr"),
        YouTubeSource("UC5b45iX0k8j4_mF1u4sW6nQ", "Pune Mirror", "en"),
        YouTubeSource("UCZ8U7vJ1q6Y_0O9Q8_kX5qg", "Punekar News", "en")
    )

    data class CartoonInstagramSource(
        val handle: String,
        val displayNameEn: String,
        val displayNameMr: String,
        val url: String,
        val topic: String
    )

    // Political & civic cartoon Instagram pages & satire websites
    val CARTOON_INSTAGRAM_PAGES: List<CartoonInstagramSource> = listOf(
        CartoonInstagramSource(
            handle = "@satishacharya",
            displayNameEn = "Satish Acharya Cartoons",
            displayNameMr = "सतीश आचार्य राजकीय व्यंगचित्रे",
            url = "https://cartoonistsatish.com/",
            topic = "Editorial"
        ),
        CartoonInstagramSource(
            handle = "@manjul_toons",
            displayNameEn = "MANJUL Political Cartoons",
            displayNameMr = "मंजुल राजकीय व्यंगचित्र",
            url = "https://www.instagram.com/manjul_toons/",
            topic = "Politics"
        ),
        CartoonInstagramSource(
            handle = "@amul_india",
            displayNameEn = "Amul Topical Butter Cartoons",
            displayNameMr = "अमूल टॉपिकल व्यंगचित्र",
            url = "https://www.instagram.com/amul_india/",
            topic = "Topical"
        ),
        CartoonInstagramSource(
            handle = "@shivsena",
            displayNameEn = "Shiv Sena Political Cartoons",
            displayNameMr = "शिवसेना राजकीय कार्टून्स",
            url = "https://www.instagram.com/shivsena/",
            topic = "Politics"
        ),
        CartoonInstagramSource(
            handle = "@shivsenaubtofficial",
            displayNameEn = "Shiv Sena (UBT) Satire & Cartoons",
            displayNameMr = "शिवसेना (उबाठा) व्यंगचित्रे",
            url = "https://www.instagram.com/shivsenaubtofficial/",
            topic = "Politics"
        ),
        CartoonInstagramSource(
            handle = "@marmikweekly",
            displayNameEn = "Marmik Weekly Political Satire",
            displayNameMr = "मार्मिक साप्ताहिक व्यंगचित्र",
            url = "https://www.instagram.com/explore/tags/marmik/",
            topic = "Editorial"
        ),
        CartoonInstagramSource(
            handle = "@mns_adhikrut",
            displayNameEn = "MNS & Raj Thackeray Caricatures",
            displayNameMr = "मनसे व राज ठाकरे व्यंगचित्रे",
            url = "https://www.instagram.com/mns_adhikrut/",
            topic = "Politics"
        ),
        CartoonInstagramSource(
            handle = "@kureel_cartoons",
            displayNameEn = "Sandeep Kureel Caricatures",
            displayNameMr = "संदीप कुरील व्यंगचित्रे",
            url = "https://www.instagram.com/explore/tags/indianpoliticalcartoons/",
            topic = "Editorial"
        ),
        CartoonInstagramSource(
            handle = "@marathi_cartoons",
            displayNameEn = "Maharashtra Political & Civic Cartoons",
            displayNameMr = "महाराष्ट्र राजकीय व्यंगचित्र संग्रह",
            url = "https://www.instagram.com/explore/tags/marathicartoons/",
            topic = "Satire"
        ),
        CartoonInstagramSource(
            handle = "@punecitymemes",
            displayNameEn = "Pune Traffic & Civic Memes",
            displayNameMr = "पुणे ट्रॅफिक आणि नागरी मीम्स",
            url = "https://www.instagram.com/explore/tags/punememes/",
            topic = "Pune Humor"
        ),
        CartoonInstagramSource(
            handle = "@punerikatta_official",
            displayNameEn = "Puneri Katta Political Banter",
            displayNameMr = "पुणेरी कट्टा राजकीय गप्पा",
            url = "https://www.instagram.com/explore/tags/punerikatta/",
            topic = "Pune Banter"
        )
    )

    // Cartoon RSS / Satire feeds (diverse cartoon websites + Maharashtra satire feeds)
    val CARTOON_RSS_FEEDS: List<String> = listOf(
        "https://cartoonistsatish.com/feed/",
        "https://www.thehindu.com/opinion/cartoon/feeder/default.rss",
        "https://indianexpress.com/section/opinion/cartoons/feed/",
        "https://www.hindustantimes.com/feeds/rss/opinion/columns/rssfeed.xml",
        "https://news.google.com/rss/search?q=%E0%A4%B5%E0%A5%8D%E0%A4%AF%E0%A4%82%E0%A4%97%E0%A4%9A%E0%A4%BF%E0%A4%A4%E0%A5%8D%E0%A4%B0+%E0%A4%B6%E0%A4%BF%E0%A4%B5%E0%A4%B8%E0%A5%87%E0%A4%A8%E0%A4%BE+OR+%E0%A4%B8%E0%A4%BE%E0%A4%AE%E0%A4%A8%E0%A4%BE&hl=mr-IN&gl=IN&ceid=IN:mr",
        "https://news.google.com/rss/search?q=Maharashtra+political+cartoon+OR+Shiv+Sena+cartoon&hl=en-IN&gl=IN&ceid=IN:en",
        "https://news.google.com/rss/search?q=%E0%A4%B5%E0%A5%8D%E0%A4%AF%E0%A4%82%E0%A4%97%E0%A4%9A%E0%A4%BF%E0%A4%A4%E0%A5%8D%E0%A4%B0+%E0%A4%AE%E0%A4%B9%E0%A4%BE%E0%A4%B0%E0%A4%BE%E0%A4%B7%E0%A5%8D%E0%A4%9F%E0%A5%8D%E0%A4%B0+OR+%E0%A4%B0%E0%A4%BE%E0%A4%9C%E0%A4%95%E0%A4%BE%E0%A4%B0%E0%A4%A3&hl=mr-IN&gl=IN&ceid=IN:mr",
        "https://news.google.com/rss/search?q=Pune+civic+satire+OR+cartoon&hl=en-IN&gl=IN&ceid=IN:en",
        "https://news.google.com/rss/search?q=%E0%A4%B2%E0%A5%8B%E0%A4%95%E0%A4%B8%E0%A4%A4%E0%A5%8D%E0%A4%A4%E0%A4%BE+%E0%A4%B5%E0%A5%8D%E0%A4%AF%E0%A4%82%E0%A4%97%E0%A4%9A%E0%A4%BF%E0%A4%A4%E0%A5%8D%E0%A4%B0+OR+%E0%A4%B2%E0%A5%8B%E0%A4%95%E0%A4%AE%E0%A4%A4+%E0%A4%B5%E0%A5%8D%E0%A4%AF%E0%A4%82%E0%A4%97%E0%A4%9A%E0%A4%BF%E0%A4%A4%E0%A5%8D%E0%A4%B0&hl=mr-IN&gl=IN&ceid=IN:mr",
        "https://news.google.com/rss/search?q=Amul+topical+cartoon+OR+Satish+Acharya+cartoon&hl=en-IN&gl=IN&ceid=IN:en",
        "https://news.google.com/rss/search?q=Raj+Thackeray+cartoon+OR+Marmik+cartoon&hl=en-IN&gl=IN&ceid=IN:en"
    )

    // All 39 Pune district areas (English + Marathi + coordinates)
    val PUNE_AREAS: List<PuneArea> = listOf(
        PuneArea("pune", "Pune", "पुणे", 18.5204, 73.8567, "City"),
        PuneArea("pcmc", "Pimpri Chinchwad", "पिंपरी चिंचवड", 18.6298, 73.7997, "PCMC"),
        PuneArea("kothrud", "Kothrud", "कोथरूड", 18.5074, 73.8077, "City"),
        PuneArea("hinjewadi", "Hinjewadi", "हिंजवडी", 18.5913, 73.7389, "PCMC"),
        PuneArea("wakad", "Wakad", "वाकड", 18.5987, 73.7610, "PCMC"),
        PuneArea("baner", "Baner", "बाणेर", 18.5590, 73.7868, "City"),
        PuneArea("aundh", "Aundh", "औंध", 18.5580, 73.8075, "City"),
        PuneArea("kharadi", "Kharadi", "खराडी", 18.5515, 73.9348, "City"),
        PuneArea("viman_nagar", "Viman Nagar", "विमान नगर", 18.5679, 73.9143, "City"),
        PuneArea("hadapsar", "Hadapsar", "हडपसर", 18.5089, 73.9259, "City"),
        PuneArea("katraj", "Katraj", "कात्रज", 18.4529, 73.8652, "City"),
        PuneArea("wagholi", "Wagholi", "वाघोली", 18.5793, 73.9787, "City"),
        PuneArea("alandi", "Alandi", "आळंदी", 18.6770, 73.8980, "PCMC"),
        PuneArea("moshi", "Moshi", "मोशी", 18.6745, 73.8444, "PCMC"),
        PuneArea("chakan", "Chakan", "चाकण", 18.7606, 73.8636, "Rural"),
        PuneArea("bhosari", "Bhosari", "भोसरी", 18.6279, 73.8490, "PCMC"),
        PuneArea("chikhli", "Chikhli", "चिखली", 18.6806, 73.7945, "PCMC"),
        PuneArea("akurdi", "Akurdi", "आकुर्डी", 18.6492, 73.7694, "PCMC"),
        PuneArea("nigdi", "Nigdi", "निगडी", 18.6517, 73.7684, "PCMC"),
        PuneArea("ravet", "Ravet", "रावत", 18.6484, 73.7438, "PCMC"),
        PuneArea("tathawade", "Tathawade", "ताथवडे", 18.6227, 73.7458, "PCMC"),
        PuneArea("talegaon", "Talegaon", "तळेगाव", 18.7376, 73.6747, "Rural"),
        PuneArea("dehu", "Dehu", "देहू", 18.7186, 73.7676, "PCMC"),
        PuneArea("maval", "Maval", "मावळ", 18.7580, 73.5490, "Rural"),
        PuneArea("lonavala", "Lonavala", "लोणावळा", 18.7557, 73.4091, "Rural"),
        PuneArea("baramati", "Baramati", "बारामती", 18.1514, 74.5767, "Rural"),
        PuneArea("junnar", "Junnar", "जुन्नर", 19.2089, 73.8744, "Rural"),
        PuneArea("shirur", "Shirur", "शिरूर", 18.8280, 74.3746, "Rural"),
        PuneArea("daund", "Daund", "दौंड", 18.4648, 74.5789, "Rural"),
        PuneArea("indapur", "Indapur", "इंदापूर", 18.1135, 75.0279, "Rural"),
        PuneArea("bhor", "Bhor", "भोर", 18.1544, 73.8433, "Rural"),
        PuneArea("purandar", "Purandar", "पुरंदर", 18.2825, 73.9800, "Rural"),
        PuneArea("saswad", "Saswad", "सासवड", 18.3426, 74.0315, "Rural"),
        PuneArea("velhe", "Velhe", "वेल्हे", 18.2995, 73.6330, "Rural"),
        PuneArea("ambegaon", "Ambegaon", "आंबेगाव", 19.0422, 73.8315, "Rural"),
        PuneArea("khed", "Khed", "खेड", 18.8531, 73.8842, "Rural"),
        PuneArea("rajgurunagar", "Rajgurunagar", "राजगुरूनगर", 18.8548, 73.8832, "Rural"),
        PuneArea("mulshi", "Mulshi", "मुळशी", 18.5015, 73.5130, "Rural"),
        PuneArea("haveli", "Haveli", "हवेली", 18.4882, 73.9022, "Rural")
    )

    // District keywords to filter strictly Pune-related items
    val PUNE_FILTER_KEYWORDS: List<String> = buildList {
        add("pune")
        add("punekar")
        add("pmpml")
        add("pcmc")
        add("pmc")
        add("पुणे")
        add("पुण्यात")
        add("पुण्याच्या")
        add("पुणेकर")
        add("महापालिका")
        PUNE_AREAS.forEach {
            add(it.nameEn.lowercase())
            add(it.nameMr)
        }
    }

    // Core area queries per batch for fast parallel fetching
    val PRIMARY_QUERY_AREAS: List<PuneArea> = PUNE_AREAS.take(12)
}
