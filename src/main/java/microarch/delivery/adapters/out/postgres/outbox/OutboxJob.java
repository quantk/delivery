package microarch.delivery.adapters.out.postgres.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import libs.ddd.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OutboxJob {
    private final OutboxJpaRepository jpa;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher eventPublisher;

    public OutboxJob(OutboxJpaRepository jpa, ObjectMapper objectMapper, ApplicationEventPublisher eventPublisher) {
        this.jpa = jpa;
        this.objectMapper = objectMapper;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(fixedDelay = 1_000)
    public void run() {
        for (var message : jpa.findUnprocessedMessages()) {
            try {
                eventPublisher.publishEvent(toDomainEvent(message));
                message.markAsProcessed();
                jpa.save(message);
            } catch (Exception e) {
                log.error("Failed to publish outbox message {}", message.getId(), e);
            }
        }
    }

    private DomainEvent toDomainEvent(OutboxMessage message) throws Exception {
        var eventClass = Class.forName(message.getEventType());
        if (!DomainEvent.class.isAssignableFrom(eventClass)) {
            throw new IllegalStateException("Invalid outbox message type: " + eventClass.getName());
        }
        return (DomainEvent) objectMapper.readValue(message.getPayload(), eventClass);
    }
}
