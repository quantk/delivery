package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.CreateOrderApi;
import microarch.delivery.adapters.in.http.model.CreateOrderResponse;
import microarch.delivery.adapters.in.http.model.NewOrder;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CreateOrderController implements CreateOrderApi {
    private final CreateOrderCommandHandler createOrderCommandHandler;

    @Override
    public ResponseEntity<CreateOrderResponse> createOrder(NewOrder newOrder) {
        var address = newOrder.getAddress();
        var createCommandResult = CreateOrderCommand.create(newOrder.getId(), address.getCountry(), address.getCity(),
                address.getStreet(), address.getHouse(), address.getApartment(), newOrder.getVolume());
        if (createCommandResult.isFailure())
            throw HttpErrorException.badRequest(createCommandResult.getError());
        var command = createCommandResult.getValue();

        var handleCommandResult = createOrderCommandHandler.handle(command);
        if (handleCommandResult.isFailure())
            throw HttpErrorException.badRequest(handleCommandResult.getError());

        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateOrderResponse(command.getOrderId()));
    }
}
