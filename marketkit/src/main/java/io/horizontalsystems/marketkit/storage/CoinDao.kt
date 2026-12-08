package io.horizontalsystems.marketkit.storage

import androidx.room.*
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import io.horizontalsystems.marketkit.models.*

@Dao
interface CoinDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(coin: Coin)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(blockchainEntity: BlockchainEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(tokenEntity: TokenEntity)

    @Query("SELECT * FROM Coin WHERE uid = :uid LIMIT 1")
    fun getCoin(uid: String): Coin?

    @Query("SELECT * FROM Coin WHERE uid IN (:uids)")
    fun getCoins(uids: List<String>): List<Coin>

    @Query("SELECT * FROM Coin")
    fun getAllCoins(): List<Coin>

    @Transaction
    @RawQuery
    fun getFullCoins(query: SupportSQLiteQuery): List<FullCoinWrapper>

    @Transaction
    @Query("SELECT * FROM Coin WHERE uid = :uid LIMIT 1")
    fun getFullCoin(uid: String): FullCoinWrapper?

    @Transaction
    @Query("SELECT * FROM Coin WHERE uid IN (:uids)")
    fun getFullCoins(uids: List<String>): List<FullCoinWrapper>

    @Query("SELECT * FROM Coin WHERE code IN (:coinCodes)")
    fun getFullCoinsByCoinCodes(coinCodes: List<String>): List<FullCoinWrapper>

    @Transaction
    @Query("SELECT * FROM TokenEntity WHERE blockchainUid = :type and coinUid IN (:uids)")
    fun getTokenEntity(uids: List<String>, type: String): List<TokenEntity>

    @Transaction
    @RawQuery
    fun getToken(query: SupportSQLiteQuery): TokenWrapper?

    @Transaction
    @RawQuery
    fun getTokens(filter: SimpleSQLiteQuery): List<TokenWrapper>

    @Query("SELECT * FROM BlockchainEntity WHERE uid = :uid LIMIT 1")
    fun getBlockchain(uid: String): BlockchainEntity?

    @Query("SELECT * FROM BlockchainEntity WHERE uid IN (:uids)")
    fun getBlockchains(uids: List<String>): List<BlockchainEntity>

    @Query("SELECT * FROM BlockchainEntity")
    fun getAllBlockchains(): List<BlockchainEntity>

    @Query("DELETE FROM Coin")
    fun deleteAllCoins()

    @Query("DELETE FROM BlockchainEntity")
    fun deleteAllBlockchains()

    @Query("DELETE FROM TokenEntity")
    fun deleteAllTokens()

    @Query("DELETE FROM TokenEntity WHERE coinUid =:coinUid AND reference =:reference")
    fun removeToken(coinUid: String, reference: String)

    @Query("DELETE FROM TokenEntity WHERE coinUid = :coinUid")
    fun deleteTokensByCoinUid(coinUid: String)

    /** Drop TokenEntity rows whose coin / blockchain was removed without CASCADE. */
    @Query("DELETE FROM TokenEntity WHERE coinUid NOT IN (SELECT uid FROM Coin)")
    fun deleteOrphanTokensMissingCoin()

    @Query("DELETE FROM TokenEntity WHERE blockchainUid NOT IN (SELECT uid FROM BlockchainEntity)")
    fun deleteOrphanTokensMissingBlockchain()

    data class FullCoinWrapper(
        @Embedded
        val coin: Coin,

        @Relation(
            entity = TokenEntity::class,
            parentColumn = "uid",
            entityColumn = "coinUid"
        )
        val tokens: List<TokenEntityWrapper>
    ) {

        val fullCoin: FullCoin
        get() = FullCoin(
            coin,
            tokens.mapNotNull { it.tokenOrNull(coin) }
        )

    }

    data class TokenEntityWrapper(
        @Embedded
        val tokenEntity: TokenEntity,

        // Nullable: Room returns null when blockchainUid has no matching row (orphans).
        @Relation(
            parentColumn = "blockchainUid",
            entityColumn = "uid"
        )
        val blockchainEntity: BlockchainEntity?
    ) {

        fun tokenOrNull(coin: Coin): Token? {
            val blockchainEntity = blockchainEntity ?: return null
            val tokenType = if (tokenEntity.decimals != null) {
                TokenType.fromType(
                    tokenEntity.type,
                    tokenEntity.reference
                )
            } else {
                TokenType.Unsupported(
                    tokenEntity.type,
                    tokenEntity.reference
                )
            }

            return Token(
                coin,
                blockchainEntity.blockchain,
                tokenType,
                tokenEntity.decimals ?: 0
            )
        }

    }

    data class TokenWrapper(
        @Embedded
        val tokenEntity: TokenEntity,

        // Nullable: orphan TokenEntity rows (coin deleted, FK not enforced) must not crash Room.
        @Relation(
            parentColumn = "coinUid",
            entityColumn = "uid"
        )
        val coin: Coin?,

        @Relation(
            parentColumn = "blockchainUid",
            entityColumn = "uid"
        )
        val blockchainEntity: BlockchainEntity?,
    ) {

        val token: Token?
            get() {
                val coin = coin ?: return null
                val blockchainEntity = blockchainEntity ?: return null
                return TokenEntityWrapper(tokenEntity, blockchainEntity).tokenOrNull(coin)
            }

    }

    @Query("DELETE FROM Coin WHERE uid = :coinUid")
    fun deleteCoin(coinUid: String)
}
