package com.example.data.db

object SeedData {
    val starterBookmarks: List<BookmarkEntity> = listOf(
        BookmarkEntity(
            title = "DuckDuckGo",
            url = "https://duckduckgo.com",
            folder = "Search",
            accentHex = "#DE5833",
            isPinnedOnStart = true
        ),
        BookmarkEntity(
            title = "Wikipedia",
            url = "https://en.wikipedia.org",
            folder = "Reference",
            accentHex = "#3366CC",
            isPinnedOnStart = true
        ),
        BookmarkEntity(
            title = "BBC Burmese",
            url = "https://www.bbc.com/burmese",
            folder = "News",
            accentHex = "#B80000",
            isPinnedOnStart = true
        ),
        BookmarkEntity(
            title = "Google Translate",
            url = "https://translate.google.com/?sl=en&tl=my",
            folder = "Tools",
            accentHex = "#007A78",
            isPinnedOnStart = true
        ),
        BookmarkEntity(
            title = "GitHub",
            url = "https://github.com",
            folder = "Tech",
            accentHex = "#24292F",
            isPinnedOnStart = true
        ),
        BookmarkEntity(
            title = "MDN Docs",
            url = "https://developer.mozilla.org",
            folder = "Tech",
            accentHex = "#1D4ED8",
            isPinnedOnStart = true
        )
    )

    val starterExtensions: List<ExtensionEntity> = listOf(
        ExtensionEntity(
            name = "Vela Ad & Overlay Shield",
            description = "Hides stubborn banner ads, sticky pop-ups, cookie nags, and empty ad containers using cosmetic CSS rules.",
            version = "2.1.0",
            author = "Vela Built-in",
            category = "Privacy",
            matchPattern = "*://*/*",
            runAt = "document_end",
            cssCode = """
                .ad, .ads, .ad-banner, .ad-container, .ad-wrapper, .advertisement,
                [id*="google_ads"], [class*="ad-slot"], [class*="sponsored-"],
                .popup-overlay, .promo-banner, ins.adsbygoogle {
                    display: none !important;
                    visibility: hidden !important;
                    height: 0 !important;
                    min-height: 0 !important;
                }
            """.trimIndent(),
            jsCode = """
                (function() {
                    if (window.__velaShieldApplied) return;
                    window.__velaShieldApplied = true;
                    document.querySelectorAll('iframe[src*="doubleclick"],iframe[src*="googlesyndication"]').forEach(el => el.remove());
                })();
            """.trimIndent(),
            enabled = true,
            builtIn = true
        ),
        ExtensionEntity(
            name = "Burmese Dict Quick-Lookup",
            description = "Double-tap or select any English word on a webpage to send it to Vela's one-click English–Burmese dictionary.",
            version = "1.4.0",
            author = "Vela Built-in",
            category = "Language",
            matchPattern = "*://*/*",
            runAt = "document_end",
            jsCode = """
                (function() {
                    if (window.__velaDictBridge) return;
                    window.__velaDictBridge = true;
                    document.addEventListener('dblclick', function() {
                        try {
                            var sel = (window.getSelection ? window.getSelection().toString() : '').trim();
                            if (sel.length > 0 && sel.length <= 40 && window.VelaBridge) {
                                window.VelaBridge.lookupWord(sel);
                            }
                        } catch (e) {}
                    });
                })();
            """.trimIndent(),
            cssCode = "",
            enabled = true,
            builtIn = true
        ),
        ExtensionEntity(
            name = "Dark Reader Pro",
            description = "Transforms bright white websites into a comfortable obsidian dark theme while keeping photos and videos natural.",
            version = "1.8.2",
            author = "Vela Built-in",
            category = "Appearance",
            matchPattern = "*://*/*",
            runAt = "document_end",
            cssCode = """
                html {
                    filter: invert(0.92) hue-rotate(180deg) !important;
                    background: #111 !important;
                }
                img, video, picture, svg, canvas, iframe {
                    filter: invert(1) hue-rotate(180deg) !important;
                }
            """.trimIndent(),
            jsCode = "",
            enabled = false,
            builtIn = true
        ),
        ExtensionEntity(
            name = "Reader Clean Mode",
            description = "Strips sidebars, cluttered nav bars, and footers, maximizing article legibility with balanced line width.",
            version = "1.2.0",
            author = "Vela Built-in",
            category = "Reading",
            matchPattern = "*://*/*",
            runAt = "document_end",
            cssCode = """
                aside, nav, footer, .sidebar, .related-posts, .comments-section {
                    display: none !important;
                }
                article, main, .content, .post-body {
                    max-width: 720px !important;
                    margin: 0 auto !important;
                    padding: 16px !important;
                    font-size: 18px !important;
                    line-height: 1.75 !important;
                }
            """.trimIndent(),
            jsCode = "",
            enabled = false,
            builtIn = true
        ),
        ExtensionEntity(
            name = "Force Copy & Text Select",
            description = "Re-enables text selection, copying, and context menus on websites that try to lock user content.",
            version = "1.1.0",
            author = "Vela Built-in",
            category = "Productivity",
            matchPattern = "*://*/*",
            runAt = "document_end",
            cssCode = """
                *, body, p, div, span {
                    -webkit-user-select: text !important;
                    user-select: text !important;
                }
            """.trimIndent(),
            jsCode = """
                (function() {
                    ['copy','cut','selectstart','contextmenu'].forEach(function(evt) {
                        document.addEventListener(evt, function(e) { e.stopPropagation(); }, true);
                    });
                    document.oncopy = null;
                    document.oncontextmenu = null;
                    document.onselectstart = null;
                })();
            """.trimIndent(),
            enabled = true,
            builtIn = true
        ),
        ExtensionEntity(
            name = "Tracking Param Cleaner",
            description = "Automatically cleans utm_*, fbclid, gclid, and ref tracking parameters from page URLs using History API.",
            version = "1.3.1",
            author = "Vela Built-in",
            category = "Privacy",
            matchPattern = "*://*/*",
            runAt = "document_end",
            jsCode = """
                (function() {
                    try {
                        var url = new URL(window.location.href);
                        var bad = ['utm_source','utm_medium','utm_campaign','utm_term','utm_content','fbclid','gclid','igshid','mc_eid'];
                        var changed = false;
                        bad.forEach(function(k) {
                            if (url.searchParams.has(k)) { url.searchParams.delete(k); changed = true; }
                        });
                        if (changed) history.replaceState(null, '', url.toString());
                    } catch (e) {}
                })();
            """.trimIndent(),
            cssCode = "",
            enabled = true,
            builtIn = true
        )
    )

    val coreAdBlockContent = """
        ! Vela Core Ad & Banner Blocklist (EasyList + Hosts Syntax)
        ! Supports ||domain^, 0.0.0.0 host, /path/, @@||allow^, and ##css-selector
        ||doubleclick.net^
        ||googlesyndication.com^
        ||googleadservices.com^
        ||google-analytics.com^
        ||googletagmanager.com^
        ||adservice.google.com^
        ||pagead2.googlesyndication.com^
        ||ads.pubmatic.com^
        ||adnxs.com^
        ||rubiconproject.com^
        ||openx.net^
        ||criteo.com^
        ||criteo.net^
        ||taboola.com^
        ||outbrain.com^
        ||mgid.com^
        ||revcontent.com^
        ||zedo.com^
        ||popads.net^
        ||popcash.net^
        ||propellerads.com^
        ||adcash.com^
        ||exoclick.com^
        ||juicyads.com^
        ||trafficjunky.net^
        ||media.net^
        ||amazon-adsystem.com^
        ||moatads.com^
        ||quantserve.com^
        ||scorecardresearch.com^
        ||advertising.com^
        ||adform.net^
        ||admob.com^
        ||applovin.com^
        ||unityads.unity3d.com^
        ||chartboost.com^
        ||vungle.com^
        ||ironsrc.com^
        ||inmobi.com^
        ||flurry.com^
        0.0.0.0 ad.doubleclick.net
        0.0.0.0 pixel.advertising.com
        0.0.0.0 stats.g.doubleclick.net
        0.0.0.0 securepubads.g.doubleclick.net
        0.0.0.0 tpc.googlesyndication.com
        0.0.0.0 ads.yahoo.com
        0.0.0.0 analytics.yahoo.com
        0.0.0.0 events.reddit.com
        0.0.0.0 ads.linkedin.com
        0.0.0.0 px.ads.linkedin.com
        /pagead/
        /adserver/
        /adbanner/
        /ads/js/
        /banner_ads/
        ##.ad-banner
        ##.ad-slot
        ##.adsbygoogle
        ##.sponsored-content
        ##[data-ad-unit]
        ##[id^="div-gpt-ad"]
        @@||fonts.googleapis.com^
        @@||fonts.gstatic.com^
    """.trimIndent()

