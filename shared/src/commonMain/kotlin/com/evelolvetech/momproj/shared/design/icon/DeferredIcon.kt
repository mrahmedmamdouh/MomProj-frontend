package com.evelolvetech.momproj.shared.design.icon

sealed class DeferredIcon {
    data class Resource(val name: String) : DeferredIcon()
    data class SystemIcon(val systemName: String) : DeferredIcon()
    
    companion object {
        fun resource(name: String): DeferredIcon = Resource(name)
        fun systemIcon(systemName: String): DeferredIcon = SystemIcon(systemName)
    }
}
