package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.LoiApp
import com.example.my_app_giapha.model.TaiKhoan
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.SignOutScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * Phần tài khoản của SupabaseKho (GD-01, 02, 04). Đăng nhập bằng Supabase Auth (OTP), dữ liệu tài khoản
 * đi qua các hàm RPC: kiem_tra_sdt, dang_ky, dang_nhap, cap_nhat_ho_so.
 */
internal class TaiKhoanSupabase(private val client: SupabaseClient, private val luu: PhienLuuTru) {

    @Volatile
    private var toi: TaiKhoan? = null

    private val nen = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var jobDangXuat: Job? = null

    fun hienTai(): TaiKhoan? = toi

    /**
     * Giữ đăng nhập (xem KhoDuLieu.khoiPhucPhien). Thứ tự: quá hạn 7 ngày thì bỏ phiên; nạp phiên đã lưu;
     * làm mới token (token cũ có thể đã hết hạn); hỏi máy chủ hồ sơ để chắc tài khoản chưa bị khóa.
     */
    suspend fun khoiPhucPhien(): Kq<TaiKhoan?> {
        toi?.let { return Kq.Ok(it) }
        jobDangXuat?.join()      // đang đăng xuất dở thì chờ xong, tránh nạp lại đúng phiên sắp bị xóa
        return goiMayChu {
            if (!luu.conHan()) {
                boPhien()
                return@goiMayChu Kq.Ok(null)
            }
            if (!client.auth.loadFromStorage(autoRefresh = false)) return@goiMayChu Kq.Ok(null)
            try {
                client.auth.refreshCurrentSession()
            } catch (e: RestException) {
                if (e.statusCode in 400..499) {      // refresh token đã bị thu hồi hoặc hết hạn
                    boPhien()
                    return@goiMayChu Kq.Ok(null)
                }
                throw e
            }
            val tk = try {
                client.postgrest.rpc("ho_so_cua_toi").decodeAs<TaiKhoanDto>().thanhModel()
            } catch (e: PostgrestRestException) {
                when (e.hint) {
                    LoiApp.TAI_KHOAN_BI_KHOA.name -> {
                        boPhien()
                        return@goiMayChu Kq.Loi(LoiApp.TAI_KHOAN_BI_KHOA, e.error)
                    }
                    LoiApp.CHUA_DANG_NHAP.name -> {
                        boPhien()
                        return@goiMayChu Kq.Ok(null)
                    }
                    else -> throw e
                }
            }
            toi = tk
            luu.ghiLanMo()
            Kq.Ok(tk)
        }
    }

    suspend fun guiMaDangKy(sdt: String): Kq<Unit> = goiMayChu {
        if (!hopLeSdt(sdt)) return@goiMayChu sdtSai()
        if (kiemTraSdt(sdt) != "CHUA_DANG_KY")
            return@goiMayChu Kq.Loi(LoiApp.DA_TON_TAI, "Số điện thoại này đã đăng ký")
        guiOtp(sdt)
        Kq.Ok(Unit)
    }

    suspend fun guiMaDangNhap(sdt: String): Kq<Unit> = goiMayChu {
        if (!hopLeSdt(sdt)) return@goiMayChu sdtSai()
        when (kiemTraSdt(sdt)) {
            "CHUA_DANG_KY" -> Kq.Loi(LoiApp.CHUA_DANG_KY, "Số điện thoại chưa đăng ký")
            "BI_KHOA" -> Kq.Loi(LoiApp.TAI_KHOAN_BI_KHOA, "Tài khoản đã bị khóa")
            else -> {
                guiOtp(sdt)
                Kq.Ok(Unit)
            }
        }
    }

    suspend fun dangKy(ten: String, sdt: String, otp: String): Kq<TaiKhoan> = goiMayChu {
        // Kiểm tra trước khi xác nhận mã, để lỗi nhập liệu không làm mất mã OTP.
        if (ten.isBlank()) return@goiMayChu Kq.Loi(LoiApp.DU_LIEU_KHONG_HOP_LE, "Vui lòng nhập tên của bạn")
        if (ten.trim().length > 200) return@goiMayChu Kq.Loi(LoiApp.DU_LIEU_KHONG_HOP_LE, "Tên hiển thị quá dài")
        if (!hopLeSdt(sdt)) return@goiMayChu sdtSai()
        xacNhanRoiGoi(sdt, otp) {
            client.postgrest.rpc("dang_ky", buildJsonObject { put("p_ten", ten) }).decodeAs<TaiKhoanDto>()
        }
    }

