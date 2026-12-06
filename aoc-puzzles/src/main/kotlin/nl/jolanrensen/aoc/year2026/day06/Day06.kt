@file:OptIn(ExperimentalStdlibApi::class)

package nl.jolanrensen.aoc.year2026.day06

import kodvent.graph.bfs
import kodvent.grid.Grid
import kodvent.grid.MutableGrid
import kodvent.grid.Position
import kodvent.grid.map
import nl.jolanrensen.aoc.Aoc
import org.jetbrains.kotlinx.multik.api.linalg.solve
import org.jetbrains.kotlinx.multik.api.mk
import org.jetbrains.kotlinx.multik.api.ndarray
import org.jetbrains.kotlinx.multik.ndarray.data.D1
import org.jetbrains.kotlinx.multik.ndarray.data.NDArray
import org.jetbrains.kotlinx.multik.ndarray.data.get
import kotlin.math.roundToInt

typealias ID = Int

/**
 * @param from smallest ID
 * @param to largest ID
 */
data class Connection private constructor(val from: ID, val to: ID) {
    companion object {
        operator fun invoke(x: ID, y: ID): Connection =
            Connection(
                from = minOf(x, y),
                to = maxOf(x, y),
            )
    }

    operator fun contains(id: ID) = id == from || id == to
}

open class LightGrid(val connections: Set<Connection>, val lights: Set<ID>, val neighbors: Map<ID, Set<ID>>) {

    companion object {
        operator fun invoke(connections: Set<Connection>): LightGrid {
            val lights = mutableSetOf<ID>()
            val neighbors = mutableMapOf<ID, MutableSet<ID>>()
            for ((from, to) in connections) {
                lights += from
                lights += to

                neighbors.getOrPut(from) { mutableSetOf() } += to
                neighbors.getOrPut(to) { mutableSetOf() } += from
            }
            return LightGrid(connections, lights, neighbors)
        }
    }

    override fun toString(): String = "Grid(connections=$connections, lights=$lights, neighbors=$neighbors)"
}

// pt2
data class Coordinate(val x: Int, val y: Int) {
    override fun toString(): String = "$x,$y"
}

infix fun Int.to(other: Int) = Coordinate(this, other)

class LightGridWithCoordinates(lightGrid: LightGrid, val knownCoordinates: Map<ID, Coordinate>, val requestedId: ID) :
    LightGrid(lightGrid.connections, lightGrid.lights, lightGrid.neighbors)

object Day06 : Aoc<LightGrid>(year = 2026, day = 6) {
    override fun parseInputData(input: String): LightGrid =
        input.trim()
            .lines()
            .flatMap {
                val (source, others) = it.split('-')
                val targets = others.split(',')
                targets.map { target -> Connection(source.toInt(), target.toInt()) }
            }
            .toSet()
            .let(LightGrid::invoke)

    override fun part1Solution(input: LightGrid): String {
        val lightConnectionCount = input.lights.associateWith { light ->
            input.connections.count { light in it }
        }

        val corners = lightConnectionCount.filterValues { it == 2 }.keys
        val middles = lightConnectionCount.filterValues { it == 4 }.keys

        val middlesDistancesToOthers = middles.associateWith {
            bfs(it) { input.neighbors[it]!! }
        }

        // The middle is the light that has the same (Manhattan) distance to all corners
        val middle = middlesDistancesToOthers.entries.first { (_, distances) ->
            corners.allEqualBy { distances[it]!! }
        }

        return middle.key.toString()
    }

