package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.DongHonNhan
import com.example.my_app_giapha.data.HonNhanCuaO
import com.example.my_app_giapha.model.TrangThaiHonNhan
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Kết quả của RPC hon_nhan_cua (GD-13), đã xếp theo thứ tự hôn nhân. */
@Serializable
internal data class HonNhanCuaODto(
    val o: OThanhVienDto,
    val ds: List<DongHonNhanDto> = emptyList()
) {
    fun thanhModel() = HonNhanCuaO(o = o.thanhModel(), ds = ds.map { it.thanhModel() })
}

/** Một dòng ở GD-13: người ở đầu kia của cuộc hôn nhân (dù Ô đang xem là chồng hay vợ). */
@Serializable
internal data class DongHonNhanDto(
    val id: Int,
    @SerialName("id_nguoi") val idNguoi: Int,
    @SerialName("ho_ten") val hoTen: String,
    @SerialName("con_song") val conSong: Boolean = true,
    @SerialName("trang_thai") val trangThai: String,
    @SerialName("ngay_coi") val ngayCoi: String? = null,
    @SerialName("ngay_ly_hon") val ngayLyHon: String? = null,
    @SerialName("thu_tu") val thuTu: Int? = null,
    val anh: AvatarDto? = null
) {
    fun thanhModel() = DongHonNhan(
        id = id,
        idNguoi = idNguoi,
        hoTen = hoTen,
        conSong = conSong,
        trangThai = TrangThaiHonNhan.fromDb(trangThai),
        ngayCoi = ngayCoi?.let { LocalDate.parse(it) },
        ngayLyHon = ngayLyHon?.let { LocalDate.parse(it) },
        thuTu = thuTu,
        anh = anh?.thanhModel()
    )
}
