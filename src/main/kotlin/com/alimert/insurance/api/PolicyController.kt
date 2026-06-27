package com.alimert.insurance.api

import com.alimert.insurance.command.ApproveClaim
import com.alimert.insurance.command.PolicyCommandService
import com.alimert.insurance.command.PurchasePolicy
import com.alimert.insurance.command.RejectClaim
import com.alimert.insurance.command.SubmitClaim
import com.alimert.insurance.query.PolicyQueryService
import com.alimert.insurance.readmodel.ClaimView
import com.alimert.insurance.readmodel.PolicyView
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.graphql.data.method.annotation.SchemaMapping
import org.springframework.stereotype.Controller

@Controller
class PolicyController(
    private val commands: PolicyCommandService,
    private val queries: PolicyQueryService,
) {

    // ---- Queries (read side) ----

    @QueryMapping
    fun policy(@Argument id: String): PolicyView? = queries.policy(id)

    @QueryMapping
    fun policies(): List<PolicyView> = queries.policies()

    @QueryMapping
    fun claim(@Argument id: String): ClaimView? = queries.claim(id)

    @QueryMapping
    fun claimsByPolicy(@Argument policyId: String): List<ClaimView> =
        queries.claimsByPolicy(policyId)

    @QueryMapping
    fun policyEvents(@Argument policyId: String): List<DomainEventDto> =
        queries.policyEvents(policyId).map {
            DomainEventDto(
                sequence = it.sequence.toInt(),
                type = it.type,
                payload = it.payload,
                occurredAt = it.occurredAt.toString(),
            )
        }

    // ---- Mutations (write side, suspend / coroutine-based) ----

    @MutationMapping
    suspend fun purchasePolicy(@Argument input: PurchasePolicyInput): PolicyView {
        val id = commands.purchasePolicy(
            PurchasePolicy(input.holderName, input.plan, input.monthlyPremium, input.coverageLimit),
        )
        return queries.policy(id)!!
    }

    @MutationMapping
    suspend fun submitClaim(@Argument input: SubmitClaimInput): ClaimView {
        val id = commands.submitClaim(SubmitClaim(input.policyId, input.amount, input.description))
        return queries.claim(id)!!
    }

    @MutationMapping
    suspend fun approveClaim(@Argument claimId: String, @Argument approvedAmount: Double): ClaimView {
        commands.approveClaim(ApproveClaim(claimId, approvedAmount))
        return queries.claim(claimId)!!
    }

    @MutationMapping
    suspend fun rejectClaim(@Argument claimId: String, @Argument reason: String): ClaimView {
        commands.rejectClaim(RejectClaim(claimId, reason))
        return queries.claim(claimId)!!
    }

    // ---- Field resolvers ----

    @SchemaMapping(typeName = "Policy", field = "remainingCoverage")
    fun remainingCoverage(policy: PolicyView): Double = policy.coverageLimit - policy.totalClaimed

    @SchemaMapping(typeName = "Policy", field = "claims")
    fun claims(policy: PolicyView): List<ClaimView> = queries.claimsByPolicy(policy.id)
}
