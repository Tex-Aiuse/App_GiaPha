package com.example.my_app_giapha.data.supabase

import android.content.Context
import com.example.my_app_giapha.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemoryCodeVerifierCache
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import java.io.File

/**
 * Máy khách Supabase dùng chung cho cả app. Địa chỉ và khóa lấy từ BuildConfig (đã nạp từ local.properties ở SB4).
 * Chỉ dùng khóa publishable; không bao giờ đưa khóa secret hay service_role vào app.
 * Phải gọi [khoiTao] một lần ở Application.onCreate trước khi dùng [client] hoặc [luuPhien].
 */
object Supabase {
    private lateinit var appContext: Context

    fun khoiTao(context: Context) {
        appContext = context.applicationContext
    }

    /** Thư mục cache ảnh đã tải từ Storage (xem AnhMayChu). */
    fun thuMucAnhMayChu(): File = File(appContext.cacheDir, "anh_may_chu").apply { mkdirs() }

    /** Nơi lưu phiên đăng nhập có mã hóa trên máy (giữ đăng nhập 7 ngày). */
    val luuPhien: PhienLuuTru by lazy { PhienLuuTru(appContext) }

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth) {
                sessionManager = luuPhien
                autoSaveToStorage = true        // lưu phiên mỗi lần đăng nhập hoặc làm mới token
                autoLoadFromStorage = false     // nạp phiên do TaiKhoanSupabase.khoiPhucPhien làm, có kiểm tra hạn 7 ngày
                codeVerifierCache = MemoryCodeVerifierCache()   // không dùng đăng nhập PKCE/OAuth
            }
            install(Postgrest)
            install(Storage)
        }
    }
}
