package com.shaikhaklakh.sortingvisualizerapp.screens

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.State
import com.shaikhaklakh.sortingvisualizerapp.data.model.ElementState
import com.shaikhaklakh.sortingvisualizerapp.data.model.SortingAlgorithm
import com.shaikhaklakh.sortingvisualizerapp.data.model.SortingElement
import kotlinx.coroutines.delay

class SortingViewModel : ViewModel() {

    private val _elements = mutableStateOf(generateRandomArray(30))
    val elements: State<List<SortingElement>> = _elements

    private val _isPlaying = mutableStateOf(false)
    val isPlaying: State<Boolean> = _isPlaying

    private val _isSorted = mutableStateOf(false)
    val isSorted: State<Boolean> = _isSorted

    private val _currentAlgorithm = mutableStateOf(SortingAlgorithm.BUBBLE_SORT)
    val currentAlgorithm: State<SortingAlgorithm> = _currentAlgorithm

    private val _speed = mutableStateOf(100L)
    val speed: State<Long> = _speed

    private val _arraySize = mutableStateOf(30)
    val arraySize: State<Int> = _arraySize

    private fun generateRandomArray(size: Int): List<SortingElement> {
        return (1..size).shuffled().mapIndexed { index, value ->
            SortingElement(value, index)
        }
    }

    fun updateArraySize(size: Int) {
        if (!_isPlaying.value) {
            _arraySize.value = size
            resetArray()
        }
    }

    fun updateSpeed(newSpeed: Long) {
        _speed.value = newSpeed
    }

    fun updateAlgorithm(algorithm: SortingAlgorithm) {
        if (!_isPlaying.value) {
            _currentAlgorithm.value = algorithm
            resetArray()
        }
    }

    fun resetArray() {
        _elements.value = generateRandomArray(_arraySize.value)
        _isSorted.value = false
    }

    fun startSorting() {
        _isPlaying.value = true
        _isSorted.value = false
    }

    fun stopSorting() {
        _isPlaying.value = false
    }

    fun updateElements(newElements: List<SortingElement>) {
        _elements.value = newElements
    }

    fun setSorted() {
        _isSorted.value = true
        _isPlaying.value = false
        _elements.value = _elements.value.map { it.copy(state = ElementState.SORTED) }
    }

    // Sorting Algorithms
    suspend fun bubbleSort() {
        val arr = _elements.value.toMutableList()
        val n = arr.size

        for (i in 0 until n) {
            for (j in 0 until n - i - 1) {
                if (!_isPlaying.value) return

                // Highlight elements being compared
                arr[j] = arr[j].copy(state = ElementState.COMPARING)
                arr[j + 1] = arr[j + 1].copy(state = ElementState.COMPARING)
                updateElements(arr.toList())
                delay(_speed.value)

                if (arr[j].value > arr[j + 1].value) {
                    // Highlight elements being swapped
                    arr[j] = arr[j].copy(state = ElementState.SWAPPING)
                    arr[j + 1] = arr[j + 1].copy(state = ElementState.SWAPPING)
                    updateElements(arr.toList())
                    delay(_speed.value)

                    // Swap elements
                    val temp = arr[j]
                    arr[j] = arr[j + 1]
                    arr[j + 1] = temp
                }

                // Reset states
                arr[j] = arr[j].copy(state = ElementState.NORMAL)
                arr[j + 1] = arr[j + 1].copy(state = ElementState.NORMAL)
                updateElements(arr.toList())
            }
            // Mark as sorted
            arr[n - i - 1] = arr[n - i - 1].copy(state = ElementState.SORTED)
            updateElements(arr.toList())
        }
        setSorted()
    }

    suspend fun selectionSort() {
        val arr = _elements.value.toMutableList()
        val n = arr.size

        for (i in 0 until n) {
            if (!_isPlaying.value) return

            var minIdx = i
            arr[i] = arr[i].copy(state = ElementState.PIVOT)
            updateElements(arr.toList())

            for (j in i + 1 until n) {
                if (!_isPlaying.value) return

                arr[j] = arr[j].copy(state = ElementState.COMPARING)
                updateElements(arr.toList())
                delay(_speed.value)

                if (arr[j].value < arr[minIdx].value) {
                    if (minIdx != i) arr[minIdx] = arr[minIdx].copy(state = ElementState.NORMAL)
                    minIdx = j
                    arr[minIdx] = arr[minIdx].copy(state = ElementState.SWAPPING)
                } else {
                    arr[j] = arr[j].copy(state = ElementState.NORMAL)
                }
                updateElements(arr.toList())
            }

            if (minIdx != i) {
                val temp = arr[i]
                arr[i] = arr[minIdx]
                arr[minIdx] = temp
                updateElements(arr.toList())
                delay(_speed.value)
            }

            arr[i] = arr[i].copy(state = ElementState.SORTED)
            if (minIdx != i) arr[minIdx] = arr[minIdx].copy(state = ElementState.NORMAL)
            updateElements(arr.toList())
        }
        setSorted()
    }

