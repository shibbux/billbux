package com.example.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.example.ui.BillBuxViewModel

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val flag: String
) {
    ENGLISH("en", "English", "English", "🇬🇧"),
    HINDI("hi", "हिन्दी", "Hindi", "🇮🇳"),
    HINGLISH("hinglish", "Hinglish", "Hinglish (Hindi in English)", "🇮🇳"),
    BENGALI("bn", "বাংলা", "Bengali", "🇮🇳"),
    MARATHI("mr", "मराठी", "Marathi", "🇮🇳"),
    TELUGU("te", "తెలుగు", "Telugu", "🇮🇳"),
    TAMIL("ta", "தமிழ்", "Tamil", "🇮🇳"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati", "🇮🇳"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "🇮🇳"),
    MALAYALAM("ml", "മലയാളം", "Malayalam", "🇮🇳"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi", "🇮🇳");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

class AppStrings(private val lang: AppLanguage) {
    // Navigation
    val navHome: String = when (lang) {
        AppLanguage.HINDI -> "होम"
        AppLanguage.HINGLISH -> "Home"
        AppLanguage.BENGALI -> "হোম"
        AppLanguage.MARATHI -> "होम"
        AppLanguage.TELUGU -> "హోమ్"
        AppLanguage.TAMIL -> "முகப்பு"
        AppLanguage.GUJARATI -> "હોમ"
        AppLanguage.KANNADA -> "ಮುಖಪುಟ"
        AppLanguage.MALAYALAM -> "ഹോം"
        AppLanguage.PUNJABI -> "ਹੋਮ"
        else -> "Home"
    }

    val navPeople: String = when (lang) {
        AppLanguage.HINDI -> "स्टाफ / लोग"
        AppLanguage.HINGLISH -> "Log / Staff"
        AppLanguage.BENGALI -> "মানুষ ও কর্মী"
        AppLanguage.MARATHI -> "व्यक्ती व कर्मचारी"
        AppLanguage.TELUGU -> "సిబ్బంది"
        AppLanguage.TAMIL -> "பணியாளர்கள்"
        AppLanguage.GUJARATI -> "કર્મચારીઓ"
        AppLanguage.KANNADA -> "ಸಿಬ್ಬಂದಿ"
        AppLanguage.MALAYALAM -> "ജീവനക്കാർ"
        AppLanguage.PUNJABI -> "ਸਟਾਫ / ਲੋਕ"
        else -> "People"
    }

    val navAttendance: String = when (lang) {
        AppLanguage.HINDI -> "हाजिरी"
        AppLanguage.HINGLISH -> "Attendance"
        AppLanguage.BENGALI -> "উপস্থিতি"
        AppLanguage.MARATHI -> "हजेरी"
        AppLanguage.TELUGU -> "హాజరు"
        AppLanguage.TAMIL -> "வருகை"
        AppLanguage.GUJARATI -> "હાજરી"
        AppLanguage.KANNADA -> "ಹಾಜರಾತಿ"
        AppLanguage.MALAYALAM -> "ഹാജർ"
        AppLanguage.PUNJABI -> "ਹਾਜ਼ਰੀ"
        else -> "Attendance"
    }

    val navReports: String = when (lang) {
        AppLanguage.HINDI -> "रिपोर्ट्स"
        AppLanguage.HINGLISH -> "Reports"
        AppLanguage.BENGALI -> "রিপোর্ট"
        AppLanguage.MARATHI -> "अहवाल"
        AppLanguage.TELUGU -> "నివేదికలు"
        AppLanguage.TAMIL -> "அறிக்கைகள்"
        AppLanguage.GUJARATI -> "અહેવાલો"
        AppLanguage.KANNADA -> "ವರದಿಗಳು"
        AppLanguage.MALAYALAM -> "റിപ്പോർട്ടുകൾ"
        AppLanguage.PUNJABI -> "ਰਿਪੋਰਟਾਂ"
        else -> "Reports"
    }

    val navMore: String = when (lang) {
        AppLanguage.HINDI -> "सेटिंग्स"
        AppLanguage.HINGLISH -> "Settings"
        AppLanguage.BENGALI -> "সেটিংস"
        AppLanguage.MARATHI -> "सेटिंग्ज"
        AppLanguage.TELUGU -> "సెట్టింగ్‌లు"
        AppLanguage.TAMIL -> "அமைப்புகள்"
        AppLanguage.GUJARATI -> "સેટિંગ્સ"
        AppLanguage.KANNADA -> "ಸೆಟ್ಟಿಂಗ್‌ಗಳು"
        AppLanguage.MALAYALAM -> "ക്രമീകരണങ്ങൾ"
        AppLanguage.PUNJABI -> "ਸੈਟਿੰਗਾਂ"
        else -> "More"
    }

    // Home Screen
    val homeSubtitle: String = when (lang) {
        AppLanguage.HINDI -> "घर का हिसाब, अब और आसान!"
        AppLanguage.HINGLISH -> "Ghar ka hisaab, ab aur aasan!"
        AppLanguage.BENGALI -> "ঘরের হিসাব, এখন আরও সহজ!"
        AppLanguage.MARATHI -> "घराचा हिशोब, आता अधिक सोपा!"
        AppLanguage.TELUGU -> "ఇంటి ఖర్చులు, ఇప్పుడు మరింత సులభం!"
        AppLanguage.TAMIL -> "வீட்டு கணக்கு, இப்போது மிக சுலபம்!"
        AppLanguage.GUJARATI -> "ઘરનો હિસાબ, હવે વધુ સરળ!"
        AppLanguage.KANNADA -> "ಮನೆಯ ಲೆಕ್ಕಾಚಾರ, ಈಗ ಇನ್ನಷ್ಟು ಸುಲಭ!"
        AppLanguage.MALAYALAM -> "വീട്ടിലെ കണക്കുകൾ, ഇനി എളുപ്പത്തിൽ!"
        AppLanguage.PUNJABI -> "ਘਰ ਦਾ ਹਿਸਾਬ, ਹੁਣ ਹੋਰ ਵੀ ਆਸਾਨ!"
        else -> "Household staff & personal ledger made easy!"
    }

    val totalPending: String = when (lang) {
        AppLanguage.HINDI -> "कुल बकाया"
        AppLanguage.HINGLISH -> "Total Pending"
        AppLanguage.BENGALI -> "মোট বাকি"
        AppLanguage.MARATHI -> "एकूण बाकी"
        AppLanguage.TELUGU -> "మొత్తం బకాయి"
        AppLanguage.TAMIL -> "மொத்த நிலுவை"
        AppLanguage.GUJARATI -> "કુલ બાકી"
        AppLanguage.KANNADA -> "ಒಟ್ಟು ಬಾಕಿ"
        AppLanguage.MALAYALAM -> "ആകെ ബാക്കി"
        AppLanguage.PUNJABI -> "ਕੁੱਲ ਬਕਾਇਆ"
        else -> "Total Pending"
    }

    val thisMonthBill: String = when (lang) {
        AppLanguage.HINDI -> "इस महीने का बिल"
        AppLanguage.HINGLISH -> "This Month Bill"
        AppLanguage.BENGALI -> "এই মাসের বিল"
        AppLanguage.MARATHI -> "या महिन्याचे बिल"
        AppLanguage.TELUGU -> "ఈ నెల బిల్లు"
        AppLanguage.TAMIL -> "இந்த மாத பில்"
        AppLanguage.GUJARATI -> "આ મહિનાનું બિલ"
        AppLanguage.KANNADA -> "ಈ ತಿಂಗಳ ಬಿಲ್"
        AppLanguage.MALAYALAM -> "ഈ മാസത്തെ ബിൽ"
        AppLanguage.PUNJABI -> "ਇਸ ਮਹੀਨੇ ਦਾ ਬਿੱਲ"
        else -> "This Month Bill"
    }

    val paid: String = when (lang) {
        AppLanguage.HINDI -> "भुगतान किया"
        AppLanguage.HINGLISH -> "Paid"
        AppLanguage.BENGALI -> "পরিশোধিত"
        AppLanguage.MARATHI -> "जमा रक्कम"
        AppLanguage.TELUGU -> "చెల్లించినది"
        AppLanguage.TAMIL -> "செலுத்தியது"
        AppLanguage.GUJARATI -> "ચૂકવેલ"
        AppLanguage.KANNADA -> "ಪಾವತಿಸಲಾಗಿದೆ"
        AppLanguage.MALAYALAM -> "നൽകിയത്"
        AppLanguage.PUNJABI -> "ਅਦਾ ਕੀਤਾ"
        else -> "Paid"
    }

    val totalPeople: String = when (lang) {
        AppLanguage.HINDI -> "कुल लोग"
        AppLanguage.HINGLISH -> "Total People"
        AppLanguage.BENGALI -> "মোট কর্মী"
        AppLanguage.MARATHI -> "एकूण व्यक्ती"
        AppLanguage.TELUGU -> "మొత్తం వ్యక్తులు"
        AppLanguage.TAMIL -> "மொத்த நபர்கள்"
        AppLanguage.GUJARATI -> "કુલ વ્યક્તિઓ"
        AppLanguage.KANNADA -> "ಒಟ್ಟು ಜನ"
        AppLanguage.MALAYALAM -> "ആകെ ആളുകൾ"
        AppLanguage.PUNJABI -> "ਕੁੱਲ ਲੋਕ"
        else -> "Total People"
    }

    val quickActions: String = when (lang) {
        AppLanguage.HINDI -> "त्वरित कार्य"
        AppLanguage.HINGLISH -> "Quick Actions"
        AppLanguage.BENGALI -> "দ্রুত কাজ"
        AppLanguage.MARATHI -> "जलद कृती"
        AppLanguage.TELUGU -> "త్వరిత చర్యలు"
        AppLanguage.TAMIL -> "விரைவு செயல்கள்"
        AppLanguage.GUJARATI -> "ઝડપી ક્રિયાઓ"
        AppLanguage.KANNADA -> "ತ್ವರಿತ ಕ್ರಿಯೆಗಳು"
        AppLanguage.MALAYALAM -> "ദ്രുത പ്രവർത്തനങ്ങൾ"
        AppLanguage.PUNJABI -> "ਜ਼ਰੂਰੀ ਕਾਰਵਾਈਆਂ"
        else -> "Quick Actions"
    }

    val addPerson: String = when (lang) {
        AppLanguage.HINDI -> "नया स्टाफ जोड़ें"
        AppLanguage.HINGLISH -> "Add Person"
        AppLanguage.BENGALI -> "কর্মী যোগ করুন"
        AppLanguage.MARATHI -> "व्यक्ती जोडा"
        AppLanguage.TELUGU -> "వ్యక్తిని జోడించండి"
        AppLanguage.TAMIL -> "நபரை சேர்"
        AppLanguage.GUJARATI -> "વ્યક્તિ ઉમેરો"
        AppLanguage.KANNADA -> "ವ್ಯಕ್ತಿ ಸೇರಿಸಿ"
        AppLanguage.MALAYALAM -> "ആളെ ചേർക്കുക"
        AppLanguage.PUNJABI -> "ਵਿਅਕਤੀ ਜੋੜੋ"
        else -> "Add Person"
    }

    val markAttendance: String = when (lang) {
        AppLanguage.HINDI -> "हाजिरी लगाएं"
        AppLanguage.HINGLISH -> "Attendance"
        AppLanguage.BENGALI -> "উপস্থিতি দিন"
        AppLanguage.MARATHI -> "हजेरी नोंदवा"
        AppLanguage.TELUGU -> "హాజరు నమోదు"
        AppLanguage.TAMIL -> "வருகை குறிக்கவும்"
        AppLanguage.GUJARATI -> "હાજરી પૂરો"
        AppLanguage.KANNADA -> "ಹಾಜರಾತಿ ದಾಖಲಿಸಿ"
        AppLanguage.MALAYALAM -> "ഹാജർ രേഖപ്പെടുത്തുക"
        AppLanguage.PUNJABI -> "ਹਾਜ਼ਰੀ ਲਗਾਓ"
        else -> "Attendance"
    }

    val addPayment: String = when (lang) {
        AppLanguage.HINDI -> "पेमेंट दर्ज करें"
        AppLanguage.HINGLISH -> "Payment"
        AppLanguage.BENGALI -> "পেমেন্ট দিন"
        AppLanguage.MARATHI -> "पेमेंट नोंदवा"
        AppLanguage.TELUGU -> "చెల్లింపు"
        AppLanguage.TAMIL -> "பணம் செலுத்து"
        AppLanguage.GUJARATI -> "ચુકવણી"
        AppLanguage.KANNADA -> "ಪಾವತಿ"
        AppLanguage.MALAYALAM -> "പേയ്‌മെന്റ്"
        AppLanguage.PUNJABI -> "ਭੁਗਤਾਨ"
        else -> "Payment"
    }

    val dailyBill: String = when (lang) {
        AppLanguage.HINDI -> "रोजाना बिल (दूध/सब्जी)"
        AppLanguage.HINGLISH -> "Daily Bill"
        AppLanguage.BENGALI -> "দৈনিক বিল"
        AppLanguage.MARATHI -> "दैनिक बिल"
        AppLanguage.TELUGU -> "రోజువారీ బిల్లు"
        AppLanguage.TAMIL -> "தினசரி பில்"
        AppLanguage.GUJARATI -> "દૈનિક બિલ"
        AppLanguage.KANNADA -> "ದೈನಂದಿನ ಬಿಲ್"
        AppLanguage.MALAYALAM -> "പ്രതിദിന ബിൽ"
        AppLanguage.PUNJABI -> "ਰੋਜ਼ਾਨਾ ਬਿੱਲ"
        else -> "Daily Bill"
    }

    val settlement: String = when (lang) {
        AppLanguage.HINDI -> "मासिक सेटलमेंट"
        AppLanguage.HINGLISH -> "Settlement"
        AppLanguage.BENGALI -> "মাসিক নিষ্পত্তি"
        AppLanguage.MARATHI -> "मासिक सेटलमेंट"
        AppLanguage.TELUGU -> "సెటిల్‌మెంట్"
        AppLanguage.TAMIL -> "செட்டில்மென்ட்"
        AppLanguage.GUJARATI -> "સેટલમેન્ટ"
        AppLanguage.KANNADA -> "ಸೆಟ್ಲ್‌ಮೆಂಟ್"
        AppLanguage.MALAYALAM -> "സെറ്റിൽമെന്റ്"
        AppLanguage.PUNJABI -> "ਹਿਸਾਬ ਕਿਤਾਬ"
        else -> "Settlement"
    }

    val calculator: String = when (lang) {
        AppLanguage.HINDI -> "हिसाब कैलकुलेटर"
        AppLanguage.HINGLISH -> "Calculator"
        AppLanguage.BENGALI -> "হিসাব ক্যালকুলেটর"
        AppLanguage.MARATHI -> "हिशोब कॅल्क्युलेटर"
        AppLanguage.TELUGU -> "కాలిక్యులేటర్"
        AppLanguage.TAMIL -> "கால்குலேட்டர்"
        AppLanguage.GUJARATI -> "કેલ્ક્યુલેટર"
        AppLanguage.KANNADA -> "ಕ್ಯಾಲ್ಕುಲೇಟರ್"
        AppLanguage.MALAYALAM -> "കാൽക്കുലേറ്റർ"
        AppLanguage.PUNJABI -> "ਕੈਲਕੂਲੇਟਰ"
        else -> "Calculator"
    }

    val recentTransactions: String = when (lang) {
        AppLanguage.HINDI -> "हाल के लेनदेन"
        AppLanguage.HINGLISH -> "Recent Transactions"
        AppLanguage.BENGALI -> "সাম্প্রতিক লেনদেন"
        AppLanguage.MARATHI -> "अलीकडील व्यवहार"
        AppLanguage.TELUGU -> "ఇటీవలి లావాదేవీలు"
        AppLanguage.TAMIL -> "சமீபத்திய பரிவர்த்தனைகள்"
        AppLanguage.GUJARATI -> "તાજેતરના વ્યવહારો"
        AppLanguage.KANNADA -> "ಇತ್ತೀಚಿನ ವಹಿವಾಟುಗಳು"
        AppLanguage.MALAYALAM -> "സമീപകാല ഇടപാടുകൾ"
        AppLanguage.PUNJABI -> "ਹਾਲ ਹੀ ਦੇ ਲੈਣ-ਦੇਣ"
        else -> "Recent Transactions"
    }

    val viewAll: String = when (lang) {
        AppLanguage.HINDI -> "सभी देखें >"
        AppLanguage.HINGLISH -> "View All >"
        AppLanguage.BENGALI -> "সব দেখুন >"
        AppLanguage.MARATHI -> "सर्व पहा >"
        AppLanguage.TELUGU -> "అన్నీ చూడండి >"
        AppLanguage.TAMIL -> "அனைத்தையும் பார் >"
        AppLanguage.GUJARATI -> "બધા જુઓ >"
        AppLanguage.KANNADA -> "ಎಲ್ಲವನ್ನೂ ನೋಡಿ >"
        AppLanguage.MALAYALAM -> "എല്ലാം കാണുക >"
        AppLanguage.PUNJABI -> "ਸਭ ਦੇਖੋ >"
        else -> "View All >"
    }

    // Settings & Language
    val settingsTitle: String = when (lang) {
        AppLanguage.HINDI -> "सेटिंग्स और अधिक"
        AppLanguage.HINGLISH -> "Settings & More"
        AppLanguage.BENGALI -> "সেটিংস ও অন্যান্য"
        AppLanguage.MARATHI -> "सेटिंग्ज आणि बरेच काही"
        AppLanguage.TELUGU -> "సెట్టింగ్‌లు మరియు మరిన్ని"
        AppLanguage.TAMIL -> "அமைப்புகள் மற்றும் மேலும்"
        AppLanguage.GUJARATI -> "સેટિંગ્સ અને વધુ"
        AppLanguage.KANNADA -> "ಸೆಟ್ಟಿಂಗ್‌ಗಳು ಮತ್ತು ಇನ್ನಷ್ಟು"
        AppLanguage.MALAYALAM -> "ക്രമീകരണങ്ങളും മറ്റും"
        AppLanguage.PUNJABI -> "ਸੈਟਿੰਗਾਂ ਅਤੇ ਹੋਰ"
        else -> "Settings & More"
    }

    val languageSectionTitle: String = when (lang) {
        AppLanguage.HINDI -> "ऐप की भाषा (Language)"
        AppLanguage.HINGLISH -> "App Language (भाषा)"
        AppLanguage.BENGALI -> "অ্যাপের ভাষা (Language)"
        AppLanguage.MARATHI -> "अ‍ॅपची भाषा (Language)"
        AppLanguage.TELUGU -> "యాప్ భాష (Language)"
        AppLanguage.TAMIL -> "செயலி மொழி (Language)"
        AppLanguage.GUJARATI -> "એપની ભાષા (Language)"
        AppLanguage.KANNADA -> "ಅಪ್ಲಿಕೇಶನ್ ಭಾಷೆ (Language)"
        AppLanguage.MALAYALAM -> "ആപ്പ് ഭാഷ (Language)"
        AppLanguage.PUNJABI -> "ਐਪ ਦੀ ਭਾਸ਼ਾ (Language)"
        else -> "App Language (भाषा)"
    }

    val languageSubtitle: String = when (lang) {
        AppLanguage.HINDI -> "अपनी पसंदीदा भाषा चुनें"
        AppLanguage.HINGLISH -> "Choose your preferred language"
        AppLanguage.BENGALI -> "আপনার পছন্দের ভাষা নির্বাচন করুন"
        AppLanguage.MARATHI -> "आपली पसंतीची भाषा निवडा"
        AppLanguage.TELUGU -> "మీ ప్రాధాన్య భాషను ఎంచుకోండి"
        AppLanguage.TAMIL -> "விருப்பமான மொழியைத் தேர்ந்தெடுக்கவும்"
        AppLanguage.GUJARATI -> "તમારી પસંદગીની ભાષા પસંદ કરો"
        AppLanguage.KANNADA -> "ನಿಮ್ಮ ಆದ್ಯತೆಯ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ"
        AppLanguage.MALAYALAM -> "നിങ്ങൾക്ക് ഇഷ്ടമുള്ള ഭാഷ തിരഞ്ഞെടുക്കുക"
        AppLanguage.PUNJABI -> "ਆਪਣੀ ਪਸੰਦੀਦਾ ਭਾਸ਼ਾ ਚੁਣੋ"
        else -> "Choose your preferred language"
    }

    val changeLanguage: String = when (lang) {
        AppLanguage.HINDI -> "भाषा बदलें"
        AppLanguage.HINGLISH -> "Change Language"
        AppLanguage.BENGALI -> "ভাষা পরিবর্তন করুন"
        AppLanguage.MARATHI -> "भाषा बदला"
        AppLanguage.TELUGU -> "భాషను మార్చండి"
        AppLanguage.TAMIL -> "மொழியை மாற்று"
        AppLanguage.GUJARATI -> "ભાષા બદલો"
        AppLanguage.KANNADA -> "ಭಾಷೆ ಬದಲಾಯಿಸಿ"
        AppLanguage.MALAYALAM -> "ഭാഷ മാറ്റുക"
        AppLanguage.PUNJABI -> "ਭਾਸ਼ਾ ਬਦਲੋ"
        else -> "Change Language"
    }

    val selectAppLanguage: String = when (lang) {
        AppLanguage.HINDI -> "ऐप की भाषा चुनें"
        AppLanguage.HINGLISH -> "Select App Language"
        AppLanguage.BENGALI -> "অ্যাপের ভাষা নির্বাচন করুন"
        AppLanguage.MARATHI -> "अ‍ॅपची भाषा निवडा"
        AppLanguage.TELUGU -> "యాప్ భాషను ఎంచుకోండి"
        AppLanguage.TAMIL -> "செயலி மொழியைத் தேர்ந்தெடுக்கவும்"
        AppLanguage.GUJARATI -> "એપની ભાષા પસંદ કરો"
        AppLanguage.KANNADA -> "ಅಪ್ಲಿಕೇಶನ್ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ"
        AppLanguage.MALAYALAM -> "ആപ്പ് ഭാഷ തിരഞ്ഞെടുക്കുക"
        AppLanguage.PUNJABI -> "ਐਪ ਦੀ ਭਾਸ਼ਾ ਚੁਣੋ"
        else -> "Select App Language"
    }

    val backupManagement: String = when (lang) {
        AppLanguage.HINDI -> "बैकअप और डेटा प्रबंधन"
        AppLanguage.HINGLISH -> "Backup & Data Management"
        AppLanguage.BENGALI -> "ব্যাকআপ ও ডেটা ব্যবস্থাপনা"
        AppLanguage.MARATHI -> "बॅकअप आणि डेटा व्यवस्थापन"
        AppLanguage.TELUGU -> "బ్యాకప్ మరియు డేటా నిర్వహణ"
        AppLanguage.TAMIL -> "காப்புப்பிரதி மற்றும் தரவு மேலாண்மை"
        AppLanguage.GUJARATI -> "બેકઅપ અને ડેટા મેનેજમેન્ટ"
        AppLanguage.KANNADA -> "ಬ್ಯಾಕಪ್ ಮತ್ತು ಡೇಟಾ ನಿರ್ವಹಣೆ"
        AppLanguage.MALAYALAM -> "ബാക്കപ്പും ഡാറ്റ മാനേജ്‌മെന്റും"
        AppLanguage.PUNJABI -> "ਬੈਕਅੱਪ ਅਤੇ ਡੇਟਾ ਪ੍ਰਬੰਧਨ"
        else -> "Backup & Data Management"
    }

    val exportBackup: String = when (lang) {
        AppLanguage.HINDI -> "डेटा बैकअप निर्यात करें (JSON)"
        AppLanguage.HINGLISH -> "Export Backup (JSON)"
        AppLanguage.BENGALI -> "ব্যাকআপ রপ্তানি করুন (JSON)"
        AppLanguage.MARATHI -> "बॅकअप एक्सपोर्ट करा (JSON)"
        AppLanguage.TELUGU -> "బ్యాకప్ ఎగుమతి (JSON)"
        AppLanguage.TAMIL -> "காப்புப்பிரதியை ஏற்றுமதி செய் (JSON)"
        AppLanguage.GUJARATI -> "બેકઅપ નિકાસ કરો (JSON)"
        AppLanguage.KANNADA -> "ಬ್ಯಾಕಪ್ ರಫ್ತು ಮಾಡಿ (JSON)"
        AppLanguage.MALAYALAM -> "ബാക്കപ്പ് കയറ്റുമതി ചെയ്യുക (JSON)"
        AppLanguage.PUNJABI -> "ਬੈਕਅੱਪ ਐਕਸਪੋਰਟ ਕਰੋ (JSON)"
        else -> "Export Backup (JSON)"
    }

    val exportBackupSub: String = when (lang) {
        AppLanguage.HINDI -> "अपने सभी डेटा का सुरक्षित ऑफलाइन बैकअप सुरक्षित करें"
        AppLanguage.HINGLISH -> "Save a secure offline backup of all your data"
        AppLanguage.BENGALI -> "আপনার সমস্ত ডেটার সুরক্ষিত অফলাইন ব্যাকআপ রাখুন"
        AppLanguage.MARATHI -> "आपल्या सर्व डेटाचा सुरक्षित ऑफलाइन बॅकअप सेव्ह करा"
        AppLanguage.TELUGU -> "మీ మొత్తం డేటా యొక్క సురక్షిత ఆఫ్‌లైన్ బ్యాకప్‌ను సేవ్ చేయండి"
        AppLanguage.TAMIL -> "உங்கள் எல்லா தரவின் பாதுகாப்பான ஆஃப்லைன் காப்புப்பிரதியை சேமிக்கவும்"
        AppLanguage.GUJARATI -> "તમારા બધા ડેટાનો સુરક્ષિત ઑફલાઇન બેકઅપ સાચવો"
        AppLanguage.KANNADA -> "ನಿಮ್ಮ ಎಲ್ಲಾ ಡೇಟಾದ ಸುರಕ್ಷಿತ ಆಫ್‌ಲೈನ್ ಬ್ಯಾಕಪ್ ಉಳಿಸಿ"
        AppLanguage.MALAYALAM -> "നിങ്ങളുടെ എല്ലാ വിവരങ്ങളുടെയും സുരക്ഷിത ഓഫ്‌ലൈൻ ബാക്കപ്പ് സൂക്ഷിക്കുക"
        AppLanguage.PUNJABI -> "ਆਪਣੇ ਸਾਰੇ ਡੇਟਾ ਦਾ ਸੁਰੱਖਿਅਤ ਆਫਲਾਈਨ ਬੈਕਅੱਪ ਰੱਖੋ"
        else -> "Save a secure offline backup of all your data"
    }

    val restoreBackup: String = when (lang) {
        AppLanguage.HINDI -> "बैकअप रीस्टोर करें"
        AppLanguage.HINGLISH -> "Restore Backup"
        AppLanguage.BENGALI -> "ব্যাকআপ পুনরুদ্ধার করুন"
        AppLanguage.MARATHI -> "बॅकअप रीस्टोअर करा"
        AppLanguage.TELUGU -> "బ్యాకప్ పునరుద్ధరించండి"
        AppLanguage.TAMIL -> "காப்புப்பிரதியை மீட்டெடு"
        AppLanguage.GUJARATI -> "બેકઅપ રીસ્ટોર કરો"
        AppLanguage.KANNADA -> "ಬ್ಯಾಕಪ್ ಮರುಸ್ಥಾಪಿಸಿ"
        AppLanguage.MALAYALAM -> "ബാക്കപ്പ് പുനഃസ്ഥാപിക്കുക"
        AppLanguage.PUNJABI -> "ਬੈਕਅੱਪ ਰੀਸਟੋਰ ਕਰੋ"
        else -> "Restore Backup"
    }

    val restoreBackupSub: String = when (lang) {
        AppLanguage.HINDI -> "सत्यापन के साथ बैकअप डेटा आयात करें"
        AppLanguage.HINGLISH -> "Import data with verification before replacing"
        AppLanguage.BENGALI -> "যাচাইকরণের সাথে ডেটা আমদানি করুন"
        AppLanguage.MARATHI -> "तपासणी करून बॅकअप डेटा आयात करा"
        AppLanguage.TELUGU -> "ధృవీకరణతో డేటాను దిగుమతి చేసుకోండి"
        AppLanguage.TAMIL -> "சரிபார்த்தலுடன் தரவை இறக்குமதி செய்"
        AppLanguage.GUJARATI -> "ચકાસણી સાથે ડેટા આયાત કરો"
        AppLanguage.KANNADA -> "ಪರಿಶೀಲನೆಯೊಂದಿಗೆ ಡೇಟಾ ಆಮದು ಮಾಡಿ"
        AppLanguage.MALAYALAM -> "സ്ഥിരീകരണത്തോടെ ഡാറ്റ ഇറക്കുമതി ചെയ്യുക"
        AppLanguage.PUNJABI -> "ਪੜਤਾਲ ਨਾਲ ਡੇਟਾ ਆਯਾਤ ਕਰੋ"
        else -> "Import data with verification before replacing"
    }

    val profileOwner: String = when (lang) {
        AppLanguage.HINDI -> "घर का खाता धारक"
        AppLanguage.HINGLISH -> "Household Account Owner"
        AppLanguage.BENGALI -> "গৃহস্থালীর অ্যাকাউন্ট মালিক"
        AppLanguage.MARATHI -> "घरगुती खातेधारक"
        AppLanguage.TELUGU -> "ఖాతా యజమాని"
        AppLanguage.TAMIL -> "குடும்ப கணக்கு உரிமையாளர்"
        AppLanguage.GUJARATI -> "ઘર ખાતાના માલિક"
        AppLanguage.KANNADA -> "ಖಾತೆಯ ಮಾಲೀಕರು"
        AppLanguage.MALAYALAM -> "അക്കൗണ്ട് ഉടമ"
        AppLanguage.PUNJABI -> "ਖਾਤਾ ਧਾਰਕ"
        else -> "Household Account Owner"
    }

    val edit: String = when (lang) {
        AppLanguage.HINDI -> "बदलें"
        AppLanguage.HINGLISH -> "Edit"
        AppLanguage.BENGALI -> "সম্পাদনা"
        AppLanguage.MARATHI -> "बदला"
        AppLanguage.TELUGU -> "సవరించు"
        AppLanguage.TAMIL -> "திருத்து"
        AppLanguage.GUJARATI -> "ફેરફાર"
        AppLanguage.KANNADA -> "ತಿದ್ದು"
        AppLanguage.MALAYALAM -> "മാറ്റുക"
        AppLanguage.PUNJABI -> "ਸੋਧੋ"
        else -> "Edit"
    }

    val cancel: String = when (lang) {
        AppLanguage.HINDI -> "रद्द करें"
        AppLanguage.HINGLISH -> "Cancel"
        AppLanguage.BENGALI -> "বাতিল"
        AppLanguage.MARATHI -> "रद्द करा"
        AppLanguage.TELUGU -> "రద్దు చేయి"
        AppLanguage.TAMIL -> "ரத்துசெய்"
        AppLanguage.GUJARATI -> "રદ કરો"
        AppLanguage.KANNADA -> "ರದ್ದುಮಾಡಿ"
        AppLanguage.MALAYALAM -> "റദ്ദാക്കുക"
        AppLanguage.PUNJABI -> "ਰੱਦ ਕਰੋ"
        else -> "Cancel"
    }

    val madeWithLove: String = "made with love by shibbux"
}

val LocalAppStrings = compositionLocalOf { AppStrings(AppLanguage.ENGLISH) }
