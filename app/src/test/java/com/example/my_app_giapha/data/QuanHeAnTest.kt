package com.example.my_app_giapha.data

import com.example.my_app_giapha.model.KhongGian
import com.example.my_app_giapha.model.LoaiQuanHe
import com.example.my_app_giapha.model.OThanhVien
import com.example.my_app_giapha.model.QHeHonNhan
import com.example.my_app_giapha.model.QuanHeChaMe
import com.example.my_app_giapha.model.ThanVienTrongKGian
import com.example.my_app_giapha.model.TrangThaiHonNhan
import com.example.my_app_giapha.model.VaiTro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/** Danh sách "Quan hệ đã ẩn" (GD-20): đếm đúng số đường, nét T chung của hai người đã cưới nhau tính một. */
class QuanHeAnTest {

    private val moc = LocalDateTime.of(2026, 1, 1, 0, 0)
    private val kg = KhongGian(1, "Họ Nguyễn", 1, moc)
    private val toi = ThanVienTrongKGian(1, 1, 1, VaiTro.ADMIN, ngayThamGia = moc)

    private fun o(id: Int, ten: String) = OThanhVien(idOThanhVien = id, idKhongGian = 1, hoTen = ten)

    @Test
    fun netTChungCuaVoChongTinhMotDuongAn() {
        val du = DuLieuCay(
            khongGian = kg,
            toi = toi,
            oThanhVien = listOf(o(1, "Ông Cha"), o(2, "Bà Mẹ"), o(3, "Nguyễn Công Đạt")),
            quanHeChaMe = listOf(
                QuanHeChaMe(idCon = 3, idPhuHuynh = 1, loai = LoaiQuanHe.RUOT, hienThiLienKet = false),
                QuanHeChaMe(idCon = 3, idPhuHuynh = 2, loai = LoaiQuanHe.RUOT, hienThiLienKet = false)
            ),
            honNhan = listOf(QHeHonNhan(id = 1, idChong = 1, idVo = 2)),
            anhDangDung = emptyMap()
        )
        val d = danhSachDuongAn(du)
        assertEquals(1, d.size)
        assertEquals(listOf(1, 2), d[0].idPhuHuynh)
        assertEquals("Nguyễn Công Đạt — Ông Cha & Bà Mẹ", d[0].tenCap)
        assertEquals("Cha/mẹ–con · Ruột", d[0].loai)
    }

    @Test
    fun anHonNhanVaChaMeConThemDong() {
        val du = DuLieuCay(
            khongGian = kg,
            toi = toi,
            oThanhVien = listOf(
                o(1, "Ông Cha"), o(2, "Bà Mẹ"), o(3, "Nguyễn Công Đạt"),
                o(8, "Nam"), o(9, "Hạnh"), o(18, "Khôi")
            ),
            quanHeChaMe = listOf(
                QuanHeChaMe(idCon = 3, idPhuHuynh = 1, loai = LoaiQuanHe.RUOT, hienThiLienKet = false),
                QuanHeChaMe(idCon = 3, idPhuHuynh = 2, loai = LoaiQuanHe.RUOT, hienThiLienKet = false),
                QuanHeChaMe(idCon = 18, idPhuHuynh = 8, loai = LoaiQuanHe.RUOT, hienThiLienKet = false),
                QuanHeChaMe(idCon = 18, idPhuHuynh = 9, loai = LoaiQuanHe.RUOT, hienThiLienKet = false)
            ),
            honNhan = listOf(
                QHeHonNhan(id = 1, idChong = 1, idVo = 2),
                QHeHonNhan(id = 5, idChong = 8, idVo = 9, trangThai = TrangThaiHonNhan.DANG_KET_HON, hienThiLienKet = false)
            ),
            anhDangDung = emptyMap()
        )
        val d = danhSachDuongAn(du)
        assertEquals(3, d.size)
        assertEquals(1, d.count { it.idHonNhan != null })
        assertEquals("Hôn nhân · Đang kết hôn", d.first { it.idHonNhan != null }.loai)
    }

    @Test
    fun hienLaiThiDongBienMat() {
        val du = DuLieuCay(
            khongGian = kg,
            toi = toi,
            oThanhVien = listOf(o(1, "Ông Cha"), o(2, "Bà Mẹ"), o(3, "Nguyễn Công Đạt")),
            quanHeChaMe = listOf(
                QuanHeChaMe(idCon = 3, idPhuHuynh = 1, loai = LoaiQuanHe.RUOT, hienThiLienKet = true),
                QuanHeChaMe(idCon = 3, idPhuHuynh = 2, loai = LoaiQuanHe.RUOT, hienThiLienKet = true)
            ),
            honNhan = listOf(QHeHonNhan(id = 1, idChong = 1, idVo = 2, hienThiLienKet = true)),
            anhDangDung = emptyMap()
        )
        assertTrue(danhSachDuongAn(du).isEmpty())
    }
}