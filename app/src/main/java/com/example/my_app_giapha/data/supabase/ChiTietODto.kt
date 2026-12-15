package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.ChiTietO
import com.example.my_app_giapha.data.NguoiLienQuan
import com.example.my_app_giapha.model.LoaiQuanHe
import com.example.my_app_giapha.model.TrangThaiHonNhan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Kết quả của RPC chi_tiet_o. Server chỉ gửi cccd cho Admin và Quản lý. */
@Serializable
internal data class ChiTietODto(
    val o: OThanhVienDto,
    val toi: ThanVienDto,
    @SerialName("cha_me") val chaMe: List<NguoiLienQuanDto> = emptyList(),
    @SerialName("vo_chong") val voChong: List<NguoiLienQuanDto> = emptyList(),
    val con: List<NguoiLienQuanDto> = emptyList(),
    @SerialName("anh_dang_dung") val anhDangDung: AvatarDto? = null
) {
    fun thanhModel() = ChiTietO(
        o = o.thanhModel(),
        toi = toi.thanhModel(),
        chaMe = chaMe.map { it.thanhModel { s -> LoaiQuanHe.fromDb(s).nhan } },
        voChong = voChong.map { it.thanhModel { s -> TrangThaiHonNhan.fromDb(s).nhan } },
        con = con.map { it.thanhModel { null } },
        anhDangDung = anhDangDung?.thanhModel()
    )
}

/** nhan: giá trị lưu trong CSDL (Ruot/Nuoi/Ke hoặc trạng thái hôn nhân); null với con. */
@Serializable
internal data class NguoiLienQuanDto(
    @SerialName("id_o") val idO: Int,
    @SerialName("ho_ten") val hoTen: String,
    @SerialName("con_song") val conSong: Boolean = true,
    val nhan: String? = null,
    val anh: AvatarDto? = null
) {
    fun thanhModel(doiNhan: (String) -> String?) = NguoiLienQuan(
        idO = idO,
        hoTen = hoTen,
        nhan = nhan?.let(doiNhan),
        conSong = conSong,
        anh = anh?.thanhModel()
    )
}
