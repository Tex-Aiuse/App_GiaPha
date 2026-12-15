package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.FormO
import com.example.my_app_giapha.data.KetQuaTim
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.QuanHeMoi
import com.example.my_app_giapha.model.OThanhVien
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Phần thêm/sửa/tìm Ô của SupabaseKho (GD-07): them_o, sua_o, tim_o.
 * Kiểm tra form ở cả app (màn hình) lẫn server (them_o/sua_o kiểm lại: họ tên, CCCD/CMND, giới tính, ngày sinh/mất).
 * them_o ghi Ô và quan hệ trong một giao dịch: lỗi thì không ghi gì. Chỉ Admin, Quản lý.
 */
internal class OSupabase(private val client: SupabaseClient) {

    suspend fun themO(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi?): Kq<OThanhVien> = goiMayChu {
        val dto = client.postgrest
            .rpc("them_o", buildJsonObject {
                put("p_id_khong_gian", idKhongGian)
                put("p_ho_ten", f.hoTen)
                put("p_biet_danh", f.bietDanh)
                put("p_gioi_tinh", f.gioiTinh?.db)
                put("p_ngay_sinh", f.ngaySinh?.toString())
                put("p_que_quan", f.queQuan)
                put("p_cccd", f.cccd)
                put("p_con_song", f.conSong)
                put("p_ngay_mat", f.ngayMat?.toString())
                put("p_quan_he", quanHeJson(quanHe))
            })
            .decodeAs<OThanhVienDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun suaO(idO: Int, f: FormO): Kq<OThanhVien> = goiMayChu {
        val dto = client.postgrest
            .rpc("sua_o", buildJsonObject {
                put("p_id_o", idO)
                put("p_ho_ten", f.hoTen)
                put("p_biet_danh", f.bietDanh)
                put("p_gioi_tinh", f.gioiTinh?.db)
                put("p_ngay_sinh", f.ngaySinh?.toString())
                put("p_que_quan", f.queQuan)
                put("p_cccd", f.cccd)
                put("p_con_song", f.conSong)
                put("p_ngay_mat", f.ngayMat?.toString())
            })
            .decodeAs<OThanhVienDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun timO(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>> = goiMayChu {
        val ds = client.postgrest
            .rpc("tim_o", buildJsonObject {
                put("p_id_khong_gian", idKhongGian)
                put("p_tu_khoa", tuKhoa)
            })
            .decodeAs<List<KetQuaTimDto>>()
        Kq.Ok(ds.map { it.thanhModel() })
    }
}

/** Quan hệ gắn kèm khi tạo Ô, dạng JSON cho RPC them_o và them_o_va_gan. */
internal fun quanHeJson(q: QuanHeMoi?): JsonElement = when (q) {
    null -> JsonNull
    is QuanHeMoi.LaCon -> JsonObject(mapOf(
        "loai" to JsonPrimitive("LaCon"),
        "cha_me" to JsonArray(q.chaMe.map { c ->
            JsonObject(mapOf(
                "id_o" to JsonPrimitive(c.idO),
                "loai" to JsonPrimitive(c.loai.db),
                "ngay_xac_lap" to JsonPrimitive(c.ngayXacLap?.toString())
            ))
        })
    ))
    is QuanHeMoi.LaVoChong -> JsonObject(mapOf(
        "loai" to JsonPrimitive("LaVoChong"),
        "id_nguoi_kia" to JsonPrimitive(q.idNguoiKia),
        "ngay_cuoi" to JsonPrimitive(q.ngayCuoi?.toString()),
        "thu_tu" to JsonPrimitive(q.thuTu)
    ))
}
