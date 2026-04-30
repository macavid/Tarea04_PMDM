package dam.pmdm.spyrothedragon.ui

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dam.pmdm.spyrothedragon.EasterEggVideoActivity
import dam.pmdm.spyrothedragon.R
import dam.pmdm.spyrothedragon.adapters.WorldsAdapter
import dam.pmdm.spyrothedragon.databinding.FragmentWorldsBinding
import dam.pmdm.spyrothedragon.models.World
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream

class WorldsFragment : Fragment() {

    private var _binding: FragmentWorldsBinding? = null
    private val binding get() = _binding!!

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WorldsAdapter
    private val worldsList = mutableListOf<World>()
    private var ultimoMundoPulsado: String? = null
    private var contadorPulsaciones = 0
    private var ultimoClickMs = 0L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentWorldsBinding.inflate(inflater, container, false)

        recyclerView = binding.recyclerViewWorlds
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = WorldsAdapter(worldsList) { world ->
            gestionarPulsacionMundo(world)
        }
        recyclerView.adapter = adapter

        loadWorlds()
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun loadWorlds() {
        try {
            val inputStream: InputStream =
                resources.openRawResource(R.raw.worlds)

            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = true
            val parser = factory.newPullParser()
            parser.setInput(inputStream, null)

            var eventType = parser.eventType
            var currentWorld: World? = null

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "world" -> currentWorld = World()
                            "name" -> currentWorld?.name = parser.nextText()
                            "description" -> currentWorld?.description = parser.nextText()
                            "image" -> currentWorld?.image = parser.nextText()
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        if (parser.name == "world" && currentWorld != null) {
                            worldsList.add(currentWorld)
                        }
                    }
                }
                eventType = parser.next()
            }

            adapter.notifyDataSetChanged()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun gestionarPulsacionMundo(world: World) {
        val ahora = SystemClock.elapsedRealtime()
        val mismaSeleccion = ultimoMundoPulsado == world.image
        val dentroDeVentana = (ahora - ultimoClickMs) <= 1_200L

        contadorPulsaciones = if (mismaSeleccion && dentroDeVentana) {
            contadorPulsaciones + 1
        } else {
            1
        }

        ultimoMundoPulsado = world.image
        ultimoClickMs = ahora

        if (contadorPulsaciones == 3) {
            contadorPulsaciones = 0
            ultimoMundoPulsado = null
            lanzarEasterEggVideo(world)
        }
    }

    private fun lanzarEasterEggVideo(world: World) {
        val videoResId = buscarVideoEasterEgg()
        if (videoResId == 0) {
            Toast.makeText(
                requireContext(),
                getString(R.string.video_no_disponible),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val intent = Intent(requireContext(), EasterEggVideoActivity::class.java).apply {
            putExtra(EasterEggVideoActivity.EXTRA_VIDEO_RES_ID, videoResId)
            putExtra(EasterEggVideoActivity.EXTRA_WORLD_NAME, world.name)
        }
        startActivity(intent)
    }

    private fun buscarVideoEasterEgg(): Int {
        return R.raw.world_fragment
    }
}
