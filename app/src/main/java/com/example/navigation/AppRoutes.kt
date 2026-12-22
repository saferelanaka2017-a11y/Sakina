package com.example.navigation

object AppRoutes {
    const val HOME = "home"
    const val READER = "reader/{surahNumber}?ayah={ayahNumber}&muallim={muallim}"
    const val SURAH_LIST = "surah_list"
    const val SEARCH = "search?voice={startVoice}"
    const val AUDIO_QURAN = "audio_quran"
    const val TAFSIR_AUDIO = "tafsir_audio"
    const val KHATMA = "khatma"
    const val HIFZ = "hifz"
    const val PRAYER_TIMES = "prayer_times"
    const val QIBLA = "qibla"
    const val ADHKAR = "adhkar"
    const val DUAS = "duas"
    const val TASBEEH = "tasbeeh"
    const val FAVORITES = "favorites"
    const val SHARE_CARDS = "share_cards"
    const val PRAYER_GUIDE = "prayer_guide"
    const val RUQYAH = "ruqyah"
    const val HAJJ_UMRAH = "hajj_umrah"
    const val NAMES_OF_ALLAH = "names_of_allah"
    const val NEARBY_MOSQUES = "nearby_mosques"
    const val DEDICATION = "dedication"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val THEME_PICKER = "theme_picker"
    const val ICON_PICKER = "icon_picker"
    const val ABOUT = "about"
    const val STORAGE = "storage"
    const val SOURCES = "sources"
    const val CONTACT = "contact"

    fun reader(surahNumber: Int, ayahNumber: Int = 1, muallim: Boolean = false): String =
        "reader/$surahNumber?ayah=$ayahNumber&muallim=$muallim"

    fun search(startVoice: Boolean = false): String =
        "search?voice=$startVoice"
}
