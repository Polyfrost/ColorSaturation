package org.polyfrost.colorsaturation.client

import org.polyfrost.colorsaturation.ColorSaturationConstants
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import kotlin.math.abs

object ColorSaturationConfig : Config(
    "${ColorSaturationConstants.ID}.json",
    "/assets/colorsaturation/colorsaturation_dark.svg",
    ColorSaturationConstants.NAME,
    Category.QOL,
) {
    @JvmField
    @Switch(title = "colorsaturation.config.enabled")
    var isEnabled = false

    @JvmField
    @Slider(title = "colorsaturation.config.strength", min = -1f, max = 5f, step = 0.05f)
    var strength = 1f

    @JvmField
    @Slider(title = "colorsaturation.config.contrast", min = 0f, max = 2f, step = 0.05f)
    var contrast = 1f

    @JvmField
    @Slider(title = "colorsaturation.config.brightness", min = 0f, max = 2f, step = 0.05f)
    var brightness = 1f

    @JvmField
    @Slider(title = "colorsaturation.config.hue", min = -180f, max = 180f, step = 1f)
    var hue = 0f

    @JvmStatic
    val isIdentity: Boolean
        get() = abs(strength - 1f) < 1e-4f &&
            abs(contrast - 1f) < 1e-4f &&
            abs(brightness - 1f) < 1e-4f &&
            abs(hue) < 1e-4f

    init {
        save()
    }
}
