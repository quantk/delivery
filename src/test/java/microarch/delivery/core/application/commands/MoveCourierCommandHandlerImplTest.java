package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import microarch.delivery.core.application.commands.MoveCourierCommand;
import microarch.delivery.core.application.commands.MoveCourierCommandHandlerImpl;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.ports.CourierRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MoveCourierCommandHandlerImplTest {

    private final CourierRepository courierRepository = mock(CourierRepository.class);
    private final DomainEventPublisher publisher = mock(DomainEventPublisher.class);
    private final MoveCourierCommandHandlerImpl handler = new MoveCourierCommandHandlerImpl(courierRepository,
            publisher);

    @Test
    void shouldMoveCourierAndSave() {
        // Arrange
        var courier = Courier.create("Иван", Location.create(1, 1).getValueOrThrow()).getValueOrThrow();
        when(courierRepository.findById(courier.getId())).thenReturn(Optional.of(courier));
        var command = MoveCourierCommand.create(courier.getId(), 1, 2).getValueOrThrow();

        // Act
        var result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(courier.getLocation()).isEqualTo(Location.create(1, 2).getValueOrThrow());
        verify(courierRepository).save(courier);
    }

    @Test
    void shouldFailWhenCourierNotFound() {
        // Arrange
        var courierId = UUID.randomUUID();
        when(courierRepository.findById(courierId)).thenReturn(Optional.empty());
        var command = MoveCourierCommand.create(courierId, 1, 2).getValueOrThrow();

        // Act
        var result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError().getCode()).isEqualTo("record.not.found");
        verify(courierRepository, never()).save(any());
    }
}
