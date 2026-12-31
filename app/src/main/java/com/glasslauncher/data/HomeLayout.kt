package com.glasslauncher.data

const val DOCK_SIZE = 4
const val COLUMNS = 4
const val ROWS = 6
const val PAGE_SIZE = COLUMNS * ROWS

/** A position on the home screen. Grid indices run across all pages. */
data class Slot(val inDock: Boolean, val index: Int)

data class HomeLayout(val dock: List<String>, val grid: List<String>)

/** Keeps the saved order, drops uninstalled apps, appends new ones and keeps the dock full. */
fun reconcile(saved: HomeLayout?, installed: List<String>, defaultDock: List<String>): HomeLayout {
    val available = installed.toSet()
    val dock = (saved?.dock ?: defaultDock).filter { it in available }.distinct().take(DOCK_SIZE).toMutableList()
    val grid = (saved?.grid.orEmpty().filter { it in available } + installed)
        .distinct()
        .filterNot { it in dock }
        .toMutableList()
    while (dock.size < DOCK_SIZE && grid.isNotEmpty()) dock.add(grid.removeAt(0))
    return HomeLayout(dock, grid)
}

/** Reorders within an area, or swaps between dock and grid. Returns the new layout and landing slot. */
fun HomeLayout.move(from: Slot, to: Slot): Pair<HomeLayout, Slot> {
    val newDock = dock.toMutableList()
    val newGrid = grid.toMutableList()
    val source = if (from.inDock) newDock else newGrid
    val target = if (to.inDock) newDock else newGrid
    if (from.index !in source.indices || target.isEmpty()) return this to from
    val index = to.index.coerceIn(0, target.lastIndex)
    if (from.inDock == to.inDock) {
        source.add(index, source.removeAt(from.index))
    } else {
        val dragged = source[from.index]
        source[from.index] = target[index]
        target[index] = dragged
    }
    return HomeLayout(newDock, newGrid) to Slot(to.inDock, index)
}
