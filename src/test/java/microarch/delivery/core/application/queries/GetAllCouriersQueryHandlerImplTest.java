package microarch.delivery.core.application.queries;

import microarch.delivery.core.application.queries.dto.CourierDto;
import microarch.delivery.core.application.queries.GetAllCouriersQuery;
import microarch.delivery.core.application.queries.GetAllCouriersQueryHandlerImpl;
import microarch.delivery.core.application.queries.dto.LocationDto;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.ports.CourierRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetAllCouriersQueryHandlerImplTest {

    private final CourierRepository courierRepository = mock(CourierRepository.class);
    private final GetAllCouriersQueryHandlerImpl handler = new GetAllCouriersQueryHandlerImpl(courierRepository);

    @Test
    void shouldReturnAllCouriers() {
        // Arrange
        var courier = Courier.create("Иван", Location.create(4, 6).getValueOrThrow()).getValueOrThrow();
        when(courierRepository.findAll()).thenReturn(List.of(courier));

        // Act
        var result = handler.handle(GetAllCouriersQuery.create().getValueOrThrow());

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().couriers())
                .containsExactly(new CourierDto(courier.getId(), "Иван", new LocationDto(4, 6)));
    }
}
