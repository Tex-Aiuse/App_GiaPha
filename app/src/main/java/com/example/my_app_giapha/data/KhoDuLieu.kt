package com.example.my_app_giapha.data

import com.example.my_app_giapha.model.*
import java.time.LocalDate

/**
 * Kho dữ liệu bản bất đồng bộ (suspend), thay cho Repository đồng bộ.
 * Mọi hàm gọi mạng đều là suspend; chỉ dangXuat và taiKhoanHienTai giữ đồng bộ vì chỉ đọc phiên đăng nhập trên máy.
 * Giai đoạn chuyển đổi (SB6): KhoFake bọc FakeRepository để từng nhóm màn hình đổi dần; bỏ Repository cũ ở HT3.
 * Kiểu dữ liệu trả về (Kq, DuLieuCay, ...) dùng chung với Repository.
 */
interface KhoDuLieu {


    // ---- Tài khoản (GD-01, 02, 04) ----
    suspend fun guiMaDangKy(sdt: String): Kq<Unit>
    suspend fun guiMaDangNhap(sdt: String): Kq<Unit>
    suspend fun dangKy(ten: String, sdt: String, otp: String): Kq<TaiKhoan>
    suspend fun dangNhap(sdt: String, otp: String): Kq<TaiKhoan>
    fun dangXuat()
    fun taiKhoanHienTai(): TaiKhoan?
    suspend fun capNhatHoSo(tenHienThi: String, email: String?): Kq<TaiKhoan>
    /**
     * OTP giả lập (không gửi SMS thật): mã vừa được gửi cho [sdt], để màn hình hiện như một tin nhắn.
     * Gọi ngay sau guiMaDangKy / guiMaDangNhap thành công. Trả null khi không có mã để hiện: số thử mã cố định,
     * quá 60 giây, mã đã được lấy một lần, mất kết nối, hoặc đang chạy KhoFake. Không bao giờ báo lỗi.
     */
    suspend fun layMaOtpGiaLap(sdt: String): String?
    /**
     * Giữ đăng nhập: gọi mỗi lần mở app, trước khi hiện màn đăng nhập.
     * Ok(tài khoản) = còn phiên hợp lệ (lần dùng gần nhất cách đây không quá 7 ngày, tài khoản chưa bị khóa): vào thẳng.
     * Ok(null) = phải đăng nhập (chưa từng đăng nhập, đã đăng xuất, quá 7 ngày, phiên bị thu hồi).
     * Loi = chưa xác định được (mất kết nối: phiên vẫn được giữ, lần mở sau thử lại) hoặc TAI_KHOAN_BI_KHOA (phiên đã bị xóa).
     * KhoFake luôn trả Ok(null): bản dữ liệu giả không nhớ đăng nhập.
     */
    suspend fun khoiPhucPhien(): Kq<TaiKhoan?>

    // ---- Không gian (GD-03, 05) ----
    suspend fun danhSachKhongGian(tuKhoa: String = ""): Kq<List<KhongGianCuaToi>>
    suspend fun taoKhongGian(ten: String): Kq<KhongGian>
    suspend fun vaoBangMa(ma: String): Kq<KhongGian>
    suspend fun vaiTroCuaToi(idKhongGian: Int): ThanVienTrongKGian?

    // ---- Cây gia phả (GD-06) ----
    suspend fun duLieuCay(idKhongGian: Int): Kq<DuLieuCay>

