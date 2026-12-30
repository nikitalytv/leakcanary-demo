package com.example.leakcanary_demo

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.leakcanary_demo.databinding.ActivityScenarioBinding

/** Leak 3: a delayed task still waits in the message queue after the Activity is destroyed. */
class HandlerLeakActivity : AppCompatActivity() {
    private lateinit var binding: ActivityScenarioBinding
    private val fixed by lazy { intent.getBooleanExtra(EXTRA_FIXED, false) }

    private val handler = Handler(Looper.getMainLooper())

    // The task uses binding, so the queued message keeps this Activity alive.
    private val task = Runnable {
        binding.textInfo.setText(R.string.handler_done)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScenarioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showScenario(binding, R.string.handler_title, R.string.handler_code, R.string.handler_code_fixed, fixed)

        handler.postDelayed(task, DELAY_MS)
    }

    override fun onDestroy() {
        if (fixed) {
            handler.removeCallbacks(task)
        }
        super.onDestroy()
    }

    companion object {
        private const val DELAY_MS = 60_000L
    }
}
