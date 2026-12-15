package com.example.my_app_giapha.data

import com.example.my_app_giapha.BuildConfig
import com.example.my_app_giapha.data.supabase.SupabaseKho

object DichVu {
    /** Kho đồng bộ cũ. Các màn hình chưa chuyển vẫn dùng; bỏ ở HT3. */
    val repository: Repository by lazy { FakeRepository() }

    /**
     * Kho bất đồng bộ (suspend) mà mọi màn hình dùng. Mặc định là KhoFake, bọc FakeRepository ở trên.
     * Bật cờ dung.supabase=true trong local.properties (BuildConfig.DUNG_SUPABASE) thì dùng SupabaseKho.
     * Đặt doTreMs = 400L để thử trạng thái "đang tải", nhớ trả về 0L khi commit.
     */
    val kho: KhoDuLieu by lazy {
        if (BuildConfig.DUNG_SUPABASE) SupabaseKho() else KhoFake(repository, doTreMs = 0L)
    }
}
