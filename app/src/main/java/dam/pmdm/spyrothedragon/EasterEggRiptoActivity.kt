package dam.pmdm.spyrothedragon

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import dam.pmdm.spyrothedragon.databinding.ActivityEasterEggRiptoBinding

class EasterEggRiptoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEasterEggRiptoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEasterEggRiptoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        binding.root.setOnClickListener {
            finish()
        }
    }
}
