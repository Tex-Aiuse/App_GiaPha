package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.KhongGianCuaToi
import com.example.my_app_giapha.model.KhongGian
import com.example.my_app_giapha.model.ThanVienTrongKGian
import com.example.my_app_giapha.model.TrangThaiThanhVien
import com.example.my_app_giapha.model.VaiTro
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Một dòng khong_gian do RPC trả về (to_jsonb). */
@Serializable
internal data class KhongGianDto(
    @SerialName("id_khong_gian") val idKhongGian: Int,
    @SerialName("ten_khong_gian") val tenKhongGian: String,
    @SerialName("id_nguoi_tao") val idNguoiTao: Int,
    @SerialName("ngay_tao") val ngayTao: String,
    @SerialName("che_do_rieng_tu") val cheDoRiengTu: Boolean = false
) {
    fun thanhModel() = KhongGian(
        idKhongGian = idKhongGian,
        tenKhongGian = tenKhongGian,
        idNguoiTao = idNguoiTao,
        ngayTao = gioTrenMay(ngayTao),
        cheDoRiengTu = cheDoRiengTu
    )
}

/** Một phần tử của danh_sach_khong_gian: không gian kèm vai trò của người đang đăng nhập. */
@Serializable
internal data class KhongGianCuaToiDto(
    @SerialName("khong_gian") val khongGian: KhongGianDto,
    @SerialName("vai_tro") val vaiTro: String
) {
    fun thanhModel() = KhongGianCuaToi(khongGian.thanhModel(), VaiTro.fromDb(vaiTro))
}

/** Một dòng than_vien_trong_k_gian do RPC trả về (to_jsonb). */
@Serializable
internal data class ThanVienDto(
    @SerialName("id_than_vien_trong_k_gian") val idThanVienTrongKGian: Int,
    @SerialName("id_khong_gian") val idKhongGian: Int,
    @SerialName("id_tai_khoan") val idTaiKhoan: Int,
    @SerialName("vai_tro") val vaiTro: String,
    @SerialName("id_o_thanh_vien") val idOThanhVien: Int? = null,
    @SerialName("trang_thai") val trangThai: String,
    @SerialName("ngay_tham_gia") val ngayThamGia: String,
    @SerialName("ngay_cam") val ngayCam: String? = null,
    @SerialName("ly_do_cam") val lyDoCam: String? = null,
    @SerialName("id_nguoi_cam") val idNguoiCam: Int? = null
) {
    fun thanhModel() = ThanVienTrongKGian(
        idThanVienTrongKGian = idThanVienTrongKGian,
        idKhongGian = idKhongGian,
        idTaiKhoan = idTaiKhoan,
        vaiTro = VaiTro.fromDb(vaiTro),
        idOThanhVien = idOThanhVien,
        trangThai = TrangThaiThanhVien.fromDb(trangThai),
        ngayThamGia = gioTrenMay(ngayThamGia),
        ngayCam = ngayCam?.let { gioTrenMay(it) },
        lyDoCam = lyDoCam,
        idNguoiCam = idNguoiCam
    )
}
