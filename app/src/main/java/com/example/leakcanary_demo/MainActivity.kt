package com.example.leakcanary_demo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.leakcanary_demo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        open(binding.buttonStaticLeak, StaticLeakActivity::class.java, fixed = false)
        open(binding.buttonStaticFixed, StaticLeakActivity::class.java, fixed = true)
        open(binding.buttonListenerLeak, ListenerLeakActivity::class.java, fixed = false)
        open(binding.buttonListenerFixed, ListenerLeakActivity::class.java, fixed = true)
        open(binding.buttonHandlerLeak, HandlerLeakActivity::class.java, fixed = false)
        open(binding.buttonHandlerFixed, HandlerLeakActivity::class.java, fixed = true)
        open(binding.buttonThreadLeak, ThreadLeakActivity::class.java, fixed = false)
        open(binding.buttonThreadFixed, ThreadLeakActivity::class.java, fixed = true)
    }

    private fun open(button: Button, screen: Class<*>, fixed: Boolean) {
        button.setOnClickListener {
            val intent = Intent(this, screen)
            intent.putExtra(EXTRA_FIXED, fixed)
            startActivity(intent)
        }
    }
}