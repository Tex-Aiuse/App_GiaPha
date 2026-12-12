package com.example.my_app_giapha

import android.app.Application
import com.example.my_app_giapha.ui.common.AnhFile

class GiaPhaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AnhFile.donDep(this)
    }
}
