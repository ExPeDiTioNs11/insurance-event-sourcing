package com.alimert.insurance.eventstore

import org.springframework.data.jpa.repository.JpaRepository

interface EventRepository : JpaRepository<EventEntity, Long> {
    fun findByAggregateIdOrderBySequenceAsc(aggregateId: String): List<EventEntity>
    fun countByAggregateId(aggregateId: String): Long
}
