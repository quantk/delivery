package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.MoveCourierApi;
import microarch.delivery.adapters.in.http.model.Location;
import microarch.delivery.core.application.commands.MoveCourierCommand;
import microarch.delivery.core.application.commands.MoveCourierCommandHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class MoveCourierController implements MoveCourierApi {
    private final MoveCourierCommandHandler moveCourierCommandHandler;

    @Override
    public ResponseEntity<Void> moveCourier(UUID courierId, Location location) {
        var createCommandResult = MoveCourierCommand.create(courierId, location.getX(), location.getY());
        if (createCommandResult.isFailure())
            throw HttpErrorException.badRequest(createCommandResult.getError());
        var command = createCommandResult.getValue();

        var handleCommandResult = moveCourierCommandHandler.handle(command);
        if (handleCommandResult.isFailure())
            throw HttpErrorException.badRequest(handleCommandResult.getError());

        return ResponseEntity.ok().build();
    }
}
