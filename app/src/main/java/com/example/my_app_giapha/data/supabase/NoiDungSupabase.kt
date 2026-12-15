package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.DanhSachThanhTuu
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.TieuSuVaBinhLuan
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Phần nội dung của SupabaseKho (GD-09a/b, 10): tiểu sử, bình luận, thành tựu.
 * Quyền kiểm ở server: mọi thành viên đang hoạt động xem được (Khách tạm bị chặn nếu không gian riêng tư);
 * viết tiểu sử và thành tựu chỉ Admin/Quản lý; bình luận cho Admin, Quản lý, Thành viên; xóa bình luận của mình hoặc Admin/Quản lý.
 */
internal class NoiDungSupabase(private val client: SupabaseClient) {

    suspend fun tieuSuVaBinhLuan(idO: Int): Kq<TieuSuVaBinhLuan> = goiMayChu {
        val dto = client.postgrest
            .rpc("tieu_su_va_binh_luan", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<TieuSuVaBinhLuanDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun luuTieuSu(idO: Int, noiDung: String): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("luu_tieu_su", buildJsonObject {
            put("p_id_o", idO)
            put("p_noi_dung", noiDung)
        })
        Kq.Ok(Unit)
    }

    suspend fun themBinhLuan(idO: Int, noiDung: String): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("them_binh_luan", buildJsonObject {
            put("p_id_o", idO)
            put("p_noi_dung", noiDung)
        })
        Kq.Ok(Unit)
    }

    suspend fun xoaBinhLuan(idBinhLuan: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("xoa_binh_luan", buildJsonObject { put("p_id", idBinhLuan) })
        Kq.Ok(Unit)
    }

    suspend fun thanhTuuCua(idO: Int): Kq<DanhSachThanhTuu> = goiMayChu {
        val dto = client.postgrest
            .rpc("thanh_tuu_cua", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<DanhSachThanhTuuDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun themThanhTuu(idO: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("them_thanh_tuu", buildJsonObject {
            put("p_id_o", idO)
            put("p_ten", ten)
            put("p_nam", nam)
            put("p_mo_ta", moTa)
        })
        Kq.Ok(Unit)
    }

    suspend fun suaThanhTuu(idThanhTuu: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("sua_thanh_tuu", buildJsonObject {
            put("p_id", idThanhTuu)
            put("p_ten", ten)
            put("p_nam", nam)
            put("p_mo_ta", moTa)
        })
        Kq.Ok(Unit)
    }

    suspend fun xoaThanhTuu(idThanhTuu: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("xoa_thanh_tuu", buildJsonObject { put("p_id", idThanhTuu) })
        Kq.Ok(Unit)
    }
}
