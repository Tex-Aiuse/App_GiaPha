package com.example.my_app_giapha.ui.auth

import android.os.Bundle
import android.view.View
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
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
import com.example.my_app_giapha.data.supabase.SupabaseKetNoi

/** GD-02 — Đăng nhập bằng SĐT + OTP. */
class LoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityLoginBinding
    private lateinit var otp: OtpBlock
    private val repo get() = DichVu.repository
    private var phone = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.root.lotLeHeThong()
        datThanhTrangThaiSang(true)
        SupabaseKetNoi.thu(this)      // SB5 tạm, bỏ ở SB7

        otp = OtpBlock(b.otpBlock)
        otp.onChanged = { b.btnConfirm.isEnabled = otp.isFull }
        otp.onResend = {
            if (repo.guiMaDangNhap(phone).laOk) otp.show(dinhDangSdt(phone))
        }

        b.phoneInput.etPhone.ganDinhDangSdt { digits ->
            phone = digits
            showPhoneError(null)
            if (otp.isVisible) resetOtp()          // đổi số thì phải gửi mã lại
            b.btnSend.isEnabled = sdtHopLe(digits)
        }

        b.btnSend.setOnClickListener {
            when (val r = repo.guiMaDangNhap(phone)) {
                is Kq.Loi -> showPhoneError(r.thongBao)
                is Kq.Ok -> {
                    b.btnSend.visibility = View.GONE
                    b.btnConfirm.visibility = View.VISIBLE
                    b.btnConfirm.isEnabled = false
                    otp.show(dinhDangSdt(phone))
                }
            }
        }

        b.btnConfirm.setOnClickListener {
            when (val r = repo.dangNhap(phone, otp.code)) {
                is Kq.Loi ->
                    if (r.loi == LoiApp.OTP_SAI) otp.showError(r.thongBao) else showPhoneError(r.thongBao)
                is Kq.Ok -> Routes.sauDangNhap(this, r.giaTri)
            }
        }

        b.tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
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