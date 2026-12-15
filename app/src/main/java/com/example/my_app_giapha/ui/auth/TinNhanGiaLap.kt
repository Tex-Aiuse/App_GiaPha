package com.example.my_app_giapha.ui.auth

import androidx.appcompat.app.AppCompatActivity
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.ui.common.hienHopXacNhan

/**
 * OTP "SMS giả lập": app không gửi SMS thật, mã do Supabase sinh được lấy về và hiện như một tin nhắn mới.
 * Gọi ngay sau khi gửi mã thành công (cả lần đầu lẫn "Gửi lại mã"). Không có mã (số thử, hết hạn, mất kết nối...) thì không hiện gì.
 * Hạn chế đã chấp nhận (ghi trong báo cáo): ai biết số điện thoại cũng lấy được mã, chỉ dùng cho đồ án.
 */
suspend fun AppCompatActivity.hienTinNhanOtp(sdt: String, otp: OtpBlock) {
    val ma = DichVu.kho.layMaOtpGiaLap(sdt) ?: return
    if (isFinishing || isDestroyed) return
    hienHopXacNhan(
        title = "Tin nhắn mới",
        message = "GiaPha: Mã xác thực của bạn là $ma. Không chia sẻ mã này cho bất kỳ ai.",
        confirmText = "Điền mã",
        cancelText = "Đóng",
        destructive = false,
        showIcon = false
    ) { otp.dienMa(ma) }
}
