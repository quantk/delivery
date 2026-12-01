package microarch.delivery.core.application.commands;

import libs.ddd.DomainEventPublisher;
import libs.errs.Error;
import libs.errs.Guard;
import libs.errs.UnitResult;
import microarch.delivery.core.domain.services.OrderDispatcher;
import microarch.delivery.core.ports.CourierRepository;
import microarch.delivery.core.ports.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssignOrderCommandHandlerImpl implements AssignOrderCommandHandler {
    private final OrderRepository orderRepository;
    private final CourierRepository courierRepository;
    private final OrderDispatcher orderDispatcher;
    private final DomainEventPublisher domainEventPublisher;

    public AssignOrderCommandHandlerImpl(OrderRepository orderRepository, CourierRepository courierRepository,
            OrderDispatcher orderDispatcher, DomainEventPublisher domainEventPublisher) {
        this.orderRepository = orderRepository;
        this.courierRepository = courierRepository;
        this.orderDispatcher = orderDispatcher;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional
    public UnitResult<Error> handle(AssignOrderCommand command) {
        var err = Guard.againstNull(command, "command");
        if (err != null) {
            return UnitResult.failure(err);
        }

        var orderOpt = orderRepository.findAnyCreated();
        if (orderOpt.isEmpty()) {
            return UnitResult.success();
        }
        var order = orderOpt.get();

        var dispatchResult = orderDispatcher.dispatch(order, courierRepository.findAll());
        if (dispatchResult.isFailure()) {
            return UnitResult.failure(dispatchResult.getError());
        }
        var courier = dispatchResult.getValue();

        orderRepository.save(order);
        courierRepository.save(courier);
        domainEventPublisher.publish(List.of(order, courier));

        return UnitResult.success();
    }
}
