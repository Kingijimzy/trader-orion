package com.orion.trader.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class OrionRepositoryTest {
    @Test fun disconnectedRepositoryFailsExplicitlyRatherThanReturningFakeData() {
        val repo = UnavailableOrionRepository()
        val error = assertThrows(IllegalStateException::class.java) {
            runBlocking { repo.candles("BTCUSDT", "4h", 5) }
        }
        assertEquals("Orion backend is not connected", error.message)
    }

    @Test fun proposalContractDefaultsToNoExecution() {
        val proposal = ProposalDto("p", "smc", "0.1", "fixture", "BTCUSDT", "4h", "neutral", emptyList(), "No setup")
        assertEquals("none", proposal.execution)
    }

    @Test fun liveTradingMustRemainOffInRiskContract() {
        val risk = RiskDecisionDto(false, listOf("stale"), false)
        assertFalse(risk.live_execution_allowed)
    }
}
