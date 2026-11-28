package com.example.util

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String
) {
    ENGLISH("en", "English", "English"),
    HINDI("hi", "हिन्दी", "Hindi"),
    HINGLISH("hi-Latn", "Hinglish", "Hinglish"),
    BENGALI("bn", "বাংলা", "Bengali"),
    MARATHI("mr", "मराठी", "Marathi"),
    TELUGU("te", "తెలుగు", "Telugu"),
    TAMIL("ta", "தமிழ்", "Tamil"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada"),
    MALAYALAM("ml", "മലയാളം", "Malayalam"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi"),
    ODIA("or", "ଓଡ଼ିଆ", "Odia");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

object AppStrings {
    // Nav & Common Titles
    fun settingsAndMore(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Settings & More"
        AppLanguage.HINDI -> "सेटिंग्स और अधिक"
        AppLanguage.HINGLISH -> "Settings aur More"
        AppLanguage.BENGALI -> "সেটিংস এবং আরও"
        AppLanguage.MARATHI -> "सेटिंग्ज आणि अधिक"
        AppLanguage.TELUGU -> "సెట్టింగులు & మరిన్ని"
        AppLanguage.TAMIL -> "அமைப்புகள் & மேலும்"
        AppLanguage.GUJARATI -> "સેટિંગ્સ અને વધુ"
        AppLanguage.KANNADA -> "ಸೆಟ್ಟಿಂಗ್‌ಗಳು ಮತ್ತು ಇನ್ನಷ್ಟು"
        AppLanguage.MALAYALAM -> "ക്രമീകരണങ്ങളും കൂടുതലും"
        AppLanguage.PUNJABI -> "ਸੈਟਿੰਗਾਂ ਅਤੇ ਹੋਰ"
        AppLanguage.ODIA -> "ସେଟିଙ୍ଗ୍ସ ଏବଂ ଅଧିକ"
    }

    fun appLanguage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "App Language"
        AppLanguage.HINDI -> "ऐप की भाषा"
        AppLanguage.HINGLISH -> "App Language"
        AppLanguage.BENGALI -> "অ্যাপের ভাষা"
        AppLanguage.MARATHI -> "ॲपची भाषा"
        AppLanguage.TELUGU -> "యాప్ భాష"
        AppLanguage.TAMIL -> "செயலி மொழி"
        AppLanguage.GUJARATI -> "એપની ભાષા"
        AppLanguage.KANNADA -> "ಆ್ಯಪ್ ಭಾಷೆ"
        AppLanguage.MALAYALAM -> "ആപ്പ് ഭാഷ"
        AppLanguage.PUNJABI -> "ਐਪ ਦੀ ਭਾਸ਼ਾ"
        AppLanguage.ODIA -> "ଆପ୍ ଭାଷା"
    }

    fun chooseLanguage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Choose preferred language for the app"
        AppLanguage.HINDI -> "ऐप के लिए अपनी पसंदीदा भाषा चुनें"
        AppLanguage.HINGLISH -> "App ke liye apni pasandeeda language chunein"
        AppLanguage.BENGALI -> "অ্যাপের জন্য পছন্দের ভাষা বেছে নিন"
        AppLanguage.MARATHI -> "ॲपसाठी पसंतीची भाषा निवडा"
        AppLanguage.TELUGU -> "యాప్ కోసం మీ ప్రాధాన్యత భాషను ఎంచుకోండి"
        AppLanguage.TAMIL -> "செயலிக்கான விருப்ப மொழியைத் தேர்வுசெய்க"
        AppLanguage.GUJARATI -> "એપ માટે તમારી પસંદગીની ભાષા પસંદ કરો"
        AppLanguage.KANNADA -> "ಆ್ಯಪ್‌ಗಾಗಿ ಆದ್ಯತೆಯ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ"
        AppLanguage.MALAYALAM -> "ആപ്പിനായി ഇഷ്ടപ്പെട്ട ഭാഷ തിരഞ്ഞെടുക്കുക"
        AppLanguage.PUNJABI -> "ਐਪ ਲਈ ਆਪਣੀ ਪਸੰਦੀਦਾ ਭਾਸ਼ਾ ਚੁਣੋ"
        AppLanguage.ODIA -> "ଆପ୍ ପାଇଁ ପସନ୍ଦର ଭାଷା ବାଛନ୍ତୁ"
    }

    fun changeLanguage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Change Language"
        AppLanguage.HINDI -> "भाषा बदलें"
        AppLanguage.HINGLISH -> "Language Badlein"
        AppLanguage.BENGALI -> "ভাষা পরিবর্তন করুন"
        AppLanguage.MARATHI -> "भाषा बदला"
        AppLanguage.TELUGU -> "భాష మార్చండి"
        AppLanguage.TAMIL -> "மொழியை மாற்றவும்"
        AppLanguage.GUJARATI -> "ભાષા બદલો"
        AppLanguage.KANNADA -> "ಭಾಷೆ ಬದಲಾಯಿಸಿ"
        AppLanguage.MALAYALAM -> "ഭാഷ മാറ്റുക"
        AppLanguage.PUNJABI -> "ਭਾਸ਼ਾ ਬਦਲੋ"
        AppLanguage.ODIA -> "ଭାଷା ବଦଳାନ୍ତୁ"
    }

    fun languageUpdated(lang: AppLanguage, targetLangName: String): String = when (lang) {
        AppLanguage.ENGLISH -> "Language changed to $targetLangName"
        AppLanguage.HINDI -> "भाषा $targetLangName में बदल दी गई"
        AppLanguage.HINGLISH -> "Language change ho gayi: $targetLangName"
        AppLanguage.BENGALI -> "ভাষা $targetLangName এ পরিবর্তিত হয়েছে"
        AppLanguage.MARATHI -> "भाषा $targetLangName मध्ये बदलली"
        AppLanguage.TELUGU -> "భాష $targetLangName కి మార్చబడింది"
        AppLanguage.TAMIL -> "மொழி $targetLangName ஆக மாற்றப்பட்டது"
        AppLanguage.GUJARATI -> "ભાષા $targetLangName માં બદલાઈ ગઈ"
        AppLanguage.KANNADA -> "ಭಾಷೆ $targetLangName ಗೆ ಬದಲಾಗಿದೆ"
        AppLanguage.MALAYALAM -> "ഭാഷ $targetLangName ലേക്ക് മാറ്റി"
        AppLanguage.PUNJABI -> "ਭਾਸ਼ਾ $targetLangName ਵਿੱਚ ਬਦਲੀ ਗਈ"
        AppLanguage.ODIA -> "ଭାଷା $targetLangName କୁ ପରିବର୍ତ୍ତିତ ହେଲା"
    }

    // Navigation Tabs
    fun tabHome(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Home"
        AppLanguage.HINDI -> "होम"
        AppLanguage.HINGLISH -> "Home"
        AppLanguage.BENGALI -> "হোম"
        AppLanguage.MARATHI -> "मुख्यपृष्ठ"
        AppLanguage.TELUGU -> "హోమ్"
        AppLanguage.TAMIL -> "முகப்பு"
        AppLanguage.GUJARATI -> "હોમ"
        AppLanguage.KANNADA -> "ಮುಖಪುಟ"
        AppLanguage.MALAYALAM -> "ഹോം"
        AppLanguage.PUNJABI -> "ਹੋਮ"
        AppLanguage.ODIA -> "ହୋମ"
    }

    fun tabPeople(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Staff"
        AppLanguage.HINDI -> "स्टाफ"
        AppLanguage.HINGLISH -> "Staff"
        AppLanguage.BENGALI -> "কর্মী"
        AppLanguage.MARATHI -> "कर्मचारी"
        AppLanguage.TELUGU -> "సిబ్బంది"
        AppLanguage.TAMIL -> "பணியாளர்கள்"
        AppLanguage.GUJARATI -> "સ્ટાફ"
        AppLanguage.KANNADA -> "ಸಿಬ್ಬಂದಿ"
        AppLanguage.MALAYALAM -> "ജീവനക്കാർ"
        AppLanguage.PUNJABI -> "ਸਟਾਫ"
        AppLanguage.ODIA -> "କର୍ମଚାରୀ"
    }

    fun tabAttendance(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Attendance"
        AppLanguage.HINDI -> "हाजिरी"
        AppLanguage.HINGLISH -> "Haziri"
        AppLanguage.BENGALI -> "উপস্থিতি"
        AppLanguage.MARATHI -> "हजेरी"
        AppLanguage.TELUGU -> "హాజరు"
        AppLanguage.TAMIL -> "வருகை"
        AppLanguage.GUJARATI -> "હાજરી"
        AppLanguage.KANNADA -> "ಹಾಜರಾತಿ"
        AppLanguage.MALAYALAM -> "ഹാജർ"
        AppLanguage.PUNJABI -> "ਹਾਜ਼ਰੀ"
        AppLanguage.ODIA -> "ଉପସ୍ଥିତି"
    }

    fun tabReports(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Reports"
        AppLanguage.HINDI -> "रिपोर्ट्स"
        AppLanguage.HINGLISH -> "Reports"
        AppLanguage.BENGALI -> "রিপোর্ট"
        AppLanguage.MARATHI -> "अहवाल"
        AppLanguage.TELUGU -> "నివేదికలు"
        AppLanguage.TAMIL -> "அறிக்கைகள்"
        AppLanguage.GUJARATI -> "રિપોર્ટ્સ"
        AppLanguage.KANNADA -> "ವರದಿಗಳು"
        AppLanguage.MALAYALAM -> "റിപ്പോർട്ടുകൾ"
        AppLanguage.PUNJABI -> "ਰਿਪੋਰਟਾਂ"
        AppLanguage.ODIA -> "ରିପୋର୍ଟ"
    }

    fun tabMore(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "More"
        AppLanguage.HINDI -> "अधिक"
        AppLanguage.HINGLISH -> "More"
        AppLanguage.BENGALI -> "আরও"
        AppLanguage.MARATHI -> "अधिक"
        AppLanguage.TELUGU -> "మరిన్ని"
        AppLanguage.TAMIL -> "மேலும்"
        AppLanguage.GUJARATI -> "વધુ"
        AppLanguage.KANNADA -> "ಇನ್ನಷ್ಟು"
        AppLanguage.MALAYALAM -> "കൂടുതൽ"
        AppLanguage.PUNJABI -> "ਹੋਰ"
        AppLanguage.ODIA -> "ଅଧିକ"
    }

    // Backup & Data
    fun backupTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Backup & Data Management"
        AppLanguage.HINDI -> "बैकअप और डेटा प्रबंधन"
        AppLanguage.HINGLISH -> "Backup & Data Management"
        AppLanguage.BENGALI -> "ব্যাকআপ এবং ডেটা পরিচালনা"
        AppLanguage.MARATHI -> "बॅकअप आणि डेटा व्यवस्थापन"
        AppLanguage.TELUGU -> "బ్యాకప్ & డేటా నిర్వహణ"
        AppLanguage.TAMIL -> "காப்புப்பிரதி & தரவு மேலாண்மை"
        AppLanguage.GUJARATI -> "બેકઅપ અને ડેટા મેનેજમેન્ટ"
        AppLanguage.KANNADA -> "ಬ್ಯಾಕಪ್ ಮತ್ತು ಡೇಟಾ ನಿರ್ವಹಣೆ"
        AppLanguage.MALAYALAM -> "ബാക്കപ്പും ഡാറ്റ മാനേജ്‌മെന്റും"
        AppLanguage.PUNJABI -> "ਬੈਕਅੱਪ ਅਤੇ ਡਾਟਾ ਪ੍ਰਬੰਧਨ"
        AppLanguage.ODIA -> "ବ୍ୟାକଅପ୍ ଏବଂ ଡାଟା ପରିଚାଳନା"
    }

    fun exportBackup(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Export Backup (JSON)"
        AppLanguage.HINDI -> "बैकअप एक्सपोर्ट करें (JSON)"
        AppLanguage.HINGLISH -> "Backup Export Karein (JSON)"
        AppLanguage.BENGALI -> "ব্যাকআপ এক্সপোর্ট করুন (JSON)"
        AppLanguage.MARATHI -> "बॅकअप एक्सपोर्ट करा (JSON)"
        AppLanguage.TELUGU -> "బ్యాకప్ ఎగుమతి చేయండి (JSON)"
        AppLanguage.TAMIL -> "காப்புப்பிரதியை ஏற்றுமதி செய் (JSON)"
        AppLanguage.GUJARATI -> "બેકઅપ એક્સપોર્ટ કરો (JSON)"
        AppLanguage.KANNADA -> "ಬ್ಯಾಕಪ್ ರಫ್ತು ಮಾಡಿ (JSON)"
        AppLanguage.MALAYALAM -> "ബാക്കപ്പ് കയറ്റുമതി ചെയ്യുക (JSON)"
        AppLanguage.PUNJABI -> "ਬੈਕਅੱਪ ਐਕਸਪੋਰਟ ਕਰੋ (JSON)"
        AppLanguage.ODIA -> "ବ୍ୟାକଅପ୍ ଏକ୍ସପୋର୍ଟ କରନ୍ତୁ (JSON)"
    }

    fun exportBackupSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Save a secure offline backup of all your data"
        AppLanguage.HINDI -> "अपने सभी डेटा का सुरक्षित ऑफलाइन बैकअप सेव करें"
        AppLanguage.HINGLISH -> "Apne saare data ka safe offline backup save karein"
        AppLanguage.BENGALI -> "আপনার সমস্ত ডেটার নিরাপদ অফলাইন ব্যাকআপ সংরক্ষণ করুন"
        AppLanguage.MARATHI -> "तुमच्या सर्व डेटाचा सुरक्षित ऑफलाइन बॅकअप जतन करा"
        AppLanguage.TELUGU -> "మీ మొత్తం డేటా యొక్క సురక్షిత ఆఫ్‌లైన్ బ్యాకప్‌ను సేవ్ చేయండి"
        AppLanguage.TAMIL -> "உங்கள் எல்லா தரவுகளின் பாதுகாப்பான ஆஃப்லைன் காப்புப்பிரதியைச் சேமிக்கவும்"
        AppLanguage.GUJARATI -> "તમારા તમામ ડેટાનો સુરક્ષિત ઑફલાઇન બેકઅપ સાચવો"
        AppLanguage.KANNADA -> "ನಿಮ್ಮ ಎಲ್ಲಾ ಡೇಟಾದ ಸುರಕ್ಷಿತ ಆಫ್‌ಲೈನ್ ಬ್ಯಾಕಪ್ ಉಳಿಸಿ"
        AppLanguage.MALAYALAM -> "നിങ്ങളുടെ എല്ലാ ഡാറ്റയുടെയും സുരക്ഷിതമായ ഓഫ്‌ലൈൻ ബാക്കപ്പ് സൂക്ഷിക്കുക"
        AppLanguage.PUNJABI -> "ਆਪਣੇ ਸਾਰੇ ਡੇਟਾ ਦਾ ਸੁਰੱਖਿਅਤ ਔਫਲਾਈਨ ਬੈਕਅੱਪ ਸੁਰੱਖਿਅਤ ਕਰੋ"
        AppLanguage.ODIA -> "ଆପଣଙ୍କ ସମସ୍ତ ଡାଟାର ସୁରକ୍ଷିତ ଅଫଲାଇନ୍ ବ୍ୟାକଅପ୍ ସଞ୍ଚୟ କରନ୍ତୁ"
    }

    fun restoreBackup(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Restore Backup"
        AppLanguage.HINDI -> "बैकअप रीस्टोर करें"
        AppLanguage.HINGLISH -> "Backup Restore Karein"
        AppLanguage.BENGALI -> "ব্যাকআপ রিস্টোর করুন"
        AppLanguage.MARATHI -> "बॅकअप पुनर्संचयित करा"
        AppLanguage.TELUGU -> "బ్యాకప్ పునరుద్ధరించండి"
        AppLanguage.TAMIL -> "காப்புப்பிரதியை மீட்டமைக்கவும்"
        AppLanguage.GUJARATI -> "બેકઅપ રીસ્ટોર કરો"
        AppLanguage.KANNADA -> "ಬ್ಯಾಕಪ್ ಮರುಸ್ಥಾಪಿಸಿ"
        AppLanguage.MALAYALAM -> "ബാക്കപ്പ് പുനഃസ്ഥാപിക്കുക"
        AppLanguage.PUNJABI -> "ਬੈਕਅੱਪ ਰੀਸਟੋਰ ਕਰੋ"
        AppLanguage.ODIA -> "ବ୍ୟାକଅପ୍ ରିଷ୍ଟୋର କରନ୍ତୁ"
    }

    fun restoreBackupSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Import data with verification before replacing"
        AppLanguage.HINDI -> "बदलने से पहले जांच के साथ डेटा आयात करें"
        AppLanguage.HINGLISH -> "Verification ke sath purana data wapas laayein"
        AppLanguage.BENGALI -> "পরিবর্তন করার আগে যাচাইকরণ সহ ডেটা আনুন"
        AppLanguage.MARATHI -> "बदलण्यापूर्वी पडताळणीसह डेटा आयात करा"
        AppLanguage.TELUGU -> "భర్తీ చేయడానికి ముందు ధృవీకరణతో డేటాను దిగుమతి చేయండి"
        AppLanguage.TAMIL -> "மாற்றுவதற்கு முன் சரிபார்ப்புடன் தரவை இறக்குமதி செய்யவும்"
        AppLanguage.GUJARATI -> "બદલતા પહેલા ચકાસણી સાથે ડેટા આયાત કરો"
        AppLanguage.KANNADA -> "ಬದಲಾಯಿಸುವ ಮೊದಲು ಪರಿಶೀಲನೆಯೊಂದಿಗೆ ಡೇಟಾ ಆಮದು ಮಾಡಿ"
        AppLanguage.MALAYALAM -> "മാറ്റുന്നതിന് മുമ്പ് സ്ഥിരീകരണത്തോടെ ഡാറ്റ ഇറക്കുമതി ചെയ്യുക"
        AppLanguage.PUNJABI -> "ਬਦਲਣ ਤੋਂ ਪਹਿਲਾਂ ਪੁਸ਼ਟੀਕਰਨ ਨਾਲ ਡਾਟਾ ਇੰਪੋਰਟ ਕਰੋ"
        AppLanguage.ODIA -> "ପରିବର୍ତ୍ତନ କରିବା ପୂର୍ବରୁ ଯାଞ୍ଚ ସହିତ ଡାଟା ଆମଦାନୀ କରନ୍ତୁ"
    }

    // Common Buttons
    fun edit(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Edit"
        AppLanguage.HINDI -> "संपादित करें"
        AppLanguage.HINGLISH -> "Edit"
        AppLanguage.BENGALI -> "সম্পাদনা"
        AppLanguage.MARATHI -> "संपादित करा"
        AppLanguage.TELUGU -> "సవరించు"
        AppLanguage.TAMIL -> "திருத்து"
        AppLanguage.GUJARATI -> "સંપાદિત કરો"
        AppLanguage.KANNADA -> "ಸಂಪಾದಿಸಿ"
        AppLanguage.MALAYALAM -> "മാറ്റുക"
        AppLanguage.PUNJABI -> "ਸੋਧੋ"
        AppLanguage.ODIA -> "ଏଡିଟ୍ କରନ୍ତୁ"
    }

    fun save(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Save"
        AppLanguage.HINDI -> "सहेजें"
        AppLanguage.HINGLISH -> "Save Karein"
        AppLanguage.BENGALI -> "সংরক্ষণ করুন"
        AppLanguage.MARATHI -> "जतन करा"
        AppLanguage.TELUGU -> "సేవ్ చేయండి"
        AppLanguage.TAMIL -> "சேமி"
        AppLanguage.GUJARATI -> "સાચવો"
        AppLanguage.KANNADA -> "ಉಳಿಸಿ"
        AppLanguage.MALAYALAM -> "സേവ് ചെയ്യുക"
        AppLanguage.PUNJABI -> "ਸੇਵ ਕਰੋ"
        AppLanguage.ODIA -> "ସେଭ୍ କରନ୍ତୁ"
    }

    fun cancel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Cancel"
        AppLanguage.HINDI -> "रद्द करें"
        AppLanguage.HINGLISH -> "Cancel"
        AppLanguage.BENGALI -> "বাতিল"
        AppLanguage.MARATHI -> "रद्द करा"
        AppLanguage.TELUGU -> "రద్దు చేయండి"
        AppLanguage.TAMIL -> "ரத்துசெய்"
        AppLanguage.GUJARATI -> "રદ કરો"
        AppLanguage.KANNADA -> "ರದ್ದುಮಾಡಿ"
        AppLanguage.MALAYALAM -> "റദ്ദാക്കുക"
        AppLanguage.PUNJABI -> "ਰੱਦ ਕਰੋ"
        AppLanguage.ODIA -> "ବାତିଲ କରନ୍ତୁ"
    }

    fun accountOwner(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Household Account Owner"
        AppLanguage.HINDI -> "परिवार खाता स्वामी"
        AppLanguage.HINGLISH -> "Household Account Owner"
        AppLanguage.BENGALI -> "পরিবার অ্যাকাউন্ট মালিক"
        AppLanguage.MARATHI -> "घरगुती खाते मालक"
        AppLanguage.TELUGU -> "గృహ ఖాతా యజమాని"
        AppLanguage.TAMIL -> "குடும்பக் கணக்கு உரிமையாளர்"
        AppLanguage.GUJARATI -> "ઘરગથ્થુ ખાતા માલિક"
        AppLanguage.KANNADA -> "ಮನೆತನದ ಖಾತೆ ಮಾಲೀಕ"
        AppLanguage.MALAYALAM -> "കുടുംബ അക്കൗണ്ട് ഉടമ"
        AppLanguage.PUNJABI -> "ਘਰੇਲੂ ਖਾਤਾ ਮਾਲਕ"
        AppLanguage.ODIA -> "ପରିବାର ଖାତା ମାଲିକ"
    }

    fun appTagline(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Your Daily Household & Staff Expense Tracker"
        AppLanguage.HINDI -> "आपके हर काम का हिसाब"
        AppLanguage.HINGLISH -> "Apke Har Kaam Ka Hisab"
        AppLanguage.BENGALI -> "আপনার প্রতিদিনের কাজের হিসাব"
        AppLanguage.MARATHI -> "तुमच्या प्रत्येक कामाचा हिशोब"
        AppLanguage.TELUGU -> "మీ ప్రతి పనికి లెక్క"
        AppLanguage.TAMIL -> "உங்கள் ஒவ்வொரு வேலைக்கும் கணக்கு"
        AppLanguage.GUJARATI -> "તમારા દરેક કામનો હિસાબ"
        AppLanguage.KANNADA -> "ನಿಮ್ಮ ಪ್ರತಿಯೊಂದು ಕೆಲಸದ ಲೆಕ್ಕ"
        AppLanguage.MALAYALAM -> "നിങ്ങളുടെ ഓരോ ജോലിയുടെയും കണക്ക്"
        AppLanguage.PUNJABI -> "ਤੁਹਾਡੇ ਹਰ ਕੰਮ ਦਾ ਹਿਸਾਬ"
        AppLanguage.ODIA -> "ଆପଣଙ୍କ ପ୍ରତ୍ୟେକ କାର୍ଯ୍ୟର ହିସାବ"
    }

    fun greetingSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Household management made simple!"
        AppLanguage.HINDI -> "घर का हिसाब, अब और भी आसान!"
        AppLanguage.HINGLISH -> "Ghar ka hisaab, ab aur aasan!"
        AppLanguage.BENGALI -> "গৃহস্থালীর হিসাব, এবার আরও সহজ!"
        AppLanguage.MARATHI -> "घराचा हिशोब, आता आणखी सोपा!"
        AppLanguage.TELUGU -> "ఇంటి లెక్కలు, ఇప్పుడు మరింత సులభం!"
        AppLanguage.TAMIL -> "வீட்டுக் கணக்கு, இப்போது இன்னும் எளிது!"
        AppLanguage.GUJARATI -> "ઘરનો હિસાબ, હવે વધુ સરળ!"
        AppLanguage.KANNADA -> "ಮನೆ ಲೆಕ್ಕಪತ್ರ, ಈಗ ಇನ್ನಷ್ಟು ಸುಲಭ!"
        AppLanguage.MALAYALAM -> "വീട്ടുകാര്യങ്ങളുടെ കണക്കുകൾ, ഇനി കൂടുതൽ ലളിതം!"
        AppLanguage.PUNJABI -> "ਘਰ ਦਾ ਹਿਸਾਬ, ਹੁਣ ਹੋਰ ਵੀ ਆਸਾਨ!"
        AppLanguage.ODIA -> "ଘରର ହିସାବ, ଏବେ ଆହୁରି ସହଜ!"
    }

    fun totalPending(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Total Pending"
        AppLanguage.HINDI -> "कुल बकाया"
        AppLanguage.HINGLISH -> "Total Pending"
        AppLanguage.BENGALI -> "মোট বকেয়া"
        AppLanguage.MARATHI -> "एकूण बाकी"
        AppLanguage.TELUGU -> "మొత్తం బకాయి"
        AppLanguage.TAMIL -> "மொத்த நிலுவை"
        AppLanguage.GUJARATI -> "કુલ બાકી"
        AppLanguage.KANNADA -> "ಒಟ್ಟು ಬಾಕಿ"
        AppLanguage.MALAYALAM -> "ആകെ കുടിശ്ശിക"
        AppLanguage.PUNJABI -> "ਕੁੱਲ ਬਕਾਇਆ"
        AppLanguage.ODIA -> "ମୋଟ ବକେୟା"
    }

    fun thisMonthBill(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "This Month Bill"
        AppLanguage.HINDI -> "इस महीने का बिल"
        AppLanguage.HINGLISH -> "Is Mahine Ka Bill"
        AppLanguage.BENGALI -> "এই মাসের বিল"
        AppLanguage.MARATHI -> "या महिन्याचे बिल"
        AppLanguage.TELUGU -> "ఈ నెల బిల్లు"
        AppLanguage.TAMIL -> "இந்த மாத பில்"
        AppLanguage.GUJARATI -> "આ મહિનાનું બિલ"
        AppLanguage.KANNADA -> "ಈ ತಿಂಗಳ ಬಿಲ್"
        AppLanguage.MALAYALAM -> "ഈ മാസത്തെ ബിൽ"
        AppLanguage.PUNJABI -> "ਇਸ ਮਹੀਨੇ ਦਾ ਬਿੱਲ"
        AppLanguage.ODIA -> "ଏହି ମାସର ବିଲ୍"
    }

    fun paid(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Paid"
        AppLanguage.HINDI -> "भुगतान किया"
        AppLanguage.HINGLISH -> "Chukaya Gaya"
        AppLanguage.BENGALI -> "পরিশোধিত"
        AppLanguage.MARATHI -> "दिलेले"
        AppLanguage.TELUGU -> "చెల్లించినది"
        AppLanguage.TAMIL -> "செலுத்தப்பட்டது"
        AppLanguage.GUJARATI -> "ચૂકવેલ"
        AppLanguage.KANNADA -> "ಪಾವತಿಸಲಾಗಿದೆ"
        AppLanguage.MALAYALAM -> "നൽകിയത്"
        AppLanguage.PUNJABI -> "ਅਦਾ ਕੀਤਾ"
        AppLanguage.ODIA -> "ଦିଆଯାଇଛି"
    }

    fun totalPeople(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Total Staff"
        AppLanguage.HINDI -> "कुल कर्मचारी"
        AppLanguage.HINGLISH -> "Total Staff"
        AppLanguage.BENGALI -> "মোট কর্মী"
        AppLanguage.MARATHI -> "एकूण कर्मचारी"
        AppLanguage.TELUGU -> "మొత్తం సిబ్బంది"
        AppLanguage.TAMIL -> "மொத்த பணியாளர்கள்"
        AppLanguage.GUJARATI -> "કુલ સ્ટાફ"
        AppLanguage.KANNADA -> "ಒಟ್ಟು ಸಿಬ್ಬಂದಿ"
        AppLanguage.MALAYALAM -> "ആകെ ജീവനക്കാർ"
        AppLanguage.PUNJABI -> "ਕੁੱਲ ਸਟਾਫ"
        AppLanguage.ODIA -> "ମୋଟ କର୍ମଚାରୀ"
    }

    fun quickActions(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Quick Actions"
        AppLanguage.HINDI -> "त्वरित क्रियाएं"
        AppLanguage.HINGLISH -> "Quick Actions"
        AppLanguage.BENGALI -> "দ্রুত কাজ"
        AppLanguage.MARATHI -> "त्वरित कृती"
        AppLanguage.TELUGU -> "త్వరిత చర్యలు"
        AppLanguage.TAMIL -> "விரைவு செயல்கள்"
        AppLanguage.GUJARATI -> "ઝડપી ક્રિયાઓ"
        AppLanguage.KANNADA -> "ತ್ವರಿತ ಕ್ರಿಯೆಗಳು"
        AppLanguage.MALAYALAM -> "ദ്രുത നടപടികൾ"
        AppLanguage.PUNJABI -> "ਤੁਰੰਤ ਕਾਰਵਾਈਆਂ"
        AppLanguage.ODIA -> "ତୁରନ୍ତ କାର୍ଯ୍ୟ"
    }

    fun addPerson(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Add Person"
        AppLanguage.HINDI -> "कर्मचारी जोड़ें"
        AppLanguage.HINGLISH -> "Person Jodein"
        AppLanguage.BENGALI -> "কর্মী যোগ করুন"
        AppLanguage.MARATHI -> "व्यक्ती जोडा"
        AppLanguage.TELUGU -> "వ్యక్తిని జోడించండి"
        AppLanguage.TAMIL -> "நபரைச் சேர்க்க"
        AppLanguage.GUJARATI -> "વ્યક્તિ ઉમેરો"
        AppLanguage.KANNADA -> "ವ್ಯಕ್ತಿಯನ್ನು ಸೇರಿಸಿ"
        AppLanguage.MALAYALAM -> "വ്യക്തിയെ ചേർക്കുക"
        AppLanguage.PUNJABI -> "ਵਿਅਕਤੀ ਸ਼ਾਮਲ ਕਰੋ"
        AppLanguage.ODIA -> "ବ୍ୟକ୍ତି ଯୋଡନ୍ତୁ"
    }

    fun attendance(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Attendance"
        AppLanguage.HINDI -> "हाजिरी"
        AppLanguage.HINGLISH -> "Haziri"
        AppLanguage.BENGALI -> "উপস্থিতি"
        AppLanguage.MARATHI -> "हजेरी"
        AppLanguage.TELUGU -> "హాజరు"
        AppLanguage.TAMIL -> "வருகை"
        AppLanguage.GUJARATI -> "હાજરી"
        AppLanguage.KANNADA -> "ಹಾಜರಾತಿ"
        AppLanguage.MALAYALAM -> "ഹാജർ"
        AppLanguage.PUNJABI -> "ਹਾਜ਼ਰੀ"
        AppLanguage.ODIA -> "ଉପସ୍ଥିତି"
    }

    fun payment(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Payment"
        AppLanguage.HINDI -> "भुगतान"
        AppLanguage.HINGLISH -> "Payment"
        AppLanguage.BENGALI -> "পেমেন্ট"
        AppLanguage.MARATHI -> "पेमेंट"
        AppLanguage.TELUGU -> "చెల్లింపు"
        AppLanguage.TAMIL -> "கட்டணம்"
        AppLanguage.GUJARATI -> "ચુકવણી"
        AppLanguage.KANNADA -> "ಪಾವತಿ"
        AppLanguage.MALAYALAM -> "പേയ്‌മെന്റ്"
        AppLanguage.PUNJABI -> "ਭੁਗਤਾਨ"
        AppLanguage.ODIA -> "ପେମେଣ୍ଟ"
    }

    fun dailyBill(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Daily Bill"
        AppLanguage.HINDI -> "दैनिक बिल"
        AppLanguage.HINGLISH -> "Daily Bill"
        AppLanguage.BENGALI -> "দৈনিক বিল"
        AppLanguage.MARATHI -> "दैनिक बिल"
        AppLanguage.TELUGU -> "రోజువారీ బిల్లు"
        AppLanguage.TAMIL -> "தினசரி பில்"
        AppLanguage.GUJARATI -> "દૈનિક બિલ"
        AppLanguage.KANNADA -> "ದೈನಂದಿನ ಬಿಲ್"
        AppLanguage.MALAYALAM -> "ദിവസേനയുള്ള ബിൽ"
        AppLanguage.PUNJABI -> "ਰੋਜ਼ਾਨਾ ਬਿੱਲ"
        AppLanguage.ODIA -> "ଦୈନିକ ବିଲ୍"
    }

    fun settlement(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Settlement"
        AppLanguage.HINDI -> "हिसाब चुकता"
        AppLanguage.HINGLISH -> "Hisaab Chukta"
        AppLanguage.BENGALI -> "নিষ্পত্তি"
        AppLanguage.MARATHI -> "हिशोब पूर्ण"
        AppLanguage.TELUGU -> "సెటిల్‌మెంట్"
        AppLanguage.TAMIL -> "தீர்வு"
        AppLanguage.GUJARATI -> "પતાવટ"
        AppLanguage.KANNADA -> "ಇತ್ಯರ್ಥ"
        AppLanguage.MALAYALAM -> "സെറ്റിൽമെന്റ്"
        AppLanguage.PUNJABI -> "ਨਿਪਟਾਰਾ"
        AppLanguage.ODIA -> "ଫଇସଲା"
    }

    fun calculator(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Calculator"
        AppLanguage.HINDI -> "कैलकुलेटर"
        AppLanguage.HINGLISH -> "Calculator"
        AppLanguage.BENGALI -> "ক্যালকুলেটর"
        AppLanguage.MARATHI -> "कॅल्क्युलेटर"
        AppLanguage.TELUGU -> "కాలిక్యులేటర్"
        AppLanguage.TAMIL -> "கால்குலேட்டர்"
        AppLanguage.GUJARATI -> "કેલ્ક્યુલેટર"
        AppLanguage.KANNADA -> "ಕ್ಯಾಲ್ಕುಲೇಟರ್"
        AppLanguage.MALAYALAM -> "കാൽക്കുലേറ്റർ"
        AppLanguage.PUNJABI -> "ਕੈਲਕੁਲੇਟਰ"
        AppLanguage.ODIA -> "କାଲକୁଲେଟର"
    }

    fun peopleAndServices(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "People & Services"
        AppLanguage.HINDI -> "लोग और सेवाएं"
        AppLanguage.HINGLISH -> "People & Services"
        AppLanguage.BENGALI -> "ব্যক্তি ও পরিষেবা"
        AppLanguage.MARATHI -> "लोक आणि सेवा"
        AppLanguage.TELUGU -> "వ్యక్తులు & సేవలు"
        AppLanguage.TAMIL -> "நபர்கள் & சேவைகள்"
        AppLanguage.GUJARATI -> "લોકો અને સેવાઓ"
        AppLanguage.KANNADA -> "ಜನರು & ಸೇವೆಗಳು"
        AppLanguage.MALAYALAM -> "ആളുകളും സേവനങ്ങളും"
        AppLanguage.PUNJABI -> "ਲੋਕ ਅਤੇ ਸੇਵਾਵਾਂ"
        AppLanguage.ODIA -> "ଲୋକ ଏବଂ ସେବା"
    }

    fun viewAll(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "View All"
        AppLanguage.HINDI -> "सभी देखें"
        AppLanguage.HINGLISH -> "Sabhi Dekhein"
        AppLanguage.BENGALI -> "সব দেখুন"
        AppLanguage.MARATHI -> "सर्व पहा"
        AppLanguage.TELUGU -> "అన్నీ చూడండి"
        AppLanguage.TAMIL -> "அனைத்தும் காண்க"
        AppLanguage.GUJARATI -> "બધું જુઓ"
        AppLanguage.KANNADA -> "ಎಲ್ಲವನ್ನೂ ವೀಕ್ಷಿಸಿ"
        AppLanguage.MALAYALAM -> "എല്ലാം കാണുക"
        AppLanguage.PUNJABI -> "ਸਭ ਦੇਖੋ"
        AppLanguage.ODIA -> "ସବୁ ଦେଖନ୍ତୁ"
    }

    fun recentPayments(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Recent Payments"
        AppLanguage.HINDI -> "हाल के भुगतान"
        AppLanguage.HINGLISH -> "Recent Payments"
        AppLanguage.BENGALI -> "সাম্প্রতিক পেমেন্ট"
        AppLanguage.MARATHI -> "अलीकडील पेमेंट"
        AppLanguage.TELUGU -> "ఇటీవలి చెల్లింపులు"
        AppLanguage.TAMIL -> "சமீபத்திய கொடுப்பனவுகள்"
        AppLanguage.GUJARATI -> "તાજેતરના ચુકવણીઓ"
        AppLanguage.KANNADA -> "ಇತ್ತೀಚಿನ ಪಾವತಿಗಳು"
        AppLanguage.MALAYALAM -> "സമീപകാല പേയ്‌മെന്റുകൾ"
        AppLanguage.PUNJABI -> "ਹਾਲੀਆ ਭੁਗਤਾਨ"
        AppLanguage.ODIA -> "ସାମ୍ପ୍ରତିକ ପେମେଣ୍ଟ"
    }
}
