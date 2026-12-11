package nl.jolanrensen.aoc.year2026.day10

import kodvent.graph.bfs
import kodvent.grid.Direction
import kodvent.grid.Grid
import kodvent.grid.MutableGrid
import kodvent.grid.Position
import kodvent.grid.map
import kodvent.grid.toGrid
import kodvent.grid.toMutableGrid
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import nl.jolanrensen.aoc.Aoc
import kotlin.also
import kotlin.math.ceil

enum class Tile(val char: Char) {
    PATH('.'),
    CRYSTAL('#'),
    ROBOT('@'),
    SHELTER('S'),
    ;

    companion object {
        fun fromChar(char: Char) = entries.single { it.char == char }
    }
}

typealias Region = Grid<Tile>

fun Region.print() = println(toPrintableString())

fun Region.toPrintableString() = map { it.char }.toString()

object Day10 : Aoc<List<Region>>(year = 2026, day = 10) {
    override fun parseInputData(input: String): List<Region> =
        input.trim()
            .split("\n\n")
            .map { it.lines().toGrid { Tile.fromChar(it) } }

    override fun part1Solution(input: List<Region>): String =
        input.map { it.totalDistanceFromRobotsToShelters() }
            .reduce(Long::times)
            .toString()

    override fun part2Solution(input: List<Region>): String =
        input.map { totalDistanceFromRobotsToSheltersBroadcastMode(it) }
            .reduce(Long::times)
            .toString()
}

fun Region.totalDistanceFromRobotsToShelters(robotPositions: List<Position> = positionsOf(Tile.ROBOT)): Long =
    robotPositions.sumOf {
        distanceFromRobotToShelter(it).toLong()
    }

fun Region.distanceFromRobotToShelter(robotStartingPosition: Position): Int {
    val distances =
        bfs(robotStartingPosition to get(robotStartingPosition)) { (robotPos, _) ->
            Direction.entries
                .map { direction -> robotPos + direction }
                .filter { getOrNull(it) != Tile.CRYSTAL }
                .map { it to get(it) }
        }.mapKeys { it.key.second }

    return distances[Tile.SHELTER]!!
}

// pt2

// value class State(val instructions: PersistentList<Direction>, val totalDistanceFromRobotsToShelters: Long) {
//    val isFinal get() = totalDistanceFromRobotsToShelters == 0L
// }

inline fun <T> Grid<T>.mutate(block: (MutableGrid<T>) -> Unit): Grid<T> {
    val mutableGrid = toMutableGrid()
    block(mutableGrid)
    return mutableGrid
}

fun Region.distancesFromShelter(shelterPosition: Position): Map<Position, Int> {
    val distances =
        bfs(shelterPosition) { shelterPos ->
            Direction.entries
                .map { direction -> shelterPos + direction }
                .filter { getOrNull(it) != Tile.CRYSTAL }
        }

    return distances
}

inline fun MutableGrid<Tile>.tryMove(robotPos: Position, direction: Direction, startingRegion: Region): Position {
    val newRobotPos = robotPos + direction
    if (this.getOrNull(newRobotPos) != Tile.CRYSTAL) {
        this[newRobotPos] = Tile.ROBOT
        this[robotPos] = if (startingRegion[robotPos] == Tile.SHELTER) Tile.SHELTER else Tile.PATH
        return newRobotPos
    }
    return robotPos
}

value class State(val instructions: PersistentList<Direction>, val robotPositions: Set<Position>) {
    override fun equals(other: Any?): Boolean {
        // if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as State

        if (robotPositions != other.robotPositions) return false

        return true
    }

    override fun hashCode(): Int = robotPositions.hashCode()
}

fun totalDistanceFromRobotsToSheltersBroadcastMode(startingRegion: Region): Long {
    val robots = startingRegion.positionsOf(Tile.ROBOT)

    val mutableGridCache = startingRegion.toMutableGrid()

    // restores the original afterwards
    fun <R> withMutableGrid(block: (mutableGrid: MutableGrid<Tile>) -> R): R =
        try {
            block(mutableGridCache)
        } finally {
            for (position in mutableGridCache.positions) {
                mutableGridCache[position] = startingRegion[position]
            }
        }

    val shelterPositions = startingRegion.positionsOf(Tile.SHELTER).toSet()
    val distancesFromShelters = shelterPositions.map {
        startingRegion.distancesFromShelter(it)
    }.reduce { a, b -> a + b }

    val res = aStar(
        start = AStarNode(
            state = State(instructions = persistentListOf(), robotPositions = robots.toSet()),
            cost = 0,
            heuristic = robots.maxOf { distancesFromShelters[it]!! },
            parent = null,
        ),
        goal = { node -> node.state.robotPositions.all { startingRegion[it] == Tile.SHELTER } },
    ) { state ->
        val instructions = state.state.instructions

        Direction.entries
            .asSequence()
            .mapNotNull { direction ->
                withMutableGrid { mutableGrid ->
                    var anyMoved = false
                    val previousRobotPositions =
                        applyInstructions(
                            instructions = instructions,
                            robots = robots,
                            grid = mutableGrid,
                            startingRegion = startingRegion,
                        )
                    val newPositions = buildList {
                        for (robotPos in previousRobotPositions) {
                            val newPos = mutableGrid.tryMove(robotPos, direction, startingRegion)
                            if (newPos != robotPos) anyMoved = true
                            this.add(newPos)
                        }
                    }

                    if (anyMoved) {
                        val newDistances = newPositions.maxOf { distancesFromShelters[it]!! }
                        AStarNode(
                            state = State(
                                instructions = instructions.adding(direction),
                                robotPositions = newPositions.toSet(),
                            ),
                            cost = instructions.size + 1,
                            heuristic = newDistances,
                            parent = state,
                        )
                    } else {
                        null
                    }
                }
            }
            .asIterable()
    }

    return res.first().instructions.size.toLong()
}

fun applyInstructions(
    instructions: PersistentList<Direction>,
    robots: List<Position>,
    grid: MutableGrid<Tile>,
    startingRegion: Region,
): List<Position> {
    if (instructions.isEmpty()) return robots
    var robots = robots
    for (instruction in instructions) {
        robots = robots.map {
            grid.tryMove(it, instruction, startingRegion)
        }
    }

    return robots
}

suspend fun main(): Unit =
    with(Day10) {
//        println(runPart1Solution())

        println(runPart2Solution())
    }

value class AStarNode<S>(
    val state: S,
    val cost: Int,
    val heuristic: Int,
    val parent: AStarNode<S>?,
) {
    val f: Int get() = cost + heuristic
}

inline fun <S> aStar(
    start: AStarNode<S>,
    goal: (AStarNode<S>) -> Boolean,
    neighbors: (AStarNode<S>) -> Iterable<AStarNode<S>>,
): Sequence<S> {
    val open = mutableListOf(start)
    val closed = mutableSetOf<AStarNode<S>>()

    while (open.isNotEmpty()) {
        val current = open.minByOrNull { it.f }!!
        if (goal(current)) {
            return generateSequence(current) { it.parent }.map { it.state }
        }

        open.remove(current)
        closed.add(current)

        for (neighbor in neighbors(current)) {
            if (neighbor in closed) continue
            val existing = open.find { it.state == neighbor.state }
            if (existing == null || neighbor.cost < existing.cost) {
                open.remove(existing)
                open.add(neighbor)
            }
        }
    }
    return emptySequence()
}
