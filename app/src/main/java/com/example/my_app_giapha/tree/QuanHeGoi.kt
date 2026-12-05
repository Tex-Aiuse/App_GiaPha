package com.example.my_app_giapha.tree

import com.example.my_app_giapha.model.GioiTinh
import com.example.my_app_giapha.model.LoaiQuanHe
import com.example.my_app_giapha.model.OThanhVien
import com.example.my_app_giapha.model.QHeHonNhan
import com.example.my_app_giapha.model.QuanHeChaMe
import com.example.my_app_giapha.model.TrangThaiHonNhan

class DuLieuGoi(
    val o: List<OThanhVien>,
    val chaMe: List<QuanHeChaMe>,
    val honNhan: List<QHeHonNhan>
)

/** Một quan hệ giữa hai người: cách người thứ nhất gọi người thứ hai và ngược lại. */
data class MoiQuanHeGoi(
    val kieu: String,
    val aGoiB: List<String>,
    val bGoiA: List<String>
)

/**
 * ds rỗng nghĩa là chưa có tên gọi cụ thể: ghiChu giải thích (họ hàng xa, thông gia xa, hoặc chưa nối).
 */
data class KetQuaGoi(
    val a: OThanhVien,
    val b: OThanhVien,
    val ds: List<MoiQuanHeGoi>,
    val ghiChu: String?
)

/**
 * Tra cứu cách gọi giữa hai người trên cây, trong phạm vi [SO_DOI] đời.
 *
 * "Trong 5 đời" hiểu theo cách đếm của Luật Hôn nhân và gia đình: tổ chung là đời thứ nhất, nên hai người
 * họ hàng huyết thống nằm trong 5 đời khi tổ chung gần nhất cách mỗi người không quá 4 đời
 * (cao nhất là kỵ, thấp nhất là chút). Ví dụ anh em họ cùng kỵ là xa nhất.
 *
 * Mỗi đường đi giữa hai người viết bằng ba chữ: U = lên một đời (đến cha mẹ), D = xuống một đời (đến con),
 * S = sang vợ/chồng. Đường huyết thống luôn có dạng U...UD...D (lên đến tổ chung rồi xuống).
 * Đường qua hôn nhân có thêm S ở đầu và/hoặc cuối.
 *
 * Muốn thêm cách gọi: sửa trong [mauMau] (huyết thống), [vcTruoc] (họ hàng của vợ/chồng mình),
 * [vcSau] (vợ/chồng của họ hàng mình). Mỗi quy tắc trả về tên gọi của chiều xuôi; chiều ngược được tính
 * bằng cách đảo đường đi rồi tra lại cùng bảng quy tắc, nên không phải viết hai lần.
 */
object QuanHeGoi {

    /** Số đời tối đa tính cả bản thân. Lên trên tối đa SO_DOI - 1 đời (kỵ), xuống dưới tối đa SO_DOI - 1 đời (chút). */
    const val SO_DOI = 5

    private const val TREN_TOI_DA = SO_DOI - 1
    private const val DUOI_TOI_DA = SO_DOI - 1

    private enum class B { U, D, S }

    private data class Canh(val den: Int, val loai: B, val ql: LoaiQuanHe?, val tt: TrangThaiHonNhan?)

    private class Duong(val nut: List<Int>, val canh: List<Canh>) {
        val mau: String get() = canh.joinToString("") { it.loai.name }
        fun nguoc(): Duong = Duong(
            nut.reversed(),
            canh.indices.reversed().map { i ->
                val c = canh[i]
                Canh(nut[i], when (c.loai) { B.U -> B.D; B.D -> B.U; B.S -> B.S }, c.ql, c.tt)
            }
        )
    }

    private class Xung(val tu: List<String>, val kieu: String)

    /** Dạng đường đi hợp lệ: [S] U* D* [S]. Các dạng ngoài khuôn này (DSU, USD, SUDS) được xử lý riêng. */
    private val MAU = Regex("^(S?)(U*)(D*)(S?)$")

