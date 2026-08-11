package com.shop.liquidcategorytab.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * One category entry. Provide both an outlined and a filled icon so the
 * icon can visually "solidify" when selected — matches the Blinkit-style
 * reference video.
 */
data class CategoryTab(
    val label: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector,
    val themeColor: Color
)

/**
 * Sample data matching the reference video: All / Electronics / 50% Off /
 * Beauty / Gourmet / Pharmacy, each with its own theme color.
 */
val sampleCategoryTabs = listOf(
    CategoryTab("All", Icons.Outlined.LocalGroceryStore, Icons.Filled.LocalGroceryStore, Color(0xFF2E5FA3)),
    CategoryTab("Electronics", Icons.Outlined.Headphones, Icons.Filled.Headphones, Color(0xFF1E293B)),
    CategoryTab("50% Off", Icons.Outlined.Percent, Icons.Filled.Percent, Color(0xFF5B4FE9)),
    CategoryTab("Beauty", Icons.Outlined.Spa, Icons.Filled.Spa, Color(0xFFD6488F)),
    CategoryTab("Gourmet", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome, Color(0xFFC98A2A)),
    CategoryTab("Pharma", Icons.Outlined.MedicalServices, Icons.Filled.MedicalServices, Color(0xFF2E9E6D)),
)

/**
 * Swiggy Instamart–style category bar.
 *
 * A single continuous stroked line runs the full width of the bar,
 * fading out gradually and symmetrically at both far ends. Under the
 * selected tab it rises into a rounded bump sized to that tab's own
 * LABEL width (plus a little padding) — never a fixed width, so it
 * never cuts through longer labels — centered under the label, while
 * the icon above stays completely outside/above the bump. On tab
 * change, the bump moves as a rigid block: both edges animate together
 * with the same spring spec, so it resizes and slides to the new
 * position without any elastic stretching along the way.
 */
