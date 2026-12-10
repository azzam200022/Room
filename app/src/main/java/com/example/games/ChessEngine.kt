package com.example.games

import kotlin.math.abs

enum class ChessSide {
    GOLD,     // Player (bottom, plays like White)
    OBSIDIAN  // Opponent (top, plays like Black)
}

enum class ChessPieceType(val symbolGold: String, val symbolObsidian: String, val value: Int, val arabicName: String) {
    KING("♔", "♚", 100, "ملك"),
    QUEEN("♕", "♛", 9, "وزير"),
    ROOK("♖", "♜", 5, "قلعة"),
    BISHOP("♗", "♝", 3, "فيل"),
    KNIGHT("♘", "♞", 3, "حصان"),
    PAWN("♙", "♟", 1, "بيدق")
}

data class ChessPiece(
    val type: ChessPieceType,
    val side: ChessSide
)

data class ChessCoord(val row: Int, val col: Int) {
    fun toAlgebraic(): String {
        val file = ('A' + col)
        val rank = (8 - row)
        return "$file$rank"
    }
}

data class ChessMove(
    val from: ChessCoord,
    val to: ChessCoord,
    val movedPiece: ChessPiece,
    val capturedPiece: ChessPiece? = null,
    val promotedToQueen: Boolean = false
) {
    fun toArabicNotation(): String {
        val captureMark = if (capturedPiece != null) " × " else " ← "
        val promo = if (promotedToQueen) " (ترقية وزير)" else ""
        return "${movedPiece.type.arabicName}: ${from.toAlgebraic()}$captureMark${to.toAlgebraic()}$promo"
    }
}

data class ChessGameSnapshot(
    val board: List<ChessPiece?>, // 64 squares (row * 8 + col)
    val turn: ChessSide,
    val moveHistory: List<ChessMove>,
    val capturedByGold: List<ChessPiece>,
    val capturedByObsidian: List<ChessPiece>,
    val lastMove: ChessMove?,
    val winner: ChessSide? = null,
    val statusMessage: String = "دورك للعب"
)

object ChessEngine {

    fun createInitialSnapshot(): ChessGameSnapshot {
        val squares = MutableList<ChessPiece?>(64) { null }
        val backRank = listOf(
            ChessPieceType.ROOK,
            ChessPieceType.KNIGHT,
            ChessPieceType.BISHOP,
            ChessPieceType.QUEEN,
            ChessPieceType.KING,
            ChessPieceType.BISHOP,
            ChessPieceType.KNIGHT,
            ChessPieceType.ROOK
        )
        for (col in 0 until 8) {
            squares[0 * 8 + col] = ChessPiece(backRank[col], ChessSide.OBSIDIAN)
            squares[1 * 8 + col] = ChessPiece(ChessPieceType.PAWN, ChessSide.OBSIDIAN)
            squares[6 * 8 + col] = ChessPiece(ChessPieceType.PAWN, ChessSide.GOLD)
            squares[7 * 8 + col] = ChessPiece(backRank[col], ChessSide.GOLD)
        }
        return ChessGameSnapshot(
            board = squares,
            turn = ChessSide.GOLD,
            moveHistory = emptyList(),
            capturedByGold = emptyList(),
            capturedByObsidian = emptyList(),
            lastMove = null,
            winner = null,
            statusMessage = "دورك للعب"
        )
    }

