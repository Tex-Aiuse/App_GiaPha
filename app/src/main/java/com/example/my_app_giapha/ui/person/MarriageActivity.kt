package com.example.my_app_giapha.ui.person

import com.example.my_app_giapha.ui.common.hienHopChonNgay
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.DongHonNhan
import com.example.my_app_giapha.data.HonNhanCuaO
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityMarriageBinding
import com.example.my_app_giapha.databinding.DialogMarriageEditBinding
import com.example.my_app_giapha.databinding.DialogRelationAddBinding
import com.example.my_app_giapha.databinding.ItemMarriageCardBinding
import com.example.my_app_giapha.databinding.ViewPersonPickerBinding
import com.example.my_app_giapha.model.TrangThaiHonNhan
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.hienHopXacNhan
import com.google.android.material.snackbar.Snackbar
import java.time.LocalDate
import com.example.my_app_giapha.ui.common.hienCuaO
import com.example.my_app_giapha.ui.common.dinhDangNgay
import com.example.my_app_giapha.ui.common.datNgay
import com.example.my_app_giapha.ui.common.baoLoi
import com.example.my_app_giapha.ui.common.hienChuLoi

/**
 * GD-13 — Quản lý quan hệ hôn nhân của một Ô (Admin, Quản lý).
 * Danh sách theo thứ tự hôn nhân; thêm / sửa (trạng thái, ngày cưới, ngày ly hôn, thứ tự) / xóa.
 * Đổi trạng thái hay xóa hôn nhân không đụng tới quan hệ cha/mẹ–con.
 */
class MarriageActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KHONG_GIAN = "idKhongGian"
        const val EXTRA_ID_O = "idO"
    }

    private lateinit var b: ActivityMarriageBinding
    private val kho get() = DichVu.kho
    private var jobTai: Job? = null
    private var idKhongGian = 0
    private var idO = 0
    private var daCoDuLieu = false
    private var soHonNhanCuaO = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMarriageBinding.inflate(layoutInflater)
        setContentView(b.root)
        idKhongGian = intent.getIntExtra(EXTRA_ID_KHONG_GIAN, 0)
        idO = intent.getIntExtra(EXTRA_ID_O, 0)

        b.appBar.datTieuDe(this, "Quan hệ hôn nhân")
        b.scroll.lotLeDay()
        b.btnAdd.setOnClickListener { hopThem() }
    }

    override fun onResume() {
        super.onResume()
        tai()
    }

    private fun tai() {
        if (!daCoDuLieu) b.stateView.showLoading()
        jobTai?.cancel()                              // tải chồng nhau: chỉ giữ lần mới nhất
        jobTai = lifecycleScope.launch {
            when (val r = kho.honNhanCua(idO)) {
                is Kq.Loi -> {
                    daCoDuLieu = false
                    b.stateView.showError(r.thongBao) { tai() }
                }
                is Kq.Ok -> hien(r.giaTri)
            }
        }
    }

    // ------------------------------------------------------------------ hiển thị

    private fun hien(d: HonNhanCuaO) {
        daCoDuLieu = true
        b.stateView.hide()
        soHonNhanCuaO = d.ds.size
        b.appBar.tvSubtitle.text = d.o.hoTen
        b.appBar.tvSubtitle.visibility = View.VISIBLE

        b.listMarriages.removeAllViews()
        b.emptyBox.visibility = if (d.ds.isEmpty()) View.VISIBLE else View.GONE
        val nhieu = d.ds.size >= 2   // nhãn "Lần n" chỉ hiện khi có từ 2 cuộc hôn nhân
        d.ds.forEachIndexed { i, h ->
            val c = ItemMarriageCardBinding.inflate(layoutInflater, b.listMarriages, false)
            c.tvName.text = h.hoTen
            c.tvName.setTextColor(getColor(if (h.conSong) R.color.chu_chinh else R.color.chu_goi_y))
            c.avatar.hienCuaO(h.anh, h.hoTen, h.conSong)
            datTrangThai(c.tvStatus, h.trangThai)

            c.rowWedding.visibility = if (h.ngayCoi != null) View.VISIBLE else View.GONE
            c.tvWedding.text = "Ngày cưới: ${h.ngayCoi?.dinhDangNgay()}"
            val coLy = h.trangThai == TrangThaiHonNhan.DA_LY_HON && h.ngayLyHon != null
            c.rowDivorce.visibility = if (coLy) View.VISIBLE else View.GONE
            c.tvDivorce.text = "Ngày ly hôn: ${h.ngayLyHon?.dinhDangNgay()}"

            c.tvOrder.visibility = if (nhieu) View.VISIBLE else View.GONE
            c.tvOrder.text = "Lần ${h.thuTu ?: (i + 1)}"
            c.tvOrder.background = GradientDrawable().apply {
                cornerRadius = 100 * resources.displayMetrics.density
                setStroke(resources.displayMetrics.density.toInt(), getColor(R.color.nau_chinh))
            }

            c.infoBox.setOnClickListener { Routes.moChiTietO(this, idKhongGian, h.idNguoi) }
            c.btnEdit.setOnClickListener { hopSua(h) }
            c.btnDelete.setOnClickListener { hopXoa(h) }
            b.listMarriages.addView(c.root)
        }
    }

    /** Đang kết hôn: xanh nhạt; Đã ly hôn: nâu xám nhạt; Góa: xám. Không dùng đỏ. */
    private fun datTrangThai(tv: TextView, t: TrangThaiHonNhan) {
        val (nen, chu) = when (t) {
            TrangThaiHonNhan.DANG_KET_HON -> R.color.xanh_nhat to R.color.xanh_dam
            TrangThaiHonNhan.DA_LY_HON -> R.color.dao_nhat to R.color.nau_khi_nhan
            TrangThaiHonNhan.GOA -> R.color.vien_mac_dinh to R.color.chu_phu
        }
        tv.text = t.nhan
        tv.setTextColor(getColor(chu))
        tv.background = GradientDrawable().apply {
            cornerRadius = 100 * resources.displayMetrics.density
            setColor(getColor(nen))
        }
    }

    // ------------------------------------------------------------------ hộp thêm

    private fun hopThem() {
        val d = DialogRelationAddBinding.inflate(layoutInflater)
        d.tvTitle.text = "Thêm hôn nhân"

        val picker = PersonPicker(
            b = ViewPersonPickerBinding.inflate(layoutInflater, d.pickerHost, false),
            cheDoCon = false,                       // chế độ vợ/chồng: Ngày cưới + Thứ tự hôn nhân
            goiY = "Tìm kiếm theo tên...",
            scope = lifecycleScope,
            timKiem = { q ->
                when (val r = kho.timUngVienHonNhan(idO, q)) {
                    // Gợi ý thứ tự = số hôn nhân nhiều nhất của hai người + 1
                    is Kq.Ok -> r.giaTri.map { it.copy(soHonNhan = maxOf(it.soHonNhan, soHonNhanCuaO)) }
                    is Kq.Loi -> emptyList()
                }
            },
            loaiTru = { null },
            chonNgay = { hienTai, khiChon -> chonNgay(hienTai, null, khiChon) },
            khiDoi = { d.tvError.visibility = View.GONE }
        )
        d.pickerHost.addView(picker.root)   // thêm trước khi tạo hộp để bàn phím hiện được

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        d.btnCancel.setOnClickListener { dialog.dismiss() }
        d.btnConfirm.setOnClickListener {
            val chon = picker.voChong()
            if (chon == null) { picker.hienLoi(true); return@setOnClickListener }
            d.btnConfirm.isEnabled = false            // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                when (val r = kho.themHonNhan(idO, chon.idNguoiKia, chon.ngayCuoi, chon.thuTu)) {
                    is Kq.Loi -> {
                        d.btnConfirm.isEnabled = true
                        d.tvError.hienChuLoi(r.thongBao)
                    }
                    is Kq.Ok -> {
                        dialog.dismiss()
                        tai()
                        Snackbar.make(b.root, "Đã thêm hôn nhân", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
        hienHop(dialog)
    }

    // ------------------------------------------------------------------ hộp sửa

    private fun hopSua(h: DongHonNhan) {
        val d = DialogMarriageEditBinding.inflate(layoutInflater)
        val dp = resources.displayMetrics.density
        d.rowPerson.background = GradientDrawable().apply {   // hộp xám: không đổi được
            cornerRadius = 12 * dp
            setColor(getColor(R.color.dao_nhat))
            setStroke(dp.toInt(), getColor(R.color.vien_mac_dinh))
        }
        d.tvPersonName.text = h.hoTen
        d.avatarPerson.hienCuaO(h.anh, h.hoTen, h.conSong)

        var ngayCoi = h.ngayCoi
        var ngayLy = h.ngayLyHon
        var trangThai = h.trangThai
        d.etOrder.setText((h.thuTu ?: 1).toString())

        fun capNhatTrangThai() {
            d.tvStatus.text = trangThai.nhan
            d.groupDivorce.visibility = if (trangThai == TrangThaiHonNhan.DA_LY_HON) View.VISIBLE else View.GONE
            d.noteBox.visibility = if (trangThai == TrangThaiHonNhan.DANG_KET_HON) View.GONE else View.VISIBLE
        }
        d.tvWedding.datNgay(ngayCoi, "Chọn ngày (tùy chọn)")
        d.tvDivorce.datNgay(ngayLy, "Chọn ngày ly hôn")
        capNhatTrangThai()

        d.fieldWedding.setOnClickListener {
            chonNgay(ngayCoi, null) { n -> ngayCoi = n; d.tvWedding.datNgay(n, ""); d.tvError.visibility = View.GONE }
        }
        d.fieldDivorce.setOnClickListener {
            chonNgay(ngayLy, ngayCoi) { n -> ngayLy = n; d.tvDivorce.datNgay(n, ""); d.tvError.visibility = View.GONE }
        }
        d.fieldStatus.setOnClickListener {
            PopupMenu(this, d.fieldStatus).apply {
                TrangThaiHonNhan.entries.forEachIndexed { i, t -> menu.add(0, i, i, t.nhan) }
                setOnMenuItemClickListener {
                    trangThai = TrangThaiHonNhan.entries[it.itemId]
                    capNhatTrangThai()
                    d.tvError.visibility = View.GONE
                    true
                }
                show()
            }
        }

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        d.btnCancel.setOnClickListener { dialog.dismiss() }
        d.btnConfirm.setOnClickListener {
            val thuTu = d.etOrder.text.toString().toIntOrNull() ?: 0
            d.btnConfirm.isEnabled = false            // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                when (val r = kho.suaHonNhan(h.id, ngayCoi, trangThai, ngayLy, thuTu)) {
                    is Kq.Loi -> {
                        d.btnConfirm.isEnabled = true
                        d.tvError.hienChuLoi(r.thongBao)
                    }
                    is Kq.Ok -> {
                        dialog.dismiss()
                        tai()
                        Snackbar.make(b.root, "Đã cập nhật hôn nhân", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
        hienHop(dialog)
    }

    // ------------------------------------------------------------------ hộp xóa

    private fun hopXoa(h: DongHonNhan) {
        hienHopXacNhan(
            title = "Xóa quan hệ hôn nhân với ${h.hoTen}?",
            message = "",
            confirmText = "Xóa",
            showIcon = false
        ) {
            lifecycleScope.launch {
                when (val r = kho.xoaHonNhan(h.id)) {
                    is Kq.Loi -> b.root.baoLoi(r.thongBao)
                    is Kq.Ok -> {
                        tai()
                        Snackbar.make(b.root, "Đã xóa hôn nhân", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ tiện ích

    /** Không cho chọn ngày ở tương lai; toiThieu chặn ngày sớm hơn mốc (ngày ly hôn không trước ngày cưới). */
    private fun chonNgay(hienTai: LocalDate?, toiThieu: LocalDate?, khiChon: (LocalDate) -> Unit) {
        hienHopChonNgay(supportFragmentManager, hienTai, toiThieu, khiChon = khiChon)
    }

    private fun hienHop(dialog: AlertDialog) {
        dialog.show()
        val le = (24 * resources.displayMetrics.density).toInt()
        dialog.window?.apply {
            setBackgroundDrawable(InsetDrawable(ColorDrawable(Color.TRANSPARENT), le, 0, le, 0))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }
}