    suspend fun insertionSort() {
        val arr = _elements.value.toMutableList()
        val n = arr.size

        arr[0] = arr[0].copy(state = ElementState.SORTED)
        updateElements(arr.toList())

        for (i in 1 until n) {
            if (!_isPlaying.value) return

            val key = arr[i]
            arr[i] = arr[i].copy(state = ElementState.PIVOT)
            updateElements(arr.toList())
            delay(_speed.value)

            var j = i - 1
            while (j >= 0 && arr[j].value > key.value) {
                if (!_isPlaying.value) return

                arr[j] = arr[j].copy(state = ElementState.COMPARING)
                arr[j + 1] = arr[j + 1].copy(state = ElementState.SWAPPING)
                updateElements(arr.toList())
                delay(_speed.value)

                arr[j + 1] = arr[j].copy(state = ElementState.NORMAL)
                j--
            }
            arr[j + 1] = key.copy(state = ElementState.SORTED)

            // Mark all elements up to i as sorted
            for (k in 0..i) {
                arr[k] = arr[k].copy(state = ElementState.SORTED)
            }
            updateElements(arr.toList())
        }
        setSorted()
    }

    suspend fun quickSort() {
        val arr = _elements.value.toMutableList()
        quickSortHelper(arr, 0, arr.size - 1)
        setSorted()
    }

    private suspend fun quickSortHelper(arr: MutableList<SortingElement>, low: Int, high: Int) {
        if (low < high && _isPlaying.value) {
            val pi = partition(arr, low, high)
            quickSortHelper(arr, low, pi - 1)
            quickSortHelper(arr, pi + 1, high)
        }
    }

    private suspend fun partition(arr: MutableList<SortingElement>, low: Int, high: Int): Int {
        val pivot = arr[high]
        arr[high] = arr[high].copy(state = ElementState.PIVOT)
        updateElements(arr.toList())

        var i = low - 1

        for (j in low until high) {
            if (!_isPlaying.value) return high

            arr[j] = arr[j].copy(state = ElementState.COMPARING)
            updateElements(arr.toList())
            delay(_speed.value)

            if (arr[j].value < pivot.value) {
                i++
                if (i != j) {
                    arr[i] = arr[i].copy(state = ElementState.SWAPPING)
                    arr[j] = arr[j].copy(state = ElementState.SWAPPING)
                    updateElements(arr.toList())
                    delay(_speed.value)

                    val temp = arr[i]
                    arr[i] = arr[j]
                    arr[j] = temp
                }
            }

            arr[j] = arr[j].copy(state = ElementState.NORMAL)
            if (i >= 0) arr[i] = arr[i].copy(state = ElementState.NORMAL)
            updateElements(arr.toList())
        }

        val temp = arr[i + 1]
        arr[i + 1] = arr[high]
        arr[high] = temp
        arr[i + 1] = arr[i + 1].copy(state = ElementState.SORTED)
        updateElements(arr.toList())

        return i + 1
    }

    suspend fun mergeSort() {
        val arr = _elements.value.toMutableList()
        mergeSortHelper(arr, 0, arr.size - 1)
        setSorted()
    }

    private suspend fun mergeSortHelper(arr: MutableList<SortingElement>, left: Int, right: Int) {
        if (left < right && _isPlaying.value) {
            val mid = (left + right) / 2
            mergeSortHelper(arr, left, mid)
            mergeSortHelper(arr, mid + 1, right)
            merge(arr, left, mid, right)
        }
    }

    private suspend fun merge(arr: MutableList<SortingElement>, left: Int, mid: Int, right: Int) {
        val leftArr = arr.subList(left, mid + 1).toMutableList()
        val rightArr = arr.subList(mid + 1, right + 1).toMutableList()

        var i = 0
        var j = 0
        var k = left

        while (i < leftArr.size && j < rightArr.size) {
            if (!_isPlaying.value) return

            arr[k] = arr[k].copy(state = ElementState.COMPARING)
            updateElements(arr.toList())
            delay(_speed.value)

            if (leftArr[i].value <= rightArr[j].value) {
                arr[k] = leftArr[i].copy(state = ElementState.NORMAL)
                i++
            } else {
                arr[k] = rightArr[j].copy(state = ElementState.NORMAL)
                j++
            }
            k++
            updateElements(arr.toList())
        }

        while (i < leftArr.size) {
            if (!_isPlaying.value) return
            arr[k] = leftArr[i].copy(state = ElementState.NORMAL)
            i++
            k++
            updateElements(arr.toList())
            delay(_speed.value / 2)
        }

        while (j < rightArr.size) {
            if (!_isPlaying.value) return
            arr[k] = rightArr[j].copy(state = ElementState.NORMAL)
            j++
            k++
            updateElements(arr.toList())
            delay(_speed.value / 2)
        }
    }

}