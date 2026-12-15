package com.example.my_app_giapha.data.supabase

import com.example.my_app_giapha.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Máy khách Supabase dùng chung cho cả app. Địa chỉ và khóa lấy từ BuildConfig (đã nạp từ local.properties ở SB4).
 * Chỉ dùng khóa publishable; không bao giờ đưa khóa secret hay service_role vào app.
 * SupabaseKho (khung ở SB7) sẽ dùng máy khách này khi nối từng nhóm ở giai đoạn NK.
 */
object Supabase {
    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth) {
                // Chưa lưu phiên xuống máy; việc giữ đăng nhập 7 ngày sẽ lưu có mã hóa ở bước sau.
                autoLoadFromStorage = false
                autoSaveToStorage = false
            }
            install(Postgrest)
        }
    }
}
