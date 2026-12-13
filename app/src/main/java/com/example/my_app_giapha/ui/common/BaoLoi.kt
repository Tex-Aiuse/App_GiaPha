package com.example.my_app_giapha.ui.common

import android.view.View
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar

/** Thanh thông báo lỗi dài ở đáy màn hình, dùng khi một thao tác thất bại. */
fun View.baoLoi(thongBao: String) {
    Snackbar.make(this, thongBao, Snackbar.LENGTH_LONG).show()
}

/** Dòng chữ lỗi trong hộp thoại hoặc dưới ô nhập: đặt nội dung rồi hiện lên. */
fun TextView.hienChuLoi(thongBao: String) {
    text = thongBao
    visibility = View.VISIBLE
}
