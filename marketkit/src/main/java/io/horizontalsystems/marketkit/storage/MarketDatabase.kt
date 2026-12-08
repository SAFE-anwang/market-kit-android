package io.horizontalsystems.marketkit.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import io.horizontalsystems.marketkit.models.BlockchainEntity
import io.horizontalsystems.marketkit.models.Coin
import io.horizontalsystems.marketkit.models.CoinHistoricalPrice
import io.horizontalsystems.marketkit.models.CoinPrice
import io.horizontalsystems.marketkit.models.GlobalMarketInfo
import io.horizontalsystems.marketkit.models.SyncerState
import io.horizontalsystems.marketkit.models.TokenEntity
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.logging.Logger


@Database(
    entities = [
        Coin::class,
        BlockchainEntity::class,
        TokenEntity::class,
        CoinPrice::class,
        CoinHistoricalPrice::class,
        GlobalMarketInfo::class,
        SyncerState::class,
    ],
    version = 30,
    exportSchema = false
)
@TypeConverters(DatabaseTypeConverters::class)
abstract class MarketDatabase : RoomDatabase() {
    abstract fun coinDao(): CoinDao
    abstract fun coinPriceDao(): CoinPriceDao
    abstract fun coinHistoricalPriceDao(): CoinHistoricalPriceDao
    abstract fun globalMarketInfoDao(): GlobalMarketInfoDao
    abstract fun syncerStateDao(): SyncerStateDao
    abstract fun blockchainEntityDao(): BlockchainEntityDao
    abstract fun tokenEntityDao(): TokenEntityDao

    companion object {

        private val logger = Logger.getLogger("MarketDatabase")

        @Volatile
        private var INSTANCE: MarketDatabase? = null
        var application: Context? = null

        fun getInstance(context: Context): MarketDatabase {
            application = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): MarketDatabase {
            val db = Room.databaseBuilder(context, MarketDatabase::class.java, "marketKitDatabase")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        val loadedCount = loadInitialCoins(db, context)
                        logger.info("onCreate Loaded coins count: $loadedCount")
                    }

                    override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                        super.onDestructiveMigration(db)
                        val loadedCount = loadInitialCoins(db, context)
                        logger.info("onDestructiveMigration Loaded coins count: $loadedCount")
                    }
                })
//                .setQueryCallback({ sqlQuery, bindArgs ->
//                    println("SQL Query: $sqlQuery SQL Args: $bindArgs")
//                }, Executors.newSingleThreadExecutor())
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build()

            // force db creation
            db.query("select 1", null)
            db.coinDao().deleteTokensByCoinUid("0xmonero")
            db.coinDao().deleteCoin("0xmonero")
            db.coinDao().deleteTokensByCoinUid("0xcert")
            db.coinDao().deleteCoin("0xcert")
            // Heal TokenEntity rows left without Coin/Blockchain (Room @Relation crash).
            db.coinDao().deleteOrphanTokensMissingCoin()
            db.coinDao().deleteOrphanTokensMissingBlockchain()
            return db
        }

        private fun loadInitialCoins(db: SupportSQLiteDatabase, context: Context): Int {
            val inputStream = context.assets.open("initial_coins_list")
            val bufferedReader = BufferedReader(InputStreamReader(inputStream))
            var insertCount = 0

            try {
                while (bufferedReader.ready()) {
                    val insertStmt: String = bufferedReader.readLine()
                    db.execSQL(insertStmt)
                    insertCount++
                }
                logger.info("loadInitialCoins() count=$insertCount")
            } catch (error: Exception) {
                logger.severe("Error in loadInitialCoins(): ${error.message ?: error.javaClass.simpleName}")
            }

            return insertCount
        }
    }
}