    val privacyTrackerContent = """
        ! Vela Anti-Tracker & Telemetry Shield
        ||connect.facebook.net^
        ||pixel.facebook.com^
        ||analytics.tiktok.com^
        ||bat.bing.com^
        ||hotjar.com^
        ||fullstory.com^
        ||mouseflow.com^
        ||luckyorange.com^
        ||crazyegg.com^
        ||mixpanel.com^
        ||segment.io^
        ||segment.com^
        ||amplitude.com^
        ||heapanalytics.com^
        ||clarity.ms^
        ||newrelic.com^
        ||nr-data.net^
        ||bugsnag.com^
        ||sentry.io^
        ||branch.io^
        ||appsflyer.com^
        ||adjust.com^
        ||kochava.com^
        ||fingerprintjs.com^
        ||fpjs.io^
        0.0.0.0 telemetry.sdk.inmobi.com
        0.0.0.0 log-ingestion.tiktokv.com
        0.0.0.0 tr.snapchat.com
        0.0.0.0 ads-api.twitter.com
        0.0.0.0 analytics.twitter.com
    """.trimIndent()

    fun countActiveRules(content: String): Int = content
        .lineSequence()
        .map { it.trim() }
        .count { it.isNotEmpty() && !it.startsWith("!") && !it.startsWith("#") || it.startsWith("##") }

    val starterAdRules: List<AdRuleEntity> = listOf(
        AdRuleEntity(
            name = "Vela Core Ads & Pop-ups",
            description = "Blocks major ad networks, video prerolls, pop-under scripts, and sponsored banners.",
            sourceLabel = "Built-in EasyList",
            content = coreAdBlockContent,
            ruleCount = countActiveRules(coreAdBlockContent),
            enabled = true,
            builtIn = true
        ),
        AdRuleEntity(
            name = "Anti-Tracker & Telemetry",
            description = "Stops cross-site tracking pixels, session recorders, and browser fingerprinting scripts.",
            sourceLabel = "Built-in Privacy",
            content = privacyTrackerContent,
            ruleCount = countActiveRules(privacyTrackerContent),
            enabled = true,
            builtIn = true
        )
    )

