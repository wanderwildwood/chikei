package com.kylecorry.trail_sense.tools.map.map_layers

import android.content.Context
import android.graphics.Color
import android.graphics.Path
import com.kylecorry.andromeda.canvas.ICanvasDrawer
import com.kylecorry.andromeda.canvas.TextMode
import com.kylecorry.andromeda.core.cache.DependencyRegistry
import com.kylecorry.trail_sense.shared.FormatService
import com.kylecorry.trail_sense.shared.Units
import com.kylecorry.trail_sense.shared.UserPreferences
import com.kylecorry.trail_sense.shared.map_layers.ui.layers.IMapView
import com.kylecorry.trail_sense.shared.map_layers.ui.layers.overlay.OverlayLayer
import com.kylecorry.trail_sense.tools.paths.ui.DistanceScale

// TODO: Allow position to be adjusted
class ScaleBarLayer : OverlayLayer() {

    override val layerId: String = LAYER_ID

    private val scaleBar = Path()
    private val distanceScale = DistanceScale()

    private val prefs = DependencyRegistry.get<UserPreferences>()

    private val units = prefs.baseDistanceUnits

    private val formatter = DependencyRegistry.get<FormatService>()

    private val bottomMargin: Float = 32f

    /** How tall the map's credit is, in pixels: it sits in the same corner, and the bar is drawn above it. */
    var creditHeight: Int = 0

    override fun drawOverlay(
        context: Context,
        drawer: ICanvasDrawer,
        map: IMapView
    ) {
        drawer.noFill()
        drawer.stroke(Color.WHITE)
        drawer.strokeWeight(4f)

        val scaleSize =
            distanceScale.getScaleDistance(units, drawer.canvas.width / (if (creditHeight > 0) 3f else 2f), map.resolutionPixels)

        scaleBar.reset()
        distanceScale.getScaleBar(scaleSize, map.resolutionPixels, scaleBar)
        // Above the credit it is level with the map's buttons: shorter, and it ends before them.
        val endMargin = drawer.dp(if (creditHeight > 0) 70f else 16f)
        val start = drawer.canvas.width - endMargin - drawer.pathWidth(scaleBar)
        drawer.textSize(drawer.sp(16f))
        val aboveCredit = if (creditHeight > 0) creditHeight + drawer.sp(16f) / 2 + drawer.dp(6f) else 0f
        val y = drawer.canvas.height - maxOf(drawer.dp(bottomMargin), aboveCredit)
        drawer.push()
        drawer.translate(start, y)
        drawer.stroke(Color.BLACK)
        drawer.strokeWeight(8f)
        drawer.path(scaleBar)
        drawer.stroke(Color.WHITE)
        drawer.strokeWeight(4f)
        drawer.path(scaleBar)
        drawer.pop()

        drawer.textMode(TextMode.Corner)
        drawer.textSize(drawer.sp(16f))
        drawer.strokeWeight(4f)
        drawer.stroke(Color.BLACK)
        drawer.fill(Color.WHITE)
        val scaleText =
            formatter.formatDistance(scaleSize, Units.getDecimalPlaces(scaleSize.units), false)
        drawer.text(
            scaleText,
            start - drawer.textWidth(scaleText) - drawer.dp(14f),
            y + drawer.textHeight(scaleText) / 2
        )
    }

    companion object {
        const val LAYER_ID = "scale_bar"
    }
}
