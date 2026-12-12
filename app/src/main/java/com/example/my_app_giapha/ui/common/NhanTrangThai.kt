package com.example.my_app_giapha.ui.common

import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.my_app_giapha.R

fun TextView.datNhanVaiTro(role: String) {
    val (label, bg, fg, stroke) = when (role) {
        "Admin" -> ThongSoNhan("Admin", R.color.nau_chinh, R.color.trang, null)
        "QuanLy" -> ThongSoNhan("Quản lý", R.color.dao_nhat, R.color.nau_khi_nhan, null)
        "ThanhVien" -> ThongSoNhan("Thành viên", R.color.xanh_nhat, R.color.xanh_dam, null)
        "ThanhVienHo" -> ThongSoNhan("Thành viên hờ", R.color.be_mat, R.color.nau_chinh, R.color.nau_chinh)
        else -> ThongSoNhan("Khách tạm", R.color.dao_nhat, R.color.chu_phu, null)
    }
    text = label
    ganNhan(bg, fg, stroke)
}

/** Nhãn "Đã bị chặn" (thành viên bị chặn trong không gian) hoặc "Đã khóa" (AdminApp). */
fun TextView.datNhanBiChan(label: String = "Đã bị chặn") {
    text = label
    isAllCaps = false
    ganNhan(R.color.dao_nhat, R.color.do_nguy_hiem, null)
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