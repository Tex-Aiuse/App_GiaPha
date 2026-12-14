package com.example.my_app_giapha.ui.person

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.core.widget.doAfterTextChanged
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityBioEditBinding
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.datChuHanhDong
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.hienHopXacNhan
import com.example.my_app_giapha.ui.common.baoLoi
import java.text.NumberFormat
import java.util.Locale

/**
 * GD-09b — Viết mới hoặc sửa tiểu sử (Admin, Quản lý).
 * Chế độ Sửa khi Ô đã có tiểu sử. "Lưu" chỉ sáng khi có nội dung và khác bản gốc.
 * Thoát khi đã gõ dở thì hỏi "Bỏ qua thay đổi?".
 */
class BioEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KHONG_GIAN = "idKhongGian"
        const val EXTRA_ID_O = "idO"
    }

    private lateinit var b: ActivityBioEditBinding
    private lateinit var btnSave: TextView
    private val kho get() = DichVu.kho
    private var idKhongGian = 0
    private var idO = 0
    private var goc = ""          // nội dung lúc mở màn; rỗng = chế độ Viết mới

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        idKhongGian = intent.getIntExtra(EXTRA_ID_KHONG_GIAN, 0)
        idO = intent.getIntExtra(EXTRA_ID_O, 0)

        b = ActivityBioEditBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.appBar.datTieuDe(this, "Tiểu sử")          // tiêu đề "Viết"/"Sửa" đặt sau khi tải xong (xem nap)
        btnSave = b.appBar.datChuHanhDong(this, "Lưu") { luu() }
        b.content.lotLeDay()

        b.etBio.isEnabled = false                     // chờ kiểm tra quyền và nạp tiểu sử xong mới cho gõ
        b.etBio.doAfterTextChanged { capNhat() }
        capNhat()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!coThayDoi()) { thoat(this); return }
                hienHopXacNhan(
                    title = "Bỏ qua thay đổi?",
                    message = "Nội dung bạn đang viết sẽ không được lưu.",
                    confirmText = "Bỏ qua",
                    cancelText = "Tiếp tục viết",
                    showIcon = false
                ) { thoat(this) }
            }
        })
        nap()
    }

    /** Kiểm tra quyền rồi nạp tiểu sử hiện có (nếu có) vào ô soạn. */
    private fun nap() {
        lifecycleScope.launch {
            if (kho.vaiTroCuaToi(idKhongGian)?.vaiTro?.laQuanTri != true) {
                finish()
                return@launch
            }
            when (val r = kho.tieuSuVaBinhLuan(idO)) {
                is Kq.Loi -> {
                    Toast.makeText(this@BioEditActivity, r.thongBao, Toast.LENGTH_LONG).show()
                    finish()
                }
                is Kq.Ok -> {
                    goc = r.giaTri.tieuSu?.noiDung.orEmpty()
                    b.appBar.tvTitle.text = if (goc.isEmpty()) "Viết tiểu sử" else "Sửa tiểu sử"
                    b.etBio.isEnabled = true
                    b.etBio.setText(goc)
                    b.etBio.requestFocus()
                    b.etBio.setSelection(b.etBio.text.length)
                }
            }
        }
    }

    private fun thoat(cb: OnBackPressedCallback) {
        cb.isEnabled = false
        onBackPressedDispatcher.onBackPressed()
    }

    private fun noiDung() = b.etBio.text.toString().trim()

    private fun coThayDoi() = noiDung() != goc.trim()

    private fun capNhat() {
        val ok = noiDung().isNotEmpty() && coThayDoi()
        btnSave.isEnabled = ok
        btnSave.alpha = if (ok) 1f else 0.5f
        val so = NumberFormat.getIntegerInstance(Locale("vi", "VN")).format(b.etBio.text.length)
        b.tvCount.text = "$so ký tự"
    }

    private fun luu() {
        btnSave.isEnabled = false            // tránh bấm hai lần khi đang lưu
        btnSave.alpha = 0.5f
        val nd = noiDung()
        lifecycleScope.launch {
            when (val r = kho.luuTieuSu(idO, nd)) {
                is Kq.Loi -> {
                    b.root.baoLoi(r.thongBao)
                    capNhat()
                }
                is Kq.Ok -> {
                    Toast.makeText(this@BioEditActivity, "Đã lưu tiểu sử", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
