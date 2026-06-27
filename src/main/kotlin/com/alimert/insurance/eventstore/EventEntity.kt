package com.alimert.insurance.eventstore

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.Instant

/**
 * One row per event. The table is append-only — rows are never updated or
 * deleted. `(aggregateId, sequence)` gives each policy its own ordered stream.
 */
@Entity
@Table(
    name = "event_store",
    indexes = [Index(name = "idx_aggregate", columnList = "aggregateId,sequence")],
)
class EventEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val aggregateId: String,

    @Column(nullable = false)
    val sequence: Long,

    @Column(nullable = false)
    val type: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val payload: String,

    @Column(nullable = false)
    val occurredAt: Instant,
)
