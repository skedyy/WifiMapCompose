package com.skedtz.wifimap

import android.graphics.Bitmap
import android.util.Log
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class QRProvider {
    fun requestQRCode(name:String,pass:String): Bitmap? {
        if(pass==""){
            Log.d("QRProvider", "Pass Null")
            val qrContent = "WIFI:S:$name;T:nopass;;"
            val encoder = BarcodeEncoder()
            val qrBitmap = encoder.encodeBitmap(qrContent, BarcodeFormat.QR_CODE, 500, 500, mapOf(
                com.google.zxing.EncodeHintType.MARGIN to 1,
                com.google.zxing.EncodeHintType.CHARACTER_SET to "UTF-8"
            ))
            return qrBitmap
        }
        val qrContent = "WIFI:S:$name;T:WPA;P:$pass;;"
        val encoder = BarcodeEncoder()
        val qrBitmap = encoder.encodeBitmap(qrContent, BarcodeFormat.QR_CODE, 500, 500, mapOf(
            com.google.zxing.EncodeHintType.MARGIN to 1,
            com.google.zxing.EncodeHintType.CHARACTER_SET to "UTF-8"
        ))
        return qrBitmap
    }
}