package com.example.ui.kids

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.KidsStory
import com.example.data.SceneIllustrationSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ALL_STORYBOOK_DRAWABLES = listOf(
    R.drawable.img_story_moses_reeds,
    R.drawable.img_story_moses_found,
    R.drawable.img_story_noah_ark,
    R.drawable.img_story_david_goliath,
    R.drawable.img_story_daniel_lions,
    R.drawable.img_story_jesus_children,
    R.drawable.img_story_loaves_fish,
    R.drawable.img_story_nativity_manger,
    R.drawable.img_story_good_samaritan,
    R.drawable.img_story_jonah_ship,
    R.drawable.img_story_red_sea,
    R.drawable.img_story_jesus_storm,
    R.drawable.img_story_ruth_wheat,
    R.drawable.img_story_zacchaeus_tree,
    R.drawable.img_story_resurrection_tomb,
    R.drawable.img_real_shepherd_hills,
    R.drawable.img_real_garden_sunrise,
    R.drawable.img_real_palace_courtyard,
    R.drawable.img_real_desert_oasis,
    R.drawable.img_real_galilee_boat,
    R.drawable.img_real_ark_ocean,
    R.drawable.img_real_bethlehem_night,
    R.drawable.img_bg_still_waters,
    R.drawable.img_bg_olive_dawn,
    R.drawable.img_bg_wheat_harvest,
    R.drawable.img_bg_scroll_candle,
    R.drawable.img_bg_desert_stars,
    R.drawable.img_bg_stained_glass
)

/**
 * Resolves a unique, contextually accurate semi-realistic storybook illustration for every scene
 * page in [story], guaranteeing that pages within the same story change to distinct images.
 */
fun resolveStorySceneDrawables(story: KidsStory): List<Int> {
    val used = mutableSetOf<Int>()
    return story.scenes.mapIndexed { index, scene ->
        val candidates = rankedEventCandidates(
            storyId = story.id,
            sceneOffset = index + 1,
            character = story.character,
            spec = scene.illustration
        )
        val picked = candidates.firstOrNull { it !in used } ?: candidates.first()
        used.add(picked)
        picked
    }
}

/**
 * Resolves the signature event-matched cover artwork for a story card or Story of the Day.
 */
@DrawableRes
fun resolveCoverDrawable(story: KidsStory): Int {
    val candidates = rankedEventCandidates(
        storyId = story.id,
        sceneOffset = 0,
        character = story.character,
        spec = story.coverIllustration
    )
    return candidates.first()
}

