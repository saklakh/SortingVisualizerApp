package com.shaikhaklakh.sortingvisualizerapp.data.model

data class SortingElement(
    val value: Int,
    val index: Int,
    val state: ElementState = ElementState.NORMAL
)
