package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.BoLocKhongGian
import com.example.my_app_giapha.data.ChiTietKhongGianHeThong
import com.example.my_app_giapha.data.ChiTietTaiKhoan
import com.example.my_app_giapha.data.DuLieuCay
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.TrangKhongGianHeThong
import com.example.my_app_giapha.data.TrangTaiKhoan
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Phần AdminApp của SupabaseKho (GD-21 đến GD-25): danh_sach_tai_khoan, chi_tiet_tai_khoan, cam_tai_khoan,
 * go_cam_tai_khoan, danh_sach_khong_gian_he_thong, chi_tiet_khong_gian_he_thong, du_lieu_cay_cho_admin_app,
 * xoa_khong_gian_he_thong. Chỉ tài khoản AdminApp (server kiểm ở mọi hàm). Xóa không gian dọn dữ liệu đúng thứ tự
 * trong một giao dịch và chạy lại an toàn (không gian đã xóa coi như thành công). Lý do xóa chỉ kiểm tra, không lưu.
 */
internal class AdminAppSupabase(private val client: SupabaseClient) {

    suspend fun danhSachTaiKhoan(tuKhoaSdt: String, trang: Int): Kq<TrangTaiKhoan> = goiMayChu {
        val dto = client.postgrest
            .rpc("danh_sach_tai_khoan", buildJsonObject {
                put("p_tu_khoa_sdt", tuKhoaSdt)
                put("p_trang", trang)
            })
            .decodeAs<TrangTaiKhoanDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun chiTietTaiKhoan(idTaiKhoan: Int): Kq<ChiTietTaiKhoan> = goiMayChu {
        val dto = client.postgrest
            .rpc("chi_tiet_tai_khoan", buildJsonObject { put("p_id_tai_khoan", idTaiKhoan) })
            .decodeAs<ChiTietTaiKhoanDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun camTaiKhoan(idTaiKhoan: Int): Kq<Unit> = tacDongTaiKhoan("cam_tai_khoan", idTaiKhoan)

    suspend fun goCamTaiKhoan(idTaiKhoan: Int): Kq<Unit> = tacDongTaiKhoan("go_cam_tai_khoan", idTaiKhoan)

    private suspend fun tacDongTaiKhoan(rpc: String, idTaiKhoan: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc(rpc, buildJsonObject { put("p_id_tai_khoan", idTaiKhoan) })
        Kq.Ok(Unit)
    }

    suspend fun danhSachKhongGian(loc: BoLocKhongGian, trang: Int): Kq<TrangKhongGianHeThong> = goiMayChu {
        val dto = client.postgrest
            .rpc("danh_sach_khong_gian_he_thong", buildJsonObject {
                put("p_ten", loc.ten)
                put("p_ten_chu", loc.tenChu)
                put("p_sdt_chu", loc.sdtChu)
                put("p_tu_ngay", loc.tuNgay?.toString())
                put("p_den_ngay", loc.denNgay?.toString())
                put("p_trang", trang)
            })
            .decodeAs<TrangKhongGianHeThongDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun chiTietKhongGian(idKhongGian: Int): Kq<ChiTietKhongGianHeThong> = goiMayChu {
        val dto = client.postgrest
            .rpc("chi_tiet_khong_gian_he_thong", buildJsonObject { put("p_id_khong_gian", idKhongGian) })
            .decodeAs<ChiTietKhongGianHeThongDto>()
        AnhMayChu.taiTruoc(client, dto.duongAnh())
        Kq.Ok(dto.thanhModel())
    }

    /** Như CaiDatSupabase.xoaKhongGian: RPC thành công rồi mới dọn file ảnh; NonCancellable để chạy xong khi màn hình đóng. */
    suspend fun xoaKhongGian(idKhongGian: Int, lyDo: String): Kq<Unit> = goiMayChu {
        withContext(NonCancellable) {
            client.postgrest.rpc("xoa_khong_gian_he_thong", buildJsonObject {
                put("p_id_khong_gian", idKhongGian)
                put("p_ly_do", lyDo)
            })
            AnhMayChu.donKhongGian(client, idKhongGian)
            Kq.Ok(Unit)
        }
    }

    suspend fun duLieuCay(idKhongGian: Int): Kq<DuLieuCay> = goiMayChu {
        val dto = client.postgrest
            .rpc("du_lieu_cay_cho_admin_app", buildJsonObject { put("p_id_khong_gian", idKhongGian) })
            .decodeAs<DuLieuCayDto>()
        AnhMayChu.taiTruoc(client, dto.duongAnh())
        Kq.Ok(dto.thanhModel())
    }
}
