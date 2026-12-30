package com.example.leakcanary_demo

/** A long-lived data source that notifies listeners when the number of tours changes. */
object TourRepository {
    private val listeners = mutableListOf<(Int) -> Unit>()

    fun addListener(listener: (Int) -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: (Int) -> Unit) {
        listeners.remove(listener)
    }
}