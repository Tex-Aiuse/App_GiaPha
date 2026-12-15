package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.*
import com.example.my_app_giapha.model.*
import java.time.LocalDate

/**
 * Bản KhoDuLieu nói chuyện với Supabase (PostgreSQL). Từng nhóm được nối thật ở giai đoạn NK
 * (SQL, RLS, RPC rồi viết hàm ở đây). Đã nối: tài khoản, không gian, cây gia phả, chi tiết Ô, thêm/sửa/tìm Ô, quan hệ cha/mẹ, hôn nhân, xóa Ô, ẩn/hiện quan hệ, tiểu sử, bình luận, thành tựu, ảnh đại diện, thành viên, mã mời, gán Ô, cài đặt không gian, vai trò và chặn, AdminApp. Nhóm chưa nối trả lỗi CHUA_HO_TRO.
 * Chọn dùng bản này bằng dung.supabase=true trong local.properties (mặc định false: dùng KhoFake).
 * Quyền thật nằm ở server (RLS, RPC), không dựa vào việc ẩn nút ở giao diện.
 */
class SupabaseKho : KhoDuLieu {

    // ---- Đã nối: tài khoản ----
    private val taiKhoan by lazy { TaiKhoanSupabase(Supabase.client, Supabase.luuPhien) }

    // ---- Đã nối: không gian (GD-03, 05) ----
    private val khongGian by lazy { KhongGianSupabase(Supabase.client) }

    // ---- Đã nối: cây gia phả (GD-06) ----
    private val cay by lazy { CaySupabase(Supabase.client) }

    // ---- Đã nối: chi tiết Ô (GD-08) ----
    private val chiTiet by lazy { ChiTietOSupabase(Supabase.client) }

    // ---- Đã nối: thêm/sửa/tìm Ô (GD-07) ----
    private val oTv by lazy { OSupabase(Supabase.client) }

    // ---- Đã nối: quan hệ cha/mẹ (GD-12) ----
    private val chaMe by lazy { ChaMeSupabase(Supabase.client) }

    // ---- Đã nối: hôn nhân (GD-13) ----
    private val honNhan by lazy { HonNhanSupabase(Supabase.client) }

    // ---- Đã nối: ẩn/hiện quan hệ ----
    private val hienAn by lazy { HienAnSupabase(Supabase.client) }

    // ---- Đã nối: tiểu sử, bình luận, thành tựu (GD-09, 10) ----
    private val khoNoiDung by lazy { NoiDungSupabase(Supabase.client) }

    // ---- Đã nối: ảnh đại diện (GD-11), ảnh lưu ở Supabase Storage ----
    private val anh by lazy { AnhSupabase(Supabase.client) }

    // ---- Đã nối: thành viên, mời, mã mời, gán Ô (GD-14 đến 17) ----
    private val thanhVien by lazy { ThanhVienSupabase(Supabase.client) }

    // ---- Đã nối: cài đặt không gian, vai trò và chặn (GD-18, 19) ----
    private val caiDat by lazy { CaiDatSupabase(Supabase.client) }

    // ---- Đã nối: AdminApp (GD-21 đến GD-25) ----
    private val adminApp by lazy { AdminAppSupabase(Supabase.client) }

    private fun chuaHoTro(): Kq.Loi =
        Kq.Loi(LoiApp.CHUA_HO_TRO, "Chức năng này chưa nối với máy chủ")

