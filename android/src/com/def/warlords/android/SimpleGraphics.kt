package com.def.warlords.android

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import com.def.warlords.graphics.BitmapImage
import com.def.warlords.graphics.Color
import com.def.warlords.graphics.Graphics

class SimpleGraphics(width: Int, height: Int) : Graphics {
    val bitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(bitmap)
    private val paint = Paint()

    override fun getColor(): Color {
        return Color(paint.color)
    }

    override fun setColor(color: Color) {
        paint.color = color.rgb
    }

    override fun fillRect(x: Int, y: Int, width: Int, height: Int) {
        if (width < 0 || height < 0) {
            return
        }
        paint.style = Paint.Style.FILL_AND_STROKE
        canvas.drawRect(Rect(x, y, x + width, y + height), paint)
    }

    override fun drawRect(x: Int, y: Int, width: Int, height: Int) {
        if (width < 0 || height < 0) {
            return
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRect(Rect(x, y, x + width, y + height), paint)
    }

    override fun drawImage(
        image: BitmapImage?,
        dx1: Int, dy1: Int, dx2: Int, dy2: Int,
        sx1: Int, sy1: Int, sx2: Int, sy2: Int
    ) {
        if (image == null) {
            return
        }
        canvas.drawBitmap(
            (image as SimpleBitmapImage).bitmap,
            Rect(sx1, sy1, sx2, sy2),
            Rect(dx1, dy1, dx2, dy2),
            null
        )
    }
}
