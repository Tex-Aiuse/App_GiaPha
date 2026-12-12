package com.example.my_app_giapha.tree


object VanBanCachGoi {

    /** Tiêu đề mỗi chiều: "[người nói] gọi [người được gọi] là:". */
    fun tieuDe(nguoiNoi: String, nguoiDuocGoi: String) = "$nguoiNoi gọi $nguoiDuocGoi là:"

    fun noiTen(ten: List<String>) = ten.joinToString(" hoặc ")

    /** nhieuQuanHe = true khi hai người có từ hai quan hệ trở lên: thêm "- " đầu dòng. */
    fun dong(ten: List<String>, nhieuQuanHe: Boolean) = (if (nhieuQuanHe) "- " else "") + noiTen(ten)
}
