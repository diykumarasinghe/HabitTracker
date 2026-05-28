package com.sliit.habitapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class ThemeSelectionActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ThemeAdapter
    private var selectedTheme = ThemeManager.getCurrentTheme(this)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theme_selection)
        
        setupViews()
        setupRecyclerView()
    }
    
    private fun setupViews() {
        recyclerView = findViewById(R.id.recyclerViewThemes)
        
        findViewById<MaterialButton>(R.id.btnApplyTheme).setOnClickListener {
            applySelectedTheme()
        }
        
        findViewById<MaterialButton>(R.id.btnPreviewTheme).setOnClickListener {
            previewSelectedTheme()
        }
    }
    
    private fun setupRecyclerView() {
        adapter = ThemeAdapter(ThemeManager.getAllThemes()) { theme ->
            selectedTheme = theme
            adapter.notifyDataSetChanged()
        }
        
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter
    }
    
    private fun applySelectedTheme() {
        ThemeManager.setTheme(this, selectedTheme)
        ThemeManager.applyTheme(this, selectedTheme)
        
            // Apply navigation bar color immediately
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                val navigationBarColor = androidx.core.content.ContextCompat.getColor(this, R.color.nav_bar_pure_white)
                window.navigationBarColor = navigationBarColor
                
                // Use light navigation bar icons for better visibility on pure white background
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    window.decorView.systemUiVisibility =
                        window.decorView.systemUiVisibility and
                        android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv() or
                        android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                }
            }
        
        // Restart activity to apply theme
        finish()
        startActivity(Intent(this, MainActivity::class.java))
    }
    
    private fun previewSelectedTheme() {
        ThemeManager.applyTheme(this, selectedTheme)
        
        // Apply navigation bar color for preview
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            val navigationBarColor = androidx.core.content.ContextCompat.getColor(this, R.color.nav_bar_pure_white)
            window.navigationBarColor = navigationBarColor
            
            // Use light navigation bar icons for better visibility on pure white background
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                window.decorView.systemUiVisibility =
                    window.decorView.systemUiVisibility and
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv() or
                    android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
        }
        
        recreate()
    }
}
