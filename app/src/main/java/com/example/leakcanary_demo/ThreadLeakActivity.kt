package com.example.leakcanary_demo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.leakcanary_demo.databinding.ActivityScenarioBinding

/** Leak 4: a background thread keeps running after the Activity is destroyed. */
class ThreadLeakActivity : AppCompatActivity() {
    private lateinit var binding: ActivityScenarioBinding
    private val fixed by lazy { intent.getBooleanExtra(EXTRA_FIXED, false) }

    // The thread uses binding, so while it runs it keeps this Activity alive.
    private val worker = Thread {
        try {
            Thread.sleep(WORK_MS)
            runOnUiThread { binding.textInfo.setText(R.string.thread_done) }
        } catch (e: InterruptedException) {
            // The thread was stopped in onDestroy, nothing left to do.
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScenarioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showScenario(binding, R.string.thread_title, R.string.thread_code, R.string.thread_code_fixed, fixed)

        worker.start()
    }

    override fun onDestroy() {
        if (fixed) {
            worker.interrupt()
        }
        super.onDestroy()
    }

    companion object {
        private const val WORK_MS = 60_000L
    }
}
