package com.alimert.insurance.readmodel

import com.alimert.insurance.domain.ClaimApproved
import com.alimert.insurance.domain.ClaimRejected
import com.alimert.insurance.domain.ClaimSubmitted
import com.alimert.insurance.domain.DomainEvent
import com.alimert.insurance.domain.PolicyPurchased
import org.springframework.stereotype.Service

/**
 * Builds the read models from events. In a larger system this would run
 * asynchronously off the event stream; here it is applied synchronously right
 * after the events are appended, which keeps the read side eventually (and, in
 * practice, immediately) consistent without extra infrastructure.
 */
@Service
class PolicyProjector(
    private val policyViews: PolicyViewRepository,
    private val claimViews: ClaimViewRepository,
) {

    fun project(events: List<DomainEvent>) {
        events.forEach { event ->
            when (event) {
                is PolicyPurchased -> policyViews.save(
                    PolicyView(
                        id = event.policyId,
                        holderName = event.holderName,
                        plan = event.plan,
                        monthlyPremium = event.monthlyPremium,
                        coverageLimit = event.coverageLimit,
                    ),
                )

                is ClaimSubmitted -> claimViews.save(
                    ClaimView(
                        id = event.claimId,
                        policyId = event.policyId,
                        amount = event.amount,
                        description = event.description,
                    ),
                )

                is ClaimApproved -> {
                    claimViews.findById(event.claimId).ifPresent { claim ->
                        claim.status = "APPROVED"
                        claim.approvedAmount = event.approvedAmount
                        claimViews.save(claim)
                    }
                    policyViews.findById(event.policyId).ifPresent { policy ->
                        policy.totalClaimed += event.approvedAmount
                        policyViews.save(policy)
                    }
                }

                is ClaimRejected -> claimViews.findById(event.claimId).ifPresent { claim ->
                    claim.status = "REJECTED"
                    claim.decisionReason = event.reason
                    claimViews.save(claim)
                }
            }
        }
    }
}
