package microarch.delivery.core.application.eventhandlers;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.events.OrderAssignedDomainEvent;
import microarch.delivery.core.domain.model.order.events.OrderCompletedDomainEvent;
import microarch.delivery.core.ports.OrderEventsProducer;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OrderDomainEventHandlersTest {
    private final OrderEventsProducer producer = mock(OrderEventsProducer.class);

    private static Order createOrder() {
        return Order
                .create(UUID.randomUUID(), Location.create(1, 1).getValueOrThrow(), Volume.create(1).getValueOrThrow())
                .getValueOrThrow();
    }

    @Test
    void shouldProduceOrderAssignedEvent() {
        // Arrange
        var handler = new OrderAssignedDomainEventHandlerImpl(producer);
        var event = new OrderAssignedDomainEvent(createOrder());

        // Act
        handler.handle(event);

        // Assert
        verify(producer).produce(event);
    }

    @Test
    void shouldProduceOrderCompletedEvent() {
        // Arrange
        var handler = new OrderCompletedDomainEventHandlerImpl(producer);
        var event = new OrderCompletedDomainEvent(createOrder());

        // Act
        handler.handle(event);

        // Assert
        verify(producer).produce(event);
    }
}
