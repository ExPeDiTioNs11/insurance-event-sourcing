package com.alimert.insurance

import com.alimert.insurance.command.PolicyCommandService
import com.alimert.insurance.command.PurchasePolicy
import com.alimert.insurance.command.SubmitClaim
import kotlinx.coroutines.runBlocking
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

/**
 * Seeds a demo policy with one claim so the GraphiQL UI has something to show
 * on first launch. Disabled under the "test" profile.
 */
@Component
@Profile("!test")
class DemoDataSeeder(
    private val commands: PolicyCommandService,
) : CommandLineRunner {

    override fun run(vararg args: String) = runBlocking {
        val policyId = commands.purchasePolicy(
            PurchasePolicy(
                holderName = "Nomad Traveler",
                plan = "Global Health Premium",
                monthlyPremium = 89.0,
                coverageLimit = 50_000.0,
            ),
        )
        commands.submitClaim(
            SubmitClaim(
                policyId = policyId,
                amount = 1_200.0,
                description = "Emergency dental treatment in Bali",
            ),
        )
        println("Seeded demo policy: $policyId")
    }
}
