package com.houseofrafa.cashizard.domain.repository

import com.houseofrafa.cashizard.domain.model.NewWallet
import com.houseofrafa.cashizard.domain.model.UpdateWallet
import com.houseofrafa.cashizard.domain.model.Wallet

interface WalletRepository {
    /** Non-archived wallets of a space with computed balances (wallet_balances view). */
    suspend fun getWallets(spaceId: String, includeArchived: Boolean = false): List<Wallet>

    /**
     * Wallets by id, across every space the user can read. Ids the user cannot
     * see (a transfer's far side in someone else's space) are simply absent.
     */
    suspend fun getWalletsByIds(ids: List<String>): List<Wallet>

    suspend fun createWallet(command: NewWallet): Wallet

    suspend fun updateWallet(command: UpdateWallet): Wallet

    suspend fun setArchived(walletId: String, archived: Boolean)
}
