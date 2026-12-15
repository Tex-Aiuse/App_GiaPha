package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.ChieuQuanHe
import com.example.my_app_giapha.data.KetQuaTim
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.QuanHeChaMeCuaO
import com.example.my_app_giapha.model.LoaiQuanHe
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDate

/**
 * Phần quan hệ cha/mẹ–con của SupabaseKho (GD-12): quan_he_cha_me_cua, tim_ung_vien_cha_me,
 * them_quan_he_cha_me, sua_quan_he_cha_me, xoa_quan_he_cha_me. Chỉ Admin, Quản lý.
 * Server chặn: trùng dòng, vòng lặp huyết thống (tính cả dòng đang ẩn), quá một cha ruột hoặc một mẹ ruột,
 * ngày xác lập ở tương lai. Mỗi lệnh ghi là một giao dịch và xếp hàng theo không gian để hai người
 * thêm cùng lúc không tạo vòng lặp.
 */
internal class ChaMeSupabase(private val client: SupabaseClient) {

    suspend fun quanHeChaMeCua(idO: Int): Kq<QuanHeChaMeCuaO> = goiMayChu {
        val dto = client.postgrest
            .rpc("quan_he_cha_me_cua", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<QuanHeChaMeCuaODto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun timUngVien(idO: Int, chieu: ChieuQuanHe, tuKhoa: String): Kq<List<KetQuaTim>> = goiMayChu {
        val ds = client.postgrest
            .rpc("tim_ung_vien_cha_me", buildJsonObject {
                put("p_id_o", idO)
                put("p_chieu", chieu.db())
                put("p_tu_khoa", tuKhoa)
            })
            .decodeAs<List<KetQuaTimDto>>()
        Kq.Ok(ds.map { it.thanhModel() })
    }

    suspend fun them(
        idO: Int, chieu: ChieuQuanHe, idNguoiKia: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?
    ): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("them_quan_he_cha_me", buildJsonObject {
            put("p_id_o", idO)
            put("p_chieu", chieu.db())
            put("p_id_nguoi_kia", idNguoiKia)
            put("p_loai", loai.db)
            put("p_ngay_xac_lap", ngayXacLap?.toString())
        })
        Kq.Ok(Unit)
    }

    suspend fun sua(idCon: Int, idPhuHuynh: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("sua_quan_he_cha_me", buildJsonObject {
            put("p_id_con", idCon)
            put("p_id_phu_huynh", idPhuHuynh)
            put("p_loai", loai.db)
            put("p_ngay_xac_lap", ngayXacLap?.toString())
        })
        Kq.Ok(Unit)
    }

    suspend fun xoa(idCon: Int, idPhuHuynh: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("xoa_quan_he_cha_me", buildJsonObject {
            put("p_id_con", idCon)
            put("p_id_phu_huynh", idPhuHuynh)
        })
        Kq.Ok(Unit)
    }

    private fun ChieuQuanHe.db() = when (this) {
        ChieuQuanHe.LA_CON -> "LaCon"
        ChieuQuanHe.LA_PHU_HUYNH -> "LaPhuHuynh"
    }
}
