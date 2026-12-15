package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.ChiTietO
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.TacDongXoa
import com.example.my_app_giapha.model.OThanhVien
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDate

/**
 * Phần chi tiết Ô của SupabaseKho (GD-08): chi_tiet_o, dat_tu_vong, dat_truong_toc, xem_truoc_xoa_o, xoa_o.
 * Quyền kiểm ở server: đã đăng nhập, chưa bị khóa, là thành viên đang hoạt động; Khách tạm không vào không gian riêng tư;
 * tử vong chỉ Admin/Quản lý; Trưởng tộc chỉ Admin; xem trước và xóa Ô chỉ Admin/Quản lý.
 * xoa_o chạy trong một giao dịch ở server (không có ON DELETE CASCADE nên xóa dữ liệu riêng của Ô theo thứ tự).
 */
internal class ChiTietOSupabase(private val client: SupabaseClient) {

    suspend fun chiTietO(idO: Int): Kq<ChiTietO> = goiMayChu {
        val dto = client.postgrest
            .rpc("chi_tiet_o", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<ChiTietODto>()
        AnhMayChu.taiTruoc(client, dto.duongAnh())
        Kq.Ok(dto.thanhModel())
    }

    suspend fun datTuVong(idO: Int, conSong: Boolean, ngayMat: LocalDate?): Kq<OThanhVien> = goiMayChu {
        val dto = client.postgrest
            .rpc("dat_tu_vong", buildJsonObject {
                put("p_id_o", idO)
                put("p_con_song", conSong)
                put("p_ngay_mat", ngayMat?.toString())
            })
            .decodeAs<OThanhVienDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun datTruongToc(idO: Int, laTruongToc: Boolean): Kq<OThanhVien> = goiMayChu {
        val dto = client.postgrest
            .rpc("dat_truong_toc", buildJsonObject {
                put("p_id_o", idO)
                put("p_la_truong_toc", laTruongToc)
            })
            .decodeAs<OThanhVienDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun xemTruocXoaO(idO: Int): Kq<TacDongXoa> = goiMayChu {
        val dto = client.postgrest
            .rpc("xem_truoc_xoa_o", buildJsonObject { put("p_id_o", idO) })
            .decodeAs<TacDongXoaDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun xoaO(idO: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("xoa_o", buildJsonObject { put("p_id_o", idO) })
        Kq.Ok(Unit)
    }
}
