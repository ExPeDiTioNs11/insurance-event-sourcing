package com.alimert.insurance.query

import com.alimert.insurance.eventstore.EventEntity
import com.alimert.insurance.eventstore.EventStore
import com.alimert.insurance.readmodel.ClaimView
import com.alimert.insurance.readmodel.ClaimViewRepository
import com.alimert.insurance.readmodel.PolicyView
import com.alimert.insurance.readmodel.PolicyViewRepository
import org.springframework.stereotype.Service

/**
 * Read side. Every query is served from the projected read models, never by
 * replaying the event log — except [policyEvents], which deliberately exposes
 * the raw audit trail.
 */
@Service
class PolicyQueryService(
    private val policyViews: PolicyViewRepository,
    private val claimViews: ClaimViewRepository,
    private val eventStore: EventStore,
) {
    fun policy(id: String): PolicyView? = policyViews.findById(id).orElse(null)

    fun policies(): List<PolicyView> = policyViews.findAll()

    fun claim(id: String): ClaimView? = claimViews.findById(id).orElse(null)

    fun claimsByPolicy(policyId: String): List<ClaimView> = claimViews.findByPolicyId(policyId)

    fun policyEvents(policyId: String): List<EventEntity> = eventStore.stream(policyId)
}
