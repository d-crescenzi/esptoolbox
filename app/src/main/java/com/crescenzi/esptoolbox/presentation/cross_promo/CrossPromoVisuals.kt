package com.crescenzi.esptoolbox.presentation.cross_promo

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.crescenzi.esptoolbox.theme.SPACE_M
import kotlinx.coroutines.joinAll
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.crescenzi.esptoolbox.R
import com.crescenzi.esptoolbox.theme.CrossPromoColors
import com.crescenzi.esptoolbox.theme.RammettoOne
import com.crescenzi.esptoolbox.theme.SPACE_S
import com.crescenzi.esptoolbox.theme.SPACE_XL
import com.crescenzi.esptoolbox.theme.SPACE_XS
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.hypot
import kotlin.math.cos
import androidx.compose.foundation.layout.Column
import kotlin.random.Random

private val EaseOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val EaseScan = CubicBezierEasing(0.45f, 0f, 0.2f, 1f)
private const val LOOP_MILLIS = 12000
private const val FACE_LEFT = 0.34f
private const val FACE_RIGHT = 0.63f
private const val FACE_TOP = 0.255f
private const val FACE_BOTTOM = 0.475f

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
}

@Composable
fun rememberLoopClock(enabled: Boolean): State<Float> {
    if (!enabled) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition(label = "promo_loop").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(LOOP_MILLIS, easing = LinearEasing)),
        label = "promo_loop_t"
    )
}

private fun wave(t: Float, cycles: Int, phase: Float): Float =
    sin(2f * PI.toFloat() * (t * cycles + phase))

private class Star(val x: Float, val y: Float, val radius: Float, val phase: Float, val cycles: Int)

@Composable
fun PromoStarField(clock: State<Float>, modifier: Modifier = Modifier) {
    val stars = remember {
        val random = Random(7)
        List(90) {
            val gx = (random.nextFloat() + random.nextFloat() + random.nextFloat()) / 3f
            val gy = (random.nextFloat() + random.nextFloat()) / 2f
            Star(
                x = if (it % 3 == 0) random.nextFloat() else gx,
                y = if (it % 3 == 0) random.nextFloat() else gy * 0.8f,
                radius = 0.5f + random.nextFloat() * 1.1f,
                phase = random.nextFloat(),
                cycles = 2 + random.nextInt(4)
            )
        }
    }
    Canvas(modifier) {
        val t = clock.value
        stars.forEach { star ->
            val twinkle = 0.5f + 0.5f * wave(t, star.cycles, star.phase)
            drawCircle(
                color = CrossPromoColors.Mint.copy(alpha = 0.08f + 0.42f * twinkle),
                radius = star.radius.dp.toPx(),
                center = Offset(star.x * size.width, star.y * size.height)
            )
        }
    }
}

@Composable
fun StickerText(
    text: String,
    modifier: Modifier = Modifier,
    visibleChars: Int = Int.MAX_VALUE,
    fontSize: Int = 32,
) {
    val shown = typed(text, visibleChars)
    val density = LocalDensity.current
    val base = TextStyle(
        fontFamily = RammettoOne,
        fontWeight = FontWeight.Normal,
        fontSize = fontSize.sp,
        lineHeight = (fontSize * 1.1f).sp,
        letterSpacing = 0.02.em,
        textAlign = TextAlign.Center
    )
    val outline = base.copy(
        color = CrossPromoColors.Sticker,
        drawStyle = Stroke(
            width = with(density) { 8.dp.toPx() },
            join = StrokeJoin.Round,
            cap = StrokeCap.Round
        )
    )
    Box(modifier.padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
        Text(text = shown, style = outline)
        Text(text = shown, style = base.copy(color = CrossPromoColors.StickerInk))
    }
}

private enum class StickerKind { FACE, SPARKLE, LOCK, CHIP, CAMERA, SPARKLE_SMALL }

private class StickerSpec(
    val kind: StickerKind,
    val x: Float,
    val y: Float,
    val size: Dp,
    val rotation: Float,
    val phase: Float,
    val cycles: Int,
)

private val stickerSpecs = listOf(
    StickerSpec(StickerKind.FACE, 0.56f, -0.44f, 58.dp, 12f, 0.1f, 2),
    StickerSpec(StickerKind.SPARKLE, -0.6f, -0.4f, 44.dp, -8f, 0.35f, 3),
    StickerSpec(StickerKind.LOCK, -0.64f, 0.04f, 54.dp, -12f, 0.6f, 2),
    StickerSpec(StickerKind.CHIP, 0.68f, 0.14f, 52.dp, 9f, 0.85f, 3),
    StickerSpec(StickerKind.CAMERA, -0.47f, 0.5f, 46.dp, -6f, 0.2f, 2),
    StickerSpec(StickerKind.SPARKLE_SMALL, 0.72f, -0.22f, 26.dp, 14f, 0.5f, 4),
)

