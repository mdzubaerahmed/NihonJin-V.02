package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.RubySegment
import com.example.domain.HtmlLessonParser
import com.example.domain.InlineRun
import com.example.domain.LessonBlock
import com.example.ui.theme.DarkDoneGradStops
import com.example.ui.theme.DarkGradStops
import com.example.ui.theme.LightDoneGradStops
import com.example.ui.theme.LightGradStops
import com.example.ui.theme.LocalNihonJinColors
import com.example.ui.theme.SakuraLight
import com.example.ui.theme.SakuraPetal
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

fun Modifier.animatedGradientBackground(
    colors: List<Color>,
    durationHalfCycleMs: Int = 3000
): Modifier = composed {
    val inf = rememberInfiniteTransition(label = "nj_grad")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationHalfCycleMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nj_grad_pos"
    )
    drawBehind {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val startX = -2f * w * t
        val endX = startX + 3f * w
        drawRect(
            brush = Brush.linearGradient(
                colors = colors,
                start = Offset(startX, 0f),
                end = Offset(endX, h * 0.6f)
            )
        )
    }
}

@Composable
fun animatedLangGradientStops(isDark: Boolean): List<Color> =
    if (isDark) DarkGradStops else LightGradStops

@Composable
fun animatedDoneGradientStops(isDark: Boolean): List<Color> =
    if (isDark) DarkDoneGradStops else LightDoneGradStops

@Composable
fun NihonJinLogo(
    modifier: Modifier = Modifier,
    animateFloatBob: Boolean = true,
    outlineWidthDp: Dp = 1.5.dp
) {
    val ext = LocalNihonJinColors.current
    val bobOffset = if (animateFloatBob) {
        val inf = rememberInfiniteTransition(label = "logo_bob")
        val dy by inf.animateFloat(
            initialValue = 0f,
            targetValue = -4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "logo_dy"
        )
        dy.dp
    } else 0.dp

    val painter = painterResource(id = R.drawable.ic_nihonjin_logo)
    Box(
        modifier = modifier.offset(y = bobOffset),
        contentAlignment = Alignment.Center
    ) {
        if (ext.isDark) {
            val d = outlineWidthDp
            val offsets = remember(d) {
                listOf(
                    -d to 0.dp,
                    d to 0.dp,
                    0.dp to -d,
                    0.dp to d,
                    -d * 0.7f to -d * 0.7f,
                    d * 0.7f to -d * 0.7f,
                    -d * 0.7f to d * 0.7f,
                    d * 0.7f to d * 0.7f
                )
            }
            offsets.forEach { (ox, oy) ->
                Image(
                    painter = painter,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(Color.White),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = ox, y = oy)
                )
            }
        }
        Image(
            painter = painter,
            contentDescription = "NihonJin",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private data class PetalSpec(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val swayAmp: Float,
    val rotSpeed: Float,
    val phase: Float
)

@Composable
fun NihonJinBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = LocalNihonJinColors.current
    val overlayBrush = if (ext.isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xEB000000),
                Color(0x8C28282C),
                Color(0xEB000000)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xF0FFFFFF),
                Color(0xB3E6E6EC),
                Color(0xF0FFFFFF)
            )
        )
    }

    val petals = remember {
        val rnd = Random(42)
        List(22) {
            PetalSpec(
                xFrac = rnd.nextFloat(),
                yOffset = rnd.nextFloat(),
                speed = 0.65f + rnd.nextFloat() * 0.6f,
                size = 11f + rnd.nextFloat() * 9f,
                swayAmp = 18f + rnd.nextFloat() * 28f,
                rotSpeed = (if (rnd.nextBoolean()) 1f else -1f) * (120f + rnd.nextFloat() * 180f),
                phase = rnd.nextFloat() * 6.28f
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "sakura_petals")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petal_progress"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_sakura),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(overlayBrush)
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            petals.forEach { p ->
                val t = (progress * p.speed + p.yOffset) % 1f
                val y = -40f + t * (h + 80f)
                val x = (p.xFrac * w) + sin(t * 2.0 * PI + p.phase).toFloat() * p.swayAmp
                val angle = progress * p.rotSpeed + p.phase * 57f
                rotate(degrees = angle, pivot = Offset(x, y)) {
                    val path = Path().apply {
                        moveTo(x, y - p.size * 0.6f)
                        quadraticTo(x + p.size * 0.7f, y - p.size * 0.2f, x, y + p.size * 0.6f)
                        quadraticTo(x - p.size * 0.7f, y - p.size * 0.2f, x, y - p.size * 0.6f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, SakuraLight, SakuraPetal),
                            center = Offset(x - p.size * 0.15f, y - p.size * 0.15f),
                            radius = p.size
                        ),
                        alpha = 0.72f
                    )
                }
            }
        }
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalNihonJinColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ext.glassSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun TactileTile3D(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    selected: Boolean = false,
    completed: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalNihonJinColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 4.dp else 0.dp, label = "tile_press")

    val tileModifier = Modifier
        .fillMaxWidth()
        .offset(y = pressOffset)
        .clip(RoundedCornerShape(cornerRadius))
        .let { base ->
            if (completed) {
                base.animatedGradientBackground(animatedDoneGradientStops(ext.isDark))
            } else {
                base.background(
                    Brush.linearGradient(
                        colors = listOf(ext.tileTop, ext.tileMid, ext.tileBottom)
                    )
                )
            }
        }
        .border(
            width = if (selected && !completed) 2.dp else 1.dp,
            color = when {
                completed -> Color.Transparent
                selected -> MaterialTheme.colorScheme.primary
                else -> ext.tileBorder
            },
            shape = RoundedCornerShape(cornerRadius)
        )
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick
        )
        .padding(horizontal = 12.dp, vertical = 16.dp)

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(bottom = 5.dp)
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .background(ext.tileShadow)
        )
        Box(modifier = tileModifier) {
            CompositionLocalProvider(
                LocalContentColor provides if (completed) {
                    if (ext.isDark) Color.White else Color.Black
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    content = content
                )
            }
        }
    }
}

