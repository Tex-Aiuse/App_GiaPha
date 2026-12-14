package com.example.my_app_giapha.data.supabase

import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.my_app_giapha.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Máy khách Supabase dùng chung cho cả app. Địa chỉ và khóa lấy từ BuildConfig (đã nạp từ local.properties ở SB4).
 * Chỉ dùng khóa publishable; không bao giờ đưa khóa secret hay service_role vào app.
 */
object Supabase {
    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Postgrest)
        }
    }
}

/** Một dòng của bảng thử ket_noi_thu (xem SB5_ket_noi_thu.sql). */
@Serializable
data class KetNoiThu(
    val id: Int,
    @SerialName("noi_dung") val noiDung: String
)

/**
 * SB5: gọi thử một truy vấn. TẠM THỜI, bỏ ở SB7 cùng bảng ket_noi_thu.
 * Kết quả ghi vào Logcat (lọc theo thẻ "SB5") và hiện Toast; chỉ chạy ở bản debug.
 */
object SupabaseKetNoi {
    private const val TAG = "SB5"

    suspend fun docThu(): Result<KetNoiThu?> = runCatching {
        Supabase.client.from("ket_noi_thu")
            .select { limit(1) }
            .decodeSingleOrNull<KetNoiThu>()
    }

    fun thu(activity: AppCompatActivity) {
        if (!BuildConfig.DEBUG) return
        activity.lifecycleScope.launch {
            docThu().fold(
                onSuccess = { dong ->
                    val tin = if (dong != null) "Đọc được: id=${dong.id}, noi_dung=${dong.noiDung}"
                    else "Kết nối được nhưng bảng trống hoặc chưa có policy cho anon (chưa chạy SB5_ket_noi_thu.sql?)"
                    Log.d(TAG, tin)
                    Toast.makeText(activity, tin, Toast.LENGTH_LONG).show()
                },
                onFailure = { e ->
                    Log.e(TAG, "Lỗi gọi Supabase: ${e::class.simpleName}: ${e.message}", e)
                    Toast.makeText(activity, "Lỗi Supabase: ${e.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}
