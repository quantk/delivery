package microarch.delivery;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.events.OrderAssignedDomainEvent;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DefaultDomainEventPublisherTest {
    private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
    private final DefaultDomainEventPublisher publisher = new DefaultDomainEventPublisher(applicationEventPublisher);

    @Test
    void shouldPublishEventsAndClearThem() {
        // Arrange
        var order = Order
                .create(UUID.randomUUID(), Location.create(1, 1).getValueOrThrow(), Volume.create(1).getValueOrThrow())
                .getValueOrThrow();
        order.assign().getOrElseThrow();

        // Act
        publisher.publish(List.of(order));

        // Assert
        verify(applicationEventPublisher).publishEvent(any(OrderAssignedDomainEvent.class));
        assertThat(order.getDomainEvents()).isEmpty();
    }
}
