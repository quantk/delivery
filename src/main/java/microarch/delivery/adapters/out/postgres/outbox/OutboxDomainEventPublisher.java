package microarch.delivery.adapters.out.postgres.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import libs.ddd.Aggregate;
import libs.ddd.DomainEvent;
import libs.ddd.DomainEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
public class OutboxDomainEventPublisher implements DomainEventPublisher {
    private final OutboxJpaRepository jpa;
    private final ObjectMapper objectMapper;

    public OutboxDomainEventPublisher(OutboxJpaRepository jpa, ObjectMapper objectMapper) {
        this.jpa = jpa;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(Iterable<? extends Aggregate<?>> aggregates) {
        for (Aggregate<?> aggregate : aggregates) {
            for (DomainEvent event : aggregate.getDomainEvents()) {
                jpa.save(toOutboxMessage(aggregate, event));
            }
            aggregate.clearDomainEvents();
        }
    }

    private OutboxMessage toOutboxMessage(Aggregate<?> aggregate, DomainEvent event) {
        try {
            var payload = objectMapper.writeValueAsString(event);
            return new OutboxMessage(event.getEventId(), event.getClass().getName(), aggregate.getId().toString(),
                    aggregate.getClass().getSimpleName(), payload, event.getOccurredOnUtc());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize domain event " + event.getEventId(), e);
        }
    }
}
