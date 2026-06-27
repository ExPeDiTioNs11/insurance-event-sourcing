package com.alimert.insurance.domain

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PolicyAggregateTest {

    private val now = Instant.parse("2026-01-01T00:00:00Z")

    @Test
    fun `empty stream produces a non-existent policy`() {
        val aggregate = PolicyAggregate.rehydrate(emptyList())

        assertFalse(aggregate.exists)
        assertNull(aggregate.id)
    }

    @Test
    fun `purchase sets coverage and marks policy as existing`() {
        val aggregate = PolicyAggregate.rehydrate(
            listOf(PolicyPurchased("p1", "Nomad", "Premium", 89.0, 50_000.0, now)),
        )

        assertTrue(aggregate.exists)
        assertEquals("p1", aggregate.id)
        assertEquals(50_000.0, aggregate.remainingCoverage)
    }

    @Test
    fun `approved claims reduce remaining coverage`() {
        val aggregate = PolicyAggregate.rehydrate(
            listOf(
                PolicyPurchased("p1", "Nomad", "Premium", 89.0, 50_000.0, now),
                ClaimSubmitted("c1", "p1", 1_200.0, "Dental", now),
                ClaimApproved("c1", "p1", 1_200.0, now),
            ),
        )

        assertEquals(48_800.0, aggregate.remainingCoverage)
        assertEquals(PolicyAggregate.ClaimState.APPROVED, aggregate.claimState("c1"))
    }

    @Test
    fun `rejected claims do not affect coverage`() {
        val aggregate = PolicyAggregate.rehydrate(
            listOf(
                PolicyPurchased("p1", "Nomad", "Premium", 89.0, 50_000.0, now),
                ClaimSubmitted("c1", "p1", 1_200.0, "Dental", now),
                ClaimRejected("c1", "p1", "Not covered", now),
            ),
        )

        assertEquals(50_000.0, aggregate.remainingCoverage)
        assertEquals(PolicyAggregate.ClaimState.REJECTED, aggregate.claimState("c1"))
    }
}
