package com.example.my_app_giapha.data

object DichVu {
    /** Kho đồng bộ cũ. Các màn hình chưa chuyển vẫn dùng; bỏ ở HT3. */
    val repository: Repository by lazy { FakeRepository() }

    /**
     * Kho bất đồng bộ (suspend) mà các màn hình đã chuyển sẽ dùng. Hiện bọc đúng FakeRepository ở trên,
     * nên hai kho luôn thấy cùng một dữ liệu. Đặt doTreMs = 400L để thử trạng thái "đang tải", nhớ trả về 0L khi commit.
     */
    val kho: KhoDuLieu by lazy { KhoFake(repository, doTreMs = 0L) }
}
