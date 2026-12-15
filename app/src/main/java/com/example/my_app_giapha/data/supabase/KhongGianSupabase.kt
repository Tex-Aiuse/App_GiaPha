package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.KhongGianCuaToi
import com.example.my_app_giapha.data.LoiApp
import com.example.my_app_giapha.model.KhongGian
import com.example.my_app_giapha.model.ThanVienTrongKGian
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Phần không gian của SupabaseKho (GD-03, 05). Mọi thứ đi qua RPC: danh_sach_khong_gian, tao_khong_gian,
 * vao_bang_ma, vai_tro_cua_toi. Người gọi được server xác định từ phiên đăng nhập; tài khoản bị khóa bị chặn ở server.
 */
internal class KhongGianSupabase(private val client: SupabaseClient) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun danhSach(tuKhoa: String): Kq<List<KhongGianCuaToi>> = goiMayChu {
        val ds = client.postgrest
            .rpc("danh_sach_khong_gian", buildJsonObject { put("p_tu_khoa", tuKhoa) })
            .decodeAs<List<KhongGianCuaToiDto>>()
        Kq.Ok(ds.map { it.thanhModel() })
    }

    suspend fun tao(ten: String): Kq<KhongGian> = goiMayChu {
        if (ten.isBlank()) return@goiMayChu Kq.Loi(LoiApp.DU_LIEU_KHONG_HOP_LE, "Vui lòng nhập tên không gian")
        val dto = client.postgrest
            .rpc("tao_khong_gian", buildJsonObject { put("p_ten", ten) })
            .decodeAs<KhongGianDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun vaoBangMa(ma: String): Kq<KhongGian> = goiMayChu {
        val dto = client.postgrest
            .rpc("vao_bang_ma", buildJsonObject { put("p_ma", ma) })
            .decodeAs<KhongGianDto>()
        Kq.Ok(dto.thanhModel())
    }

    /**
     * Vai trò của mình trong một không gian. KhoDuLieu.vaiTroCuaToi không có kênh báo lỗi nên mọi sự cố
     * (mất mạng, tài khoản bị khóa...) đều coi như "không phải thành viên" (null): các màn hình sẽ tự đóng.
     */
    suspend fun vaiTroCuaToi(idKhongGian: Int): ThanVienTrongKGian? = try {
        val body = client.postgrest
            .rpc("vai_tro_cua_toi", buildJsonObject { put("p_id_khong_gian", idKhongGian) })
            .data.trim()
        val phanTu = if (body.isEmpty()) JsonNull else json.parseToJsonElement(body)
        if (phanTu is JsonNull) null
        else json.decodeFromJsonElement(ThanVienDto.serializer(), phanTu).thanhModel()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
