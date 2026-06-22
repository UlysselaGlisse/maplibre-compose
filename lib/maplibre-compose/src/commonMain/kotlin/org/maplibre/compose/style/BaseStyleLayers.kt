package org.maplibre.compose.style

import androidx.compose.ui.graphics.Color
import kotlin.time.Duration
import org.maplibre.compose.expressions.ast.Expression
import org.maplibre.compose.expressions.ast.ExpressionContext
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.value.ColorValue
import org.maplibre.compose.expressions.value.FloatValue
import org.maplibre.compose.expressions.value.MillisecondsValue
import org.maplibre.compose.expressions.value.RasterResampling
import org.maplibre.compose.layers.BackgroundLayer
import org.maplibre.compose.layers.Layer
import org.maplibre.compose.layers.RasterLayer

public class BaseStyleLayers internal constructor(private val styleNode: StyleNode) {
  /** Ids of base-style's layers, in render order. */
  public val ids: List<String>
    get() = if (styleNode.style.isUnloaded) emptyList() else styleNode.layerManager.baseLayerIds

  /**
   * A handle to the base-style layer with the given [id], or `null` if there is no such base layer
   * — either it doesn't exist, or it's a layer added through a composable.
   */
  public operator fun get(id: String): BaseStyleLayer? {
    val style = styleNode.style
    val layerManager = styleNode.layerManager
    return when {
      style.isUnloaded -> {
        styleNode.logger?.w { "No style is currently loaded; cannot get base-style layer $id." }
        null
      }
      layerManager.isBaseLayer(id) -> BaseStyleLayer(styleNode, id)
      layerManager.isComposableLayer(id) -> {
        styleNode.logger?.w { "Layer $id is not a base-style layer." }
        null
      }
      else -> {
        styleNode.logger?.w { "Layer $id doesn't exist in base-style." }
        null
      }
    }
  }
}

/** An imperative handle to a base-style layer. */
public class BaseStyleLayer
internal constructor(private val styleNode: StyleNode, public val id: String) {
  private val layer: Layer?
    get() = styleNode.style.getLayer(id)

  public var visible: Boolean
    get() = styleNode.style.getLayer(id)?.visible ?: true
    set(value) {
      styleNode.style.getLayer(id)?.visible = value
    }

  public var minZoom: Float
    get() = styleNode.style.getLayer(id)?.minZoom ?: 0.0f
    set(value) {
      styleNode.style.getLayer(id)?.minZoom = value
    }

  public var maxZoom: Float
    get() = styleNode.style.getLayer(id)?.maxZoom ?: 24.0f
    set(value) {
      styleNode.style.getLayer(id)?.maxZoom = value
    }

  public fun setRasterOpacity(opacity: Float): Unit = setRasterOpacity(const(opacity))

  public fun setRasterOpacity(opacity: Expression<FloatValue>) {
    (layer as? RasterLayer)?.setRasterOpacity(opacity.compile(ExpressionContext.None))
  }

  public fun setRasterHueRotate(degrees: Float): Unit = setRasterHueRotate(const(degrees))

  public fun setRasterHueRotate(degrees: Expression<FloatValue>) {
    (layer as? RasterLayer)?.setRasterHueRotate(degrees.compile(ExpressionContext.None))
  }

  public fun setRasterBrightnessMin(value: Float): Unit = setRasterBrightnessMin(const(value))

  public fun setRasterBrightnessMin(value: Expression<FloatValue>) {
    (layer as? RasterLayer)?.setRasterBrightnessMin(value.compile(ExpressionContext.None))
  }

  public fun setRasterBrightnessMax(value: Float): Unit = setRasterBrightnessMax(const(value))

  public fun setRasterBrightnessMax(value: Expression<FloatValue>) {
    (layer as? RasterLayer)?.setRasterBrightnessMax(value.compile(ExpressionContext.None))
  }

  public fun setRasterSaturation(value: Float): Unit = setRasterSaturation(const(value))

  public fun setRasterSaturation(value: Expression<FloatValue>) {
    (layer as? RasterLayer)?.setRasterSaturation(value.compile(ExpressionContext.None))
  }

  public fun setRasterContrast(value: Float): Unit = setRasterContrast(const(value))

  public fun setRasterContrast(value: Expression<FloatValue>) {
    (layer as? RasterLayer)?.setRasterContrast(value.compile(ExpressionContext.None))
  }

  public fun setRasterResampling(mode: RasterResampling): Unit = setRasterResampling(const(mode))

  public fun setRasterResampling(mode: Expression<RasterResampling>) {
    (layer as? RasterLayer)?.setRasterResampling(mode.compile(ExpressionContext.None))
  }

  public fun setRasterFadeDuration(duration: Duration): Unit =
    setRasterFadeDuration(const(duration))

  public fun setRasterFadeDuration(duration: Expression<MillisecondsValue>) {
    (layer as? RasterLayer)?.setRasterFadeDuration(duration.compile(ExpressionContext.None))
  }

  public fun setBackgroundColor(color: Color): Unit = setBackgroundColor(const(color))

  public fun setBackgroundColor(color: Expression<ColorValue>) {
    (layer as? BackgroundLayer)?.setBackgroundColor(color.compile(ExpressionContext.None))
  }

  public fun setBackgroundOpacity(opacity: Float): Unit = setBackgroundOpacity(const(opacity))

  public fun setBackgroundOpacity(opacity: Expression<FloatValue>) {
    (layer as? BackgroundLayer)?.setBackgroundOpacity(opacity.compile(ExpressionContext.None))
  }
}
