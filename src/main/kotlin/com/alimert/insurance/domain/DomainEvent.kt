package com.alimert.insurance.domain

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import java.time.Instant

/**
 * Every change to the system is captured as an immutable [DomainEvent].
 * Nothing is ever updated or deleted in place: the event log is append-only,
 * and the current state of a policy is rebuilt by replaying its events.
 *
 * The Jackson annotations let each event be (de)serialized to/from JSON while
 * preserving its concrete type, so the event store can persist a heterogeneous
 * stream and reconstruct the right class on read.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes(
    JsonSubTypes.Type(value = PolicyPurchased::class, name = "PolicyPurchased"),
    JsonSubTypes.Type(value = ClaimSubmitted::class, name = "ClaimSubmitted"),
    JsonSubTypes.Type(value = ClaimApproved::class, name = "ClaimApproved"),
    JsonSubTypes.Type(value = ClaimRejected::class, name = "ClaimRejected"),
)
sealed interface DomainEvent {
    val occurredAt: Instant
}

data class PolicyPurchased(
    val policyId: String,
    val holderName: String,
    val plan: String,
    val monthlyPremium: Double,
    val coverageLimit: Double,
    override val occurredAt: Instant,
) : DomainEvent

data class ClaimSubmitted(
    val claimId: String,
    val policyId: String,
    val amount: Double,
    val description: String,
    override val occurredAt: Instant,
) : DomainEvent

data class ClaimApproved(
    val claimId: String,
    val policyId: String,
    val approvedAmount: Double,
    override val occurredAt: Instant,
) : DomainEvent

data class ClaimRejected(
    val claimId: String,
    val policyId: String,
    val reason: String,
    override val occurredAt: Instant,
) : DomainEvent
