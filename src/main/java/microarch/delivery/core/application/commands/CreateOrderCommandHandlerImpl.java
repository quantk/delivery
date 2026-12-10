package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.ports.GeoClient;
import microarch.delivery.core.ports.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CreateOrderCommandHandlerImpl implements CreateOrderCommandHandler {
    private final OrderRepository orderRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final GeoClient geoClient;

    public CreateOrderCommandHandlerImpl(OrderRepository orderRepository, DomainEventPublisher domainEventPublisher,
            GeoClient geoClient) {
        this.orderRepository = orderRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.geoClient = geoClient;
    }

    @Override
    @Transactional
    public UnitResult<Error> handle(CreateOrderCommand command) {
        var err = Guard.againstNull(command, "command");
        if (err != null) {
            return UnitResult.failure(err);
        }

        if (orderRepository.findById(command.getOrderId()).isPresent()) {
            return UnitResult.success();
        }

        var locationResult = geoClient.getLocation(command.getStreet());
        if (locationResult.isFailure()) {
            return UnitResult.failure(locationResult.getError());
        }

        var orderResult = Order.create(command.getOrderId(), locationResult.getValue(), command.getVolume());
        if (orderResult.isFailure()) {
            return UnitResult.failure(orderResult.getError());
        }
        var order = orderResult.getValue();

        orderRepository.save(order);
        domainEventPublisher.publish(List.of(order));

        return UnitResult.success();
    }
}
