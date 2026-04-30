package dam.pmdm.spyrothedragon



import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.AttributeSet
import android.view.View

class GuiaAgujero @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val pincelOscurecer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A6571187")
    }
    private val pincelAgujero = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }
    private val pincelBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF176")
        style = Paint.Style.STROKE
        strokeWidth = 3f * resources.displayMetrics.density
    }

    private var centroAgujeroX = 0f
    private var centroAgujeroY = 0f
    private var radioAgujeroX = 0f
    private var radioAgujeroY = 0f

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    fun configurarAgujero(centroX: Float, centroY: Float, radio: Float) {
        configurarAgujero(centroX, centroY, radio, radio)
    }

    fun configurarAgujero(centroX: Float, centroY: Float, radioX: Float, radioY: Float) {
        centroAgujeroX = centroX
        centroAgujeroY = centroY
        radioAgujeroX = radioX
        radioAgujeroY = radioY
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), pincelOscurecer)

        if (radioAgujeroX > 0f && radioAgujeroY > 0f) {
            val izquierda = centroAgujeroX - radioAgujeroX
            val arriba = centroAgujeroY - radioAgujeroY
            val derecha = centroAgujeroX + radioAgujeroX
            val abajo = centroAgujeroY + radioAgujeroY

            canvas.drawOval(
                izquierda,
                arriba,
                derecha,
                abajo,
                pincelAgujero
            )
            canvas.drawOval(
                izquierda,
                arriba,
                derecha,
                abajo,
                pincelBorde
            )
        }
    }
}
