package com.nammahub.app.data

/** Original, locally bundled content. No third-party copyrighted material. */
object ContentLibrary {

    data class Quote(val id: String, val en: String, val ta: String, val authorEn: String, val authorTa: String)

    data class Fact(
        val id: String,
        val category: String,
        val en: String,
        val ta: String
    )

    val quotes = listOf(
        Quote("q01", "Small steps every day build a big future.", "ஒவ்வொரு நாளும் சிறு அடிகள் பெரிய எதிர்காலத்தை உருவாக்கும்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q02", "Learn something new today; it will help you tomorrow.", "இன்று புதிதாக ஒன்றைக் கற்றுக்கொள்; அது நாளை உதவும்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q03", "Hard work with patience never goes to waste.", "பொறுமையுடன் செய்யும் கடின உழைப்பு வீணாகாது.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q04", "Your time is valuable. Use it with a plan.", "உங்கள் நேரம் மதிப்புமிக்கது. திட்டத்துடன் பயன்படுத்துங்கள்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q05", "Every expert was once a beginner.", "ஒவ்வொரு நிபுணரும் ஒரு காலத்தில் தொடக்கநிலையாளரே.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q06", "Save a little today for a peaceful tomorrow.", "அமைதியான நாளைக்காக இன்று சிறிது சேமியுங்கள்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q07", "Good health is the first wealth.", "நல்ல உடல்நலமே முதல் செல்வம்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q08", "A book can open a door that no wall can close.", "புத்தகம் எந்தச் சுவரும் மூட முடியாத கதவைத் திறக்கும்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q09", "Be kind; it costs nothing and means everything.", "கருணையாக இருங்கள்; அது இலவசம், ஆனால் எல்லாம்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q10", "Failure teaches what success cannot.", "வெற்றி கற்பிக்காததை தோல்வி கற்பிக்கும்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q11", "Start where you are, with what you have.", "நீங்கள் இருக்கும் இடத்திலிருந்து, உங்களிடம் இருப்பதைக் கொண்டு தொடங்குங்கள்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q12", "A clear plan makes a busy day calm.", "தெளிவான திட்டம் பிஸியான நாளையும் அமைதியாக்கும்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q13", "Money saved is money earned.", "சேமிக்கும் பணமே சம்பாதித்த பணம்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q14", "Respect your language; it carries your history.", "உங்கள் மொழியை மதியுங்கள்; அது உங்கள் வரலாற்றைச் சுமக்கிறது.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q15", "Practice a little every day and improve a lot.", "ஒவ்வொரு நாளும் சிறிது பயிற்சி செய்து நிறைய முன்னேறுங்கள்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q16", "Listen more; you will learn more.", "அதிகம் கேளுங்கள்; அதிகம் கற்றுக்கொள்வீர்கள்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q17", "A calm mind finds simple answers.", "அமைதியான மனம் எளிய பதில்களைக் கண்டறியும்.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q18", "Help someone today; that is a real reward.", "இன்று யாருக்காவது உதவுங்கள்; அதுவே உண்மையான வெகுமதி.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q19", "The best time to plant a tree was yesterday; the next best is today.", "மரம் நட சிறந்த நேரம் நேற்று; அடுத்த சிறந்த நேரம் இன்று.", "NAMMA HUB", "நம்ம ஹப்"),
        Quote("q20", "Believe in steady effort, not sudden luck.", "திடீர் அதிர்ஷ்டத்தை அல்ல, தொடர் முயற்சியை நம்புங்கள்.", "NAMMA HUB", "நம்ம ஹப்")
    )

