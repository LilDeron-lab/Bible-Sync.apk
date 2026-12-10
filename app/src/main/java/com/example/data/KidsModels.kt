package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class KidsLanguage(val code: String, val label: String, val shortLabel: String) {
    EN("EN", "English", "EN"),
    SW("SW", "Kiswahili", "SW");

    fun toggled(): KidsLanguage = if (this == EN) SW else EN
}

enum class KidsCategory(
    val key: String,
    val titleEn: String,
    val titleSw: String,
    val badgeEmoji: String,
    @DrawableRes val coverRes: Int
) {
    FAITH_OBEDIENCE(
        key = "FAITH_OBEDIENCE",
        titleEn = "Faith & Obedience",
        titleSw = "Imani na Utii",
        badgeEmoji = "\uD83C\uDF08",
        coverRes = R.drawable.img_kids_cat_faith
    ),
    KINDNESS_LOVE(
        key = "KINDNESS_LOVE",
        titleEn = "Kindness, Love & Forgiveness",
        titleSw = "Wema, Upendo na Msamaha",
        badgeEmoji = "❤\uFE0F",
        coverRes = R.drawable.img_kids_cat_kindness
    ),
    WISDOM_CHARACTER(
        key = "WISDOM_CHARACTER",
        titleEn = "Wisdom, Honesty & Character",
        titleSw = "Hekima, Uaminifu na Tabia",
        badgeEmoji = "\uD83D\uDC51",
        coverRes = R.drawable.img_kids_cat_wisdom
    ),
    MIRACLES_JESUS(
        key = "MIRACLES_JESUS",
        titleEn = "Miracles, Hope & Life of Jesus",
        titleSw = "Miujiza, Tumaini na Yesu",
        badgeEmoji = "✨",
        coverRes = R.drawable.img_kids_cat_miracles
    );

    fun title(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) titleEn else titleSw

    companion object {
        fun fromKey(key: String): KidsCategory =
            entries.firstOrNull { it.key == key } ?: FAITH_OBEDIENCE
    }
}

data class SceneIllustrationSpec(
    val backdrop: String,
    val prop: String,
    val pose: String,
    val companion: String,
    val effect: String
)

data class KidsStoryScene(
    val sceneNumber: Int,
    val headingEn: String,
    val headingSw: String,
    val reference: String,
    val textEn: String,
    val textSw: String,
    val illustration: SceneIllustrationSpec
) {
    fun heading(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) headingEn else headingSw
    fun text(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) textEn else textSw
}

data class KidsQuizQuestion(
    val questionEn: String,
    val questionSw: String,
    val optionsEn: List<String>,
    val optionsSw: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationSw: String
) {
    fun question(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) questionEn else questionSw
    fun options(lang: KidsLanguage): List<String> = if (lang == KidsLanguage.EN) optionsEn else optionsSw
    fun explanation(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) explanationEn else explanationSw
}

data class KidsStory(
    val id: Int,
    val category: KidsCategory,
    val titleEn: String,
    val titleSw: String,
    val reference: String,
    val character: String,
    val ageMin: Int,
    val ageMax: Int,
    val moralEn: String,
    val moralSw: String,
    val coverIllustration: SceneIllustrationSpec,
    val scenes: List<KidsStoryScene>,
    val quiz: List<KidsQuizQuestion>
) {
    fun title(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) titleEn else titleSw
    fun moral(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) moralEn else moralSw
}

enum class KidsAchievementId(
    val emoji: String,
    val titleEn: String,
    val titleSw: String,
    val descEn: String,
    val descSw: String
) {
    STORY_STAR(
        emoji = "⭐",
        titleEn = "Story Star",
        titleSw = "Nyota ya Hadithi",
        descEn = "Finish reading your first Bible story",
        descSw = "Maliza kusoma hadithi yako ya kwanza ya Biblia"
    ),
    QUIZ_STAR(
        emoji = "\uD83C\uDF1F",
        titleEn = "Quiz Star",
        titleSw = "Nyota ya Maswali",
        descEn = "Complete your first Bible story quiz",
        descSw = "Maliza jaribio lako la kwanza la hadithi"
    ),
    BIBLE_READER(
        emoji = "\uD83D\uDCD6",
        titleEn = "Bible Reader",
        titleSw = "Msomaji wa Biblia",
        descEn = "Finish 10 Bible stories",
        descSw = "Maliza hadithi 10 za Biblia"
    ),
    BIBLE_EXPLORER(
        emoji = "\uD83E\uDDED",
        titleEn = "Bible Explorer",
        titleSw = "Mchunguzi wa Biblia",
        descEn = "Finish 20 Bible stories",
        descSw = "Maliza hadithi 20 za Biblia"
    ),
    BIBLE_CHAMPION(
        emoji = "\uD83C\uDFC6",
        titleEn = "Bible Champion",
        titleSw = "Bingwa wa Biblia",
        descEn = "Complete all 40 stories and quizzes",
        descSw = "Maliza hadithi zote 40 na majaribio yote"
    );

    fun title(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) titleEn else titleSw
    fun desc(lang: KidsLanguage): String = if (lang == KidsLanguage.EN) descEn else descSw
}

data class KidsAchievementStatus(
    val badge: KidsAchievementId,
    val unlocked: Boolean,
    val progressLabel: String
)
