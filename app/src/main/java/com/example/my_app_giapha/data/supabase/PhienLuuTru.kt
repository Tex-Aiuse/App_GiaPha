package com.example.my_app_giapha.data.supabase

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Nơi lưu phiên đăng nhập trên máy (giữ đăng nhập). Phiên được mã hóa AES-GCM bằng khóa nằm trong Android Keystore
 * (khóa không rời khỏi máy), nên chép tệp SharedPreferences sang máy khác cũng không đọc được.
 *
 * "Giữ 7 ngày": ghi lại lần cuối dùng app; quá [HAN_NGAY] ngày không dùng thì [conHan] trả false và phải đăng nhập lại.
 * Mốc này được cập nhật mỗi khi phiên được lưu (đăng nhập, làm mới token) và mỗi khi app rời màn hình ([ghiLanMo]).
 */
class PhienLuuTru(context: Context) : SessionManager {

    private val prefs = context.applicationContext.getSharedPreferences(TEN_TEP, Context.MODE_PRIVATE)
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }

    override suspend fun saveSession(session: UserSession) = withContext(Dispatchers.IO) {
        val daMaHoa = try {
            maHoa(json.encodeToString(UserSession.serializer(), session))
        } catch (e: Exception) {
            null            // Keystore trục trặc: không lưu, lần sau đăng nhập lại (an toàn hơn lưu không mã hóa)
        }
        val sua = prefs.edit()
        if (daMaHoa != null) sua.putString(K_PHIEN, daMaHoa).putLong(K_LAN_MO, System.currentTimeMillis())
        else sua.remove(K_PHIEN).remove(K_LAN_MO)
        sua.commit()
        Unit
    }

    override suspend fun loadSession(): UserSession? = withContext(Dispatchers.IO) {
        val daMaHoa = prefs.getString(K_PHIEN, null) ?: return@withContext null
        try {
            json.decodeFromString(UserSession.serializer(), giaiMa(daMaHoa))
        } catch (e: Exception) {
            prefs.edit().remove(K_PHIEN).remove(K_LAN_MO).commit()   // hỏng hoặc khóa Keystore đã mất: bỏ
            null
        }
    }

    override suspend fun deleteSession() = withContext(Dispatchers.IO) {
        prefs.edit().remove(K_PHIEN).remove(K_LAN_MO).commit()
        Unit
    }

    /** Ghi mốc "vừa dùng app". Chỉ có tác dụng khi đang có phiên lưu. */
    fun ghiLanMo() {
        if (prefs.contains(K_PHIEN)) prefs.edit().putLong(K_LAN_MO, System.currentTimeMillis()).apply()
    }

    /** Còn trong hạn giữ đăng nhập không (tính từ lần dùng gần nhất). Chưa có mốc thì coi là hết hạn. */
    fun conHan(): Boolean {
        val mo = prefs.getLong(K_LAN_MO, 0L)
        return mo > 0L && System.currentTimeMillis() - mo <= HAN_MS
    }

    private fun khoa(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (ks.getKey(BI_DANH_KHOA, null) as? SecretKey)?.let { return it }
        val tao = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        tao.init(
            KeyGenParameterSpec.Builder(
                BI_DANH_KHOA, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return tao.generateKey()
    }

    /** Kết quả: Base64(iv + dữ liệu mã hóa). */
    private fun maHoa(ro: String): String {
        val c = Cipher.getInstance(THUAT_TOAN)
        c.init(Cipher.ENCRYPT_MODE, khoa())
        return Base64.encodeToString(c.iv + c.doFinal(ro.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
    }

    private fun giaiMa(daMaHoa: String): String {
        val tho = Base64.decode(daMaHoa, Base64.NO_WRAP)
        val c = Cipher.getInstance(THUAT_TOAN)
        c.init(Cipher.DECRYPT_MODE, khoa(), GCMParameterSpec(128, tho, 0, IV_BYTE))
        return String(c.doFinal(tho, IV_BYTE, tho.size - IV_BYTE), Charsets.UTF_8)
    }

    companion object {
        const val HAN_NGAY = 7
        private const val HAN_MS = HAN_NGAY * 24L * 60 * 60 * 1000
        private const val TEN_TEP = "phien_dang_nhap"      // trùng tên với phần loại trừ sao lưu trong res/xml
        private const val K_PHIEN = "phien"
        private const val K_LAN_MO = "lan_mo_cuoi"
        private const val KEYSTORE = "AndroidKeyStore"
        private const val BI_DANH_KHOA = "giapha_phien_dang_nhap"
        private const val THUAT_TOAN = "AES/GCM/NoPadding"
        private const val IV_BYTE = 12
    }
}
