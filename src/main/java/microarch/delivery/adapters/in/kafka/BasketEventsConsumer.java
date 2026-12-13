package microarch.delivery.adapters.in.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import lombok.RequiredArgsConstructor;
import microarch.delivery.core.application.commands.CreateOrderCommand;
import microarch.delivery.core.application.commands.CreateOrderCommandHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import queues.basket.events.BasketEventsProto.BasketConfirmedIntegrationEvent;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BasketEventsConsumer {
    private final CreateOrderCommandHandler createOrderCommandHandler;

    @KafkaListener(topics = "${app.kafka.basket-events-topic}")
    public void listen(byte[] message) {
        BasketConfirmedIntegrationEvent event;
        try {
            event = BasketConfirmedIntegrationEvent.parseFrom(message);
        } catch (InvalidProtocolBufferException ex) {
            throw new IllegalArgumentException("Failed to parse BasketConfirmedIntegrationEvent", ex);
        }

        var address = event.getAddress();
        var createCommandResult = CreateOrderCommand.create(UUID.fromString(event.getBasketId()), address.getCountry(),
                address.getCity(), address.getStreet(), address.getHouse(), address.getApartment(), event.getVolume());
        if (createCommandResult.isFailure()) {
            throw new IllegalArgumentException("Invalid CreateOrderCommand: " + createCommandResult.getError());
        }

        var handleCommandResult = createOrderCommandHandler.handle(createCommandResult.getValue());
        if (handleCommandResult.isFailure()) {
            throw new IllegalStateException("Failed to create order: " + handleCommandResult.getError());
        }
    }
}
