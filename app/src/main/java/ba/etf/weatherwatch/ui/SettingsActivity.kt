package ba.etf.weatherwatch.ui

import android.content.Context
import android.os.Bundle
import android.widget.CompoundButton
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.asLiveData
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.switchmaterial.SwitchMaterial
import ba.etf.weatherwatch.R
import ba.etf.weatherwatch.WeatherWatchApplication
import android.widget.RadioGroup
import android.widget.TextView
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var rgTema: RadioGroup
    private lateinit var rgJezik: RadioGroup
    private lateinit var rgJedinice: RadioGroup
    private lateinit var swNotifikacije: SwitchMaterial
    private lateinit var swOluja: SwitchMaterial
    private lateinit var tvBrojKesiranih: TextView
    private lateinit var btnObrisiKes: MaterialButton

    private var loading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<Toolbar>(R.id.toolbarSettings)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.settings_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rgTema        = findViewById(R.id.rgTema)
        rgJezik       = findViewById(R.id.rgJezik)
        rgJedinice    = findViewById(R.id.rgJedinice)
        swNotifikacije = findViewById(R.id.swNotifikacije)
        swOluja       = findViewById(R.id.swOluja)
        tvBrojKesiranih = findViewById(R.id.tvBrojKesiranih)
        btnObrisiKes  = findViewById(R.id.btnObrisiKes)

        loadFromPrefs()
        setupListeners()
        setupKesSekciju()
    }

    private fun setupKesSekciju() {
        val repository = WeatherWatchApplication.instance.repository
        tvBrojKesiranih.text = getString(R.string.kesirano_format, 0)

        repository.getBrojKesiranih().asLiveData().observe(this) { broj ->
            tvBrojKesiranih.text = getString(R.string.kesirano_format, broj)
        }

        btnObrisiKes.setOnClickListener {
            lifecycleScope.launch {
                repository.obrisiKes()
                Snackbar.make(btnObrisiKes, R.string.kes_obrisan, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadFromPrefs() {
        loading = true
        val prefs = getSharedPreferences("ww_prefs", Context.MODE_PRIVATE)

        when (prefs.getString("tema", "auto")) {
            "light" -> rgTema.check(R.id.rbTemaLight)
            "dark"  -> rgTema.check(R.id.rbTemaDark)
            else    -> rgTema.check(R.id.rbTemaAuto)
        }

        when (prefs.getString("jezik", "bs")) {
            "en" -> rgJezik.check(R.id.rbJezikEn)
            else -> rgJezik.check(R.id.rbJezikBs)
        }

        when (prefs.getString("jedinice", "celsius")) {
            "fahrenheit" -> rgJedinice.check(R.id.rbFahrenheit)
            else         -> rgJedinice.check(R.id.rbCelsius)
        }

        swNotifikacije.isChecked = prefs.getBoolean("notifikacije", true)
        swOluja.isChecked        = prefs.getBoolean("notifikacije_oluja", true)
        loading = false
    }

    private fun setupListeners() {
        val prefs = getSharedPreferences("ww_prefs", Context.MODE_PRIVATE)

        rgTema.setOnCheckedChangeListener { _, checkedId ->
            if (loading) return@setOnCheckedChangeListener
            val v = when (checkedId) {
                R.id.rbTemaLight -> "light"
                R.id.rbTemaDark  -> "dark"
                else             -> "auto"
            }
            prefs.edit().putString("tema", v).apply()
        }

        rgJezik.setOnCheckedChangeListener { _, checkedId ->
            if (loading) return@setOnCheckedChangeListener
            val v = if (checkedId == R.id.rbJezikEn) "en" else "bs"
            prefs.edit().putString("jezik", v).apply()
        }

        rgJedinice.setOnCheckedChangeListener { _, checkedId ->
            if (loading) return@setOnCheckedChangeListener
            val v = if (checkedId == R.id.rbFahrenheit) "fahrenheit" else "celsius"
            prefs.edit().putString("jedinice", v).apply()
        }

        val switchListener = CompoundButton.OnCheckedChangeListener { btn, checked ->
            if (loading) return@OnCheckedChangeListener
            when (btn.id) {
                R.id.swNotifikacije -> prefs.edit().putBoolean("notifikacije", checked).apply()
                R.id.swOluja        -> prefs.edit().putBoolean("notifikacije_oluja", checked).apply()
            }
        }
        swNotifikacije.setOnCheckedChangeListener(switchListener)
        swOluja.setOnCheckedChangeListener(switchListener)
    }
}
