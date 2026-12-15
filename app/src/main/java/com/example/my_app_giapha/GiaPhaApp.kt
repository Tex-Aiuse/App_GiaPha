package com.example.my_app_giapha

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.my_app_giapha.data.supabase.Supabase
import com.example.my_app_giapha.ui.common.TepAnh

class GiaPhaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TepAnh.donDep(this)
        if (BuildConfig.DUNG_SUPABASE) {
            Supabase.khoiTao(this)
            // Giữ đăng nhập 7 ngày tính từ lần dùng gần nhất: ghi mốc mỗi khi một màn hình rời khỏi phía trước.
            registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
                override fun onActivityStopped(activity: Activity) = Supabase.luuPhien.ghiLanMo()
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
                override fun onActivityStarted(activity: Activity) {}
                override fun onActivityResumed(activity: Activity) {}
                override fun onActivityPaused(activity: Activity) {}
                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
                override fun onActivityDestroyed(activity: Activity) {}
            })
        }
    }
}
