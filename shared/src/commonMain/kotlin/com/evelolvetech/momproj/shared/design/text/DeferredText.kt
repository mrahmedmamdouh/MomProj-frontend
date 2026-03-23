package com.evelolvetech.momproj.shared.design.text

sealed class DeferredText {
    data class Resource(val key: String) : DeferredText()
    data class Text(val text: String) : DeferredText()
    data class Formatted(val key: String, val args: List<Any>) : DeferredText()
    
    companion object {
        fun resource(key: String): DeferredText = Resource(key)
        fun text(text: String): DeferredText = Text(text)
        fun formatted(key: String, vararg args: Any): DeferredText = Formatted(key, args.toList())
    }
}