    fun legalTargets(board: List<ChessPiece?>, from: ChessCoord): List<ChessCoord> {
        val piece = board.getOrNull(from.row * 8 + from.col) ?: return emptyList()
        val results = mutableListOf<ChessCoord>()

        fun addIfValid(r: Int, c: Int): Boolean {
            if (r !in 0..7 || c !in 0..7) return false
            val target = board[r * 8 + c]
            return if (target == null) {
                results.add(ChessCoord(r, c))
                true // can keep sliding
            } else {
                if (target.side != piece.side) {
                    results.add(ChessCoord(r, c))
                }
                false // blocked
            }
        }

        when (piece.type) {
            ChessPieceType.PAWN -> {
                val dir = if (piece.side == ChessSide.GOLD) -1 else 1
                val startRow = if (piece.side == ChessSide.GOLD) 6 else 1
                val oneRow = from.row + dir
                if (oneRow in 0..7 && board[oneRow * 8 + from.col] == null) {
                    results.add(ChessCoord(oneRow, from.col))
                    val twoRow = from.row + dir * 2
                    if (from.row == startRow && board[twoRow * 8 + from.col] == null) {
                        results.add(ChessCoord(twoRow, from.col))
                    }
                }
                for (dc in listOf(-1, 1)) {
                    val c = from.col + dc
                    if (oneRow in 0..7 && c in 0..7) {
                        val diag = board[oneRow * 8 + c]
                        if (diag != null && diag.side != piece.side) {
                            results.add(ChessCoord(oneRow, c))
                        }
                    }
                }
            }
            ChessPieceType.KNIGHT -> {
                val jumps = listOf(
                    -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                    1 to -2, 1 to 2, 2 to -1, 2 to 1
                )
                for ((dr, dc) in jumps) {
                    addIfValid(from.row + dr, from.col + dc)
                }
            }
            ChessPieceType.BISHOP -> {
                val dirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
                for ((dr, dc) in dirs) {
                    var step = 1
                    while (addIfValid(from.row + dr * step, from.col + dc * step)) step++
                }
            }
            ChessPieceType.ROOK -> {
                val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                for ((dr, dc) in dirs) {
                    var step = 1
                    while (addIfValid(from.row + dr * step, from.col + dc * step)) step++
                }
            }
            ChessPieceType.QUEEN -> {
                val dirs = listOf(
                    -1 to -1, -1 to 1, 1 to -1, 1 to 1,
                    -1 to 0, 1 to 0, 0 to -1, 0 to 1
                )
                for ((dr, dc) in dirs) {
                    var step = 1
                    while (addIfValid(from.row + dr * step, from.col + dc * step)) step++
                }
            }
            ChessPieceType.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr != 0 || dc != 0) {
                            addIfValid(from.row + dr, from.col + dc)
                        }
                    }
                }
            }
        }
        return results
    }

    fun applyMove(
        snapshot: ChessGameSnapshot,
        from: ChessCoord,
        to: ChessCoord
    ): ChessGameSnapshot? {
        if (snapshot.winner != null) return null
        val piece = snapshot.board.getOrNull(from.row * 8 + from.col) ?: return null
        if (piece.side != snapshot.turn) return null
        if (to !in legalTargets(snapshot.board, from)) return null

        val nextBoard = snapshot.board.toMutableList()
        val captured = nextBoard[to.row * 8 + to.col]
        val shouldPromote = piece.type == ChessPieceType.PAWN &&
            ((piece.side == ChessSide.GOLD && to.row == 0) ||
                (piece.side == ChessSide.OBSIDIAN && to.row == 7))

        val placedPiece = if (shouldPromote) piece.copy(type = ChessPieceType.QUEEN) else piece
        nextBoard[from.row * 8 + from.col] = null
        nextBoard[to.row * 8 + to.col] = placedPiece

        val move = ChessMove(
            from = from,
            to = to,
            movedPiece = piece,
            capturedPiece = captured,
            promotedToQueen = shouldPromote
        )

        val nextGoldCaptured = if (captured != null && piece.side == ChessSide.GOLD) {
            snapshot.capturedByGold + captured
        } else snapshot.capturedByGold

        val nextObsidianCaptured = if (captured != null && piece.side == ChessSide.OBSIDIAN) {
            snapshot.capturedByObsidian + captured
        } else snapshot.capturedByObsidian

        val kingCaptured = captured?.type == ChessPieceType.KING
        val nextTurn = if (snapshot.turn == ChessSide.GOLD) ChessSide.OBSIDIAN else ChessSide.GOLD
        val winner = if (kingCaptured) snapshot.turn else null
        val status = when {
            winner == ChessSide.GOLD -> "كش ملك! فزت بالجولة 🏆"
            winner == ChessSide.OBSIDIAN -> "انتهت الجولة — تفوّق الخصم"
            isKingInCheck(nextBoard, nextTurn) && nextTurn == ChessSide.GOLD -> "تحذير: ملكك تحت التهديد!"
            isKingInCheck(nextBoard, nextTurn) -> "كش! دور الخصم"
            nextTurn == ChessSide.GOLD -> "دورك للعب"
            else -> "دور الخصم..."
        }

        return ChessGameSnapshot(
            board = nextBoard,
            turn = nextTurn,
            moveHistory = snapshot.moveHistory + move,
            capturedByGold = nextGoldCaptured,
            capturedByObsidian = nextObsidianCaptured,
            lastMove = move,
            winner = winner,
            statusMessage = status
        )
    }

    fun pickOpponentMove(snapshot: ChessGameSnapshot, smart: Boolean = true): Pair<ChessCoord, ChessCoord>? {
        if (snapshot.winner != null || snapshot.turn != ChessSide.OBSIDIAN) return null
        val candidates = mutableListOf<Triple<ChessCoord, ChessCoord, Int>>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = snapshot.board[r * 8 + c] ?: continue
                if (p.side != ChessSide.OBSIDIAN) continue
                val from = ChessCoord(r, c)
                for (to in legalTargets(snapshot.board, from)) {
                    val target = snapshot.board[to.row * 8 + to.col]
                    val captureScore = (target?.type?.value ?: 0) * 12
                    val centerBonus = (3 - abs(3 - to.row)) + (3 - abs(3 - to.col))
                    val advanceBonus = if (p.type == ChessPieceType.PAWN) to.row else 0
                    val score = captureScore + centerBonus * 2 + advanceBonus
                    candidates.add(Triple(from, to, score))
                }
            }
        }
        if (candidates.isEmpty()) return null
        val bestScore = candidates.maxOf { it.third }
        val pool = if (smart) {
            candidates.filter { it.third >= bestScore - 2 }
        } else {
            candidates.filter { it.third >= bestScore - 10 }.ifEmpty { candidates }
        }
        val chosen = pool.random()
        return chosen.first to chosen.second
    }

    private fun isKingInCheck(board: List<ChessPiece?>, side: ChessSide): Boolean {
        var kingPos: ChessCoord? = null
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r * 8 + c]
                if (p?.side == side && p.type == ChessPieceType.KING) {
                    kingPos = ChessCoord(r, c)
                    break
                }
            }
        }
        val target = kingPos ?: return false
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r * 8 + c] ?: continue
                if (p.side != side && target in legalTargets(board, ChessCoord(r, c))) {
                    return true
                }
            }
        }
        return false
    }
}