    val facts = listOf(
        Fact("f01", "science", "Honey can stay edible for a very long time when sealed and stored well.", "சரியாக மூடி சேமித்தால் தேன் மிக நீண்ட காலம் கெடாமல் இருக்கும்."),
        Fact("f02", "science", "Light from the Sun takes about 8 minutes to reach Earth.", "சூரிய ஒளி பூமியை அடைய சுமார் 8 நிமிடங்கள் ஆகும்."),
        Fact("f03", "science", "Octopuses have three hearts and blue blood.", "ஆக்டோபஸ்களுக்கு மூன்று இதயங்களும் நீல நிற இரத்தமும் உண்டு."),
        Fact("f04", "science", "A teaspoon of soil can contain more microbes than there are people on Earth.", "ஒரு தேக்கரண்டி மண்ணில் பூமியின் மக்கள் தொகையை விட அதிக நுண்ணுயிர்கள் இருக்கலாம்."),
        Fact("f05", "technology", "The first computer bug was an actual moth found in a relay in 1947.", "முதல் கணினி பிழை 1947-ல் ஒரு ரிலேயில் கண்டெடுக்கப்பட்ட உண்மையான அந்துப்பூச்சி."),
        Fact("f06", "technology", "A typical smartphone today has more computing power than the Apollo 11 guidance computer.", "இன்றைய சாதாரண ஸ்மார்ட்போன் அப்பல்லோ 11 வழிகாட்டி கணினியை விட அதிக கணினி ஆற்றல் கொண்டது."),
        Fact("f07", "technology", "Wi-Fi is not an acronym; it was created by a branding agency.", "Wi-Fi என்பது சுருக்கெழுத்து அல்ல; வணிக பெயராக உருவாக்கப்பட்டது."),
        Fact("f08", "technology", "The '@' symbol was chosen for email by Ray Tomlinson in 1971.", "மின்னஞ்சலுக்கு '@' குறியீட்டை 1971-ல் ரே டாம்லின்சன் தேர்ந்தெடுத்தார்."),
        Fact("f09", "history", "The Chola navy was one of the strongest naval forces of its time.", "சோழர் கடற்படை அக்காலத்தின் வலுவான கடற்படைகளில் ஒன்று."),
        Fact("f10", "history", "The Thanjavur Brihadeeswarar Temple is over 1,000 years old.", "தஞ்சாவூர் பிரகதீஸ்வரர் கோயில் 1,000 ஆண்டுகளுக்கும் மேல் பழமையானது."),
        Fact("f11", "history", "Tamil Nadu has one of the oldest continuously used writing traditions in the world.", "உலகில் தொடர்ந்து பயன்படுத்தப்படும் மிகப் பழமையான எழுத்து மரபுகளில் தமிழ்நாடும் ஒன்று."),
        Fact("f12", "geography", "The Bay of Bengal is the largest bay in the world.", "வங்காள விரிகுடா உலகின் மிகப்பெரிய விரிகுடா."),
        Fact("f13", "geography", "Mount Everest grows a few millimetres taller almost every year.", "எவரெஸ்ட் மலை ஏறக்குறைய ஒவ்வொரு ஆண்டும் சில மில்லிமீட்டர் உயர்கிறது."),
        Fact("f14", "geography", "Tamil Nadu has a coastline of about 1,076 kilometres.", "தமிழ்நாட்டின் கடற்கரை நீளம் சுமார் 1,076 கிலோமீட்டர்."),
        Fact("f15", "geography", "The Indian Ocean is the only ocean named after a country.", "ஒரு நாட்டின் பெயரால் அழைக்கப்படும் ஒரே கடல் இந்தியப் பெருங்கடல்."),
        Fact("f16", "general", "The Indian national flag has 24 spokes in the Ashoka Chakra.", "இந்திய தேசியக் கொடியில் அசோக சக்கரத்தில் 24 காற்றாடிகள் உள்ளன."),
        Fact("f17", "general", "India has 22 scheduled languages under the Constitution.", "அரசியலமைப்பின் கீழ் இந்தியாவில் 22 அட்டவணை மொழிகள் உள்ளன."),
        Fact("f18", "general", "A group of crows is called a murder.", "காக்கைகளின் கூட்டத்தை ஆங்கிலத்தில் 'murder' என்று அழைப்பர்."),
        Fact("f19", "general", "Bananas are berries, but strawberries are not, botanically speaking.", "தாவரவியல் அடிப்படையில் வாழைப்பழம் பெர்ரி; ஸ்ட்ராபெரி அல்ல."),
        Fact("f20", "computer", "RAM loses its data when power is switched off; storage keeps it.", "மின்சாரம் நின்றால் RAM தரவை இழக்கும்; சேமிப்பகம் தக்கவைக்கும்."),
        Fact("f21", "computer", "The word 'bug' for a software fault became popular after the 1947 moth.", "1947 அந்துப்பூச்சி சம்பவத்திற்குப் பிறகு மென்பொருள் பிழைக்கு 'bug' பிரபலமானது."),
        Fact("f22", "computer", "HTTPS encrypts traffic between your browser and a website.", "HTTPS உங்கள் உலாவிக்கும் இணையதளத்திற்கும் இடையே தரவை மறையாக்குகிறது."),
        Fact("f23", "science", "Your body contains roughly 37 trillion cells.", "உங்கள் உடலில் சுமார் 37 டிரில்லியன் செல்கள் உள்ளன."),
        Fact("f24", "general", "The Tamil word 'vanakkam' is a respectful greeting used at any time of day.", "'வணக்கம்' நாளின் எந்த நேரத்திலும் பயன்படுத்தக்கூடிய மரியாதைக்குரிய வாழ்த்து.")
    )

