package com.example.amordiario.ai

import java.text.Normalizer
import java.util.Locale

data class TranslationLanguage(
    val code: String,
    val nameEs: String,
    val nativeName: String,
    val nameEn: String,
    val flag: String,
    val isAuto: Boolean = false
) {
    val displayLabel: String get() = "$flag $nameEs"
}

data class LiveVoicePreset(
    val id: String,
    val label: String,
    val styleHint: String
)

object LiveTranslationCatalog {

    val AUTO_DETECT = TranslationLanguage(
        code = "auto",
        nameEs = "Detectar automáticamente",
        nativeName = "Auto-detect",
        nameEn = "Auto-detect",
        flag = "🌐",
        isAuto = true
    )

    /**
     * Complete catalog of languages supported by Gemini Live API / audio-generating 3.x models
     * (all 24 core languages plus 50+ extended 3.x languages).
     */
    val ALL_LANGUAGES: List<TranslationLanguage> = listOf(
        // Core & most used languages
        TranslationLanguage("es-US", "Español", "Español", "Spanish", "🇪🇸"),
        TranslationLanguage("en-US", "Inglés", "English", "English", "🇺🇸"),
        TranslationLanguage("fr-FR", "Francés", "Français", "French", "🇫🇷"),
        TranslationLanguage("pt-BR", "Portugués", "Português", "Portuguese", "🇧🇷"),
        TranslationLanguage("it-IT", "Italiano", "Italiano", "Italian", "🇮🇹"),
        TranslationLanguage("de-DE", "Alemán", "Deutsch", "German", "🇩🇪"),
        TranslationLanguage("ja-JP", "Japonés", "日本語", "Japanese", "🇯🇵"),
        TranslationLanguage("ko-KR", "Coreano", "한국어", "Korean", "🇰🇷"),
        TranslationLanguage("cmn", "Chino (Mandarín)", "中文 (普通话)", "Chinese Mandarin", "🇨🇳"),
        TranslationLanguage("ar-EG", "Árabe", "العربية", "Arabic", "🇪🇬"),
        TranslationLanguage("hi-IN", "Hindi", "हिन्दी", "Hindi", "🇮🇳"),
        TranslationLanguage("ru-RU", "Ruso", "Русский", "Russian", "🇷🇺"),
        TranslationLanguage("nl-NL", "Neerlandés", "Nederlands", "Dutch", "🇳🇱"),
        TranslationLanguage("pl-PL", "Polaco", "Polski", "Polish", "🇵🇱"),
        TranslationLanguage("th-TH", "Tailandés", "ไทย", "Thai", "🇹🇭"),
        TranslationLanguage("tr-TR", "Turco", "Türkçe", "Turkish", "🇹🇷"),
        TranslationLanguage("vi-VN", "Vietnamita", "Tiếng Việt", "Vietnamese", "🇻🇳"),
        TranslationLanguage("ro-RO", "Rumano", "Română", "Romanian", "🇷🇴"),
        TranslationLanguage("uk-UA", "Ucraniano", "Українська", "Ukrainian", "🇺🇦"),
        TranslationLanguage("id-ID", "Indonesio", "Bahasa Indonesia", "Indonesian", "🇮🇩"),
        TranslationLanguage("bn-BD", "Bengalí", "বাংলা", "Bengali", "🇧🇩"),
        TranslationLanguage("mr-IN", "Maratí", "मराठी", "Marathi", "🇮🇳"),
        TranslationLanguage("ta-IN", "Tamil", "தமிழ்", "Tamil", "🇮🇳"),
        TranslationLanguage("te-IN", "Telugú", "తెలుగు", "Telugu", "🇮🇳"),
        // Extended 3.x Live API languages
        TranslationLanguage("af", "Afrikáans", "Afrikaans", "Afrikaans", "🇿🇦"),
        TranslationLanguage("sq", "Albanés", "Shqip", "Albanian", "🇦🇱"),
        TranslationLanguage("am", "Amárico", "አማርኛ", "Amharic", "🇪🇹"),
        TranslationLanguage("hy", "Armenio", "Հայերեն", "Armenian", "🇦🇲"),
        TranslationLanguage("az", "Azerbaiyano", "Azərbaycan", "Azerbaijani", "🇦🇿"),
        TranslationLanguage("eu", "Euskera", "Euskara", "Basque", "🇪🇸"),
        TranslationLanguage("be", "Bielorruso", "Беларуская", "Belarusian", "🇧🇾"),
        TranslationLanguage("bg", "Búlgaro", "Български", "Bulgarian", "🇧🇬"),
        TranslationLanguage("my", "Birmano", "မြန်မာ", "Burmese", "🇲🇲"),
        TranslationLanguage("ca", "Catalán", "Català", "Catalan", "🇪🇸"),
        TranslationLanguage("ceb", "Cebuano", "Cebuano", "Cebuano", "🇵🇭"),
        TranslationLanguage("hr", "Croata", "Hrvatski", "Croatian", "🇭🇷"),
        TranslationLanguage("cs", "Checo", "Čeština", "Czech", "🇨🇿"),
        TranslationLanguage("da", "Danés", "Dansk", "Danish", "🇩🇰"),
        TranslationLanguage("et", "Estonio", "Eesti", "Estonian", "🇪🇪"),
        TranslationLanguage("fil", "Filipino", "Filipino", "Filipino", "🇵🇭"),
        TranslationLanguage("fi", "Finés", "Suomi", "Finnish", "🇫🇮"),
        TranslationLanguage("gl", "Gallego", "Galego", "Galician", "🇪🇸"),
        TranslationLanguage("ka", "Georgiano", "ქართული", "Georgian", "🇬🇪"),
        TranslationLanguage("el", "Griego", "Ελληνικά", "Greek", "🇬🇷"),
        TranslationLanguage("gu", "Guyaratí", "ગુજરાતી", "Gujarati", "🇮🇳"),
        TranslationLanguage("ht", "Criollo haitiano", "Kreyòl ayisyen", "Haitian Creole", "🇭🇹"),
        TranslationLanguage("he", "Hebreo", "עברית", "Hebrew", "🇮🇱"),
        TranslationLanguage("hu", "Húngaro", "Magyar", "Hungarian", "🇭🇺"),
        TranslationLanguage("is", "Islandés", "Íslenska", "Icelandic", "🇮🇸"),
        TranslationLanguage("jv", "Javanés", "Basa Jawa", "Javanese", "🇮🇩"),
        TranslationLanguage("kn", "Canarés", "ಕನ್ನಡ", "Kannada", "🇮🇳"),
        TranslationLanguage("kok", "Konkani", "कोंकणी", "Konkani", "🇮🇳"),
        TranslationLanguage("lo", "Lao", "ລາວ", "Lao", "🇱🇦"),
        TranslationLanguage("la", "Latín", "Latina", "Latin", "🏛️"),
        TranslationLanguage("lv", "Letón", "Latviešu", "Latvian", "🇱🇻"),
        TranslationLanguage("lt", "Lituano", "Lietuvių", "Lithuanian", "🇱🇹"),
        TranslationLanguage("lb", "Luxemburgués", "Lëtzebuergesch", "Luxembourgish", "🇱🇺"),
        TranslationLanguage("mk", "Macedonio", "Македонски", "Macedonian", "🇲🇰"),
        TranslationLanguage("mai", "Maithili", "मैथिली", "Maithili", "🇮🇳"),
        TranslationLanguage("mg", "Malgache", "Malagasy", "Malagasy", "🇲🇬"),
        TranslationLanguage("ms", "Malayo", "Bahasa Melayu", "Malay", "🇲🇾"),
        TranslationLanguage("ml", "Malabar", "മലയാളം", "Malayalam", "🇮🇳"),
        TranslationLanguage("mn", "Mongol", "Монгол", "Mongolian", "🇲🇳"),
        TranslationLanguage("ne", "Nepalí", "नेपाली", "Nepali", "🇳🇵"),
        TranslationLanguage("nb", "Noruego (Bokmål)", "Norsk Bokmål", "Norwegian Bokmal", "🇳🇴"),
        TranslationLanguage("nn", "Noruego (Nynorsk)", "Norsk Nynorsk", "Norwegian Nynorsk", "🇳🇴"),
        TranslationLanguage("or", "Odia", "ଓଡ଼ିଆ", "Odia", "🇮🇳"),
        TranslationLanguage("ps", "Pastún", "پښتو", "Pashto", "🇦🇫"),
        TranslationLanguage("fa", "Persa", "فارسی", "Persian", "🇮🇷"),
        TranslationLanguage("pa", "Punyabí", "ਪੰਜਾਬੀ", "Punjabi", "🇮🇳"),
        TranslationLanguage("sr", "Serbio", "Српски", "Serbian", "🇷🇸"),
        TranslationLanguage("sd", "Sindhi", "سنڌي", "Sindhi", "🇵🇰"),
        TranslationLanguage("si", "Cingalés", "සිංහල", "Sinhala", "🇱🇰"),
        TranslationLanguage("sk", "Eslovaco", "Slovenčina", "Slovak", "🇸🇰"),
        TranslationLanguage("sl", "Esloveno", "Slovenščina", "Slovenian", "🇸🇮"),
        TranslationLanguage("sw", "Suajili", "Kiswahili", "Swahili", "🇰🇪"),
        TranslationLanguage("sv", "Sueco", "Svenska", "Swedish", "🇸🇪"),
        TranslationLanguage("ur", "Urdu", "اردو", "Urdu", "🇵🇰")
    )

