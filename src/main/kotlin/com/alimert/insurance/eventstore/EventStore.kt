package com.alimert.insurance.eventstore

import com.alimert.insurance.domain.DomainEvent
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service

/**
 * Persists and loads domain events. Events are stored as JSON; the concrete
 * type is preserved by the `@JsonTypeInfo` annotation on [DomainEvent].
 */
@Service
class EventStore(
    private val repository: EventRepository,
    private val objectMapper: ObjectMapper,
) {

    /** Load and deserialize the full ordered stream for one aggregate. */
    fun load(aggregateId: String): List<DomainEvent> =
        repository.findByAggregateIdOrderBySequenceAsc(aggregateId)
            .map { objectMapper.readValue(it.payload, DomainEvent::class.java) }

    /** Append new events to the end of an aggregate's stream. */
    fun append(aggregateId: String, events: List<DomainEvent>) {
        var nextSequence = repository.countByAggregateId(aggregateId)
        events.forEach { event ->
            repository.save(
                EventEntity(
                    aggregateId = aggregateId,
                    sequence = nextSequence++,
                    type = event::class.simpleName ?: "Unknown",
                    payload = objectMapper.writeValueAsString(event),
                    occurredAt = event.occurredAt,
                ),
            )
        }
    }

    /** Raw event rows — used by the API to expose the audit trail. */
    fun stream(aggregateId: String): List<EventEntity> =
        repository.findByAggregateIdOrderBySequenceAsc(aggregateId)
}
