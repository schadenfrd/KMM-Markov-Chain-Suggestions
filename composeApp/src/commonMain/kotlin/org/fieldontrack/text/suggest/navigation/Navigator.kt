package org.fieldontrack.text.suggest.navigation

import androidx.compose.runtime.mutableStateListOf

class Navigator(start: Route) {
    private val stack = mutableStateListOf(start)
    val current: Route get() = stack.last()

    fun push(route: Route) { stack += route }
    fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
}
