package microarch.delivery.adapters.out.kafka;

import microarch.delivery.core.domain.model.order.events.OrderAssignedDomainEvent;
import microarch.delivery.core.domain.model.order.events.OrderCompletedDomainEvent;
import microarch.delivery.core.ports.OrderEventsProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import queues.order.events.OrderEventsProto.OrderAssignedIntegrationEvent;
import queues.order.events.OrderEventsProto.OrderCompletedIntegrationEvent;

import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Component
public class OrderEventsProducerImpl implements OrderEventsProducer {
    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final String topic;

    public OrderEventsProducerImpl(KafkaTemplate<String, byte[]> kafkaTemplate,
            @Value("${app.kafka.order-events-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void produce(OrderAssignedDomainEvent event) {
        var integrationEvent = OrderAssignedIntegrationEvent.newBuilder().setOrderId(event.getOrderId().toString())
                .build();
        send(event.getOrderId(), integrationEvent.toByteArray());
    }

    @Override
    public void produce(OrderCompletedDomainEvent event) {
        var integrationEvent = OrderCompletedIntegrationEvent.newBuilder().setOrderId(event.getOrderId().toString())
                .build();
        send(event.getOrderId(), integrationEvent.toByteArray());
    }

    private void send(UUID orderId, byte[] payload) {
        try {
            kafkaTemplate.send(topic, orderId.toString(), payload).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new KafkaPublishException("Kafka publish interrupted for order " + orderId, e);
        } catch (ExecutionException e) {
            throw new KafkaPublishException("Kafka publish failed for order " + orderId, e);
        }
    }
}
