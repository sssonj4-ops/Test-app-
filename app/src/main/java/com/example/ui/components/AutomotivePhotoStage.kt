package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.model.VehicleType
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedCyan
import kotlin.math.roundToInt

/**
 * Calibrated normalized geometry (0f..1f on the 16:9 cropped studio photo) for the left
 * taillight cluster of each Iranian car. The right taillight is automatically mirrored (1f - x).
 */
data class CarOpticalProfile(
    @DrawableRes val drawableRes: Int,
    /** Clockwise normalized polygon outlining the left taillight lens cavity */
    val leftLensPolygon: List<Offset>,
    /** Primary high-intensity LED/bulb core center inside left lens */
    val leftPrimaryCore: Offset,
    /** Secondary LED bar / brake cell center inside left lens */
    val leftSecondaryCore: Offset,
    /** Normalized width & height of lens cavity for bloom scaling */
    val lensSpan: Size,
    /** Optional center 3rd brake light rect (topLeft to bottomRight) when both lamps fire */
    val thirdBrakeRect: Pair<Offset, Offset>? = null,
    /** Studio asphalt ground Y where light reflects beneath bumper */
    val floorY: Float = 0.87f
)

private val CarOpticalProfiles: Map<VehicleType, CarOpticalProfile> = mapOf(
    VehicleType.PEUGEOT_405 to CarOpticalProfile(
        drawableRes = R.drawable.img_car_peugeot_405,
        leftLensPolygon = listOf(
            Offset(0.197f, 0.456f),
            Offset(0.320f, 0.458f),
            Offset(0.340f, 0.562f),
            Offset(0.190f, 0.562f)
        ),
        leftPrimaryCore = Offset(0.258f, 0.488f),
        leftSecondaryCore = Offset(0.312f, 0.528f),
        lensSpan = Size(0.148f, 0.106f),
        thirdBrakeRect = Offset(0.470f, 0.254f) to Offset(0.530f, 0.276f),
        floorY = 0.88f
    ),
    VehicleType.PEUGEOT_PARS to CarOpticalProfile(
        drawableRes = R.drawable.img_car_peugeot_pars,
        leftLensPolygon = listOf(
            Offset(0.220f, 0.445f),
            Offset(0.326f, 0.454f),
            Offset(0.344f, 0.542f),
            Offset(0.214f, 0.540f)
        ),
        leftPrimaryCore = Offset(0.276f, 0.514f),
        leftSecondaryCore = Offset(0.255f, 0.480f),
        lensSpan = Size(0.130f, 0.095f),
        thirdBrakeRect = Offset(0.428f, 0.298f) to Offset(0.572f, 0.312f),
        floorY = 0.87f
    ),
    VehicleType.PEUGEOT_206 to CarOpticalProfile(
        drawableRes = R.drawable.img_car_peugeot_206,
        leftLensPolygon = listOf(
            Offset(0.236f, 0.384f),
            Offset(0.292f, 0.415f),
            Offset(0.306f, 0.510f),
            Offset(0.225f, 0.494f),
            Offset(0.218f, 0.440f)
        ),
        leftPrimaryCore = Offset(0.262f, 0.448f),
        leftSecondaryCore = Offset(0.276f, 0.478f),
        lensSpan = Size(0.092f, 0.126f),
        thirdBrakeRect = Offset(0.452f, 0.102f) to Offset(0.548f, 0.116f),
        floorY = 0.87f
    ),
    VehicleType.SAMAND to CarOpticalProfile(
        drawableRes = R.drawable.img_car_samand,
        leftLensPolygon = listOf(
            Offset(0.200f, 0.402f),
            Offset(0.348f, 0.388f),
            Offset(0.354f, 0.458f),
            Offset(0.304f, 0.512f),
            Offset(0.197f, 0.510f)
        ),
        leftPrimaryCore = Offset(0.248f, 0.468f),
        leftSecondaryCore = Offset(0.315f, 0.448f),
        lensSpan = Size(0.156f, 0.120f),
        thirdBrakeRect = null,
        floorY = 0.88f
    ),
    VehicleType.DENA_PLUS to CarOpticalProfile(
        drawableRes = R.drawable.img_car_dena_plus,
        leftLensPolygon = listOf(
            Offset(0.203f, 0.314f),
            Offset(0.282f, 0.314f),
            Offset(0.328f, 0.488f),
            Offset(0.218f, 0.468f),
            Offset(0.200f, 0.382f)
        ),
        leftPrimaryCore = Offset(0.258f, 0.418f),
        leftSecondaryCore = Offset(0.244f, 0.355f),
        lensSpan = Size(0.126f, 0.172f),
        thirdBrakeRect = null,
        floorY = 0.88f
    )
)

fun carDrawableResFor(vehicleType: VehicleType): Int? = CarOpticalProfiles[vehicleType]?.drawableRes

/**
 * Renders the studio rear-view photograph AND multi-layer physical taillight lighting
 * inside a single Offscreen-composited Canvas so BlendMode.Screen and BlendMode.Plus
 * blend pixel-for-pixel directly with the real car body, smoked glass ribs, and asphalt.
 */
