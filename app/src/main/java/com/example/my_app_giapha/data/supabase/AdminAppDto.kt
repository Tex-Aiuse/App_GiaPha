package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.ChiTietKhongGianHeThong
import com.example.my_app_giapha.data.ChiTietTaiKhoan
import com.example.my_app_giapha.data.DongKhongGianHeThong
import com.example.my_app_giapha.data.KhongGianCuaTaiKhoan
import com.example.my_app_giapha.data.TrangKhongGianHeThong
import com.example.my_app_giapha.data.TrangTaiKhoan
import com.example.my_app_giapha.model.VaiTro
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Kết quả RPC danh_sach_tai_khoan (GD-21). Server đã ép số trang vào khoảng hợp lệ. */
@Serializable
internal data class TrangTaiKhoanDto(
    val ds: List<TaiKhoanDto> = emptyList(),
    val trang: Int,
    @SerialName("tong_trang") val tongTrang: Int,
    @SerialName("tong_so") val tongSo: Int
) {
    fun thanhModel() = TrangTaiKhoan(ds.map { it.thanhModel() }, trang, tongTrang, tongSo)
}

@Serializable
internal data class KhongGianCuaTaiKhoanDto(
    @SerialName("khong_gian") val khongGian: KhongGianDto,
    @SerialName("vai_tro") val vaiTro: String,
    @SerialName("bi_chan") val biChan: Boolean = false
) {
    fun thanhModel() = KhongGianCuaTaiKhoan(khongGian.thanhModel(), VaiTro.fromDb(vaiTro), biChan)
}

/** Kết quả RPC chi_tiet_tai_khoan (GD-22). */
@Serializable
internal data class ChiTietTaiKhoanDto(
    @SerialName("tai_khoan") val taiKhoan: TaiKhoanDto,
    @SerialName("khong_gian") val khongGian: List<KhongGianCuaTaiKhoanDto> = emptyList()
) {
    fun thanhModel() = ChiTietTaiKhoan(taiKhoan.thanhModel(), khongGian.map { it.thanhModel() })
}

@Serializable
internal data class DongKhongGianHeThongDto(
    @SerialName("khong_gian") val khongGian: KhongGianDto,
    @SerialName("ten_chu") val tenChu: String
) {
    fun thanhModel() = DongKhongGianHeThong(khongGian.thanhModel(), tenChu)
}

/** Kết quả RPC danh_sach_khong_gian_he_thong (GD-23). */
@Serializable
internal data class TrangKhongGianHeThongDto(
    val ds: List<DongKhongGianHeThongDto> = emptyList(),
    val trang: Int,
    @SerialName("tong_trang") val tongTrang: Int,
    @SerialName("tong_so") val tongSo: Int
) {
    fun thanhModel() = TrangKhongGianHeThong(ds.map { it.thanhModel() }, trang, tongTrang, tongSo)
}

/** Kết quả RPC chi_tiet_khong_gian_he_thong (GD-24). */
@Serializable
internal data class ChiTietKhongGianHeThongDto(
    @SerialName("khong_gian") val khongGian: KhongGianDto,
    @SerialName("nguoi_tao") val nguoiTao: TaiKhoanDto? = null,
    @SerialName("so_thanh_vien") val soThanhVien: Int,
    @SerialName("so_o") val soO: Int,
    @SerialName("thanh_vien") val thanhVien: List<DongThanhVienDto> = emptyList()
) {
    /** Mọi đường dẫn ảnh trong kết quả, để tải trước về máy. */
    fun duongAnh(): List<String?> = thanhVien.map { it.anhO?.duongDanAnh }

    /** Thứ tự như bản Fake: người bị chặn xếp cuối, rồi theo vai trò, rồi theo tên. */
    fun thanhModel() = ChiTietKhongGianHeThong(
        khongGian = khongGian.thanhModel(),
        nguoiTao = nguoiTao?.thanhModel(),
        soThanhVien = soThanhVien,
        soO = soO,
        thanhVien = thanhVien.map { it.thanhModel() }
            .sortedWith(compareBy({ it.biChan }, { it.vaiTro.ordinal }, { it.tenHienThi }))
    )
}
