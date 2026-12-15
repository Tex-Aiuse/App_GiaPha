package com.example.my_app_giapha.data.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

/**
 * Ảnh lưu ở kho riêng tư "avatars" của Supabase Storage. Avatar.duongDanAnh của ảnh tải lên có dạng
 * "<id không gian>/<tên>.jpg". Giao diện chỉ nạp được file trên máy (BoNapAnh), nên các hàm đọc của SupabaseKho
 * tải trước ảnh về thư mục cache của app rồi đổi đường dẫn thành đường dẫn file. Tên file có mã ngẫu nhiên và không
 * bao giờ đổi nội dung, nên đã có trong cache thì không tải lại. Tải lỗi hoặc chậm thì bỏ qua: màn hình hiện chữ cái đầu.
 * Đường dẫn bắt đầu bằng "/" (file trên máy) hoặc "avatars/" (ảnh mẫu trong drawable) giữ nguyên.
 */
internal object AnhMayChu {
    const val BUCKET = "avatars"
    private const val SO_LUONG_SONG_SONG = 6
    private const val THOI_GIAN_TOI_DA_MS = 20_000L
    private const val THOI_GIAN_DON_MS = 20_000L
    private const val SO_VONG_DON_TOI_DA = 20
    private val dangMayChu = Regex("^[0-9]+/[^/]+$")

    fun laAnhMayChu(duong: String?): Boolean = duong != null && dangMayChu.matches(duong)

    fun tepCache(duong: String): File = File(Supabase.thuMucAnhMayChu(), duong.replace('/', '_'))

    /** Đường dẫn file nếu ảnh đã có trong cache, ngược lại giữ nguyên đường dẫn. */
    fun duongHienThi(duong: String?): String? {
        if (!laAnhMayChu(duong)) return duong
        val tep = tepCache(duong!!)
        return if (tep.length() > 0) tep.absolutePath else duong
    }

    /** Tải các ảnh chưa có trong cache. Không bao giờ ném lỗi (trừ hủy). */
    suspend fun taiTruoc(client: SupabaseClient, duongs: Collection<String?>) {
        val can = duongs.filterNotNull().filter { laAnhMayChu(it) }.distinct().filter { tepCache(it).length() == 0L }
        if (can.isEmpty()) return
        val gioiHan = Semaphore(SO_LUONG_SONG_SONG)
        withTimeoutOrNull(THOI_GIAN_TOI_DA_MS) {
            withContext(Dispatchers.IO) {
                coroutineScope {
                    can.map { duong -> async { gioiHan.withPermit { taiMot(client, duong) } } }.awaitAll()
                }
            }
        }
    }

    private suspend fun taiMot(client: SupabaseClient, duong: String) {
        try {
            val byte = client.storage.from(BUCKET).downloadAuthenticated(duong)
            ghiCache(duong, byte)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // bỏ qua: lần mở sau sẽ thử lại
        }
    }

    private fun ghiCache(duong: String, byte: ByteArray) {
        val dich = tepCache(duong)
        val tam = File(dich.parentFile, dich.name + ".tmp")
        tam.writeBytes(byte)
        if (!tam.renameTo(dich)) tam.delete()
    }

    /**
     * Dọn file ảnh của một không gian VỪA BỊ XÓA (gọi sau khi RPC xóa đã thành công): xóa các file trong thư mục
     * "<id không gian>/" của bucket và các file cache cùng không gian trên máy. Chính sách Storage "anh_doc_mo_coi" và
     * "anh_xoa_mo_coi" chỉ cho liệt kê và xóa file của thư mục mà không gian không còn tồn tại, nên gọi nhầm lúc không
     * gian còn thì không xóa được gì. Mỗi vòng liệt kê tối đa một trang rồi xóa; dừng khi hết file hoặc không tiến triển.
     * Không bao giờ ném lỗi (trừ hủy): lỗi hoặc quá hạn thì bỏ qua, chỉ tốn dung lượng.
     */
    suspend fun donKhongGian(client: SupabaseClient, idKhongGian: Int) {
        withTimeoutOrNull(THOI_GIAN_DON_MS) {
            withContext(Dispatchers.IO) {
                try {
                    val thuMuc = client.storage.from(BUCKET)
                    var truoc = emptyList<String>()
                    for (vong in 1..SO_VONG_DON_TOI_DA) {
                        val ten = thuMuc.list(idKhongGian.toString()).map { it.name }.filter { it.isNotBlank() }
                        if (ten.isEmpty() || ten == truoc) break
                        thuMuc.delete(ten.map { "$idKhongGian/$it" })
                        truoc = ten
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // bỏ qua: file còn lại chỉ tốn dung lượng
                }
                runCatching {
                    Supabase.thuMucAnhMayChu().listFiles()
                        ?.filter { it.name.startsWith("${idKhongGian}_") }
                        ?.forEach { it.delete() }
                }
            }
        }
    }

    /** Ảnh vừa tải lên: chép file trên máy vào cache để hiện ngay, khỏi tải lại. */
    fun chepVaoCache(duong: String, nguon: File) {
        runCatching { nguon.copyTo(tepCache(duong), overwrite = true) }
    }
}