@Composable
fun IranianCarPhotoViewport(
    vehicleType: VehicleType,
    ch0Glow: Float,
    ch1Glow: Float,
    naturalLights: Boolean = true,
    modifier: Modifier = Modifier
) {
    val profile = CarOpticalProfiles[vehicleType] ?: return
    val resources = LocalContext.current.resources
    val carBitmap = remember(profile.drawableRes) {
        ImageBitmap.imageResource(res = resources, id = profile.drawableRes)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF05070A))
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas

        // Fit 16:9 photo cleanly inside viewport so full car + tires + asphalt spill remain visible
        val imgAspect = carBitmap.width.toFloat() / carBitmap.height.toFloat().coerceAtLeast(1f)
        val viewAspect = size.width / size.height
        val drawW: Float
        val drawH: Float
        if (viewAspect > imgAspect) {
            drawH = size.height
            drawW = drawH * imgAspect
        } else {
            drawW = size.width
            drawH = drawW / imgAspect
        }
        val ox = (size.width - drawW) / 2f
        val oy = (size.height - drawH) / 2f

        // Base studio photograph
        drawImage(
            image = carBitmap,
            dstOffset = IntOffset(ox.roundToInt(), oy.roundToInt()),
            dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
            filterQuality = FilterQuality.Medium
        )

        // Subtle side vignette so photo studio edges melt invisibly into obsidian backdrop
        drawRect(
            brush = Brush.horizontalGradient(
                0f to Color(0xFF05070A),
                0.08f to Color.Transparent,
                0.92f to Color.Transparent,
                1f to Color(0xFF05070A)
            )
        )

        fun mapPt(p: Offset, mirrorX: Boolean = false): Offset {
            val nx = if (mirrorX) 1f - p.x else p.x
            return Offset(ox + nx * drawW, oy + p.y * drawH)
        }

        // Authentic automotive ruby-red/amber-hot incandescent+LED spectrum vs diagnostic Kit Cyan/Amber
        val leftMainColor = if (naturalLights) Color(0xFFFF1A14) else LedCyan
        val leftMidColor = if (naturalLights) Color(0xFFFF6A1A) else Color(0xFF7DD3FC)
        val leftCoreColor = if (naturalLights) Color(0xFFFFF3D1) else Color(0xFFEFFBFF)

        val rightMainColor = if (naturalLights) Color(0xFFFF1A14) else LedAmber
        val rightMidColor = if (naturalLights) Color(0xFFFF6A1A) else Color(0xFFFFD166)
        val rightCoreColor = if (naturalLights) Color(0xFFFFF3D1) else Color(0xFFFFF8E1)

        if (ch0Glow > 0.01f) {
            drawPhotorealTaillight(
                polygon = profile.leftLensPolygon.map { mapPt(it, mirrorX = false) },
                primaryCore = mapPt(profile.leftPrimaryCore, mirrorX = false),
                secondaryCore = mapPt(profile.leftSecondaryCore, mirrorX = false),
                spanPx = Size(profile.lensSpan.width * drawW, profile.lensSpan.height * drawH),
                floorY = oy + profile.floorY * drawH,
                drawW = drawW,
                drawH = drawH,
                mainColor = leftMainColor,
                midColor = leftMidColor,
                coreColor = leftCoreColor,
                glow = ch0Glow
            )
        }

        if (ch1Glow > 0.01f) {
            drawPhotorealTaillight(
                polygon = profile.leftLensPolygon.map { mapPt(it, mirrorX = true) }.reversed(),
                primaryCore = mapPt(profile.leftPrimaryCore, mirrorX = true),
                secondaryCore = mapPt(profile.leftSecondaryCore, mirrorX = true),
                spanPx = Size(profile.lensSpan.width * drawW, profile.lensSpan.height * drawH),
                floorY = oy + profile.floorY * drawH,
                drawW = drawW,
                drawH = drawH,
                mainColor = rightMainColor,
                midColor = rightMidColor,
                coreColor = rightCoreColor,
                glow = ch1Glow
            )
        }

        // Authentic Center 3rd Brake Light when both lamps illuminate together
        val bothGlow = minOf(ch0Glow, ch1Glow)
        if (naturalLights && bothGlow > 0.05f && profile.thirdBrakeRect != null) {
            val (tlNorm, brNorm) = profile.thirdBrakeRect
            val tl = mapPt(tlNorm)
            val br = mapPt(brNorm)
            val rectW = (br.x - tl.x).coerceAtLeast(4f)
            val rectH = (br.y - tl.y).coerceAtLeast(2f)
            val center = Offset((tl.x + br.x) / 2f, (tl.y + br.y) / 2f)

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF1A14).copy(alpha = 0.58f * bothGlow),
                        Color.Transparent
                    ),
                    center = center,
                    radius = rectW * 1.15f
                ),
                topLeft = Offset(center.x - rectW * 1.15f, center.y - rectH * 3.8f),
                size = Size(rectW * 2.3f, rectH * 7.6f),
                blendMode = BlendMode.Screen
            )
            drawRoundRect(
                color = Color(0xFFFF3824).copy(alpha = 0.90f * bothGlow),
                topLeft = tl,
                size = Size(rectW, rectH),
                cornerRadius = CornerRadius(rectH / 2f, rectH / 2f),
                blendMode = BlendMode.Plus
            )
            drawRoundRect(
                color = Color(0xFFFFECC7).copy(alpha = 0.65f * bothGlow),
                topLeft = Offset(tl.x + rectW * 0.1f, tl.y + rectH * 0.25f),
                size = Size(rectW * 0.8f, rectH * 0.5f),
                cornerRadius = CornerRadius(rectH / 2f, rectH / 2f),
                blendMode = BlendMode.Plus
            )
        }
    }
}

