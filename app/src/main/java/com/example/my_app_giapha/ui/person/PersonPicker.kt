package com.example.my_app_giapha.ui.person

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.ChaMeChon
import com.example.my_app_giapha.data.KetQuaTim
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.QuanHeMoi
import com.example.my_app_giapha.databinding.ItemSearchResultBinding
import com.example.my_app_giapha.databinding.ViewPersonPickerBinding
import com.example.my_app_giapha.model.LoaiQuanHe
import java.time.LocalDate
import com.example.my_app_giapha.ui.common.anBanPhim
import com.example.my_app_giapha.ui.common.hienCuaO
import com.example.my_app_giapha.ui.common.dinhDangNgay
import com.example.my_app_giapha.ui.common.datNgay

/**
 * Khối "tìm một người trong cây rồi chọn" của GD-07.
 * cheDoCon = true: hiện Loại quan hệ + Ngày xác lập. false (vợ/chồng): hiện Ngày cưới + Thứ tự hôn nhân.
 * loaiTru: id người đã được chọn ở khối khác, không hiện lại trong kết quả.
 * khiDoi: gọi khi chọn hoặc bỏ chọn người.
 * scope: phạm vi coroutine của màn hình (lifecycleScope); timKiem là hàm suspend chạy trong đó.
 * Chọn xong: ô tìm và danh sách kết quả thu lại, chỉ còn một dòng người đã chọn kèm "Đổi người".
 * Người đã chọn chỉ mất khi bấm "Đổi người", không mất khi gõ hay xóa chữ.
 */
