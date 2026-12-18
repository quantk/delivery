package microarch.delivery.adapters.out.postgres.outbox;

import libs.ddd.DomainEvent;
import microarch.delivery.config.JacksonConfig;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.events.OrderCompletedDomainEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxJobTest {
    private final OutboxJpaRepository jpa = mock(OutboxJpaRepository.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    private final OutboxJob job = new OutboxJob(jpa, new JacksonConfig().objectMapper(), eventPublisher);

    private static Order assignedOrder() {
        var order = Order
                .create(UUID.randomUUID(), Location.create(1, 1).getValueOrThrow(), Volume.create(1).getValueOrThrow())
                .getValueOrThrow();
        order.assign().getOrElseThrow();
        return order;
    }

    private static OutboxMessage toOutboxMessage(Order order) {
        var outboxJpa = mock(OutboxJpaRepository.class);
        new OutboxDomainEventPublisher(outboxJpa, new JacksonConfig().objectMapper()).publish(List.of(order));
        var captor = ArgumentCaptor.forClass(OutboxMessage.class);
        verify(outboxJpa).save(captor.capture());
        return captor.getValue();
    }

    @Test
    void shouldPublishDeserializedEventAndMarkMessageProcessed() {
        // Arrange
        var order = assignedOrder();
        order.clearDomainEvents();
        order.complete().getOrElseThrow();
        var original = (OrderCompletedDomainEvent) order.getDomainEvents().getFirst();
        var message = toOutboxMessage(order);
        when(jpa.findUnprocessedMessages()).thenReturn(List.of(message));

        // Act
        job.run();

        // Assert
        var captor = ArgumentCaptor.forClass(DomainEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue()).isInstanceOfSatisfying(OrderCompletedDomainEvent.class, published -> {
            assertThat(published.getOrderId()).isEqualTo(order.getId());
            assertThat(published.getEventId()).isEqualTo(original.getEventId());
            assertThat(published.getOccurredOnUtc()).isEqualTo(original.getOccurredOnUtc());
        });
        assertThat(message.getProcessedOnUtc()).isNotNull();
        verify(jpa).save(message);
    }

    @Test
    void shouldLeaveMessageUnprocessedWhenPublishFails() {
        // Arrange
        var message = toOutboxMessage(assignedOrder());
        when(jpa.findUnprocessedMessages()).thenReturn(List.of(message));
        doThrow(new RuntimeException("kafka is down")).when(eventPublisher).publishEvent(any(DomainEvent.class));

        // Act
        job.run();

        // Assert
        assertThat(message.getProcessedOnUtc()).isNull();
        verify(jpa, never()).save(message);
    }
}
