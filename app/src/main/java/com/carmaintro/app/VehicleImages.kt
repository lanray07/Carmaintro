package com.carmaintro.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.ByteArrayInputStream

/** Bounded decoding shared by document preview and exported report photographs. */
object VehicleImages {
    fun decode(bytes:ByteArray,maxDimension:Int=1600):Bitmap? {
        require(maxDimension in 64..2000)
        if(bytes.isEmpty() || bytes.size>20*1024*1024) return null
        val options=BitmapFactory.Options().apply {inJustDecodeBounds=true}
        BitmapFactory.decodeByteArray(bytes,0,bytes.size,options)
        if(options.outWidth<=0 || options.outHeight<=0) return null
        options.inSampleSize=1
        while(options.outWidth/options.inSampleSize>maxDimension || options.outHeight/options.inSampleSize>maxDimension) options.inSampleSize*=2
        options.inJustDecodeBounds=false
        val bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.size,options) ?: return null
        val orientation=runCatching {ExifInterface(ByteArrayInputStream(bytes)).getAttributeInt(ExifInterface.TAG_ORIENTATION,1)}.getOrDefault(1)
        val matrix=Matrix().apply {when(orientation) {
            2 -> setScale(-1f,1f);3 -> setRotate(180f);4 -> setScale(1f,-1f)
            5 -> {setRotate(90f);postScale(-1f,1f)};6 -> setRotate(90f)
            7 -> {setRotate(-90f);postScale(-1f,1f)};8 -> setRotate(-90f)
        }}
        if(matrix.isIdentity) return bitmap
        return Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,matrix,true).also {if(it!==bitmap) bitmap.recycle()}
    }
}
