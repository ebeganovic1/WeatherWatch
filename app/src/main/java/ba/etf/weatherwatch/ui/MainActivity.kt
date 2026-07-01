package ba.etf.weatherwatch.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.asLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import ba.etf.weatherwatch.R
import ba.etf.weatherwatch.WeatherWatchApplication
import ba.etf.weatherwatch.model.Drzava
import ba.etf.weatherwatch.model.Grad
import ba.etf.weatherwatch.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {

    private val vm: MainViewModel by viewModels()
    private lateinit var adapter: LokacijaAdapter

    private lateinit var spinnerDrzava: Spinner
    private lateinit var spinnerGrad: Spinner
    private lateinit var spinnerTip: Spinner
    private lateinit var spinnerFilter: Spinner
    private lateinit var dodajDugme: MaterialButton
    private lateinit var prikaziDugme: MaterialButton
    private lateinit var tvBroj: TextView
    private lateinit var tvBrojKesiranih: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var progressBarMain: ProgressBar
    private lateinit var contentContainer: android.view.View

    private var ignoreDrzavaChange = false
    private var ignoreGradChange = false
    private var ignoreTipChange = false
    private var ignoreFilterChange = false

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "WeatherWatch"

        spinnerDrzava = findViewById(R.id.odabirDrzave)
        spinnerGrad   = findViewById(R.id.odabirGrada)
        spinnerTip    = findViewById(R.id.odabirTipaPrikaza)
        spinnerFilter = findViewById(R.id.filterLokacija)
        dodajDugme    = findViewById(R.id.dodajLokacijuDugme)
        prikaziDugme  = findViewById(R.id.prikaziPrognozuDugme)
        tvBroj        = findViewById(R.id.brojLokacija)
        tvBrojKesiranih = findViewById(R.id.tvBrojKesiranih)
        recycler      = findViewById(R.id.recyclerLokacije)
        progressBarMain  = findViewById(R.id.progressBarMain)
        contentContainer = findViewById(R.id.contentContainer)

        adapter = LokacijaAdapter(this) { lok ->
            startActivity(Intent(this, DetaljiActivity::class.java).putExtra("LOKACIJA", lok.naziv))
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        setupDrzavaSpinner()
        setupTipSpinner()
        setupFilterSpinner()
        observeViewModel()

        vm.ucitajSacuvaneLokacije()

        WeatherWatchApplication.instance.repository.getBrojKesiranih().asLiveData().observe(this) { broj ->
            tvBrojKesiranih.text = getString(R.string.kesirano_format, broj)
        }

        dodajDugme.setOnClickListener {
            vm.dodajLokaciju()
            resetSpinners()
            Toast.makeText(this, R.string.dodano, Toast.LENGTH_SHORT).show()
        }

        prikaziDugme.setOnClickListener {
            val filter = vm.odabraniFilter.value ?: "Sve moje lokacije"
            startActivity(Intent(this, PrognozaActivity::class.java).putExtra("FILTER", filter))
        }
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("ww_prefs", Context.MODE_PRIVATE)
        val fahrenheit = prefs.getString("jedinice", "celsius") == "fahrenheit"
        if (adapter.fahrenheit != fahrenheit) {
            adapter.fahrenheit = fahrenheit
            adapter.notifyDataSetChanged()
        }
        vm.osvjeziSveLokacije()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_settings) {
            startActivity(Intent(this, SettingsActivity::class.java))
            return true
        }
        if (item.itemId == R.id.action_refresh) {
            vm.osvjeziSveLokacije()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupDrzavaSpinner() {
        val items = mutableListOf("Odaberi državu") + vm.sveDrzave.map { it.naziv }
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        ignoreDrzavaChange = true
        spinnerDrzava.adapter = arrayAdapter
        spinnerDrzava.setSelection(0, false)
        ignoreDrzavaChange = false

        spinnerDrzava.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, pos: Int, id: Long) {
                if (ignoreDrzavaChange) return
                val drzava = if (pos == 0) null else vm.sveDrzave[pos - 1]
                vm.odaberiDrzavu(drzava)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupTipSpinner() {
        val items = mutableListOf("Odaberi tip") + vm.tipOpcije
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        ignoreTipChange = true
        spinnerTip.adapter = arrayAdapter
        spinnerTip.setSelection(0, false)
        ignoreTipChange = false

        spinnerTip.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, pos: Int, id: Long) {
                if (ignoreTipChange) return
                val tip = if (pos == 0) null else vm.tipOpcije[pos - 1]
                vm.odaberiTip(tip)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupFilterSpinner() {
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, vm.filterOpcije)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFilter.adapter = arrayAdapter

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, pos: Int, id: Long) {
                if (ignoreFilterChange) return
                vm.postaviFilter(vm.filterOpcije[pos])
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun observeViewModel() {
        vm.gradoviZaDrzavu.observe(this) { gradovi ->
            updateGradSpinner(gradovi)
        }

        vm.dugmeEnabled.observe(this) { enabled ->
            dodajDugme.isEnabled = enabled
        }

        vm.filterovaneLokacije.observe(this) { lokacije ->
            adapter.submitList(lokacije.toMutableList())
            tvBroj.text = getString(R.string.pronadeno, lokacije.size)
        }

        vm.isLoading.observe(this) { loading ->
            progressBarMain.visibility = if (loading) android.view.View.VISIBLE else android.view.View.GONE
            contentContainer.visibility = if (loading) android.view.View.GONE else android.view.View.VISIBLE
        }

        vm.greska.observe(this) { poruka ->
            if (poruka != null) {
                Snackbar.make(recycler, poruka, Snackbar.LENGTH_LONG)
                    .setAction(R.string.pokusaj_ponovo) { vm.osvjeziSveLokacije() }
                    .show()
            }
        }
    }

    private fun updateGradSpinner(gradovi: List<Grad>) {
        val items = mutableListOf("Odaberi grad") + gradovi.map { it.naziv }
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        ignoreGradChange = true
        spinnerGrad.adapter = arrayAdapter
        spinnerGrad.setSelection(0, false)
        ignoreGradChange = false

        spinnerGrad.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, pos: Int, id: Long) {
                if (ignoreGradChange) return
                val grad = if (pos == 0) null else gradovi[pos - 1]
                vm.odaberiGrad(grad)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun resetSpinners() {
        ignoreDrzavaChange = true
        spinnerDrzava.setSelection(0, false)
        ignoreDrzavaChange = false

        ignoreGradChange = true
        spinnerGrad.setSelection(0, false)
        ignoreGradChange = false

        ignoreTipChange = true
        spinnerTip.setSelection(0, false)
        ignoreTipChange = false
    }
}