    // Tên kiểu quan hệ dùng chung cho hai chiều (MoiQuanHeGoi lấy tên theo chiều xuôi nên hai chiều phải trùng).
    private const val KIEU_BAC = "Bác, chú, cô, cậu, dì – cháu"
    private const val KIEU_BAC_HO = "Bác, chú, cô, cậu, dì họ – cháu họ"
    private const val KIEU_ONG_BAC = "Ông bác, ông chú, bà cô, ông cậu, bà dì – cháu"
    private const val KIEU_ONG_BAC_HO = "Ông bác, ông chú, bà cô, ông cậu, bà dì họ – cháu họ"
    private const val KIEU_CU_BAC = "Cụ bác, cụ chú, cụ cô, cụ cậu, cụ dì – cháu"
    private const val KIEU_ANH_EM_VC = "Anh chị em vợ/chồng – anh/em rể, chị/em dâu"
    private const val KIEU_CHA_ME_VC = "Cha mẹ vợ/chồng – con rể/dâu"
    private const val KIEU_CHAU_DAU_ONG = "Cháu dâu, cháu rể – ông bà"
    private const val KIEU_CHAT_DAU_CU = "Chắt dâu, chắt rể – cụ"
    private const val KIEU_CHUT_DAU_KY = "Chút dâu, chút rể – kỵ"

    private val CHA = listOf("cha", "bố", "ba")
    private val ME = listOf("mẹ", "má")

    fun tinh(du: DuLieuGoi, idA: Int, idB: Int): KetQuaGoi? {
        val a = du.o.firstOrNull { it.idOThanhVien == idA } ?: return null
        val b = du.o.firstOrNull { it.idOThanhVien == idB } ?: return null
        if (idA == idB) return KetQuaGoi(a, b, emptyList(), "Đây là cùng một người.")
        return Tinh(du).chay(a, b)
    }

    // ------------------------------------------------------------------ bên trong

    private class Tinh(val du: DuLieuGoi) {
        private val oTheoId = du.o.associateBy { it.idOThanhVien }
        private val len = HashMap<Int, MutableList<Canh>>()
        private val cha = HashMap<Int, MutableList<Int>>()

        init {
            for (q in du.chaMe) {
                len.getOrPut(q.idCon) { mutableListOf() }.add(Canh(q.idPhuHuynh, B.U, q.loai, null))
                len.getOrPut(q.idPhuHuynh) { mutableListOf() }.add(Canh(q.idCon, B.D, q.loai, null))
                cha.getOrPut(q.idCon) { mutableListOf() }.add(q.idPhuHuynh)
            }
            for (h in du.honNhan) {
                len.getOrPut(h.idChong) { mutableListOf() }.add(Canh(h.idVo, B.S, null, h.trangThai))
                len.getOrPut(h.idVo) { mutableListOf() }.add(Canh(h.idChong, B.S, null, h.trangThai))
            }
        }

        private fun gioi(id: Int): GioiTinh? = oTheoId[id]?.gioiTinh
        private fun ten(id: Int): String = oTheoId[id]?.hoTen ?: "?"

        /** x lớn tuổi hơn y? null khi thiếu ngày sinh hoặc cùng ngày. */
        private fun lonHon(x: Int, y: Int): Boolean? {
            val sx = oTheoId[x]?.ngaySinh ?: return null
            val sy = oTheoId[y]?.ngaySinh ?: return null
            return when {
                sx < sy -> true
                sx > sy -> false
                else -> null
            }
        }

        private fun theoGioi(id: Int, nam: List<String>, nu: List<String>): List<String> = when (gioi(id)) {
            GioiTinh.NAM -> nam
            GioiTinh.NU -> nu
            else -> listOf(nam.first(), nu.first())
        }

        /** nội / ngoại theo giới tính người cha/mẹ trung gian. */
        private fun noiNgoai(id: Int): List<String> = when (gioi(id)) {
            GioiTinh.NAM -> listOf("nội")
            GioiTinh.NU -> listOf("ngoại")
            else -> listOf("nội", "ngoại")
        }

        /** anh / chị / em của y so với mốc ref (y lớn hơn thì anh hoặc chị, nhỏ hơn thì em). */
        private fun anhChiEm(y: Int, ref: Int): List<String> = anhChiEm(y, lonHon(y, ref))

