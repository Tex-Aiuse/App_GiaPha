package com.example.my_app_giapha.data

/**
 * Cửa duy nhất để lấy dữ liệu cứng. FakeRepository (bước 5) chỉ đọc từ đây.
 * Dữ liệu gốc lấy từ GiaPha_DuLieuMau.sql: 30 tài khoản, 4 không gian, 84 Ô.
 */
object DuLieuMau {
    /** OTP cố định của bản hardcode. */
    const val OTP = "123456"

    val taiKhoan = TaiKhoanMau.taiKhoan
    val maXacThuc = TaiKhoanMau.maXacThuc
    val khongGian = TaiKhoanMau.khongGian
    val thanVien = TaiKhoanMau.thanVien
    val maCode = TaiKhoanMau.maCode

    val oThanhVien = OThanhVienMau.oThanhVien
    val avatar = OThanhVienMau.avatar
    val cuocDoi = OThanhVienMau.cuocDoi
    val binhLuan = OThanhVienMau.binhLuan
    val thanhTuu = OThanhVienMau.thanhTuu

    val quanHeChaMe = QuanHeMau.quanHeChaMe
    val honNhan = QuanHeMau.honNhan
}