package com.example.my_app_giapha.ui.space

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.DanhSachThanhVien
import com.example.my_app_giapha.data.DongThanhVien
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityQuanLyVaiTroBinding
import com.example.my_app_giapha.databinding.DialogBlockMemberBinding
import com.example.my_app_giapha.databinding.ItemRoleMemberBinding
import com.example.my_app_giapha.model.VaiTro
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.hienCuaO
import com.example.my_app_giapha.ui.common.khongDau
import com.example.my_app_giapha.ui.common.datNhanBiChan
import com.example.my_app_giapha.ui.common.datNhanVaiTro
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.hienHopXacNhan
import com.example.my_app_giapha.ui.common.baoLoi
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * GD-19 — Quản lý vai trò và chặn thành viên. Chỉ Admin.
 * Dùng chung nguồn dữ liệu với GD-14 (danhSachThanhVien), bỏ chính Admin đang xem.
 * Mỗi dòng có hai nút riêng: cấp/hạ Quản lý và chặn/gỡ chặn.
 * Nút vai trò: "Cấp Quản lý" (Thành viên, chưa bị chặn), "Hạ xuống Thành viên" (Quản lý);
 * ẩn với Thành viên hờ, Khách tạm và với người đang bị chặn nếu là Thành viên.
 */
class QuanLyVaiTroActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KHONG_GIAN = "idKhongGian"
    }

    private lateinit var b: ActivityQuanLyVaiTroBinding
    private val kho get() = DichVu.kho
    private var idKhongGian = 0
    private var daCoDuLieu = false
    private var jobTai: Job? = null
    private var dangXuLy = false                 // đang cấp/hạ quyền, chặn, gỡ chặn: không nhận thao tác thứ hai
    private var tatCa: List<DongThanhVien> = emptyList()
    private var idDangChon: Int? = null          // dòng đang có hộp thoại mở: viền nâu

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityQuanLyVaiTroBinding.inflate(layoutInflater)
        setContentView(b.root)
        idKhongGian = intent.getIntExtra(EXTRA_ID_KHONG_GIAN, 0)

        b.appBar.datTieuDe(this, "Quản lý vai trò & chặn")
        b.scroll.lotLeDay()
        b.etSearch.doAfterTextChanged {
            b.ivClear.visibility = if (it.isNullOrEmpty()) View.GONE else View.VISIBLE
            ve()
        }
        b.ivClear.setOnClickListener { b.etSearch.setText("") }
    }

    override fun onResume() {
        super.onResume()
        tai()
    }

    private fun tai() {
        if (!daCoDuLieu) b.stateView.showLoading()
        jobTai?.cancel()                              // onResume liên tiếp, tải lại sau thao tác: chỉ giữ lần mới nhất
        jobTai = lifecycleScope.launch {
            when (val r = kho.danhSachThanhVien(idKhongGian)) {
                is Kq.Loi -> {
                    daCoDuLieu = false
                    b.stateView.showError(r.thongBao) { tai() }
                }
                is Kq.Ok -> hien(r.giaTri)
            }
        }
    }

    private fun hien(d: DanhSachThanhVien) {
        if (d.toi.vaiTro != VaiTro.ADMIN) {
            daCoDuLieu = false
            b.stateView.showError("Chỉ Admin mới vào được màn hình này") { tai() }
            return
        }
        daCoDuLieu = true
        b.stateView.hide()
        b.appBar.tvSubtitle.text = d.khongGian.tenKhongGian
        b.appBar.tvSubtitle.visibility = View.VISIBLE
        tatCa = d.thanhVien.filter { it.idTaiKhoan != d.toi.idTaiKhoan }   // không tự thao tác lên mình
        ve()
    }

    // ------------------------------------------------------------------ danh sách

    private fun ve() {
        if (!daCoDuLieu) return
        val q = khongDau(b.etSearch.text.toString().trim())
        val loc = tatCa.filter { q.isEmpty() || khongDau(it.tenHienThi).contains(q, ignoreCase = true) }
        b.list.removeAllViews()
        b.emptyBox.visibility = if (loc.isEmpty()) View.VISIBLE else View.GONE
        b.tvEmpty.text = if (tatCa.isEmpty() && q.isEmpty()) "Chưa có thành viên nào khác" else "Không tìm thấy kết quả"
        loc.forEach { b.list.addView(dong(it)) }
    }

    private fun dong(m: DongThanhVien): View {
        val r = ItemRoleMemberBinding.inflate(layoutInflater, b.list, false)
        val nau = ContextCompat.getColor(this, R.color.nau_chinh)
        val do_ = ContextCompat.getColor(this, R.color.do_nguy_hiem)

        r.avatar.hienCuaO(m.anhO, m.tenHienThi)
        r.tvName.text = m.tenHienThi
        r.tvRole.datNhanVaiTro(m.vaiTro.db)
        if (m.biChan) {
            r.root.alpha = 0.6f
            r.tvBlocked.datNhanBiChan()
            r.tvBlocked.visibility = View.VISIBLE
        }
        r.root.isSelected = m.idTaiKhoan == idDangChon

        // Nút vai trò: chỉ Thành viên và Quản lý; Thành viên bị chặn thì ẩn nút Cấp Quản lý
        val nutVaiTro = when {
            m.vaiTro == VaiTro.QUAN_LY -> "Hạ xuống Thành viên"
            m.vaiTro == VaiTro.THANH_VIEN && !m.biChan -> "Cấp Quản lý"
            else -> null
        }
        if (nutVaiTro == null) {
            r.btnRole.visibility = View.GONE
            // Chỉ còn nút chặn: kéo dài hết dòng
            (r.btnBlock.layoutParams as LinearLayout.LayoutParams).apply { width = 0; weight = 1f }
        } else {
            r.btnRole.text = nutVaiTro
            r.btnRole.setOnClickListener {
                if (m.vaiTro == VaiTro.QUAN_LY) hoiHaQuyen(m) else hoiCapQuyen(m)
            }
        }

        // Nút chặn / gỡ chặn
        if (m.biChan) {
            r.btnBlock.text = "Gỡ chặn"
            r.btnBlock.setOnClickListener { hoiGoChan(m) }
        } else {
            r.btnBlock.text = "Chặn"
            r.btnBlock.setTextColor(do_)
            r.btnBlock.strokeColor = ColorStateList.valueOf(do_)
            r.btnBlock.setOnClickListener { hopChan(m) }
        }
        if (m.biChan) r.btnBlock.setTextColor(nau)
        return r.root
    }

    // ------------------------------------------------------------------ hộp xác nhận

    private fun danhDau(m: DongThanhVien) {
        idDangChon = m.idTaiKhoan
        ve()
    }

    private fun boDanhDau() {
        if (idDangChon != null) {
            idDangChon = null
            ve()
        }
    }

    private fun hoiCapQuyen(m: DongThanhVien) {
        if (dangXuLy) return
        danhDau(m)
        hienHopXacNhan(
            title = "Cấp quyền Quản lý cho ${m.tenHienThi}?",
            message = "Người này sẽ có quyền chỉnh sửa cây, mời thành viên, nhưng không có quyền xóa Không gian hay quản lý thành viên khác.",
            destructive = false, showIcon = false,
            onCancel = { boDanhDau() }
        ) {
            xuLy("Đã cấp quyền Quản lý cho ${m.tenHienThi}") { kho.capQuanLy(idKhongGian, m.idTaiKhoan) }
        }
    }

    private fun hoiHaQuyen(m: DongThanhVien) {
        if (dangXuLy) return
        danhDau(m)
        hienHopXacNhan(
            title = "Hạ ${m.tenHienThi} xuống Thành viên?",
            message = "",
            destructive = false, showIcon = false,
            onCancel = { boDanhDau() }
        ) {
            xuLy("Đã hạ ${m.tenHienThi} xuống Thành viên") { kho.haXuongThanhVien(idKhongGian, m.idTaiKhoan) }
        }
    }

    private fun hoiGoChan(m: DongThanhVien) {
        if (dangXuLy) return
        danhDau(m)
        hienHopXacNhan(
            title = "Gỡ chặn ${m.tenHienThi}?",
            message = "",
            destructive = false, showIcon = false,
            onCancel = { boDanhDau() }
        ) {
            xuLy("Đã gỡ chặn ${m.tenHienThi}") { kho.goChan(idKhongGian, m.idTaiKhoan) }
        }
    }

    /** Hộp chặn có ô lý do (tùy chọn); nút Xác nhận luôn bật. */
    private fun hopChan(m: DongThanhVien) {
        if (dangXuLy) return
        danhDau(m)
        val d = DialogBlockMemberBinding.inflate(LayoutInflater.from(this))
        d.tvTitle.text = "Chặn ${m.tenHienThi} khỏi không gian này?"
        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        var daXacNhan = false
        d.btnCancel.setOnClickListener { dialog.dismiss() }
        d.btnConfirm.setOnClickListener {
            daXacNhan = true
            val lyDo = d.etReason.text.toString()
            dialog.dismiss()
            xuLy("Đã chặn ${m.tenHienThi}") { kho.chanThanhVien(idKhongGian, m.idTaiKhoan, lyDo) }
        }
        dialog.setOnDismissListener { if (!daXacNhan) boDanhDau() }
        dialog.show()
        val le = (24 * resources.displayMetrics.density).toInt()
        dialog.window?.apply {
            setBackgroundDrawable(InsetDrawable(ColorDrawable(Color.TRANSPARENT), le, 0, le, 0))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }

    /** Chạy một thao tác lên thành viên. Trong lúc chờ, dòng vẫn giữ viền nâu và các nút khác không nhận bấm. */
    private fun xuLy(thanhCong: String, thaoTac: suspend () -> Kq<Unit>) {
        if (dangXuLy) return
        dangXuLy = true
        lifecycleScope.launch {
            val r = thaoTac()
            dangXuLy = false
            idDangChon = null
            when (r) {
                is Kq.Loi -> {
                    ve()
                    b.root.baoLoi(r.thongBao)
                }
                is Kq.Ok -> {
                    tai()
                    Snackbar.make(b.root, thanhCong, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }
}
