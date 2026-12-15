package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.Kq
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Phần ẩn/hiện quan hệ của SupabaseKho (GD-06, GD-20): an_quan_he_cha_me, an_hon_nhan.
 * Chỉ Admin, Quản lý của không gian đó (server kiểm tra). Chỉ đổi cờ hien_thi_lien_ket, dữ liệu quan hệ vẫn nguyên.
 */
internal class HienAnSupabase(private val client: SupabaseClient) {

    suspend fun anQuanHeChaMe(idCon: Int, idPhuHuynh: List<Int>, an: Boolean): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("an_quan_he_cha_me", buildJsonObject {
            put("p_id_con", idCon)
            put("p_id_phu_huynh", JsonArray(idPhuHuynh.map { JsonPrimitive(it) }))
            put("p_an", an)
        })
        Kq.Ok(Unit)
    }

    suspend fun anHonNhan(idHonNhan: Int, an: Boolean): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("an_hon_nhan", buildJsonObject {
            put("p_id", idHonNhan)
            put("p_an", an)
        })
        Kq.Ok(Unit)
    }
}