    override suspend fun guiMaDangKy(sdt: String): Kq<Unit> = taiKhoan.guiMaDangKy(sdt)
    override suspend fun guiMaDangNhap(sdt: String): Kq<Unit> = taiKhoan.guiMaDangNhap(sdt)
    override suspend fun dangKy(ten: String, sdt: String, otp: String): Kq<TaiKhoan> = taiKhoan.dangKy(ten, sdt, otp)
    override suspend fun dangNhap(sdt: String, otp: String): Kq<TaiKhoan> = taiKhoan.dangNhap(sdt, otp)
    override fun dangXuat() = taiKhoan.dangXuat()
    override fun taiKhoanHienTai(): TaiKhoan? = taiKhoan.hienTai()
    override suspend fun capNhatHoSo(tenHienThi: String, email: String?): Kq<TaiKhoan> = taiKhoan.capNhatHoSo(tenHienThi, email)
    override suspend fun layMaOtpGiaLap(sdt: String): String? = taiKhoan.layMaOtpGiaLap(sdt)
    override suspend fun khoiPhucPhien(): Kq<TaiKhoan?> = taiKhoan.khoiPhucPhien()
    override suspend fun danhSachKhongGian(tuKhoa: String): Kq<List<KhongGianCuaToi>> = khongGian.danhSach(tuKhoa)
    override suspend fun taoKhongGian(ten: String): Kq<KhongGian> = khongGian.tao(ten)
    override suspend fun vaoBangMa(ma: String): Kq<KhongGian> = khongGian.vaoBangMa(ma)
    override suspend fun vaiTroCuaToi(idKhongGian: Int): ThanVienTrongKGian? = khongGian.vaiTroCuaToi(idKhongGian)
    override suspend fun duLieuCay(idKhongGian: Int): Kq<DuLieuCay> = cay.duLieuCay(idKhongGian)
    override suspend fun chiTietO(idO: Int): Kq<ChiTietO> = chiTiet.chiTietO(idO)
    override suspend fun datTuVong(idO: Int, conSong: Boolean, ngayMat: java.time.LocalDate?): Kq<OThanhVien> = chiTiet.datTuVong(idO, conSong, ngayMat)
    override suspend fun datTruongToc(idO: Int, laTruongToc: Boolean): Kq<OThanhVien> = chiTiet.datTruongToc(idO, laTruongToc)
    override suspend fun xemTruocXoaO(idO: Int): Kq<TacDongXoa> = chiTiet.xemTruocXoaO(idO)
    override suspend fun xoaO(idO: Int): Kq<Unit> = chiTiet.xoaO(idO)
    override suspend fun themO(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi?): Kq<OThanhVien> = oTv.themO(idKhongGian, f, quanHe)
    override suspend fun suaO(idO: Int, f: FormO): Kq<OThanhVien> = oTv.suaO(idO, f)
    override suspend fun timO(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>> = oTv.timO(idKhongGian, tuKhoa)
    override suspend fun quanHeChaMeCua(idO: Int): Kq<QuanHeChaMeCuaO> = chaMe.quanHeChaMeCua(idO)
    override suspend fun timUngVienChaMe(idO: Int, chieu: ChieuQuanHe, tuKhoa: String): Kq<List<KetQuaTim>> = chaMe.timUngVien(idO, chieu, tuKhoa)
    override suspend fun themQuanHeChaMe(idO: Int, chieu: ChieuQuanHe, idNguoiKia: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?): Kq<Unit> = chaMe.them(idO, chieu, idNguoiKia, loai, ngayXacLap)
    override suspend fun suaQuanHeChaMe(idCon: Int, idPhuHuynh: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?): Kq<Unit> = chaMe.sua(idCon, idPhuHuynh, loai, ngayXacLap)
    override suspend fun xoaQuanHeChaMe(idCon: Int, idPhuHuynh: Int): Kq<Unit> = chaMe.xoa(idCon, idPhuHuynh)
    override suspend fun honNhanCua(idO: Int): Kq<HonNhanCuaO> = honNhan.honNhanCua(idO)
    override suspend fun timUngVienHonNhan(idO: Int, tuKhoa: String): Kq<List<KetQuaTim>> = honNhan.timUngVien(idO, tuKhoa)
    override suspend fun themHonNhan(idO: Int, idNguoiKia: Int, ngayCoi: LocalDate?, thuTu: Int): Kq<Unit> = honNhan.them(idO, idNguoiKia, ngayCoi, thuTu)
    override suspend fun suaHonNhan(id: Int, ngayCoi: LocalDate?, trangThai: TrangThaiHonNhan, ngayLyHon: LocalDate?, thuTu: Int): Kq<Unit> = honNhan.sua(id, ngayCoi, trangThai, ngayLyHon, thuTu)
    override suspend fun xoaHonNhan(id: Int): Kq<Unit> = honNhan.xoa(id)
    override suspend fun anQuanHeChaMe(idCon: Int, idPhuHuynh: List<Int>, an: Boolean): Kq<Unit> = hienAn.anQuanHeChaMe(idCon, idPhuHuynh, an)
    override suspend fun anHonNhan(idHonNhan: Int, an: Boolean): Kq<Unit> = hienAn.anHonNhan(idHonNhan, an)
    override suspend fun tieuSuVaBinhLuan(idO: Int): Kq<TieuSuVaBinhLuan> = khoNoiDung.tieuSuVaBinhLuan(idO)
    override suspend fun luuTieuSu(idO: Int, noiDung: String): Kq<Unit> = khoNoiDung.luuTieuSu(idO, noiDung)
    override suspend fun themBinhLuan(idO: Int, noiDung: String): Kq<Unit> = khoNoiDung.themBinhLuan(idO, noiDung)
    override suspend fun xoaBinhLuan(idBinhLuan: Int): Kq<Unit> = khoNoiDung.xoaBinhLuan(idBinhLuan)
    override suspend fun thanhTuuCua(idO: Int): Kq<DanhSachThanhTuu> = khoNoiDung.thanhTuuCua(idO)
    override suspend fun themThanhTuu(idO: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit> = khoNoiDung.themThanhTuu(idO, ten, nam, moTa)
    override suspend fun suaThanhTuu(idThanhTuu: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit> = khoNoiDung.suaThanhTuu(idThanhTuu, ten, nam, moTa)
    override suspend fun xoaThanhTuu(idThanhTuu: Int): Kq<Unit> = khoNoiDung.xoaThanhTuu(idThanhTuu)
    override suspend fun anhDaiDienCua(idO: Int): Kq<AnhDaiDienO> = anh.anhDaiDienCua(idO)
    override suspend fun themAnhDaiDien(idO: Int, duongDanAnh: String, loaiKhung: String, hieuUng: String): Kq<Unit> = anh.themAnhDaiDien(idO, duongDanAnh, loaiKhung, hieuUng)
    override suspend fun suaKieuAnh(idAvatar: Int, loaiKhung: String, hieuUng: String): Kq<Unit> = anh.suaKieuAnh(idAvatar, loaiKhung, hieuUng)
    override suspend fun dungLaiAnh(idAvatar: Int): Kq<Unit> = anh.dungLaiAnh(idAvatar)
    override suspend fun danhSachThanhVien(idKhongGian: Int): Kq<DanhSachThanhVien> = thanhVien.danhSach(idKhongGian)
    override suspend fun timTaiKhoanTheoSdt(idKhongGian: Int, sdt: String): Kq<KetQuaTimSdt?> = thanhVien.timTheoSdt(idKhongGian, sdt)
    override suspend fun moiTrucTiep(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = thanhVien.moiTrucTiep(idKhongGian, idTaiKhoan)
    override suspend fun taoMaMoi(idKhongGian: Int): Kq<MaCode> = thanhVien.taoMaMoi(idKhongGian)
    override suspend fun timOChuaGan(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>> = thanhVien.timOChuaGan(idKhongGian, tuKhoa)
    override suspend fun ganO(idKhongGian: Int, idTaiKhoan: Int, idO: Int): Kq<Unit> = thanhVien.ganO(idKhongGian, idTaiKhoan, idO)
    override suspend fun themOVaGan(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi?, idTaiKhoan: Int): Kq<OThanhVien> = thanhVien.themOVaGan(idKhongGian, f, quanHe, idTaiKhoan)
    override suspend fun doiTenKhongGian(idKhongGian: Int, ten: String): Kq<KhongGian> = caiDat.doiTen(idKhongGian, ten)
    override suspend fun datRiengTu(idKhongGian: Int, bat: Boolean): Kq<Unit> = caiDat.datRiengTu(idKhongGian, bat)
    override suspend fun xoaKhongGian(idKhongGian: Int): Kq<Unit> = caiDat.xoaKhongGian(idKhongGian)
    override suspend fun capQuanLy(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = caiDat.capQuanLy(idKhongGian, idTaiKhoan)
    override suspend fun haXuongThanhVien(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = caiDat.haXuongThanhVien(idKhongGian, idTaiKhoan)
    override suspend fun chanThanhVien(idKhongGian: Int, idTaiKhoan: Int, lyDo: String?): Kq<Unit> = caiDat.chanThanhVien(idKhongGian, idTaiKhoan, lyDo)
    override suspend fun goChan(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = caiDat.goChan(idKhongGian, idTaiKhoan)
    override suspend fun danhSachTaiKhoan(tuKhoaSdt: String, trang: Int): Kq<TrangTaiKhoan> = adminApp.danhSachTaiKhoan(tuKhoaSdt, trang)
    override suspend fun chiTietTaiKhoan(idTaiKhoan: Int): Kq<ChiTietTaiKhoan> = adminApp.chiTietTaiKhoan(idTaiKhoan)
    override suspend fun camTaiKhoan(idTaiKhoan: Int): Kq<Unit> = adminApp.camTaiKhoan(idTaiKhoan)
    override suspend fun goCamTaiKhoan(idTaiKhoan: Int): Kq<Unit> = adminApp.goCamTaiKhoan(idTaiKhoan)
    override suspend fun danhSachKhongGianHeThong(loc: BoLocKhongGian, trang: Int): Kq<TrangKhongGianHeThong> = adminApp.danhSachKhongGian(loc, trang)
    override suspend fun chiTietKhongGianHeThong(idKhongGian: Int): Kq<ChiTietKhongGianHeThong> = adminApp.chiTietKhongGian(idKhongGian)
    override suspend fun xoaKhongGianHeThong(idKhongGian: Int, lyDo: String): Kq<Unit> = adminApp.xoaKhongGian(idKhongGian, lyDo)
    override suspend fun duLieuCayChoAdminApp(idKhongGian: Int): Kq<DuLieuCay> = adminApp.duLieuCay(idKhongGian)
}
