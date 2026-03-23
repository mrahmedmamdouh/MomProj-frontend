package com.evelolvetech.momproj.presentation.components

enum class BottomBarItemType {
    HOME,
    SESSIONS,
    STORE,
    CART,
    MORE
}

data class BottomBarState(
    val items: List<BottomBarItemType>,
    val selected: BottomBarItemType
)