    suspend fun dangNhap(sdt: String, otp: String): Kq<TaiKhoan> = goiMayChu {
        if (!hopLeSdt(sdt)) return@goiMayChu sdtSai()
        xacNhanRoiGoi(sdt, otp) {
            client.postgrest.rpc("dang_nhap").decodeAs<TaiKhoanDto>()
        }
    }

    /** Đồng bộ theo KhoDuLieu: quên tài khoản ngay, phần báo máy chủ chạy nền. */
    fun dangXuat() {
        toi = null
        jobDangXuat = nen.launch { boPhien() }
    }

    suspend fun capNhatHoSo(tenHienThi: String, email: String?): Kq<TaiKhoan> = goiMayChu {
        val dto = client.postgrest.rpc("cap_nhat_ho_so", buildJsonObject {
            put("p_ten", tenHienThi)
            put("p_email", email)
        }).decodeAs<TaiKhoanDto>()
        Kq.Ok(dto.thanhModel().also { toi = it })
    }

    /**
     * Lấy mã OTP mà hook "Send SMS" đã ghi lại (hàm lay_ma_otp: chỉ trả mã tạo trong 60 giây, lấy một lần rồi xóa).
     * Chỉ là tiện ích hiển thị nên không bao giờ báo lỗi: có sự cố gì cũng coi như không có mã.
     */
    suspend fun layMaOtpGiaLap(sdt: String): String? {
        if (!hopLeSdt(sdt)) return null
        return try {
            val body = client.postgrest.rpc("lay_ma_otp", buildJsonObject { put("p_sdt", sdt) }).data.trim()
            if (body.isEmpty()) null
            else Json.parseToJsonElement(body).jsonPrimitive.contentOrNull?.takeIf { it.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun kiemTraSdt(sdt: String): String {
        jobDangXuat?.join()     // chờ đăng xuất xong để nó không xóa nhầm phiên mới
        return client.postgrest.rpc("kiem_tra_sdt", buildJsonObject { put("p_sdt", sdt) }).decodeAs<String>()
    }

    private suspend fun guiOtp(sdt: String) {
        // createUser = true: tài khoản mẫu chưa có người dùng Auth, được tạo ở lần đăng nhập đầu.
        client.auth.signInWith(OTP) {
            phone = soQuocTe(sdt)
            createUser = true
        }
    }

    /** Xác nhận OTP để có phiên, rồi gọi RPC hồ sơ. RPC không thành công thì bỏ phiên vừa tạo. */
    private suspend fun xacNhanRoiGoi(sdt: String, otp: String, rpc: suspend () -> TaiKhoanDto): Kq<TaiKhoan> {
        jobDangXuat?.join()
        client.auth.verifyPhoneOtp(type = OtpType.Phone.SMS, phone = soQuocTe(sdt), token = otp)
        var xong = false
        try {
            val tk = rpc().thanhModel()
            toi = tk
            xong = true
            return Kq.Ok(tk)
        } finally {
            if (!xong) withContext(NonCancellable) { boPhien() }
        }
    }

    private suspend fun boPhien() {
        runCatching { client.auth.signOut(SignOutScope.LOCAL) }
        runCatching { client.auth.clearSession() }    // mất mạng vẫn phải xóa phiên trên máy
    }

    private fun hopLeSdt(s: String) = s.length == 10 && s.all { it.isDigit() } && s.startsWith("0")
    private fun sdtSai() = Kq.Loi(LoiApp.DU_LIEU_KHONG_HOP_LE, "Số điện thoại không hợp lệ")

    /** "0912345678" -> "+84912345678" */
    private fun soQuocTe(sdt: String) = "+84" + sdt.drop(1)
}
