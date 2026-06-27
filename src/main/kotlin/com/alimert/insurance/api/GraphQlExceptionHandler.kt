package com.alimert.insurance.api

import graphql.GraphQLError
import graphql.GraphqlErrorBuilder
import graphql.schema.DataFetchingEnvironment
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter
import org.springframework.graphql.execution.ErrorType
import org.springframework.stereotype.Component

/**
 * Turns domain validation failures (`IllegalArgumentException` /
 * `IllegalStateException` thrown by the command handlers) into clean,
 * client-facing BAD_REQUEST errors instead of opaque INTERNAL_ERRORs.
 */
@Component
class GraphQlExceptionHandler : DataFetcherExceptionResolverAdapter() {

    override fun resolveToSingleError(ex: Throwable, env: DataFetchingEnvironment): GraphQLError? =
        when (ex) {
            is IllegalArgumentException, is IllegalStateException ->
                GraphqlErrorBuilder.newError(env)
                    .errorType(ErrorType.BAD_REQUEST)
                    .message(ex.message ?: "Invalid request")
                    .build()

            else -> null
        }
}
