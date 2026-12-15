package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.DanhSachThanhVien
import com.example.my_app_giapha.data.FormO
import com.example.my_app_giapha.data.KetQuaTim
import com.example.my_app_giapha.data.KetQuaTimSdt
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.QuanHeMoi
import com.example.my_app_giapha.model.MaCode
import com.example.my_app_giapha.model.OThanhVien
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Phần thành viên của SupabaseKho (GD-14 đến GD-17): danh_sach_thanh_vien, tim_tai_khoan_theo_sdt, moi_truc_tiep,
 * tao_ma_moi, tim_o_chua_gan, gan_o, them_o_va_gan. Quyền kiểm ở server (Admin/Quản lý; mã mời: mọi vai trò trừ Khách tạm);
 * thao tác nhiều bước (them_o_va_gan) nằm trong một giao dịch, lỗi thì không ghi gì.
 */
internal class ThanhVienSupabase(private val client: SupabaseClient) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun danhSach(idKhongGian: Int): Kq<DanhSachThanhVien> = goiMayChu {
        val dto = client.postgrest
            .rpc("danh_sach_thanh_vien", buildJsonObject { put("p_id_khong_gian", idKhongGian) })
            .decodeAs<DanhSachThanhVienDto>()
        AnhMayChu.taiTruoc(client, dto.duongAnh())
        Kq.Ok(dto.thanhModel())
    }

    /** Ok(null) = không có tài khoản nào khớp (RPC trả null). */
    suspend fun timTheoSdt(idKhongGian: Int, sdt: String): Kq<KetQuaTimSdt?> = goiMayChu {
        val body = client.postgrest
            .rpc("tim_tai_khoan_theo_sdt", buildJsonObject {
                put("p_id_khong_gian", idKhongGian)
                put("p_sdt", sdt)
            })
            .data.trim()
        val phanTu = if (body.isEmpty()) JsonNull else json.parseToJsonElement(body)
        val ketQua: KetQuaTimSdt? =
            if (phanTu is JsonNull) null
            else json.decodeFromJsonElement(KetQuaTimSdtDto.serializer(), phanTu).thanhModel()
        Kq.Ok(ketQua)
    }

    suspend fun moiTrucTiep(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("moi_truc_tiep", buildJsonObject {
            put("p_id_khong_gian", idKhongGian)
            put("p_id_tai_khoan", idTaiKhoan)
        })
        Kq.Ok(Unit)
    }

    suspend fun taoMaMoi(idKhongGian: Int): Kq<MaCode> = goiMayChu {
        val dto = client.postgrest
            .rpc("tao_ma_moi", buildJsonObject { put("p_id_khong_gian", idKhongGian) })
            .decodeAs<MaCodeDto>()
        Kq.Ok(dto.thanhModel())
    }

    suspend fun timOChuaGan(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>> = goiMayChu {
        val ds = client.postgrest
            .rpc("tim_o_chua_gan", buildJsonObject {
                put("p_id_khong_gian", idKhongGian)
                put("p_tu_khoa", tuKhoa)
            })
            .decodeAs<List<KetQuaTimDto>>()
        AnhMayChu.taiTruoc(client, ds.map { it.anh?.duongDanAnh })
        Kq.Ok(ds.map { it.thanhModel() })
    }

    suspend fun ganO(idKhongGian: Int, idTaiKhoan: Int, idO: Int): Kq<Unit> = goiMayChu {
        client.postgrest.rpc("gan_o", buildJsonObject {
            put("p_id_khong_gian", idKhongGian)
            put("p_id_tai_khoan", idTaiKhoan)
            put("p_id_o", idO)
        })
        Kq.Ok(Unit)
    }

    suspend fun themOVaGan(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi?, idTaiKhoan: Int): Kq<OThanhVien> = goiMayChu {
        val dto = client.postgrest
            .rpc("them_o_va_gan", buildJsonObject {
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
                put("p_id_tai_khoan", idTaiKhoan)
            })
            .decodeAs<OThanhVienDto>()
        Kq.Ok(dto.thanhModel())
    }
}