        /** lon = true: y là anh/chị; false: y là em; null: chưa biết nên ghi cả hai. */
        private fun anhChiEm(y: Int, lon: Boolean?): List<String> {
            val anhChi = when (gioi(y)) {
                GioiTinh.NAM -> listOf("anh")
                GioiTinh.NU -> listOf("chị")
                else -> listOf("anh", "chị")
            }
            return when (lon) {
                true -> anhChi
                false -> listOf("em")
                null -> anhChi + "em"
            }
        }

        // ---------------- liệt kê đường đi ----------------

        /** Tiền tố có thể đi tiếp thành một dạng đường đi còn xử lý được không (cắt nhánh sớm cho nhanh). */
        private fun hopLe(p: String): Boolean {
            if (p == "DSU" || p == "USD" || p == "SUDS") return true
            val m = MAU.matchEntire(p) ?: return false
            if (m.groupValues[2].length > TREN_TOI_DA || m.groupValues[3].length > DUOI_TOI_DA) return false
            // Có S ở cả hai đầu thì chỉ nhận SUDS (đã xét ở trên)
            return !(m.groupValues[1].isNotEmpty() && m.groupValues[4].isNotEmpty())
        }

        fun chay(a: OThanhVien, b: OThanhVien): KetQuaGoi {
            val tim = ArrayList<Duong>()
            val nut = ArrayList<Int>().apply { add(a.idOThanhVien) }
            val canh = ArrayList<Canh>()
            val mau = StringBuilder()
            fun dfs(x: Int) {
                for (c in len[x].orEmpty()) {
                    if (c.den in nut) continue
                    mau.append(c.loai.name)
                    if (hopLe(mau.toString())) {
                        nut.add(c.den); canh.add(c)
                        if (c.den == b.idOThanhVien) tim.add(Duong(nut.toList(), canh.toList()))
                        else dfs(c.den)
                        nut.removeAt(nut.size - 1); canh.removeAt(canh.size - 1)
                    }
                    mau.setLength(mau.length - 1)
                }
            }
            dfs(a.idOThanhVien)

            // Gần trước, xa sau: ít bước trước, ít hôn nhân trước
            val gop = LinkedHashSet<Triple<String, List<String>, List<String>>>()
            val ketQua = ArrayList<MoiQuanHeGoi>()
            val thuTu = compareBy<Duong>({ it.canh.size }, { d -> d.canh.count { it.loai == B.S } }, { it.mau })
            for (d in tim.sortedWith(thuTu)) {
                val moi = moiQuanHe(d) ?: continue
                if (gop.add(Triple(moi.kieu, moi.aGoiB, moi.bGoiA))) ketQua.add(moi)
            }
            return KetQuaGoi(a, b, ketQua, if (ketQua.isEmpty()) giaiThich(a, b) else null)
        }

        private fun moiQuanHe(d: Duong): MoiQuanHeGoi? {
            // Hôn nhân đã ly hôn chỉ cho ra "vợ cũ/chồng cũ", không suy ra họ hàng bên đó
            if (d.mau != "S" && d.canh.any { it.loai == B.S && it.tt == TrangThaiHonNhan.DA_LY_HON }) return null
            val xuoi = xungHo(d) ?: return null
            val nguoc = xungHo(d.nguoc()) ?: return null
            return MoiQuanHeGoi(xuoi.kieu, xuoi.tu, nguoc.tu)
        }

        // ---------------- bảng quy tắc: người đầu gọi người cuối ----------------

