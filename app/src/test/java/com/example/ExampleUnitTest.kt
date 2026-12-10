package com.example

import com.example.data.BibleBook
import com.example.data.BibleReferenceParser
import com.example.data.BibleTranslation
import com.example.data.BibleVerse
import com.example.data.KidsAchievementId
import com.example.data.KidsCategory
import com.example.data.KidsLanguage
import com.example.data.KidsQuizQuestion
import com.example.data.KidsStory
import com.example.data.KidsStoryScene
import com.example.data.NoteCategory
import com.example.data.NoteEntity
import com.example.data.SceneIllustrationSpec
import com.example.ui.kids.resolveCoverDrawable
import com.example.ui.kids.resolveStorySceneDrawables
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private val sampleBooks = listOf(
        BibleBook(1, "OT", "Genesis", "Mwanzo", "GEN", 50),
        BibleBook(19, "OT", "Psalms", "Zaburi", "PSA", 150),
        BibleBook(43, "NT", "John", "Yohana", "JHN", 21),
        BibleBook(66, "NT", "Revelation", "Ufunuo wa Yohana", "REV", 22)
    )

    @Test
    fun referenceParser_parsesEnglishAndSwahiliReferences() {
        val johnRef = BibleReferenceParser.parse("John 3:16", sampleBooks)
        assertNotNull(johnRef)
        assertEquals(43, johnRef!!.book.id)
        assertEquals(3, johnRef.chapter)
        assertEquals(16, johnRef.verse)

        val yohanaRef = BibleReferenceParser.parse("Yohana 3:16", sampleBooks)
        assertNotNull(yohanaRef)
        assertEquals(43, yohanaRef!!.book.id)
        assertEquals(3, yohanaRef.chapter)
        assertEquals(16, yohanaRef.verse)

        val zaburiRef = BibleReferenceParser.parse("Zaburi 23", sampleBooks)
        assertNotNull(zaburiRef)
        assertEquals(19, zaburiRef!!.book.id)
        assertEquals(23, zaburiRef.chapter)
    }

    @Test
    fun noteCategoriesAndTags_workAsExpected() {
        val note = NoteEntity(
            id = 1L,
            title = "Prayer — John 3:16",
            content = "Thanking God for eternal life",
            category = NoteCategory.PRAYER.name,
            bookId = 43,
            bookNameEn = "John",
            bookNameSw = "Yohana",
            chapter = 3,
            verse = 16,
            translationCode = BibleTranslation.BSB.code,
            tagsCsv = "grace, salvation, sunday"
        )
        assertEquals(NoteCategory.PRAYER, note.noteCategory())
        assertEquals(listOf("grace", "salvation", "sunday"), note.tagsList())
        assertEquals("John 3:16", note.verseRefLabel())
    }

    @Test
    fun kiswahiliUlbAndBsbTranslations_workCleanly() {
        assertEquals(BibleTranslation.SWULB, BibleTranslation.KJV.toggled())
        assertEquals(BibleTranslation.KJV, BibleTranslation.SWULB.toggled())
        assertEquals("Kiswahili", BibleTranslation.SWULB.shortLabel)
        val sampleVerse = BibleVerse(
            id = 1L,
            bookId = 43,
            chapter = 3,
            verse = 16,
            textKjv = "For God so loved the world...",
            textSw = "Kwa maana jinsi hii Mungu aliupenda ulimwengu...",
            textBsb = "For God so loved the world that He gave His one and only Son..."
        )
        assertEquals(sampleVerse.textKjv, sampleVerse.textFor(BibleTranslation.KJV))
        assertEquals(sampleVerse.textSw, sampleVerse.textFor(BibleTranslation.SWULB))
        assertEquals(sampleVerse.textBsb, sampleVerse.textFor(BibleTranslation.BSB))
        assertEquals("John", sampleBooks[2].displayName(BibleTranslation.KJV))
        assertEquals("Yohana", sampleBooks[2].displayName(BibleTranslation.SWULB))
        assertEquals("John", sampleBooks[2].displayName(BibleTranslation.BSB))
    }

    @Test
    fun kidsModeModels_supportBilingualCategoriesAndAchievements() {
        assertEquals(4, KidsCategory.entries.size)
        assertEquals(KidsLanguage.SW, KidsLanguage.EN.toggled())
        assertEquals(KidsLanguage.EN, KidsLanguage.SW.toggled())
        assertEquals("Imani na Utii", KidsCategory.FAITH_OBEDIENCE.title(KidsLanguage.SW))
        assertEquals(5, KidsAchievementId.entries.size)

        val spec = SceneIllustrationSpec("dawn_sky", "ark", "praying", "dove", "rainbow")
        val scene = KidsStoryScene(
            sceneNumber = 1,
            headingEn = "Building the Ark",
            headingSw = "Kujenga Safina",
            reference = "Genesis 6:14",
            textEn = "Noah trusted God and obeyed carefully.",
            textSw = "Nuhu alimwamini Mungu na kutii kwa makini.",
            illustration = spec
        )
        val quiz = KidsQuizQuestion(
            questionEn = "Why did Noah build the ark?",
            questionSw = "Kwa nini Nuhu alijenga safina?",
            optionsEn = listOf("He obeyed God", "He wanted a boat", "To fish", "To trade"),
            optionsSw = listOf("Alimtii Mungu", "Alitaka mashua", "Kuvua samaki", "Biashara"),
            correctIndex = 0,
            explanationEn = "Noah obeyed every instruction God gave him.",
            explanationSw = "Nuhu alitii kila maagizo aliyopewa na Mungu."
        )
        val story = KidsStory(
            id = 1,
            category = KidsCategory.FAITH_OBEDIENCE,
            titleEn = "Noah's Ark",
            titleSw = "Safina ya Nuhu",
            reference = "Genesis 6-9",
            character = "noah",
            ageMin = 3,
            ageMax = 12,
            moralEn = "Obey God even when it is hard.",
            moralSw = "Mtii Mungu hata inapokuwa vigumu.",
            coverIllustration = spec,
            scenes = List(6) { scene.copy(sceneNumber = it + 1) },
            quiz = List(5) { quiz }
        )

        assertTrue(story.scenes.size >= 5)
        assertEquals(5, story.quiz.size)
        assertEquals("Safina ya Nuhu", story.title(KidsLanguage.SW))
        assertEquals("Kujenga Safina", story.scenes.first().heading(KidsLanguage.SW))
        assertEquals("Alimtii Mungu", story.quiz.first().options(KidsLanguage.SW).first())

        val resolvedScenes = resolveStorySceneDrawables(story)
        assertEquals(6, resolvedScenes.size)
        assertEquals(6, resolvedScenes.distinct().size)
        assertTrue(resolveCoverDrawable(story) != 0)

        val mosesScene1 = scene.copy(
            sceneNumber = 1,
            illustration = SceneIllustrationSpec("house_interior", "baby_cradle", "caring_mother", "miriam", "none")
        )
        val mosesScene2 = scene.copy(
            sceneNumber = 2,
            illustration = SceneIllustrationSpec("house_interior", "wicker_basket", "weaving", "none", "none")
        )
        val mosesReedsScene = scene.copy(
            sceneNumber = 3,
            headingEn = "Floating Among the Reeds",
            illustration = SceneIllustrationSpec("river_bank", "wicker_basket", "watching_reeds", "miriam", "calm_ripples")
        )
        val mosesFoundScene = scene.copy(
            sceneNumber = 4,
            headingEn = "Pharaoh's Daughter Finds Him",
            illustration = SceneIllustrationSpec("river_bank", "wicker_basket", "rescuing", "princess", "sunburst_rays")
        )
        val mosesPalaceScene = scene.copy(
            sceneNumber = 5,
            illustration = SceneIllustrationSpec("egyptian_palace", "baby_cradle", "rejoicing", "mother_and_princess", "holy_glow")
        )
        val babyMosesStory = story.copy(
            id = 4,
            character = "moses_baby",
            coverIllustration = mosesReedsScene.illustration,
            scenes = listOf(mosesScene1, mosesScene2, mosesReedsScene, mosesFoundScene, mosesPalaceScene)
        )
        val mosesDrawables = resolveStorySceneDrawables(babyMosesStory)
        assertEquals(5, mosesDrawables.distinct().size)
        assertEquals(R.drawable.img_story_moses_reeds, mosesDrawables[2])
        assertEquals(R.drawable.img_story_moses_found, mosesDrawables[3])
    }
}
