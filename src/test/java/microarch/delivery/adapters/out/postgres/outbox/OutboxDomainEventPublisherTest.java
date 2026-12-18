package microarch.delivery.adapters.out.postgres.outbox;

import microarch.delivery.config.JacksonConfig;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.events.OrderAssignedDomainEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OutboxDomainEventPublisherTest {
    private final OutboxJpaRepository jpa = mock(OutboxJpaRepository.class);
    private final OutboxDomainEventPublisher publisher = new OutboxDomainEventPublisher(jpa,
            new JacksonConfig().objectMapper());

    @Test
    void shouldSaveEventsToOutboxAndClearThem() {
        // Arrange
        var order = Order
                .create(UUID.randomUUID(), Location.create(1, 1).getValueOrThrow(), Volume.create(1).getValueOrThrow())
                .getValueOrThrow();
        order.assign().getOrElseThrow();
        var event = (OrderAssignedDomainEvent) order.getDomainEvents().getFirst();

        // Act
        publisher.publish(List.of(order));

        // Assert
        var captor = ArgumentCaptor.forClass(OutboxMessage.class);
        verify(jpa).save(captor.capture());
        var message = captor.getValue();
        assertThat(message.getId()).isEqualTo(event.getEventId());
        assertThat(message.getEventType()).isEqualTo(OrderAssignedDomainEvent.class.getName());
        assertThat(message.getAggregateId()).isEqualTo(order.getId().toString());
        assertThat(message.getAggregateType()).isEqualTo(Order.class.getSimpleName());
        assertThat(message.getOccurredOnUtc()).isEqualTo(event.getOccurredOnUtc());
        assertThat(message.getProcessedOnUtc()).isNull();
        assertThat(order.getDomainEvents()).isEmpty();
    }
}
