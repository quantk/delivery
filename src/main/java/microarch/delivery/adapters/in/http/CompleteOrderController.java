package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.CompleteOrderApi;
import microarch.delivery.core.application.commands.CompleteOrderCommand;
import microarch.delivery.core.application.commands.CompleteOrderCommandHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class CompleteOrderController implements CompleteOrderApi {
    private final CompleteOrderCommandHandler completeOrderCommandHandler;

    @Override
    public ResponseEntity<Void> completeOrder(UUID courierId, UUID orderId) {
        var createCommandResult = CompleteOrderCommand.create(courierId, orderId);
        if (createCommandResult.isFailure())
            throw HttpErrorException.badRequest(createCommandResult.getError());
        var command = createCommandResult.getValue();

        var handleCommandResult = completeOrderCommandHandler.handle(command);
        if (handleCommandResult.isFailure())
            throw HttpErrorException.badRequest(handleCommandResult.getError());

        return ResponseEntity.ok().build();
    }
}
