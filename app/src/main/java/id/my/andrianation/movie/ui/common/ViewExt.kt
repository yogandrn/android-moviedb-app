package id.my.andrianation.movie.ui.common

import android.view.View
import androidx.core.view.isVisible

private const val FADE_MS = 200L

/** Cross-fade helper; ViewPropertyAnimator already honours the system animator duration scale. */
fun View.fadeVisible(show: Boolean) {
    animate().cancel()
    if (show) {
        if (!isVisible) { alpha = 0f; isVisible = true }
        animate().alpha(1f).setDuration(FADE_MS).start()
    } else if (isVisible) {
        animate().alpha(0f).setDuration(FADE_MS).withEndAction { isVisible = false }.start()
    }
}