    val starterDictEntries: List<DictEntryEntity> = listOf(
        // Greetings & Everyday
        DictEntryEntity(word = "hello", burmese = "မင်္ဂလာပါ", pronunciation = "min-ga-la-ba", partOfSpeech = "interjection", category = "Everyday", exampleEn = "Hello, welcome to Vela Browser.", exampleMy = "မင်္ဂလာပါ၊ Vela Browser မှ ကြိုဆိုပါတယ်။"),
        DictEntryEntity(word = "welcome", burmese = "ကြိုဆိုပါတယ်", pronunciation = "kyo-so-ba-de", partOfSpeech = "verb", category = "Everyday", exampleEn = "Welcome back!", exampleMy = "ပြန်လည်ကြိုဆိုပါတယ်။"),
        DictEntryEntity(word = "thank you", burmese = "ကျေးဇူးတင်ပါတယ်", pronunciation = "kye-zu-tin-ba-de", partOfSpeech = "phrase", category = "Everyday", exampleEn = "Thank you for your help.", exampleMy = "အကူအညီအတွက် ကျေးဇူးတင်ပါတယ်။"),
        DictEntryEntity(word = "please", burmese = "ကျေးဇူးပြု၍", pronunciation = "kye-zu-pyu-ywe", partOfSpeech = "adverb", category = "Everyday", exampleEn = "Please wait a moment.", exampleMy = "ကျေးဇူးပြု၍ ခဏစောင့်ပါ။"),
        DictEntryEntity(word = "sorry", burmese = "တောင်းပန်ပါတယ်", pronunciation = "taung-ban-ba-de", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Sorry for the delay.", exampleMy = "နောက်ကျမှုအတွက် တောင်းပန်ပါတယ်။"),
        DictEntryEntity(word = "yes", burmese = "ဟုတ်ကဲ့", pronunciation = "hoke-ke", partOfSpeech = "adverb", category = "Everyday", exampleEn = "Yes, I agree.", exampleMy = "ဟုတ်ကဲ့၊ ကျွန်တော်သဘောတူပါတယ်။"),
        DictEntryEntity(word = "no", burmese = "မဟုတ်ပါ", pronunciation = "ma-hoke-ba", partOfSpeech = "adverb", category = "Everyday", exampleEn = "No, thank you.", exampleMy = "မဟုတ်ပါ၊ ကျေးဇူးတင်ပါတယ်။"),
        DictEntryEntity(word = "good", burmese = "ကောင်းသော", pronunciation = "kaung-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "This is a good idea.", exampleMy = "ဒါဟာ ကောင်းတဲ့အကြံပါ။"),
        DictEntryEntity(word = "bad", burmese = "မကောင်းသော", pronunciation = "ma-kaung-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Bad connection.", exampleMy = "ချိတ်ဆက်မှု မကောင်းပါ။"),
        DictEntryEntity(word = "morning", burmese = "မနက်ခင်း", pronunciation = "ma-net-khin", partOfSpeech = "noun", category = "Everyday", exampleEn = "Good morning!", exampleMy = "မင်္ဂလာမနက်ခင်းပါ။"),
        DictEntryEntity(word = "night", burmese = "ည", pronunciation = "nya", partOfSpeech = "noun", category = "Everyday", exampleEn = "Good night.", exampleMy = "ကောင်းသောညပါ။"),
        DictEntryEntity(word = "friend", burmese = "သူငယ်ချင်း", pronunciation = "thu-nge-chin", partOfSpeech = "noun", category = "Everyday", exampleEn = "She is my friend.", exampleMy = "သူမက ကျွန်တော့်သူငယ်ချင်းပါ။"),
        DictEntryEntity(word = "family", burmese = "မိသားစု", pronunciation = "mi-tha-zu", partOfSpeech = "noun", category = "Everyday", exampleEn = "I love my family.", exampleMy = "ကျွန်တော့်မိသားစုကို ချစ်ပါတယ်။"),
        DictEntryEntity(word = "home", burmese = "အိမ်", pronunciation = "ein", partOfSpeech = "noun", category = "Everyday", exampleEn = "Go back home.", exampleMy = "အိမ်ပြန်သွားပါ။"),
        DictEntryEntity(word = "water", burmese = "ရေ", pronunciation = "ye", partOfSpeech = "noun", category = "Everyday", exampleEn = "Drink clean water.", exampleMy = "သန့်ရှင်းသောရေကို သောက်ပါ။"),
        DictEntryEntity(word = "food", burmese = "အစားအစာ", pronunciation = "a-sa-a-sa", partOfSpeech = "noun", category = "Everyday", exampleEn = "Delicious food.", exampleMy = "အရသာရှိသော အစားအစာ။"),
        DictEntryEntity(word = "time", burmese = "အချိန်", pronunciation = "a-chain", partOfSpeech = "noun", category = "Everyday", exampleEn = "What time is it?", exampleMy = "ဘယ်နှနာရီရှိပြီလဲ။"),
        DictEntryEntity(word = "today", burmese = "ဒီနေ့", pronunciation = "di-ne", partOfSpeech = "noun", category = "Everyday", exampleEn = "Today is sunny.", exampleMy = "ဒီနေ့ နေသာတယ်။"),
        DictEntryEntity(word = "tomorrow", burmese = "မနက်ဖြန်", pronunciation = "ma-net-phyan", partOfSpeech = "noun", category = "Everyday", exampleEn = "See you tomorrow.", exampleMy = "မနက်ဖြန် တွေ့မယ်။"),
        DictEntryEntity(word = "yesterday", burmese = "မနေ့က", pronunciation = "ma-ne-ka", partOfSpeech = "noun", category = "Everyday", exampleEn = "It rained yesterday.", exampleMy = "မနေ့က မိုးရွာခဲ့တယ်။"),
        DictEntryEntity(word = "love", burmese = "ချစ်ခြင်း", pronunciation = "chit-chin", partOfSpeech = "noun/verb", category = "Everyday", exampleEn = "Love and peace.", exampleMy = "ချစ်ခြင်းနှင့် ငြိမ်းချမ်းခြင်း။"),
        DictEntryEntity(word = "happy", burmese = "ပျော်ရွှင်သော", pronunciation = "pyaw-shwin-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "I feel happy today.", exampleMy = "ဒီနေ့ ပျော်ရွှင်မိတယ်။"),
        DictEntryEntity(word = "help", burmese = "အကူအညီ / ကူညီသည်", pronunciation = "a-ku-a-nyi", partOfSpeech = "noun/verb", category = "Everyday", exampleEn = "Can you help me?", exampleMy = "ကျွန်တော့်ကို ကူညီနိုင်မလား။"),
        DictEntryEntity(word = "work", burmese = "အလုပ်", pronunciation = "a-loke", partOfSpeech = "noun/verb", category = "Everyday", exampleEn = "Hard work pays off.", exampleMy = "ကြိုးစားအားထုတ်မှုက အကျိုးပေးတယ်။"),
        DictEntryEntity(word = "money", burmese = "ငွေ", pronunciation = "ngwe", partOfSpeech = "noun", category = "Everyday", exampleEn = "Save money.", exampleMy = "ငွေစုပါ။"),
        DictEntryEntity(word = "life", burmese = "ဘဝ", pronunciation = "ba-wa", partOfSpeech = "noun", category = "Everyday", exampleEn = "Enjoy your life.", exampleMy = "သင့်ဘဝကို ပျော်ရွှင်စွာ ဖြတ်သန်းပါ။"),
        DictEntryEntity(word = "world", burmese = "ကမ္ဘာ", pronunciation = "ga-ba", partOfSpeech = "noun", category = "Everyday", exampleEn = "Around the world.", exampleMy = "ကမ္ဘာတစ်ဝှမ်းလုံး။"),
        DictEntryEntity(word = "peace", burmese = "ငြိမ်းချမ်းရေး", pronunciation = "nyein-chan-ye", partOfSpeech = "noun", category = "Everyday", exampleEn = "Peace of mind.", exampleMy = "စိတ်ငြိမ်းချမ်းမှု။"),
        DictEntryEntity(word = "future", burmese = "အနာဂတ်", pronunciation = "a-na-gat", partOfSpeech = "noun", category = "Everyday", exampleEn = "Bright future.", exampleMy = "တောက်ပသော အနာဂတ်။"),
        DictEntryEntity(word = "question", burmese = "မေးခွန်း", pronunciation = "me-khun", partOfSpeech = "noun", category = "Everyday", exampleEn = "Ask a question.", exampleMy = "မေးခွန်းတစ်ခု မေးပါ။"),
        DictEntryEntity(word = "answer", burmese = "အဖြေ", pronunciation = "a-phye", partOfSpeech = "noun/verb", category = "Everyday", exampleEn = "Find the answer.", exampleMy = "အဖြေကို ရှာဖွေပါ။"),
        DictEntryEntity(word = "important", burmese = "အရေးကြီးသော", pronunciation = "a-ye-gyi-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "This message is important.", exampleMy = "ဒီသတင်းက အရေးကြီးပါတယ်။"),
        DictEntryEntity(word = "beautiful", burmese = "လှပသော", pronunciation = "hla-ba-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "A beautiful sunrise.", exampleMy = "လှပသော နေထွက်ချိန်။"),
        DictEntryEntity(word = "easy", burmese = "လွယ်ကူသော", pronunciation = "lwe-ku-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Easy to use.", exampleMy = "အသုံးပြုရ လွယ်ကူသော။"),
        DictEntryEntity(word = "difficult", burmese = "ခက်ခဲသော", pronunciation = "khet-khe-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Not too difficult.", exampleMy = "အရမ်းမခက်ပါဘူး။"),
        DictEntryEntity(word = "new", burmese = "အသစ်", pronunciation = "a-thit", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Open a new tab.", exampleMy = "တက်ဘ်အသစ် ဖွင့်ပါ။"),
        DictEntryEntity(word = "old", burmese = "အဟောင်း / အိုမင်းသော", pronunciation = "a-haung", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Delete old history.", exampleMy = "မှတ်တမ်းအဟောင်းများ ဖျက်ပါ။"),
        DictEntryEntity(word = "big", burmese = "ကြီးသော", pronunciation = "gyi-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Big screen.", exampleMy = "မျက်နှာပြင်ကြီး။"),
        DictEntryEntity(word = "small", burmese = "သေးငယ်သော", pronunciation = "the-nge-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Small file size.", exampleMy = "ဖိုင်အရွယ်အစား သေးငယ်သော။"),
        DictEntryEntity(word = "strong", burmese = "ခိုင်မာသော / အားကောင်းသော", pronunciation = "khaing-ma-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Strong password.", exampleMy = "ခိုင်မာသော စကားဝှက်။"),

        // Tech & Browser
        DictEntryEntity(word = "browser", burmese = "ဝဘ်ဘရောက်ဆာ", pronunciation = "web-browser", partOfSpeech = "noun", category = "Tech", exampleEn = "A fast web browser.", exampleMy = "မြန်ဆန်သော ဝဘ်ဘရောက်ဆာ။"),
        DictEntryEntity(word = "fast", burmese = "မြန်ဆန်သော", pronunciation = "myan-san-thaw", partOfSpeech = "adjective", category = "Tech", exampleEn = "Fast page loading.", exampleMy = "စာမျက်နှာ အမြန်ဖွင့်ခြင်း။"),
        DictEntryEntity(word = "speed", burmese = "အမြန်နှုန်း", pronunciation = "a-myan-hnoun", partOfSpeech = "noun", category = "Tech", exampleEn = "Check network speed.", exampleMy = "ကွန်ရက်အမြန်နှုန်းကို စစ်ဆေးပါ။"),
        DictEntryEntity(word = "search", burmese = "ရှာဖွေသည်", pronunciation = "sha-phwe-thi", partOfSpeech = "verb/noun", category = "Tech", exampleEn = "Search the web.", exampleMy = "ဝဘ်ပေါ်တွင် ရှာဖွေပါ။"),
        DictEntryEntity(word = "translate", burmese = "ဘာသာပြန်သည်", pronunciation = "ba-tha-pyan-thi", partOfSpeech = "verb", category = "Tech", exampleEn = "Translate this page.", exampleMy = "ဒီစာမျက်နှာကို ဘာသာပြန်ပါ။"),
        DictEntryEntity(word = "dictionary", burmese = "အဘိဓာန်", pronunciation = "a-bi-dan", partOfSpeech = "noun", category = "Tech", exampleEn = "English to Burmese dictionary.", exampleMy = "အင်္ဂလိပ်-မြန်မာ အဘိဓာန်။"),
        DictEntryEntity(word = "language", burmese = "ဘာသာစကား", pronunciation = "ba-tha-za-ga", partOfSpeech = "noun", category = "Tech", exampleEn = "Select target language.", exampleMy = "ဘာသာစကားကို ရွေးချယ်ပါ။"),
        DictEntryEntity(word = "bookmark", burmese = "မှတ်သားချက်", pronunciation = "hmat-tha-chet", partOfSpeech = "noun/verb", category = "Tech", exampleEn = "Add a bookmark.", exampleMy = "မှတ်သားချက် ထည့်ပါ။"),
        DictEntryEntity(word = "history", burmese = "မှတ်တမ်း / သမိုင်း", pronunciation = "hmat-tan", partOfSpeech = "noun", category = "Tech", exampleEn = "Clear browsing history.", exampleMy = "ဝင်ကြည့်မှုမှတ်တမ်းကို ရှင်းပါ။"),
        DictEntryEntity(word = "extension", burmese = "တိုးချဲ့လုပ်ဆောင်ချက်", pronunciation = "to-che-loke-saung-chet", partOfSpeech = "noun", category = "Tech", exampleEn = "Enable custom extension.", exampleMy = "စိတ်ကြိုက် extension ကို ဖွင့်ပါ။"),
        DictEntryEntity(word = "download", burmese = "ဒေါင်းလုဒ်ဆွဲသည်", pronunciation = "download-swe-thi", partOfSpeech = "verb/noun", category = "Tech", exampleEn = "Download complete.", exampleMy = "ဒေါင်းလုဒ်ဆွဲခြင်း ပြီးဆုံးပါပြီ။"),
        DictEntryEntity(word = "upload", burmese = "အပ်လုဒ်တင်သည်", pronunciation = "upload-tin-thi", partOfSpeech = "verb/noun", category = "Tech", exampleEn = "Upload a rule file.", exampleMy = "စည်းမျဉ်းဖိုင်တစ်ခု တင်ပါ။"),
        DictEntryEntity(word = "import", burmese = "တင်သွင်းသည်", pronunciation = "tin-thwin-thi", partOfSpeech = "verb", category = "Tech", exampleEn = "Import bookmarks from JSON.", exampleMy = "JSON မှ မှတ်သားချက်များ တင်သွင်းပါ။"),
        DictEntryEntity(word = "export", burmese = "ထုတ်ယူသည်", pronunciation = "htoke-yu-thi", partOfSpeech = "verb", category = "Tech", exampleEn = "Export your settings.", exampleMy = "သင့်ဆက်တင်များကို ထုတ်ယူပါ။"),
        DictEntryEntity(word = "website", burmese = "ဝဘ်ဆိုဒ်", pronunciation = "website", partOfSpeech = "noun", category = "Tech", exampleEn = "Open website.", exampleMy = "ဝဘ်ဆိုဒ်ကို ဖွင့်ပါ။"),
        DictEntryEntity(word = "page", burmese = "စာမျက်နှာ", pronunciation = "sa-myet-hna", partOfSpeech = "noun", category = "Tech", exampleEn = "Reload this page.", exampleMy = "ဒီစာမျက်နှာကို ပြန်ဖွင့်ပါ။"),
        DictEntryEntity(word = "link", burmese = "လင့်ခ် / ချိတ်ဆက်မှု", pronunciation = "link", partOfSpeech = "noun", category = "Tech", exampleEn = "Copy link address.", exampleMy = "လင့်ခ်လိပ်စာကို ကူးယူပါ။"),
        DictEntryEntity(word = "settings", burmese = "ဆက်တင်များ", pronunciation = "set-tin-mya", partOfSpeech = "noun", category = "Tech", exampleEn = "Open browser settings.", exampleMy = "ဘရောက်ဆာဆက်တင်များကို ဖွင့်ပါ။"),
        DictEntryEntity(word = "update", burmese = "အဆင့်မြှင့်တင်သည်", pronunciation = "a-sint-hmyin-tin-thi", partOfSpeech = "verb/noun", category = "Tech", exampleEn = "Rules updated.", exampleMy = "စည်းမျဉ်းများ အဆင့်မြှင့်ပြီးပါပြီ။"),
        DictEntryEntity(word = "cache", burmese = "ယာယီသိုလှောင်မှု", pronunciation = "ya-yi-tho-hlaung-hmu", partOfSpeech = "noun", category = "Tech", exampleEn = "Clear image cache.", exampleMy = "ပုံယာယီသိုလှောင်မှုကို ရှင်းပါ။"),
        DictEntryEntity(word = "cookie", burmese = "ဝဘ်မှတ်တမ်းဖိုင်", pronunciation = "web-hmat-tan-phai", partOfSpeech = "noun", category = "Tech", exampleEn = "Block third-party cookies.", exampleMy = "ပြင်ပ cookie များကို ပိတ်ပါ။"),
        DictEntryEntity(word = "script", burmese = "ကုဒ်ညွှန်ကြားချက်", pronunciation = "code-hnyun-gya-chet", partOfSpeech = "noun", category = "Tech", exampleEn = "Run custom userscript.", exampleMy = "စိတ်ကြိုက် userscript ကို မောင်းနှင်ပါ။"),
        DictEntryEntity(word = "file", burmese = "ဖိုင်", pronunciation = "phai", partOfSpeech = "noun", category = "Tech", exampleEn = "Select a rule file.", exampleMy = "စည်းမျဉ်းဖိုင်တစ်ခု ရွေးပါ။"),
        DictEntryEntity(word = "folder", burmese = "ဖိုလ်ဒါ / ဖိုင်တွဲ", pronunciation = "phai-twe", partOfSpeech = "noun", category = "Tech", exampleEn = "Bookmark folder.", exampleMy = "မှတ်သားချက် ဖိုင်တွဲ။"),
        DictEntryEntity(word = "screen", burmese = "မျက်နှာပြင်", pronunciation = "myet-hna-pyin", partOfSpeech = "noun", category = "Tech", exampleEn = "Dark screen mode.", exampleMy = "အမှောင်မျက်နှာပြင် မုဒ်။"),
        DictEntryEntity(word = "keyboard", burmese = "ကီးဘုတ်", pronunciation = "ki-bote", partOfSpeech = "noun", category = "Tech", exampleEn = "Type on keyboard.", exampleMy = "ကီးဘုတ်ဖြင့် စာရိုက်ပါ။"),
        DictEntryEntity(word = "computer", burmese = "ကွန်ပျူတာ", pronunciation = "kon-pyu-ta", partOfSpeech = "noun", category = "Tech", exampleEn = "Desktop computer view.", exampleMy = "ကွန်ပျူတာ မျက်နှာပြင်ပုံစံ။"),
        DictEntryEntity(word = "internet", burmese = "အင်တာနက်", pronunciation = "in-ta-net", partOfSpeech = "noun", category = "Tech", exampleEn = "No internet connection.", exampleMy = "အင်တာနက်ချိတ်ဆက်မှု မရှိပါ။"),
        DictEntryEntity(word = "network", burmese = "ကွန်ရက်", pronunciation = "kun-yet", partOfSpeech = "noun", category = "Tech", exampleEn = "Secure network.", exampleMy = "လုံခြုံသော ကွန်ရက်။"),
        DictEntryEntity(word = "server", burmese = "ဆာဗာ", pronunciation = "sa-ba", partOfSpeech = "noun", category = "Tech", exampleEn = "Connect to DNS server.", exampleMy = "DNS ဆာဗာသို့ ချိတ်ဆက်ပါ။"),
        DictEntryEntity(word = "data", burmese = "ဒေတာ / အချက်အလက်", pronunciation = "de-ta", partOfSpeech = "noun", category = "Tech", exampleEn = "Save mobile data.", exampleMy = "မိုဘိုင်းဒေတာ ချွေတာပါ။"),
        DictEntryEntity(word = "memory", burmese = "မှတ်ဉာဏ်", pronunciation = "hmat-nyan", partOfSpeech = "noun", category = "Tech", exampleEn = "Low memory usage.", exampleMy = "မှတ်ဉာဏ်သုံးစွဲမှု နည်းပါးသော။"),
        DictEntryEntity(word = "code", burmese = "ကုဒ်", pronunciation = "code", partOfSpeech = "noun", category = "Tech", exampleEn = "Edit JavaScript code.", exampleMy = "JavaScript ကုဒ်ကို ပြင်ဆင်ပါ။"),
        DictEntryEntity(word = "error", burmese = "အမှား", pronunciation = "a-hma", partOfSpeech = "noun", category = "Tech", exampleEn = "Fix the error.", exampleMy = "အမှားကို ပြင်ဆင်ပါ။"),
        DictEntryEntity(word = "version", burmese = "ဗားရှင်း", pronunciation = "ba-shin", partOfSpeech = "noun", category = "Tech", exampleEn = "Latest version.", exampleMy = "နောက်ဆုံးထွက် ဗားရှင်း။"),

        // Privacy & Security
        DictEntryEntity(word = "privacy", burmese = "ကိုယ်ရေးလုံခြုံမှု", pronunciation = "ko-ye-lon-gyon-hmu", partOfSpeech = "noun", category = "Privacy", exampleEn = "Protect your privacy.", exampleMy = "သင့်ကိုယ်ရေးလုံခြုံမှုကို ကာကွယ်ပါ။"),
        DictEntryEntity(word = "security", burmese = "လုံခြုံရေး", pronunciation = "lon-gyon-ye", partOfSpeech = "noun", category = "Privacy", exampleEn = "Advanced security controls.", exampleMy = "အဆင့်မြင့် လုံခြုံရေးထိန်းချုပ်မှုများ။"),
        DictEntryEntity(word = "private", burmese = "သီးသန့် / လျှို့ဝှက်", pronunciation = "thi-thant", partOfSpeech = "adjective", category = "Privacy", exampleEn = "Private browsing tab.", exampleMy = "သီးသန့် ရှာဖွေမှု တက်ဘ်။"),
        DictEntryEntity(word = "incognito", burmese = "အမည်မဖော်သော သီးသန့်မုဒ်", pronunciation = "a-myi-ma-phaw-thaw", partOfSpeech = "adjective", category = "Privacy", exampleEn = "Open in incognito mode.", exampleMy = "သီးသန့်မုဒ်ဖြင့် ဖွင့်ပါ။"),
        DictEntryEntity(word = "shield", burmese = "ဒိုင်း / အကာအကွယ်", pronunciation = "daing", partOfSpeech = "noun/verb", category = "Privacy", exampleEn = "Ad shield is active.", exampleMy = "ကြော်ငြာအကာအကွယ် ဖွင့်ထားပါတယ်။"),
        DictEntryEntity(word = "block", burmese = "ပိတ်ဆို့သည် / တားဆီးသည်", pronunciation = "peit-so-thi", partOfSpeech = "verb/noun", category = "Privacy", exampleEn = "Block annoying ads.", exampleMy = "စိတ်အနှောင့်အယှက်ဖြစ်စေသော ကြော်ငြာများကို ပိတ်ဆို့ပါ။"),
        DictEntryEntity(word = "allow", burmese = "ခွင့်ပြုသည်", pronunciation = "khwint-pyu-thi", partOfSpeech = "verb", category = "Privacy", exampleEn = "Allow this website.", exampleMy = "ဒီဝဘ်ဆိုဒ်ကို ခွင့်ပြုပါ။"),
        DictEntryEntity(word = "tracker", burmese = "ခြေရာခံကိရိယာ", pronunciation = "che-ya-khan", partOfSpeech = "noun", category = "Privacy", exampleEn = "Three trackers blocked.", exampleMy = "ခြေရာခံကိရိယာ ၃ ခု ပိတ်ဆို့ခဲ့သည်။"),
        DictEntryEntity(word = "advertisement", burmese = "ကြော်ငြာ", pronunciation = "kyaw-nya", partOfSpeech = "noun", category = "Privacy", exampleEn = "Hide advertisement banners.", exampleMy = "ကြော်ငြာဘန်နာများကို ဖျောက်ပါ။"),
        DictEntryEntity(word = "proxy", burmese = "ကြားခံဆာဗာ", pronunciation = "kya-khan-sa-ba", partOfSpeech = "noun", category = "Privacy", exampleEn = "Custom proxy profile.", exampleMy = "စိတ်ကြိုက် ကြားခံဆာဗာ။"),
        DictEntryEntity(word = "tunnel", burmese = "လုံခြုံချိတ်ဆက်လမ်းကြောင်း", pronunciation = "lon-gyon-lan-gyaung", partOfSpeech = "noun", category = "Privacy", exampleEn = "Encrypted VPN tunnel.", exampleMy = "ကုဒ်ဝှက်ထားသော VPN လမ်းကြောင်း။"),
        DictEntryEntity(word = "encrypt", burmese = "ကုဒ်ဝှက်သည်", pronunciation = "code-hwet-thi", partOfSpeech = "verb", category = "Privacy", exampleEn = "Encrypt your traffic.", exampleMy = "သင့်ဒေတာအသွားအလာကို ကုဒ်ဝှက်ပါ။"),
        DictEntryEntity(word = "password", burmese = "စကားဝှက်", pronunciation = "sa-ga-hwet", partOfSpeech = "noun", category = "Privacy", exampleEn = "Never share your password.", exampleMy = "သင့်စကားဝှက်ကို ဘယ်တော့မှ မမျှဝေပါနှင့်။"),
        DictEntryEntity(word = "safe", burmese = "ဘေးကင်းသော", pronunciation = "be-gin-thaw", partOfSpeech = "adjective", category = "Privacy", exampleEn = "Safe browsing enabled.", exampleMy = "ဘေးကင်းသော ရှာဖွေမှု ဖွင့်ထားပါတယ်။"),
        DictEntryEntity(word = "danger", burmese = "အန္တရာယ်", pronunciation = "an-ta-ye", partOfSpeech = "noun", category = "Privacy", exampleEn = "Beware of dangerous links.", exampleMy = "အန္တရာယ်ရှိသော လင့်ခ်များကို သတိထားပါ။"),
        DictEntryEntity(word = "rule", burmese = "စည်းမျဉ်း", pronunciation = "si-myin", partOfSpeech = "noun", category = "Privacy", exampleEn = "Add a custom rule.", exampleMy = "စိတ်ကြိုက်စည်းမျဉ်းတစ်ခု ထည့်ပါ။"),
        DictEntryEntity(word = "filter", burmese = "စစ်ထုတ်မှု", pronunciation = "sit-htoke-hmu", partOfSpeech = "noun/verb", category = "Privacy", exampleEn = "Filter unwanted scripts.", exampleMy = "မလိုလားအပ်သော script များကို စစ်ထုတ်ပါ။"),
        DictEntryEntity(word = "permission", burmese = "ခွင့်ပြုချက်", pronunciation = "khwint-pyu-chet", partOfSpeech = "noun", category = "Privacy", exampleEn = "Location permission.", exampleMy = "တည်နေရာ ခွင့်ပြုချက်။"),
        DictEntryEntity(word = "warning", burmese = "သတိပေးချက်", pronunciation = "tha-di-pe-chet", partOfSpeech = "noun", category = "Privacy", exampleEn = "Security warning.", exampleMy = "လုံခြုံရေး သတိပေးချက်။"),
        DictEntryEntity(word = "protect", burmese = "ကာကွယ်သည်", pronunciation = "ka-kwe-thi", partOfSpeech = "verb", category = "Privacy", exampleEn = "Protect personal data.", exampleMy = "ကိုယ်ရေးအချက်အလက်ကို ကာကွယ်ပါ။"),
        DictEntryEntity(word = "anonymous", burmese = "အမည်မသိ / ဖုံးကွယ်ထားသော", pronunciation = "a-myi-ma-thi", partOfSpeech = "adjective", category = "Privacy", exampleEn = "Browse anonymously.", exampleMy = "အမည်မဖော်ဘဲ ရှာဖွေပါ။"),
        DictEntryEntity(word = "delete", burmese = "ဖျက်သည်", pronunciation = "phyet-thi", partOfSpeech = "verb", category = "Privacy", exampleEn = "Delete saved data.", exampleMy = "သိမ်းဆည်းထားသော ဒေတာကို ဖျက်ပါ။"),
        DictEntryEntity(word = "clear", burmese = "ရှင်းလင်းသည်", pronunciation = "shin-lin-thi", partOfSpeech = "verb/adjective", category = "Privacy", exampleEn = "Clear cookies now.", exampleMy = "Cookie များကို အခုရှင်းပါ။"),
        DictEntryEntity(word = "trust", burmese = "ယုံကြည်သည်", pronunciation = "yon-kyi-thi", partOfSpeech = "verb/noun", category = "Privacy", exampleEn = "Trusted website.", exampleMy = "ယုံကြည်စိတ်ချရသော ဝဘ်ဆိုဒ်။"),
        DictEntryEntity(word = "verify", burmese = "အတည်ပြုသည်", pronunciation = "a-ti-pyu-thi", partOfSpeech = "verb", category = "Privacy", exampleEn = "Verify SSL certificate.", exampleMy = "SSL လက်မှတ်ကို အတည်ပြုပါ။"),

        // Verbs & Actions
        DictEntryEntity(word = "open", burmese = "ဖွင့်သည်", pronunciation = "phwint-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Open the menu.", exampleMy = "မီနူးကို ဖွင့်ပါ။"),
        DictEntryEntity(word = "close", burmese = "ပိတ်သည်", pronunciation = "peit-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Close all tabs.", exampleMy = "တက်ဘ်အားလုံးကို ပိတ်ပါ။"),
        DictEntryEntity(word = "read", burmese = "ဖတ်သည်", pronunciation = "phat-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Read the news.", exampleMy = "သတင်းဖတ်ပါ။"),
        DictEntryEntity(word = "write", burmese = "ရေးသည်", pronunciation = "ye-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Write a note.", exampleMy = "မှတ်စုရေးပါ။"),
        DictEntryEntity(word = "speak", burmese = "ပြောသည်", pronunciation = "pyaw-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Speak clearly.", exampleMy = "ရှင်းလင်းစွာ ပြောပါ။"),
        DictEntryEntity(word = "listen", burmese = "နားထောင်သည်", pronunciation = "na-htaung-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Listen to pronunciation.", exampleMy = "အသံထွက်ကို နားထောင်ပါ။"),
        DictEntryEntity(word = "learn", burmese = "သင်ယူသည်", pronunciation = "thin-yu-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Learn something new every day.", exampleMy = "နေ့တိုင်း အသစ်တစ်ခု သင်ယူပါ။"),
        DictEntryEntity(word = "study", burmese = "လေ့လာသည်", pronunciation = "le-la-thi", partOfSpeech = "verb/noun", category = "Actions", exampleEn = "Study English.", exampleMy = "အင်္ဂလိပ်စာ လေ့လာပါ။"),
        DictEntryEntity(word = "understand", burmese = "နားလည်သည်", pronunciation = "na-le-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "I understand now.", exampleMy = "အခု နားလည်ပါပြီ။"),
        DictEntryEntity(word = "remember", burmese = "မှတ်မိသည်", pronunciation = "hmat-mi-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Remember this word.", exampleMy = "ဒီစကားလုံးကို မှတ်ထားပါ။"),
        DictEntryEntity(word = "forget", burmese = "မေ့သည်", pronunciation = "me-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Do not forget.", exampleMy = "မမေ့ပါနှင့်။"),
        DictEntryEntity(word = "copy", burmese = "ကူးယူသည်", pronunciation = "ku-yu-thi", partOfSpeech = "verb/noun", category = "Actions", exampleEn = "Copy text.", exampleMy = "စာသားကို ကူးယူပါ။"),
        DictEntryEntity(word = "paste", burmese = "ကူးထည့်သည်", pronunciation = "ku-hte-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Paste link here.", exampleMy = "လင့်ခ်ကို ဒီမှာထည့်ပါ။"),
        DictEntryEntity(word = "share", burmese = "မျှဝေသည်", pronunciation = "hmya-we-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Share this article.", exampleMy = "ဒီဆောင်းပါးကို မျှဝေပါ။"),
        DictEntryEntity(word = "save", burmese = "သိမ်းဆည်းသည်", pronunciation = "thein-si-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Save changes.", exampleMy = "ပြောင်းလဲမှုများကို သိမ်းဆည်းပါ။"),
        DictEntryEntity(word = "edit", burmese = "ပြင်ဆင်သည်", pronunciation = "pyin-sin-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Edit extension script.", exampleMy = "extension ကုဒ်ကို ပြင်ဆင်ပါ။"),
        DictEntryEntity(word = "create", burmese = "ဖန်တီးသည်", pronunciation = "phan-ti-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Create a new profile.", exampleMy = "ပရိုဖိုင်အသစ် ဖန်တီးပါ။"),
        DictEntryEntity(word = "add", burmese = "ထည့်သည်", pronunciation = "hte-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Add custom rule.", exampleMy = "စိတ်ကြိုက်စည်းမျဉ်း ထည့်ပါ။"),
        DictEntryEntity(word = "remove", burmese = "ဖယ်ရှားသည်", pronunciation = "phe-sha-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Remove tracker.", exampleMy = "ခြေရာခံကိရိယာကို ဖယ်ရှားပါ။"),
        DictEntryEntity(word = "start", burmese = "စတင်သည်", pronunciation = "sa-tin-thi", partOfSpeech = "verb/noun", category = "Actions", exampleEn = "Start browsing.", exampleMy = "ရှာဖွေမှု စတင်ပါ။"),
        DictEntryEntity(word = "stop", burmese = "ရပ်တန့်သည်", pronunciation = "yat-tant-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Stop loading.", exampleMy = "ဖွင့်နေခြင်းကို ရပ်ပါ။"),
        DictEntryEntity(word = "reload", burmese = "ပြန်လည်ဖွင့်သည်", pronunciation = "pyan-le-phwint-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Reload page.", exampleMy = "စာမျက်နှာကို ပြန်ဖွင့်ပါ။"),
        DictEntryEntity(word = "choose", burmese = "ရွေးချယ်သည်", pronunciation = "ywe-che-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Choose a language.", exampleMy = "ဘာသာစကားတစ်ခု ရွေးချယ်ပါ။"),
        DictEntryEntity(word = "connect", burmese = "ချိတ်ဆက်သည်", pronunciation = "cheit-set-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Connect safely.", exampleMy = "လုံခြုံစွာ ချိတ်ဆက်ပါ။"),
        DictEntryEntity(word = "check", burmese = "စစ်ဆေးသည်", pronunciation = "sit-se-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Check status.", exampleMy = "အခြေအနေကို စစ်ဆေးပါ။"),
        DictEntryEntity(word = "enable", burmese = "ဖွင့်သည် / အသက်သွင်းသည်", pronunciation = "a-thet-thwin-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Enable ad blocker.", exampleMy = "ကြော်ငြာပိတ်စနစ်ကို ဖွင့်ပါ။"),
        DictEntryEntity(word = "disable", burmese = "ပိတ်ထားသည်", pronunciation = "peit-hta-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Disable temporarily.", exampleMy = "ခေတ္တပိတ်ထားပါ။"),
        DictEntryEntity(word = "wait", burmese = "စောင့်သည်", pronunciation = "saunt-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Wait a second.", exampleMy = "တစ်စက္ကန့် စောင့်ပါ။"),
        DictEntryEntity(word = "find", burmese = "ရှာတွေ့သည်", pronunciation = "sha-twe-thi", partOfSpeech = "verb", category = "Actions", exampleEn = "Find in page.", exampleMy = "စာမျက်နှာအတွင်း ရှာပါ။"),
        DictEntryEntity(word = "sync", burmese = "ထပ်တူညီစေသည်", pronunciation = "htat-tu-nyi-se-thi", partOfSpeech = "verb/noun", category = "Actions", exampleEn = "Sync bookmarks.", exampleMy = "မှတ်သားချက်များကို ထပ်တူညီစေပါ။"),

        // Travel, News & Places
        DictEntryEntity(word = "myanmar", burmese = "မြန်မာ", pronunciation = "myan-ma", partOfSpeech = "noun", category = "Travel", exampleEn = "Explore Myanmar culture.", exampleMy = "မြန်မာ့ယဉ်ကျေးမှုကို လေ့လာပါ။"),
        DictEntryEntity(word = "yangon", burmese = "ရန်ကုန်", pronunciation = "yan-gon", partOfSpeech = "noun", category = "Travel", exampleEn = "Yangon is a lively city.", exampleMy = "ရန်ကုန်သည် စည်ကားသောမြို့ဖြစ်သည်။"),
        DictEntryEntity(word = "mandalay", burmese = "မန္တလေး", pronunciation = "man-da-le", partOfSpeech = "noun", category = "Travel", exampleEn = "Travel to Mandalay.", exampleMy = "မန္တလေးသို့ ခရီးသွားပါ။"),
        DictEntryEntity(word = "bagan", burmese = "ပုဂံ", pronunciation = "ba-gan", partOfSpeech = "noun", category = "Travel", exampleEn = "Ancient pagodas of Bagan.", exampleMy = "ပုဂံ၏ ရှေးဟောင်းစေတီပုထိုးများ။"),
        DictEntryEntity(word = "airport", burmese = "လေဆိပ်", pronunciation = "le-seik", partOfSpeech = "noun", category = "Travel", exampleEn = "Where is the airport?", exampleMy = "လေဆိပ် ဘယ်မှာလဲ။"),
        DictEntryEntity(word = "hotel", burmese = "ဟိုတယ်", pronunciation = "ho-tel", partOfSpeech = "noun", category = "Travel", exampleEn = "Book a hotel room.", exampleMy = "ဟိုတယ်အခန်း ကြိုတင်မှာယူပါ။"),
        DictEntryEntity(word = "map", burmese = "မြေပုံ", pronunciation = "mye-bon", partOfSpeech = "noun", category = "Travel", exampleEn = "Open the city map.", exampleMy = "မြို့မြေပုံကို ဖွင့်ပါ။"),
        DictEntryEntity(word = "road", burmese = "လမ်း", pronunciation = "lan", partOfSpeech = "noun", category = "Travel", exampleEn = "Main road.", exampleMy = "လမ်းမကြီး။"),
        DictEntryEntity(word = "ticket", burmese = "လက်မှတ်", pronunciation = "let-hmat", partOfSpeech = "noun", category = "Travel", exampleEn = "Buy a bus ticket.", exampleMy = "ဘတ်စ်ကားလက်မှတ် ဝယ်ပါ။"),
        DictEntryEntity(word = "weather", burmese = "ရာသီဥတု", pronunciation = "ya-thi-u-tu", partOfSpeech = "noun", category = "Travel", exampleEn = "Check the weather.", exampleMy = "ရာသီဥတုကို စစ်ဆေးပါ။"),
        DictEntryEntity(word = "news", burmese = "သတင်း", pronunciation = "tha-din", partOfSpeech = "noun", category = "News", exampleEn = "Latest world news.", exampleMy = "နောက်ဆုံးရ ကမ္ဘာ့သတင်းများ။"),
        DictEntryEntity(word = "article", burmese = "ဆောင်းပါး", pronunciation = "saung-ba", partOfSpeech = "noun", category = "News", exampleEn = "Interesting article.", exampleMy = "စိတ်ဝင်စားစရာ ဆောင်းပါး။"),
        DictEntryEntity(word = "education", burmese = "ပညာရေး", pronunciation = "pyin-nya-ye", partOfSpeech = "noun", category = "News", exampleEn = "Online education.", exampleMy = "အွန်လိုင်းပညာရေး။"),
        DictEntryEntity(word = "health", burmese = "ကျန်းမာရေး", pronunciation = "kyan-ma-ye", partOfSpeech = "noun", category = "News", exampleEn = "Health tips.", exampleMy = "ကျန်းမာရေး အကြံပြုချက်များ။"),
        DictEntryEntity(word = "science", burmese = "သိပ္ပံ", pronunciation = "theik-pan", partOfSpeech = "noun", category = "News", exampleEn = "Science and technology.", exampleMy = "သိပ္ပံနှင့် နည်းပညာ။"),
        DictEntryEntity(word = "technology", burmese = "နည်းပညာ", pronunciation = "ni-pyin-nya", partOfSpeech = "noun", category = "News", exampleEn = "Modern technology.", exampleMy = "ခေတ်မီနည်းပညာ။"),
        DictEntryEntity(word = "business", burmese = "စီးပွားရေး", pronunciation = "si-pwa-ye", partOfSpeech = "noun", category = "News", exampleEn = "Global business.", exampleMy = "ကမ္ဘာ့စီးပွားရေး။"),
        DictEntryEntity(word = "market", burmese = "ဈေး / စျေးကွက်", pronunciation = "ze-kwet", partOfSpeech = "noun", category = "News", exampleEn = "Financial market.", exampleMy = "ဘဏ္ဍာရေးစျေးကွက်။"),
        DictEntryEntity(word = "sport", burmese = "အားကစား", pronunciation = "a-ka-za", partOfSpeech = "noun", category = "News", exampleEn = "Football sport news.", exampleMy = "ဘောလုံးအားကစားသတင်း။"),
        DictEntryEntity(word = "music", burmese = "ဂီတ", pronunciation = "gi-ta", partOfSpeech = "noun", category = "Everyday", exampleEn = "Listen to music.", exampleMy = "ဂီတ နားထောင်ပါ။"),
        DictEntryEntity(word = "book", burmese = "စာအုပ်", pronunciation = "sa-oke", partOfSpeech = "noun", category = "Everyday", exampleEn = "Read a good book.", exampleMy = "စာအုပ်ကောင်းတစ်အုပ် ဖတ်ပါ။"),
        DictEntryEntity(word = "school", burmese = "ကျောင်း", pronunciation = "kyaung", partOfSpeech = "noun", category = "Everyday", exampleEn = "Go to school.", exampleMy = "ကျောင်းသွားပါ။"),
        DictEntryEntity(word = "doctor", burmese = "ဆရာဝန်", pronunciation = "sa-ya-wun", partOfSpeech = "noun", category = "Travel", exampleEn = "Visit the doctor.", exampleMy = "ဆရာဝန်နှင့် ပြသပါ။"),
        DictEntryEntity(word = "hospital", burmese = "ဆေးရုံ", pronunciation = "se-yon", partOfSpeech = "noun", category = "Travel", exampleEn = "Nearest hospital.", exampleMy = "အနီးဆုံး ဆေးရုံ။"),
        DictEntryEntity(word = "price", burmese = "ဈေးနှုန်း", pronunciation = "ze-hnoun", partOfSpeech = "noun", category = "Everyday", exampleEn = "What is the price?", exampleMy = "ဈေးနှုန်း ဘယ်လောက်လဲ။"),
        DictEntryEntity(word = "free", burmese = "အခမဲ့ / လွတ်လပ်သော", pronunciation = "a-kha-me", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Free knowledge.", exampleMy = "အခမဲ့ ဗဟုသုတ။"),
        DictEntryEntity(word = "power", burmese = "စွမ်းအား", pronunciation = "swan-a", partOfSpeech = "noun", category = "Tech", exampleEn = "Enhanced browsing power.", exampleMy = "မြှင့်တင်ထားသော ရှာဖွေမှုစွမ်းအား။"),
        DictEntryEntity(word = "freedom", burmese = "လွတ်လပ်မှု", pronunciation = "lut-lat-hmu", partOfSpeech = "noun", category = "Privacy", exampleEn = "Digital freedom.", exampleMy = "ဒီဂျစ်တယ် လွတ်လပ်မှု။"),
        DictEntryEntity(word = "custom", burmese = "စိတ်ကြိုက်", pronunciation = "seik-kyaik", partOfSpeech = "adjective", category = "Tech", exampleEn = "Custom rules.", exampleMy = "စိတ်ကြိုက် စည်းမျဉ်းများ။"),
        DictEntryEntity(word = "instant", burmese = "ချက်ချင်း", pronunciation = "chet-chin", partOfSpeech = "adjective", category = "Tech", exampleEn = "Instant translation.", exampleMy = "ချက်ချင်း ဘာသာပြန်ခြင်း။"),
        DictEntryEntity(word = "clean", burmese = "သန့်ရှင်းသော / ရှင်းလင်းသော", pronunciation = "thant-shin-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Clean interface.", exampleMy = "ရှင်းလင်းသော မျက်နှာပြင်။"),
        DictEntryEntity(word = "light", burmese = "အလင်း / ပေါ့ပါးသော", pronunciation = "a-lin", partOfSpeech = "noun/adjective", category = "Everyday", exampleEn = "Light theme.", exampleMy = "အလင်းမုဒ်။"),
        DictEntryEntity(word = "dark", burmese = "အမှောင်", pronunciation = "a-hmaung", partOfSpeech = "adjective/noun", category = "Everyday", exampleEn = "Dark theme.", exampleMy = "အမှောင်မုဒ်။"),
        DictEntryEntity(word = "smart", burmese = "ထက်မြက်သော", pronunciation = "htet-myet-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Smart search.", exampleMy = "ထက်မြက်သော ရှာဖွေမှု။"),
        DictEntryEntity(word = "simple", burmese = "ရိုးရှင်းသော", pronunciation = "yo-shin-thaw", partOfSpeech = "adjective", category = "Everyday", exampleEn = "Simple design.", exampleMy = "ရိုးရှင်းသော ဒီဇိုင်း။"),
        DictEntryEntity(word = "knowledge", burmese = "ဗဟုသုတ", pronunciation = "ba-hu-thu-ta", partOfSpeech = "noun", category = "News", exampleEn = "Share knowledge.", exampleMy = "ဗဟုသုတ မျှဝေပါ။"),
        DictEntryEntity(word = "bridge", burmese = "တံတား", pronunciation = "ta-da", partOfSpeech = "noun", category = "Travel", exampleEn = "Cross the bridge.", exampleMy = "တံတားကို ဖြတ်ကူးပါ။"),
        DictEntryEntity(word = "city", burmese = "မြို့", pronunciation = "myo", partOfSpeech = "noun", category = "Travel", exampleEn = "Modern city.", exampleMy = "ခေတ်မီမြို့။"),
        DictEntryEntity(word = "country", burmese = "နိုင်ငံ", pronunciation = "naing-ngan", partOfSpeech = "noun", category = "Travel", exampleEn = "Different countries.", exampleMy = "နိုင်ငံအသီးသီး။"),
        DictEntryEntity(word = "phone", burmese = "ဖုန်း", pronunciation = "phone", partOfSpeech = "noun", category = "Tech", exampleEn = "Mobile phone.", exampleMy = "လက်ကိုင်ဖုန်း။"),
        DictEntryEntity(word = "video", burmese = "ဗီဒီယို", pronunciation = "bi-di-yo", partOfSpeech = "noun", category = "Tech", exampleEn = "Watch video.", exampleMy = "ဗီဒီယို ကြည့်ပါ။"),
        DictEntryEntity(word = "image", burmese = "ပုံ / ဓာတ်ပုံ", pronunciation = "pon", partOfSpeech = "noun", category = "Tech", exampleEn = "Block images to save data.", exampleMy = "ဒေတာချွေတာရန် ပုံများကို ပိတ်ပါ။"),
        DictEntryEntity(word = "voice", burmese = "အသံ", pronunciation = "a-than", partOfSpeech = "noun", category = "Everyday", exampleEn = "Hear the voice.", exampleMy = "အသံကို နားထောင်ပါ။"),
        DictEntryEntity(word = "text", burmese = "စာသား", pronunciation = "sa-tha", partOfSpeech = "noun", category = "Tech", exampleEn = "Select text to translate.", exampleMy = "ဘာသာပြန်ရန် စာသားကို ရွေးပါ။"),
        DictEntryEntity(word = "word", burmese = "စကားလုံး", pronunciation = "sa-ga-lon", partOfSpeech = "noun", category = "Everyday", exampleEn = "Look up a word.", exampleMy = "စကားလုံးတစ်လုံး ရှာဖွေပါ။"),
        DictEntryEntity(word = "sentence", burmese = "ဝါကျ", pronunciation = "wa-kya", partOfSpeech = "noun", category = "Everyday", exampleEn = "Example sentence.", exampleMy = "ဥပမာဝါကျ။"),
        DictEntryEntity(word = "meaning", burmese = "အဓိပ္ပာယ်", pronunciation = "a-deik-be", partOfSpeech = "noun", category = "Everyday", exampleEn = "What is the meaning?", exampleMy = "အဓိပ္ပာယ်က ဘာလဲ။"),
        DictEntryEntity(word = "success", burmese = "အောင်မြင်မှု", pronunciation = "aung-myin-hmu", partOfSpeech = "noun", category = "Everyday", exampleEn = "Wishing you success.", exampleMy = "အောင်မြင်မှုများ ရရှိပါစေ။"),
        DictEntryEntity(word = "hope", burmese = "မျှော်လင့်ချက်", pronunciation = "hmyaw-lint-chet", partOfSpeech = "noun/verb", category = "Everyday", exampleEn = "Never lose hope.", exampleMy = "မျှော်လင့်ချက် မဆုံးရှုံးပါနှင့်။"),
        DictEntryEntity(word = "dream", burmese = "အိပ်မက်", pronunciation = "eik-met", partOfSpeech = "noun/verb", category = "Everyday", exampleEn = "Follow your dream.", exampleMy = "သင့်အိပ်မက်ကို လိုက်လျှောက်ပါ။")
    )
}
