package com.example.my_app_giapha.tree

import android.content.Context
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.widget.FrameLayout
import android.widget.OverScroller
import com.example.my_app_giapha.model.OThanhVien
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.example.my_app_giapha.model.Avatar

/**
 * Khung xem cây của GD-06 và GD-24: bọc một TreeView và xử lý cử chỉ.
 *  - Một ngón: kéo tự do mọi hướng (kể cả xéo), thả tay thì trượt tiếp (fling).
 *  - Hai ngón: phóng to/thu nhỏ liên tục trong khoảng 50%..150%, giữ nguyên điểm giữa hai ngón.
 *  - Chạm một thẻ: CHỌN thẻ (viền ngoài), báo qua khiDoiChon. Chạm trống: bỏ chọn.
 *  - Chạm đúp thẻ đang chọn: mở chi tiết, báo qua khiChamDupThe.
 * Không có nút +/− (loại bỏ rồi)
 */
class TreeViewport @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    companion object {
        const val HE_SO_NHO_NHAT = 0.5f
        const val HE_SO_LON_NHAT = 1.5f
        const val DUNG_SAI_CHAM = 12f      // dp màn hình, cho nhấn giữ đường nối và bấm nhãn "Ẩn"
    }

    val cay = TreeView(context)

    /** Nhận id Ô khi người dùng chạm đúp một thẻ (mở chi tiết). */
    var khiChamDupThe: ((Int) -> Unit)? = null

    /** Gọi khi thẻ đang chọn đổi: id Ô, hoặc null khi bỏ chọn. */
    var khiDoiChon: ((Int?) -> Unit)? = null

    /** Tắt ở chế độ chỉ xem (AdminApp). */
    var choPhepChon: Boolean = false
        set(v) {
            field = v
            if (!v && cay.idTheChon != null) { cay.idTheChon = null; khiDoiChon?.invoke(null) }
        }

    fun datChon(id: Int?) {
        if (cay.idTheChon == id) return
        cay.idTheChon = id
        khiDoiChon?.invoke(id)
    }

    /** Chỉ Admin/Quản lý: nhấn giữ một đường nối để chọn, bấm nhãn "Ẩn" thì gọi khiBamAn. */
    var choPhepAn: Boolean = false
        set(v) {
            field = v
            if (!v) cay.chonNut(null)
        }
    var khiBamAn: ((NutQuanHe) -> Unit)? = null

    private val mat = context.resources.displayMetrics.density
    private val cuon = OverScroller(context)
    private var duX = 0f
    private var duY = 0f

    private val phongTo = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(d: ScaleGestureDetector): Boolean {
            datHeSo(cay.heSo * d.scaleFactor, d.focusX, d.focusY)
            return true
        }
    })

    private val cuChi = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true

        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dx: Float, dy: Float): Boolean {
            if (phongTo.isInProgress) return false
            duX += dx; duY += dy
            val ix = duX.toInt(); val iy = duY.toInt()
            duX -= ix; duY -= iy
            cuonToi(scrollX + ix, scrollY + iy)
            return true
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
            if (phongTo.isInProgress) return false
            cuon.fling(scrollX, scrollY, -vx.toInt(), -vy.toInt(), 0, toiDaX(), 0, toiDaY())
            postInvalidateOnAnimation()
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            if (!choPhepAn || phongTo.isInProgress) return
            val nut = cay.timNutTai(e.x + scrollX, e.y + scrollY, DUNG_SAI_CHAM) ?: return
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            cay.chonNut(nut)
        }

        override fun onSingleTapUp(e: MotionEvent): Boolean {
            val px = e.x + scrollX
            val py = e.y + scrollY
            val chon = cay.nutDangChon
            if (chon != null) {
                // đang chọn một đường: bấm nhãn "Ẩn" thì ẩn, bấm chỗ khác thì bỏ chọn (không mở thẻ)
                if (cay.chamNhanAn(px, py, DUNG_SAI_CHAM)) khiBamAn?.invoke(chon)
                cay.chonNut(null)
                return true
            }
            if (choPhepChon) datChon(cay.idTheTai(px, py))     // chạm trống: bỏ chọn
            return true
        }

        /** Chạm đúp: chỉ mở khi cú chạm thứ hai rơi đúng thẻ vừa chọn ở cú chạm đầu. */
        override fun onDoubleTapEvent(e: MotionEvent): Boolean {
            if (e.actionMasked != MotionEvent.ACTION_UP || !choPhepChon) return false
            val id = cay.idTheTai(e.x + scrollX, e.y + scrollY) ?: return false
            if (id != cay.idTheChon) return false
            khiChamDupThe?.invoke(id)
            return true
        }
    })

    init {
        addView(cay, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
    }

    // ---- dữ liệu ----

    /** Đặt cây mới. Vị trí cuộn và mức zoom hiện tại được giữ (chỉ kẹp lại trong phạm vi mới). */
    fun datDuLieu(
        kq: KetQuaBoCuc, o: List<OThanhVien>, cauHinh: CauHinhCay = CauHinhCay(),
        anh: Map<Int, Avatar> = emptyMap()
    ) {
        cay.datDuLieu(kq, o, cauHinh, anh)
        cuonToi(scrollX, scrollY)
    }

    // ---- zoom ----

    /** Đặt mức zoom, giữ điểm (fx, fy) của khung nhìn đứng yên trên màn hình. */
    private fun datHeSo(moi: Float, fx: Float, fy: Float) {
        val cu = cay.heSo
        val v = moi.coerceIn(HE_SO_NHO_NHAT, HE_SO_LON_NHAT)
        if (v == cu) return
        val tamX = (scrollX + fx) / (mat * cu)      // điểm giữ yên, tính theo dp
        val tamY = (scrollY + fy) / (mat * cu)
        cuon.abortAnimation()
        cay.heSo = v
        cuonToi((tamX * mat * v - fx).roundToInt(), (tamY * mat * v - fy).roundToInt())
    }

    // ---- cuộn ----

    private fun noiDungRong() = ceil(cay.rongDp * mat * cay.heSo).toInt()
    private fun noiDungCao() = ceil(cay.caoDp * mat * cay.heSo).toInt()
    private fun toiDaX() = max(0, noiDungRong() - width)
    private fun toiDaY() = max(0, noiDungCao() - height)

    private fun cuonToi(x: Int, y: Int) {
        scrollTo(min(max(x, 0), toiDaX()), min(max(y, 0), toiDaY()))
    }

    override fun computeScroll() {
        if (cuon.computeScrollOffset()) {
            cuonToi(cuon.currX, cuon.currY)
            postInvalidateOnAnimation()
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) {
            if (!cuon.isFinished) cuon.abortAnimation()
            duX = 0f; duY = 0f
            parent?.requestDisallowInterceptTouchEvent(true)
        }
        phongTo.onTouchEvent(e)
        cuChi.onTouchEvent(e)
        return true
    }

    // ---- đo và đặt vị trí: con luôn có kích thước thật của cây ----

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            View.getDefaultSize(suggestedMinimumWidth, widthMeasureSpec),
            View.getDefaultSize(suggestedMinimumHeight, heightMeasureSpec)
        )
        // rộng ít nhất bằng khung nhìn để dải "Đời" luôn phủ kín (thu nhỏ, xoay ngang)
        val rongCay = max(ceil(cay.rongDp * mat * cay.heSo).toInt(), measuredWidth)
        cay.measure(
            MeasureSpec.makeMeasureSpec(rongCay, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        cay.layout(0, 0, cay.measuredWidth, cay.measuredHeight)
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        cuonToi(scrollX, scrollY)
    }
}