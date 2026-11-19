package bluesea.aquautils.common

import ant.puzzlesolver.LightsOutSolver
import ant.puzzlesolver.NPuzzleSolver
import ant.puzzlesolver.PipesPuzzleSolver
import net.kyori.adventure.text.Component

object PuzzleSolverUtil {
    private val container5x5Indexes = genContainerIndexes(2, 5)
    private val container4x4Indexes = genContainerIndexes(11, 4)

    fun genContainerIndexes(startIndex: Int, boardSize: Int): List<List<Int>> {
        val indexes = arrayListOf<List<Int>>()
        var i = startIndex
        repeat(boardSize) {
            indexes.add((i..i + boardSize).toList())
            i += 9
        }
        return indexes.toList()
    }

    fun map5x5ToContainerIndex(lines: Int, index: Int): Int {
        return container5x5Indexes[lines][index]
    }

    fun map4x4ToContainerIndex(lines: Int, index: Int): Int {
        return container4x4Indexes[lines][index]
    }

    enum class Type {
        UNDETERMINE,
        PUZZLE,
        NETWALK,
        LIGHT
    }

    fun checkType(string: String): Type {
        try {
            Integer.parseInt(string)
            return Type.PUZZLE
        } catch (_: NumberFormatException) {
            return when (string) {
                "single0", "single1", "single2", "single3",
                "corner0", "corner1", "corner2", "corner3",
                "straight0", "straight1",
                "t0", "t1", "t2", "t3" -> Type.NETWALK
                "red", "green" -> Type.LIGHT
                else -> Type.UNDETERMINE
            }
        }
    }

    fun getBoardSize(type: Type): Int {
        return when (type) {
            Type.PUZZLE -> 4
            Type.NETWALK, Type.LIGHT -> 5
            else -> 0
        }
    }

    fun convertValue(type: Type, value: String): Int {
        return when (type) {
            Type.PUZZLE -> {
                val value = Integer.parseInt(value)
                if (value == 16) {
                    return 0
                }
                value
            }
            Type.NETWALK -> {
                when (value) {
                    "single0" -> 8
                    "single1" -> 4
                    "single2" -> 2
                    "single3" -> 1
                    "corner0" -> 12
                    "corner1" -> 6
                    "corner2" -> 3
                    "corner3" -> 9
                    "straight0" -> 10
                    "straight1" -> 5
                    "t0" -> 14
                    "t1" -> 7
                    "t2" -> 11
                    "t3" -> 13
                    else -> -1
                }
            }
            Type.LIGHT -> {
                when (value) {
                    "green" -> 0
                    "red" -> 1
                    else -> -1
                }
            }
            Type.UNDETERMINE -> -1
        }
    }

    fun rotateClockwise(pipe: Int): Int {
        val lastBit = pipe and 1
        return (pipe shr 1) or (lastBit shl 3)
    }

    fun solve(type: Type, board: List<List<Int>>, extraData: Any?, feedback: (Component) -> Unit, click: (Int) -> Unit) {
        when (type) {
            Type.PUZZLE -> {
                @Suppress("UNCHECKED_CAST")
                var point = extraData as Pair<Int, Int>

                val nPuzzleSolver = NPuzzleSolver()
                val solution = nPuzzleSolver.solve(board)
                try {
                    solution?.forEach {
                        val move = when (it) {
                            0 -> Pair(-1, 0)
                            1 -> Pair(0, 1)
                            2 -> Pair(1, 0)
                            3 -> Pair(0, -1)
                            else -> Pair(0, 0)
                        }
                        point = Pair(point.first + move.first, point.second + move.second)
                        click.invoke(map4x4ToContainerIndex(point.first, point.second))
                    }
                } catch (_: IllegalArgumentException) {
                    feedback.invoke(Component.text("此題目無解"))
                }
            }
            Type.NETWALK -> {
                val pipesPuzzleSolver = PipesPuzzleSolver(5, 5)
                try {
                    val solution = pipesPuzzleSolver.solve(board)
                    solution.forEachIndexed { lines, line ->
                        line.forEachIndexed { index, result ->
                            var pipe = board[lines][index]
                            while (pipe != result) {
                                pipe = rotateClockwise(pipe)
                                click.invoke(map5x5ToContainerIndex(lines, index))
                            }
                        }
                    }
                } catch (_: IllegalArgumentException) {
                    feedback.invoke(Component.text("此題目無解"))
                }
            }
            Type.LIGHT -> {
                val lightsOutSolver = LightsOutSolver(5)
                try {
                    val solution = lightsOutSolver.solve(board.map { line -> line.map { it == 1 } })
                    solution.forEachIndexed { lines, line ->
                        line.forEachIndexed { index, value ->
                            if (value) {
                                click.invoke(map5x5ToContainerIndex(lines, index))
                            }
                        }
                    }
                } catch (_: IllegalArgumentException) {
                    feedback.invoke(Component.text("此題目無解"))
                }
            }
            Type.UNDETERMINE -> {}
        }
    }

    class PuzzleData(val type: Type, val board: List<List<Int>>, val extraData: Any?) {
        fun solve(feedback: (Component) -> Unit, click: (Int) -> Unit) {
            solve(type, board, extraData, feedback, click)
        }
    }

    class PuzzleSolver(val type: Type, val executor: Thread)
}
