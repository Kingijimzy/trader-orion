package com.orion.trader.data

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant
import org.json.JSONArray
import org.json.JSONObject

/** Minimal blocking HTTP adapter. Call only from Dispatchers.IO; no credentials or trading endpoints. */
class HttpOrionRepository(private val baseUrl: String, private val timeoutMs: Int = 5_000) : OrionRepository {
    init { require(baseUrl.startsWith("http://") || baseUrl.startsWith("https://")) }

    private fun request(path: String, method: String = "GET", body: String? = null): JSONObject {
        val connection = (URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection)
        connection.requestMethod = method
        connection.connectTimeout = timeoutMs
        connection.readTimeout = timeoutMs
        connection.setRequestProperty("Accept", "application/json")
        if (body != null) {
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw OrionApiException(code, text.take(512))
            return JSONObject(text)
        } catch (e: OrionApiException) { throw e }
        catch (e: Exception) { throw OrionApiException(null, e.message ?: "Network unavailable", e) }
        finally { connection.disconnect() }
    }

    override suspend fun health(): HealthDto {
        val j = request("/api/v1/health")
        return HealthDto(j.getString("status"), j.getString("service"), j.getString("api_version"))
    }

    override suspend fun candles(symbol: String, interval: String, limit: Int): MarketResponseDto {
        require(limit in 1..100)
        val s = URLEncoder.encode(symbol, "UTF-8")
        val i = URLEncoder.encode(interval, "UTF-8")
        val j = request("/api/v1/markets/$s/candles?interval=$i&limit=$limit")
        val a = j.getJSONArray("data")
        val rows = (0 until a.length()).map { a.getJSONObject(it).toCandle() }
        return MarketResponseDto(rows, j.getString("source"), j.getBoolean("is_live"))
    }

    override suspend fun proposeSmc(symbol: String, interval: String): ProposalDto {
        val s = URLEncoder.encode(symbol, "UTF-8")
        val i = URLEncoder.encode(interval, "UTF-8")
        val j = request("/api/v1/strategies/smc/proposals?symbol=$s&interval=$i", "POST")
        return j.toProposal()
    }

    override suspend fun evaluateRisk(proposal: ProposalDto, dataIsFresh: Boolean): RiskDecisionDto {
        val encoded = JSONObject().apply {
            put("proposal_id", proposal.proposal_id); put("strategy_id", proposal.strategy_id)
            put("strategy_version", proposal.strategy_version); put("venue", proposal.venue)
            put("symbol", proposal.symbol); put("timeframe", proposal.timeframe)
            put("direction", proposal.direction); put("structure_tags", JSONArray(proposal.structure_tags))
            put("rationale", proposal.rationale); put("entry_zone", JSONObject.NULL)
            put("invalidation", JSONObject.NULL); put("target_zones", JSONArray())
            put("created_at", Instant.now().toString()); put("execution", "none")
        }.toString()
        val j = request("/api/v1/risk/evaluate?data_is_fresh=$dataIsFresh", "POST", encoded)
        val reasons = j.getJSONArray("veto_reasons")
        return RiskDecisionDto(j.getBoolean("allowed_for_paper"), (0 until reasons.length()).map { reasons.getString(it) }, j.getBoolean("live_execution_allowed"))
    }

    private fun JSONObject.toCandle() = CandleDto(
        getString("venue"), getString("symbol"), getString("interval"), Instant.parse(getString("timestamp")),
        getDouble("open"), getDouble("high"), getDouble("low"), getDouble("close"), getDouble("volume"), getString("source")
    )
    private fun JSONObject.toProposal(): ProposalDto {
        val tags = getJSONArray("structure_tags")
        return ProposalDto(getString("proposal_id"), getString("strategy_id"), getString("strategy_version"), getString("venue"), getString("symbol"), getString("timeframe"), getString("direction"), (0 until tags.length()).map { tags.getString(it) }, getString("rationale"), getString("execution"))
    }
}

class OrionApiException(val httpStatus: Int?, message: String, cause: Throwable? = null) : Exception(message, cause)