private fun rankedEventCandidates(
    storyId: Int,
    sceneOffset: Int,
    character: String,
    spec: SceneIllustrationSpec
): List<Int> {
    val backdrop = spec.backdrop.lowercase()
    val prop = spec.prop.lowercase()
    val pose = spec.pose.lowercase()
    val companion = spec.companion.lowercase()
    val effect = spec.effect.lowercase()
    val hero = character.lowercase()

    val primary = when {
        // Baby Moses: exact match for home cradle -> weaving -> floating in reeds -> princess rescue -> palace
        hero == "moses_baby" && backdrop == "egyptian_palace" -> listOf(
            R.drawable.img_real_palace_courtyard,
            R.drawable.img_bg_stained_glass,
            R.drawable.img_story_moses_found,
            R.drawable.img_story_moses_reeds
        )

        hero == "moses_baby" && (companion.contains("princess") || pose == "rescuing") -> listOf(
            R.drawable.img_story_moses_found,
            R.drawable.img_real_palace_courtyard,
            R.drawable.img_story_moses_reeds,
            R.drawable.img_real_desert_oasis,
            R.drawable.img_bg_still_waters
        )

        hero == "moses_baby" && (backdrop == "river_bank" || pose.contains("reeds") || pose == "cradled") -> listOf(
            R.drawable.img_story_moses_reeds,
            R.drawable.img_real_desert_oasis,
            R.drawable.img_bg_still_waters,
            R.drawable.img_story_moses_found,
            R.drawable.img_real_garden_sunrise
        )

        hero == "moses_baby" && pose == "weaving" -> listOf(
            R.drawable.img_bg_wheat_harvest,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_bg_scroll_candle,
            R.drawable.img_bg_olive_dawn
        )

        hero == "moses_baby" -> listOf(
            R.drawable.img_bg_scroll_candle,
            R.drawable.img_story_nativity_manger,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_real_palace_courtyard
        )

        // Crossing the Red Sea / Adult Moses
        hero == "moses_adult" || backdrop == "parted_sea" -> listOf(
            R.drawable.img_story_red_sea,
            R.drawable.img_real_desert_oasis,
            R.drawable.img_bg_still_waters,
            R.drawable.img_bg_olive_dawn,
            R.drawable.img_real_galilee_boat
        )

        // Noah's Ark
        hero == "noah" || prop.contains("ark") -> listOf(
            R.drawable.img_story_noah_ark,
            R.drawable.img_real_ark_ocean,
            R.drawable.img_story_jonah_ship,
            R.drawable.img_bg_still_waters,
            R.drawable.img_real_shepherd_hills
        )

        // David & Goliath / Shepherd hills
        hero == "david" || prop.contains("sling") || prop.contains("harp") -> listOf(
            R.drawable.img_story_david_goliath,
            R.drawable.img_real_shepherd_hills,
            R.drawable.img_bg_olive_dawn,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_real_palace_courtyard
        )

        // Daniel in Lions' Den
        hero == "daniel" || backdrop == "lions_den" -> listOf(
            R.drawable.img_story_daniel_lions,
            R.drawable.img_real_palace_courtyard,
            R.drawable.img_bg_scroll_candle,
            R.drawable.img_bg_desert_stars,
            R.drawable.img_bg_stained_glass
        )

        // Jonah and the Great Fish
        hero == "jonah" || prop.contains("whale") -> listOf(
            R.drawable.img_story_jonah_ship,
            R.drawable.img_story_jesus_storm,
            R.drawable.img_real_galilee_boat,
            R.drawable.img_real_ark_ocean,
            R.drawable.img_bg_still_waters
        )

        // Ruth & Naomi in Wheat Fields
        hero == "ruth" || backdrop.contains("wheat") || prop.contains("wheat") || prop.contains("grain") -> listOf(
            R.drawable.img_story_ruth_wheat,
            R.drawable.img_bg_wheat_harvest,
            R.drawable.img_real_shepherd_hills,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_bg_olive_dawn
        )

        // Good Samaritan
        hero == "samaritan" || prop.contains("donkey") -> listOf(
            R.drawable.img_story_good_samaritan,
            R.drawable.img_real_desert_oasis,
            R.drawable.img_real_shepherd_hills,
            R.drawable.img_real_palace_courtyard,
            R.drawable.img_bg_olive_dawn
        )

        // Zacchaeus in Sycamore Tree
        hero == "zacchaeus" || pose == "climbing_tree" -> listOf(
            R.drawable.img_story_zacchaeus_tree,
            R.drawable.img_story_jesus_children,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_real_palace_courtyard,
            R.drawable.img_story_good_samaritan
        )

        // Birth of Jesus / Nativity
        hero == "baby_jesus_mary" || backdrop.contains("stable") || prop == "manger_cradle" -> listOf(
            R.drawable.img_story_nativity_manger,
            R.drawable.img_real_bethlehem_night,
            R.drawable.img_bg_desert_stars,
            R.drawable.img_real_shepherd_hills,
            R.drawable.img_bg_scroll_candle
        )

        // Feeding 5,000 / Loaves & Fish
        prop.contains("loaves") || prop.contains("twelve_baskets") || prop.contains("bread") -> listOf(
            R.drawable.img_story_loaves_fish,
            R.drawable.img_story_jesus_children,
            R.drawable.img_real_shepherd_hills,
            R.drawable.img_bg_wheat_harvest,
            R.drawable.img_bg_still_waters
        )

        // Jesus Calms Storm / Walks on Water / Sea of Galilee
        backdrop.contains("ocean") || backdrop.contains("sea") || backdrop.contains("water") ||
            backdrop.contains("shore") || backdrop.contains("harbor") -> listOf(
            R.drawable.img_story_jesus_storm,
            R.drawable.img_real_galilee_boat,
            R.drawable.img_story_jonah_ship,
            R.drawable.img_bg_still_waters,
            R.drawable.img_story_loaves_fish
        )

        // Resurrection / Garden Tomb / Dawn Garden / Lazarus
        backdrop.contains("tomb") || backdrop.contains("garden") -> listOf(
            R.drawable.img_story_resurrection_tomb,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_bg_olive_dawn,
            R.drawable.img_bg_stained_glass,
            R.drawable.img_story_jesus_children
        )

        // Jesus Teaching / Blessing Children / Shepherd / Prodigal / Forgiveness
        hero == "jesus" || hero == "shepherd_jesus" || pose.contains("blessing") || companion.contains("children") -> listOf(
            R.drawable.img_story_jesus_children,
            R.drawable.img_story_loaves_fish,
            R.drawable.img_real_shepherd_hills,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_story_resurrection_tomb
        )

        // Night / Starry / Prison / Dreams
        backdrop.contains("night") || backdrop.contains("starry") || backdrop == "prison_cell" || effect.contains("star") -> listOf(
            R.drawable.img_bg_desert_stars,
            R.drawable.img_real_bethlehem_night,
            R.drawable.img_story_daniel_lions,
            R.drawable.img_story_nativity_manger,
            R.drawable.img_bg_scroll_candle
        )

        // Palace / Temple / Interior / Scrolls
        backdrop.contains("palace") || backdrop.contains("temple") || backdrop.contains("banquet") ||
            backdrop.contains("chamber") || backdrop.contains("house") || backdrop.contains("room") -> listOf(
            R.drawable.img_real_palace_courtyard,
            R.drawable.img_bg_scroll_candle,
            R.drawable.img_bg_stained_glass,
            R.drawable.img_story_daniel_lions,
            R.drawable.img_real_garden_sunrise
        )

        // General Hills / Countryside / Road
        else -> listOf(
            R.drawable.img_real_shepherd_hills,
            R.drawable.img_story_jesus_children,
            R.drawable.img_real_garden_sunrise,
            R.drawable.img_story_good_samaritan,
            R.drawable.img_bg_olive_dawn
        )
    }

    val rotation = (storyId + sceneOffset).mod(ALL_STORYBOOK_DRAWABLES.size)
    val rotatedFallback = ALL_STORYBOOK_DRAWABLES.drop(rotation) + ALL_STORYBOOK_DRAWABLES.take(rotation)
    return (primary + rotatedFallback).distinct()
}

