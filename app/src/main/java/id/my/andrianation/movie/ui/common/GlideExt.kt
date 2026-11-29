package id.my.andrianation.movie.ui.common

import android.graphics.drawable.Drawable
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestListener
import id.my.andrianation.movie.R

/** Null url shows the placeholder. [onFinished] fires on success or failure (used to start the shared-element transition). */
fun ImageView.loadImage(url: String?, onFinished: (() -> Unit)? = null) {
    if (url == null) {
        setImageResource(R.drawable.bg_placeholder)
        onFinished?.invoke()
        return
    }
    Glide.with(this).load(url)
        .placeholder(R.drawable.bg_placeholder)
        .error(R.drawable.bg_placeholder)
        .transition(DrawableTransitionOptions.withCrossFade())
        .addListener(object : RequestListener<Drawable> {
            override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<Drawable>?, isFirstResource: Boolean): Boolean {
                onFinished?.invoke(); return false
            }
            override fun onResourceReady(resource: Drawable?, model: Any?, target: Target<Drawable>?, dataSource: DataSource?, isFirstResource: Boolean): Boolean {
                onFinished?.invoke(); return false
            }
        })
        .into(this)
}