package io.horizontalsystems.marketkit.storage

import io.horizontalsystems.marketkit.models.CoinPrice

class CoinPriceStorage(marketDatabase: MarketDatabase) {
    private val coinPriceDao = marketDatabase.coinPriceDao()

    companion object {
        // Leave headroom for currencyCode (and similar) bind parameters.
        private const val SQLITE_MAX_VARIABLE_NUMBER = 999
        private const val COIN_UID_CHUNK = SQLITE_MAX_VARIABLE_NUMBER - 1
    }

    fun coinPrice(coinUid: String, currencyCode: String): CoinPrice? {
        return coinPriceDao.getCoinPrice(coinUid, currencyCode)
    }

    fun coinPrices(coinUids: List<String>, currencyCode: String): List<CoinPrice> {
        if (coinUids.isEmpty()) return emptyList()
        return coinUids.chunked(COIN_UID_CHUNK).flatMap { chunk ->
            coinPriceDao.getCoinPrices(chunk, currencyCode)
        }
    }

    fun coinPricesSortedByTimestamp(coinUids: List<String>, currencyCode: String): List<CoinPrice> {
        if (coinUids.isEmpty()) return emptyList()
        // Preserve overall timestamp order after chunked queries.
        return coinUids.chunked(COIN_UID_CHUNK).flatMap { chunk ->
            coinPriceDao.getCoinPricesSortedByTimestamp(chunk, currencyCode)
        }.sortedBy { it.timestamp }
    }

    fun save(coinPrices: List<CoinPrice>) {
        coinPriceDao.insert(coinPrices)
    }

    fun delete(coinUid: String) {
        coinPriceDao.delete(coinUid)
    }
}
