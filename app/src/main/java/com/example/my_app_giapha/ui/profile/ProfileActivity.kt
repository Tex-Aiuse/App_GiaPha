package com.example.my_app_giapha.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.LoiApp
import com.example.my_app_giapha.databinding.ActivityProfileBinding
import com.example.my_app_giapha.model.TaiKhoan
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.chuCaiDau
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.hienHopXacNhan
import com.example.my_app_giapha.ui.common.dinhDangNgay
import com.example.my_app_giapha.ui.common.baoLoi
import com.example.my_app_giapha.ui.common.dinhDangNgayGio
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/** GD-04 — Hồ sơ cá nhân: sửa Tên hiển thị và Email; SĐT chỉ đọc. */
class ProfileActivity : AppCompatActivity() {

    private lateinit var b: ActivityProfileBinding
    private val kho get() = DichVu.kho

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.appBar.datTieuDe(this, "Hồ sơ cá nhân")
        b.scroll.lotLeDay()

        val tk = kho.taiKhoanHienTai() ?: return Routes.dangXuat(this)
        bind(tk)

        b.etName.doAfterTextChanged { setError(b.etName, b.tvNameError, null) }
        b.etEmail.doAfterTextChanged { setError(b.etEmail, b.tvEmailError, null) }
        b.btnSave.setOnClickListener { save() }
        b.btnLogout.setOnClickListener {
            hienHopXacNhan(
                "Đăng xuất?", "Bạn sẽ cần đăng nhập lại bằng mã OTP.", "Đăng xuất", destructive = false
            ) { Routes.dangXuat(this) }
        }
    }

    private fun bind(tk: TaiKhoan) {
        b.tvAvatar.text = chuCaiDau(tk.tenHienThi)
        b.etName.setText(tk.tenHienThi)
        b.etEmail.setText(tk.email.orEmpty())
        // "0912345678" -> "+84 912 345 678"
        b.tvPhone.text = "+84 " + tk.sdt.drop(1).chunked(3).joinToString(" ")
        b.tvCreated.text = tk.ngayTao.dinhDangNgay()
        b.tvLastLogin.text =
            tk.lanDangNhapCuoi?.dinhDangNgayGio() ?: "—"
    }

    private fun save() {
        val name = b.etName.text.toString()
        val email = b.etEmail.text.toString()
        b.btnSave.isEnabled = false                       // chống bấm đúp trong lúc chờ
        lifecycleScope.launch {
            val r = kho.capNhatHoSo(name, email)
            b.btnSave.isEnabled = true
            when (r) {
                is Kq.Loi -> when {
                    r.loi != LoiApp.DU_LIEU_KHONG_HOP_LE -> b.root.baoLoi(r.thongBao)
                    name.isBlank() -> setError(b.etName, b.tvNameError, r.thongBao)
                    else -> setError(b.etEmail, b.tvEmailError, r.thongBao)
                }
                is Kq.Ok -> {
                    bind(r.giaTri)
                    currentFocus?.clearFocus()
                    WindowCompat.getInsetsController(window, b.root).hide(WindowInsetsCompat.Type.ime())
                    Snackbar.make(b.root, "Đã cập nhật", Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setError(et: EditText, tv: TextView, message: String?) {
        et.isActivated = message != null
        tv.text = message
        tv.visibility = if (message != null) View.VISIBLE else View.GONE
    }
}