private val PHOTO_MAX_WIDTH = 250.dp
private const val PHOTO_ASPECT = 1.25f

@Composable
fun PromoHero(
    reduceMotion: Boolean,
    clock: State<Float>,
    onRevealed: () -> Unit,
    onIntroFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val enter = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val scan = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val flash = remember { Animatable(0f) }
    val reveal = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val burst = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val badge = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val wiggle = remember { Animatable(0f) }
    val stickerScales = remember { stickerSpecs.map { Animatable(if (reduceMotion) 1f else 0f) } }
    var scanning by remember { mutableStateOf(!reduceMotion) }
    var replay by remember { mutableIntStateOf(0) }
    var introDone by remember { mutableStateOf(reduceMotion) }

    LaunchedEffect(replay) {
        if (reduceMotion) {
            onRevealed()
            onIntroFinished()
            return@LaunchedEffect
        }
        if (replay == 0) {
            launch {
                kotlinx.coroutines.delay(140)
                haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
            }
            enter.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
        } else {
            launch { wiggle.animateTo(1f, tween(380, easing = EaseOutExpo)); wiggle.snapTo(0f) }
            (stickerScales.map { scale -> launch { scale.animateTo(0f, tween(180)) } } + listOf(
                launch { badge.animateTo(0f, tween(160)) },
                launch { reveal.animateTo(0f, tween(340, easing = EaseOutExpo)) },
                launch { scan.animateTo(0f, tween(340)) },
            )).joinAll()
            burst.snapTo(0f)
        }
        scanning = true
        val ticks = launch {
            while (true) {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                kotlinx.coroutines.delay(85)
            }
        }
        scan.animateTo(1f, tween(950, easing = EaseScan))
        ticks.cancel()
        scanning = false
        flash.snapTo(0.85f)
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        onRevealed()
        val flashJob = launch { flash.animateTo(0f, tween(520, easing = EaseOutExpo)) }
        val burstJob = launch { burst.animateTo(1f, tween(900, easing = EaseOutExpo)) }
        val revealJob = launch { reveal.animateTo(1f, tween(620, delayMillis = 60, easing = EaseOutExpo)) }
        val badgeJob = launch {
            kotlinx.coroutines.delay(280)
            launch {
                kotlinx.coroutines.delay(120)
                haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
            }
            badge.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessLow))
        }
        val stickerJobs = stickerScales.mapIndexed { index, scale ->
            launch {
                kotlinx.coroutines.delay(520L + index * 90L)
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow))
            }
        }
        (stickerJobs + flashJob + burstJob + revealJob + badgeJob).joinAll()
        if (replay == 0) {
            introDone = true
            onIntroFinished()
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val photoHeight = min(
            min(maxWidth * 0.6f, PHOTO_MAX_WIDTH) * PHOTO_ASPECT,
            maxHeight - SPACE_XL * 2
        ).coerceAtLeast(0.dp)
        val photoWidth = photoHeight / PHOTO_ASPECT
        val stickerScale = (photoWidth / PHOTO_MAX_WIDTH).coerceIn(0.6f, 1f)
        val centerX = maxWidth / 2
        val centerY = maxHeight / 2
        val density = LocalDensity.current

        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            PhotoSnapshot(
                width = photoWidth,
                height = photoHeight,
                enter = enter,
                scan = scan,
                flash = flash,
                reveal = reveal,
                burst = burst,
                badge = badge,
                clock = clock,
                wiggle = wiggle,
                scanning = scanning,
                onTap = {
                    if (!reduceMotion && !scanning && introDone) {
                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        replay++
                    }
                }
            )

            stickerSpecs.forEachIndexed { index, spec ->
                val scale = stickerScales[index]
                val size = spec.size * stickerScale
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .offset {
                            with(density) {
                                IntOffset(
                                    (centerX + photoWidth * spec.x - size / 2).roundToPx(),
                                    (centerY + photoHeight * spec.y - size / 2).roundToPx()
                                )
                            }
                        }
                        .graphicsLayer {
                            val bob = wave(clock.value, spec.cycles, spec.phase)
                            translationY = bob * 5.dp.toPx()
                            rotationZ = spec.rotation + bob * 3f
                            scaleX = scale.value
                            scaleY = scale.value
                        }
                ) {
                    Sticker(spec, size, clock)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PhotoSnapshot(
    width: Dp,
    height: Dp,
    enter: Animatable<Float, *>,
    scan: Animatable<Float, *>,
    flash: Animatable<Float, *>,
    reveal: Animatable<Float, *>,
    burst: Animatable<Float, *>,
    badge: Animatable<Float, *>,
    clock: State<Float>,
    wiggle: Animatable<Float, *>,
    scanning: Boolean,
    onTap: () -> Unit,
) {
    val outer = RoundedCornerShape(30.dp)
    val inner = RoundedCornerShape(25.dp)
    val saturation = 0.1f + 0.9f * scan.value
    val matrix = remember(saturation) { ColorMatrix().apply { setToSaturation(saturation) } }

    Box(
        Modifier
            .size(width, height)
            .graphicsLayer {
                val e = enter.value
                alpha = e.coerceIn(0f, 1f)
                scaleX = 1.12f - 0.12f * e
                scaleY = 1.12f - 0.12f * e
                rotationZ = -10f + 7f * e + sin(wiggle.value * PI.toFloat() * 3f) * 4f * (1f - wiggle.value)
            }
            .shadow(18.dp, outer, ambientColor = Color.Black, spotColor = Color.Black)
            .background(CrossPromoColors.Sticker, outer)
            .padding(5.dp)
            .clip(inner)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
    ) {
        Image(
            painter = painterResource(R.drawable.promo_hero),
            contentDescription = stringResource(R.string.promo_photo_cd),
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(matrix),
            modifier = Modifier.fillMaxSize()
        )

        Canvas(Modifier.fillMaxSize()) {
            val mint = CrossPromoColors.Mint
            val s = scan.value
            if (scanning) {
                val y = s * size.height
                val band = 70.dp.toPx()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, mint.copy(alpha = 0.38f)),
                        startY = y - band,
                        endY = y
                    ),
                    topLeft = Offset(0f, y - band),
                    size = androidx.compose.ui.geometry.Size(size.width, band)
                )
                drawLine(
                    color = mint,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 2.5.dp.toPx()
                )
            }

            val cornerAlpha = (s * 3f).coerceIn(0f, 1f)
            val left = FACE_LEFT * size.width
            val right = FACE_RIGHT * size.width
            val top = FACE_TOP * size.height
            val bottom = FACE_BOTTOM * size.height
            val arm = 16.dp.toPx()
            val stroke = 3.dp.toPx()
            val color = mint.copy(alpha = cornerAlpha)
            listOf(
                Triple(Offset(left, top), 1f, 1f),
                Triple(Offset(right, top), -1f, 1f),
                Triple(Offset(left, bottom), 1f, -1f),
                Triple(Offset(right, bottom), -1f, -1f),
            ).forEach { (corner, dx, dy) ->
                drawLine(color, corner, corner + Offset(arm * dx, 0f), stroke, StrokeCap.Round)
                drawLine(color, corner, corner + Offset(0f, arm * dy), stroke, StrokeCap.Round)
            }
        }

        RemocatReveal(reveal = reveal, burst = burst)

        RemocatBadge(
            badge = badge,
            clock = clock,
            photoWidth = width,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = SPACE_S)
        )

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = flash.value }
                .background(Color.White)
        )
    }
}

