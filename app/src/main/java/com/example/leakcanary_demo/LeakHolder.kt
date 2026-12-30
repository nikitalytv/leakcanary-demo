package com.example.leakcanary_demo

import android.app.Activity

/** An object lives as long as the app. Whatever it references stays in memory too. */
object LeakHolder {
    var activity: Activity? = null
}