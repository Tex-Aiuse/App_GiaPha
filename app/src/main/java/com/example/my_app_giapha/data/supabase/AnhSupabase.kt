package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.AnhDaiDienO
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.LoiApp
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File

/**
 * Phần ảnh đại diện của SupabaseKho (GD-11): anh_dai_dien_cua, chuan_bi_tai_anh, them_anh_dai_dien, sua_kieu_anh, dung_lai_anh.
 * Chỉ Admin/Quản lý. Thêm ảnh: xin tên file ở server -> nén (tối đa khoảng 300 KB) -> tải lên bucket riêng tư
 * -> ghi dòng avatar (server chỉ nhận khi file đã có trong bucket và đúng tên được cấp cho Ô đó).
 */
internal class AnhSupabase(private val client: SupabaseClient) {

    suspend fun anhDaiDienCua(idO: Int): Kq<AnhDaiDienO> = goiMayChu {
        val dto = client.postgrest
            .rpc("anh_dai_dien_cua", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<AnhDaiDienODto>()
        AnhMayChu.taiTruoc(client, dto.duongAnh())
        Kq.Ok(dto.thanhModel())
    }

    /** duongDanAnh: file ảnh đã cắt trên máy (bắt đầu bằng "/"). */
    suspend fun themAnhDaiDien(idO: Int, duongDanAnh: String, loaiKhung: String, hieuUng: String): Kq<Unit> = goiMayChu {
        val tep = File(duongDanAnh)
        val byte = withContext(Dispatchers.IO) { NenAnh.nen(tep) }
            ?: return@goiMayChu Kq.Loi(LoiApp.DU_LIEU_KHONG_HOP_LE, "Không đọc được ảnh để lưu")
        val duong = client.postgrest
            .rpc("chuan_bi_tai_anh", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<String>()
        client.storage.from(AnhMayChu.BUCKET).upload(duong, byte) { upsert = false }
        client.postgrest.rpc("them_anh_dai_dien", buildJsonObject {
            put("p_id_o", idO)
            put("p_duong_dan", duong)
            put("p_khung", loaiKhung)
            put("p_hieu_ung", hieuUng)
        })
        withContext(Dispatchers.IO) { AnhMayChu.chepVaoCache(duong, tep) }
        Kq.Ok(Unit)
    }

    suspend fun suaKieuAnh(idAvatar: Int, loaiKhung: String, hieuUng: String): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("sua_kieu_anh", buildJsonObject {
            put("p_id", idAvatar)
            put("p_khung", loaiKhung)
            put("p_hieu_ung", hieuUng)
        })
        Kq.Ok(Unit)
    }

    suspend fun dungLaiAnh(idAvatar: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("dung_lai_anh", buildJsonObject { put("p_id", idAvatar) })
        Kq.Ok(Unit)
    }
}