        private fun xungHo(d: Duong): Xung? {
            val n = d.nut
            val x = n.first()
            val y = n.last()
            when (d.mau) {
                "S" -> return when (d.canh[0].tt) {
                    TrangThaiHonNhan.DA_LY_HON ->
                        Xung(theoGioi(y, listOf("chồng cũ"), listOf("vợ cũ")), "Vợ chồng (đã ly hôn)")
                    TrangThaiHonNhan.GOA ->
                        Xung(theoGioi(y, listOf("chồng"), listOf("vợ")), "Vợ chồng (góa)")
                    else -> Xung(theoGioi(y, listOf("chồng"), listOf("vợ")), "Vợ chồng")
                }
                "DSU" -> return Xung(
                    when (gioi(y)) {
                        GioiTinh.NAM -> listOf("ông thông gia", "ông sui")
                        GioiTinh.NU -> listOf("bà thông gia", "bà sui")
                        else -> listOf("ông thông gia", "bà thông gia", "ông sui", "bà sui")
                    },
                    "Thông gia (sui gia)"
                )
                "USD" ->
                    // con riêng của cha/mẹ kế; nếu đã là anh chị em ruột/cùng cha mẹ thì không gọi là anh chị em kế
                    return if (len[x].orEmpty().any { it.loai == B.U && it.den == n[2] } || n[1] in cha[y].orEmpty()) null
                    else Xung(anhChiEm(y, x).map { "$it kế" }, "Anh chị em kế")
                "SUDS" -> {
                    // Vợ/chồng của hai anh chị em ruột: hai người chồng là "anh em đồng hao", hai người vợ là "chị em dâu".
                    // Khác giới thì không có tên gọi riêng.
                    val gx = gioi(x)
                    val gy = gioi(y)
                    val dongHao = listOf("anh em đồng hao", "anh em cột chèo")
                    val dau = listOf("chị em dâu")
                    return when {
                        gx == GioiTinh.NAM && gy == GioiTinh.NAM -> Xung(dongHao, "Anh em đồng hao")
                        gx == GioiTinh.NU && gy == GioiTinh.NU -> Xung(dau, "Chị em dâu")
                        gx != null && gy != null && gx != gy -> null
                        gx == null && gy == null -> Xung(dongHao + dau, "Anh em đồng hao, chị em dâu")
                        gx == GioiTinh.NAM || gy == GioiTinh.NAM -> Xung(dongHao, "Anh em đồng hao")
                        else -> Xung(dau, "Chị em dâu")
                    }
                }
            }
            val m = MAU.matchEntire(d.mau) ?: return null
            val truoc = m.groupValues[1].isNotEmpty()
            val k = m.groupValues[2].length
            val mm = m.groupValues[3].length
            val sau = m.groupValues[4].isNotEmpty()
            if (k > TREN_TOI_DA || mm > DUOI_TOI_DA) return null
            return when {
                truoc && sau -> null
                truoc -> vcTruoc(n, d.canh, k, mm)
                sau -> vcSau(n, k, mm)
                else -> mauMau(n, d.canh, k, mm)
            }
        }

        // ================== 1. Huyết thống: U^k D^m ==================