    val POPULAR_CODES: List<String> = listOf(
        "es-US", "en-US", "fr-FR", "pt-BR", "ja-JP", "ko-KR", "cmn", "it-IT", "de-DE", "ar-EG", "hi-IN"
    )

    val VOICE_PRESETS: List<LiveVoicePreset> = listOf(
        LiveVoicePreset("Aoede", "Aoede", "Suave"),
        LiveVoicePreset("Puck", "Puck", "Natural"),
        LiveVoicePreset("Kore", "Kore", "Clara"),
        LiveVoicePreset("Sulafat", "Sulafat", "Cálida"),
        LiveVoicePreset("Leda", "Leda", "Juvenil"),
        LiveVoicePreset("Charon", "Charon", "Serena"),
        LiveVoicePreset("Fenrir", "Fenrir", "Expresiva"),
        LiveVoicePreset("Orus", "Orus", "Firme")
    )

    val DEFAULT_SOURCE: TranslationLanguage = AUTO_DETECT
    val DEFAULT_TARGET: TranslationLanguage = ALL_LANGUAGES.first { it.code == "en-US" }
    val DEFAULT_VOICE: LiveVoicePreset = VOICE_PRESETS.first()

    fun findByCode(code: String): TranslationLanguage? =
        if (code == AUTO_DETECT.code) AUTO_DETECT
        else ALL_LANGUAGES.firstOrNull { it.code.equals(code, ignoreCase = true) }

    fun search(query: String, includeAuto: Boolean): List<TranslationLanguage> {
        val base = if (includeAuto) listOf(AUTO_DETECT) + ALL_LANGUAGES else ALL_LANGUAGES
        val normalizedQuery = normalizeForSearch(query)
        if (normalizedQuery.isEmpty()) return base
        return base.filter { lang ->
            normalizeForSearch(lang.nameEs).contains(normalizedQuery) ||
                normalizeForSearch(lang.nameEn).contains(normalizedQuery) ||
                normalizeForSearch(lang.nativeName).contains(normalizedQuery) ||
                normalizeForSearch(lang.code).contains(normalizedQuery)
        }
    }

    private fun normalizeForSearch(value: String): String {
        val decomposed = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase(Locale.ROOT)
    }
}
