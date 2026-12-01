package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import microarch.delivery.core.application.commands.CompleteOrderCommand;
import microarch.delivery.core.application.commands.CompleteOrderCommandHandlerImpl;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.courier.AssignmentStatus;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.OrderStatus;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CompleteOrderCommandHandlerImplTest {

    private final CourierRepository courierRepository = mock(CourierRepository.class);
    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final DomainEventPublisher publisher = mock(DomainEventPublisher.class);
    private final CompleteOrderCommandHandlerImpl handler = new CompleteOrderCommandHandlerImpl(courierRepository,
            orderRepository, publisher);

    private static Order assignedOrder(Courier courier, Location location) {
        var order = Order.create(UUID.randomUUID(), location, Volume.create(1).getValueOrThrow()).getValueOrThrow();
        courier.take(order.getId(), order.getVolume(), order.getLocation()).getOrElseThrow();
        order.assign().getOrElseThrow();
        return order;
    }

    @Test
    void shouldCompleteOrderWhenCourierIsNear() {
        // Arrange
        var courier = Courier.create("Иван", Location.create(3, 3).getValueOrThrow()).getValueOrThrow();
        var order = assignedOrder(courier, Location.create(3, 4).getValueOrThrow());
        when(courierRepository.findById(courier.getId())).thenReturn(Optional.of(courier));
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        // Act
        var result = handler.handle(CompleteOrderCommand.create(courier.getId(), order.getId()).getValueOrThrow());

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(courier.getAssignments().getFirst().getStatus()).isEqualTo(AssignmentStatus.COMPLETED);
        verify(courierRepository).save(courier);
        verify(orderRepository).save(order);
    }

    @Test
    void shouldNotCompleteOrderWhenCourierIsFar() {
        // Arrange
        var courier = Courier.create("Иван", Location.create(1, 1).getValueOrThrow()).getValueOrThrow();
        var order = assignedOrder(courier, Location.create(9, 9).getValueOrThrow());
        when(courierRepository.findById(courier.getId())).thenReturn(Optional.of(courier));
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        // Act
        var result = handler.handle(CompleteOrderCommand.create(courier.getId(), order.getId()).getValueOrThrow());

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ASSIGNED);
        verify(courierRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
    }
}
