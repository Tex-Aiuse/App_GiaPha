package com.example.my_app_giapha.data

import com.example.my_app_giapha.model.*
import java.time.LocalDate

/** Một dòng trong danh sách không gian (GD-03): không gian kèm vai trò của người đang đăng nhập. */
data class KhongGianCuaToi(
    val khongGian: KhongGian,
    val vaiTro: VaiTro
)

/** Toàn bộ dữ liệu để vẽ cây (GD-06, GD-24). Bố cục tính ở LayoutEngine, không tính ở đây. */
data class DuLieuCay(
    val khongGian: KhongGian,
    val toi: ThanVienTrongKGian,                // vai trò của người đang xem
    val oThanhVien: List<OThanhVien>,
    val quanHeChaMe: List<QuanHeChaMe>,         // gồm cả dòng đang ẩn (HienThiLienKet = false)
    val honNhan: List<QHeHonNhan>,
    val anhDangDung: Map<Int, Avatar>
)

/** Một người liên quan trong khối "Quan hệ gia đình" của GD-08. nhan: Ruột/Nuôi/Kế hoặc trạng thái hôn nhân. */
data class NguoiLienQuan(
    val idO: Int,
    val hoTen: String,
    val nhan: String?,
    val conSong: Boolean,
    val anh: Avatar? = null
)

/** Dữ liệu của màn GD-08. */
data class ChiTietO(
    val o: OThanhVien,
    val toi: ThanVienTrongKGian,          // vai trò của người đang xem
    val chaMe: List<NguoiLienQuan>,
    val voChong: List<NguoiLienQuan>,
    val con: List<NguoiLienQuan>,
    val anhDangDung: Avatar? = null
)

/** Tác động của việc xóa một Ô, dùng dựng nội dung hộp cảnh báo ở GD-08. */
data class TacDongXoa(
    val hoTen: String,
    val soChaMe: Int,
    val soVoChong: Int,
    val soCon: Int,
    val soThanhTuu: Int,
    val soBinhLuan: Int,
    val soTieuSu: Int,
    val tachKhoiCayChinh: List<String>     // họ tên những người sẽ mất liên kết với cây chính
)

/** Dữ liệu nhập từ form GD-07. */
data class FormO(
    val hoTen: String,
    val bietDanh: String?,
    val gioiTinh: GioiTinh?,
    val ngaySinh: LocalDate?,
    val queQuan: String?,
    val cccd: String?,
    val conSong: Boolean,
    val ngayMat: LocalDate?
)

/**
 * Số CCCD/CMND: được để trống (null, vì người lớn tuổi có thể không có), hoặc đúng 9 số (CMND cũ), hoặc đúng 12 số (CCCD).
 * Dùng chung cho form và kho dữ liệu.
 */
fun soGiayToHopLe(s: String?): Boolean {
    val v = s?.trim().orEmpty()
    return v.isEmpty() || (v.all { it in '0'..'9' } && (v.length == 9 || v.length == 12))
}

const val LOI_SO_GIAY_TO = "CCCD/CMND phải gồm 9 số (CMND) hoặc 12 số (CCCD)"

/** Một kết quả tìm Ô kèm ngữ cảnh để phân biệt người trùng tên. */
data class KetQuaTim(
    val idO: Int,
    val hoTen: String,
    val nguCanh: String,       // "Con của: A, B" / "Vợ/chồng của: X" / "Chưa có quan hệ"
    val soHonNhan: Int,        // số hôn nhân hiện có, để gợi ý "Thứ tự hôn nhân"
    val anh: Avatar? = null
)

data class ChaMeChon(val idO: Int, val loai: LoaiQuanHe, val ngayXacLap: LocalDate?)

/** Quan hệ gắn kèm khi tạo Ô mới. null = Ô độc lập. */
sealed class QuanHeMoi {
    data class LaCon(val chaMe: List<ChaMeChon>) : QuanHeMoi()          // 1–2 người
    data class LaVoChong(val idNguoiKia: Int, val ngayCuoi: LocalDate?, val thuTu: Int) : QuanHeMoi()
}

/** Chiều khi thêm quan hệ ở GD-12, tính từ Ô đang xem. */
enum class ChieuQuanHe {
    LA_CON,         // Ô đang xem là con → người được chọn là cha/mẹ của Ô
    LA_PHU_HUYNH    // Ô đang xem là cha/mẹ → người được chọn là con của Ô
}

/** Một dòng ở GD-12: người ở đầu kia của quan hệ cha/mẹ–con. */
data class DongQuanHeChaMe(
    val idNguoi: Int,
    val hoTen: String,
    val conSong: Boolean,
    val loai: LoaiQuanHe,
    val ngayXacLap: LocalDate?,
    val anh: Avatar? = null

)

/** Dữ liệu màn GD-12: cha/mẹ của Ô và con của Ô. */
data class QuanHeChaMeCuaO(
    val o: OThanhVien,
    val chaMe: List<DongQuanHeChaMe>,
    val con: List<DongQuanHeChaMe>
)

data class DongHonNhan(
    val id: Int,
    val idNguoi: Int,
    val hoTen: String,
    val conSong: Boolean,
    val trangThai: TrangThaiHonNhan,
    val ngayCoi: LocalDate?,
    val ngayLyHon: LocalDate?,
    val thuTu: Int?,
    val anh: Avatar? = null
)

/** Dữ liệu màn GD-13, đã sắp theo thứ tự hôn nhân. */
data class HonNhanCuaO(
    val o: OThanhVien,
    val ds: List<DongHonNhan>
)

