package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.KetQuaTim
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Một phần tử của các RPC tìm Ô (tim_o, về sau cả tìm ứng viên cha/mẹ, hôn nhân, Ô chưa gán). */
@Serializable
internal data class KetQuaTimDto(
    @SerialName("id_o") val idO: Int,
    @SerialName("ho_ten") val hoTen: String,
    @SerialName("ngu_canh") val nguCanh: String,
    @SerialName("so_hon_nhan") val soHonNhan: Int = 0,
    val anh: AvatarDto? = null
) {
    fun thanhModel() = KetQuaTim(
        idO = idO,
        hoTen = hoTen,
        nguCanh = nguCanh,
        soHonNhan = soHonNhan,
        anh = anh?.thanhModel()
    )
}
