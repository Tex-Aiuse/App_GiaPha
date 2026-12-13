package com.example.my_app_giapha.ui.common

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.my_app_giapha.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor

private val NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm")

/** Ngày theo kiểu Việt Nam, ví dụ 05/12/2026. Dùng cho LocalDate và LocalDateTime. */
fun TemporalAccessor.dinhDangNgay(): String = NGAY.format(this)

/** Ngày và giờ, ví dụ 05/12/2026, 14:30. Dùng cho LocalDateTime. */
fun TemporalAccessor.dinhDangNgayGio(): String = NGAY_GIO.format(this)

/** Đặt ngày vào một ô chọn ngày: có ngày thì chữ chính, chưa có thì hiện gợi ý bằng chữ xám. */
fun TextView.datNgay(ngay: LocalDate?, goiY: String = "") {
    if (ngay == null) {
        text = goiY
        setTextColor(ContextCompat.getColor(context, R.color.chu_goi_y))
    } else {
        text = ngay.dinhDangNgay()
        setTextColor(ContextCompat.getColor(context, R.color.chu_chinh))
    }
}