        /**
         * Người n.first() gọi người n.last(), hai người cùng huyết thống: lên k đời đến tổ chung rồi xuống m đời.
         * n là các người trên đường đi (kích thước k + m + 1), canh là các cạnh (k + m).
         */
        private fun mauMau(n: List<Int>, canh: List<Canh>, k: Int, m: Int): Xung? {
            val x = n.first()
            val y = n.last()

            // ---- trực hệ trên: cha mẹ, ông bà, cụ, kỵ ----
            if (m == 0) return when (k) {
                1 -> when (canh[0].ql) {
                    LoaiQuanHe.NUOI -> Xung(theoGioi(y, listOf("cha nuôi"), listOf("mẹ nuôi")), "Cha mẹ nuôi – con nuôi")
                    LoaiQuanHe.KE -> Xung(theoGioi(y, listOf("cha kế", "dượng"), listOf("mẹ kế")), "Cha mẹ kế – con riêng")
                    else -> Xung(theoGioi(y, CHA, ME), "Cha mẹ – con")
                }
                2 -> {
                    val ong = theoGioi(y, listOf("ông"), listOf("bà"))
                    Xung(ong.flatMap { o -> noiNgoai(n[1]).map { "$o $it" } }, "Ông bà – cháu")
                }
                3 -> {
                    val cu = theoGioi(y, listOf("cụ ông"), listOf("cụ bà"))
                    Xung(cu.flatMap { c -> noiNgoai(n[1]).map { "$c $it" } }, "Cụ – chắt")
                }
                4 -> Xung(
                    theoGioi(y, listOf("kỵ ông", "ông sơ"), listOf("kỵ bà", "bà sơ")),
                    "Kỵ – chút"
                )
                else -> null
            }

            // ---- trực hệ dưới: con, cháu, chắt, chút ----
            if (k == 0) return when (m) {
                1 -> when (canh[0].ql) {
                    LoaiQuanHe.NUOI -> Xung(listOf("con nuôi"), "Cha mẹ nuôi – con nuôi")
                    LoaiQuanHe.KE -> Xung(listOf("con riêng"), "Cha mẹ kế – con riêng")
                    else -> Xung(listOf("con"), "Cha mẹ – con")
                }
                2 -> Xung(noiNgoai(n[1]).map { "cháu $it" }, "Ông bà – cháu")
                3 -> Xung(noiNgoai(n[1]).map { "chắt $it" }, "Cụ – chắt")
                4 -> Xung(listOf("chút", "chít"), "Kỵ – chút")
                else -> null
            }

            // ---- bàng hệ: có tổ chung ở n[k], đi xuống thêm m đời ----
            // Vai vế giữa hai nhánh do hai con của tổ chung quyết định (n[k-1] bên mình, n[k+1] bên kia):
            // người của nhánh anh/chị thì ở vai trên, nhánh em thì ở vai dưới, dù ai sinh trước.
            val d = k - m
            return when {
                d == 0 && k == 1 -> {
                    val chung = (cha[x].orEmpty().toSet() intersect cha[y].orEmpty().toSet())
                    val kieu = when {
                        chung.size >= 2 -> "Anh chị em ruột"
                        chung.size == 1 -> when (gioi(chung.first())) {
                            GioiTinh.NAM -> "Anh chị em cùng cha khác mẹ"
                            GioiTinh.NU -> "Anh chị em cùng mẹ khác cha"
                            else -> "Anh chị em cùng cha hoặc mẹ"
                        }
                        else -> "Anh chị em"
                    }
                    Xung(anhChiEm(y, x), kieu)
                }
                d == 0 -> {
                    val lon = lonHon(n[k + 1], n[k - 1]) ?: lonHon(y, x)
                    Xung(anhChiEm(y, lon).map { "$it họ" }, kieuCungDoi(k))
                }
                d > 0 -> {
                    // y thuộc hàng trên: p là người cùng hàng với y trên đường lên của x (n[d])
                    val lon = lonHon(n[k + 1], n[k - 1]) ?: lonHon(y, n[k - m])
                    val q = bacChuCoCauDi(n[d], y, lon)
                    val ho = if (m >= 2) " họ" else ""
                    val tu = when (d) {
                        1 -> q.map { it + ho }
                        2 -> q.map { ongBa(y, it) + ho }
                        3 -> q.map { cuBac(y, it) + ho }
                        else -> return null
                    }
                    Xung(tu, kieuLech(d, m))
                }
                else -> {
                    // y thuộc hàng dưới: gọi chung là cháu; "họ" khi người cùng hàng với mình bên kia không phải anh chị em ruột
                    Xung(listOf(if (k >= 2) "cháu họ" else "cháu"), kieuLech(-d, k))
                }
            }
        }

        private fun kieuCungDoi(k: Int) = when (k) {
            2 -> "Anh chị em họ"
            3 -> "Anh chị em họ (cùng cụ)"
            else -> "Anh chị em họ (cùng kỵ)"
        }

        /** Tên kiểu quan hệ khi lệch dd đời; mm là số đời từ tổ chung xuống người ở hàng trên (1 = anh chị em của tổ tiên). */
        private fun kieuLech(dd: Int, mm: Int) = when (dd) {
            1 -> if (mm == 1) KIEU_BAC else KIEU_BAC_HO
            2 -> if (mm == 1) KIEU_ONG_BAC else KIEU_ONG_BAC_HO
            else -> KIEU_CU_BAC
        }

        /** Danh sách tên vai trên cho kiểu quan hệ có vợ/chồng (dùng ghép tên kiểu). */
        private fun vaiTren(dd: Int, mm: Int) = when (dd) {
            1 -> if (mm == 1) "bác, chú, cô, cậu, dì" else "bác, chú, cô, cậu, dì họ"
            2 -> if (mm == 1) "ông bác, ông chú, bà cô, ông cậu, bà dì" else "ông bác, ông chú, bà cô, ông cậu, bà dì họ"
            else -> "cụ bác, cụ chú, cụ cô, cụ cậu, cụ dì"
        }

        /** "ông" hoặc "bà" đặt trước bác/chú/cô/cậu/dì khi người đó thuộc hàng ông bà (anh chị em của ông bà). */
        private fun ongBa(y: Int, q: String): String = when (gioi(y)) {
            GioiTinh.NAM -> "ông $q"
            GioiTinh.NU -> "bà $q"
            else -> if (q == "cô" || q == "dì") "bà $q" else "ông $q"
        }

