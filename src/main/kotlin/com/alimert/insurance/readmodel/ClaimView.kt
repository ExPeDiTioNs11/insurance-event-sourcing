package com.alimert.insurance.readmodel

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "claim_view")
class ClaimView(
    @Id
    val id: String,
    val policyId: String,
    val amount: Double,
    val description: String,
    var status: String = "SUBMITTED",
    var approvedAmount: Double? = null,
    var decisionReason: String? = null,
)
