package com.alimert.insurance.readmodel

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

/**
 * Read-side projection of a policy. This is a plain, query-optimized table
 * built from the event stream — the query side never touches the event log.
 */
@Entity
@Table(name = "policy_view")
class PolicyView(
    @Id
    val id: String,
    var holderName: String,
    var plan: String,
    var monthlyPremium: Double,
    var coverageLimit: Double,
    var totalClaimed: Double = 0.0,
    var status: String = "ACTIVE",
)
