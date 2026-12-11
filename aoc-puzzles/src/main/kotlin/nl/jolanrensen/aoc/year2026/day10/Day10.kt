package nl.jolanrensen.aoc.year2026.day10

import kodvent.graph.bfs
import kodvent.grid.Direction
import kodvent.grid.Grid
import kodvent.grid.Position
import kodvent.grid.map
import kodvent.grid.toGrid
import nl.jolanrensen.aoc.Aoc
import java.util.PriorityQueue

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

fun Region.distancesFromShelter(shelterPosition: Position): Map<Position, Int> {
    val distances =
        bfs(shelterPosition) { shelterPos ->
            Direction.entries
                .map { direction -> shelterPos + direction }
                .filter { getOrNull(it) != Tile.CRYSTAL }
        }

    return distances
}

fun totalDistanceFromRobotsToSheltersBroadcastMode(startingRegion: Region): Long {
    val robotPositions = startingRegion.positionsOf(Tile.ROBOT).toSet()

    // distance from every cell to its nearest shelter
    val distancesFromShelters =
        startingRegion.positionsOf(Tile.SHELTER)
            .map { startingRegion.distancesFromShelter(it) }
            .reduce { a, b -> a + b }

    fun heuristic(robotPositions: Set<Position>): Int = robotPositions.maxOf { distancesFromShelters.getValue(it) }

    val goalNode = aStar(
        start = AStarNode(
            state = robotPositions,
            cost = 0,
            heuristic = heuristic(robotPositions),
            parent = null,
        ),
        goal = { node ->
            node.state.all { startingRegion[it] == Tile.SHELTER }
        },
    ) { node ->
        Direction.entries
            .asSequence()
            .mapNotNull { direction ->
                var anyMoved = false
                val newPositions = buildSet {
                    for (position in node.state) {
                        val target = position + direction
                        val targetTile = startingRegion.getOrNull(target)

                        this += if (targetTile != null && targetTile != Tile.CRYSTAL) {
                            anyMoved = true
                            target
                        } else {
                            position
                        }
                    }
                }
                if (anyMoved) {
                    AStarNode(
                        state = newPositions,
                        cost = node.cost + 1,
                        heuristic = heuristic(newPositions),
                        parent = node,
                    )
                } else {
                    null
                }
            }
            .asIterable()
    }

    return goalNode?.cost?.toLong() ?: error("no broadcast sequence shelters every robot")
}

value class AStarNode<S>(
    val state: S,
    val cost: Int,
    val heuristic: Int,
    val parent: AStarNode<S>?,
) {
    val f: Int get() = cost + heuristic
}

/**
 * A* shortest path over states of type [S], returning the reached goal node (or `null`
 * if there is none). Nodes are deduplicated by [S] alone: [AStarNode] equality also
 * covers cost, heuristic and the whole parent chain, so two nodes for the same state
 * reached via different paths never compare equal — the open/closed bookkeeping
 * therefore tracks states (`bestCost`), not nodes.
 *
 * Skipping closed states without ever re-opening them is only optimal for a consistent
 * heuristic; a cheaper path found later would simply be queued again.
 */
inline fun <S> aStar(
    start: AStarNode<S>,
    goal: (AStarNode<S>) -> Boolean,
    neighbors: (AStarNode<S>) -> Iterable<AStarNode<S>>,
): AStarNode<S>? {
    val open = PriorityQueue<AStarNode<S>>(compareBy<AStarNode<S>> { it.f }.thenBy { it.heuristic })
    val bestCost = mutableMapOf<S, Int>()

    open += start
    bestCost[start.state] = start.cost

    while (open.isNotEmpty()) {
        val current = open.poll()

        // a cheaper route to this state was queued after this entry: skip it
        if (current.cost > bestCost.getValue(current.state)) continue
        if (goal(current)) return current

        for (neighbor in neighbors(current)) {
            val known = bestCost[neighbor.state]
            if (known == null || neighbor.cost < known) {
                bestCost[neighbor.state] = neighbor.cost
                open += neighbor
            }
        }
    }
    return null
}

suspend fun main(): Unit =
    with(Day10) {
        println(runPart2Solution())
    }
