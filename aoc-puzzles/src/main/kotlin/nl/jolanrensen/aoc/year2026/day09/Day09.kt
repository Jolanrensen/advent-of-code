package nl.jolanrensen.aoc.year2026.day09

import kodvent.grid.Direction
import kodvent.grid.Grid
import kodvent.grid.Position
import kodvent.grid.map
import kodvent.grid.mapIndexed
import kodvent.grid.toGrid
import kodvent.grid.toMutableGrid
import nl.jolanrensen.aoc.Aoc

enum class Tile(
    val inputChar: Char,
    val prettyChar: Char,
    val timeToPrint: Int,
    val directions: Set<Direction>,
) {
    OBSTRUCTION('#', '#', 0, emptySet()),
    DAMAGED_TRACE('.', '⋅', 0, emptySet()),
    VERTICAL('|', '│', 2, setOf(Direction.UP, Direction.DOWN)),
    HORIZONTAL('-', '─', 3, setOf(Direction.LEFT, Direction.RIGHT)),
    DOWN_RIGHT('F', '┌', 5, setOf(Direction.DOWN, Direction.RIGHT)),
    DOWN_LEFT('7', '┐', 7, setOf(Direction.DOWN, Direction.LEFT)),
    UP_RIGHT('L', '└', 11, setOf(Direction.UP, Direction.RIGHT)),
    UP_LEFT('J', '┘', 13, setOf(Direction.UP, Direction.LEFT)),
    ;

    companion object {
        fun of(char: Char) = entries.single { it.inputChar == char }

        fun fromDirections(a: Direction, b: Direction) = entries.single { it.directions == setOf(a, b) }
    }
}

object Day09 : Aoc<Grid<Tile>>(year = 2026, day = 9) {

    override fun parseInputData(input: String): Grid<Tile> = input.trim().lines().toGrid { Tile.of(it) }

    override fun part1Solution(input: Grid<Tile>): String =
        input
            .partiallyRepaired()
            .also { println(it.map { it.inputChar }) }
            .timeToPrint().toString()

    override fun part2Solution(input: Grid<Tile>): String =
        input
            .repaired()
            .also { println(it.map { it.inputChar }) }
            .timeToPrint().toString()
}

fun Grid<Tile>.display() = println(map { it.prettyChar.toString() })

fun Tile.timeToPrint(position: Position) = this.timeToPrint * (1 + position.y + 1000 * position.x)

fun Tile.facing(direction: Direction) = direction in directions

fun Tile?.facingDown() = this?.facing(Direction.DOWN) == true

fun Tile?.facingRight() = this?.facing(Direction.RIGHT) == true

fun Tile?.facingLeft() = this?.facing(Direction.LEFT) == true

fun Tile?.facingUp() = this?.facing(Direction.UP) == true

fun Position.canConnect(direction: Direction, grid: Grid<Tile>): Boolean? {
    require(grid[this] == Tile.DAMAGED_TRACE)
    val neighborPos = this + direction
    return when (val neighbor = grid.getOrNull(neighborPos)) {
        Tile.OBSTRUCTION, null -> false
        Tile.DAMAGED_TRACE -> null
        else -> neighbor.facing(direction.opposite)
    }
}

fun Grid<Tile>.timeToPrint() = mapIndexed { position, tile -> tile.timeToPrint(position).toLong() }.values.sum()

fun Grid<Tile>.partiallyRepaired(): Grid<Tile> {
    val mutableGrid = this.toMutableGrid()
    while (true) {
        var changed = false
        for (position in mutableGrid.positions) {
            val current = mutableGrid[position]
            if (current != Tile.DAMAGED_TRACE) continue

            val directionMap = Direction.entries
                .associateWith { position.canConnect(it, mutableGrid) }
            // we need to be sure to do it
            if (directionMap.count { it.value == true } == 2) {
                val directions = directionMap.filterValues { it == true }.keys.take(2)
                mutableGrid[position] = Tile.fromDirections(directions.first(), directions.last())
                changed = true
//                mutableGrid.display()
//                println()
            } else if (directionMap.count { it.value == false } == 2) {
                val notDirections = directionMap.filterValues { it == false }.keys.take(2).toSet()
                val directions = Direction.entries.filterNot { it in notDirections }
                mutableGrid[position] = Tile.fromDirections(directions.first(), directions.last())
                changed = true
//                mutableGrid.display()
//                println()
            }
        }
        if (!changed) break
    }
    return mutableGrid
}

fun Position.up() = Position(x, y - 1)

fun Position.right() = Position(x + 1, y)

fun Position.left() = Position(x - 1, y)

fun Position.down() = Position(x, y + 1)

// pt2

/**
 * Returns the size of the loop that starts at the given position, or null if the loop is not closed.
 */
fun loopSizeOrNull(startingPosition: Position, grid: Grid<Tile>): Long? {
    val startingTile = grid[startingPosition]
    require(startingTile !in setOf(Tile.DAMAGED_TRACE, Tile.OBSTRUCTION))
    var tile = startingTile
    var pos = startingPosition
    var previousDirection = null as Direction?
    var loopSize = 1L
    while (true) {
        if (tile == Tile.DAMAGED_TRACE) return null
        val newDirection =
            if (previousDirection == null) {
                tile.directions.first()
            } else {
                (tile.directions - previousDirection.opposite).singleOrNull() ?: return null
            }

        previousDirection = newDirection
        pos += newDirection
        if (pos == startingPosition) {
            // only a real closure if the starting tile accepts the connection it is approached from
            if (previousDirection.opposite in startingTile.directions) return loopSize
            return null
        }
        tile = grid[pos]
        loopSize++
    }
}

fun Grid<Tile>.repaired(): Grid<Tile> {
    val mutableGrid = this.toMutableGrid()
    val positions = mutableGrid.positions
    val tiles = Tile.entries.filter { it !in setOf(Tile.DAMAGED_TRACE, Tile.OBSTRUCTION) }

    val numberOfNonObstructions = this.values.count { it != Tile.OBSTRUCTION }.toLong()

    fun recurse(posIndex: Int): Boolean {
        val pos = positions[posIndex]
        if (mutableGrid[pos] != Tile.DAMAGED_TRACE) {
            return recurse(posIndex + 1)
        }
        for (tile in tiles) {
            val tileIsAllowed = tile.directions
                .all { pos.canConnect(it, mutableGrid) != false } &&
                Direction.entries.all { direction ->
                    // known neighbors that face this position must be faced back
                    direction in tile.directions ||
                        mutableGrid.getOrNull(pos + direction)
                            ?.facing(direction.opposite) != true
                }
            if (!tileIsAllowed) continue

            mutableGrid[pos] = tile
            val loopSize = loopSizeOrNull(pos, mutableGrid)
            if (loopSize != null) {
                if (loopSize >= numberOfNonObstructions) {
                    return true
                }
                mutableGrid[pos] = Tile.DAMAGED_TRACE
                continue
            }
            if (recurse(posIndex + 1)) return true
            mutableGrid[pos] = Tile.DAMAGED_TRACE
        }

        return false
    }

    recurse(0)

    return mutableGrid
}

suspend fun main(): Unit =
    with(Day09) {
//        awaitUnlocked()
//        openInBrowser()
//        runPart1Solution()
//        submitPart1Solution()

        submitPart2Solution()
    }
