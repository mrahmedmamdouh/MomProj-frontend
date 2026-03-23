package com.evelolvetech.momproj.shared.design.color

sealed class DeferredColor {
    data class Resource(val name: String) : DeferredColor()
    data class Hex(val value: String) : DeferredColor()
    data class ARGB(val alpha: Int, val red: Int, val green: Int, val blue: Int) : DeferredColor()
    
    companion object {
        fun resource(name: String): DeferredColor = Resource(name)
        fun hex(value: String): DeferredColor = Hex(value)
        fun argb(alpha: Int, red: Int, green: Int, blue: Int): DeferredColor = ARGB(alpha, red, green, blue)
    }
}