class PersonPicker(
    private val b: ViewPersonPickerBinding,
    private val cheDoCon: Boolean,
    goiY: String,
    private val scope: CoroutineScope,
    private val timKiem: suspend (String) -> Kq<List<KetQuaTim>>,
    private val loaiTru: () -> Int?,
    private val chonNgay: (LocalDate?, (LocalDate) -> Unit) -> Unit,
    private val khiDoi: () -> Unit
) {
    private val ctx: Context = b.root.context
    private val d = ctx.resources.displayMetrics.density

    private var ketQua: List<KetQuaTim> = emptyList()
    private var chon: KetQuaTim? = null
    private var loai = LoaiQuanHe.RUOT
    private var ngay: LocalDate? = null
    private var jobTim: Job? = null

    val root: View get() = b.root
    val daChon: Boolean get() = chon != null
    val idDaChon: Int? get() = chon?.idO

    init {
        b.etSearch.hint = goiY
        b.segType.setOptions(LoaiQuanHe.entries.map { it.nhan }, 0)
        b.segType.onChanged = { i -> if (i >= 0) loai = LoaiQuanHe.entries[i] }
        b.etSearch.doAfterTextChanged { tim(it?.toString().orEmpty()) }
        b.btnChange.setOnClickListener { doiNguoi() }
        b.fieldXacLap.setOnClickListener {
            chonNgay(ngay) { n -> ngay = n; b.tvXacLap.datNgay(n) }
        }
        b.fieldCuoi.setOnClickListener {
            chonNgay(ngay) { n -> ngay = n; b.tvCuoi.datNgay(n) }
        }
    }

    fun hienLoi(co: Boolean, thongBao: String = "Vui lòng chọn ít nhất 1 người trong tìm kiếm") {
        b.fieldSearch.isActivated = co
        b.tvSearchError.text = thongBao
        b.tvSearchError.visibility = if (co) View.VISIBLE else View.GONE
    }

    fun chaMe(): ChaMeChon? = chon?.let { ChaMeChon(it.idO, loai, ngay) }

    fun voChong(): QuanHeMoi.LaVoChong? = chon?.let {
        val thuTu = b.etOrder.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: (it.soHonNhan + 1)
        QuanHeMoi.LaVoChong(it.idO, ngay, thuTu)
    }

    // ------------------------------------------------------------------ nội bộ

    /** Gõ từ khóa thì tìm lại (ô tìm chỉ hiện khi chưa chọn ai). */
    private fun tim(q: String) {
        hienLoi(false)
        b.emptyBox.visibility = View.GONE
        jobTim?.cancel()                              // gõ nhanh: chỉ giữ lần tìm mới nhất
        if (q.isBlank()) {
            ketQua = emptyList()
            ve()
            capNhatNhom()
            return
        }
        jobTim = scope.launch {
            val bo = loaiTru()
            when (val r = timKiem(q.trim())) {
                is Kq.Loi -> {
                    ketQua = emptyList()
                    b.emptyBox.visibility = View.GONE
                    hienLoi(true, r.thongBao)
                }
                is Kq.Ok -> {
                    ketQua = r.giaTri.filter { it.idO != bo }
                    if (ketQua.isEmpty()) b.emptyBox.visibility = View.VISIBLE
                }
            }
            ve()
            capNhatNhom()
        }
    }

    private fun ve() {
        b.resultsBox.removeAllViews()
        val inflater = LayoutInflater.from(ctx)
        for (kq in ketQua) {
            val r = veDong(inflater, b.resultsBox, kq, bat = false)
            r.root.setOnClickListener { chonNguoi(kq) }
            b.resultsBox.addView(r.root)
        }
    }

    private fun veDong(inflater: LayoutInflater, cha: android.view.ViewGroup, kq: KetQuaTim, bat: Boolean): ItemSearchResultBinding {
        val r = ItemSearchResultBinding.inflate(inflater, cha, false)
        r.tvName.text = kq.hoTen
        r.avatar.hienCuaO(kq.anh, kq.hoTen)
        r.tvContext.text = kq.nguCanh
        r.ivCheck.visibility = if (bat) View.VISIBLE else View.GONE
        r.root.background = GradientDrawable().apply {
            cornerRadius = 12 * d
            setColor(ContextCompat.getColor(ctx, if (bat) R.color.xanh_nhat else R.color.be_mat))
            setStroke(d.toInt(), ContextCompat.getColor(ctx, if (bat) R.color.xanh_vua else R.color.vien_mac_dinh))
        }
        return r
    }

    private fun chonNguoi(kq: KetQuaTim) {
        jobTim?.cancel()                              // bỏ lần tìm đang chờ
        chon = kq
        hienLoi(false)
        if (!cheDoCon) b.etOrder.setText((kq.soHonNhan + 1).toString())   // gợi ý thứ tự tiếp theo
        b.etSearch.anBanPhim()
        b.etSearch.clearFocus()

        // Thu về một dòng: bỏ ô tìm, danh sách kết quả, báo trống
        b.fieldSearch.visibility = View.GONE
        b.resultsBox.visibility = View.GONE
        b.emptyBox.visibility = View.GONE
        b.selectedHolder.removeAllViews()
        val dong = veDong(LayoutInflater.from(ctx), b.selectedHolder, kq, bat = true)
        dong.root.isClickable = false
        b.selectedHolder.addView(dong.root)
        b.selectedBox.visibility = View.VISIBLE
        capNhatNhom()
        khiDoi()
    }

    /** "Đổi người": bỏ người đã chọn, hiện lại ô tìm trống. */
    private fun doiNguoi() {
        chon = null
        b.selectedBox.visibility = View.GONE
        b.fieldSearch.visibility = View.VISIBLE
        b.resultsBox.visibility = View.VISIBLE
        ketQua = emptyList()
        b.etSearch.setText("")
        ve()
        capNhatNhom()
        b.etSearch.requestFocus()
        khiDoi()
    }

    private fun capNhatNhom() {
        b.groupCon.visibility = if (chon != null && cheDoCon) View.VISIBLE else View.GONE
        b.groupVo.visibility = if (chon != null && !cheDoCon) View.VISIBLE else View.GONE
    }

}