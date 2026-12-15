package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.HonNhanCuaO
import com.example.my_app_giapha.data.KetQuaTim
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.model.TrangThaiHonNhan
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDate

/**
 * Phần hôn nhân của SupabaseKho (GD-13): hon_nhan_cua, tim_ung_vien_hon_nhan, them_hon_nhan, sua_hon_nhan, xoa_hon_nhan.
 * Chỉ Admin, Quản lý. Server chặn: trùng cặp (kể cả đảo chồng/vợ), thứ tự < 1, ngày cưới/ly hôn sai.
 * Chỉ ghi dòng hôn nhân: không đụng quan hệ cha/mẹ–con, không xóa Ô, không đổi cờ ẩn/hiện.
 */
internal class HonNhanSupabase(private val client: SupabaseClient) {

    suspend fun honNhanCua(idO: Int): Kq<HonNhanCuaO> = goiMayChu {
        val dto = client.postgrest
            .rpc("hon_nhan_cua", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<HonNhanCuaODto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun timUngVien(idO: Int, tuKhoa: String): Kq<List<KetQuaTim>> = goiMayChu {
        val ds = client.postgrest
            .rpc("tim_ung_vien_hon_nhan", buildJsonObject {
                put("p_id_o", idO)
                put("p_tu_khoa", tuKhoa)
            })
            .decodeAs<List<KetQuaTimDto>>()
        Kq.Ok(ds.map { it.thanhModel() })
    }

    suspend fun them(idO: Int, idNguoiKia: Int, ngayCoi: LocalDate?, thuTu: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("them_hon_nhan", buildJsonObject {
            put("p_id_o", idO)
            put("p_id_nguoi_kia", idNguoiKia)
            put("p_ngay_coi", ngayCoi?.toString())
            put("p_thu_tu", thuTu)
        })
        Kq.Ok(Unit)
    }

    suspend fun sua(
        id: Int, ngayCoi: LocalDate?, trangThai: TrangThaiHonNhan, ngayLyHon: LocalDate?, thuTu: Int
    ): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("sua_hon_nhan", buildJsonObject {
            put("p_id", id)
            put("p_ngay_coi", ngayCoi?.toString())
            put("p_trang_thai", trangThai.db)
            put("p_ngay_ly_hon", ngayLyHon?.toString())
            put("p_thu_tu", thuTu)
        })
        Kq.Ok(Unit)
    }

    suspend fun xoa(id: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("xoa_hon_nhan", buildJsonObject { put("p_id", id) })
        Kq.Ok(Unit)
    }
}
