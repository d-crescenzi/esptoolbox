package com.crescenzi.esptoolbox.presentation.cross_promo

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Alignment
import androidx.compose.animation.core.LinearOutSlowInEasing
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.runtime.mutableIntStateOf
import android.icu.text.BreakIterator
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.dropUnlessResumed
import com.crescenzi.esptoolbox.R
import com.crescenzi.esptoolbox.core.AppConstants.INSTAGRAM_URL
import com.crescenzi.esptoolbox.core.AppConstants.PLAY_STORE_MARKET_URL
import com.crescenzi.esptoolbox.core.AppConstants.PLAY_STORE_WEB_URL
import com.crescenzi.esptoolbox.core.AppConstants.REMOCAT_PACKAGE
import com.crescenzi.esptoolbox.presentation.main_shell.LocalNavController
import com.crescenzi.esptoolbox.presentation.widget.rememberDebouncedClick
import com.crescenzi.esptoolbox.theme.CrossPromoColors
import com.crescenzi.esptoolbox.theme.RammettoOne
import com.crescenzi.esptoolbox.theme.SPACE_L
import com.crescenzi.esptoolbox.theme.SPACE_M
import com.crescenzi.esptoolbox.theme.SPACE_S
import com.crescenzi.esptoolbox.theme.SPACE_XL

private const val TITLE_CHAR_MILLIS = 55L
private const val INTRO_CHAR_MILLIS = 22L

@Composable
fun CrossPromoScreen(firstLaunch: Boolean) {

    val navController = LocalNavController.current
    val context = LocalContext.current
    val onClose = dropUnlessResumed { navController.popBackStack() }

    val reduceMotion = rememberReduceMotion()
    val clock = rememberLoopClock(enabled = !reduceMotion)
    var revealed by remember { mutableStateOf(reduceMotion) }
    val haptic = LocalHapticFeedback.current
    val greeting = stringResource(R.string.promo_greeting)
    val intro = stringResource(R.string.promo_intro)
    val greetingEnds = remember(greeting) { graphemeEnds(greeting) }
    val introEnds = remember(intro) { graphemeEnds(intro) }
    var greetingTyped by remember { mutableIntStateOf(if (reduceMotion) Int.MAX_VALUE else 0) }
    var introTyped by remember { mutableIntStateOf(if (reduceMotion) Int.MAX_VALUE else 0) }

    var heroDone by remember { mutableStateOf(reduceMotion) }
    var headlineDone by remember { mutableStateOf(reduceMotion) }
    val interactive = heroDone && headlineDone
    val unlocked = interactive || !firstLaunch

    LaunchedEffect(revealed) {
        if (revealed && !headlineDone) {
            delay(120)
            greetingEnds.forEach { end ->
                greetingTyped = end
                if (!greeting[end - 1].isWhitespace()) {
                    haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                }
                delay(TITLE_CHAR_MILLIS)
            }
            delay(180)
            introEnds.forEach { end ->
                introTyped = end
                delay(INTRO_CHAR_MILLIS)
            }
            headlineDone = true
        }
    }

    BackHandler(enabled = !unlocked) {}

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PromoStarField(clock, Modifier.fillMaxSize())

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))

            PromoHero(
                reduceMotion = reduceMotion,
                clock = clock,
                onRevealed = { revealed = true },
                onIntroFinished = { heroDone = true },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = SPACE_XL)
            )

            Column(
                Modifier
                    .weight(0.8f)
                    .fillMaxWidth()
                    .padding(horizontal = SPACE_XL),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                StickerText(
                    text = greeting,
                    visibleChars = greetingTyped,
                    modifier = Modifier.graphicsLayer { rotationZ = -2.5f }
                )

                Spacer(Modifier.height(SPACE_L))

                Text(
                    text = typed(intro, introTyped),
                    style = MaterialTheme.typography.bodyLarge.copy(lineBreak = LineBreak.Heading),
                    color = CrossPromoColors.Muted,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SPACE_XL)
                    .padding(bottom = SPACE_S),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PromoCta(
                    text = stringResource(R.string.promo_cta),
                    interactive = unlocked,
                    nudge = interactive && !reduceMotion,
                    onTap = { context.openPlayStore(REMOCAT_PACKAGE) }
                )

                Spacer(Modifier.height(SPACE_S))

                InstagramButton(
                    interactive = unlocked,
                    onTap = { context.openUrl(INSTAGRAM_URL) }
                )
            }
        }

        CloseButton(
            interactive = unlocked,
            onClose = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = SPACE_S, start = SPACE_M)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PromoCta(text: String, interactive: Boolean, nudge: Boolean, onTap: () -> Unit) {
    val attention = remember { Animatable(1f) }
    LaunchedEffect(nudge) {
        if (!nudge) return@LaunchedEffect
        delay(220)
        repeat(2) {
            attention.animateTo(1.06f, tween(130, easing = LinearOutSlowInEasing))
            attention.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessMedium))
            delay(90)
        }
    }
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberBounce(interactionSource, 0.96f)
    val debounced = rememberDebouncedClick {
        if (!interactive) return@rememberDebouncedClick
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onTap()
    }

    Button(
        onClick = debounced,
        shapes = ButtonDefaults.shapes(),
        colors = ButtonDefaults.buttonColors(
            containerColor = CrossPromoColors.Mint,
            contentColor = CrossPromoColors.OnMint
        ),
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .graphicsLayer {
                scaleX = scale * attention.value
                scaleY = scale * attention.value
            }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = RammettoOne,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(Modifier.size(SPACE_S))
        Icon(
            imageVector = Icons.Rounded.ArrowOutward,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InstagramButton(interactive: Boolean, onTap: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberBounce(interactionSource, 0.94f)
    val debounced = rememberDebouncedClick {
        if (!interactive) return@rememberDebouncedClick
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onTap()
    }

    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        TextButton(
            onClick = debounced,
            shapes = ButtonDefaults.shapes(),
            colors = ButtonDefaults.textButtonColors(contentColor = CrossPromoColors.Sticker),
            interactionSource = interactionSource,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_promo_instagram),
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(
                text = stringResource(R.string.promo_instagram),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 10.sp,
                    maxFontSize = MaterialTheme.typography.bodyLarge.fontSize
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CloseButton(interactive: Boolean, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberBounce(interactionSource, 0.82f)
    val debounced = rememberDebouncedClick {
        if (!interactive) return@rememberDebouncedClick
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClose()
    }
    val description = stringResource(R.string.btn_close)

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = { PlainTooltip { Text(description) } },
        state = rememberTooltipState(),
        modifier = modifier
    ) {
        FilledIconButton(
            onClick = debounced,
            shapes = IconButtonDefaults.shapes(),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = CrossPromoColors.Sticker,
                contentColor = CrossPromoColors.StickerInk
            ),
            interactionSource = interactionSource,
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = description,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private fun Context.openPlayStore(packageName: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "$PLAY_STORE_MARKET_URL$packageName".toUri()))
    } catch (_: ActivityNotFoundException) {
        openUrl("$PLAY_STORE_WEB_URL$packageName")
    }
}

private fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        return
    }
}

private fun graphemeEnds(text: String): List<Int> {
    val iterator = BreakIterator.getCharacterInstance()
    iterator.setText(text)
    val ends = mutableListOf<Int>()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        ends += end
        end = iterator.next()
    }
    return ends
}

internal fun typed(text: String, visible: Int): AnnotatedString = buildAnnotatedString {
    val cut = visible.coerceIn(0, text.length)
    append(text.substring(0, cut))
    withStyle(SpanStyle(color = Color.Transparent)) { append(text.substring(cut)) }
}
