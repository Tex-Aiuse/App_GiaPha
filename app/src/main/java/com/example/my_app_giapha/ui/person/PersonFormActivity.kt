package com.example.my_app_giapha.ui.person

import com.example.my_app_giapha.ui.common.hienHopChonNgay
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.FormO
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.soGiayToHopLe
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivityPersonFormBinding
import com.example.my_app_giapha.model.GioiTinh
import com.example.my_app_giapha.ui.common.lotLeDay
import com.example.my_app_giapha.ui.common.datChuHanhDong
import com.example.my_app_giapha.ui.common.datTieuDe
import java.time.LocalDate
import android.graphics.Color
import android.widget.LinearLayout
import com.example.my_app_giapha.data.QuanHeMoi
import com.example.my_app_giapha.databinding.ViewPersonPickerBinding
import com.example.my_app_giapha.ui.common.dinhDangNgay
import com.example.my_app_giapha.ui.common.datNgay
import com.example.my_app_giapha.ui.common.baoLoi
import kotlinx.coroutines.launch

/**
 * GD-07 — Thêm/Sửa Ô thành viên. Chỉ Admin, Quản lý.
 * Không truyền EXTRA_ID_O: chế độ Thêm. Có EXTRA_ID_O: chế độ Sửa (không có khối quan hệ).
 */
class PersonFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KHONG_GIAN = "idKhongGian"
        const val EXTRA_ID_O = "idO"
        /** Có giá trị (khác 0): sau khi lưu Ô mới thì gán luôn cho tài khoản Thành viên hờ này (luồng từ GD-17). */
        const val EXTRA_ID_TAI_KHOAN_GAN = "idTaiKhoanGan"
    }

    private lateinit var b: ActivityPersonFormBinding
    private lateinit var btnSave: TextView
    private val kho get() = DichVu.kho

    private var idKhongGian = 0
    private var idO = 0
    private val cheDoSua get() = idO != 0

    private var gioiTinh: GioiTinh? = null
    private var ngaySinh: LocalDate? = null
    private var ngayMat: LocalDate? = null
    private var cheDoQuanHe = 0      // 0 chưa chọn, 1 là con, 2 là vợ/chồng, 3 độc lập
    private var picker1: PersonPicker? = null
    private var picker2: PersonPicker? = null      // cha/mẹ thứ hai

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        idKhongGian = intent.getIntExtra(EXTRA_ID_KHONG_GIAN, 0)
        idO = intent.getIntExtra(EXTRA_ID_O, 0)

        b = ActivityPersonFormBinding.inflate(layoutInflater)
        setContentView(b.root)
        if (!cheDoSua) {
            lifecycleScope.launch {
                if (kho.vaiTroCuaToi(idKhongGian)?.vaiTro?.laQuanTri != true) finish()
            }
        }
        b.appBar.datTieuDe(this, if (cheDoSua) "Sửa thông tin" else "Thêm thành viên")
        btnSave = b.appBar.datChuHanhDong(this, "Lưu") { luu() }
        b.scroll.lotLeDay()

        // Giới tính: không bắt buộc, bấm lại để bỏ chọn
        b.segGender.allowDeselect = true
        b.segGender.setOptions(GioiTinh.entries.map { it.nhan })
        b.segGender.onChanged = { i -> gioiTinh = GioiTinh.entries.getOrNull(i) }

        // Công tắc "Còn sống": màu xanh vừa khi bật
        b.swAlive.trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(getColor(R.color.xanh_vua), getColor(R.color.vien_mac_dinh))
        )
        b.swAlive.setOnCheckedChangeListener { _, conSong ->
            b.groupDeath.visibility = if (conSong) View.GONE else View.VISIBLE
            if (conSong) {
                ngayMat = null
                b.tvDeath.datNgay(null, "Chọn ngày mất")
                hienLoiNgayMat(false)
            }
        }

        // Họ tên: Lưu chỉ sáng khi đã có tên; để trống rồi rời ô thì báo lỗi
        b.etName.doAfterTextChanged {
            capNhatNutLuu()
            if (!it.isNullOrBlank()) hienLoiTen(false)
        }
        b.etName.setOnFocusChangeListener { _, coFocus ->
            if (!coFocus) hienLoiTen(b.etName.text.isBlank())
        }

        // CCCD/CMND: để trống, 9 hoặc 12 số. Đang gõ thì tắt lỗi khi đã hợp lệ; rời ô mà sai thì báo.
        b.etCccd.doAfterTextChanged {
            if (soGiayToHopLe(it?.toString())) hienLoiCccd(false)
        }
        b.etCccd.setOnFocusChangeListener { _, coFocus ->
            if (!coFocus) hienLoiCccd(!soGiayToHopLe(b.etCccd.text.toString()))
        }

        b.fieldBirth.setOnClickListener {
            chonNgay(ngaySinh, null) { d ->
                ngaySinh = d
                b.tvBirth.datNgay(d, "Chọn ngày sinh")
            }
        }
        b.fieldDeath.setOnClickListener {
            chonNgay(ngayMat, ngaySinh) { d ->
                ngayMat = d
                b.tvDeath.datNgay(d, "Chọn ngày mất")
                hienLoiNgayMat(false)
            }
        }

        if (cheDoSua) {
            nap()
            b.cardRelation.visibility = View.GONE
        } else {
            b.btnRelCon.setOnClickListener { chonQuanHe(1) }
            b.btnRelSpouse.setOnClickListener { chonQuanHe(2) }
            b.btnRelNone.setOnClickListener { chonQuanHe(3) }
            b.btnAddSecond.setOnClickListener { themChaMeThuHai() }
            chonQuanHe(0)
        }
        capNhatNutLuu()
    }

    /** Chế độ Sửa: đổ dữ liệu có sẵn vào form. */
    private fun nap() {
        lifecycleScope.launch { napTuKho() }
    }

    private suspend fun napTuKho() {
        when (val r = kho.chiTietO(idO)) {
            is Kq.Loi -> {
                Toast.makeText(this, r.thongBao, Toast.LENGTH_LONG).show()
                finish()
            }
            is Kq.Ok -> {
                if (!r.giaTri.toi.vaiTro.laQuanTri) { finish(); return }
                val o = r.giaTri.o
                idKhongGian = o.idKhongGian
                b.etName.setText(o.hoTen)
                b.etNickname.setText(o.bietDanh ?: "")
                gioiTinh = o.gioiTinh
                b.segGender.chon(o.gioiTinh?.let { GioiTinh.entries.indexOf(it) } ?: -1)
                ngaySinh = o.ngaySinh
                b.tvBirth.datNgay(ngaySinh, "Chọn ngày sinh")
                b.etHometown.setText(o.queQuan ?: "")
                b.etCccd.setText(o.cccd ?: "")
                b.swAlive.isChecked = o.conSong
                ngayMat = o.ngayMat
                b.tvDeath.datNgay(ngayMat, "Chọn ngày mất")
            }
        }
    }

    private fun luu() {
        val ten = b.etName.text.toString().trim()
        if (ten.isEmpty()) { hienLoiTen(true); return }
        if (!soGiayToHopLe(b.etCccd.text.toString())) {
            hienLoiCccd(true)
            b.scroll.post { b.scroll.smoothScrollTo(0, b.etCccd.top) }
            return
        }
        val conSong = b.swAlive.isChecked
        if (!conSong && ngayMat == null) { hienLoiNgayMat(true); return }

        // Quan hệ: chọn "con" hoặc "vợ/chồng" thì phải chọn được một người
        val quanHe: QuanHeMoi? = when (cheDoQuanHe) {
            1, 2 -> {
                val p = picker1 ?: return
                if (!p.daChon) {
                    p.hienLoi(true)
                    b.scroll.post { b.scroll.smoothScrollTo(0, b.cardRelation.top) }
                    return
                }
                if (cheDoQuanHe == 1) QuanHeMoi.LaCon(listOfNotNull(p.chaMe(), picker2?.chaMe()))
                else p.voChong()
            }
            else -> null
        }

        val f = FormO(
            hoTen = ten,
            bietDanh = b.etNickname.text.toString().trim().ifEmpty { null },
            gioiTinh = gioiTinh,
            ngaySinh = ngaySinh,
            queQuan = b.etHometown.text.toString().trim().ifEmpty { null },
            cccd = b.etCccd.text.toString().trim().ifEmpty { null },
            conSong = conSong,
            ngayMat = if (conSong) null else ngayMat
        )
        val idTkGan = intent.getIntExtra(EXTRA_ID_TAI_KHOAN_GAN, 0)
        btnSave.isEnabled = false                     // chống bấm đúp trong lúc chờ
        btnSave.alpha = 0.5f
        lifecycleScope.launch {
            val ketQua = when {
                cheDoSua -> kho.suaO(idO, f)
                idTkGan != 0 -> kho.themOVaGan(idKhongGian, f, quanHe, idTkGan)
                else -> kho.themO(idKhongGian, f, quanHe)
            }
            when (val r = ketQua) {
                is Kq.Loi -> {
                    capNhatNutLuu()
                    b.root.baoLoi(r.thongBao)
                }
                is Kq.Ok -> {
                    val tb = when {
                        cheDoSua -> "Đã lưu thay đổi"
                        idTkGan != 0 -> "Đã thêm thành viên và gán Ô"
                        else -> "Đã thêm thành viên"
                    }
                    Toast.makeText(this@PersonFormActivity, tb, Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
            }
        }
    }

    // ------------------------------------------------------------------ phụ trợ

    private fun capNhatNutLuu() {
        val ok = b.etName.text.isNotBlank()
        btnSave.isEnabled = ok
        btnSave.alpha = if (ok) 1f else 0.5f
    }

    private fun hienLoiTen(co: Boolean) {
        b.etName.isActivated = co
        b.tvNameError.visibility = if (co) View.VISIBLE else View.GONE
    }

    private fun hienLoiCccd(co: Boolean) {
        b.etCccd.isActivated = co
        b.tvCccdError.visibility = if (co) View.VISIBLE else View.GONE
    }

    private fun hienLoiNgayMat(co: Boolean) {
        b.fieldDeath.isActivated = co
        b.tvDeathError.visibility = if (co) View.VISIBLE else View.GONE
    }

    /** Không cho chọn ngày ở tương lai; toiThieu (ngày sinh) chặn ngày mất sớm hơn ngày sinh. */
    private fun chonNgay(hienTai: LocalDate?, toiThieu: LocalDate?, khiChon: (LocalDate) -> Unit) {
        hienHopChonNgay(supportFragmentManager, hienTai, toiThieu, khiChon = khiChon)
    }

    /** Chọn một trong ba nút quan hệ; đổi nút thì khối tìm người làm lại từ đầu. */
    private fun chonQuanHe(che: Int) {
        cheDoQuanHe = che
        picker1 = null
        picker2 = null
        b.pickerHost.removeAllViews()

        listOf(b.btnRelCon to 1, b.btnRelSpouse to 2, b.btnRelNone to 3).forEach { (btn, i) ->
            val bat = i == che
            btn.backgroundTintList = ColorStateList.valueOf(
                if (bat) getColor(R.color.nau_chinh) else Color.TRANSPARENT
            )
            btn.setTextColor(getColor(if (bat) R.color.trang else R.color.nau_chinh))
        }

        if (che == 1 || che == 2) {
            val p = taoPicker(cheDoCon = che == 1, goiY = "Tìm theo tên...") { picker2?.idDaChon }
            picker1 = p
            b.pickerHost.addView(p.root)
        }
        capNhatNutThem()
    }

    private fun themChaMeThuHai() {
        val p = taoPicker(cheDoCon = true, goiY = "Tìm cha/mẹ thứ hai...") { picker1?.idDaChon }
        (p.root.layoutParams as LinearLayout.LayoutParams).topMargin =
            (16 * resources.displayMetrics.density).toInt()
        picker2 = p
        b.pickerHost.addView(p.root)
        capNhatNutThem()
    }

    /** Nút "+ Thêm cha/mẹ thứ hai": chỉ khi là con, đã chọn người thứ nhất, chưa có khối thứ hai. */
    private fun capNhatNutThem() {
        b.btnAddSecond.visibility =
            if (cheDoQuanHe == 1 && picker1?.daChon == true && picker2 == null) View.VISIBLE else View.GONE
    }

    private fun taoPicker(cheDoCon: Boolean, goiY: String, loaiTru: () -> Int?): PersonPicker {
        val pb = ViewPersonPickerBinding.inflate(layoutInflater, b.pickerHost, false)
        return PersonPicker(
            b = pb,
            cheDoCon = cheDoCon,
            goiY = goiY,
            scope = lifecycleScope,
            timKiem = { q ->
                when (val r = kho.timO(idKhongGian, q)) {
                    is Kq.Ok -> r.giaTri
                    is Kq.Loi -> emptyList()
                }
            },
            loaiTru = loaiTru,
            chonNgay = { hienTai, khiChon -> chonNgay(hienTai, null, khiChon) },
            khiDoi = { capNhatNutThem() }
        )
    }
}