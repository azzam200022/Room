package com.example

import com.example.data.calculateGiftSplit
import org.junit.Assert.assertEquals
import org.junit.Test

class GiftSplitCalculatorTest {

    @Test
    fun defaultSplit_20_50_30_splitsCarGiftExactWithoutCoinLoss() {
        val split = calculateGiftSplit(
            totalCoins = 150L,
            adminSharePercent = 20L,
            recipientSharePercent = 50L,
            ownerSharePercent = 30L
        )
        assertEquals(30L, split.adminCoins)
        assertEquals(75L, split.recipientCoins)
        assertEquals(45L, split.ownerCoins)
        assertEquals(150L, split.adminCoins + split.recipientCoins + split.ownerCoins)
    }

    @Test
    fun oddGiftPrice_preservesExactTotalSumAcrossThreeParties() {
        val split = calculateGiftSplit(
            totalCoins = 5L,
            adminSharePercent = 20L,
            recipientSharePercent = 50L,
            ownerSharePercent = 30L
        )
        assertEquals(1L, split.adminCoins)
        assertEquals(1L, split.ownerCoins)
        assertEquals(3L, split.recipientCoins)
        assertEquals(5L, split.adminCoins + split.recipientCoins + split.ownerCoins)
    }

    @Test
    fun equalThreeWaySplit_normalizesAndKeepsTotalExact() {
        val split = calculateGiftSplit(
            totalCoins = 300L,
            adminSharePercent = 34L,
            recipientSharePercent = 33L,
            ownerSharePercent = 33L
        )
        assertEquals(102L, split.adminCoins)
        assertEquals(99L, split.ownerCoins)
        assertEquals(99L, split.recipientCoins)
        assertEquals(300L, split.adminCoins + split.recipientCoins + split.ownerCoins)
    }
}