        /** "cụ ông" hoặc "cụ bà" đặt trước bác/chú/cô/cậu/dì khi người đó thuộc hàng cụ (anh chị em của cụ). */
        private fun cuBac(y: Int, q: String): String = when (gioi(y)) {
            GioiTinh.NAM -> "cụ ông $q"
            GioiTinh.NU -> "cụ bà $q"
            else -> if (q == "cô" || q == "dì") "cụ bà $q" else "cụ ông $q"
        }

        /**
         * Anh chị em của cha mẹ (hoặc của ông bà, cụ): p là người cùng hàng trên đường lên của người nói, y là anh chị em
         * hoặc anh chị em họ của p. Bên cha: anh, chị là bác; em trai là chú; em gái là cô.
         * Bên mẹ: anh em trai là cậu, chị em gái là dì.
         */
        private fun bacChuCoCauDi(p: Int, y: Int, lonY: Boolean? = lonHon(y, p)): List<String> {
            fun benCha(): List<String> {
                val lon = lonY
                return when (gioi(y)) {
                    GioiTinh.NAM -> when (lon) { true -> listOf("bác"); false -> listOf("chú"); null -> listOf("bác", "chú") }
                    GioiTinh.NU -> when (lon) { true -> listOf("bác"); false -> listOf("cô"); null -> listOf("bác", "cô") }
                    else -> listOf("bác", "chú", "cô")
                }
            }
            fun benMe(): List<String> = when (gioi(y)) {
                GioiTinh.NAM -> listOf("cậu")
                GioiTinh.NU -> listOf("dì")
                else -> listOf("cậu", "dì")
            }
            return when (gioi(p)) {
                GioiTinh.NAM -> benCha()
                GioiTinh.NU -> benMe()
                else -> (benCha() + benMe()).distinct()
            }
        }

        // ================== 2. Họ hàng của vợ/chồng mình: S U^k D^m ==================

        /** vợ / chồng tùy giới tính người nói (nam có vợ, nữ có chồng). */
        private fun hauToVoChong(x: Int) = when (gioi(x)) {
            GioiTinh.NAM -> " vợ"
            GioiTinh.NU -> " chồng"
            else -> " vợ hoặc chồng"
        }

        private fun benVoChong(x: Int) = when (gioi(x)) {
            GioiTinh.NAM -> " bên vợ"
            GioiTinh.NU -> " bên chồng"
            else -> " bên vợ hoặc chồng"
        }

        /**
         * n[0] gọi n.last(), n.last() là họ hàng của vợ/chồng n[1]. Hàng trên: gọi theo vợ/chồng mình,
         * riêng cha mẹ, anh chị em, ông bà, cụ, kỵ thì thêm "vợ/chồng" hoặc "bên vợ/chồng". Hàng dưới: cháu.
         */
        private fun vcTruoc(n: List<Int>, canh: List<Canh>, k: Int, m: Int): Xung? {
            val x = n.first()
            val w = n[1]
            val y = n.last()
            val kieu = kieuVoChong(m, k)     // đảo (k, m) vì chiều ngược là "họ hàng rồi đến vợ/chồng"
            if (m == 0) {
                if (k == 1) return Xung(theoGioi(y, CHA, ME).map { it + hauToVoChong(x) }, KIEU_CHA_ME_VC)
                val nn = noiNgoai(n[2])
                val goc = when (k) {
                    2 -> theoGioi(y, listOf("ông"), listOf("bà")).flatMap { o -> nn.map { "$o $it" } }
                    3 -> theoGioi(y, listOf("cụ ông"), listOf("cụ bà")).flatMap { o -> nn.map { "$o $it" } }
                    4 -> theoGioi(y, listOf("kỵ ông"), listOf("kỵ bà"))
                    else -> return null
                }
                return Xung(goc.map { it + benVoChong(x) }, kieu)
            }
            if (k == 0) {
                // con riêng của vợ/chồng; đã là con của mình thì không gọi là con riêng
                return if (m != 1 || len[x].orEmpty().any { it.loai == B.D && it.den == y }) null
                else Xung(listOf("con riêng"), "Cha mẹ kế – con riêng")
            }
            val d = k - m
            val s = n.drop(1)                 // đường đi bắt đầu từ vợ/chồng
            return when {
                d > 0 -> mauMau(s, canh.drop(1), k, m)?.let { Xung(it.tu, kieu) }
                d == 0 && k == 1 -> Xung(anhChiEm(y, w).map { it + hauToVoChong(x) }, kieu)
                d == 0 -> {
                    val lon = lonHon(s[k + 1], s[k - 1]) ?: lonHon(y, w)
                    Xung(anhChiEm(y, lon).map { "$it họ" + benVoChong(x) }, kieu)
                }
                else -> Xung(listOf(if (k >= 2) "cháu họ" else "cháu"), kieu)
            }
        }

