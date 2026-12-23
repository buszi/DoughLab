package io.buszi.kitchenlab.log

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import io.buszi.kitchenlab.R
import kotlin.math.hypot
import kotlinx.coroutines.launch

/** Copies the app's logs when tapped, which Android confirms with a preview. It can be dragged away from what it covers. */
@SuppressLint("ViewConstructor")
class LogButton(private val activity: ComponentActivity) : TextView(activity) {

    private val touchSlop = ViewConfiguration.get(activity).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var isDragging = false

    init {
        id = R.id.btn_copy_logs
        text = "LOG"
        contentDescription = activity.getString(R.string.copy_logs)
        gravity = Gravity.CENTER
        textSize = 12f
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.argb(170, 40, 40, 40))
        }
        setOnClickListener { copyLogs() }
    }

    fun show() {
        val size = (48 * resources.displayMetrics.density).toInt()
        activity.addContentView(this, FrameLayout.LayoutParams(size, size, Gravity.CENTER_VERTICAL or Gravity.END))
    }

    /** At the edge, dragging it would otherwise be the gesture for going back. */
    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        systemGestureExclusionRects = listOf(Rect(0, 0, width, height))
    }

    private fun copyLogs() {
        activity.lifecycleScope.launch {
            val logs = LogReader(activity).read()
            activity.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("KitchenLab", logs))
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                isDragging = false
            }
            MotionEvent.ACTION_MOVE -> {
                if (hypot(event.x - downX, event.y - downY) > touchSlop) isDragging = true
                if (isDragging) {
                    val parent = parent as View
                    x = (x + event.x - downX).coerceIn(0f, (parent.width - width).toFloat())
                    y = (y + event.y - downY).coerceIn(0f, (parent.height - height).toFloat())
                }
            }
            MotionEvent.ACTION_UP -> if (!isDragging) performClick()
        }
        return true
    }
}
