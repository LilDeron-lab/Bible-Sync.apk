package com.example.data

enum class BibleTranslation(
    val code: String,
    val shortLabel: String,
    val fullName: String,
    val licenseSummary: String
) {
    KJV(
        code = "KJV",
        shortLabel = "KJV",
        fullName = "King James Version",
        licenseSummary = "Public Domain"
    ),
    SWULB(
        code = "SWULB",
        shortLabel = "Kiswahili",
        fullName = "Kiswahili Unlocked Literal Bible (ULB)",
        licenseSummary = "CC BY-SA 4.0 • Door43 Open License"
    ),
    BSB(
        code = "BSB",
        shortLabel = "BSB",
        fullName = "Berean Standard Bible",
        licenseSummary = "CC0 1.0 Public Domain"
    );

    fun toggled(): BibleTranslation = when (this) {
        KJV -> SWULB
        SWULB -> KJV
        BSB -> SWULB
    }
}

data class BibleBook(
    val id: Int,
    val testament: String,
    val nameEn: String,
    val nameSw: String,
    val abbr: String,
    val chapterCount: Int
) {
    fun displayName(translation: BibleTranslation): String =
        if (translation == BibleTranslation.SWULB) nameSw else nameEn
}

data class BibleVerse(
    val id: Long,
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val textKjv: String,
    val textSw: String,
    val textBsb: String
) {
    fun textFor(translation: BibleTranslation): String = when (translation) {
        BibleTranslation.KJV -> textKjv
        BibleTranslation.SWULB -> textSw
        BibleTranslation.BSB -> textBsb
    }
}

data class VerseSearchResult(
    val verse: BibleVerse,
    val book: BibleBook
)

data class ParsedReference(
    val book: BibleBook,
    val chapter: Int,
    val verse: Int?
)

object BibleReferenceParser {
    private val extraAliases = mapOf(
        "gen" to 1, "gn" to 1, "ge" to 1, "mwanzo" to 1,
        "exo" to 2, "ex" to 2, "kutoka" to 2,
        "lev" to 3, "lv" to 3, "walawi" to 3,
        "num" to 4, "nm" to 4, "hesabu" to 4,
        "deut" to 5, "dt" to 5, "kumbukumbu" to 5,
        "josh" to 6, "yoshua" to 6,
        "judg" to 7, "jdg" to 7, "waamuzi" to 7,
        "ruth" to 8, "ruthu" to 8,
        "1 sam" to 9, "1sam" to 9, "1 samweli" to 9,
        "2 sam" to 10, "2sam" to 10, "2 samweli" to 10,
        "1 kings" to 11, "1kgs" to 11, "1 wafalme" to 11,
        "2 kings" to 12, "2kgs" to 12, "2 wafalme" to 12,
        "1 chr" to 13, "1 chron" to 13, "1 mambo ya nyakati" to 13,
        "2 chr" to 14, "2 chron" to 14, "2 mambo ya nyakati" to 14,
        "ezra" to 15, "neh" to 16, "nehemia" to 16, "esth" to 17, "esta" to 17,
        "job" to 18, "ayubu" to 18,
        "ps" to 19, "psa" to 19, "psalm" to 19, "psalms" to 19, "zab" to 19, "zaburi" to 19,
        "prov" to 20, "pr" to 20, "mithali" to 20,
        "eccl" to 21, "mhubiri" to 21,
        "song" to 22, "sos" to 22, "wimbo" to 22,
        "isa" to 23, "isaya" to 23,
        "jer" to 24, "yeremia" to 24,
        "lam" to 25, "maombolezo" to 25,
        "ezek" to 26, "ezekieli" to 26,
        "dan" to 27, "danieli" to 27,
        "hos" to 28, "hosea" to 28, "joel" to 29, "yoeli" to 29,
        "amos" to 30, "amosi" to 30, "obad" to 31, "obadia" to 31,
        "jonah" to 32, "yona" to 32, "mic" to 33, "mika" to 33,
        "nah" to 34, "nahumu" to 34, "hab" to 35, "habakuki" to 35,
        "zeph" to 36, "sefania" to 36, "hag" to 37, "hagai" to 37,
        "zech" to 38, "zekaria" to 38, "mal" to 39, "malaki" to 39,
        "matt" to 40, "mt" to 40, "mathayo" to 40,
        "mk" to 41, "mark" to 41, "marko" to 41,
        "lk" to 42, "luke" to 42, "luka" to 42,
        "jn" to 43, "joh" to 43, "john" to 43, "yohana" to 43, "yoh" to 43,
        "acts" to 44, "matendo" to 44,
        "rom" to 45, "warumi" to 45,
        "1 cor" to 46, "1cor" to 46, "1 wakorintho" to 46,
        "2 cor" to 47, "2cor" to 47, "2 wakorintho" to 47,
        "gal" to 48, "wagalatia" to 48,
        "eph" to 49, "waefeso" to 49,
        "phil" to 50, "wafilipi" to 50,
        "col" to 51, "wakolosai" to 51,
        "1 thess" to 52, "1th" to 52, "1 wathesalonike" to 52,
        "2 thess" to 53, "2th" to 53, "2 wathesalonike" to 53,
        "1 tim" to 54, "1tim" to 54, "1 timotheo" to 54,
        "2 tim" to 55, "2tim" to 55, "2 timotheo" to 55,
        "titus" to 56, "tito" to 56, "phlm" to 57, "filemoni" to 57,
        "heb" to 58, "waebrania" to 58,
        "jas" to 59, "james" to 59, "yakobo" to 59,
        "1 pet" to 60, "1pet" to 60, "1 petro" to 60,
        "2 pet" to 61, "2pet" to 61, "2 petro" to 61,
        "1 jn" to 62, "1 john" to 62, "1 yohana" to 62,
        "2 jn" to 63, "2 john" to 63, "2 yohana" to 63,
        "3 jn" to 64, "3 john" to 64, "3 yohana" to 64,
        "jude" to 65, "yuda" to 65,
        "rev" to 66, "revelation" to 66, "ufunuo" to 66
    )