private fun DrawScope.drawPhotorealTaillight(
    polygon: List<Offset>,
    primaryCore: Offset,
    secondaryCore: Offset,
    spanPx: Size,
    floorY: Float,
    drawW: Float,
    drawH: Float,
    mainColor: Color,
    midColor: Color,
    coreColor: Color,
    glow: Float
) {
    if (polygon.size < 3) return

    val lensPath = Path().apply {
        moveTo(polygon[0].x, polygon[0].y)
        for (i in 1 until polygon.size) {
            lineTo(polygon[i].x, polygon[i].y)
        }
        close()
    }

    val radiusRef = maxOf(spanPx.width, spanPx.height)

    // 1. Atmospheric Bloom + Metallic Body Paint Spill (Screen adds natural red reflection to trunk & bumper!)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                mainColor.copy(alpha = 0.44f * glow),
                mainColor.copy(alpha = 0.17f * glow),
                Color.Transparent
            ),
            center = primaryCore,
            radius = radiusRef * 1.75f
        ),
        topLeft = Offset(primaryCore.x - radiusRef * 1.75f, primaryCore.y - radiusRef * 1.40f),
        size = Size(radiusRef * 3.50f, radiusRef * 2.80f),
        blendMode = BlendMode.Screen
    )

    // 2. Internal Smoked Lens Cavity Illumination (Screen preserves real photo glass ribs & housing texture!)
    drawPath(
        path = lensPath,
        brush = Brush.radialGradient(
            colors = listOf(
                midColor.copy(alpha = 0.94f * glow),
                mainColor.copy(alpha = 0.86f * glow),
                mainColor.copy(alpha = 0.58f * glow)
            ),
            center = primaryCore,
            radius = radiusRef * 0.88f
        ),
        blendMode = BlendMode.Screen
    )

    // Additive luminance boost inside lens cavity so smoked glass glows authentically bright
    drawPath(
        path = lensPath,
        brush = Brush.radialGradient(
            colors = listOf(
                coreColor.copy(alpha = 0.62f * glow),
                midColor.copy(alpha = 0.46f * glow),
                mainColor.copy(alpha = 0.25f * glow)
            ),
            center = primaryCore,
            radius = radiusRef * 0.62f
        ),
        blendMode = BlendMode.Plus
    )

    // 3. Incandescent / High-Power LED Hotspots inside primary & secondary optical chambers
    val primaryR = radiusRef * 0.45f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                coreColor.copy(alpha = 0.88f * glow),
                midColor.copy(alpha = 0.56f * glow),
                Color.Transparent
            ),
            center = primaryCore,
            radius = primaryR
        ),
        radius = primaryR,
        center = primaryCore,
        blendMode = BlendMode.Plus
    )

    val secondaryR = radiusRef * 0.36f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                coreColor.copy(alpha = 0.72f * glow),
                midColor.copy(alpha = 0.42f * glow),
                Color.Transparent
            ),
            center = secondaryCore,
            radius = secondaryR
        ),
        radius = secondaryR,
        center = secondaryCore,
        blendMode = BlendMode.Plus
    )

    // 4. Delicate Horizontal Night-Camera Anamorphic Glare Streak
    val flareW = spanPx.width * 2.15f
    val flareH = spanPx.height * 0.24f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                coreColor.copy(alpha = 0.42f * glow),
                mainColor.copy(alpha = 0.22f * glow),
                Color.Transparent
            ),
            center = primaryCore,
            radius = flareW * 0.52f
        ),
        topLeft = Offset(primaryCore.x - flareW / 2f, primaryCore.y - flareH / 2f),
        size = Size(flareW, flareH),
        blendMode = BlendMode.Screen
    )

    // 5. Matte Studio Asphalt Ground Reflection directly underneath the illuminated lamp
    val groundW = drawW * 0.34f
    val groundH = drawH * 0.22f
    val groundCenter = Offset(primaryCore.x, floorY)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                mainColor.copy(alpha = 0.38f * glow),
                mainColor.copy(alpha = 0.14f * glow),
                Color.Transparent
            ),
            center = groundCenter,
            radius = groundW * 0.55f
        ),
        topLeft = Offset(groundCenter.x - groundW / 2f, groundCenter.y - groundH / 2f),
        size = Size(groundW, groundH),
        blendMode = BlendMode.Screen
    )
}
