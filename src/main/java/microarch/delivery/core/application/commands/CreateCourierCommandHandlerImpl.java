package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.Result;
import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.courier.Courier;
import microarch.delivery.core.ports.CourierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CreateCourierCommandHandlerImpl implements CreateCourierCommandHandler {
    private final CourierRepository courierRepository;
    private final DomainEventPublisher domainEventPublisher;

    public CreateCourierCommandHandlerImpl(CourierRepository courierRepository,
            DomainEventPublisher domainEventPublisher) {
        this.courierRepository = courierRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional
    public Result<UUID, Error> handle(CreateCourierCommand command) {
        var err = Guard.againstNull(command, "command");
        if (err != null) {
            return Result.failure(err);
        }

        var courierResult = Courier.create(command.getName(), Location.createRandom());
        if (courierResult.isFailure()) {
            return Result.failure(courierResult.getError());
        }
        var courier = courierResult.getValue();

        courierRepository.save(courier);
        domainEventPublisher.publish(List.of(courier));

        return Result.success(courier.getId());
    }
}
