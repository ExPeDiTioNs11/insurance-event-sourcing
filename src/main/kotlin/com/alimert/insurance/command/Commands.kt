package com.alimert.insurance.command

/** Commands express intent to change state. They are the only way in. */
data class PurchasePolicy(
    val holderName: String,
    val plan: String,
    val monthlyPremium: Double,
    val coverageLimit: Double,
)

data class SubmitClaim(
    val policyId: String,
    val amount: Double,
    val description: String,
)

data class ApproveClaim(
    val claimId: String,
    val approvedAmount: Double,
)

data class RejectClaim(
    val claimId: String,
    val reason: String,
)
