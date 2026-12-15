package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.model.LoaiDangNhap
import com.example.my_app_giapha.model.LoaiTaiKhoan
import com.example.my_app_giapha.model.TaiKhoan
import com.example.my_app_giapha.model.TrangThaiTaiKhoan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

/** Một dòng tai_khoan do các RPC trả về (không có mat_khau, auth_uid). */
@Serializable
internal data class TaiKhoanDto(
    @SerialName("id_tai_khoan") val idTaiKhoan: Int,
    @SerialName("ten_hien_thi") val tenHienThi: String,
    val sdt: String,
    val email: String? = null,
    @SerialName("loai_dang_nhap") val loaiDangNhap: String,
    @SerialName("trang_thai_tai_khoan") val trangThai: String,
    @SerialName("loai_tai_khoan") val loaiTaiKhoan: String,
    @SerialName("ngay_tao") val ngayTao: String,
    @SerialName("lan_dang_nhap_cuoi") val lanDangNhapCuoi: String? = null
) {
    fun thanhModel() = TaiKhoan(
        idTaiKhoan = idTaiKhoan,
        tenHienThi = tenHienThi,
        sdt = sdt,
        email = email,
        loaiDangNhap = LoaiDangNhap.fromDb(loaiDangNhap),
        trangThai = TrangThaiTaiKhoan.fromDb(trangThai),
        loaiTaiKhoan = LoaiTaiKhoan.fromDb(loaiTaiKhoan),
        ngayTao = gioTrenMay(ngayTao),
        lanDangNhapCuoi = lanDangNhapCuoi?.let { gioTrenMay(it) }
    )
}

/** timestamptz ("2026-12-15T00:23:21.06+00:00") -> giờ địa phương của máy. */
internal fun gioTrenMay(s: String): LocalDateTime =
    OffsetDateTime.parse(s).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
