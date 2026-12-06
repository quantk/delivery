package microarch.delivery.adapters.in.http;

import lombok.RequiredArgsConstructor;
import microarch.delivery.adapters.in.http.api.GetCouriersApi;
import microarch.delivery.adapters.in.http.model.Courier;
import microarch.delivery.adapters.in.http.model.Location;
import microarch.delivery.core.application.queries.GetAllCouriersQuery;
import microarch.delivery.core.application.queries.GetAllCouriersQueryHandler;
import microarch.delivery.core.application.queries.dto.CourierDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GetCouriersController implements GetCouriersApi {
    private final GetAllCouriersQueryHandler getAllCouriersQueryHandler;

    @Override
    public ResponseEntity<List<Courier>> getCouriers() {
        var createQueryResult = GetAllCouriersQuery.create();
        if (createQueryResult.isFailure())
            throw HttpErrorException.badRequest(createQueryResult.getError());
        var query = createQueryResult.getValue();

        var handleQueryResult = getAllCouriersQueryHandler.handle(query);
        if (handleQueryResult.isFailure())
            throw HttpErrorException.internalServerError(handleQueryResult.getError());

        var couriers = handleQueryResult.getValue().couriers().stream().map(GetCouriersController::toHttp).toList();
        return ResponseEntity.ok(couriers);
    }

    private static Courier toHttp(CourierDto dto) {
        return new Courier(dto.id(), dto.name(), new Location(dto.location().x(), dto.location().y()));
    }
}
