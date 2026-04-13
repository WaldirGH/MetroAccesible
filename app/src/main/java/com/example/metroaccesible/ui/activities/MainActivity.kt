package com.example.metroaccesible.ui.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.metroaccesible.R
import com.example.metroaccesible.ui.fragments.DetalleRutaFragment
import com.example.metroaccesible.ui.fragments.HomeFragment
import com.example.metroaccesible.ui.fragments.PerfilFragment
import com.example.metroaccesible.ui.fragments.ReporteFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottomNav)

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }

                R.id.nav_seguimiento -> {
                    loadFragment(ReporteFragment())
                    true
                }

                R.id.nav_detalle -> {
                    loadFragment(DetalleRutaFragment())
                    true
                }

                R.id.nav_perfil -> {
                    loadFragment(PerfilFragment())
                    true
                }

                else -> false
            }
        }
    }

    fun irAReporte() {
        bottomNav.selectedItemId = R.id.nav_seguimiento
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }
}