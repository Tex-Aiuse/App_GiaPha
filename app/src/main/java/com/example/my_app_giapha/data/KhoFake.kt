package com.example.my_app_giapha.data

import com.example.my_app_giapha.model.*
import java.time.LocalDate
import kotlinx.coroutines.delay

/**
 * Bản KhoDuLieu chạy trên dữ liệu cứng: bọc FakeRepository (đồng bộ) trong hàm suspend.
 * doTreMs > 0 làm mỗi lệnh gọi chờ thêm từng ấy mili giây, để thử trạng thái "đang tải" trên màn hình.
 * Tạm thời, bỏ ở HT3 cùng FakeRepository.
 */
class KhoFake(
    private val r: Repository,
    private val doTreMs: Long = 0L
) : KhoDuLieu {

    private suspend fun <T> chay(khoi: () -> T): T {
        if (doTreMs > 0) delay(doTreMs)
        return khoi()
    }

    override suspend fun guiMaDangKy(sdt: String): Kq<Unit> = chay { r.guiMaDangKy(sdt) }
    override suspend fun guiMaDangNhap(sdt: String): Kq<Unit> = chay { r.guiMaDangNhap(sdt) }
    override suspend fun dangKy(ten: String, sdt: String, otp: String): Kq<TaiKhoan> = chay { r.dangKy(ten, sdt, otp) }
    override suspend fun dangNhap(sdt: String, otp: String): Kq<TaiKhoan> = chay { r.dangNhap(sdt, otp) }
    override fun dangXuat() = r.dangXuat()
    override fun taiKhoanHienTai(): TaiKhoan? = r.taiKhoanHienTai()
    override suspend fun capNhatHoSo(tenHienThi: String, email: String?): Kq<TaiKhoan> = chay { r.capNhatHoSo(tenHienThi, email) }
    override suspend fun layMaOtpGiaLap(sdt: String): String? = null   // bản Fake dùng mã cố định, không có tin nhắn
    override suspend fun khoiPhucPhien(): Kq<TaiKhoan?> = Kq.Ok(null)   // bản Fake không nhớ đăng nhập
    override suspend fun danhSachKhongGian(tuKhoa: String): Kq<List<KhongGianCuaToi>> = chay { r.danhSachKhongGian(tuKhoa) }
    override suspend fun taoKhongGian(ten: String): Kq<KhongGian> = chay { r.taoKhongGian(ten) }
    override suspend fun vaoBangMa(ma: String): Kq<KhongGian> = chay { r.vaoBangMa(ma) }
    override suspend fun vaiTroCuaToi(idKhongGian: Int): ThanVienTrongKGian? = chay { r.vaiTroCuaToi(idKhongGian) }
    override suspend fun duLieuCay(idKhongGian: Int): Kq<DuLieuCay> = chay { r.duLieuCay(idKhongGian) }
    override suspend fun chiTietO(idO: Int): Kq<ChiTietO> = chay { r.chiTietO(idO) }
    override suspend fun datTuVong(idO: Int, conSong: Boolean, ngayMat: java.time.LocalDate?): Kq<OThanhVien> = chay { r.datTuVong(idO, conSong, ngayMat) }
    override suspend fun datTruongToc(idO: Int, laTruongToc: Boolean): Kq<OThanhVien> = chay { r.datTruongToc(idO, laTruongToc) }
    override suspend fun xemTruocXoaO(idO: Int): Kq<TacDongXoa> = chay { r.xemTruocXoaO(idO) }
    override suspend fun xoaO(idO: Int): Kq<Unit> = chay { r.xoaO(idO) }
    override suspend fun themO(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi?): Kq<OThanhVien> = chay { r.themO(idKhongGian, f, quanHe) }
    override suspend fun suaO(idO: Int, f: FormO): Kq<OThanhVien> = chay { r.suaO(idO, f) }
    override suspend fun timO(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>> = chay { r.timO(idKhongGian, tuKhoa) }
    override suspend fun quanHeChaMeCua(idO: Int): Kq<QuanHeChaMeCuaO> = chay { r.quanHeChaMeCua(idO) }
    override suspend fun timUngVienChaMe(idO: Int, chieu: ChieuQuanHe, tuKhoa: String): Kq<List<KetQuaTim>> = chay { r.timUngVienChaMe(idO, chieu, tuKhoa) }
    override suspend fun themQuanHeChaMe(idO: Int, chieu: ChieuQuanHe, idNguoiKia: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?): Kq<Unit> = chay { r.themQuanHeChaMe(idO, chieu, idNguoiKia, loai, ngayXacLap) }
    override suspend fun suaQuanHeChaMe(idCon: Int, idPhuHuynh: Int, loai: LoaiQuanHe, ngayXacLap: LocalDate?): Kq<Unit> = chay { r.suaQuanHeChaMe(idCon, idPhuHuynh, loai, ngayXacLap) }
    override suspend fun xoaQuanHeChaMe(idCon: Int, idPhuHuynh: Int): Kq<Unit> = chay { r.xoaQuanHeChaMe(idCon, idPhuHuynh) }
    override suspend fun honNhanCua(idO: Int): Kq<HonNhanCuaO> = chay { r.honNhanCua(idO) }
    override suspend fun timUngVienHonNhan(idO: Int, tuKhoa: String): Kq<List<KetQuaTim>> = chay { r.timUngVienHonNhan(idO, tuKhoa) }
    override suspend fun themHonNhan(idO: Int, idNguoiKia: Int, ngayCoi: LocalDate?, thuTu: Int): Kq<Unit> = chay { r.themHonNhan(idO, idNguoiKia, ngayCoi, thuTu) }
    override suspend fun suaHonNhan(id: Int, ngayCoi: LocalDate?, trangThai: TrangThaiHonNhan, ngayLyHon: LocalDate?, thuTu: Int): Kq<Unit> = chay { r.suaHonNhan(id, ngayCoi, trangThai, ngayLyHon, thuTu) }
    override suspend fun xoaHonNhan(id: Int): Kq<Unit> = chay { r.xoaHonNhan(id) }
    override suspend fun anQuanHeChaMe(idCon: Int, idPhuHuynh: List<Int>, an: Boolean): Kq<Unit> = chay { r.anQuanHeChaMe(idCon, idPhuHuynh, an) }
    override suspend fun anHonNhan(idHonNhan: Int, an: Boolean): Kq<Unit> = chay { r.anHonNhan(idHonNhan, an) }
    override suspend fun tieuSuVaBinhLuan(idO: Int): Kq<TieuSuVaBinhLuan> = chay { r.tieuSuVaBinhLuan(idO) }
    override suspend fun luuTieuSu(idO: Int, noiDung: String): Kq<Unit> = chay { r.luuTieuSu(idO, noiDung) }
    override suspend fun themBinhLuan(idO: Int, noiDung: String): Kq<Unit> = chay { r.themBinhLuan(idO, noiDung) }
    override suspend fun xoaBinhLuan(idBinhLuan: Int): Kq<Unit> = chay { r.xoaBinhLuan(idBinhLuan) }
    override suspend fun thanhTuuCua(idO: Int): Kq<DanhSachThanhTuu> = chay { r.thanhTuuCua(idO) }
    override suspend fun themThanhTuu(idO: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit> = chay { r.themThanhTuu(idO, ten, nam, moTa) }
    override suspend fun suaThanhTuu(idThanhTuu: Int, ten: String, nam: Int?, moTa: String?): Kq<Unit> = chay { r.suaThanhTuu(idThanhTuu, ten, nam, moTa) }
    override suspend fun xoaThanhTuu(idThanhTuu: Int): Kq<Unit> = chay { r.xoaThanhTuu(idThanhTuu) }
    override suspend fun anhDaiDienCua(idO: Int): Kq<AnhDaiDienO> = chay { r.anhDaiDienCua(idO) }
    override suspend fun themAnhDaiDien(idO: Int, duongDanAnh: String, loaiKhung: String, hieuUng: String): Kq<Unit> = chay { r.themAnhDaiDien(idO, duongDanAnh, loaiKhung, hieuUng) }
    override suspend fun suaKieuAnh(idAvatar: Int, loaiKhung: String, hieuUng: String): Kq<Unit> = chay { r.suaKieuAnh(idAvatar, loaiKhung, hieuUng) }
    override suspend fun dungLaiAnh(idAvatar: Int): Kq<Unit> = chay { r.dungLaiAnh(idAvatar) }
    override suspend fun danhSachThanhVien(idKhongGian: Int): Kq<DanhSachThanhVien> = chay { r.danhSachThanhVien(idKhongGian) }
    override suspend fun timTaiKhoanTheoSdt(idKhongGian: Int, sdt: String): Kq<KetQuaTimSdt?> = chay { r.timTaiKhoanTheoSdt(idKhongGian, sdt) }
    override suspend fun moiTrucTiep(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = chay { r.moiTrucTiep(idKhongGian, idTaiKhoan) }
    override suspend fun taoMaMoi(idKhongGian: Int): Kq<MaCode> = chay { r.taoMaMoi(idKhongGian) }
    override suspend fun timOChuaGan(idKhongGian: Int, tuKhoa: String): Kq<List<KetQuaTim>> = chay { r.timOChuaGan(idKhongGian, tuKhoa) }
    override suspend fun ganO(idKhongGian: Int, idTaiKhoan: Int, idO: Int): Kq<Unit> = chay { r.ganO(idKhongGian, idTaiKhoan, idO) }
    override suspend fun themOVaGan(idKhongGian: Int, f: FormO, quanHe: QuanHeMoi?, idTaiKhoan: Int): Kq<OThanhVien> = chay { r.themOVaGan(idKhongGian, f, quanHe, idTaiKhoan) }
    override suspend fun doiTenKhongGian(idKhongGian: Int, ten: String): Kq<KhongGian> = chay { r.doiTenKhongGian(idKhongGian, ten) }
    override suspend fun datRiengTu(idKhongGian: Int, bat: Boolean): Kq<Unit> = chay { r.datRiengTu(idKhongGian, bat) }
    override suspend fun xoaKhongGian(idKhongGian: Int): Kq<Unit> = chay { r.xoaKhongGian(idKhongGian) }
    override suspend fun capQuanLy(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = chay { r.capQuanLy(idKhongGian, idTaiKhoan) }
    override suspend fun haXuongThanhVien(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = chay { r.haXuongThanhVien(idKhongGian, idTaiKhoan) }
    override suspend fun chanThanhVien(idKhongGian: Int, idTaiKhoan: Int, lyDo: String?): Kq<Unit> = chay { r.chanThanhVien(idKhongGian, idTaiKhoan, lyDo) }
    override suspend fun goChan(idKhongGian: Int, idTaiKhoan: Int): Kq<Unit> = chay { r.goChan(idKhongGian, idTaiKhoan) }
    override suspend fun danhSachTaiKhoan(tuKhoaSdt: String, trang: Int): Kq<TrangTaiKhoan> = chay { r.danhSachTaiKhoan(tuKhoaSdt, trang) }
    override suspend fun chiTietTaiKhoan(idTaiKhoan: Int): Kq<ChiTietTaiKhoan> = chay { r.chiTietTaiKhoan(idTaiKhoan) }
    override suspend fun camTaiKhoan(idTaiKhoan: Int): Kq<Unit> = chay { r.camTaiKhoan(idTaiKhoan) }
    override suspend fun goCamTaiKhoan(idTaiKhoan: Int): Kq<Unit> = chay { r.goCamTaiKhoan(idTaiKhoan) }
    override suspend fun danhSachKhongGianHeThong(loc: BoLocKhongGian, trang: Int): Kq<TrangKhongGianHeThong> = chay { r.danhSachKhongGianHeThong(loc, trang) }
    override suspend fun chiTietKhongGianHeThong(idKhongGian: Int): Kq<ChiTietKhongGianHeThong> = chay { r.chiTietKhongGianHeThong(idKhongGian) }
    override suspend fun xoaKhongGianHeThong(idKhongGian: Int, lyDo: String): Kq<Unit> = chay { r.xoaKhongGianHeThong(idKhongGian, lyDo) }
    override suspend fun duLieuCayChoAdminApp(idKhongGian: Int): Kq<DuLieuCay> = chay { r.duLieuCayChoAdminApp(idKhongGian) }
}
