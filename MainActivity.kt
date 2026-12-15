package com.adtrafficbot // Apna package name wahi rakhna

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.adtrafficbot.databinding.ActivityMainBinding
import java.util.concurrent.CopyOnWriteArrayList

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TabAdapter
    private val handler = Handler(Looper.getMainLooper())
    
    // Configuration
    private val REFRESH_INTERVAL_MIN = 3000L // 3 seconds
    private val REFRESH_INTERVAL_MAX = 5000L // 5 seconds
    
    // Store references to webviews to control them manually
    private val webViews = CopyOnWriteArrayList<com.adtrafficbot.CustomWebView>()
    private var isRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        
        // Initial Load
        loadUrlsAndStart()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        binding.btnSettings.setOnClickListener {
            Toast.makeText(this, "Settings: Adjust refresh rate in code", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerView() {
        adapter = TabAdapter(emptyList())
        binding.recyclerTabs.layoutManager = GridLayoutManager(this, 2) // 2 Columns for better view
        binding.recyclerTabs.adapter = adapter
        
        // Wait for adapter to bind views
        binding.recyclerTabs.post {
            collectWebViews()
        }
    }

    private fun collectWebViews() {
        webViews.clear()
        for (i in 0 until adapter.itemCount) {
            val view = binding.recyclerTabs.findViewHolderForAdapterPosition(i)?.binding?.webview
            view?.let { webViews.add(it) }
        }
        Log.d("AD_BOT", "Collected ${webViews.size} WebViews")
    }

    private fun loadUrlsAndStart() {
        // Generate 26 URLs (Using a dummy site for demo, replace with your Ad Network URL)
        val urls = List(26) { "https://www.google.com" } 
        
        adapter = TabAdapter(urls)
        binding.recyclerTabs.adapter = adapter
        
        // Delay slightly to ensure layout is drawn
        handler.postDelayed({
            collectWebViews()
            startAutoRefresh()
        }, 1000)
    }

    private fun startAutoRefresh() {
        if (isRunning) return
        isRunning = true
        Log.d("AD_BOT", "Started Auto Refresh Loop")
        
        webViews.forEachIndexed { index, webView ->
            val randomDelay = (REFRESH_INTERVAL_MIN..REFRESH_INTERVAL_MAX).random().toLong()
            
            val runnable = object : Runnable {
                override fun run() {
                    if (!isRunning) return
                    
                    // Optional: Add slight human-like delay before refresh
                    // But here we just force refresh
                    try {
                        webView.reload() 
                    } catch (e: Exception) {
                        Log.e("AD_BOT", "Error reloading tab $index", e)
                    }
                    
                    // Schedule next refresh
                    val nextDelay = (REFRESH_INTERVAL_MIN..REFRESH_INTERVAL_MAX).random().toLong()
                    handler.postDelayed(this, nextDelay)
                }
            }
            handler.postDelayed(runnable, randomDelay)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        handler.removeCallbacksAndMessages(null)
        webViews.forEach { it.destroy() }
    }
}
