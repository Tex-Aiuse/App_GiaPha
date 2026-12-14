package com.example.my_app_giapha.ui.space

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.my_app_giapha.R
import com.example.my_app_giapha.data.Kq
import com.example.my_app_giapha.data.KhongGianCuaToi
import com.example.my_app_giapha.data.DichVu
import com.example.my_app_giapha.databinding.ActivitySpaceListBinding
import com.example.my_app_giapha.databinding.DialogCreateSpaceBinding
import com.example.my_app_giapha.databinding.ItemSpaceBinding
import com.example.my_app_giapha.ui.Routes
import com.example.my_app_giapha.ui.common.ChamNgoaiAnBanPhim
import com.example.my_app_giapha.ui.common.lotLeHeThong
import com.example.my_app_giapha.ui.common.chuCaiDau
import com.example.my_app_giapha.ui.common.datNhanVaiTro
import com.example.my_app_giapha.ui.common.datTieuDe
import com.example.my_app_giapha.ui.common.hienChuLoi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** GD-03 — Danh sách Không gian của tôi. */
class SpaceListActivity : AppCompatActivity() {

    private lateinit var b: ActivitySpaceListBinding
    private val kho get() = DichVu.kho
    private var daCoDuLieu = false
    private var jobTai: Job? = null
    private val adapter = SpaceAdapter { Routes.moKhongGian(this, it.khongGian.idKhongGian) }
    private val chamNgoai = ChamNgoaiAnBanPhim(this)

    /** Chạm ngoài ô "Tìm theo tên không gian" thì ẩn bàn phím, cú chạm đó không mở không gian nào. */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean =
        if (chamNgoai.xuLy(ev)) true else super.dispatchTouchEvent(ev)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySpaceListBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Thanh tiêu đề: dùng nút bên trái làm nút mở sidebar
        b.appBar.datTieuDe(this, "Không gian của tôi")
        b.appBar.btnBack.setImageResource(R.drawable.bieutuong_menu)
        b.appBar.btnBack.contentDescription = "Mở menu"
        b.appBar.btnBack.setOnClickListener { b.drawer.openDrawer(GravityCompat.START) }

        b.drawerPanel.lotLeHeThong()
        keepFabAboveNavBar()

        b.rvSpaces.layoutManager = LinearLayoutManager(this)
        b.rvSpaces.adapter = adapter
        b.etSearch.doAfterTextChanged { load() }

        b.fab.setOnClickListener { showCreateDialog() }
        setupDrawer()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (b.drawer.isDrawerOpen(GravityCompat.START)) {
                    b.drawer.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    /** Màn trước/sau quay về đều tải lại toàn bộ. */
    override fun onResume() {
        super.onResume()
        bindAccount()
        load()
    }

    private fun load() {
        val query = b.etSearch.text.toString()
        if (!daCoDuLieu) b.stateView.showLoading()
        jobTai?.cancel()                                  // gõ nhanh: chỉ giữ lần tải mới nhất
        jobTai = lifecycleScope.launch {
            when (val r = kho.danhSachKhongGian(query)) {
                is Kq.Loi -> {
                    adapter.submit(emptyList())
                    b.stateView.showError(r.thongBao) { load() }
                }
                is Kq.Ok -> {
                    daCoDuLieu = true
                    adapter.submit(r.giaTri)
                    when {
                        r.giaTri.isNotEmpty() -> b.stateView.hide()
                        query.isBlank() -> b.stateView.showEmpty(
                            "Bạn chưa tham gia Không gian nào — tạo mới hoặc nhập mã mời để bắt đầu"
                        )
                        else -> b.stateView.showEmpty("Không tìm thấy kết quả")
                    }
                }
            }
        }
    }

    private fun bindAccount() {
        val tk = kho.taiKhoanHienTai() ?: return Routes.dangXuat(this)
        b.tvAvatar.text = chuCaiDau(tk.tenHienThi)
        b.tvAccountName.text = tk.tenHienThi
        b.tvAccountPhone.text = tk.sdt
    }

    private fun setupDrawer() {
        fun closeThen(action: () -> Unit) = View.OnClickListener {
            b.drawer.closeDrawer(GravityCompat.START)
            action()
        }
        b.headerProfile.setOnClickListener(closeThen { Routes.moHoSo(this) })
        b.itemSpaces.setOnClickListener(closeThen { })
        b.itemFilter.setOnClickListener(closeThen {
            Toast.makeText(this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show()
        })
        b.itemTrash.setOnClickListener(closeThen {
            Toast.makeText(this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show()
        })
        b.itemJoinCode.setOnClickListener(closeThen { Routes.moNhapMa(this) })
        b.itemLogout.setOnClickListener(closeThen { Routes.dangXuat(this) })
    }

    /** Nút nổi không bị thanh điều hướng che. */
    private fun keepFabAboveNavBar() {
        val base = (16 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(b.fab) { v, insets ->
            val bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            val lp = v.layoutParams as ViewGroup.MarginLayoutParams
            lp.bottomMargin = base + bottom
            v.layoutParams = lp
            insets
        }
    }

    private fun showCreateDialog() {
        val d = DialogCreateSpaceBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(d.root).create()

        d.etName.doAfterTextChanged {
            d.etName.isActivated = false
            d.tvError.visibility = View.GONE
        }
        d.btnCancel.setOnClickListener { dialog.dismiss() }
        d.btnCreate.setOnClickListener {
            val ten = d.etName.text.toString()
            d.btnCreate.isEnabled = false                 // chống bấm đúp trong lúc chờ
            lifecycleScope.launch {
                when (val r = kho.taoKhongGian(ten)) {
                    is Kq.Loi -> {
                        d.btnCreate.isEnabled = true
                        d.etName.isActivated = true
                        d.tvError.hienChuLoi(r.thongBao)
                    }
                    is Kq.Ok -> {
                        dialog.dismiss()
                        load()
                        Routes.moKhongGian(this@SpaceListActivity, r.giaTri.idKhongGian)   // tạo xong vào thẳng cây
                    }
                }
            }
        }

        dialog.show()
        val margin = (24 * resources.displayMetrics.density).toInt()
        dialog.window?.apply {
            setBackgroundDrawable(InsetDrawable(ColorDrawable(Color.TRANSPARENT), margin, 0, margin, 0))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        }
        d.etName.requestFocus()
    }
}

private class SpaceAdapter(
    private val onClick: (KhongGianCuaToi) -> Unit
) : RecyclerView.Adapter<SpaceAdapter.Holder>() {

    private var items: List<KhongGianCuaToi> = emptyList()

    fun submit(list: List<KhongGianCuaToi>) {
        items = list
        notifyDataSetChanged()
    }

    class Holder(val b: ItemSpaceBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemSpaceBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: Holder, position: Int) {
        val item = items[position]
        h.b.tvName.text = item.khongGian.tenKhongGian
        h.b.ivLock.visibility = if (item.khongGian.cheDoRiengTu) View.VISIBLE else View.GONE
        h.b.badge.datNhanVaiTro(item.vaiTro.db)
        h.b.root.setOnClickListener { onClick(item) }
    }
}