@Composable
private fun Sticker(spec: StickerSpec, size: Dp, clock: State<Float>) {
    when (spec.kind) {
        StickerKind.FACE -> IconSticker(Icons.Rounded.Face, CrossPromoColors.Mint, size)
        StickerKind.SPARKLE, StickerKind.SPARKLE_SMALL -> SparkleSticker(spec, size, clock)
        StickerKind.LOCK -> IconSticker(Icons.Rounded.LockOpen, CrossPromoColors.Coral, size)
        StickerKind.CHIP -> IconSticker(Icons.Rounded.Memory, CrossPromoColors.Sun, size)
        StickerKind.CAMERA -> IconSticker(Icons.Rounded.PhotoCamera, CrossPromoColors.Sky, size)
    }
}

@Composable
private fun IconSticker(icon: ImageVector, tint: Color, size: Dp) {
    val shape = RoundedCornerShape(size * 0.34f)
    Box(
        Modifier
            .size(size)
            .shadow(8.dp, shape)
            .background(CrossPromoColors.Sticker, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

@Composable
private fun SparkleSticker(spec: StickerSpec, stickerSize: Dp, clock: State<Float>) {
    Canvas(
        Modifier
            .size(stickerSize)
            .graphicsLayer {
                val pulse = 0.88f + 0.12f * wave(clock.value, spec.cycles * 2, spec.phase)
                scaleX = pulse
                scaleY = pulse
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy, size.width, cy)
            quadraticTo(cx, cy, cx, size.height)
            quadraticTo(cx, cy, 0f, cy)
            quadraticTo(cx, cy, cx, 0f)
            close()
        }
        drawPath(path, CrossPromoColors.Sticker)
    }
}

@Composable
internal fun rememberBounce(interactionSource: MutableInteractionSource, pressedScale: Float): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "promo_bounce"
    )
    return scale
}

