package com.example.my_app_giapha.ui.auth

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.LoiApp
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityRegisterBinding
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeHeThong
import com.example.my_app_giapha.ui.common.ganDinhDangSdt
import com.example.my_app_giapha.ui.common.dinhDangSdt
import com.example.my_app_giapha.ui.common.sdtHopLe
import com.example.my_app_giapha.ui.common.datThanhTrangThaiSang
import kotlinx.coroutines.launch

/** GD-01 — Đăng ký bằng tên hiển thị + SĐT + OTP. Xong thì tự đăng nhập. */
class RegisterActivity : AppCompatActivity() {

    private lateinit var b: ActivityRegisterBinding
    private lateinit var otp: OtpBlock
    private val kho get() = DichVu.kho
    private var phone = ""

    private val name get() = b.etName.text.toString().trim()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.root.lotLeHeThong()
        datThanhTrangThaiSang(true)

        otp = OtpBlock(b.otpBlock)
        otp.onChanged = { b.btnConfirm.isEnabled = otp.isFull }
        otp.onResend = {
            val soDt = phone
            lifecycleScope.launch {
                when (val r = kho.guiMaDangKy(soDt)) {
                    is Kq.Loi -> if (soDt == phone) showPhoneError(r.thongBao)
                    is Kq.Ok -> if (soDt == phone) {
                        showPhoneError(null)
                        otp.show(dinhDangSdt(soDt))
                        hienTinNhanOtp(soDt, otp)
                    }
                }
            }
        }

        b.etName.doAfterTextChanged {
            showNameError(false)
            updateSendEnabled()
        }
        b.etName.setOnFocusChangeListener { _, focused ->
            if (!focused && name.isEmpty()) showNameError(true)
        }

        b.phoneInput.etPhone.ganDinhDangSdt { digits ->
            phone = digits
            showPhoneError(null)
            if (otp.isVisible) resetOtp()          // đổi số thì phải gửi mã lại
            updateSendEnabled()
        }

        b.btnSend.setOnClickListener {
            val soDt = phone
            b.btnSend.isEnabled = false                   // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                val r = kho.guiMaDangKy(soDt)
                if (soDt != phone) return@launch          // đã đổi số trong lúc chờ: bỏ kết quả cũ
                updateSendEnabled()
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
                when (val r = kho.dangKy(name, phone, otp.code)) {
                    is Kq.Loi -> {
                        b.btnConfirm.isEnabled = otp.isFull
                        when (r.loi) {
                            LoiApp.OTP_SAI -> otp.showError(r.thongBao)
                            LoiApp.DU_LIEU_KHONG_HOP_LE, LoiApp.DA_TON_TAI -> showPhoneError(r.thongBao)
                            else -> showPhoneError(r.thongBao)
                        }
                    }
                    is Kq.Ok -> Routes.sauDangNhap(this@RegisterActivity, r.giaTri)
                }
            }
        }

        b.tvGoLogin.setOnClickListener { finish() }   // GD-02 nằm ngay dưới trong ngăn xếp
    }

    private fun updateSendEnabled() {
        b.btnSend.isEnabled = name.isNotEmpty() && sdtHopLe(phone)
    }

    private fun resetOtp() {
        otp.hide()
        b.btnConfirm.visibility = View.GONE
        b.btnSend.visibility = View.VISIBLE
    }

    private fun showNameError(on: Boolean) {
        b.etName.isActivated = on
        b.tvNameError.visibility = if (on) View.VISIBLE else View.GONE
    }

    /** message = null: xóa lỗi. */
    private fun showPhoneError(message: String?) {
        b.phoneInput.root.isActivated = message != null
        b.tvPhoneError.text = message
        b.tvPhoneError.visibility = if (message != null) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        otp.destroy()
        super.onDestroy()
    }
}