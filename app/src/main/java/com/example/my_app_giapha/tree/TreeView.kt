package com.example.my_app_giapha.tree

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.example.my_app_giapha.R
import com.example.my_app_giapha.model.OThanhVien
import kotlin.math.ceil
import android.graphics.Bitmap
import com.example.my_app_giapha.model.Avatar
import com.example.my_app_giapha.model.HieuUngAvatar
import com.example.my_app_giapha.model.KhungAvatar
import com.example.my_app_giapha.ui.common.AnhLoader
import com.example.my_app_giapha.ui.common.AvatarPainter

/**
 * TreeView (bước 7b): CHỈ VẼ. Nhận KetQuaBoCuc từ LayoutEngine, không tính bố cục.
 * Mọi toạ độ của engine là dp. View vẽ trong "đơn vị dp" bằng cách scale canvas một lần
 * (mật độ màn hình x heSo), nên nét 1.5 nghĩa là 1.5dp ở mức 100%.
 * Cuộn, zoom bằng nút, chạm thẻ: bước 7c. Ở 7b mới có heSo để đo kích thước.
 */
class TreeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private companion object {
        const val NET_DUONG = 1.5f
        const val BAN_CAU = 4f          // bán kính nhảy cầu của đường ngang khi cắt đường đứng
        const val CHU_TEN = 10f
        const val CHU_DOI = 11f
        const val CHU_TIEU_DE = 12f
        val XANH_NHAT = Color.parseColor("#DCEBD2")   // avatar + nền nhóm chẵn
        val KEM = Color.parseColor("#FBF1E4")         // nền nhóm lẻ
        const val NHAN_AN_RONG = 48f                  // nhãn "Ẩn": kích thước theo dp màn hình, không đổi theo zoom
        const val NHAN_AN_CAO = 28f
    }

    private val mat = context.resources.displayMetrics.density

    private var ketQua: KetQuaBoCuc? = null
    private var cauHinh = CauHinhCay()
    private var oTheoId: Map<Int, OThanhVien> = emptyMap()
    private var chuTen: Map<Int, StaticLayout> = emptyMap()

    /** Mức phóng: 1f = 100%. Bước 7c nối với nút +/−. */
    var heSo: Float = 1f
        set(v) {
            field = v
            requestLayout()
            invalidate()
        }

    /** Kích thước THẬT của nội dung cây (dùng cho giới hạn cuộn). */
    val rongDp: Float get() = ketQua?.rong ?: 0f
    val caoDp: Float get() = ketQua?.cao ?: 0f

    /** Dải "Đời" phủ hết bề rộng của view (view được khung xem kéo rộng bằng khung nhìn khi cây hẹp hơn). */
    private fun rongVeDp(kq: KetQuaBoCuc): Float = maxOf(kq.rong, width / (mat * heSo))

    // ---- chọn thẻ (chạm một lần) và thẻ của chính người xem ----

    /** Thẻ đang chọn: vẽ viền ngoài. Chạm đúp mới mở chi tiết. */
    var idTheChon: Int? = null
        set(v) {
            if (v == field) return
            field = v
            invalidate()
        }

    /** Ô của chính người xem (đã được gán): viền hồng + nhãn "Bạn ở đây". */
    var idBanThan: Int? = null
        set(v) {
            if (v == field) return
            field = v
            invalidate()
        }

    /** Toạ độ chạm tính theo pixel của view; trả về id Ô nếu chạm trúng thẻ. */
    fun idTheTai(xPx: Float, yPx: Float): Int? {
        val kq = ketQua ?: return null
        val s = mat * heSo
        val x = xPx / s
        val y = yPx / s
        return kq.the.lastOrNull {
            x >= it.x && x <= it.x + cauHinh.theRong && y >= it.y && y <= it.y + cauHinh.theCao
        }?.id
    }

    // ---- chọn đường nối để ẩn (nhấn giữ) ----

    private var nutChon: NutQuanHe? = null
    private var theChon: Set<Int> = emptySet()

    val nutDangChon: NutQuanHe? get() = nutChon

    /** Đoạn chọn được gần điểm chạm (pixel của view). dungSaiDp tính theo dp màn hình. */
    fun timNutTai(xPx: Float, yPx: Float, dungSaiDp: Float): NutQuanHe? {
        val kq = ketQua ?: return null
        val s = mat * heSo
        return kq.timNut(xPx / s, yPx / s, dungSaiDp / heSo)
    }

    /** null = bỏ chọn. Hai thẻ đầu mút được viền xanh. */
    fun chonNut(nut: NutQuanHe?) {
        nutChon = nut
        theChon = when (nut) {
            is NutQuanHe.ChaMeCon -> nut.idPhuHuynh.toSet() + nut.idCon
            is NutQuanHe.HonNhan -> setOf(nut.idChong, nut.idVo)
            null -> emptySet()
        }
        invalidate()
    }

    /** Tâm nhãn "Ẩn" theo dp của bố cục: bên phải đoạn dọc, hoặc phía trên đoạn ngang. */
    private fun tamNhanAn(): Pair<Float, Float>? {
        val n = ketQua?.net?.firstOrNull { it.nut === nutChon && nutChon != null } ?: return null
        val mx = (n.x1 + n.x2) / 2
        val my = (n.y1 + n.y2) / 2
        return if (n.x1 == n.x2) (mx + (NHAN_AN_RONG / 2 + 10f) / heSo) to my
        else mx to (my - (NHAN_AN_CAO / 2 + 10f) / heSo)
    }

    /** Chạm (pixel của view) có trúng nhãn "Ẩn" không. */
    fun chamNhanAn(xPx: Float, yPx: Float, dungSaiDp: Float): Boolean {
        val (cx, cy) = tamNhanAn() ?: return false
        val s = mat * heSo
        return Math.abs(xPx / s - cx) <= (NHAN_AN_RONG / 2 + dungSaiDp) / heSo &&
                Math.abs(yPx / s - cy) <= (NHAN_AN_CAO / 2 + dungSaiDp) / heSo
    }

    // ---- màu và cọ ----
    private val nau = ResourcesCompat.getColor(resources, R.color.brown_primary, null)
    private val nauDam = ResourcesCompat.getColor(resources, R.color.text_primary, null)
    private val chuPhu = ResourcesCompat.getColor(resources, R.color.text_secondary, null)
    private val vien = ResourcesCompat.getColor(resources, R.color.border_default, null)
    private val vang = ResourcesCompat.getColor(resources, R.color.gold, null)
    private val do_ = ResourcesCompat.getColor(resources, R.color.danger, null)
    private val dai1 = ResourcesCompat.getColor(resources, R.color.peach_light, null)

    private val fontTen: Typeface = font(R.font.be_vietnam_pro_medium, Typeface.DEFAULT)
    private val fontDam: Typeface = font(R.font.be_vietnam_pro_semibold, Typeface.DEFAULT_BOLD)

    private val cuNet = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = NET_DUONG; color = nau; strokeCap = Paint.Cap.BUTT
    }
    private val cuDut = Paint(cuNet).apply { pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f) }
    private val cuDo = Paint(cuNet).apply { color = do_ }
    private val cuDoDut = Paint(cuDo).apply { pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f) }
    private val cuDac = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = nau }
    private val cuDau = Paint(cuNet).apply { color = do_; strokeWidth = 1.8f; strokeCap = Paint.Cap.ROUND }
    private val cuNen = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val cuThe = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.WHITE }
    private val cuVienThe = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1f; color = vien }
    private val cuVienVang = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = vang }
    private val cuAvatar = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = XANH_NHAT }
    private val xanhChon = ResourcesCompat.getColor(resources, R.color.green_mid, null)
    private val cuChon = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 4f; color = xanhChon; strokeCap = Paint.Cap.ROUND
    }
    private val cuQuang = Paint(cuChon).apply { strokeWidth = 10f; alpha = 70 }
    private val cuVienChon = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f; color = xanhChon }
    private val cuNhanAn = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = nau }
    private val chuNhanAn = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = 13f; typeface = fontDam; textAlign = Paint.Align.CENTER
    }
    private val cuVuongMien = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = vang }
    private val hong = ResourcesCompat.getColor(resources, R.color.self_pink, null)
    private val cuVienHong = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f; color = hong }
    private val cuNenHong = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = hong }
    private val cuVienThChon = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f; color = nau }
    private val cuQuangTheChon = Paint(cuVienThChon).apply { strokeWidth = 7f; alpha = 60 }
    private val chuBanODay = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = 7f; typeface = fontDam; textAlign = Paint.Align.CENTER
    }

    private val chuCai = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = nau; textSize = 16f; typeface = fontDam; textAlign = Paint.Align.CENTER
    }
    private val chuNhanDoi = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = chuPhu; textSize = CHU_DOI; typeface = fontTen
    }
    private val chuTieuDe = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = nauDam; textSize = CHU_TIEU_DE; typeface = fontDam
    }

    private val khung = RectF()
    private val duong = Path()
    private class AnhThe(val bitmap: Bitmap?, val khung: KhungAvatar, val hieu: HieuUngAvatar)
    private var anhTheoId: Map<Int, AnhThe> = emptyMap()
    private val vungAnh = RectF()
    private val veAvatar = AvatarPainter(nau, XANH_NHAT, chuCai.typeface)
    private fun font(id: Int, du: Typeface): Typeface =
        try { ResourcesCompat.getFont(context, id) ?: du } catch (_: Exception) { du }

    // ---------------------------------------------------------------------------------------

    /** Đặt dữ liệu. `o` là danh sách Ô cần để lấy tên, họ tên, Trưởng tộc; `anh`: ảnh đang dùng của từng Ô. */
    fun datDuLieu(
        kq: KetQuaBoCuc, o: List<OThanhVien>, cauHinh: CauHinhCay = CauHinhCay(),
        anh: Map<Int, Avatar> = emptyMap()
    ) {
        ketQua = kq
        nutChon = null
        theChon = emptySet()
        if (idTheChon != null && kq.the.none { it.id == idTheChon }) idTheChon = null   // thẻ đã biến mất (bị lọc/xóa)
        this.cauHinh = cauHinh
        oTheoId = o.associateBy { it.idOThanhVien }
        // Ảnh nhỏ (256px) vì thẻ chỉ rộng 36 đơn vị; AnhLoader có cache nên lần sau không giải mã lại
        anhTheoId = anh.mapValues { (_, a) ->
            AnhThe(
                AnhLoader.tai(context, a.duongDanAnh, 256),
                KhungAvatar.fromDb(a.loaiKhung), HieuUngAvatar.fromDb(a.hieuUng)
            )
        }
        taoChuTen(kq)
        requestLayout()
        invalidate()
    }


    private fun taoChuTen(kq: KetQuaBoCuc) {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = nauDam; textSize = CHU_TEN; typeface = fontTen
        }
        val rong = (cauHinh.theRong - 4f).toInt()
        val m = HashMap<Int, StaticLayout>()
        for (t in kq.the) {
            val ten = oTheoId[t.id]?.hoTen ?: "?"
            m[t.id] = StaticLayout.Builder.obtain(ten, 0, ten.length, tp, rong)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(2)
                .setEllipsize(TextUtils.TruncateAt.END)
                .setIncludePad(false)
                .build()
        }
        chuTen = m
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val kq = ketQua
        val w = if (kq == null) 0 else ceil(kq.rong * mat * heSo).toInt()
        val h = if (kq == null) 0 else ceil(kq.cao * mat * heSo).toInt()
        setMeasuredDimension(
            resolveSize(w, widthMeasureSpec),
            resolveSize(h, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        val kq = ketQua ?: return
        canvas.save()
        canvas.scale(mat * heSo, mat * heSo)

        veDai(canvas, kq)
        veNen(canvas, kq)
        veNet(canvas, kq)
        veDuongChon(canvas, kq)
        veChamVaDau(canvas, kq)
        for (t in kq.the) veThe(canvas, t)
        veTieuDe(canvas, kq)
        veNhanAn(canvas)

        canvas.restore()
    }

    // ---- từng lớp, theo thứ tự "đường vẽ trước, thẻ vẽ sau" ----

    private fun veDai(c: Canvas, kq: KetQuaBoCuc) {
        for ((i, d) in kq.dai.withIndex()) {
            if (i % 2 == 0) {
                cuNen.color = dai1
                cuNen.alpha = 120
                c.drawRect(0f, d.y, rongVeDp(kq), d.y + d.cao, cuNen)
                cuNen.alpha = 255
            }
            val nhan = "Đời ${d.doi}"
            val vach = d.y + d.cao / 2f - (chuNhanDoi.ascent() + chuNhanDoi.descent()) / 2f
            c.drawText(nhan, 12f, vach, chuNhanDoi)
        }
    }

    private fun veNen(c: Canvas, kq: KetQuaBoCuc) {
        for (n in kq.nen) {
            cuNen.color = if (n.chiSo % 2 == 0) XANH_NHAT else KEM
            cuNen.alpha = 170
            khung.set(n.x, n.y, n.x + n.rong, n.y + n.cao)
            c.drawRoundRect(khung, 10f, 10f, cuNen)
            cuNen.alpha = 255
        }
    }

    private val cuPhu = Paint(cuNet).apply { alpha = 120 }
    private val cuPhuDut = Paint(cuDut).apply { alpha = 120 }
    private val cuPhuDo = Paint(cuDo).apply { alpha = 120 }
    private val cuPhuDoDut = Paint(cuDoDut).apply { alpha = 120 }
    private var netDaTinh: KetQuaBoCuc? = null
    private var cauCache: Map<DoanNoi, List<Float>> = emptyMap()

    /** Chỗ đường ngang cắt ngang đường đứng (không phải điểm nối): vẽ nhảy cầu cho khỏi tưởng là nối nhau. */
    private fun cauCua(kq: KetQuaBoCuc): Map<DoanNoi, List<Float>> {
        if (netDaTinh === kq) return cauCache
        val ngang = kq.net.filter { it.y1 == it.y2 && it.x1 != it.x2 }
        val dung = kq.net.filter { it.x1 == it.x2 && it.y1 != it.y2 }
        val m = HashMap<DoanNoi, List<Float>>()
        for (h in ngang) {
            val trai = minOf(h.x1, h.x2); val phai = maxOf(h.x1, h.x2)
            val xs = dung.filter { v ->
                v.x1 > trai + BAN_CAU && v.x1 < phai - BAN_CAU &&
                        h.y1 > minOf(v.y1, v.y2) && h.y1 < maxOf(v.y1, v.y2)
            }.map { it.x1 }.distinct().sorted()
            if (xs.isNotEmpty()) m[h] = xs
        }
        netDaTinh = kq; cauCache = m
        return m
    }

    private fun veNet(c: Canvas, kq: KetQuaBoCuc) {
        val cau = cauCua(kq)
        // Đường phụ vẽ trước (nhạt), đường chính phủ lên trên.
        for (luotPhu in booleanArrayOf(true, false)) {
            for (n in kq.net) {
                if (n.phu != luotPhu) continue
                val p = when {
                    n.kieu == KieuNet.DUT && n.canHuyet -> if (n.phu) cuPhuDoDut else cuDoDut
                    n.kieu == KieuNet.DUT -> if (n.phu) cuPhuDut else cuDut
                    n.canHuyet -> if (n.phu) cuPhuDo else cuDo
                    else -> if (n.phu) cuPhu else cuNet
                }
                duong.reset()
                duong.moveTo(n.x1, n.y1)
                val xs = cau[n]
                if (xs == null) {
                    duong.lineTo(n.x2, n.y2)
                } else {
                    val huong = if (n.x2 >= n.x1) 1f else -1f
                    val ds = if (huong > 0) xs else xs.reversed()
                    for (x in ds) {
                        duong.lineTo(x - huong * BAN_CAU, n.y1)
                        duong.quadTo(x, n.y1 - 2 * BAN_CAU, x + huong * BAN_CAU, n.y1)
                    }
                    duong.lineTo(n.x2, n.y2)
                }
                c.drawPath(duong, p)
            }
        }
    }

    private fun veDuongChon(c: Canvas, kq: KetQuaBoCuc) {
        val chon = nutChon ?: return
        for (n in kq.net) {
            if (n.nut !== chon) continue
            duong.reset()
            duong.moveTo(n.x1, n.y1)
            duong.lineTo(n.x2, n.y2)
            c.drawPath(duong, cuQuang)
            c.drawPath(duong, cuChon)
        }
    }

    private fun veNhanAn(c: Canvas) {
        val (cx, cy) = tamNhanAn() ?: return
        c.save()
        c.translate(cx, cy)
        c.scale(1f / heSo, 1f / heSo)       // kích thước nhãn cố định trên màn hình
        khung.set(-NHAN_AN_RONG / 2, -NHAN_AN_CAO / 2, NHAN_AN_RONG / 2, NHAN_AN_CAO / 2)
        c.drawRoundRect(khung, NHAN_AN_CAO / 2, NHAN_AN_CAO / 2, cuNhanAn)
        c.drawText("Ẩn", 0f, -(chuNhanAn.ascent() + chuNhanAn.descent()) / 2f, chuNhanAn)
        c.restore()
    }

    private fun veChamVaDau(c: Canvas, kq: KetQuaBoCuc) {
        for (d in kq.chamHonNhan) c.drawCircle(d.x, d.y, 3f, cuDac)
        val r = 4.5f
        for (d in kq.dauHuy) {
            // nền trắng nhỏ để dấu × không dính vào đường
            cuNen.color = Color.WHITE
            c.drawCircle(d.x, d.y, r + 2f, cuNen)
            c.drawLine(d.x - r, d.y - r, d.x + r, d.y + r, cuDau)
            c.drawLine(d.x - r, d.y + r, d.x + r, d.y - r, cuDau)
        }
    }

    private fun veThe(c: Canvas, t: TheTrenCay) {
        val o = oTheoId[t.id]
        val w = cauHinh.theRong
        val h = cauHinh.theCao
        khung.set(t.x, t.y, t.x + w, t.y + h)
        c.drawRoundRect(khung, 10f, 10f, cuThe)
        val truongToc = o?.laTruongToc == true
        val banThan = t.id == idBanThan
        if (banThan) {
            khung.inset(1.25f, 1.25f)
            c.drawRoundRect(khung, 8.75f, 8.75f, cuVienHong)
        } else if (truongToc) {
            khung.inset(1f, 1f)
            c.drawRoundRect(khung, 9f, 9f, cuVienVang)
        } else {
            khung.inset(0.5f, 0.5f)
            c.drawRoundRect(khung, 9.5f, 9.5f, cuVienThe)
        }

        if (t.id == idTheChon) {
            // viền ngoài thẻ đang chọn: quầng mờ + nét nâu, nằm ngoài mép thẻ
            khung.set(t.x, t.y, t.x + w, t.y + h)
            khung.inset(-3.5f, -3.5f)
            c.drawRoundRect(khung, 13f, 13f, cuQuangTheChon)
            c.drawRoundRect(khung, 13f, 13f, cuVienThChon)
        }

        if (t.id in theChon) {
            khung.set(t.x, t.y, t.x + w, t.y + h)
            khung.inset(1f, 1f)
            c.drawRoundRect(khung, 9f, 9f, cuVienChon)
        }

        // avatar tròn đường kính 36, chữ cái đầu của tên gọi (từ cuối)
        val cx = t.x + w / 2f
        val cy = t.y + 8f + 18f
        val anh = anhTheoId[t.id]
        if (anh != null) {
            vungAnh.set(cx - 18f, cy - 18f, cx + 18f, cy + 18f)
            veAvatar.ve(
                c, vungAnh, anh.bitmap, chuCaiDau(o?.hoTen), anh.khung, anh.hieu, 1f,
                lamMo = o?.conSong == false
            )
        } else {
            c.drawCircle(cx, cy, 18f, cuAvatar)
            val chu = chuCaiDau(o?.hoTen)
            c.drawText(chu, cx, cy - (chuCai.ascent() + chuCai.descent()) / 2f, chuCai)
        }


        // tên tối đa 2 dòng, dưới avatar
        val bo = chuTen[t.id]
        if (bo != null) {
            c.save()
            val cao = bo.height
            val dy = t.y + 48f + (28f - cao) / 2f
            c.translate(t.x + 2f, dy)
            bo.draw(c)
            c.restore()
        }

        if (truongToc) veVuongMien(c, cx, t.y)
        if (banThan) veNhanBanODay(c, t.x, t.y)
    }

    /** Nhãn hồng "Bạn ở đây" ở góc trên trái thẻ, lệch ra ngoài một chút để không đè vương miện và đường nối ở giữa. */
    private fun veNhanBanODay(c: Canvas, x: Float, y: Float) {
        val chu = "Bạn ở đây"
        val rong = chuBanODay.measureText(chu) + 6f
        val cao = 12f
        val trai = x - 18f
        val tren = y - 7f
        khung.set(trai, tren, trai + rong, tren + cao)
        c.drawRoundRect(khung, cao / 2, cao / 2, cuNenHong)
        c.drawText(chu, trai + rong / 2, tren + cao / 2 - (chuBanODay.ascent() + chuBanODay.descent()) / 2f, chuBanODay)
    }

    /** Vương miện nhỏ vàng đè lên mép trên thẻ. */
    private fun veVuongMien(c: Canvas, cx: Float, top: Float) {
        val y = top - 3f
        duong.reset()
        duong.moveTo(cx - 7f, y + 8f)
        duong.lineTo(cx - 8f, y)
        duong.lineTo(cx - 3.5f, y + 4f)
        duong.lineTo(cx, y - 2f)
        duong.lineTo(cx + 3.5f, y + 4f)
        duong.lineTo(cx + 8f, y)
        duong.lineTo(cx + 7f, y + 8f)
        duong.close()
        c.drawPath(duong, cuVuongMien)
    }

    private fun veTieuDe(c: Canvas, kq: KetQuaBoCuc) {
        for (t in kq.tieuDe) {
            // y của engine là mép trên dòng chữ
            c.drawText(t.chu, t.x, t.y - chuTieuDe.ascent(), chuTieuDe)
        }
    }

    private fun chuCaiDau(ten: String?): String =
        ten?.trim()?.split(' ')?.lastOrNull { it.isNotEmpty() }?.first()?.uppercase() ?: "?"
}