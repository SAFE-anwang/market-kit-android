package io.horizontalsystems.marketkit

import io.horizontalsystems.marketkit.SafeExtend.isSafe4Coin
import io.horizontalsystems.marketkit.SafeExtend.isSafeCoin
import io.horizontalsystems.marketkit.models.Coin

object SafeExtend {

    @Volatile
    var isSafe4TestNet: Boolean = false

    const val SAFE_ERC_COIN_UID = "ethereum|eip20:0xee9c1ea4dcf0aaf4ff2d78b6ff83aa69797b65eb"
    const val SAFE_MATIC_COIN_UID = "polygon-pos|eip20:0xb7dd19490951339fe65e341df6ec5f7f93ff2779"
    const val SAFE_BEP20_COIN_UID = "binance-smart-chain|eip20:0x4d7fa587ec8e50bd0e9cd837cb4da796f47218a1"

    const val SAFE4_ERC_COIN_UID = "ethereum|eip20:0x96f59c9d155d598d4f895f07dd6991ccb5fa7dc7"
    const val SAFE4_MATIC_COIN_UID = "polygon-pos|eip20:0xe0d3ff9b473976855b2242a1a022ac66f980ce50"
    const val SAFE4_BEP20_COIN_UID = "binance-smart-chain|eip20:0x3a5557ad6fa16699dd56fd0e418c70c83e42240a"

    const val SAFE4_CUSTOM_PRFIX = "custom-safe4-coin"

    val deployCoinHash = HashMap<String, String>()

    fun Coin.isSafeCoin(): Boolean{
        return this.uid == "safe-coin" || this.uid == "safe4-coin" || this.uid == "Safe4USDT" || this.uid == "custom-safe4-coin"
                || this.uid == SAFE4_ERC_COIN_UID
                || this.uid == SAFE4_MATIC_COIN_UID
                || this.uid == SAFE4_BEP20_COIN_UID
    }

    fun String?.isSafeCoin(): Boolean {
        return this == "safe-coin" || this == "safe4-coin"  || this == "Safe4USDT" || this?.startsWith("custom-safe4-coin") == true
                || this == SAFE4_ERC_COIN_UID
                || this == SAFE4_MATIC_COIN_UID
                || this == SAFE4_BEP20_COIN_UID
    }

    fun String?.isSafe4Coin(): Boolean {
        return this == "safe-coin" || this == "safe4-coin" || this == "Safe4USDT"
    }

    fun String?.isSafe3Coin(): Boolean {
        return this == "safe-coin"
    }

    fun String?.isSafeFourCoin(): Boolean {
        return this == "safe4-coin" || this == "Safe4USDT"
    }

    fun String.isSafeFourCustomCoin(): Boolean {
        return this.startsWith("custom-safe4-coin|eip20")
    }

    fun String?.isSafeIcon(): Boolean {
        // Only the known SAFE / SAFE4 CDN placeholders — never match real SRC20 logos
        // (file://, anwang.com static_assets, or CDN URLs that merely contain "custom-safe4-coin").
        return this?.endsWith("safe-coin@3x.png") == true
                || this?.endsWith("safe4-coin@3x.png") == true
                || this?.contains("0x96f59c9d155d598d4f895f07dd6991ccb5fa7dc7", true) == true
                || this?.contains("0x3a5557ad6fa16699dd56fd0e418c70c83e42240a", true) == true
                || this?.contains("0xe0d3ff9b473976855b2242a1a022ac66f980ce50", true) == true
    }

    fun Coin.isSafeFour(): Boolean {
        return this.uid == "safe4-coin" || this.uid == "custom-safe4-coin" || this.uid == "Safe4USDT"
    }

    /** Mainnet Safe4-USDT (safe4.anwang.com). */
    const val SAFE4_USDT_ADDRESS = "0x9c1246a4bb3c57303587e594a82632c3171662c9"

    /** Testnet Safe4-USDT (safe4testnet.anwang.com). */
    const val SAFE4_USDT_TESTNET_ADDRESS = "0x5a9187804ae46c9809696a9c64c7d3d42307fef3"

    /**
     * Official SAFE SRC20 / WSAFE on Safe4 (native wrapper).
     * Always lives under coin uid `safe4-coin` — never as a custom-safe4-coin row.
     */
    const val SAFE4_WSAFE_ADDRESS = "0x0000000000000000000000000000000000001101"

    val currentSafe4UsdtAddress: String
        get() = if (isSafe4TestNet) SAFE4_USDT_TESTNET_ADDRESS else SAFE4_USDT_ADDRESS

    fun isSafeUsdt(contract: String?): Boolean {
        if (contract == null) return false
        return contract.equals(SAFE4_USDT_ADDRESS, ignoreCase = true)
                || contract.equals(SAFE4_USDT_TESTNET_ADDRESS, ignoreCase = true)
    }

    fun isSafeWsafe(contract: String?): Boolean {
        if (contract == null) return false
        return contract.equals(SAFE4_WSAFE_ADDRESS, ignoreCase = true)
    }

    fun getCoinCode(code: String, contract: String? = null): String {
        return if (isSafeUsdt(contract)) "USDT" else code
    }

    fun getCoinName(code: String, contract: String? = null): String {
        return if (isSafeUsdt(contract)) "Safe4USDT" else code
    }
}