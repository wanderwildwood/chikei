package com.kylecorry.trail_sense.shared.views

import android.widget.TextView

/**
 * Keeps whole words on one line in a wide font (the phone's own font can be a monospaced one):
 * a word too long for its room gets slightly narrower letters, at the same height, instead of
 * being cut short or broken in two.
 */
object WordFit {

    /** Narrower than this is hard to read; a word that still does not fit is left to break. */
    const val NARROWEST = 0.75f

    fun scale(widest: Float, room: Float): Float {
        if (widest <= 0f || room <= 0f || widest <= room) return 1f
        return (room / widest).coerceAtLeast(NARROWEST)
    }

    /** @param room the width there is for the text, in pixels */
    fun fit(view: TextView, room: Float) {
        val paint = android.text.TextPaint(view.paint).apply { textScaleX = 1f }
        val widest = view.text.split(' ').maxOfOrNull { paint.measureText(it) } ?: 0f
        val scale = scale(widest, room)
        if (view.textScaleX != scale) view.textScaleX = scale
    }
}
