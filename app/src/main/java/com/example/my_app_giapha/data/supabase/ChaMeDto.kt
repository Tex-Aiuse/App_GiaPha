package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.DongQuanHeChaMe
import com.example.my_app_giapha.data.QuanHeChaMeCuaO
import com.example.my_app_giapha.model.LoaiQuanHe
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Kết quả của RPC quan_he_cha_me_cua (GD-12). */
@Serializable
internal data class QuanHeChaMeCuaODto(
    val o: OThanhVienDto,
    @SerialName("cha_me") val chaMe: List<DongQuanHeChaMeDto> = emptyList(),
    val con: List<DongQuanHeChaMeDto> = emptyList()
) {
    fun thanhModel() = QuanHeChaMeCuaO(
        o = o.thanhModel(),
        chaMe = chaMe.map { it.thanhModel() },
        con = con.map { it.thanhModel() }
    )
}

/** Một dòng ở GD-12: người ở đầu kia của quan hệ cha/mẹ–con. */
@Serializable
internal data class DongQuanHeChaMeDto(
    @SerialName("id_nguoi") val idNguoi: Int,
    @SerialName("ho_ten") val hoTen: String,
    @SerialName("con_song") val conSong: Boolean = true,
    val loai: String,
    @SerialName("ngay_xac_lap") val ngayXacLap: String? = null,
    val anh: AvatarDto? = null
) {
    fun thanhModel() = DongQuanHeChaMe(
        idNguoi = idNguoi,
        hoTen = hoTen,
        conSong = conSong,
        loai = LoaiQuanHe.fromDb(loai),
        ngayXacLap = ngayXacLap?.let { LocalDate.parse(it) },
        anh = anh?.thanhModel()
    )
}