@Composable
fun CategoryTabBar(
    tabs: List<CategoryTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val barColor by animateColorAsState(
        targetValue = tabs[selectedIndex].themeColor.copy(alpha = 0.14f),
        animationSpec = tween(400),
        label = "barColor"
    )

    // Left/right x-position (px) of each tab, filled in via onGloballyPositioned.
    val tabBounds = remember {
        mutableStateListOf<Pair<Float, Float>>().apply {
            repeat(tabs.size) { add(0f to 0f) }
        }
    }

    val leftEdge = remember { Animatable(0f) }
    val rightEdge = remember { Animatable(0f) }
    var initialized by remember { mutableStateOf(false) }
    var allBoundsMeasured by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    // Padding around the label's own width — NOT a fixed bump width.
    // A truly fixed width broke on longer labels ("Electronics",
    // "50% Off", "Gourmet"): the bump's side walls cut straight through
    // the text. Sizing to label width + padding avoids that while still
    // keeping the move "rigid" (both edges animate with the identical
    // spec below — no elastic stretch, just a clean resize + slide).
    val bumpHorizontalPaddingPx = remember(density) { with(density) { 10.dp.toPx() } }

    LaunchedEffect(selectedIndex, allBoundsMeasured) {
        if (!allBoundsMeasured) return@LaunchedEffect
        val (labelLeft, labelRight) = tabBounds[selectedIndex]
        val targetLeft = labelLeft - bumpHorizontalPaddingPx
        val targetRight = labelRight + bumpHorizontalPaddingPx

        if (!initialized) {
            // First layout pass: snap into place, no animation.
            leftEdge.snapTo(targetLeft)
            rightEdge.snapTo(targetRight)
            initialized = true
            return@LaunchedEffect
        }

        // Both edges animate together with the SAME spec at the SAME
        // time — a clean resize-and-slide, not an elastic stretch.
        val moveSpec = spring<Float>(dampingRatio = 0.75f, stiffness = 340f)
        launch { leftEdge.animateTo(targetLeft, animationSpec = moveSpec) }
        launch { rightEdge.animateTo(targetRight, animationSpec = moveSpec) }
    }

    // The stroke line is drawn in the selected tab's theme color — same
    // idea as the reference: it's an outline, not a filled shape.
    val lineColor by animateColorAsState(
        targetValue = tabs[selectedIndex].themeColor,
        animationSpec = tween(300),
        label = "lineColor"
    )

    // Reference coordinate space: the Box that both the Canvas and the
    // Row of tabs live in. We measure each label's x-position relative
    // to THIS, not relative to its own Column, so the bump can be
    // positioned independently of the icon above it.
    var boxCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    // Vertical anchors, measured from the ACTUAL rendered icon/label —
    // not guessed dp values. This is what prevents the bump from
    // cutting through the icon or crowding the label text, regardless
    // of icon size, font size, or padding tweaks later on.
    var verticalMeasured by remember { mutableStateOf(false) }
    val iconToBumpGapPx = remember(density) { with(density) { 6.dp.toPx() } }
    val labelToBaselineGapPx = remember(density) { with(density) { 6.dp.toPx() } }

    // Per-tab vertical metrics (own slot per index — NOT a single shared
    // variable). A shared variable would get overwritten by whichever
    // tab's callback fires last (e.g. a wrapped "Pharma" label), and it
    // also wouldn't refresh when you switch to a tab whose own layout
    // position/size never changes. Storing one slot per tab and reading
    // metrics[selectedIndex] avoids both problems.
    val iconBottoms = remember {
        mutableStateListOf<Float>().apply { repeat(tabs.size) { add(0f) } }
    }
    val labelBottoms = remember {
        mutableStateListOf<Float>().apply { repeat(tabs.size) { add(0f) } }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = barColor,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    ) {
        Box(
            modifier = Modifier.onGloballyPositioned { boxCoordinates = it }
        ) {
            // A single continuous stroked line: flat baseline that rises
            // into a rounded bump under the selected LABEL ONLY (icon
            // stays completely above/outside it), then returns to the
            // same flat baseline. Fades out toward both far ends.
            Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                if (initialized && verticalMeasured) {
                    drawWaveLine(
                        left = leftEdge.value,
                        right = rightEdge.value,
                        baseline = labelBottoms[selectedIndex] + labelToBaselineGapPx,
                        bumpTop = iconBottoms[selectedIndex] + iconToBumpGapPx,
                        cornerRadius = 10.dp.toPx(),
                        color = lineColor
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                tabs.forEachIndexed { index, tab ->
                    val selected = index == selectedIndex
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.15f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 400f),
                        label = "iconScale"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) tab.themeColor else tab.themeColor.copy(alpha = 0.55f),
                        animationSpec = tween(250),
                        label = "contentColor"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabSelected(index) }
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) tab.iconFilled else tab.iconOutlined,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier
                                .size(24.dp)
                                .scale(iconScale)
                                .onGloballyPositioned { iconCoords ->
                                    val box = boxCoordinates ?: return@onGloballyPositioned
                                    iconBottoms[index] = box.localPositionOf(
                                        iconCoords,
                                        Offset(0f, iconCoords.size.height.toFloat())
                                    ).y
                                    if (index == selectedIndex) verticalMeasured = true
                                }
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tab.label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.onGloballyPositioned { textCoords ->
                                val box = boxCoordinates ?: return@onGloballyPositioned
                                // Label's left/right edge, translated into the Box's
                                // coordinate space (same space the Canvas draws in).
                                val topLeft = box.localPositionOf(textCoords, Offset.Zero)
                                val topRight = box.localPositionOf(
                                    textCoords,
                                    Offset(textCoords.size.width.toFloat(), 0f)
                                )
                                tabBounds[index] = topLeft.x to topRight.x

                                val bottomLeft = box.localPositionOf(
                                    textCoords,
                                    Offset(0f, textCoords.size.height.toFloat())
                                )
                                labelBottoms[index] = bottomLeft.y
                                if (index == selectedIndex) verticalMeasured = true
                                if (index == tabs.lastIndex) allBoundsMeasured = true
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws ONE continuous stroked line across the full tab bar width:
 * flat at `baseline`, curves up into a rounded bump (top = `bumpTop`)
 * spanning [left, right] — sized and positioned to match the selected
 * LABEL only — then curves back down to `baseline` and stays flat.
 *
 * The fade radiates OUT FROM THE BUMP: the line is fully solid right
 * at the bump, and gradually fades to transparent as it travels
 * outward toward the two screen edges. This is a property of the
 * STROKE only; it never touches the bar's background fill.
 */
private fun DrawScope.drawWaveLine(
    left: Float,
    right: Float,
    baseline: Float,
    bumpTop: Float,
    cornerRadius: Float,
    color: Color
) {
    val fullWidth = size.width
    val r = cornerRadius.coerceAtMost((right - left) / 2f).coerceAtLeast(1f)

    val path = Path().apply {
        moveTo(0f, baseline)
        lineTo(left - r, baseline)
        // curve up into the bump (convex -> concave transition, i.e. an S)
        cubicTo(
            left - r / 2f, baseline,
            left, baseline - r / 2f,
            left, baseline - r
        )
        lineTo(left, bumpTop + r)
        cubicTo(
            left, bumpTop + r / 2f,
            left + r / 2f, bumpTop,
            left + r, bumpTop
        )
        lineTo(right - r, bumpTop)
        cubicTo(
            right - r / 2f, bumpTop,
            right, bumpTop + r / 2f,
            right, bumpTop + r
        )
        lineTo(right, baseline - r)
        cubicTo(
            right, baseline - r / 2f,
            right + r / 2f, baseline,
            right + r, baseline
        )
        lineTo(fullWidth, baseline)
    }

    // Solid right at [left, right] (the bump), fading to transparent by
    // the time it reaches x=0 and x=fullWidth. Anchored to the bump's
    // own position, so it re-centers automatically as it moves.
    val fadeBrush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to Color.Transparent,
            (left / fullWidth).coerceIn(0f, 1f) to color,
            (right / fullWidth).coerceIn(0f, 1f) to color,
            1f to Color.Transparent
        ),
        startX = 0f,
        endX = fullWidth
    )

    drawPath(
        path = path,
        brush = fadeBrush,
        style = Stroke(
            width = 2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

// ---------- Demo usage ----------

@Preview(showBackground = true)
@Composable
private fun CategoryTabBarPreview() {
    var selected by remember { mutableStateOf(0) }
    CategoryTabBar(
        tabs = sampleCategoryTabs,
        selectedIndex = selected,
        onTabSelected = { selected = it }
    )
}