    private val refRegex = Regex("""^([1-3]?\s*[A-Za-zÀ-ÿ\s]+?)\s+(\d+)(?:[:.\s]+(\d+))?$""")

    fun parse(rawQuery: String, books: List<BibleBook>): ParsedReference? {
        val cleaned = rawQuery.trim().replace(Regex("\\s+"), " ")
        if (cleaned.isBlank() || books.isEmpty()) return null

        val match = refRegex.matchEntire(cleaned)
        if (match != null) {
            val bookPart = match.groupValues[1].trim().lowercase()
            val chapterNum = match.groupValues[2].toIntOrNull() ?: return null
            val verseNum = match.groupValues[3].toIntOrNull()
            val matchedBook = matchBook(bookPart, books) ?: return null
            val clampedChapter = chapterNum.coerceIn(1, matchedBook.chapterCount)
            return ParsedReference(matchedBook, clampedChapter, verseNum)
        }

        // Check if query is just a book name
        val bookOnly = matchBook(cleaned.lowercase(), books)
        if (bookOnly != null) {
            return ParsedReference(bookOnly, 1, null)
        }
        return null
    }

    fun matchBook(bookQueryLower: String, books: List<BibleBook>): BibleBook? {
        val aliasId = extraAliases[bookQueryLower]
        if (aliasId != null) {
            return books.firstOrNull { it.id == aliasId }
        }
        return books.firstOrNull {
            it.nameEn.equals(bookQueryLower, ignoreCase = true) ||
                it.nameSw.equals(bookQueryLower, ignoreCase = true) ||
                it.abbr.equals(bookQueryLower, ignoreCase = true)
        } ?: books.firstOrNull {
            it.nameEn.lowercase().startsWith(bookQueryLower) ||
                it.nameSw.lowercase().startsWith(bookQueryLower)
        }
    }
}