        // ================== 3. Vợ/chồng của họ hàng mình: U^k D^m S ==================

        private fun chauDauRe(y: Int, tien: String, ho: String = ""): List<String> = when (gioi(y)) {
            GioiTinh.NAM -> listOf("$tien rể$ho")
            GioiTinh.NU -> listOf("$tien dâu$ho")
            else -> listOf("$tien rể$ho", "$tien dâu$ho")
        }

        private fun rePhuDau(lon: String, nho: String, wLon: Boolean?): List<String> = when (wLon) {
            true -> listOf(lon)
            false -> listOf(nho)
            null -> listOf(lon, nho)
        }

        /**
         * Vợ/chồng của bác, chú, cô, cậu, dì (và của ông bác..., cụ bác...). q là cách gọi người họ hàng,
         * y là người vợ/chồng đó, d = 1 (hàng cha mẹ), 2 (hàng ông bà), 3 (hàng cụ).
         */
        private fun vcCuaBac(q: String, y: Int, d: Int): String? {
            val g = gioi(y)
            if (d == 1) return when (q) {
                "bác" -> if (g == GioiTinh.NU) "bác gái" else if (g == GioiTinh.NAM) "bác trai" else null
                "chú" -> if (g == GioiTinh.NU) "thím" else null
                "cô" -> if (g == GioiTinh.NAM) "dượng" else null
                "cậu" -> if (g == GioiTinh.NU) "mợ" else null
                "dì" -> if (g == GioiTinh.NAM) "dượng" else null
                else -> null
            }
            val tieuDe = when (g) { GioiTinh.NU -> "bà"; GioiTinh.NAM -> "ông"; else -> return null }
            val goc = when (q) {
                "bác" -> "bác"
                "chú" -> if (g == GioiTinh.NU) "thím" else null
                "cô" -> if (g == GioiTinh.NAM) "dượng" else null
                "cậu" -> if (g == GioiTinh.NU) "mợ" else null
                "dì" -> if (g == GioiTinh.NAM) "dượng" else null
                else -> null
            } ?: return null
            return (if (d == 3) "cụ " else "") + "$tieuDe $goc"
        }

        /** n[0] gọi n.last(), n.last() là vợ/chồng của n[n.size - 2], người này là họ hàng huyết thống (U^k D^m) của n[0]. */
        private fun vcSau(n: List<Int>, k: Int, m: Int): Xung? {
            val x = n.first()
            val y = n.last()
            val r = n[n.size - 2]
            val s = n.dropLast(1)             // đường huyết thống đến r
            val kieu = kieuVoChong(k, m)

            if (m == 0) {
                // vợ/chồng của cha mẹ: cha mẹ kế (nếu chưa phải cha mẹ ruột của mình)
                return if (k != 1 || len[x].orEmpty().any { it.loai == B.U && it.den == y }) null
                else Xung(
                    when (gioi(y)) { GioiTinh.NAM -> listOf("cha kế", "dượng"); GioiTinh.NU -> listOf("mẹ kế"); else -> listOf("cha kế", "mẹ kế") },
                    "Cha mẹ kế – con riêng"
                )
            }
            if (k == 0) return when (m) {
                1 -> Xung(chauDauRe(y, "con"), kieu)
                2 -> Xung(chauDauRe(y, "cháu"), kieu)
                3 -> Xung(chauDauRe(y, "chắt"), kieu)
                4 -> Xung(chauDauRe(y, "chút"), kieu)
                else -> null
            }
            val d = k - m
            return when {
                d < 0 -> Xung(chauDauRe(y, "cháu", if (k >= 2) " họ" else ""), kieu)
                d == 0 -> {
                    val lon = if (k == 1) lonHon(r, x) else lonHon(s[k + 1], s[k - 1]) ?: lonHon(r, x)
                    val ho = if (k >= 2) " họ" else ""
                    val tu = when (gioi(y)) {
                        GioiTinh.NAM -> rePhuDau("anh rể", "em rể", lon)
                        GioiTinh.NU -> rePhuDau("chị dâu", "em dâu", lon)
                        else -> rePhuDau("anh rể", "em rể", lon) + rePhuDau("chị dâu", "em dâu", lon)
                    }
                    Xung(tu.map { it + ho }, kieu)
                }
                else -> {
                    val lon = lonHon(s[k + 1], s[k - 1]) ?: lonHon(r, s[k - m])
                    val q = bacChuCoCauDi(s[d], r, lon)
                    val ho = if (m >= 2) " họ" else ""
                    val tu = q.mapNotNull { vcCuaBac(it, y, d) }.distinct().map { it + ho }
                    if (tu.isEmpty()) null else Xung(tu, kieu)
                }
            }
        }

