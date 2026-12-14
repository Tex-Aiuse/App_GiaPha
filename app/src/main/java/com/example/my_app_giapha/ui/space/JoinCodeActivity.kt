package com.example.my_app_giapha.ui.space

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityJoinCodeBinding
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.datTieuDe
import kotlinx.coroutines.launch

/** GD-05 — Nhập mã lời mời để xem tạm một không gian (Khách tạm). */
class JoinCodeActivity : AppCompatActivity() {

    private lateinit var b: ActivityJoinCodeBinding
    private val kho get() = DichVu.kho

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityJoinCodeBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.appBar.datTieuDe(this, "Nhập mã lời mời")
        b.root.lotLeDay()

        b.etCode.doAfterTextChanged {
            b.btnConfirm.isEnabled = !it.isNullOrBlank()
            showError(null)
        }
        b.btnConfirm.setOnClickListener {
            val ma = b.etCode.text.toString()
            b.btnConfirm.isEnabled = false                // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                when (val r = kho.vaoBangMa(ma)) {
                    is Kq.Loi -> {
                        if (ma != b.etCode.text.toString()) return@launch   // đã sửa mã trong lúc chờ: bỏ kết quả cũ
                        b.btnConfirm.isEnabled = ma.isNotBlank()
                        showError(r.thongBao)
                    }
                    is Kq.Ok -> {
                        Routes.moKhongGian(this@JoinCodeActivity, r.giaTri.idKhongGian)
                        finish()   // Back từ cây quay về GD-03, không quay lại màn này
                    }
                }
            }
        }
    }

    private fun showError(message: String?) {
        b.etCode.isActivated = message != null
        b.tvError.text = message
        b.tvError.visibility = if (message != null) View.VISIBLE else View.GONE
    }
}