package dam.pmdm.spyrothedragon

import android.media.MediaPlayer
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import dam.pmdm.spyrothedragon.databinding.ActivityMainBinding
import dam.pmdm.spyrothedragon.databinding.FinalGuiaBinding
import dam.pmdm.spyrothedragon.databinding.GuiaColeccionablesBinding
import dam.pmdm.spyrothedragon.databinding.GuiaInfoBinding
import dam.pmdm.spyrothedragon.databinding.GuiaMundosBinding
import dam.pmdm.spyrothedragon.databinding.GuiaPersonajesBinding
import dam.pmdm.spyrothedragon.databinding.GuideWelcomeBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var welcomeBinding: GuideWelcomeBinding
    private lateinit var personajesBinding: GuiaPersonajesBinding
    private lateinit var mundosBinding: GuiaMundosBinding
    private lateinit var coleccionablesBinding: GuiaColeccionablesBinding
    private lateinit var infoBinding: GuiaInfoBinding
    private lateinit var finalGuiaBinding: FinalGuiaBinding
    private var controladorNavegacion: NavController? = null
    private var superposicionInfoActionBar: GuiaAgujero? = null

    private enum class PasosGuia {
        BIENVENIDA, PERSONAJES, MUNDOS, COLECCIONABLES, INFO, FINAL
    }

    private var pasoActual = PasosGuia.BIENVENIDA
    private var reproductorSonido: MediaPlayer? = null

    private val guiaPrefe by lazy {
        getSharedPreferences("guia_spyro", MODE_PRIVATE)
    }
    private val claveGuiaVista = "guia_vista"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        welcomeBinding = binding.guideWelcome
        personajesBinding = binding.guiaPersonajes
        mundosBinding = binding.guiaMundos
        coleccionablesBinding = binding.guiaColeccionables
        infoBinding = binding.guiaInfo
        finalGuiaBinding = binding.guideFinal

        val guiaYaVista = guiaPrefe.getBoolean(claveGuiaVista, false)

        val fragmentoNavegacion: Fragment? =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment)

        fragmentoNavegacion?.let {
            controladorNavegacion = NavHostFragment.findNavController(it)
            NavigationUI.setupWithNavController(binding.navView, controladorNavegacion!!)
            NavigationUI.setupActionBarWithNavController(this, controladorNavegacion!!)
        }

        binding.navView.setOnItemSelectedListener { elementoMenu ->
            seleccionarMenuInferior(elementoMenu)
        }

        if (!guiaYaVista) {
            arranqueGuia()
        }

        controladorNavegacion?.addOnDestinationChangedListener { _, destino, _ ->
            when (destino.id) {
                R.id.navigation_characters,
                R.id.navigation_worlds,
                R.id.navigation_collectibles -> {
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                }
                else -> {
                    supportActionBar?.setDisplayHomeAsUpEnabled(true)
                }
            }
        }
    }

    private fun seleccionarMenuInferior(elementoMenu: MenuItem): Boolean {
        when (elementoMenu.itemId) {
            R.id.nav_characters -> controladorNavegacion?.navigate(R.id.navigation_characters)
            R.id.nav_worlds -> controladorNavegacion?.navigate(R.id.navigation_worlds)
            else -> controladorNavegacion?.navigate(R.id.navigation_collectibles)
        }
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.about_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == R.id.action_info) {
            mostrarDialogoInfo()
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    private fun mostrarDialogoInfo() {
        AlertDialog.Builder(this)
            .setTitle(R.string.title_about)
            .setMessage(R.string.text_about)
            .setPositiveButton(R.string.accept, null)
            .show()
    }

    private fun arranqueGuia() {
        binding.guiaBloqueo.visibility = View.VISIBLE
        mostrarPasoGuia(PasosGuia.BIENVENIDA)

        welcomeBinding.buttonGuideStart.setOnClickListener {
            mostrarPasoGuia(PasosGuia.PERSONAJES)
        }
        welcomeBinding.buttonGuideSkipWelcome.setOnClickListener { finalizarGuia() }

        personajesBinding.botonGuiaOmitir.setOnClickListener { finalizarGuia() }
        personajesBinding.botonGuiaSiguiente.setOnClickListener { mostrarPasoGuia(PasosGuia.MUNDOS) }

        mundosBinding.botonGuiaOmitir.setOnClickListener { finalizarGuia() }
        mundosBinding.botonGuiaSiguiente.setOnClickListener { mostrarPasoGuia(PasosGuia.COLECCIONABLES) }

        coleccionablesBinding.botonGuiaOmitir.setOnClickListener { finalizarGuia() }
        coleccionablesBinding.botonGuiaSiguiente.setOnClickListener { mostrarPasoGuia(PasosGuia.INFO) }

        infoBinding.botonGuiaOmitir.setOnClickListener { finalizarGuia() }
        infoBinding.botonGuiaSiguiente.setOnClickListener { mostrarPasoGuia(PasosGuia.FINAL) }

        finalGuiaBinding.botonFinalizarGuia.setOnClickListener { finalizarGuia() }
    }

    private fun finalizarGuia() {
        guiaPrefe.edit().putBoolean(claveGuiaVista, true).apply()
        ocultarAgujeroGuia()
        binding.guideInfoHighlight.clearAnimation()
        binding.guideInfoHighlight.visibility = View.GONE
        binding.guiaBloqueo.visibility = View.GONE
        reproducirSonidoFinal()
    }

    private fun mostrarPasoGuia(paso: PasosGuia) {
        val pasoAnterior = pasoActual
        pasoActual = paso
        ocultarPasosGuia()

        when (paso) {
            PasosGuia.BIENVENIDA -> {
                binding.guideWelcome.root.visibility = View.VISIBLE
                ocultarAgujeroGuia()
                ocultarResaltadoInfo()
            }

            PasosGuia.PERSONAJES -> {
                binding.guiaPersonajes.root.visibility = View.VISIBLE
                animarPaso(binding.guiaPersonajes.root)
                mostrarAgujeroMenu(0)
                animarResaltado(personajesBinding.spotlightPersonajes)
                ocultarResaltadoInfo()
            }

            PasosGuia.MUNDOS -> {
                binding.guiaMundos.root.visibility = View.VISIBLE
                animarPaso(binding.guiaMundos.root)
                mostrarAgujeroMenu(1)
                animarResaltado(mundosBinding.spotlightMundos)
                ocultarResaltadoInfo()
            }

            PasosGuia.COLECCIONABLES -> {
                binding.guiaColeccionables.root.visibility = View.VISIBLE
                animarPaso(binding.guiaColeccionables.root)
                mostrarAgujeroMenu(2)
                animarResaltado(coleccionablesBinding.spotlightColeccionables)
                ocultarResaltadoInfo()
            }

            PasosGuia.INFO -> {
                binding.guiaInfo.root.visibility = View.VISIBLE
                animarPaso(binding.guiaInfo.root)
                mostrarAgujeroInfo()
            }

            PasosGuia.FINAL -> {
                binding.guideFinal.root.visibility = View.VISIBLE
                ocultarAgujeroGuia()
                ocultarResaltadoInfo()
            }
        }

        if (paso != PasosGuia.BIENVENIDA && paso != pasoAnterior) {
            reproducirSonidoGuia()
        }
    }

    private fun ocultarPasosGuia() {
        binding.guideWelcome.root.visibility = View.GONE
        binding.guiaPersonajes.root.visibility = View.GONE
        binding.guiaMundos.root.visibility = View.GONE
        binding.guiaColeccionables.root.visibility = View.GONE
        binding.guiaInfo.root.visibility = View.GONE
        binding.guideFinal.root.visibility = View.GONE
    }

    private fun mostrarAgujeroMenu(indice: Int) {
        ocultarAgujeroInfoActionBar()
        binding.guiaBloqueo.post {
            val anchoHueco = binding.navView.width / 3f
            val centroX = binding.navView.x + anchoHueco * indice + anchoHueco / 2f
            val centroY = binding.navView.y + binding.navView.height / 2f

            binding.guideHoleOverlay.configurarAgujero(
                centroX,
                centroY,
                dpAPx(104).toFloat(),
                dpAPx(74).toFloat()
            )
            binding.guideHoleOverlay.visibility = View.VISIBLE
        }
    }

    private fun mostrarAgujeroInfo() {
        binding.guideHoleOverlay.visibility = View.GONE

        val vistaDecoracion = window.decorView as ViewGroup
        val alturaActionBar = supportActionBar?.height ?: dpAPx(56)
        val alturaSuperposicion = alturaBarraEstado() + alturaActionBar
        val superposicion = superposicionInfoActionBar ?: GuiaAgujero(this).also { vista ->
            vista.isClickable = false
            superposicionInfoActionBar = vista
            vistaDecoracion.addView(
                vista,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    alturaSuperposicion
                )
            )
        }

        superposicion.layoutParams = superposicion.layoutParams.apply {
            height = alturaSuperposicion
        }
        superposicion.post {
            superposicion.configurarAgujero(
                vistaDecoracion.width - dpAPx(24).toFloat(),
                alturaBarraEstado() + alturaActionBar / 2f,
                dpAPx(40).toFloat(),
                dpAPx(34).toFloat()
            )
            superposicion.visibility = View.VISIBLE
            superposicion.bringToFront()
        }
    }

    private fun ocultarAgujeroInfoActionBar() {
        superposicionInfoActionBar?.visibility = View.GONE
    }

    private fun ocultarAgujeroGuia() {
        binding.guideHoleOverlay.visibility = View.GONE
        ocultarAgujeroInfoActionBar()
    }

    private fun mostrarResaltadoInfo() {
        binding.guideInfoHighlight.post {
            val resaltado = binding.guideInfoHighlight
            val margenFinal = dpAPx(14)
            val tamanoAccion = dpAPx(28)
            val margenSuperior = alturaBarraEstado() + dpAPx(14)

            resaltado.x = (binding.guiaBloqueo.width - resaltado.width - margenFinal).toFloat()
            resaltado.y = (margenSuperior + (tamanoAccion - resaltado.height) / 2).toFloat()
            resaltado.visibility = View.VISIBLE
            resaltado.bringToFront()
            resaltado.clearAnimation()
            resaltado.startAnimation(cargarAnimacionResaltado())
        }
    }

    private fun ocultarResaltadoInfo() {
        binding.guideInfoHighlight.clearAnimation()
        binding.guideInfoHighlight.visibility = View.GONE
        ocultarAgujeroInfoActionBar()
    }

    private fun animarResaltado(vista: View) {
        vista.clearAnimation()
        vista.startAnimation(cargarAnimacionResaltado())
    }

    private fun dpAPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun alturaBarraEstado(): Int {
        val recurso = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (recurso > 0) resources.getDimensionPixelSize(recurso) else 0
    }

    private fun cargarAnimacionResaltado(): Animation {
        return AnimationUtils.loadAnimation(this, R.anim.pulso_marcador_guia)
    }

    private fun animarPaso(vista: View) {
        val animacion = AnimationUtils.loadAnimation(this, R.anim.animacion_burbuja)
        vista.clearAnimation()
        vista.startAnimation(animacion)
    }

    private fun reproducirSonidoGuia() {
        reproductorSonido?.release()
        reproductorSonido = MediaPlayer.create(this, R.raw.sonido_guia).apply {
            setOnCompletionListener {
                it.release()
                if (reproductorSonido == it) {
                    reproductorSonido = null
                }
            }
            start()
        }
    }

    private fun reproducirSonidoFinal() {
        reproducirSonidoGuia()
    }

    override fun onDestroy() {
        (superposicionInfoActionBar?.parent as? ViewGroup)?.removeView(superposicionInfoActionBar)
        superposicionInfoActionBar = null
        super.onDestroy()
        reproductorSonido?.release()
        reproductorSonido = null
    }
}
