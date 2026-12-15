package com.example.my_app_giapha.tree

import com.example.my_app_giapha.model.GioiTinh
import com.example.my_app_giapha.model.LoaiQuanHe
import com.example.my_app_giapha.model.OThanhVien
import com.example.my_app_giapha.model.QHeHonNhan
import com.example.my_app_giapha.model.QuanHeChaMe
import com.example.my_app_giapha.model.TrangThaiHonNhan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutEngineTest {

    private class Cay(
        val o: List<OThanhVien>,
        val qh: List<QuanHeChaMe>,
        val hn: List<QHeHonNhan>,
        val ket: KetQuaBoCuc = BoCucCay.tinh(o, qh, hn)
    )

    private fun o(id: Int, ten: String, gt: GioiTinh = GioiTinh.NAM) =
        OThanhVien(idOThanhVien = id, idKhongGian = 1, hoTen = ten, gioiTinh = gt)

    /** Cây 3 đời có ly hôn, 2 đời vợ, nhánh tách chưa nối và một nhánh đang ẩn. */
    private fun cayChuan(anHonNhan5: Boolean = false): Cay {
        val oList = listOf(
            o(1, "Cụ Tổ", GioiTinh.NAM),
            o(2, "Cụ Bà", GioiTinh.NU),
            o(3, "Con Cả", GioiTinh.NAM),
            o(4, "Dâu Cả", GioiTinh.NU),
            o(5, "Con Thứ", GioiTinh.NAM),
            o(6, "Vợ Cũ", GioiTinh.NU),
            o(7, "Vợ Sau", GioiTinh.NU),
            o(8, "Nam", GioiTinh.NAM),
            o(9, "Hạnh", GioiTinh.NU),
            o(10, "Khôi", GioiTinh.NAM),
            o(11, "Cụm Riêng Cha", GioiTinh.NAM),
            o(12, "Cụm Riêng Con", GioiTinh.NAM),
            o(13, "Nhánh Ẩn", GioiTinh.NAM)
        )
        val qh = listOf(
            QuanHeChaMe(3, 1, LoaiQuanHe.RUOT),
            QuanHeChaMe(3, 2, LoaiQuanHe.RUOT),
            QuanHeChaMe(5, 1, LoaiQuanHe.RUOT),
            QuanHeChaMe(5, 2, LoaiQuanHe.RUOT),
            QuanHeChaMe(8, 1, LoaiQuanHe.RUOT),
            QuanHeChaMe(8, 2, LoaiQuanHe.RUOT),
            QuanHeChaMe(10, 8, LoaiQuanHe.RUOT),
            QuanHeChaMe(10, 9, LoaiQuanHe.RUOT),
            QuanHeChaMe(12, 11, LoaiQuanHe.RUOT),
            QuanHeChaMe(13, 8, LoaiQuanHe.RUOT, hienThiLienKet = false)
        )
        val hn = listOf(
            QHeHonNhan(1, 1, 2, trangThai = TrangThaiHonNhan.DANG_KET_HON, thuTuHonNhan = 1),
            QHeHonNhan(2, 3, 4, trangThai = TrangThaiHonNhan.DANG_KET_HON, thuTuHonNhan = 1),
            QHeHonNhan(3, 5, 6, trangThai = TrangThaiHonNhan.DA_LY_HON, thuTuHonNhan = 1),
            QHeHonNhan(4, 5, 7, trangThai = TrangThaiHonNhan.DANG_KET_HON, thuTuHonNhan = 2),
            QHeHonNhan(5, 8, 9, trangThai = TrangThaiHonNhan.DANG_KET_HON, thuTuHonNhan = 1, hienThiLienKet = !anHonNhan5)
        )
        return Cay(oList, qh, hn)
    }

    /** Cây có hôn nhân cận huyết (hai anh em họ kết hôn). */
    private fun cayCanHuyet(): Cay {
        val oList = listOf(
            o(1, "Ông", GioiTinh.NAM), o(2, "Bà", GioiTinh.NU),
            o(3, "Cha A", GioiTinh.NAM), o(4, "Mẹ B", GioiTinh.NU),
            o(5, "Dâu A", GioiTinh.NU), o(6, "Rể B", GioiTinh.NAM),
            o(7, "Chồng Cháu", GioiTinh.NAM), o(8, "Vợ Cháu", GioiTinh.NU)
        )
        val qh = listOf(
            QuanHeChaMe(3, 1, LoaiQuanHe.RUOT), QuanHeChaMe(3, 2, LoaiQuanHe.RUOT),
            QuanHeChaMe(4, 1, LoaiQuanHe.RUOT), QuanHeChaMe(4, 2, LoaiQuanHe.RUOT),
            QuanHeChaMe(7, 3, LoaiQuanHe.RUOT), QuanHeChaMe(7, 5, LoaiQuanHe.RUOT),
            QuanHeChaMe(8, 6, LoaiQuanHe.RUOT), QuanHeChaMe(8, 4, LoaiQuanHe.RUOT)
        )
        val hn = listOf(
            QHeHonNhan(1, 1, 2),
            QHeHonNhan(2, 3, 5),
            QHeHonNhan(3, 6, 4),
            QHeHonNhan(4, 7, 8)
        )
        return Cay(oList, qh, hn)
    }

    @Test
    fun moiOMotThe() {
        val chuan = cayChuan()
        val tatCaChuan = chuan.o.map { it.idOThanhVien }.toSet()
        val coTheChuan = chuan.ket.the.map { it.id }.toSet()
        assertTrue(coTheChuan.size < tatCaChuan.size && tatCaChuan.containsAll(coTheChuan))

        val canHuyet = cayCanHuyet()
        assertEquals(canHuyet.o.map { it.idOThanhVien }.toSet(), canHuyet.ket.the.map { it.id }.toSet())
    }

    @Test
    fun theKhongDeLenNhau() {
        for (c in listOf(cayChuan(), cayCanHuyet())) {
            val t = c.ket.the
            for (i in t.indices) for (j in i + 1 until t.size) {
                val a = t[i]; val b = t[j]
                val de = a.x < b.x + 64 && b.x < a.x + 64 && a.y < b.y + 80 && b.y < a.y + 80
                assertTrue("thẻ ${a.id} đè thẻ ${b.id}", !de)
            }
        }
    }

    @Test
    fun duongNoiKhongXuyenQuaThe() {
        for (c in listOf(cayChuan(), cayCanHuyet())) {
            val k = c.ket
            for (n in k.net) for (the in k.the) {
                val x0 = minOf(n.x1, n.x2); val x1 = maxOf(n.x1, n.x2)
                val y0 = minOf(n.y1, n.y2); val y1 = maxOf(n.y1, n.y2)
                val xuyen = x1 > the.x + 0.5f && x0 < the.x + 63.5f && y1 > the.y + 0.5f && y0 < the.y + 79.5f
                assertTrue("đường (${n.x1},${n.y1})-(${n.x2},${n.y2}) xuyên thẻ ${the.id}", !xuyen)
            }
        }
    }

    @Test
    fun soDoiTheoMoiDongNoi() {
        val d = cayChuan().ket.the.associate { it.id to it.doi }
        assertEquals(1, d[1])
        assertEquals(2, d[3])
        assertEquals(3, d[10])
    }

    @Test
    fun nhanhTachNamRiengVaCoTieuDe() {
        val k = cayChuan().ket
        assertTrue("nhánh đang ẩn thì không vẽ", k.the.none { it.id == 13 })
        assertEquals(0, k.tieuDe.count { it.chu == "Quan hệ ẩn" })
        assertEquals(1, k.tieuDe.count { it.chu == "Chưa nối với cây chính" })
    }

    @Test
    fun canHuyetChiToDoDungHaiHonNhan() {
        assertEquals(0, cayChuan().ket.net.count { it.canHuyet })
        assertTrue(cayCanHuyet().ket.net.any { it.canHuyet })
    }

    @Test
    fun dauLyHonVaChamHonNhan() {
        val k = cayChuan().ket
        assertEquals(1, k.dauHuy.size)
        assertEquals(2, k.chamHonNhan.size)
    }

    @Test
    fun oKhongNoiDuocThuocKhuChuaRoViTri() {
        val oList = listOf(o(1, "A"), o(2, "B"))
        val k = BoCucCay.tinh(oList, emptyList(), emptyList())
        assertEquals(2, k.the.size)
        assertTrue(k.the.all { it.doi == null })
        assertTrue(k.tieuDe.any { it.chu == "Chưa rõ vị trí" })
    }

    @Test
    fun anHonNhanDuaBenDiLayChongVaConVaoCumAn() {
        val k = cayChuan(anHonNhan5 = true).ket
        val the = k.the.associateBy { it.id }
        assertTrue(8 in the)
        for (id in listOf(9, 10)) assertTrue("Ô $id không được vẽ", id !in the)
        assertEquals(cayChuan().ket.the.size - 2, k.the.size)
        assertEquals(0, k.tieuDe.count { it.chu == "Quan hệ ẩn" })
        assertTrue(k.net.none { (it.nut as? NutQuanHe.HonNhan)?.idHonNhan == 5 })
    }

    @Test
    fun honNhanChuaAnThiDoanNoiChonDuoc() {
        val k = cayChuan().ket
        val honNhan5 = k.net.filter { (it.nut as? NutQuanHe.HonNhan)?.idHonNhan == 5 }
        assertEquals(1, honNhan5.size)
        val d = honNhan5[0]
        val nut = k.timNut((d.x1 + d.x2) / 2, (d.y1 + d.y2) / 2, 4f)
        assertEquals(5, (nut as NutQuanHe.HonNhan).idHonNhan)
    }

    @Test
    fun doanDanVaoTheConMangDungCaHaiDongChaMe() {
        val k = cayChuan().ket
        val khoi = k.net.mapNotNull { it.nut as? NutQuanHe.ChaMeCon }.first { it.idCon == 10 }
        assertEquals(setOf(8, 9), khoi.idPhuHuynh.toSet())
        val ma = k.the.first { it.id == 10 }
        val gan = k.timNut(ma.x + 32f, ma.y - 6f, 4f) as NutQuanHe.ChaMeCon
        assertEquals(10, gan.idCon)
    }

    @Test
    fun khongChamTrungDuongThiKhongChonDuoc() {
        val k = cayChuan().ket
        assertEquals(null, k.timNut(-500f, -500f, 6f))
    }

    @Test
    fun khongCoOThiCanvasRong() {
        val k = BoCucCay.tinh(emptyList(), emptyList(), emptyList())
        assertTrue(k.the.isEmpty())
        assertEquals(0f, k.rong)
    }
}