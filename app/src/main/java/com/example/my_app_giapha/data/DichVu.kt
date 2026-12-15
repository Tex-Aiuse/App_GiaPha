package com.example.my_app_giapha.data

import com.example.my_app_giapha.data.supabase.SupabaseKho

object DichVu {
    /** Kho dữ liệu bất đồng bộ (suspend) nói chuyện với Supabase mà mọi màn hình dùng. */
    val kho: KhoDuLieu by lazy { SupabaseKho() }
}