@Composable
fun TactileButton3D(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    useAnimatedGradient: Boolean = false,
    testTag: String? = null
) {
    val ext = LocalNihonJinColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed && enabled) 3.dp else 0.dp, label = "btn_press")

    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    val btnContentColor = if (useAnimatedGradient) {
        if (ext.isDark) Color.White else Color.Black
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = taggedModifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(bottom = 4.dp)
            .alpha(if (enabled) 1f else 0.45f)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ext.tileShadow)
        )
        Box(
            modifier = Modifier
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(16.dp))
                .let { base ->
                    if (useAnimatedGradient) {
                        base.animatedGradientBackground(animatedLangGradientStops(ext.isDark))
                    } else {
                        base.background(Brush.linearGradient(listOf(ext.tileTop, ext.tileMid, ext.tileBottom)))
                    }
                }
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = when {
                        useAnimatedGradient -> Color.White.copy(alpha = if (ext.isDark) 0.35f else 0.65f)
                        selected -> MaterialTheme.colorScheme.primary
                        else -> ext.tileBorder
                    },
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = btnContentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

enum class OptionFeedbackState {
    DEFAULT, SELECTED, CORRECT, WRONG
}

@Composable
fun TactileOptionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: OptionFeedbackState = OptionFeedbackState.DEFAULT,
    enabled: Boolean = true
) {
    val ext = LocalNihonJinColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed && enabled) 3.dp else 0.dp, label = "opt_press")

    val bgBrush = when (state) {
        OptionFeedbackState.CORRECT -> Brush.linearGradient(listOf(ext.correct, ext.correctContainer))
        OptionFeedbackState.WRONG -> Brush.linearGradient(listOf(ext.wrong, ext.wrongContainer))
        else -> Brush.linearGradient(listOf(ext.tileTop, ext.tileMid, ext.tileBottom))
    }
    val borderColor = when (state) {
        OptionFeedbackState.CORRECT -> ext.correct
        OptionFeedbackState.WRONG -> ext.wrong
        OptionFeedbackState.SELECTED -> MaterialTheme.colorScheme.primary
        OptionFeedbackState.DEFAULT -> ext.tileBorder
    }
    val textColor = when (state) {
        OptionFeedbackState.CORRECT, OptionFeedbackState.WRONG -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ext.tileShadow)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(16.dp))
                .background(bgBrush)
                .border(
                    width = if (state == OptionFeedbackState.SELECTED) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = textColor
            )
        }
    }
}

@Composable
fun FloatingEmoji(
    emoji: String,
    delayMs: Int = 0,
    fontSizeSp: Float = 32f
) {
    val inf = rememberInfiniteTransition(label = "float_emoji")
    val dy by inf.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, delayMillis = delayMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_dy"
    )
    Text(
        text = emoji,
        fontSize = fontSizeSp.sp,
        modifier = Modifier.offset(y = dy.dp)
    )
}