    data class GalleryItem(
        val id: String,
        val asset: String,
        val titleEn: String,
        val titleTa: String,
        val subtitleEn: String,
        val subtitleTa: String
    )

    val gallery = listOf(
        GalleryItem("g01", "gallery/g01.png", "Begin Today", "இன்றே தொடங்கு", "Small steps, big change", "சிறு அடிகள், பெரிய மாற்றம்"),
        GalleryItem("g02", "gallery/g02.png", "Read and Rise", "படித்து உயர்", "Knowledge is your strength", "அறிவே உங்கள் பலம்"),
        GalleryItem("g03", "gallery/g03.png", "Save Smart", "புத்திசாலியாக சேமி", "A little every day", "ஒவ்வொரு நாளும் சிறிது"),
        GalleryItem("g04", "gallery/g04.png", "Stay Healthy", "ஆரோக்கியமாக இரு", "Move, eat well, sleep well", "நட, நன்றாக உண், நன்றாக உறங்கு"),
        GalleryItem("g05", "gallery/g05.png", "Our Language", "நம் மொழி", "Tamil is our pride", "தமிழ் நம் பெருமை"),
        GalleryItem("g06", "gallery/g06.png", "Plan Your Day", "உங்கள் நாளை திட்டமிடு", "A clear plan brings calm", "தெளிவான திட்டம் அமைதி தரும்"),
        GalleryItem("g07", "gallery/g07.png", "Be Kind", "கருணையாக இரு", "Kindness costs nothing", "கருணைக்கு விலை இல்லை"),
        GalleryItem("g08", "gallery/g08.png", "Dream Big", "பெரிய கனவு காண்", "Work steadily towards it", "அதை நோக்கி தொடர்ந்து உழை")
    )

    val announcements = listOf(
        Triple(
            "ann-welcome",
            Pair("Welcome to NAMMA HUB", "நம்ம ஹப்-க்கு வரவேற்கிறோம்"),
            Pair(
                "Everything you need in one app: tools, learning, rewards and local services. This account is stored only on this device.",
                "கருவிகள், கற்றல், வெகுமதிகள், உள்ளூர் சேவைகள் – அனைத்தும் ஒரே ஆப்பில். இந்த கணக்கு இந்த சாதனத்தில் மட்டுமே சேமிக்கப்படுகிறது."
            )
        ),
        Triple(
            "ann-rewards",
            Pair("Points are in-app rewards", "புள்ளிகள் ஆப் வெகுமதிகள்"),
            Pair(
                "Points are non-cash and stored locally. They are not money and cannot be withdrawn. Daily limits apply.",
                "புள்ளிகள் பணமல்ல; இந்த சாதனத்தில் மட்டுமே. பணமாக மாற்றவோ எடுக்கவோ முடியாது. தினசரி வரம்புகள் உண்டு."
            )
        ),
        Triple(
            "ann-offline",
            Pair("Offline-first design", "இணையம் இல்லாமல் இயங்கும் வடிவமைப்பு"),
            Pair(
                "Tools, notes and learning work offline. Video feeds, cloud sync and public community chat are clearly marked as future features.",
                "கருவிகள், குறிப்புகள், கற்றல் இணையம் இல்லாமல் வேலை செய்யும். வீடியோ ஊட்டம், கிளவுட் ஒத்திசைவு, பொது சமூக அரட்டை எதிர்கால அம்சங்கள் எனத் தெளிவாகக் குறிக்கப்பட்டுள்ளன."
            )
        )
    )
}
