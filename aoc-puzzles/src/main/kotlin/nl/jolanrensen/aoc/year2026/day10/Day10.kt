package nl.jolanrensen.aoc.year2026.day10

import kodvent.graph.bfs
import kodvent.grid.Direction
import kodvent.grid.Grid
import kodvent.grid.Position
import kodvent.grid.map
import kodvent.grid.mapIndexed
import kodvent.grid.toGrid
import nl.jolanrensen.aoc.Aoc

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

fun Region.toPrintableString() = map { it.char }

object Day10 : Aoc<List<Region>>(year = 2026, day = 10) {
    override fun parseInputData(input: String): List<Region> =
        input.trim()
            .split("\n\n")
            .map { it.lines().toGrid { Tile.fromChar(it) } }

    override fun part1Solution(input: List<Region>): String =
        input.map { it.totalDistanceFromRobotsToShelters() }
            .reduce(Long::times)
            .toString()

    override fun part2Solution(input: List<Region>): String {
        TODO("Not yet implemented")
    }
}

fun Region.totalDistanceFromRobotsToShelters(): Long =
    positionsOf(Tile.ROBOT).sumOf {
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

suspend fun main(): Unit =
    with(Day10) {
//        println(runPart1Solution())
    }
