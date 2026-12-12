package com.example.my_app_giapha.ui.common

import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.my_app_giapha.R

fun TextView.datNhanVaiTro(role: String) {
    val (label, bg, fg, stroke) = when (role) {
        "Admin" -> ThongSoNhan("Admin", R.color.brown_primary, R.color.white, null)
        "QuanLy" -> ThongSoNhan("Quản lý", R.color.peach, R.color.brown_pressed, null)
        "ThanhVien" -> ThongSoNhan("Thành viên", R.color.green_light, R.color.green_dark, null)
        "ThanhVienHo" -> ThongSoNhan("Thành viên hờ", R.color.surface, R.color.brown_primary, R.color.brown_primary)
        else -> ThongSoNhan("Khách tạm", R.color.peach_light, R.color.text_secondary, null)
    }
    text = label
    ganNhan(bg, fg, stroke)
}

/** Nhãn "Đã bị chặn" (thành viên bị chặn trong không gian) hoặc "Đã khóa" (AdminApp). */
fun TextView.datNhanBiChan(label: String = "Đã bị chặn") {
    text = label
    isAllCaps = false
    ganNhan(R.color.peach_light, R.color.danger, null)
}

private data class ThongSoNhan(val label: String, val bg: Int, val fg: Int, val stroke: Int?)

private fun TextView.ganNhan(bgRes: Int, fgRes: Int, strokeRes: Int?) {
    val d = resources.displayMetrics.density
    background = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = 100 * d
        setColor(ContextCompat.getColor(context, bgRes))
        if (strokeRes != null) setStroke((1 * d).toInt(), ContextCompat.getColor(context, strokeRes))
    }
    setTextColor(ContextCompat.getColor(context, fgRes))
}