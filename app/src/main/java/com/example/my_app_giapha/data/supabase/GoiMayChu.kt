package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.LoiApp
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import kotlinx.coroutines.CancellationException
import java.io.IOException

/**
 * Bọc mọi lời gọi máy chủ, đổi ngoại lệ thành Kq.Loi. Dùng chung cho mọi nhóm của SupabaseKho.
 * Quy ước lỗi của RPC: message = câu tiếng Việt, hint = tên một giá trị LoiApp.
 */
internal suspend fun <T> goiMayChu(khoi: suspend () -> Kq<T>): Kq<T> =
    try {
        khoi()
    } catch (e: CancellationException) {
        throw e
    } catch (e: PostgrestRestException) {
        val loi = LoiApp.entries.firstOrNull { it.name == e.hint }
        if (loi != null) Kq.Loi(loi, e.error) else loiMayChu()
    } catch (e: AuthRestException) {
        when (e.errorCode) {
            AuthErrorCode.OtpExpired -> Kq.Loi(LoiApp.OTP_SAI, "Mã xác thực không đúng hoặc đã hết hạn")
            AuthErrorCode.OverSmsSendRateLimit, AuthErrorCode.OverRequestRateLimit ->
                Kq.Loi(LoiApp.DU_LIEU_KHONG_HOP_LE, "Bạn thao tác quá nhanh, vui lòng đợi một lúc rồi thử lại")
            else -> loiMayChu()
        }
    } catch (e: RestException) {
        loiMayChu()
    } catch (e: HttpRequestException) {
        matKetNoi()
    } catch (e: IOException) {
        matKetNoi()
    } catch (e: Exception) {
        loiMayChu()
    }

private fun matKetNoi() =
    Kq.Loi(LoiApp.MAT_KET_NOI, "Không thể tải dữ liệu. Vui lòng kiểm tra kết nối.")

private fun loiMayChu() =
    Kq.Loi(LoiApp.MAT_KET_NOI, "Máy chủ đang gặp lỗi, vui lòng thử lại")
