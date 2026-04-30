package dam.pmdm.spyrothedragon

import android.net.Uri
import android.os.Bundle
import android.widget.MediaController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import dam.pmdm.spyrothedragon.databinding.ActivityEasterEggVideoBinding

class EasterEggVideoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEasterEggVideoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEasterEggVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val recursoVideo = intent.getIntExtra(EXTRA_VIDEO_RES_ID, 0)
        if (recursoVideo == 0) {
            Toast.makeText(this, R.string.video_no_disponible, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val uriVideo = Uri.parse("android.resource://$packageName/$recursoVideo")
        val controladorVideo = MediaController(this).apply {
            setAnchorView(binding.videoEasterEgg)
        }

        binding.videoEasterEgg.apply {
            setMediaController(controladorVideo)
            setVideoURI(uriVideo)
            setOnPreparedListener { reproductor ->
                reproductor.isLooping = false
                start()
            }
            setOnCompletionListener {
                finish()
            }
            setOnErrorListener { _, _, _ ->
                Toast.makeText(context, R.string.video_error, Toast.LENGTH_SHORT).show()
                finish()
                true
            }
        }
    }

    companion object {
        const val EXTRA_VIDEO_RES_ID = "extra_video_res_id"
        const val EXTRA_WORLD_NAME = "extra_world_name"
    }
}
