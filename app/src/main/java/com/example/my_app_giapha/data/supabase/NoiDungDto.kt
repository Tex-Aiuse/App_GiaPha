package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.AnhDaiDienO
import com.example.my_app_giapha.data.DanhSachThanhTuu
import com.example.my_app_giapha.data.DongBinhLuan
import com.example.my_app_giapha.data.TieuSuO
import com.example.my_app_giapha.data.TieuSuVaBinhLuan
import com.example.my_app_giapha.model.ThanhTuu
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Kết quả của RPC tieu_su_va_binh_luan. Server chỉ gửi cccd của Ô cho Admin và Quản lý. */
@Serializable
internal data class TieuSuVaBinhLuanDto(
    val o: OThanhVienDto,
    val toi: ThanVienDto,
    @SerialName("tieu_su") val tieuSu: TieuSuODto? = null,
    @SerialName("binh_luan") val binhLuan: List<DongBinhLuanDto> = emptyList()
) {
    fun thanhModel() = TieuSuVaBinhLuan(
        o = o.thanhModel(),
        toi = toi.thanhModel(),
        tieuSu = tieuSu?.thanhModel(),
        binhLuan = binhLuan.map { it.thanhModel() }
    )
}

@Serializable
internal data class TieuSuODto(
    @SerialName("noi_dung") val noiDung: String,
    @SerialName("ten_nguoi_viet") val tenNguoiViet: String,
    @SerialName("ngay_cap_nhat") val ngayCapNhat: String
) {
    fun thanhModel() = TieuSuO(noiDung, tenNguoiViet, gioTrenMay(ngayCapNhat))
}

@Serializable
internal data class DongBinhLuanDto(
    val id: Int,
    @SerialName("id_nguoi") val idNguoi: Int,
    @SerialName("ten_nguoi") val tenNguoi: String,
    @SerialName("noi_dung") val noiDung: String,
    @SerialName("thoi_gian") val thoiGian: String,
    @SerialName("xoa_duoc") val xoaDuoc: Boolean
) {
    fun thanhModel() = DongBinhLuan(id, idNguoi, tenNguoi, noiDung, gioTrenMay(thoiGian), xoaDuoc)
}

/** Kết quả của RPC thanh_tuu_cua. ds đã xếp theo năm giảm dần, không có năm nằm cuối. */
@Serializable
internal data class DanhSachThanhTuuDto(
    val o: OThanhVienDto,
    val toi: ThanVienDto,
    val ds: List<ThanhTuuDto> = emptyList()
) {
    fun thanhModel() = DanhSachThanhTuu(o.thanhModel(), toi.thanhModel(), ds.map { it.thanhModel() })
}

@Serializable
internal data class ThanhTuuDto(
    @SerialName("id_thanh_tuu") val idThanhTuu: Int,
    @SerialName("id_o_thanh_vien") val idOThanhVien: Int,
    @SerialName("ten_thanh_tuu") val tenThanhTuu: String,
    @SerialName("mo_ta") val moTa: String? = null,
    val nam: Int? = null
) {
    fun thanhModel() = ThanhTuu(idThanhTuu, idOThanhVien, tenThanhTuu, moTa, nam)
}

/** Kết quả của RPC anh_dai_dien_cua. */
@Serializable
internal data class AnhDaiDienODto(
    val o: OThanhVienDto,
    val toi: ThanVienDto,
    @SerialName("dang_dung") val dangDung: AvatarDto? = null,
    @SerialName("lich_su") val lichSu: List<AvatarDto> = emptyList()
) {
    /** Mọi đường dẫn ảnh trong kết quả, để tải trước về máy. */
    fun duongAnh(): List<String?> = listOf(dangDung?.duongDanAnh) + lichSu.map { it.duongDanAnh }

    fun thanhModel() = AnhDaiDienO(
        o = o.thanhModel(),
        toi = toi.thanhModel(),
        dangDung = dangDung?.thanhModel(),
        lichSu = lichSu.map { it.thanhModel() }
    )
}
