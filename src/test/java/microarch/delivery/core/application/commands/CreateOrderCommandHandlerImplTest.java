package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandlerImpl;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.OrderStatus;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateOrderCommandHandlerImplTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final DomainEventPublisher publisher = mock(DomainEventPublisher.class);
    private final CreateOrderCommandHandlerImpl handler = new CreateOrderCommandHandlerImpl(orderRepository, publisher);

    private static CreateOrderCommand command(UUID orderId, int volume) {
        return CreateOrderCommand.create(orderId, "Россия", "Москва", "Тверская", "1", "2", volume).getValueOrThrow();
    }

    @Test
    void shouldCreateAndSaveOrder() {
        // Arrange
        var orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // Act
        var result = handler.handle(command(orderId, 5));

        // Assert
        assertThat(result.isSuccess()).isTrue();
        var captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        var saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(orderId);
        assertThat(saved.getVolume()).isEqualTo(Volume.create(5).getValueOrThrow());
        assertThat(saved.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(saved.getLocation()).isNotNull();
    }

    @Test
    void shouldNotCreateOrderTwice() {
        // Arrange
        var orderId = UUID.randomUUID();
        var existing = Order
                .create(orderId, Location.create(1, 1).getValueOrThrow(), Volume.create(1).getValueOrThrow())
                .getValueOrThrow();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(existing));

        // Act
        var result = handler.handle(command(orderId, 5));

        // Assert
        assertThat(result.isSuccess()).isTrue();
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRejectCommandWithInvalidVolume() {
        // Act
        var result = CreateOrderCommand.create(UUID.randomUUID(), "Россия", "Москва", "Тверская", "1", "2", 0);

        // Assert
        assertThat(result.isFailure()).isTrue();
    }

    @Test
    void shouldRejectCommandWithEmptyStreet() {
        // Act
        var result = CreateOrderCommand.create(UUID.randomUUID(), "Россия", "Москва", " ", "1", "2", 1);

        // Assert
        assertThat(result.isFailure()).isTrue();
    }
}
