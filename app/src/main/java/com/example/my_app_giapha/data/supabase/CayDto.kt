package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.DuLieuCay
import com.example.my_app_giapha.model.Avatar
import com.example.my_app_giapha.model.GioiTinh
import com.example.my_app_giapha.model.LoaiQuanHe
import com.example.my_app_giapha.model.OThanhVien
import com.example.my_app_giapha.model.QHeHonNhan
import com.example.my_app_giapha.model.QuanHeChaMe
import com.example.my_app_giapha.model.TrangThaiAvatar
import com.example.my_app_giapha.model.TrangThaiHonNhan
import com.example.my_app_giapha.model.TrangThaiLienKet
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Kết quả của RPC du_lieu_cay. Không có cccd: cây không cần, server không gửi xuống. */
@Serializable
internal data class DuLieuCayDto(
    @SerialName("khong_gian") val khongGian: KhongGianDto,
    val toi: ThanVienDto,
    @SerialName("o_thanh_vien") val oThanhVien: List<OThanhVienDto> = emptyList(),
    @SerialName("quan_he_cha_me") val quanHeChaMe: List<QuanHeChaMeDto> = emptyList(),
    @SerialName("hon_nhan") val honNhan: List<HonNhanDto> = emptyList(),
    @SerialName("anh_dang_dung") val anhDangDung: List<AvatarDto> = emptyList()
) {
    /** Mọi đường dẫn ảnh trong kết quả, để tải trước về máy. */
    fun duongAnh(): List<String?> = anhDangDung.map { it.duongDanAnh }

    fun thanhModel() = DuLieuCay(
        khongGian = khongGian.thanhModel(),
        toi = toi.thanhModel(),
        oThanhVien = oThanhVien.map { it.thanhModel() },
        quanHeChaMe = quanHeChaMe.map { it.thanhModel() },
        honNhan = honNhan.map { it.thanhModel() },
        anhDangDung = anhDangDung.map { it.thanhModel() }.associateBy { it.idOThanhVien }
    )
}

@Serializable
internal data class OThanhVienDto(
    @SerialName("id_o_thanh_vien") val idOThanhVien: Int,
    @SerialName("id_khong_gian") val idKhongGian: Int,
    @SerialName("ho_ten") val hoTen: String,
    @SerialName("biet_danh") val bietDanh: String? = null,
    @SerialName("gioi_tinh") val gioiTinh: String? = null,
    @SerialName("ngay_sinh") val ngaySinh: String? = null,
    @SerialName("que_quan") val queQuan: String? = null,
    @SerialName("con_song") val conSong: Boolean = true,
    @SerialName("ngay_mat") val ngayMat: String? = null,
    val cccd: String? = null,
    @SerialName("trang_thai_lien_ket") val trangThaiLienKet: String = "DangNoi",
    @SerialName("la_truong_toc") val laTruongToc: Boolean = false
) {
    fun thanhModel() = OThanhVien(
        idOThanhVien = idOThanhVien,
        idKhongGian = idKhongGian,
        hoTen = hoTen,
        bietDanh = bietDanh,
        gioiTinh = GioiTinh.fromDb(gioiTinh),
        ngaySinh = ngaySinh?.let { LocalDate.parse(it) },
        queQuan = queQuan,
        conSong = conSong,
        ngayMat = ngayMat?.let { LocalDate.parse(it) },
        cccd = cccd,
        trangThaiLienKet = TrangThaiLienKet.fromDb(trangThaiLienKet),
        laTruongToc = laTruongToc
    )
}

@Serializable
internal data class QuanHeChaMeDto(
    @SerialName("id_con") val idCon: Int,
    @SerialName("id_phu_huynh") val idPhuHuynh: Int,
    @SerialName("loai_qhe_voi_con") val loai: String,
    @SerialName("ngay_xac_lap") val ngayXacLap: String? = null,
    @SerialName("hien_thi_lien_ket") val hienThiLienKet: Boolean = true
) {
    fun thanhModel() = QuanHeChaMe(
        idCon = idCon,
        idPhuHuynh = idPhuHuynh,
        loai = LoaiQuanHe.fromDb(loai),
        ngayXacLap = ngayXacLap?.let { LocalDate.parse(it) },
        hienThiLienKet = hienThiLienKet
    )
}

@Serializable
internal data class HonNhanDto(
    val id: Int,
    @SerialName("id_chong") val idChong: Int,
    @SerialName("id_vo") val idVo: Int,
    @SerialName("ngay_coi") val ngayCoi: String? = null,
    @SerialName("ngay_ly_hon") val ngayLyHon: String? = null,
    @SerialName("trang_thai") val trangThai: String = "DangKetHon",
    @SerialName("thu_tu_hon_nhan") val thuTuHonNhan: Int? = null,
    @SerialName("hien_thi_lien_ket") val hienThiLienKet: Boolean = true
) {
    fun thanhModel() = QHeHonNhan(
        id = id,
        idChong = idChong,
        idVo = idVo,
        ngayCoi = ngayCoi?.let { LocalDate.parse(it) },
        ngayLyHon = ngayLyHon?.let { LocalDate.parse(it) },
        trangThai = TrangThaiHonNhan.fromDb(trangThai),
        thuTuHonNhan = thuTuHonNhan,
        hienThiLienKet = hienThiLienKet
    )
}

@Serializable
internal data class AvatarDto(
    @SerialName("id_avatar") val idAvatar: Int,
    @SerialName("id_o_thanh_vien") val idOThanhVien: Int,
    @SerialName("duong_dan_anh") val duongDanAnh: String? = null,
    @SerialName("loai_khung") val loaiKhung: String? = null,
    @SerialName("hieu_ung") val hieuUng: String? = null,
    @SerialName("trang_thai") val trangThai: String = "DangDung",
    @SerialName("ngay_tao") val ngayTao: String
) {
    fun thanhModel() = Avatar(
        idAvatar = idAvatar,
        idOThanhVien = idOThanhVien,
        duongDanAnh = AnhMayChu.duongHienThi(duongDanAnh),
        loaiKhung = loaiKhung,
        hieuUng = hieuUng,
        trangThai = TrangThaiAvatar.fromDb(trangThai),
        ngayTao = gioTrenMay(ngayTao)
    )
}
