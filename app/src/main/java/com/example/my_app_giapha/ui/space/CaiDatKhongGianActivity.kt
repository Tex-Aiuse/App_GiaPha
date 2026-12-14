package com.example.my_app_giapha.ui.space

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityCaiDatKhongGianBinding
import com.example.my_app_giapha.model.VaiTro
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.hienHopXacNhan
import com.example.my_app_giapha.ui.common.baoLoi
import kotlinx.coroutines.launch

/**
 * GD-18 — Cài đặt Không gian. Chỉ Admin (Quản lý không vào được).
 * Ba việc: đổi tên (nút Lưu riêng), bật/tắt chế độ riêng tư (bật thì hỏi xác nhận, tắt thì làm luôn),
 * xóa không gian (hỏi xác nhận, xong về GD-03).
 * Quay lại GD-06 thì GD-06 tự tải lại ở onResume nên thấy tên mới và biểu tượng riêng tư.
 */
class CaiDatKhongGianActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KHONG_GIAN = "idKhongGian"
    }

    private lateinit var b: ActivityCaiDatKhongGianBinding
    private val kho get() = DichVu.kho

    private var idKhongGian = 0
    private var tenGoc = ""                 // tên đã lưu của không gian
    private var ban = false                 // đang lưu / đổi riêng tư / xóa: khóa mọi thao tác
    private var datLaiCongTac = false       // true khi code tự đặt lại công tắc, không phải người dùng gạt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        idKhongGian = intent.getIntExtra(EXTRA_ID_KHONG_GIAN, 0)

        b = ActivityCaiDatKhongGianBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.appBar.datTieuDe(this, "Cài đặt không gian")
        b.scroll.lotLeDay()

        // Công tắc: xanh vừa khi bật, xám khi tắt (cùng kiểu công tắc "Còn sống" ở GD-07)
        b.swPrivate.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(getColor(R.color.xanh_vua), getColor(R.color.vien_mac_dinh))
        )

        b.etName.doAfterTextChanged {
            b.etName.isActivated = false
            b.tvNameError.visibility = View.GONE
            capNhatNutLuu()
        }
        b.btnSave.setOnClickListener { luuTen() }
        b.swPrivate.setOnCheckedChangeListener { _, bat ->
            if (datLaiCongTac) return@setOnCheckedChangeListener
            if (bat) hoiBatRiengTu() else doiRiengTu(false)
        }
        b.btnDelete.setOnClickListener { hoiXoa() }

        tai()
    }

    // ------------------------------------------------------------------ tải

    /** Kiểm tra quyền Admin rồi nạp tên và chế độ riêng tư. Chưa nạp xong thì khóa mọi thao tác. */
    private fun tai() {
        b.stateView.showLoading()
        datBan(true)
        lifecycleScope.launch {
            if (kho.vaiTroCuaToi(idKhongGian)?.vaiTro != VaiTro.ADMIN) {
                finish()
                return@launch
            }
            when (val r = kho.danhSachKhongGian()) {
                is Kq.Loi -> b.stateView.showError(r.thongBao) { tai() }
                is Kq.Ok -> {
                    val kg = r.giaTri.firstOrNull { it.khongGian.idKhongGian == idKhongGian }?.khongGian
                    if (kg == null) {
                        Toast.makeText(this@CaiDatKhongGianActivity, "Không tìm thấy không gian này", Toast.LENGTH_LONG).show()
                        finish()
                        return@launch
                    }
                    b.stateView.hide()
                    tenGoc = kg.tenKhongGian
                    b.etName.setText(tenGoc)
                    datCongTac(kg.cheDoRiengTu)
                    datBan(false)
                }
            }
        }
    }

    // ------------------------------------------------------------------ đổi tên

    private fun capNhatNutLuu() {
        b.btnSave.isEnabled = !ban && b.etName.text.toString().trim() != tenGoc
    }

    private fun luuTen() {
        val ten = b.etName.text.toString().trim()
        if (ten.isEmpty()) {
            b.etName.isActivated = true
            b.tvNameError.visibility = View.VISIBLE
            return
        }
        datBan(true)
        b.btnSave.text = "Đang lưu..."
        lifecycleScope.launch {
            when (val r = kho.doiTenKhongGian(idKhongGian, ten)) {
                is Kq.Ok -> {
                    tenGoc = r.giaTri.tenKhongGian
                    b.etName.setText(tenGoc)
                    b.etName.clearFocus()
                    Toast.makeText(this@CaiDatKhongGianActivity, "Đã lưu tên không gian", Toast.LENGTH_SHORT).show()
                }
                is Kq.Loi -> b.root.baoLoi(r.thongBao)
            }
            b.btnSave.text = "Lưu"
            datBan(false)
        }
    }

    // ------------------------------------------------------------------ chế độ riêng tư

    /** Bật: hỏi xác nhận (ảnh hưởng ngay tới khách đang xem). Hủy hoặc đóng hộp thoại thì gạt công tắc về tắt. */
    private fun hoiBatRiengTu() {
        hienHopXacNhan(
            title = "Bật chế độ riêng tư?",
            message = "Không ai tạo hoặc dùng được mã mời cho khách — kể cả mã đã tạo trước đó. " +
                    "Khách đang xem tạm sẽ bị ngắt truy cập ngay lập tức.",
            confirmText = "Xác nhận",
            destructive = false,
            showIcon = true,
            iconRes = R.drawable.bieutuong_khoa,
            onCancel = { datCongTac(false) }
        ) { doiRiengTu(true) }
    }

    private fun doiRiengTu(bat: Boolean) {
        datBan(true)
        lifecycleScope.launch {
            when (val r = kho.datRiengTu(idKhongGian, bat)) {
                is Kq.Ok -> Toast.makeText(
                    this@CaiDatKhongGianActivity,
                    if (bat) "Đã bật chế độ riêng tư" else "Đã tắt chế độ riêng tư",
                    Toast.LENGTH_SHORT
                ).show()
                is Kq.Loi -> {
                    datCongTac(!bat)     // không đổi được: trả công tắc về như cũ
                    b.root.baoLoi(r.thongBao)
                }
            }
            datBan(false)
        }
    }

    /** Đặt công tắc bằng code mà không kích hoạt xử lý "người dùng gạt". */
    private fun datCongTac(bat: Boolean) {
        datLaiCongTac = true
        b.swPrivate.isChecked = bat
        datLaiCongTac = false
    }

    // ------------------------------------------------------------------ xóa không gian

    private fun hoiXoa() {
        hienHopXacNhan(
            title = "Xóa $tenGoc?",
            message = "Toàn bộ dữ liệu — thành viên, cây gia phả, tiểu sử, bình luận — sẽ bị xóa vĩnh viễn. " +
                    "Hành động này không thể hoàn tác.",
            confirmText = "Xóa",
            destructive = true
        ) { xoa() }
    }

    private fun xoa() {
        datBan(true)
        b.btnDelete.text = "Đang xóa..."
        lifecycleScope.launch {
            when (val r = kho.xoaKhongGian(idKhongGian)) {
                is Kq.Ok -> {
                    Toast.makeText(this@CaiDatKhongGianActivity, "Đã xóa không gian", Toast.LENGTH_SHORT).show()
                    Routes.veDanhSachKhongGian(this@CaiDatKhongGianActivity)   // không gian không còn: về GD-03, dọn các màn cũ
                }
                is Kq.Loi -> {
                    b.btnDelete.text = "Xóa Không gian"
                    datBan(false)
                    b.root.baoLoi(r.thongBao)
                }
            }
        }
    }

    // ------------------------------------------------------------------ khóa thao tác khi đang chạy

    private fun datBan(dang: Boolean) {
        ban = dang
        b.etName.isEnabled = !dang
        b.swPrivate.isEnabled = !dang
        b.btnDelete.isEnabled = !dang
        capNhatNutLuu()
    }
}
