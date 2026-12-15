package com.example.my_app_giapha.data.supabase

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.io.File

/** Nén ảnh JPEG trước khi tải lên: tối đa khoảng 300 KB (giảm chất lượng, rồi thu nhỏ nếu vẫn lớn). */
internal object NenAnh {
    const val TOI_DA_BYTE = 300 * 1024
    private val CHAT_LUONG = intArrayOf(85, 75, 65, 55, 45)
    private val TI_LE = floatArrayOf(1f, 0.85f, 0.7f, 0.55f, 0.4f)

    /** Trả về byte JPEG, hoặc null nếu không đọc được ảnh. */
    fun nen(tep: File): ByteArray? {
        if (!tep.exists()) return null
        if (tep.length() in 1..TOI_DA_BYTE) return tep.readBytes()
        val goc = BitmapFactory.decodeFile(tep.absolutePath) ?: return null
        var ket: ByteArray? = null
        for (ti in TI_LE) {
            val bm = if (ti < 1f)
                Bitmap.createScaledBitmap(goc, (goc.width * ti).toInt().coerceAtLeast(1), (goc.height * ti).toInt().coerceAtLeast(1), true)
            else goc
            for (q in CHAT_LUONG) {
                val ra = ByteArrayOutputStream()
                bm.compress(Bitmap.CompressFormat.JPEG, q, ra)
                ket = ra.toByteArray()
                if (ket.size <= TOI_DA_BYTE) return ket
            }
        }
        return ket
    }
}
