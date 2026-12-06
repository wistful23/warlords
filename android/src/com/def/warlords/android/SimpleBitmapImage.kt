package com.def.warlords.android

import android.graphics.Bitmap
import com.def.warlords.graphics.BitmapImage

class SimpleBitmapImage(val bitmap: Bitmap) : BitmapImage {
    constructor(width: Int, height: Int) : this(
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    )

    override fun getWidth(): Int = bitmap.width

    override fun getHeight(): Int = bitmap.height

    override fun getRGB(x: Int, y: Int): Int = bitmap.getPixel(x, y)

    override fun setRGB(x: Int, y: Int, rgb: Int) {
        bitmap.setPixel(x, y, rgb)
    }
}
