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
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.ChieuQuanHe
import com.example.my_app_giapha.data.DongQuanHeChaMe
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.QuanHeChaMeCuaO
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityRelationParentsBinding
import com.example.my_app_giapha.databinding.DialogRelationAddBinding
import com.example.my_app_giapha.databinding.DialogRelationEditBinding
import com.example.my_app_giapha.databinding.ItemRelationRowBinding
import com.example.my_app_giapha.databinding.ViewPersonPickerBinding
import com.example.my_app_giapha.model.LoaiQuanHe
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.hienHopXacNhan
import com.google.android.material.snackbar.Snackbar
import java.time.LocalDate
import com.example.my_app_giapha.ui.common.hienCuaO
import com.example.my_app_giapha.ui.common.dinhDangNgay
import com.example.my_app_giapha.ui.common.baoLoi
import com.example.my_app_giapha.ui.common.hienChuLoi

/**
 * GD-12 — Quản lý quan hệ cha/mẹ–con của một Ô (Admin, Quản lý).
 * Hai khối: cha/mẹ của Ô và con của Ô. Thêm / sửa / gỡ xong thì ở lại màn này và tải lại danh sách.
 */
class ParentRelationActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KHONG_GIAN = "idKhongGian"
        const val EXTRA_ID_O = "idO"
    }

    private lateinit var b: ActivityRelationParentsBinding
    private val kho get() = DichVu.kho
    private var jobTai: Job? = null
    private var idKhongGian = 0
    private var idO = 0
    private var daCoDuLieu = false
    private var hoTenO = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRelationParentsBinding.inflate(layoutInflater)
        setContentView(b.root)
        idKhongGian = intent.getIntExtra(EXTRA_ID_KHONG_GIAN, 0)
        idO = intent.getIntExtra(EXTRA_ID_O, 0)

        b.appBar.datTieuDe(this, "Quan hệ cha/mẹ")
        b.scroll.lotLeDay()
        b.btnAddParent.setOnClickListener { hopThem(ChieuQuanHe.LA_CON) }
        b.btnAddChild.setOnClickListener { hopThem(ChieuQuanHe.LA_PHU_HUYNH) }
    }

    override fun onResume() {
        super.onResume()
        tai()
    }

    private fun tai() {
        if (!daCoDuLieu) b.stateView.showLoading()
        jobTai?.cancel()                              // tải chồng nhau: chỉ giữ lần mới nhất
        jobTai = lifecycleScope.launch {
            when (val r = kho.quanHeChaMeCua(idO)) {
                is Kq.Loi -> {
                    daCoDuLieu = false
                    b.stateView.showError(r.thongBao) { tai() }
                }
                is Kq.Ok -> hien(r.giaTri)
            }
        }
    }

    // ------------------------------------------------------------------ hiển thị

    private fun hien(d: QuanHeChaMeCuaO) {
        daCoDuLieu = true
        b.stateView.hide()
        hoTenO = d.o.hoTen

        // Tên dài thì xuống dòng phụ, không cắt tiêu đề
        b.appBar.tvSubtitle.text = hoTenO
        b.appBar.tvSubtitle.visibility = View.VISIBLE

        b.tvHeadParents.text = "Cha/Mẹ của $hoTenO"
        b.tvHeadChildren.text = "Con của $hoTenO"
        veKhoi(b.listParents, b.emptyParents, d.chaMe, ChieuQuanHe.LA_CON)
        veKhoi(b.listChildren, b.emptyChildren, d.con, ChieuQuanHe.LA_PHU_HUYNH)
    }

    /** chieu = LA_CON: danh sách là cha/mẹ của Ô. LA_PHU_HUYNH: danh sách là con của Ô. */
    private fun veKhoi(ds: ViewGroup, trong: View, dong: List<DongQuanHeChaMe>, chieu: ChieuQuanHe) {
        ds.removeAllViews()
        trong.visibility = if (dong.isEmpty()) View.VISIBLE else View.GONE
        dong.forEachIndexed { i, r ->
            val row = ItemRelationRowBinding.inflate(layoutInflater, ds, false)
            row.divider.visibility = if (i == 0) View.GONE else View.VISIBLE
            row.tvName.text = r.hoTen
            row.tvName.setTextColor(getColor(if (r.conSong) R.color.chu_chinh else R.color.chu_goi_y))
            row.avatar.hienCuaO(r.anh, r.hoTen, r.conSong)
            datNhan(row.tvTag, r.loai.nhan)
            row.tvDate.text = r.ngayXacLap?.let { "Ngày xác lập: ${it.dinhDangNgay()}" } ?: ""
            row.tvDate.visibility = if (r.ngayXacLap == null) View.GONE else View.VISIBLE

            val idCon = if (chieu == ChieuQuanHe.LA_CON) idO else r.idNguoi
            val idPhuHuynh = if (chieu == ChieuQuanHe.LA_CON) r.idNguoi else idO
            row.infoBox.setOnClickListener { Routes.moChiTietO(this, idKhongGian, r.idNguoi) }
            row.btnEdit.setOnClickListener { hopSua(r, chieu, idCon, idPhuHuynh) }
            row.btnDelete.setOnClickListener { hopGo(r, idCon, idPhuHuynh) }
            ds.addView(row.root)
        }
    }

    private fun datNhan(tv: TextView, nhan: String) {
        tv.text = nhan
        tv.setTextColor(getColor(R.color.nau_khi_nhan))
        tv.background = GradientDrawable().apply {
            cornerRadius = 100 * resources.displayMetrics.density
            setColor(getColor(R.color.dao_nhat))
        }
    }

    // ------------------------------------------------------------------ hộp thêm

    /** "Thêm cha/mẹ" (LA_CON) hoặc "Thêm con" (LA_PHU_HUYNH): tìm người, chọn loại, ngày, Lưu. */
    private fun hopThem(chieu: ChieuQuanHe) {
        val d = DialogRelationAddBinding.inflate(layoutInflater)
        d.tvTitle.text = if (chieu == ChieuQuanHe.LA_CON) "Thêm cha/mẹ" else "Thêm con"

        val picker = PersonPicker(
            b = ViewPersonPickerBinding.inflate(layoutInflater, d.pickerHost, false),
            cheDoCon = true,
            goiY = "Tìm kiếm theo tên...",
            scope = lifecycleScope,
            timKiem = { q ->
                when (val r = kho.timUngVienChaMe(idO, chieu, q)) {
                    is Kq.Ok -> r.giaTri
                    is Kq.Loi -> emptyList()
                }
            },
            loaiTru = { null },
            chonNgay = { hienTai, khiChon -> chonNgay(hienTai, khiChon) },
            khiDoi = { d.tvError.visibility = View.GONE }
        )
        d.pickerHost.addView(picker.root)   // phải thêm trước khi tạo hộp để bàn phím hiện được

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        d.btnCancel.setOnClickListener { dialog.dismiss() }
        d.btnConfirm.setOnClickListener {
            val chon = picker.chaMe()
            if (chon == null) { picker.hienLoi(true); return@setOnClickListener }
            d.btnConfirm.isEnabled = false            // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                when (val r = kho.themQuanHeChaMe(idO, chieu, chon.idO, chon.loai, chon.ngayXacLap)) {
                    is Kq.Loi -> {
                        d.btnConfirm.isEnabled = true
                        d.tvError.hienChuLoi(r.thongBao)
                    }
                    is Kq.Ok -> {
                        dialog.dismiss()
                        tai()
                        Snackbar.make(b.root, "Đã thêm quan hệ", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
        hienHop(dialog)
    }

    // ------------------------------------------------------------------ hộp sửa

    /** Người đã cố định; chỉ đổi được loại quan hệ và ngày xác lập. */
    private fun hopSua(r: DongQuanHeChaMe, chieu: ChieuQuanHe, idCon: Int, idPhuHuynh: Int) {
        val d = DialogRelationEditBinding.inflate(layoutInflater)
        val dp = resources.displayMetrics.density
        d.rowPerson.background = GradientDrawable().apply {
            cornerRadius = 12 * dp
            setColor(getColor(R.color.nen_man_hinh))
            setStroke(dp.toInt(), getColor(R.color.vien_mac_dinh))
        }
        d.tvPersonName.text = r.hoTen
        d.tvPersonContext.text =
            if (chieu == ChieuQuanHe.LA_CON) "Cha/mẹ của $hoTenO" else "Con của $hoTenO"

        var loai = r.loai
        var ngay = r.ngayXacLap
        d.segType.setOptions(LoaiQuanHe.entries.map { it.nhan }, loai.ordinal)
        d.segType.onChanged = { i -> if (i >= 0) loai = LoaiQuanHe.entries[i]; d.tvError.visibility = View.GONE }

        fun hienNgay() {
            val co = ngay != null
            d.tvDate.text = ngay?.dinhDangNgay() ?: "Chọn ngày (tùy chọn)"
            d.tvDate.setTextColor(getColor(if (co) R.color.chu_chinh else R.color.chu_goi_y))
            d.tvClearDate.visibility = if (co) View.VISIBLE else View.GONE
        }
        hienNgay()
        d.fieldDate.setOnClickListener { chonNgay(ngay) { n -> ngay = n; hienNgay(); d.tvError.visibility = View.GONE } }
        d.tvClearDate.setOnClickListener { ngay = null; hienNgay() }

        val dialog = AlertDialog.Builder(this).setView(d.root).create()
        d.btnCancel.setOnClickListener { dialog.dismiss() }
        d.btnConfirm.setOnClickListener {
            d.btnConfirm.isEnabled = false            // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                when (val kq = kho.suaQuanHeChaMe(idCon, idPhuHuynh, loai, ngay)) {
                    is Kq.Loi -> {
                        d.btnConfirm.isEnabled = true
                        d.tvError.hienChuLoi(kq.thongBao)
                    }
                    is Kq.Ok -> {
                        dialog.dismiss()
                        tai()
                        Snackbar.make(b.root, "Đã cập nhật quan hệ", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
        hienHop(dialog)
    }

    // ------------------------------------------------------------------ hộp gỡ

    private fun hopGo(r: DongQuanHeChaMe, idCon: Int, idPhuHuynh: Int) {
        hienHopXacNhan(
            title = "Gỡ quan hệ với ${r.hoTen}?",
            message = "Thao tác này không xóa Ô ${r.hoTen} khỏi cây, chỉ gỡ liên kết quan hệ.",
            confirmText = "Gỡ",
            showIcon = false
        ) {
            lifecycleScope.launch {
                when (val kq = kho.xoaQuanHeChaMe(idCon, idPhuHuynh)) {
                    is Kq.Loi -> b.root.baoLoi(kq.thongBao)
                    is Kq.Ok -> {
                        tai()
                        Snackbar.make(b.root, "Đã gỡ quan hệ", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ tiện ích

    /** Không cho chọn ngày ở tương lai. */
    private fun chonNgay(hienTai: LocalDate?, khiChon: (LocalDate) -> Unit) {
        hienHopChonNgay(supportFragmentManager, hienTai, khiChon = khiChon)
    }

    /** Hộp cách mép 24dp hai bên, co lại khi bàn phím hiện. */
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