    override fun part2Solution(input: LightGrid): String {
        val input = input as? LightGridWithCoordinates
            // from the part 2 description, can be overridden by passing a GridWithCoordinates
            ?: LightGridWithCoordinates(
                lightGrid = input,
                knownCoordinates = mapOf(
                    1 to Coordinate(47, 30),
                    2 to Coordinate(29, 59),
                    3 to Coordinate(56, 35),
                ),
                requestedId = 2026,
            )

        val grid = createGrid(input) // .rotatedClockwise().rotatedClockwise()
        val maxIdLength = input.lights.maxOf { it.toString().length }
        println(grid.map { it.toString().padStart(maxIdLength + 1) })

        input.knownCoordinates.forEach { (id, coordinate) ->
            val simpleCoordinate = grid.positionOf(id)
            println("$id: $simpleCoordinate, actual: $coordinate")
        }
        println("${input.requestedId}: ${grid.positionOf(input.requestedId)}, actual: ?")

        // example:
        // 1: Position(x=0, y=1), actual: 11,20
        // 2: Position(x=2, y=0), actual: 10,22
        // 3: Position(x=0, y=2), actual: 12,20
        // 7: Position(x=2, y=2), actual: should be 12,22

        // actual part 2:
        // 1: Position(x=13, y=36), actual: 47,30
        // 2: Position(x=31, y=7), actual: 29,59
        // 3: Position(x=4, y=31), actual: 56,35
        // 2026: Position(x=15, y=11), actual: ?

        val mapper = getCoordinateMapper(
            input.knownCoordinates.map { (id, coordinate) ->
                val simpleCoordinate = grid.positionOf(id)
                simpleCoordinate to coordinate
            },
        )
        return mapper(grid.positionOf(input.requestedId)).toString()
    }
}

fun getCoordinateMapper(examples: List<Pair<Position, Coordinate>>): (Position) -> Coordinate {
    val (sources, destinations) = examples.unzip()
    val sourceMatrix = mk.ndarray(
        sources.map {
            mk[it.x.toDouble(), it.y.toDouble(), 1.0]
        },
    )

    val xTargets = mk.ndarray(destinations.map { it.x.toDouble() })
    val yTargets = mk.ndarray(destinations.map { it.y.toDouble() })

    // [xFromX, xFromY, xOffset]
    val xParams = mk.linalg.solve(sourceMatrix, xTargets)

    // [yFromX, yFromY, yOffset]
    val yParams = mk.linalg.solve(sourceMatrix, yTargets)

    return { position ->
        val x = position.x.toDouble()
        val y = position.y.toDouble()
        val newX = evaluateAffine(xParams, x, y)
        val newY = evaluateAffine(yParams, x, y)
        Coordinate(newX.roundToInt(), newY.roundToInt())
    }
}

private fun evaluateAffine(params: NDArray<Double, D1>, x: Double, y: Double): Double =
    params[0] * x + params[1] * y + params[2]

private fun createGrid(input: LightGridWithCoordinates): Grid<ID> {
    val lightConnectionCount = input.lights.associateWith { light ->
        input.connections.count { light in it }
    }
    val corners = lightConnectionCount.filterValues { it == 2 }.keys
    val sides = lightConnectionCount.filterValues { it == 3 }.keys

    val manhattanDistances = input.lights.associateWith {
        bfs(it) { input.neighbors[it]!! }
    }

    // let's build a grid without known first
    val topLeft = corners.first()
    val bottomRight = corners.maxBy { manhattanDistances[it]!![topLeft]!! }
    // pick the other two at random
    val (bottomLeft, topRight) = corners.filter { it != topLeft && it != bottomRight }

    val width = manhattanDistances[topLeft]!![topRight]!! + 1
    val height = manhattanDistances[topLeft]!![bottomLeft]!! + 1

    val simpleGrid = MutableGrid<ID>(width, height) { 0 }

    // top corners
    simpleGrid[0, 0] = topLeft
    simpleGrid[width - 1, 0] = topRight

    // top side
    val topSides = sides.filter {
        manhattanDistances[it]!![topLeft]!! + manhattanDistances[it]!![topRight]!! == width - 1
    }.sortedBy { manhattanDistances[it]!![topLeft]!! }
    topSides.forEachIndexed { index, id ->
        simpleGrid[index + 1, 0] = id
    }

    // rest
    val otherIDs = input.lights.toMutableSet()
    otherIDs -= topLeft
    otherIDs -= topRight
    otherIDs -= topSides.toSet()
    for (y in 1..<height) {
        for (x in 0..<width) {
            val idAbove = simpleGrid[x, y - 1]
            val idToPlace = input.neighbors[idAbove]!!.single { it in otherIDs }
            simpleGrid[x, y] = idToPlace
            otherIDs -= idToPlace
        }
    }
    return simpleGrid
}

suspend fun main(): Unit =
    with(Day06) {
//        awaitUnlocked()
//        openInBrowser()
//        println(runPart1Solution())

        runPart2Solution()
    }
