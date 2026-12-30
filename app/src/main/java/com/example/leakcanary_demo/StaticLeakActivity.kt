package com.example.leakcanary_demo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.leakcanary_demo.databinding.ActivityScenarioBinding

/** Leak 1: a static (object) field keeps a reference to the destroyed Activity. */
class StaticLeakActivity : AppCompatActivity() {
    private lateinit var binding: ActivityScenarioBinding
    private val fixed by lazy { intent.getBooleanExtra(EXTRA_FIXED, false) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScenarioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showScenario(binding, R.string.static_title, R.string.static_code, R.string.static_code_fixed, fixed)

        LeakHolder.activity = this
    }

    override fun onDestroy() {
        if (fixed) {
            LeakHolder.activity = null
        }
        super.onDestroy()
    }
}