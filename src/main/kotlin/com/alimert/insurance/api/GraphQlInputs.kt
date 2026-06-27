package com.alimert.insurance.api

data class PurchasePolicyInput(
    val holderName: String,
    val plan: String,
    val monthlyPremium: Double,
    val coverageLimit: Double,
)

data class SubmitClaimInput(
    val policyId: String,
    val amount: Double,
    val description: String,
)

/** Flat, API-facing view of a stored event row. */
data class DomainEventDto(
    val sequence: Int,
    val type: String,
    val payload: String,
    val occurredAt: String,
)
