package com.example.my_app_giapha.ui.space

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.DanhSachThanhVien
import com.example.my_app_giapha.data.DongThanhVien
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityMemberListBinding
import com.example.my_app_giapha.databinding.ItemMemberBinding
import com.example.my_app_giapha.model.ThanVienTrongKGian
import com.example.my_app_giapha.model.VaiTro
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.canLeDay
import com.example.my_app_giapha.ui.common.hienCuaO
import com.example.my_app_giapha.ui.common.khongDau
import com.example.my_app_giapha.ui.common.datNutHanhDong
import com.example.my_app_giapha.ui.common.datNhanBiChan
import com.example.my_app_giapha.ui.common.datNhanVaiTro
import com.example.my_app_giapha.ui.common.datTieuDe
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * GD-14 — Danh sách thành viên của không gian. Mọi vai trò xem được, nội dung giống nhau.
 * Chỉ Admin thấy biểu tượng Quản lý vai trò (GD-19). Admin, Quản lý thấy nút Mời (GD-15) và nút Gán Ô (GD-17).
 * Tải lại mỗi lần hiện lại, để thấy thay đổi sau khi quay về từ các màn trên.
 */
class MemberListActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KHONG_GIAN = "idKhongGian"
    }

    private lateinit var b: ActivityMemberListBinding
    private val kho get() = DichVu.kho
    private var idKhongGian = 0
    private var daCoDuLieu = false
    private var jobTai: Job? = null

    private var tatCa: List<DongThanhVien> = emptyList()
    private var toi: ThanVienTrongKGian? = null
    private var vaiTroLoc: VaiTro? = null          // null = Tất cả
    private val chips = mutableListOf<Pair<TextView, VaiTro?>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMemberListBinding.inflate(layoutInflater)
        setContentView(b.root)
        idKhongGian = intent.getIntExtra(EXTRA_ID_KHONG_GIAN, 0)

        b.appBar.datTieuDe(this, "Thành viên")
        b.scroll.lotLeDay()
        b.fab.canLeDay()
        b.fab.setOnClickListener { Routes.moMoiThanhVien(this, idKhongGian) }

        taoChip()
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
        jobTai?.cancel()                              // onResume liên tiếp, bấm Thử lại: chỉ giữ lần tải mới nhất
        jobTai = lifecycleScope.launch {
            when (val r = kho.danhSachThanhVien(idKhongGian)) {
                is Kq.Loi -> {
                    daCoDuLieu = false
                    b.fab.visibility = View.GONE
                    b.stateView.showError(r.thongBao) { tai() }
                }
                is Kq.Ok -> hien(r.giaTri)
            }
        }
    }

    private fun hien(d: DanhSachThanhVien) {
        daCoDuLieu = true
        b.stateView.hide()
        toi = d.toi
        tatCa = d.thanhVien
        b.appBar.tvSubtitle.text = d.khongGian.tenKhongGian
        b.appBar.tvSubtitle.visibility = View.VISIBLE
        if (d.toi.vaiTro == VaiTro.ADMIN) {
            b.appBar.datNutHanhDong(this, R.drawable.bieutuong_quan_ly_tai_khoan, "Quản lý vai trò và chặn thành viên") {
                Routes.moQuanLyVaiTro(this, idKhongGian)
            }
        } else {
            b.appBar.actionContainer.removeAllViews()
        }
        b.fab.visibility = if (d.toi.vaiTro.laQuanTri) View.VISIBLE else View.GONE
        ve()
    }

    // ------------------------------------------------------------------ chip lọc vai trò

    private fun taoChip() {
        val d = resources.displayMetrics.density
        val font = ResourcesCompat.getFont(this, R.font.be_vietnam_pro_semibold)
        (listOf<VaiTro?>(null) + VaiTro.entries).forEach { vt ->
            val tv = TextView(this).apply {
                text = vt?.nhan ?: "Tất cả"
                textSize = 14f
                typeface = font
                gravity = Gravity.CENTER
                setPadding((16 * d).toInt(), 0, (16 * d).toInt(), 0)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, (40 * d).toInt()
                ).apply { marginEnd = (8 * d).toInt() }
                setOnClickListener { vaiTroLoc = vt; capNhatChip(); ve() }
            }
            chips.add(tv to vt)
            b.chips.addView(tv)
        }
        capNhatChip()
    }

    private fun capNhatChip() {
        val d = resources.displayMetrics.density
        for ((tv, vt) in chips) {
            val chon = vt == vaiTroLoc
            tv.background = GradientDrawable().apply {
                cornerRadius = 100 * d
                setColor(getColor(if (chon) R.color.nau_chinh else R.color.be_mat))
                setStroke((1 * d).toInt(), getColor(R.color.nau_chinh))
            }
            tv.setTextColor(getColor(if (chon) R.color.trang else R.color.nau_chinh))
        }
    }

    // ------------------------------------------------------------------ danh sách

    private fun ve() {
        if (!daCoDuLieu) return
        val q = khongDau(b.etSearch.text.toString().trim())
        val loc = tatCa.filter {
            (vaiTroLoc == null || it.vaiTro == vaiTroLoc) &&
                    (q.isEmpty() || khongDau(it.tenHienThi).contains(q, ignoreCase = true))
        }
        b.list.removeAllViews()
        b.emptyBox.visibility = if (loc.isEmpty()) View.VISIBLE else View.GONE
        loc.forEach { b.list.addView(dong(it)) }
    }

    private fun dong(m: DongThanhVien): View {
        val r = ItemMemberBinding.inflate(layoutInflater, b.list, false)
        val quanTri = toi?.vaiTro?.laQuanTri == true

        r.avatar.hienCuaO(m.anhO, m.tenHienThi)
        r.tvName.text = m.tenHienThi
        r.tvRole.datNhanVaiTro(m.vaiTro.db)
        if (m.hoTenO != null) {
            r.tvSub.text = "Ứng với: ${m.hoTenO}"
            r.tvSub.visibility = View.VISIBLE
        }

        when {
            // Bị chặn: dòng mờ, chỉ có nhãn đỏ, không có thao tác nào
            m.biChan -> {
                r.root.alpha = 0.5f
                r.tvBlocked.datNhanBiChan()
                r.tvBlocked.visibility = View.VISIBLE
            }
            // Thành viên hờ chưa có Ô: Admin, Quản lý thấy nút Gán Ô
            quanTri && m.vaiTro == VaiTro.THANH_VIEN_HO && m.idO == null -> {
                r.btnAssign.visibility = View.VISIBLE
                r.btnAssign.setOnClickListener { Routes.moGanO(this, idKhongGian, m.idTaiKhoan) }
            }
            // Đã gán Ô: bấm để xem Ô đó (GD-08)
            m.idO != null -> {
                r.ivChevron.visibility = View.VISIBLE
                r.root.setOnClickListener { Routes.moChiTietO(this, idKhongGian, m.idO) }
            }
        }
        return r.root
    }
}