    // ---- Chi tiết Ô (GD-08) ----
    suspend fun chiTietO(idO: Int): Kq<ChiTietO>
    /** conSong = false: xác nhận tử vong (bắt buộc có ngayMat). conSong = true: hủy xác nhận. Admin/Quản lý. */
    suspend fun datTuVong(idO: Int, conSong: Boolean, ngayMat: java.time.LocalDate?): Kq<OThanhVien>
    /** Chỉ Admin. */
    suspend fun datTruongToc(idO: Int, laTruongToc: Boolean): Kq<OThanhVien>
    /** Admin/Quản lý. Chưa xóa gì, chỉ tính tác động. */
    suspend fun xemTruocXoaO(idO: Int): Kq<TacDongXoa>
    /** Xóa chỉ Ô này, các dòng quan hệ nối tới nó và dữ liệu riêng của nó (QUYET_DINH mục 5.5). */
    suspend fun xoaO(idO: Int): Kq<Unit>
    // ---- Thêm/sửa Ô (GD-07) ----
    /** Admin/Quản lý. quanHe = null: Ô độc lập. Ghi Ô và quan hệ cùng lúc, lỗi thì không ghi gì. */
    suspend fun themO(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi? = null): Kq<OThanhVien>
    /** Admin/Quản lý. Chỉ sửa thông tin cá nhân; không đụng quan hệ, không đổi Trưởng tộc. */
    suspend fun suaO(idO: Int, f: FormO): Kq<OThanhVien>
    /** Admin/Quản lý. Tìm Ô trong không gian theo tên (không phân biệt dấu), kèm ngữ cảnh quan hệ. */
    suspend fun timO(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>>
    // ---- Quan hệ cha/mẹ (GD-12) ----
    /** Admin/Quản lý. Cha/mẹ của Ô và con của Ô, kể cả các dòng đang ẩn. */
    suspend fun quanHeChaMeCua(idO: Int): Kq<QuanHeChaMeCuaO>
    /** Tìm người để thêm; đã loại Ô này, người đã nối trực tiếp và những người sẽ tạo vòng lặp huyết thống. */
    suspend fun timUngVienChaMe(idO: Int, chieu: ChieuQuanHe, tuKhoa: String): Kq<List<KetQuaTim>>
    /** Chặn: trùng dòng, vòng lặp huyết thống, quá một cha ruột hoặc một mẹ ruột. */
    suspend fun themQuanHeChaMe(idO: Int, chieu: ChieuQuanHe, idNguoiKia: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?): Kq<Unit>
    /** Chỉ đổi loại và ngày; muốn đổi người thì xóa rồi thêm lại. */
    suspend fun suaQuanHeChaMe(idCon: Int, idPhuHuynh: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?): Kq<Unit>
    /** Chỉ gỡ dòng quan hệ, không xóa Ô nào. */
    suspend fun xoaQuanHeChaMe(idCon: Int, idPhuHuynh: Int): Kq<Unit>
    // ---- Quan hệ hôn nhân (GD-13) ----
    /** Admin/Quản lý. Mọi cuộc hôn nhân của Ô (cả vai trò chồng lẫn vợ). */
    suspend fun honNhanCua(idO: Int): Kq<HonNhanCuaO>
    /** Tìm người để kết hôn; đã loại Ô này và những người đã có hôn nhân với Ô này. */
    suspend fun timUngVienHonNhan(idO: Int, tuKhoa: String): Kq<List<KetQuaTim>>
    /** Trạng thái mặc định là Đang kết hôn. Chặn: trùng cặp, thứ tự < 1, ngày cưới sai. */
    suspend fun themHonNhan(idO: Int, idNguoiKia: Int, ngayCoi: LocalDate?, thuTu: Int): Kq<Unit>
    /** Không đổi được người. Ngày ly hôn chỉ giữ khi trạng thái là Đã ly hôn. Không đụng quan hệ cha/mẹ–con. */
    suspend fun suaHonNhan(id: Int, ngayCoi: LocalDate?, trangThai: TrangThaiHonNhan, ngayLyHon: LocalDate?, thuTu: Int): Kq<Unit>
    /** Chỉ xóa dòng hôn nhân, không xóa Ô nào và không đụng quan hệ cha/mẹ–con. */
    suspend fun xoaHonNhan(id: Int): Kq<Unit>

    // ---- Ẩn/hiện lại quan hệ (8b). Admin/Quản lý. Chỉ đổi cách hiển thị, dữ liệu quan hệ vẫn nguyên ----
    /** an = true: ẩn; false: hiện lại. Áp cho mọi dòng QuanHeChaMe của idCon với các idPhuHuynh (nét T chung = 2 dòng). */
    suspend fun anQuanHeChaMe(idCon: Int, idPhuHuynh: List<Int>, an: Boolean): Kq<Unit>
    /** an = true: ẩn; false: hiện lại. Dùng QHeHonNhan.HienThiLienKet. */
    suspend fun anHonNhan(idHonNhan: Int, an: Boolean): Kq<Unit>
    // ---- Tiểu sử và bình luận (GD-09a, 09b) ----
    /** Mọi vai trò xem được (Khách tạm bị chặn nếu không gian riêng tư). */
    suspend fun tieuSuVaBinhLuan(idO: Int): Kq<TieuSuVaBinhLuan>
    /** Admin/Quản lý. Viết mới hoặc sửa: chưa có thì tạo, có rồi thì cập nhật nội dung và ngày. Không được rỗng. */
    suspend fun luuTieuSu(idO: Int, noiDung: String): Kq<Unit>
    /** Admin, Quản lý, Thành viên. Chưa có bản tiểu sử thì tự tạo một bản rỗng để gắn bình luận. */
    suspend fun themBinhLuan(idO: Int, noiDung: String): Kq<Unit>
    /** Tác giả của bình luận, hoặc Admin/Quản lý. */
    suspend fun xoaBinhLuan(idBinhLuan: Int): Kq<Unit>
    // ---- Thành tựu (GD-10) ----
    /** Mọi vai trò xem được (Khách tạm bị chặn nếu không gian riêng tư). */
    suspend fun thanhTuuCua(idO: Int): Kq<DanhSachThanhTuu>
    /** Admin/Quản lý. Tên bắt buộc; năm và mô tả tùy chọn. */
    suspend fun themThanhTuu(idO: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit>
    /** Admin/Quản lý. */
    suspend fun suaThanhTuu(idThanhTuu: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit>
    /** Admin/Quản lý. */
    suspend fun xoaThanhTuu(idThanhTuu: Int): Kq<Unit>
    // ---- Ảnh đại diện (GD-11). Admin/Quản lý ----
    suspend fun anhDaiDienCua(idO: Int): Kq<AnhDaiDienO>
    /** Tạo ảnh mới thành "đang dùng"; ảnh đang dùng cũ chuyển sang lịch sử. */
    suspend fun themAnhDaiDien(idO: Int, duongDanAnh: String, loaiKhung: String, hieuUng: String): Kq<Unit>
    /** Chỉ đổi khung/hiệu ứng, không đổi ảnh gốc. */
    suspend fun suaKieuAnh(idAvatar: Int, loaiKhung: String, hieuUng: String): Kq<Unit>
    /** Đổi một ảnh lịch sử thành đang dùng; ảnh đang dùng hiện tại chuyển sang lịch sử. */
    suspend fun dungLaiAnh(idAvatar: Int): Kq<Unit>
    // ---- Danh sách thành viên (GD-14) ----
    /** Mọi vai trò trong không gian đều xem được. Không gồm người đã rời; người bị chặn xếp cuối. */
    suspend fun danhSachThanhVien(idKhongGian: Int): Kq<DanhSachThanhVien>
    // ---- Mời thành viên trực tiếp (GD-15) ----
    /** Admin/Quản lý. Tìm chính xác theo SĐT trên toàn hệ thống. Ok(null) = không có tài khoản nào. */
    suspend fun timTaiKhoanTheoSdt(idKhongGian: Int, sdt: String): Kq<KetQuaTimSdt?>
    /** Admin/Quản lý. Thêm một tài khoản đã có vào không gian với vai trò Thành viên hờ. */
    suspend fun moiTrucTiep(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit>
    // ---- Mã mời (GD-16) ----
    /** Admin, Quản lý, Thành viên, Thành viên hờ (không phải Khách tạm). Mã dùng một lần, hiệu lực 5 phút. */
    suspend fun taoMaMoi(idKhongGian: Int): Kq<MaCode>

    // ---- Gán Ô cho Thành viên hờ (GD-17) ----
    /** Admin/Quản lý. Tìm Ô theo tên trong các Ô chưa được gán cho tài khoản nào của không gian. */
    suspend fun timOChuaGan(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>>
    /** Admin/Quản lý. Gán Ô cho một Thành viên hờ chưa có Ô, vai trò thành Thành viên. Chặn nếu Ô đã có người gán. */
    suspend fun ganO(idKhongGian: Int, idTaiKhoan: Int, idO: Int): Kq<Unit>
    /** Như themO, rồi gán luôn Ô mới cho Thành viên hờ. Lỗi ở bước nào thì không ghi gì. */
    suspend fun themOVaGan(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi?, idTaiKhoan: Int): Kq<OThanhVien>

    // ---- Cài đặt Không gian (GD-18). Chỉ Admin; Quản lý không được. ----
    /** Đổi tên không gian. Tên trống thì báo lỗi. */
    suspend fun doiTenKhongGian(idKhongGian: Int, ten: String): Kq<KhongGian>
    /** Bật/tắt chế độ riêng tư. Khi bật: mọi Khách tạm đang hoạt động bị ngắt truy cập ngay. */
    suspend fun datRiengTu(idKhongGian: Int, bat: Boolean): Kq<Unit>
    /** Xóa vĩnh viễn không gian cùng toàn bộ dữ liệu (thứ tự như trong SQL, không dùng CASCADE). */
    suspend fun xoaKhongGian(idKhongGian: Int): Kq<Unit>
    // ---- Quản lý vai trò và chặn (GD-19). Chỉ Admin, không tác động lên Admin hay chính mình ----
    /** Thành viên (đang hoạt động) lên Quản lý. */
    suspend fun capQuanLy(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit>
    /** Quản lý xuống Thành viên. */
    suspend fun haXuongThanhVien(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit>
    /** Chặn khỏi không gian, lý do tùy chọn. Ghi ngày chặn và người chặn. */
    suspend fun chanThanhVien(idKhongGian: Int, idTaiKhoan: Int, lyDo: String?): Kq<Unit>
    /** Gỡ chặn: về Hoạt động, xóa ngày chặn, lý do, người chặn. */
    suspend fun goChan(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit>
    // ---- AdminApp: tài khoản toàn hệ thống (GD-21). Chỉ LoaiTaiKhoan = AdminApp ----
    /** Tìm theo số điện thoại (khớp một phần), mới tạo xếp trước, 20 dòng mỗi trang, trang đánh số từ 1. */
    suspend fun danhSachTaiKhoan(tuKhoaSdt: String, trang: Int): Kq<TrangTaiKhoan>
    // ---- AdminApp: chi tiết tài khoản, cấm / gỡ cấm (GD-22) ----
    suspend fun chiTietTaiKhoan(idTaiKhoan: Int): Kq<ChiTietTaiKhoan>
    /** Cấm đăng nhập toàn hệ thống (DaKhoa). Không cấm được tài khoản AdminApp. */
    suspend fun camTaiKhoan(idTaiKhoan: Int): Kq<Unit>
    /** Gỡ cấm (về HoatDong). */
    suspend fun goCamTaiKhoan(idTaiKhoan: Int): Kq<Unit>
    // ---- AdminApp: không gian toàn hệ thống (GD-23). Chỉ LoaiTaiKhoan = AdminApp ----
    /** Lọc theo BoLocKhongGian (các điều kiện cộng lại), mới tạo xếp trước, 20 dòng mỗi trang. tuNgay sau denNgay: lỗi. */
    suspend fun danhSachKhongGianHeThong(loc: BoLocKhongGian, trang: Int): Kq<TrangKhongGianHeThong>
    // ---- AdminApp: chi tiết không gian (GD-24). Chỉ xem ----
    suspend fun chiTietKhongGianHeThong(idKhongGian: Int): Kq<ChiTietKhongGianHeThong>
    /**
     * Xóa vĩnh viễn một không gian vi phạm (GD-25). Chỉ AdminApp. lyDo bắt buộc (trống: lỗi) nhưng bản 1.0 KHÔNG lưu,
     * vì chưa có bảng nhật ký. Dọn dữ liệu cùng thứ tự với xoaKhongGian; lỗi giữa chừng thì không thay đổi gì.
     */
    suspend fun xoaKhongGianHeThong(idKhongGian: Int, lyDo: String): Kq<Unit>
    /** Dữ liệu cây để xem chỉ đọc; DuLieuCay.toi là bản ghi giả (Khách tạm, không có Ô). */
    suspend fun duLieuCayChoAdminApp(idKhongGian: Int): Kq<DuLieuCay>
}
