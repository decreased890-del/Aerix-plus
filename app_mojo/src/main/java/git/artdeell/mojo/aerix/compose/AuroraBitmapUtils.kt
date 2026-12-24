package git.artdeell.mojo.aerix.compose

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

object AuroraBitmapUtils {
    @JvmStatic
    fun drawableToBitmap(drawable: Drawable?, maxSizePx: Int = 256): Bitmap? {
        if (drawable == null) return null
        if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
            return drawable.bitmap
        }
        val rawW = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else maxSizePx
        val rawH = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else maxSizePx
        val scale = if (maxOf(rawW, rawH) > maxSizePx) maxSizePx.toFloat() / maxOf(rawW, rawH).toFloat() else 1f
        val w = (rawW * scale).toInt().coerceAtLeast(1)
        val h = (rawH * scale).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)
        return bmp
    }
}