@Composable
fun NihonJinTopBar(
    language: AppLanguage,
    isDarkTheme: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalNihonJinColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ext.glassSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NihonJinLogo(
                    modifier = Modifier.size(44.dp),
                    animateFloatBob = true,
                    outlineWidthDp = 1.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "NihonJin",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "JLPT N1–N5",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val langTextColor = if (ext.isDark) Color.White else Color.Black
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .animatedGradientBackground(animatedLangGradientStops(ext.isDark))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = if (ext.isDark) 0.25f else 0.5f),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable(onClick = onToggleLanguage)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("top_lang_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Language",
                            modifier = Modifier.size(16.dp),
                            tint = langTextColor
                        )
                        Text(
                            text = if (language == AppLanguage.EN) "EN" else "বাংলা",
                            style = MaterialTheme.typography.labelLarge,
                            color = langTextColor
                        )
                    }
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(ext.tileTop, ext.tileMid, ext.tileBottom)))
                        .border(1.dp, ext.tileBorder, RoundedCornerShape(14.dp))
                        .testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    onBack: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalNihonJinColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(ext.tileTop, ext.tileMid, ext.tileBottom)))
                .border(1.dp, ext.tileBorder, RoundedCornerShape(14.dp))
                .testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        IconButton(
            onClick = onHome,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(ext.tileTop, ext.tileMid, ext.tileBottom)))
                .border(1.dp, ext.tileBorder, RoundedCornerShape(14.dp))
                .testTag("home_button")
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Home",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ProgressMeter(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val ext = LocalNihonJinColors.current
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.outline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(10.dp)
                .clip(RoundedCornerShape(9.dp))
                .animatedGradientBackground(
                    colors = listOf(
                        MaterialTheme.colorScheme.onSurface,
                        ext.mutedText,
                        MaterialTheme.colorScheme.onSurface
                    )
                )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FuriganaText(
    segments: List<RubySegment>,
    modifier: Modifier = Modifier,
    mainFontSizeSp: Float = 26f
) {
    val ext = LocalNihonJinColors.current
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.Bottom
    ) {
        segments.forEach { seg ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 1.dp)
            ) {
                if (!seg.ruby.isNullOrEmpty()) {
                    Text(
                        text = seg.ruby,
                        fontSize = (mainFontSizeSp * 0.44f).sp,
                        color = ext.mutedText,
                        lineHeight = (mainFontSizeSp * 0.52f).sp
                    )
                }
                Text(
                    text = seg.text,
                    fontSize = mainFontSizeSp.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun LessonHtmlContent(
    html: String,
    modifier: Modifier = Modifier
) {
    val blocks = remember(html) { HtmlLessonParser.parse(html) }
    val codeBg = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.onSurface
    val ext = LocalNihonJinColors.current

    fun buildInlineAnnotated(runs: List<InlineRun>) = buildAnnotatedString {
        runs.forEach { run ->
            when (run) {
                is InlineRun.Plain -> append(run.text)
                is InlineRun.Bold -> withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primaryColor)) {
                    append(run.text)
                }
                is InlineRun.Code -> withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        background = codeBg,
                        color = ext.sakuraAccent
                    )
                ) {
                    append(" ${run.text} ")
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is LessonBlock.Heading2 -> {
                    Text(
                        text = buildInlineAnnotated(block.runs),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                is LessonBlock.Heading3 -> {
                    Text(
                        text = buildInlineAnnotated(block.runs),
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.sakuraAccent,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                is LessonBlock.Paragraph -> {
                    Text(
                        text = buildInlineAnnotated(block.runs),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                is LessonBlock.BulletList -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        block.items.forEach { itemRuns ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = ext.sakuraAccent,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = buildInlineAnnotated(itemRuns),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                is LessonBlock.NumberedList -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        block.items.forEachIndexed { idx, itemRuns ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ext.sakuraAccent,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = buildInlineAnnotated(itemRuns),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                is LessonBlock.BlockQuote -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = buildInlineAnnotated(block.runs),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is LessonBlock.CodeBlock -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = block.text,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is LessonBlock.TableBlock -> {
                    val colCount = maxOf(
                        block.headers.size,
                        block.rows.maxOfOrNull { it.size } ?: 0
                    ).coerceAtLeast(1)
                    val colWidth = if (colCount <= 2) 155.dp else 125.dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        Column {
                            if (block.headers.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    for (c in 0 until colCount) {
                                        Text(
                                            text = block.headers.getOrElse(c) { "" },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .widthIn(min = colWidth, max = 220.dp)
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            }
                            block.rows.forEachIndexed { rIdx, row ->
                                Row {
                                    for (c in 0 until colCount) {
                                        Text(
                                            text = row.getOrElse(c) { "" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .widthIn(min = colWidth, max = 220.dp)
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                if (rIdx < block.rows.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
                LessonBlock.Divider -> {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