@Composable
fun KidsSceneIllustration(
    @DrawableRes drawableRes: Int,
    spec: SceneIllustrationSpec,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    sceneSeed: Int = 0,
    pulseScaleBoost: Boolean = false,
    contentDescription: String? = null
) {
    val tapZoom by animateFloatAsState(
        targetValue = if (pulseScaleBoost) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "scene_tap_zoom"
    )

    if (!animate) {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scene_living_motion")

    // Smooth Ken Burns zoom & gentle cinematic pan so every illustration feels alive
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.01f,
        targetValue = 1.11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_scale"
    )

    val panDirection = if (sceneSeed % 2 == 0) 1f else -1f
    val kenBurnsPanX by infiniteTransition.animateFloat(
        initialValue = -14f * panDirection,
        targetValue = 14f * panDirection,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_pan_x"
    )

    val kenBurnsPanY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_pan_y"
    )

    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "atmospheric_shimmer"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val combinedScale = kenBurnsScale * tapZoom
                    scaleX = combinedScale
                    scaleY = combinedScale
                    translationX = kenBurnsPanX
                    translationY = kenBurnsPanY
                }
        )

        // Subtle atmospheric sparkle / water shimmer / starlight overlay over the artwork
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val phaseRad = shimmerPhase * 2f * PI.toFloat()

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.12f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.18f)
                    )
                )
            )

            val effectLower = spec.effect.lowercase()
            val backdropLower = spec.backdrop.lowercase()
            val isNight = backdropLower.contains("night") || backdropLower.contains("starry") || effectLower.contains("star")
            val isWater = backdropLower.contains("ocean") || backdropLower.contains("water") ||
                backdropLower.contains("river") || backdropLower.contains("sea") ||
                effectLower.contains("ripple") || effectLower.contains("rain")

            when {
                isNight -> {
                    for (i in 0 until 10) {
                        val sx = w * (0.09f + ((i * 37 + sceneSeed * 13) % 82) / 100f)
                        val sy = h * (0.08f + ((i * 23 + sceneSeed * 7) % 34) / 100f)
                        val twinkle = 0.35f + 0.55f * (0.5f + 0.5f * sin(phaseRad + i * 1.1f))
                        drawCircle(
                            color = Color(0xFFFFFBEB).copy(alpha = twinkle * 0.65f),
                            radius = 2.2f + (i % 3) * 1.1f,
                            center = Offset(sx, sy)
                        )
                    }
                }

                isWater -> {
                    for (i in 0 until 9) {
                        val driftX = cos(phaseRad + i * 0.9f) * 10f
                        val sx = w * (0.12f + ((i * 29 + sceneSeed * 11) % 76) / 100f) + driftX
                        val sy = h * (0.62f + ((i * 19) % 28) / 100f)
                        val alpha = 0.25f + 0.45f * (0.5f + 0.5f * sin(phaseRad + i * 1.3f))
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = 3.2f,
                            center = Offset(sx, sy)
                        )
                    }
                }

                else -> {
                    val beamAlpha = 0.08f + 0.06f * sin(phaseRad)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF3C4).copy(alpha = beamAlpha), Color.Transparent),
                            center = Offset(w * 0.80f, h * 0.16f),
                            radius = w * 0.48f
                        ),
                        center = Offset(w * 0.80f, h * 0.16f),
                        radius = w * 0.48f
                    )
                    for (i in 0 until 8) {
                        val sx = w * (0.14f + ((i * 31 + sceneSeed * 17) % 74) / 100f) + sin(phaseRad + i) * 12f
                        val sy = h * (0.18f + ((i * 21 + sceneSeed * 9) % 58) / 100f) + cos(phaseRad + i * 0.8f) * 8f
                        val alpha = 0.20f + 0.40f * (0.5f + 0.5f * sin(phaseRad + i * 1.4f))
                        drawCircle(
                            color = Color(0xFFFFF7D6).copy(alpha = alpha),
                            radius = 2.6f + (i % 2) * 1.2f,
                            center = Offset(sx, sy)
                        )
                    }
                }
            }
        }
    }
}
