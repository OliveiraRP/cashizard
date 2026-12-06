package com.houseofrafa.cashizard.presentation.feature.transactions.addtransaction

import com.houseofrafa.cashizard.domain.model.Wallet

/**
 * Another space's wallets, offered as a transfer's other side — the way money
 * moves between a personal space and a shared one.
 */
data class SpaceWallets(
    val spaceId: String,
    val spaceName: String,
    val wallets: List<Wallet>,
)
