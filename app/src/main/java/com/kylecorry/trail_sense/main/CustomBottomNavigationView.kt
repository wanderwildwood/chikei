package com.kylecorry.trail_sense.main

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import com.kylecorry.trail_sense.shared.views.WordFit
import android.view.ViewTreeObserver
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.get
import androidx.core.view.size
import androidx.core.view.updatePadding
import com.google.android.material.bottomnavigation.BottomNavigationView

class CustomBottomNavigationView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : BottomNavigationView(context, attrs) {

    /**
     * The height available to the navigation items, excluding padding. Window insets are added on
     * top of it. Set to null to restore original behavior.
     */
    var contentHeight: Int? = null
        set(value) {
            if (field != value) {
                field = value
                requestLayout()
            }
        }

    var itemLongClickListener: OnLongClickListener? = null
        set(value) {
            field = value
            bindItemLongClickListeners()
        }

    // Item views are recreated when the menu changes, and below API 26 Material overrides
    // long-click listeners with a tooltip
    private val preDrawListener = ViewTreeObserver.OnPreDrawListener {
        bindItemLongClickListeners()
        true
    }

    init {
        val initialPaddingBottom = paddingBottom
        // This replaces the listener added by Material, which also insets by the IME
        // We want the bottom navigation to be below the keyboard so it doesn't take up unnecessary space
        ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
            val systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(bottom = initialPaddingBottom + systemBars.bottom)
            windowInsets
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        viewTreeObserver.addOnPreDrawListener(preDrawListener)
    }

    override fun onDetachedFromWindow() {
        viewTreeObserver.removeOnPreDrawListener(preDrawListener)
        super.onDetachedFromWindow()
    }

    /** Each label is one line in an equal share of the bar: it is fitted before it can be cut short. */
    private fun fitLabels(barWidth: Int) {
        val room = barWidth.toFloat() / menu.size.coerceAtLeast(1) - resources.displayMetrics.density * 10
        for (i in 0 until menu.size) {
            val item = findViewById<View>(menu[i].itemId) ?: continue
            for (id in LABELS) {
                val label = item.findViewById<TextView>(id) ?: continue
                label.letterSpacing = 0f
                WordFit.fit(label, room)
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        fitLabels(MeasureSpec.getSize(widthMeasureSpec))
        val height = contentHeight
        if (height == null) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            return
        }
        // The inset padding is applied by the time this runs, so it doesn't need to be recalculated
        super.onMeasure(
            widthMeasureSpec,
            MeasureSpec.makeMeasureSpec(
                height + paddingTop + paddingBottom,
                MeasureSpec.EXACTLY
            )
        )
    }

    override fun getMaxItemCount(): Int {
        return MAX_ITEM_COUNT
    }

    private fun bindItemLongClickListeners() {
        val listener = itemLongClickListener ?: return
        for (i in 0 until menu.size) {
            findViewById<View>(menu[i].itemId)?.setOnLongClickListener(listener)
        }
    }

    fun disable() {
        for (i in 0 until menu.size) {
            menu[i].isEnabled = false
        }
    }

    fun enable() {
        for (i in 0 until menu.size) {
            menu[i].isEnabled = true
        }
    }

    companion object {
        const val MAX_ITEM_COUNT = 8
        private val LABELS = intArrayOf(
            com.google.android.material.R.id.navigation_bar_item_small_label_view,
            com.google.android.material.R.id.navigation_bar_item_large_label_view
        )
    }

}
