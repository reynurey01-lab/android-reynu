package com.reynu.bkk.util

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.reynu.bkk.R
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class item_section : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.item_section)

    }
}