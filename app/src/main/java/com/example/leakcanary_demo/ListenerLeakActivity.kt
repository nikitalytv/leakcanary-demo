package com.example.leakcanary_demo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.leakcanary_demo.databinding.ActivityScenarioBinding

/** Leak 2: a listener is registered in a long-lived object and never removed. */
class ListenerLeakActivity : AppCompatActivity() {
    private lateinit var binding: ActivityScenarioBinding
    private val fixed by lazy { intent.getBooleanExtra(EXTRA_FIXED, false) }

    // The lambda uses binding, so it keeps a reference to this Activity.
    private val listener: (Int) -> Unit = { count ->
        binding.textInfo.text = getString(R.string.listener_update, count)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScenarioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showScenario(binding, R.string.listener_title, R.string.listener_code, R.string.listener_code_fixed, fixed)

        TourRepository.addListener(listener)
    }

    override fun onDestroy() {
        if (fixed) {
            TourRepository.removeListener(listener)
        }
        super.onDestroy()
    }
}
