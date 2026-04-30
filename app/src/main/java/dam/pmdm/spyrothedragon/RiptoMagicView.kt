package dam.pmdm.spyrothedragon



import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class RiptoMagicView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val fondo = Paint(Paint.ANTI_ALIAS_FLAG)
    private val titulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
    }
    private val subtitulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(235, 255, 236, 250)
        textAlign = Paint.Align.CENTER
    }
    private val acabados = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(220, 255, 246, 201)
        textAlign = Paint.Align.CENTER
    }
    private val brillo = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ondas = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val destellos = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeCap = Paint.Cap.ROUND
    }
    private val diamantes = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val rayos = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 255, 244, 130)
        strokeCap = Paint.Cap.ROUND
    }
    private val bordeDiamante = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = Color.argb(220, 255, 251, 221)
    }
    private val pincelImagen = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val rectanguloImagen = RectF()
    private val rutaDiamante = Path()
    private val imagenRipto = BitmapFactory.decodeResource(resources, R.drawable.ripto)

    private var progreso = 0f
    private var animacionActiva = false

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        animacionActiva = true
        postInvalidateOnAnimation()
    }

    override fun onDetachedFromWindow() {
        animacionActiva = false
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        actualizarProgreso()
        dibujarFondo(canvas)
        dibujarTextos(canvas)
        dibujarRipto(canvas)
        dibujarMagia(canvas)
        if (animacionActiva) {
            postInvalidateOnAnimation()
        }
    }

    private fun actualizarProgreso() {
        val duracion = 1800L
        val ciclo = (SystemClock.uptimeMillis() % duracion).toFloat() / duracion
        progreso = if (ciclo <= 0.5f) {
            ciclo * 2f
        } else {
            (1f - ciclo) * 2f
        }
    }

    private fun dibujarFondo(canvas: Canvas) {
        fondo.shader = LinearGradient(
            0f,
            0f,
            0f,
            height.toFloat(),
            intArrayOf(
                Color.parseColor("#1C0826"),
                Color.parseColor("#4D1774"),
                Color.parseColor("#19041D")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fondo)
    }

    private fun dibujarTextos(canvas: Canvas) {
        titulo.textSize = width * 0.09f
        subtitulo.textSize = width * 0.045f
        acabados.textSize = width * 0.038f

        canvas.drawText(
            context.getString(R.string.easter_egg_ripto_titulo),
            width / 2f,
            height * 0.11f,
            titulo
        )
        canvas.drawText(
            context.getString(R.string.easter_egg_ripto_subtitulo),
            width / 2f,
            height * 0.18f,
            subtitulo
        )
        canvas.drawText(
            context.getString(R.string.easter_egg_ripto_cerrar),
            width / 2f,
            height * 0.94f,
            acabados
        )
    }

    private fun dibujarRipto(canvas: Canvas) {
        val anchoImagen = width * 0.72f
        val escala = anchoImagen / imagenRipto.width
        val altoImagen = imagenRipto.height * escala
        val izquierda = (width - anchoImagen) / 2f
        val arriba = height * 0.23f
        rectanguloImagen.set(izquierda, arriba, izquierda + anchoImagen, arriba + altoImagen)

        val sombra = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 0, 0, 0)
            maskFilter = BlurMaskFilter(width * 0.03f, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawOval(
            izquierda + anchoImagen * 0.1f,
            rectanguloImagen.bottom - altoImagen * 0.06f,
            izquierda + anchoImagen * 0.9f,
            rectanguloImagen.bottom + altoImagen * 0.08f,
            sombra
        )

        canvas.drawBitmap(imagenRipto, null, rectanguloImagen, pincelImagen)
    }

    private fun dibujarMagia(canvas: Canvas) {
        val centroGemaX = rectanguloImagen.left + rectanguloImagen.width() * 0.2f
        val centroGemaY = rectanguloImagen.top + rectanguloImagen.height() * 0.4f
        val radioBase = min(width, height) * 0.055f
        val radioPulso = radioBase * (1f + progreso * 2.2f)
        val colorBrillo = mezclarColores(
            ContextCompat.getColor(context, R.color.yellow),
            Color.parseColor("#7DF9FF"),
            progreso
        )

        brillo.shader = RadialGradient(
            centroGemaX,
            centroGemaY,
            radioPulso * 3.2f,
            intArrayOf(
                Color.argb(245, Color.red(colorBrillo), Color.green(colorBrillo), Color.blue(colorBrillo)),
                Color.argb(150, 255, 111, 207),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.05f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(centroGemaX, centroGemaY, radioPulso * 3.2f, brillo)
        dibujarRayos(canvas, centroGemaX, centroGemaY, radioPulso)

        for (indice in 0..2) {
            val progresoOnda = (progreso + indice * 0.25f) % 1f
            ondas.color = Color.argb((90 * (1f - progresoOnda)).toInt(), 255, 237, 120)
            ondas.strokeWidth = width * 0.009f * (1f - progresoOnda * 0.35f)
            canvas.drawCircle(
                centroGemaX,
                centroGemaY,
                radioPulso * (1.4f + progresoOnda * 2.2f),
                ondas
            )
        }

        diamantes.color = Color.argb(250, 255, 249, 173)
        rutaDiamante.reset()
        rutaDiamante.moveTo(centroGemaX, centroGemaY - radioBase * 0.95f)
        rutaDiamante.lineTo(centroGemaX + radioBase * 0.8f, centroGemaY)
        rutaDiamante.lineTo(centroGemaX, centroGemaY + radioBase * 0.95f)
        rutaDiamante.lineTo(centroGemaX - radioBase * 0.8f, centroGemaY)
        rutaDiamante.close()
        canvas.drawPath(rutaDiamante, diamantes)
        canvas.drawPath(rutaDiamante, bordeDiamante)

        dibujarDestellos(canvas, centroGemaX, centroGemaY, radioPulso)
    }

    private fun dibujarRayos(canvas: Canvas, centroX: Float, centroY: Float, radioPulso: Float) {
        rayos.strokeWidth = width * 0.012f
        repeat(8) { indice ->
            val angulo = Math.toRadians((indice * 45f + progreso * 180f).toDouble())
            val inicio = radioPulso * 0.8f
            val fin = radioPulso * 2.4f
            val inicioX = centroX + cos(angulo).toFloat() * inicio
            val inicioY = centroY + sin(angulo).toFloat() * inicio
            val finX = centroX + cos(angulo).toFloat() * fin
            val finY = centroY + sin(angulo).toFloat() * fin
            canvas.drawLine(inicioX, inicioY, finX, finY, rayos)
        }
    }

    private fun dibujarDestellos(canvas: Canvas, centroX: Float, centroY: Float, radioPulso: Float) {
        destellos.strokeWidth = width * 0.008f
        val radioOrbita = radioPulso * (2.4f + progreso)
        repeat(6) { indice ->
            val angulo = Math.toRadians((indice * 60f + progreso * 180f).toDouble())
            val destelloX = centroX + cos(angulo).toFloat() * radioOrbita
            val destelloY = centroY + sin(angulo).toFloat() * radioOrbita
            val tamanoCruz = radioPulso * (0.18f + (indice % 3) * 0.08f)

            canvas.drawLine(destelloX - tamanoCruz, destelloY, destelloX + tamanoCruz, destelloY, destellos)
            canvas.drawLine(destelloX, destelloY - tamanoCruz, destelloX, destelloY + tamanoCruz, destellos)
        }
    }

    private fun mezclarColores(colorInicial: Int, colorFinal: Int, cantidad: Float): Int {
        val inverso = 1f - cantidad
        val alfa = Color.alpha(colorInicial) * inverso + Color.alpha(colorFinal) * cantidad
        val rojo = Color.red(colorInicial) * inverso + Color.red(colorFinal) * cantidad
        val verde = Color.green(colorInicial) * inverso + Color.green(colorFinal) * cantidad
        val azul = Color.blue(colorInicial) * inverso + Color.blue(colorFinal) * cantidad
        return Color.argb(alfa.toInt(), rojo.toInt(), verde.toInt(), azul.toInt())
    }
}
