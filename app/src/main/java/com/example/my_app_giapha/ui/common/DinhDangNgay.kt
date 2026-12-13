package com.example.my_app_giapha.ui.common

import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor

private val NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm")

/** Ngày theo kiểu Việt Nam, ví dụ 05/12/2026. Dùng cho LocalDate và LocalDateTime. */
fun TemporalAccessor.dinhDangNgay(): String = NGAY.format(this)

/** Ngày và giờ, ví dụ 05/12/2026, 14:30. Dùng cho LocalDateTime. */
fun TemporalAccessor.dinhDangNgayGio(): String = NGAY_GIO.format(this)
