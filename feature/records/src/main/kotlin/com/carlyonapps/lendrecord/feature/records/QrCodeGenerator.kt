package com.carlyonapps.lendrecord.feature.records

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/** Part 14 — the custom `lendrecord://record/<id>` scheme a QR code points to.
 * The matching intent-filter lives on MainActivity in AndroidManifest.xml;
 * any QR scanner (including a phone's own camera app) recognises this as a
 * link and offers to open LendRecord straight to that record. There's no
 * server behind this — it only ever resolves on the device that already
 * holds that record. */
fun deepLinkUriFor(recordId: String): String = "lendrecord://record/$recordId"

/** Renders a QR code as a plain black/white [Bitmap] using ZXing's encoder —
 * a pure-Java, dependency-light library rather than a hand-rolled encoder
 * (see the comment on the zxing-core entry in libs.versions.toml for why). */
object QrCodeGenerator {
    fun generate(content: String, sizePx: Int): Bitmap {
        val hints = mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 1)
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        return bitmap
    }
}
