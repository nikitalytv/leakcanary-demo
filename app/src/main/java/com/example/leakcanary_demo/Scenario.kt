package com.example.leakcanary_demo

import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import com.example.leakcanary_demo.databinding.ActivityScenarioBinding
import com.google.android.material.color.MaterialColors

const val EXTRA_FIXED = "fixed"

/**
 * Fills the shared scenario screen: status chip, title and the code that causes
 * the leak (or the fix), and closes the screen on "Zapri".
 */
fun AppCompatActivity.showScenario(
    binding: ActivityScenarioBinding,
    @StringRes title: Int,
    @StringRes leakCode: Int,
    @StringRes fixedCode: Int,
    fixed: Boolean
) {
    binding.textTitle.setText(title)
    binding.textCode.setText(if (fixed) fixedCode else leakCode)
    binding.textStatus.setText(if (fixed) R.string.status_fixed else R.string.status_leak)

    val background = if (fixed) {
        com.google.android.material.R.attr.colorPrimaryContainer
    } else {
        com.google.android.material.R.attr.colorErrorContainer
    }
    val text = if (fixed) {
        com.google.android.material.R.attr.colorOnPrimaryContainer
    } else {
        com.google.android.material.R.attr.colorOnErrorContainer
    }
    binding.textStatus.background.setTint(MaterialColors.getColor(binding.textStatus, background))
    binding.textStatus.setTextColor(MaterialColors.getColor(binding.textStatus, text))

    binding.buttonClose.setOnClickListener { finish() }
}