private const val PANEL_FRACTION = 0.27f

private val burstColors = listOf(CrossPromoColors.Coral, CrossPromoColors.Sun, CrossPromoColors.Sky)

private class Confetti(val angle: Float, val speed: Float, val radius: Float, val color: Color)

@Composable
private fun RemocatReveal(
    reveal: Animatable<Float, *>,
    burst: Animatable<Float, *>,
) {
    val confetti = remember {
        val random = Random(11)
        List(16) { index ->
            Confetti(
                angle = (index / 16f) * 2f * PI.toFloat() + random.nextFloat() * 0.3f,
                speed = 0.55f + random.nextFloat() * 0.5f,
                radius = 3f + random.nextFloat() * 3f,
                color = (burstColors + CrossPromoColors.Sticker)[index % 4]
            )
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        val face = Offset(
            (FACE_LEFT + FACE_RIGHT) / 2f * size.width,
            (FACE_TOP + FACE_BOTTOM) / 2f * size.height
        )
        val reach = hypot(
            maxOf(face.x, size.width - face.x),
            maxOf(face.y, size.height - face.y)
        )
        val r = reveal.value
        if (r > 0f) {
            val panel = size.height * PANEL_FRACTION
            val top = size.height - panel * r
            val bulge = panel * 0.22f * r
            val wave = Path().apply {
                moveTo(0f, top + bulge)
                cubicTo(
                    size.width * 0.3f, top - bulge * 0.4f,
                    size.width * 0.7f, top - bulge * 0.4f,
                    size.width, top + bulge
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                path = wave,
                brush = Brush.verticalGradient(
                    colors = listOf(CrossPromoColors.MintGlow, CrossPromoColors.Mint),
                    startY = top - bulge,
                    endY = size.height
                )
            )
        }

        val b = burst.value
        if (b > 0f && b < 1f) {
            burstColors.forEachIndexed { index, color ->
                val progress = (b * (1.25f - index * 0.12f)).coerceAtMost(1.4f)
                drawCircle(
                    color = color.copy(alpha = (1f - b).coerceIn(0f, 1f)),
                    radius = reach * progress,
                    center = face,
                    style = Stroke(width = (10f - index * 2f).dp.toPx() * (1f - b) + 1.dp.toPx())
                )
            }
            confetti.forEach { piece ->
                val distance = reach * b * piece.speed
                drawCircle(
                    color = piece.color.copy(alpha = (1f - b * b).coerceIn(0f, 1f)),
                    radius = piece.radius.dp.toPx() * (1f - b * 0.6f),
                    center = face + Offset(cos(piece.angle) * distance, sin(piece.angle) * distance)
                )
            }
        }
    }
}

@Composable
private fun RemocatBadge(
    badge: Animatable<Float, *>,
    clock: State<Float>,
    photoWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val iconSize = photoWidth * 0.3f
    val outer = RoundedCornerShape(iconSize * 0.28f)
    val inner = RoundedCornerShape(iconSize * 0.24f)

    Column(
        modifier.graphicsLayer {
            val v = badge.value
            alpha = v.coerceIn(0f, 1f)
            scaleX = v
            scaleY = v
            rotationZ = -16f * (1f - v)
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            Modifier
                .size(iconSize)
                .drawBehind {
                    if (badge.value >= 0.99f) {
                        val pulse = (clock.value * 8f) % 1f
                        drawRoundRect(
                            color = CrossPromoColors.Sticker.copy(alpha = 0.5f * (1f - pulse)),
                            topLeft = Offset(-pulse * 14.dp.toPx(), -pulse * 14.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(
                                size.width + pulse * 28.dp.toPx(),
                                size.height + pulse * 28.dp.toPx()
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                size.width * 0.28f + pulse * 14.dp.toPx()
                            ),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                .graphicsLayer { rotationZ = -6f + wave(clock.value, 3, 0.2f) * 3f }
                .shadow(12.dp, outer)
                .background(CrossPromoColors.Sticker, outer)
                .padding(5.dp)
                .clip(inner)
        ) {
            Image(
                painter = painterResource(R.drawable.promo_remocat_icon),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
        Text(
            text = stringResource(R.string.promo_remocat_name),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = RammettoOne,
                fontWeight = FontWeight.Normal
            ),
            color = CrossPromoColors.OnMint,
            maxLines = 1
        )
    }
}
