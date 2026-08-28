package com.example.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GameEngineTest {
    @Test
    fun testInitialState() {
        val engine = KnightTourEngine(8)
        assertEquals(1, engine.getPaths().size)
        assertEquals(0, engine.getPaths()[0].size)
    }

    @Test
    fun testFirstMove() {
        val engine = KnightTourEngine(8)
        assertTrue(engine.moveKnight(0, 0))
        assertEquals(1, engine.getPaths()[0].size)
        assertEquals(Position(0, 0), engine.getPaths()[0][0])
    }

    @Test
    fun testInvalidKnightMove() {
        val engine = KnightTourEngine(8)
        engine.moveKnight(0, 0)
        // Not an L-move
        val moved = engine.moveKnight(1, 1)
        assertTrue(!moved)
    }

    @Test
    fun testValidKnightMove() {
        val engine = KnightTourEngine(8)
        engine.moveKnight(0, 0)
        // Valid L-move to 1, 2 or 2, 1
        assertTrue(engine.moveKnight(1, 2))
        assertEquals(2, engine.getPaths()[0].size)
    }
}
