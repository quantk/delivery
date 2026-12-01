package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.OrderStatus;
import microarch.delivery.core.domain.services.OrderDispatcherImpl;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AssignOrderCommandHandlerImplTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final CourierRepository courierRepository = mock(CourierRepository.class);
    private final DomainEventPublisher publisher = mock(DomainEventPublisher.class);
    private final AssignOrderCommandHandlerImpl handler = new AssignOrderCommandHandlerImpl(orderRepository,
            courierRepository, new OrderDispatcherImpl(), publisher);

    @Test
    void shouldAssignOrderToNearestCourier() {
        // Arrange
        var order = Order
                .create(UUID.randomUUID(), Location.create(5, 5).getValueOrThrow(), Volume.create(5).getValueOrThrow())
                .getValueOrThrow();
        var far = Courier.create("far", Location.create(1, 1).getValueOrThrow()).getValueOrThrow();
        var near = Courier.create("near", Location.create(5, 4).getValueOrThrow()).getValueOrThrow();
        when(orderRepository.findAnyCreated()).thenReturn(Optional.of(order));
        when(courierRepository.findAll()).thenReturn(List.of(far, near));

        // Act
        var result = handler.handle(AssignOrderCommand.create().getValueOrThrow());

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(near.getAssignments()).hasSize(1);
        assertThat(far.getAssignments()).isEmpty();
        verify(orderRepository).save(order);
        verify(courierRepository).save(near);
    }

    @Test
    void shouldDoNothingWhenNoCreatedOrders() {
        // Arrange
        when(orderRepository.findAnyCreated()).thenReturn(Optional.empty());

        // Act
        var result = handler.handle(AssignOrderCommand.create().getValueOrThrow());

        // Assert
        assertThat(result.isSuccess()).isTrue();
        verify(orderRepository, never()).save(any());
        verify(courierRepository, never()).save(any());
    }

    @Test
    void shouldFailWhenNoSuitableCourier() {
        // Arrange
        var order = Order
                .create(UUID.randomUUID(), Location.create(5, 5).getValueOrThrow(), Volume.create(5).getValueOrThrow())
                .getValueOrThrow();
        when(orderRepository.findAnyCreated()).thenReturn(Optional.of(order));
        when(courierRepository.findAll()).thenReturn(List.of());

        // Act
        var result = handler.handle(AssignOrderCommand.create().getValueOrThrow());

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        verify(orderRepository, never()).save(any());
    }
}
