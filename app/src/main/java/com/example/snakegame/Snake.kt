package com.example.snakegame

import kotlin.random.Random

class Snake(private val random: Random = Random.Default) {
    companion object { const val SIZE = 20 }

    val body = mutableListOf<Pair<Int, Int>>()
    var direction = Direction.RIGHT
        private set
    private var nextDirection = Direction.RIGHT
    private var turnQueued = false
    var food: Pair<Int, Int>? = null
        private set
    var score = 0
        private set
    var gameOver = false
        private set
    var gameWin = false
        private set

    init { reset() }

    fun reset() {
        body.clear()
        body.addAll(listOf(10 to 10, 9 to 10, 8 to 10))
        direction = Direction.RIGHT
        nextDirection = direction
        turnQueued = false
        score = 0
        gameOver = false
        gameWin = false
        spawnFood()
    }

    fun turn(newDirection: Direction) {
        if (!turnQueued && newDirection != direction && newDirection != direction.opposite()) {
            nextDirection = newDirection
            turnQueued = true
        }
    }

    fun update() {
        if (gameOver || gameWin) return
        direction = nextDirection
        turnQueued = false
        val (x, y) = body.first()
        val head = when (direction) {
            Direction.UP -> x to y - 1
            Direction.DOWN -> x to y + 1
            Direction.LEFT -> x - 1 to y
            Direction.RIGHT -> x + 1 to y
        }
        val grows = head == food
        // Без яблока хвост уйдёт с текущей клетки в тот же ход.
        val checkedSegments = if (grows) body.size else body.size - 1
        if (head.first !in 0 until SIZE || head.second !in 0 until SIZE ||
            (0 until checkedSegments).any { body[it] == head }) {
            gameOver = true
            return
        }
        body.add(0, head)
        if (grows) {
            score++
            spawnFood()
        } else {
            body.removeAt(body.lastIndex)
        }
    }

    private fun spawnFood() {
        val free = mutableListOf<Pair<Int, Int>>()
        for (y in 0 until SIZE) {
            for (x in 0 until SIZE) {
                val cell = x to y
                if (cell !in body) free.add(cell)
            }
        }
        food = if (free.isEmpty()) null else free[random.nextInt(free.size)]
        gameWin = food == null
    }
}
