package com.f0uri.animeradar.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.transform.RoundedCornersTransformation
import androidx.compose.ui.platform.LocalContext

@Composable
fun NaghmaCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val colors = naghmaColors()
    Surface(
        modifier = modifier
            .background(colors.card)
            .clip(RoundedCornerShape(22.dp)),
        color = colors.card,
        shadowElevation = elevation,
        tonalElevation = 0.dp
    ) {
        content()
    }
}

@Composable
fun NaghmaRow(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = true,
    isFirst: Boolean = true,
    trailingContent: @Composable (() -> Unit)? = null
) {
    val colors = naghmaColors()
    val sepColor = colors.sep.copy(alpha = 0.5f)
    
    Column(modifier = modifier.fillMaxWidth()) {
        if (!isFirst) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .padding(start = 16.dp, end = 16.dp)
                    .background(sepColor)
            )
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .then(if (onClick != null) Modifier
                    .fillMaxWidth()
                    .tapClickable(onClick = onClick)
                    .background(colors.fill, RoundedCornerShape(16.dp))
                else Modifier),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).widthIn(min = 0.dp)) {
                Text(
                    text = title,
                    style = androidx.compose.material3.Typography().titleLarge,
                    color = colors.ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = androidx.compose.material3.Typography().bodySmall,
                        color = colors.mute,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
            
            trailingContent?.invoke()
            if (value != null) {
                Text(
                    text = value,
                    style = androidx.compose.material3.Typography().labelSmall,
                    color = colors.mute,
                    fontWeight = FontWeight.Normal
                )
            }
            
            if (showChevron && onClick != null) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(12.dp, 18.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    androidx.compose.material3.Icon(imageVector = androidx.compose.material.icons.Icons.Filled.ChevronLeft, contentDescription = null, 
                        modifier = Modifier.size(12.dp, 18.dp),
                        tint = colors.mute.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun NaghmaButton(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    expanded: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    val colors = naghmaColors()
    
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .then(if (expanded) Modifier else Modifier.wrapContentWidth()),
        shape = RoundedCornerShape(999.dp),
        color = if (enabled) colors.acc else colors.fill,
        shadowElevation = if (enabled) 8.dp else 0.dp,
        onClick = { if (enabled) onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .wrapContentWidth(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.invoke()
            if (icon != null) androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = androidx.compose.material3.Typography().labelLarge,
                color = if (enabled) Color.White else colors.mute,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun NaghmaImageCard(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = naghmaColors()
    
    Box(
        modifier = modifier
            .width(290.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(30.dp))
            .then(if (onClick != null) Modifier
                .fillMaxSize()
                .tapClickable(onClick = onClick)
                .background(colors.fill, RoundedCornerShape(30.dp))
            else Modifier),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .transformations(RoundedCornersTransformation(30.dp))
                .build(),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun NaghmaSwitch(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    val colors = naghmaColors()
    
    androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = if (enabled) onCheckedChange else null,
        modifier = modifier.size(51.dp, 31.dp),
        enabled = enabled,
        colors = androidx.compose.material3.SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = colors.on,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = colors.fill,
            disabledCheckedThumbColor = colors.mute.copy(alpha = 0.38f),
            disabledCheckedTrackColor = colors.fill.copy(alpha = 0.12f),
            disabledUncheckedThumbColor = colors.mute.copy(alpha = 0.38f),
            disabledUncheckedTrackColor = colors.fill.copy(alpha = 0.12f)
        ),
        thumbContent = { state ->
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(27.dp)
                    .graphicsLayer { translationX = if (checked) -20f else 2f }
                    .background(Color.White, RoundedCornerShape(50.dp))
                    .shadow(2.dp, RoundedCornerShape(50.dp))
            )
        }
    )
}

@Composable
fun NaghmaChip(
    modifier: Modifier = Modifier,
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
    Surface(
        modifier = modifier
            .padding(vertical = 12.dp)
            .tapClickable(onClick = onClick)
            .background(if (selected) colors.acc else colors.fill, RoundedCornerShape(999.dp)),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.acc else colors.fill
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = androidx.compose.material3.Typography().labelMedium,
            color = if (selected) Color.White else colors.ink,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
fun NaghmaFloatingTabBar(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<TabItem>
) {
    val colors = naghmaColors()
    val density = LocalDensity.current

    // Floating glass pill bar (HTML .bar) with a sliding fill thumb (HTML .th2).
    // In RTL the first tab is at the right (inline-start), so the thumb starts
    // there and slides left by one thumb width per tab, like translateX(-i*100%).
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(68.dp)
    ) {
        val thumbWidth = (maxWidth - 10.dp) / tabs.size
        val thumbWidthPx = with(density) { thumbWidth.toPx() }
        val thumbOffset by animateIntOffsetAsState(
            targetValue = IntOffset((-selectedIndex * thumbWidthPx).roundToInt(), 0),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.7f),
            label = "tabThumb"
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(999.dp),
            color = colors.mat.copy(alpha = 0.45f),
            shadowElevation = 8.dp,
            tonalElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { thumbOffset }
                        .width(thumbWidth)
                        .fillMaxHeight()
                        .background(colors.fill, RoundedCornerShape(999.dp))
                )
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = index == selectedIndex

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .tapClickable { onTabSelected(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 8.dp)
                                    .wrapContentSize(Alignment.Center),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.foundation.layout.Box(
                                    modifier = Modifier.size(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    tab.icon(tint = if (isSelected) colors.acc else colors.mute)
                                }
                                Text(
                                    text = tab.label,
                                    style = androidx.compose.material3.Typography().labelSmall,
                                    color = if (isSelected) colors.acc else colors.mute,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class TabItem(
    val label: String,
    val icon: @Composable (tint: Color) -> Unit
)

@Composable
fun NaghmaEmptyState(
    modifier: Modifier = Modifier,
    message: String,
    icon: (@Composable () -> Unit)? = null
) {
    val colors = naghmaColors()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon?.invoke()
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = androidx.compose.material3.Typography().bodyLarge,
            color = colors.mute,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun NaghmaErrorState(
    modifier: Modifier = Modifier,
    message: String,
    onRetry: (() -> Unit)? = null
) {
    val colors = naghmaColors()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = androidx.compose.material3.Typography().bodyMedium,
            color = colors.acc,
            textAlign = TextAlign.Center
        )
        onRetry?.let {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            NaghmaButton(text = "إعادة المحاولة", onClick = it, expanded = false)
        }
    }
}

@Composable
fun NaghmaLoading(
    modifier: Modifier = Modifier,
    message: String = "جاري التحميل..."
) {
    val colors = naghmaColors()
    
    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = colors.acc
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = androidx.compose.material3.Typography().bodyMedium,
            color = colors.mute
        )
    }
}

// Helper for context in Composable

/**
 * Clickable that plays the tap sound (when enabled in Settings) before running onClick.
 * Use this instead of Modifier.clickable everywhere in the app.
 */
@Composable
fun Modifier.tapClickable(onClick: (() -> Unit)? = null): Modifier {
    val context = LocalContext.current
    if (onClick == null) {
        return this
    }
    return clickable {
        com.f0uri.animeradar.util.TapSound.play(context)
        onClick()
    }
}
