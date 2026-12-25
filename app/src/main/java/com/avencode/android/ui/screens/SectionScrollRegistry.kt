package com.avencode.android.ui.screens

import java.util.concurrent.ConcurrentHashMap

internal object SectionScrollRegistry {
    private val positions = ConcurrentHashMap<String, Int>()
    private val lazyPositions = ConcurrentHashMap<String, Pair<Int, Int>>()
    private val tabIndices = ConcurrentHashMap<String, Int>()

    fun get(key: String): Int = positions[key] ?: 0
    fun put(key: String, value: Int) { positions[key] = value.coerceAtLeast(0) }

    fun getLazyState(key: String): Pair<Int, Int> = lazyPositions[key] ?: (0 to 0)
    fun putLazyState(key: String, firstVisibleItemIndex: Int, firstVisibleItemScrollOffset: Int) {
        lazyPositions[key] = firstVisibleItemIndex.coerceAtLeast(0) to firstVisibleItemScrollOffset.coerceAtLeast(0)
    }

    fun getTab(key: String, default: Int = 0): Int = tabIndices[key] ?: default
    fun putTab(key: String, tab: Int) { tabIndices[key] = tab.coerceAtLeast(0) }

    fun clearAll() {
        positions.clear()
        lazyPositions.clear()
        tabIndices.clear()
    }
}
