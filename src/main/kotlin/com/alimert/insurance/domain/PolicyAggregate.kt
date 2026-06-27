package com.alimert.insurance.domain

/**
 * The write-side model. A [PolicyAggregate] is never loaded from a row in a
 * table — it is *rehydrated* by folding the policy's event stream. It holds
 * just enough state to enforce business invariants when handling a new command.
 */
class PolicyAggregate private constructor() {

    enum class ClaimState { SUBMITTED, APPROVED, REJECTED }

    var id: String? = null
        private set
    var exists: Boolean = false
        private set

    private var coverageLimit: Double = 0.0
    private var totalApproved: Double = 0.0
    private val claims = mutableMapOf<String, ClaimState>()

    /** Coverage still available after everything approved so far. */
    val remainingCoverage: Double get() = coverageLimit - totalApproved

    fun claimState(claimId: String): ClaimState? = claims[claimId]

    private fun apply(event: DomainEvent) {
        when (event) {
            is PolicyPurchased -> {
                id = event.policyId
                exists = true
                coverageLimit = event.coverageLimit
            }

            is ClaimSubmitted -> claims[event.claimId] = ClaimState.SUBMITTED
            is ClaimApproved -> {
                claims[event.claimId] = ClaimState.APPROVED
                totalApproved += event.approvedAmount
            }

            is ClaimRejected -> claims[event.claimId] = ClaimState.REJECTED
        }
    }

    companion object {
        /** Rebuild current state from the full, ordered event stream. */
        fun rehydrate(events: List<DomainEvent>): PolicyAggregate {
            val aggregate = PolicyAggregate()
            events.forEach { aggregate.apply(it) }
            return aggregate
        }
    }
}
