package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class KidsAssetRepository(private val context: Context) {
    @Volatile
    private var cachedStories: List<KidsStory>? = null

    suspend fun getAllStories(): List<KidsStory> {
        cachedStories?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedStories?.let { return@withContext it }
            val jsonString = context.assets.open("kids_stories.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonString)
            val arr = root.getJSONArray("stories")
            val parsed = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    add(parseStory(arr.getJSONObject(i)))
                }
            }
            cachedStories = parsed
            parsed
        }
    }

    private fun parseStory(obj: JSONObject): KidsStory {
        val scenesArr = obj.getJSONArray("scenes")
        val scenes = buildList(scenesArr.length()) {
            for (i in 0 until scenesArr.length()) {
                val s = scenesArr.getJSONObject(i)
                add(
                    KidsStoryScene(
                        sceneNumber = s.getInt("sceneNumber"),
                        headingEn = s.getString("headingEn"),
                        headingSw = s.getString("headingSw"),
                        reference = s.getString("reference"),
                        textEn = s.getString("textEn"),
                        textSw = s.getString("textSw"),
                        illustration = parseIllustration(s.getJSONObject("illustration"))
                    )
                )
            }
        }

        val quizArr = obj.getJSONArray("quiz")
        val quiz = buildList(quizArr.length()) {
            for (i in 0 until quizArr.length()) {
                val q = quizArr.getJSONObject(i)
                add(
                    KidsQuizQuestion(
                        questionEn = q.getString("questionEn"),
                        questionSw = q.getString("questionSw"),
                        optionsEn = parseStringArray(q.getJSONArray("optionsEn")),
                        optionsSw = parseStringArray(q.getJSONArray("optionsSw")),
                        correctIndex = q.getInt("correctIndex"),
                        explanationEn = q.getString("explanationEn"),
                        explanationSw = q.getString("explanationSw")
                    )
                )
            }
        }

        return KidsStory(
            id = obj.getInt("id"),
            category = KidsCategory.fromKey(obj.getString("category")),
            titleEn = obj.getString("titleEn"),
            titleSw = obj.getString("titleSw"),
            reference = obj.getString("reference"),
            character = obj.getString("character"),
            ageMin = obj.optInt("ageMin", 3),
            ageMax = obj.optInt("ageMax", 12),
            moralEn = obj.getString("moralEn"),
            moralSw = obj.getString("moralSw"),
            coverIllustration = parseIllustration(obj.getJSONObject("cover")),
            scenes = scenes,
            quiz = quiz
        )
    }

    private fun parseIllustration(obj: JSONObject): SceneIllustrationSpec =
        SceneIllustrationSpec(
            backdrop = obj.getString("backdrop"),
            prop = obj.getString("prop"),
            pose = obj.getString("pose"),
            companion = obj.optString("companion", "none"),
            effect = obj.optString("effect", "none")
        )

    private fun parseStringArray(arr: JSONArray): List<String> =
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                add(arr.getString(i))
            }
        }
}
