package com.example

import com.example.games.ChessCoord
import com.example.games.ChessEngine
import com.example.games.ChessPieceType
import com.example.games.ChessSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    @Test
    fun initialBoard_hasStandard32PiecesAndLegalOpeningMoves() {
        val snap = ChessEngine.createInitialSnapshot()
        assertEquals(64, snap.board.size)
        assertEquals(32, snap.board.count { it != null })
        assertEquals(ChessSide.GOLD, snap.turn)

        // Gold pawn at (6, 4) can advance 1 or 2 squares
        val pawnMoves = ChessEngine.legalTargets(snap.board, ChessCoord(6, 4))
        assertTrue(ChessCoord(5, 4) in pawnMoves)
        assertTrue(ChessCoord(4, 4) in pawnMoves)

        // Gold knight at (7, 1) can jump to (5, 0) and (5, 2)
        val knightMoves = ChessEngine.legalTargets(snap.board, ChessCoord(7, 1))
        assertEquals(setOf(ChessCoord(5, 0), ChessCoord(5, 2)), knightMoves.toSet())
    }

    @Test
    fun applyMove_andOpponentReply_advanceTurnAndHistory() {
        val snap = ChessEngine.createInitialSnapshot()
        val afterGold = ChessEngine.applyMove(snap, ChessCoord(6, 4), ChessCoord(4, 4))
        assertNotNull(afterGold)
        assertEquals(ChessSide.OBSIDIAN, afterGold!!.turn)
        assertEquals(1, afterGold.moveHistory.size)
        assertEquals(ChessPieceType.PAWN, afterGold.board[4 * 8 + 4]?.type)

        val reply = ChessEngine.pickOpponentMove(afterGold)
        assertNotNull(reply)
        val afterObsidian = ChessEngine.applyMove(afterGold, reply!!.first, reply.second)
        assertNotNull(afterObsidian)
        assertEquals(ChessSide.GOLD, afterObsidian!!.turn)
        assertEquals(2, afterObsidian.moveHistory.size)
    }
}