/** Một dòng bình luận ở GD-09a. xoaDuoc: người đang xem là tác giả hoặc Admin/Quản lý. */
data class DongBinhLuan(
    val id: Int,
    val idNguoi: Int,
    val tenNguoi: String,
    val noiDung: String,
    val thoiGian: java.time.LocalDateTime,
    val xoaDuoc: Boolean
)
/** Một dòng GD-14: tài khoản có vai trò trong không gian. idO, hoTenO, anhO: Ô được gán (nếu có). */
data class DongThanhVien(
    val idTaiKhoan: Int,
    val tenHienThi: String,          // lấy từ TaiKhoan, không phải họ tên của Ô
    val vaiTro: VaiTro,
    val biChan: Boolean,
    val idO: Int?,
    val hoTenO: String?,
    val anhO: Avatar?                // ảnh đại diện đang dùng của Ô
)

/** Dữ liệu GD-14, kèm vai trò người xem để quyết định nút Mời, Gán Ô, Quản lý vai trò. */
data class DanhSachThanhVien(
    val khongGian: KhongGian,
    val toi: ThanVienTrongKGian,
    val thanhVien: List<DongThanhVien>
)
/** Một trang tài khoản toàn hệ thống (GD-21). trang đã được ép vào khoảng hợp lệ. */
data class TrangTaiKhoan(
    val ds: List<TaiKhoan>,
    val trang: Int,
    val tongTrang: Int,
    val tongSo: Int
)
/** Bộ lọc danh sách không gian của AdminApp (GD-23). Chuỗi rỗng / null = không lọc theo trường đó. */
data class BoLocKhongGian(
    val ten: String = "",             // tên không gian: khớp một phần, không phân biệt hoa thường và dấu
    val tenChu: String = "",          // tên hiển thị của chủ (người tạo) không gian, khớp như trên
    val sdtChu: String = "",          // số điện thoại của chủ: chỉ lấy chữ số, khớp một phần
    val tuNgay: LocalDate? = null,    // ngày tạo từ ngày này, tính cả ngày đó
    val denNgay: LocalDate? = null    // ngày tạo đến ngày này, tính cả ngày đó
) {
    /** Số nhóm lọc nâng cao đang dùng (tên chủ, SĐT chủ, ngày tạo). Ô tìm tên không tính. */
    val soLocNangCao: Int
        get() = listOf(tenChu.isNotBlank(), sdtChu.isNotBlank(), tuNgay != null || denNgay != null).count { it }
    val dangLoc: Boolean get() = soLocNangCao > 0
    /** Bỏ các lọc nâng cao, giữ nguyên ô tìm tên. */
    fun boLocNangCao() = copy(tenChu = "", sdtChu = "", tuNgay = null, denNgay = null)
}

data class DongKhongGianHeThong(val khongGian: KhongGian, val tenChu: String)

/** Một trang không gian toàn hệ thống (GD-23). trang đã được ép vào khoảng hợp lệ. */
data class TrangKhongGianHeThong(
    val ds: List<DongKhongGianHeThong>,
    val trang: Int,
    val tongTrang: Int,
    val tongSo: Int
)
/** Một không gian mà tài khoản có vai trò (GD-22). */
data class KhongGianCuaTaiKhoan(
    val khongGian: KhongGian,
    val vaiTro: VaiTro,
    val biChan: Boolean
)

/** Dữ liệu GD-22: tài khoản + các không gian đang tham gia (không gồm không gian đã rời). */
data class ChiTietTaiKhoan(
    val taiKhoan: TaiKhoan,
    val khongGian: List<KhongGianCuaTaiKhoan>
)
/** Dữ liệu GD-24. thanhVien là danh sách đầy đủ; màn hình tự cắt 5 dòng đầu khi thu gọn. */
data class ChiTietKhongGianHeThong(
    val khongGian: KhongGian,
    val nguoiTao: TaiKhoan?,
    val soThanhVien: Int,
    val soO: Int,
    val thanhVien: List<DongThanhVien>
)
/** Kết quả tìm tài khoản theo SĐT để mời vào một không gian (GD-15). */
data class KetQuaTimSdt(
    val idTaiKhoan: Int,
    val tenHienThi: String,
    val sdt: String,
    val vaiTroHienTai: VaiTro?,    // khác null: đã có vai trò trong không gian này (đang hoạt động hoặc bị chặn)
    val biChan: Boolean
)
/** Nội dung tiểu sử đang có. Ô chưa có tiểu sử thì tieuSu = null. */
data class TieuSuO(
    val noiDung: String,
    val tenNguoiViet: String,
    val ngayCapNhat: java.time.LocalDateTime
)

/** Dữ liệu màn GD-09a. Bình luận xếp mới nhất lên đầu. */
data class TieuSuVaBinhLuan(
    val o: OThanhVien,
    val toi: ThanVienTrongKGian,          // vai trò của người đang xem
    val tieuSu: TieuSuO?,
    val binhLuan: List<DongBinhLuan>
)
/** Dữ liệu màn GD-10. ds đã xếp theo năm giảm dần, thành tựu không có năm nằm cuối. */
data class DanhSachThanhTuu(
    val o: OThanhVien,
    val toi: ThanVienTrongKGian,          // vai trò của người đang xem
    val ds: List<ThanhTuu>
)
/** Dữ liệu màn GD-11. lichSu mới nhất lên đầu và KHÔNG chứa ảnh đang dùng. */
data class AnhDaiDienO(
    val o: OThanhVien,
    val toi: ThanVienTrongKGian,
    val dangDung: Avatar?,
    val lichSu: List<Avatar>
)
