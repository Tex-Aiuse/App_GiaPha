package com.example.my_app_giapha

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.datNutHanhDong
import com.example.my_app_giapha.ui.common.datNhanVaiTro
import com.example.my_app_giapha.ui.common.datNhanBiChan
import com.example.my_app_giapha.ui.common.ganDinhDangSdt
import com.example.my_app_giapha.databinding.ActivityMainBinding
import com.example.my_app_giapha.ui.common.hienHopXacNhan

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.appBar.datTieuDe(this, "Hồ sơ cá nhân")
        binding.appBar.datNutHanhDong(this, R.drawable.bieutuong_ba_cham, "Menu") { }

        binding.phoneInput.etPhone.ganDinhDangSdt()
        binding.otp.onCompleted = { code -> binding.otp.isError = code != "123456" }

        binding.b1.datNhanVaiTro("Admin")
        binding.b2.datNhanVaiTro("QuanLy")
        binding.b3.datNhanVaiTro("ThanhVien")
        binding.b4.datNhanVaiTro("ThanhVienHo")
        binding.b5.datNhanVaiTro("KhachTam")
        binding.b6.datNhanBiChan()

        binding.b1.setOnClickListener {
            hienHopXacNhan(
                "Xóa Gia phả họ Nguyễn?",
                "Toàn bộ dữ liệu — thành viên, cây gia phả, tiểu sử, bình luận — sẽ bị xóa vĩnh viễn. Hành động này không thể hoàn tác.",
                "Xóa"
            ) { }
        }
        binding.b3.setOnClickListener {
            hienHopXacNhan("Cấp quyền Quản lý?", "Nguyễn Minh Khôi sẽ có thể chỉnh sửa cây gia phả.", "Cấp", destructive = false) { }
        }

        binding.b2.setOnClickListener { binding.stateView.showLoading() }
        binding.b4.setOnClickListener { binding.stateView.showEmpty("Chưa có thành viên nào.") }
        binding.b5.setOnClickListener { binding.stateView.showError { binding.stateView.showLoading() } }
        binding.b6.setOnClickListener { binding.stateView.hide() }

        binding.pagination.onPageChange = { p -> binding.pagination.setPage(p, 15) }
        binding.pagination.setPage(2, 15)
    }
}