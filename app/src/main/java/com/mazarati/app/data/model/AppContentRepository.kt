package com.mazarati.app.data.model

object AppContentRepository {

    val shrines = listOf(
        Shrine(
            id = 1,
            name = "العتبة العلوية المقدسة",
            city = "النجف الأشرف",
            description = "مرقد أمير المؤمنين الإمام علي بن أبي طالب (عليه السلام)",
            history = "يقع في مدينة النجف الأشرف في العراق، ويعد من أبرز المراقد الإسلامية المقدسة التي يقصدها الزائرون من مختلف أنحاء العالم.",
            ziyaratTitle = "زيارة أمير المؤمنين (عليه السلام)",
            liveStreamUrl = "https://www.youtube.com/results?search_query=البث+المباشر+العتبة+العلوية+المقدسة",
            category = "العتبات المقدسة"
        ),
        Shrine(
            id = 2,
            name = "العتبة الحسينية المقدسة",
            city = "كربلاء المقدسة",
            description = "مرقد الإمام الحسين بن علي (عليه السلام) سيد الشهداء",
            history = "يقع في قلب مدينة كربلاء المقدسة، ويضم ضريح الإمام الحسين (عليه السلام) وأصحابه الشهداء.",
            ziyaratTitle = "زيارة عاشوراء",
            liveStreamUrl = "https://www.youtube.com/results?search_query=البث+المباشر+العتبة+الحسينية+المقدسة",
            category = "العتبات المقدسة"
        ),
        Shrine(
            id = 3,
            name = "العتبة العباسية المقدسة",
            city = "كربلاء المقدسة",
            description = "مرقد أبي الفضل العباس بن أمير المؤمنين (عليه السلام)",
            history = "يقع مقابل العتبة الحسينية المقدسة في كربلاء، ويشتهر بقبته الذهبية ومنارته الشامخة.",
            ziyaratTitle = "زيارة أبي الفضل العباس (عليه السلام)",
            liveStreamUrl = "https://www.youtube.com/results?search_query=البث+المباشر+العتبة+العباسية+المقدسة",
            category = "العتبات المقدسة"
        ),
        Shrine(
            id = 4,
            name = "العتبة الكاظمية المقدسة",
            city = "بغداد - الكاظمية",
            description = "مرقد الإمامين موسى الكاظم ومحمد الجواد (عليهما السلام)",
            history = "تقع في مدينة الكاظمية شمال بغداد، وتضم مرقدي الإمام السابع والإمام التاسع من أئمة أهل البيت.",
            ziyaratTitle = "زيارة الإمامين الكاظمين (عليهما السلام)",
            liveStreamUrl = "https://www.youtube.com/results?search_query=البث+المباشر+العتبة+الكاظمية+المقدسة",
            category = "العتبات المقدسة"
        ),
        Shrine(
            id = 5,
            name = "العتبة العسكرية المقدسة",
            city = "سامراء",
            description = "مرقد الإمامين علي الهادي والحسن العسكري (عليهما السلام)",
            history = "تقع في مدينة سامراء، وتضم مرقدي الإمامين العسكريين وسرداب الغيبة.",
            ziyaratTitle = "زيارة الإمامين العسكريين (عليهما السلام)",
            liveStreamUrl = "https://www.youtube.com/results?search_query=البث+المباشر+العتبة+العسكرية+المقدسة",
            category = "العتبات المقدسة"
        ),
        Shrine(
            id = 6,
            name = "مسجد الكوفة المعظم",
            city = "الكوفة - النجف",
            description = "أحد أقدم المساجد في الإسلام ومقامات الأنبياء والأئمة",
            history = "يضم محراب أمير المؤمنين (عليه السلام) ومقام النبي إبراهيم والنبي يونس ومقام الإمام الصادق (عليه السلام).",
            ziyaratTitle = "أعمال مسجد الكوفة",
            liveStreamUrl = "https://www.youtube.com/results?search_query=مسجد+الكوفة+المعظم+مباشر",
            category = "المساجد والمقامات"
        ),
        Shrine(
            id = 7,
            name = "مرقد السيد محمد (سبع الدجيل)",
            city = "بلد - صلاح الدين",
            description = "مرقد السيد محمد بن الإمام علي الهادي (عليه السلام)",
            history = "يقع في قضاء بلد بمحافظة صلاح الدين، ويقصده الزائرون على مدار العام.",
            ziyaratTitle = "زيارة السيد محمد (عليه السلام)",
            category = "المزارات الشريفة"
        ),
        Shrine(
            id = 8,
            name = "مرقد الصحابي كميل بن زياد",
            city = "النجف الأشرف",
            description = "مرقد الصحابي الجليل كميل بن زياد النخعي",
            history = "يقع على الطريق بين النجف والكوفة، وهو صاحب دعاء كميل الشهير المروي عن أمير المؤمنين.",
            ziyaratTitle = "دعاء كميل",
            category = "المزارات الشريفة"
        )
    )

    val liveStreams = listOf(
        LiveStream(
            id = 1,
            title = "البث المباشر من الصحن العلوي المطهر",
            shrineName = "العتبة العلوية المقدسة",
            streamUrl = "https://www.youtube.com/results?search_query=العتبة+العلوية+المقدسة+بث+مباشر",
            isLive = true,
            category = "العتبات المقدسة"
        ),
        LiveStream(
            id = 2,
            title = "البث المباشر من الحرم الحسيني الشريف",
            shrineName = "العتبة الحسينية المقدسة",
            streamUrl = "https://www.youtube.com/results?search_query=العتبة+الحسينية+المقدسة+بث+مباشر",
            isLive = true,
            category = "العتبات المقدسة"
        ),
        LiveStream(
            id = 3,
            title = "البث المباشر من مرقد أبي الفضل العباس",
            shrineName = "العتبة العباسية المقدسة",
            streamUrl = "https://www.youtube.com/results?search_query=العتبة+العباسية+المقدسة+بث+مباشر",
            isLive = true,
            category = "العتبات المقدسة"
        ),
        LiveStream(
            id = 4,
            title = "البث المباشر من الصحن الكاظمي الشريف",
            shrineName = "العتبة الكاظمية المقدسة",
            streamUrl = "https://www.youtube.com/results?search_query=العتبة+الكاظمية+المقدسة+بث+مباشر",
            isLive = true,
            category = "العتبات المقدسة"
        )
    )

    val youtubeVideos = listOf(
        YouTubeVideo(
            id = 1,
            title = "تغطية خاصة: زيارة العتبة العلوية المقدسة",
            channelName = "قناتنا على يوتيوب",
            videoId = "dQw4w9WgXcQ",
            duration = "12:45",
            category = "مزاراتنا"
        ),
        YouTubeVideo(
            id = 2,
            title = "دعاء كميل بصوت خاشع من الصحن المطهر",
            channelName = "قناتنا على يوتيوب",
            videoId = "dQw4w9WgXcQ",
            duration = "18:20",
            category = "أدعية"
        ),
        YouTubeVideo(
            id = 3,
            title = "جولة في مسجد الكوفة المعظم ومعالمه التاريخية",
            channelName = "قناتنا على يوتيوب",
            videoId = "dQw4w9WgXcQ",
            duration = "15:10",
            category = "مزاراتنا"
        ),
        YouTubeVideo(
            id = 4,
            title = "زيارة عاشوراء المباركة",
            channelName = "قناتنا على يوتيوب",
            videoId = "dQw4w9WgXcQ",
            duration = "10:05",
            category = "زيارات"
        )
    )
}
