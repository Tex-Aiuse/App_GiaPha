package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.DanhSachThanhVien
import com.example.my_app_giapha.data.DongThanhVien
import com.example.my_app_giapha.data.KetQuaTimSdt
import com.example.my_app_giapha.model.MaCode
import com.example.my_app_giapha.model.VaiTro
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Kết quả của RPC danh_sach_thanh_vien (GD-14). */
@Serializable
internal data class DanhSachThanhVienDto(
    @SerialName("khong_gian") val khongGian: KhongGianDto,
    val toi: ThanVienDto,
    @SerialName("thanh_vien") val thanhVien: List<DongThanhVienDto> = emptyList()
) {
    /** Mọi đường dẫn ảnh trong kết quả, để tải trước về máy (ảnh lưu ở Storage, xem AnhMayChu). */
    fun duongAnh(): List<String?> = thanhVien.map { it.anhO?.duongDanAnh }

    /** Thứ tự như bản Fake: người bị chặn xếp cuối, rồi theo vai trò, rồi theo tên. */
    fun thanhModel() = DanhSachThanhVien(
        khongGian = khongGian.thanhModel(),
        toi = toi.thanhModel(),
        thanhVien = thanhVien.map { it.thanhModel() }
            .sortedWith(compareBy({ it.biChan }, { it.vaiTro.ordinal }, { it.tenHienThi }))
    )
}

@Serializable
internal data class DongThanhVienDto(
    @SerialName("id_tai_khoan") val idTaiKhoan: Int,
    @SerialName("ten_hien_thi") val tenHienThi: String,
    @SerialName("vai_tro") val vaiTro: String,
    @SerialName("bi_chan") val biChan: Boolean = false,
    @SerialName("id_o") val idO: Int? = null,
    @SerialName("ho_ten_o") val hoTenO: String? = null,
    @SerialName("anh_o") val anhO: AvatarDto? = null
) {
    fun thanhModel() = DongThanhVien(
        idTaiKhoan = idTaiKhoan,
        tenHienThi = tenHienThi,
        vaiTro = VaiTro.fromDb(vaiTro),
        biChan = biChan,
        idO = idO,
        hoTenO = hoTenO,
        anhO = anhO?.thanhModel()
    )
}

/** Kết quả của RPC tim_tai_khoan_theo_sdt (GD-15). RPC trả null nếu không có tài khoản nào khớp. */
@Serializable
internal data class KetQuaTimSdtDto(
    @SerialName("id_tai_khoan") val idTaiKhoan: Int,
    @SerialName("ten_hien_thi") val tenHienThi: String,
    val sdt: String,
    @SerialName("vai_tro_hien_tai") val vaiTroHienTai: String? = null,
    @SerialName("bi_chan") val biChan: Boolean = false
) {
    fun thanhModel() = KetQuaTimSdt(
        idTaiKhoan = idTaiKhoan,
        tenHienThi = tenHienThi,
        sdt = sdt,
        vaiTroHienTai = vaiTroHienTai?.let { VaiTro.fromDb(it) },
        biChan = biChan
    )
}

/** Một dòng ma_code do RPC tao_ma_moi trả về (to_jsonb). */
@Serializable
internal data class MaCodeDto(
    val ma: String,
    @SerialName("id_khong_gian") val idKhongGian: Int,
    @SerialName("id_nguoi_tao") val idNguoiTao: Int,
    @SerialName("ngay_tao") val ngayTao: String,
    @SerialName("ngay_het_han") val ngayHetHan: String,
    @SerialName("da_su_dung") val daSuDung: Boolean = false,
    @SerialName("id_nguoi_da_dung") val idNguoiDaDung: Int? = null,
    @SerialName("ngay_su_dung") val ngaySuDung: String? = null
) {
    fun thanhModel() = MaCode(
        ma = ma,
        idKhongGian = idKhongGian,
        idNguoiTao = idNguoiTao,
        ngayTao = gioTrenMay(ngayTao),
        ngayHetHan = gioTrenMay(ngayHetHan),
        daSuDung = daSuDung,
        idNguoiDaDung = idNguoiDaDung,
        ngaySuDung = ngaySuDung?.let { gioTrenMay(it) }
    )
}
