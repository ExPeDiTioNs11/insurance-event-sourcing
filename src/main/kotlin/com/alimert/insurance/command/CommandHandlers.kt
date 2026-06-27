package com.alimert.insurance.command

import com.alimert.insurance.domain.ClaimApproved
import com.alimert.insurance.domain.ClaimRejected
import com.alimert.insurance.domain.ClaimSubmitted
import com.alimert.insurance.domain.PolicyAggregate
import com.alimert.insurance.domain.PolicyPurchased
import com.alimert.insurance.eventstore.EventStore
import com.alimert.insurance.readmodel.ClaimViewRepository
import com.alimert.insurance.readmodel.PolicyProjector
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

/**
 * The heart of the write side. Each handler:
 *   1. rehydrates the aggregate from its event stream,
 *   2. validates the command against the current state (invariants),
 *   3. appends the resulting event(s),
 *   4. updates the read models via the projector.
 *
 * Everything runs inside a single transaction so the event append and the
 * projection commit (or roll back) together.
 */
@Service
class CommandHandlers(
    private val eventStore: EventStore,
    private val projector: PolicyProjector,
    private val claimViews: ClaimViewRepository,
) {

    @Transactional
    fun handle(command: PurchasePolicy): String {
        require(command.coverageLimit > 0) { "coverageLimit must be positive" }
        require(command.monthlyPremium >= 0) { "monthlyPremium cannot be negative" }

        val policyId = UUID.randomUUID().toString()
        val event = PolicyPurchased(
            policyId = policyId,
            holderName = command.holderName,
            plan = command.plan,
            monthlyPremium = command.monthlyPremium,
            coverageLimit = command.coverageLimit,
            occurredAt = Instant.now(),
        )
        commit(policyId, event)
        return policyId
    }

    @Transactional
    fun handle(command: SubmitClaim): String {
        val aggregate = PolicyAggregate.rehydrate(eventStore.load(command.policyId))
        require(aggregate.exists) { "Policy ${command.policyId} does not exist" }
        require(command.amount > 0) { "Claim amount must be positive" }
        require(command.amount <= aggregate.remainingCoverage) {
            "Claim exceeds remaining coverage (${aggregate.remainingCoverage})"
        }

        val claimId = UUID.randomUUID().toString()
        val event = ClaimSubmitted(
            claimId = claimId,
            policyId = command.policyId,
            amount = command.amount,
            description = command.description,
            occurredAt = Instant.now(),
        )
        commit(command.policyId, event)
        return claimId
    }

    @Transactional
    fun handle(command: ApproveClaim): String {
        val claim = claimViews.findById(command.claimId)
            .orElseThrow { IllegalArgumentException("Claim ${command.claimId} not found") }
        val aggregate = PolicyAggregate.rehydrate(eventStore.load(claim.policyId))

        require(aggregate.claimState(command.claimId) == PolicyAggregate.ClaimState.SUBMITTED) {
            "Claim ${command.claimId} is not awaiting a decision"
        }
        require(command.approvedAmount > 0) { "Approved amount must be positive" }
        require(command.approvedAmount <= aggregate.remainingCoverage) {
            "Approved amount exceeds remaining coverage (${aggregate.remainingCoverage})"
        }

        val event = ClaimApproved(
            claimId = command.claimId,
            policyId = claim.policyId,
            approvedAmount = command.approvedAmount,
            occurredAt = Instant.now(),
        )
        commit(claim.policyId, event)
        return command.claimId
    }

    @Transactional
    fun handle(command: RejectClaim): String {
        val claim = claimViews.findById(command.claimId)
            .orElseThrow { IllegalArgumentException("Claim ${command.claimId} not found") }
        val aggregate = PolicyAggregate.rehydrate(eventStore.load(claim.policyId))

        require(aggregate.claimState(command.claimId) == PolicyAggregate.ClaimState.SUBMITTED) {
            "Claim ${command.claimId} is not awaiting a decision"
        }

        val event = ClaimRejected(
            claimId = command.claimId,
            policyId = claim.policyId,
            reason = command.reason,
            occurredAt = Instant.now(),
        )
        commit(claim.policyId, event)
        return command.claimId
    }

    private fun commit(aggregateId: String, event: com.alimert.insurance.domain.DomainEvent) {
        eventStore.append(aggregateId, listOf(event))
        projector.project(listOf(event))
    }
}
