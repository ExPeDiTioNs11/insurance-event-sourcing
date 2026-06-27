package com.alimert.insurance.command

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Service

/**
 * Coroutine-friendly façade over the command handlers. JPA is blocking, so the
 * actual work is dispatched onto [Dispatchers.IO]; callers (e.g. the GraphQL
 * controller) stay non-blocking and can `suspend` without tying up request
 * threads.
 */
@Service
class PolicyCommandService(
    private val handlers: CommandHandlers,
) {

    suspend fun purchasePolicy(command: PurchasePolicy): String =
        withContext(Dispatchers.IO) { handlers.handle(command) }

    suspend fun submitClaim(command: SubmitClaim): String =
        withContext(Dispatchers.IO) { handlers.handle(command) }

    suspend fun approveClaim(command: ApproveClaim): String =
        withContext(Dispatchers.IO) { handlers.handle(command) }

    suspend fun rejectClaim(command: RejectClaim): String =
        withContext(Dispatchers.IO) { handlers.handle(command) }
}
