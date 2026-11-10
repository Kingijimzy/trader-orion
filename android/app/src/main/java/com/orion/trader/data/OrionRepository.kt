package com.orion.trader.data

import java.time.Instant

data class HealthDto(val status: String, val service: String, val api_version: String)
data class CandleDto(
    val venue: String, val symbol: String, val interval: String, val timestamp: Instant,
    val open: Double, val high: Double, val low: Double, val close: Double,
    val volume: Double, val source: String
)
data class MarketResponseDto(val data: List<CandleDto>, val source: String, val is_live: Boolean)
data class ProposalDto(
    val proposal_id: String, val strategy_id: String, val strategy_version: String,
    val venue: String, val symbol: String, val timeframe: String, val direction: String,
    val structure_tags: List<String>, val rationale: String,
    val execution: String = "none"
)
data class RiskDecisionDto(val allowed_for_paper: Boolean, val veto_reasons: List<String>, val live_execution_allowed: Boolean)

/** Repository boundary used by Compose state holders. Nothing here fabricates or labels sample data as live. */
interface OrionRepository {
    suspend fun health(): HealthDto
    suspend fun candles(symbol: String, interval: String, limit: Int): MarketResponseDto
    suspend fun proposeSmc(symbol: String, interval: String): ProposalDto
    suspend fun evaluateRisk(proposal: ProposalDto, dataIsFresh: Boolean): RiskDecisionDto
}

/** Explicit disconnected state; demo fixtures belong only in preview/test sources. */
class UnavailableOrionRepository : OrionRepository {
    private fun unavailable(): Nothing = throw IllegalStateException("Orion backend is not connected")
    override suspend fun health(): HealthDto = unavailable()
    override suspend fun candles(symbol: String, interval: String, limit: Int): MarketResponseDto = unavailable()
    override suspend fun proposeSmc(symbol: String, interval: String): ProposalDto = unavailable()
    override suspend fun evaluateRisk(proposal: ProposalDto, dataIsFresh: Boolean): RiskDecisionDto = unavailable()
}