        /**
         * Tên kiểu quan hệ giữa một người và vợ/chồng của họ hàng huyết thống (U^k D^m S).
         * Chiều ngược lại (S U^m D^k) dùng cùng tên: gọi kieuVoChong với (m, k) đảo lại.
         */
        private fun kieuVoChong(k: Int, m: Int): String {
            if (k == 0) return when (m) {
                1 -> KIEU_CHA_ME_VC
                2 -> KIEU_CHAU_DAU_ONG
                3 -> KIEU_CHAT_DAU_CU
                else -> KIEU_CHUT_DAU_KY
            }
            val d = k - m
            return when {
                d < 0 -> "Cháu dâu, cháu rể – " + vaiTren(-d, k)
                d == 0 -> if (k == 1) KIEU_ANH_EM_VC else "Anh chị em họ – vợ/chồng của họ"
                else -> "Vợ/chồng của " + vaiTren(d, m)
            }
        }

        // ---------------- khi không có tên gọi cụ thể ----------------

        private fun giaiThich(a: OThanhVien, b: OThanhVien): String {
            val tuA = tienBoi(a.idOThanhVien)
            val tuB = tienBoi(b.idOThanhVien)
            val chung = tuA.keys.intersect(tuB.keys)
            if (chung.isNotEmpty()) {
                val gan = chung.minByOrNull { tuA.getValue(it) + tuB.getValue(it) }!!
                val xa = tuA.getValue(gan) > TREN_TOI_DA || tuB.getValue(gan) > TREN_TOI_DA
                return (if (xa) "Họ hàng xa, ngoài phạm vi $SO_DOI đời: " else "Họ hàng xa, chưa có cách gọi cụ thể: ") +
                        "cùng tổ tiên ${ten(gan)} (cách ${a.hoTen} ${tuA.getValue(gan)} đời, cách ${b.hoTen} ${tuB.getValue(gan)} đời)."
            }
            // còn nối với nhau qua đường nào không (kể cả hôn nhân)?
            val thay = HashSet<Int>().apply { add(a.idOThanhVien) }
            val ngan = ArrayDeque<Int>().apply { add(a.idOThanhVien) }
            while (ngan.isNotEmpty()) {
                for (c in len[ngan.removeLast()].orEmpty()) if (thay.add(c.den)) ngan.add(c.den)
            }
            return if (b.idOThanhVien in thay) "Có quan hệ thông gia xa, chưa có cách gọi cụ thể."
            else "Hai người chưa có quan hệ nào được ghi nhận trên cây."
        }

        /** id tổ tiên -> số đời cách x (0 = chính x). */
        private fun tienBoi(x: Int): Map<Int, Int> {
            val kq = HashMap<Int, Int>().apply { put(x, 0) }
            val hang = ArrayDeque<Int>().apply { add(x) }
            while (hang.isNotEmpty()) {
                val v = hang.removeFirst()
                for (p in cha[v].orEmpty()) if (p !in kq) { kq[p] = kq.getValue(v) + 1; hang.add(p) }
            }
            return kq
        }
    }
}