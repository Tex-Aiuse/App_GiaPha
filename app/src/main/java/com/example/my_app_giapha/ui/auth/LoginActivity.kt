package com.example.my_app_giapha.ui.auth

import android.os.Bundle
import android.view.View
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.LoiApp
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityLoginBinding
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeHeThong
import com.example.my_app_giapha.ui.common.ganDinhDangSdt
import com.example.my_app_giapha.ui.common.dinhDangSdt
import com.example.my_app_giapha.ui.common.sdtHopLe
import com.example.my_app_giapha.ui.common.datThanhTrangThaiSang
import kotlinx.coroutines.launch

/** GD-02 — Đăng nhập bằng SĐT + OTP. */
class LoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityLoginBinding
    private lateinit var otp: OtpBlock
    private val kho get() = DichVu.kho
    private var phone = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.root.lotLeHeThong()
        datThanhTrangThaiSang(true)

        otp = OtpBlock(b.otpBlock)
        otp.onChanged = { b.btnConfirm.isEnabled = otp.isFull }
        otp.onResend = {
            val soDt = phone
            lifecycleScope.launch {
                when (val r = kho.guiMaDangNhap(soDt)) {
                    is Kq.Loi -> if (soDt == phone) showPhoneError(r.thongBao)
                    is Kq.Ok -> if (soDt == phone) {
                        showPhoneError(null)
                        otp.show(dinhDangSdt(soDt))
                        hienTinNhanOtp(soDt, otp)
                    }
                }
            }
        }

        b.phoneInput.etPhone.ganDinhDangSdt { digits ->
            phone = digits
            showPhoneError(null)
            if (otp.isVisible) resetOtp()          // đổi số thì phải gửi mã lại
            b.btnSend.isEnabled = sdtHopLe(digits)
        }

        b.btnSend.setOnClickListener {
            val soDt = phone
            b.btnSend.isEnabled = false                   // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                val r = kho.guiMaDangNhap(soDt)
                if (soDt != phone) return@launch          // đã đổi số trong lúc chờ: bỏ kết quả cũ
                b.btnSend.isEnabled = sdtHopLe(phone)
                when (r) {
                    is Kq.Loi -> showPhoneError(r.thongBao)
                    is Kq.Ok -> {
                        b.btnSend.visibility = View.GONE
                        b.btnConfirm.visibility = View.VISIBLE
                        b.btnConfirm.isEnabled = false
                        otp.show(dinhDangSdt(phone))
                        hienTinNhanOtp(soDt, otp)
                    }
                }
            }
        }

        b.btnConfirm.setOnClickListener {
            b.btnConfirm.isEnabled = false                // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                when (val r = kho.dangNhap(phone, otp.code)) {
                    is Kq.Loi -> {
                        b.btnConfirm.isEnabled = otp.isFull
                        if (r.loi == LoiApp.OTP_SAI) otp.showError(r.thongBao) else showPhoneError(r.thongBao)
                    }
                    is Kq.Ok -> Routes.sauDangNhap(this@LoginActivity, r.giaTri)
                }
            }
        }

        b.tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Giữ đăng nhập: còn phiên (trong 7 ngày) thì vào thẳng, không hiện form. Chờ xong mới hiện để khỏi nháy.
        b.root.visibility = View.INVISIBLE
        lifecycleScope.launch {
            when (val r = kho.khoiPhucPhien()) {
                is Kq.Ok -> {
                    val tk = r.giaTri
                    if (tk != null) {
                        Routes.sauDangNhap(this@LoginActivity, tk)
                        return@launch
                    }
                }
                is Kq.Loi -> showPhoneError(r.thongBao)    // khóa tài khoản hoặc mất mạng: báo ngay dưới ô số
            }
            b.root.visibility = View.VISIBLE
        }
    }

    private fun resetOtp() {
        otp.hide()
        b.btnConfirm.visibility = View.GONE
        b.btnSend.visibility = View.VISIBLE
    }

    /** message = null: trở về dòng gợi ý bình thường. */
    private fun showPhoneError(message: String?) {
        b.phoneInput.root.isActivated = message != null
        b.tvPhoneHint.text = message ?: "Mã OTP bảo mật sẽ gửi qua SMS"
        b.tvPhoneHint.setTextColor(
            getColor(if (message != null) R.color.do_nguy_hiem else R.color.chu_goi_y)
        )
    }

    override fun onDestroy() {
        otp.destroy()
        super.onDestroy()
    }
}