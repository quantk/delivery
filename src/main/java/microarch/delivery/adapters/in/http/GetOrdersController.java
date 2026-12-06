package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.GetOrdersApi;
import microarch.delivery.adapters.in.http.model.Location;
import microarch.delivery.adapters.in.http.model.Order;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQuery;
import microarch.delivery.core.application.queries.GetNotCompletedOrdersQueryHandler;
import microarch.delivery.core.application.queries.dto.OrderDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GetOrdersController implements GetOrdersApi {
    private final GetNotCompletedOrdersQueryHandler getNotCompletedOrdersQueryHandler;

    @Override
    public ResponseEntity<List<Order>> getOrders() {
        var createQueryResult = GetNotCompletedOrdersQuery.create();
        if (createQueryResult.isFailure())
            throw HttpErrorException.badRequest(createQueryResult.getError());
        var query = createQueryResult.getValue();

        var handleQueryResult = getNotCompletedOrdersQueryHandler.handle(query);
        if (handleQueryResult.isFailure())
            throw HttpErrorException.internalServerError(handleQueryResult.getError());

        var orders = handleQueryResult.getValue().orders().stream().map(GetOrdersController::toHttp).toList();
        return ResponseEntity.ok(orders);
    }

    private static Order toHttp(OrderDto dto) {
        return new Order(dto.id(), new Location(dto.location().x(), dto.location().y()));
    }
}
