package com.reynu.bkk.ui

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.reynu.bkk.R
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val darkModeEnabled = applicationContext
            .getSharedPreferences(APPEARANCE_PREFS, MODE_PRIVATE)
            .getBoolean(KEY_DARK_MODE, false)
        AppCompatDelegate.setDefaultNightMode(
            if (darkModeEnabled) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        enableEdgeToEdge() // tampil sampai ke belakang status bar (wajib di android 15+)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ambil view dari layout dengan findViewById
        val rootMain = findViewById<View>(R.id.rootMain)
        val appBar = findViewById<AppBarLayout>(R.id.appBar)
        val pager = findViewById<ViewPager2>(R.id.pager)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        val switchDarkMode = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(
            R.id.switchDarkMode
        )
        switchDarkMode.isChecked = darkModeEnabled
        switchDarkMode.setOnCheckedChangeListener { _, enabled ->
            applicationContext.getSharedPreferences(APPEARANCE_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_DARK_MODE, enabled)
                .apply()
            AppCompatDelegate.setDefaultNightMode(
                if (enabled) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Simpan padding awal agar inset tidak terakumulasi saat listener dipanggil ulang.
        val rootPaddingLeft = rootMain.paddingLeft
        val rootPaddingTop = rootMain.paddingTop
        val rootPaddingRight = rootMain.paddingRight
        val rootPaddingBottom = rootMain.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(rootMain) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(
                left = rootPaddingLeft + bars.left,
                top = rootPaddingTop + bars.top,
                right = rootPaddingRight + bars.right,
                bottom = rootPaddingBottom + bars.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(rootMain)

        // urutan menu navigasi bawah = urutan halaman
        val menuHalaman = listOf(
            R.id.nav_jobs,
            R.id.nav_news,
            R.id.nav_companies,
            R.id.nav_favorites
        )

        pager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = menuHalaman.size
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> JobsFragment()
                1 -> NewsFragment()
                2 -> CompaniesFragment()
                else -> FavoritesFragment()
            }
        }
        pager.isUserInputEnabled = false // pindah halaman lewat navigasi bawah saja
        // Gunakan batas bawaan agar tab yang belum dipilih tidak ikut memulai
        // request API saat aplikasi baru dibuka.

        bottomNav.setOnItemSelectedListener { item ->
            val index = menuHalaman.indexOf(item.itemId)
            if (index < 0) return@setOnItemSelectedListener false
            pager.setCurrentItem(index, false)
            appBar.setExpanded(true, true)          // header logo muncul lagi
            true
        }
    }

    private companion object {
        const val APPEARANCE_PREFS = "appearance_preferences"
        const val KEY_DARK_MODE = "dark_mode_enabled"
    }
}
