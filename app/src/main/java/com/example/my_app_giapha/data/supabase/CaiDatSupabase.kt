package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.model.KhongGian
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Phần cài đặt không gian và quản lý vai trò của SupabaseKho (GD-18, GD-19): doi_ten_khong_gian, dat_rieng_tu,
 * xoa_khong_gian (kèm dọn file ảnh), cap_quan_ly, ha_xuong_thanh_vien, chan_thanh_vien, go_chan. Chỉ Admin (server kiểm tra);
 * không tác động lên Admin hay chính mình. Xóa không gian dọn dữ liệu đúng thứ tự trong một giao dịch.
 */
internal class CaiDatSupabase(private val client: SupabaseClient) {

    suspend fun doiTen(idKhongGian: Int, ten: String): Kq<KhongGian> = goiMayChu {
        val dto = client.postgrest
            .rpc("doi_ten_khong_gian", buildJsonObject {
                put("p_id_khong_gian", idKhongGian)
                put("p_ten", ten)
            })
            .decodeAs<KhongGianDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun datRiengTu(idKhongGian: Int, bat: Boolean): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("dat_rieng_tu", buildJsonObject {
            put("p_id_khong_gian", idKhongGian)
            put("p_bat", bat)
        })
        Kq.Ok(Unit)
    }

    /**
     * Xóa dữ liệu bằng RPC, thành công rồi mới dọn file ảnh trong Storage (RPC lỗi thì không đụng tới ảnh).
     * NonCancellable: màn hình đóng giữa chừng thì RPC và việc dọn ảnh vẫn chạy xong.
     */
    suspend fun xoaKhongGian(idKhongGian: Int): Kq<Unit> = goiMayChu {
        withContext(NonCancellable) {
            client.postgrest.rpc("xoa_khong_gian", buildJsonObject { put("p_id_khong_gian", idKhongGian) })
            AnhMayChu.donKhongGian(client, idKhongGian)
            Kq.Ok(Unit)
        }
    }

    suspend fun capQuanLy(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = tacDongThanhVien("cap_quan_ly", idKhongGian, idTaiKhoan)

    suspend fun haXuongThanhVien(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = tacDongThanhVien("ha_xuong_thanh_vien", idKhongGian, idTaiKhoan)

    suspend fun goChan(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = tacDongThanhVien("go_chan", idKhongGian, idTaiKhoan)

    suspend fun chanThanhVien(idKhongGian: Int, idTaiKhoan: Int, lyDo: String?): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("chan_thanh_vien", buildJsonObject {
            put("p_id_khong_gian", idKhongGian)
            put("p_id_tai_khoan", idTaiKhoan)
            put("p_ly_do", lyDo)
        })
        Kq.Ok(Unit)
    }

    /** Ba RPC cùng dạng (id không gian, id tài khoản), không có kết quả trả về. */
    private suspend fun tacDongThanhVien(rpc: String, idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc(rpc, buildJsonObject {
            put("p_id_khong_gian", idKhongGian)
            put("p_id_tai_khoan", idTaiKhoan)
        })
        Kq.Ok(Unit)
    }
}
