package microarch.delivery.core.application.queries;

import microarch.delivery.core.application.queries.GetNotCompletedOrdersQuery;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQueryHandlerImpl;
import microarch.delivery.core.application.queries.dto.LocationDto;
import microarch.delivery.core.application.queries.dto.OrderDto;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetNotCompletedOrdersQueryHandlerImplTest {

    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final GetNotCompletedOrdersQueryHandlerImpl handler = new GetNotCompletedOrdersQueryHandlerImpl(
            orderRepository);

    @Test
    void shouldReturnNotCompletedOrders() {
        // Arrange
        var order = Order
                .create(UUID.randomUUID(), Location.create(2, 7).getValueOrThrow(), Volume.create(1).getValueOrThrow())
                .getValueOrThrow();
        when(orderRepository.findAllNotCompleted()).thenReturn(List.of(order));

        // Act
        var result = handler.handle(GetNotCompletedOrdersQuery.create().getValueOrThrow());

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().orders()).containsExactly(new OrderDto(order.getId(), new LocationDto(2, 7)));
    }
}
