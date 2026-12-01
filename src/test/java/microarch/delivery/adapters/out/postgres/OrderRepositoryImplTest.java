package microarch.delivery.adapters.out.postgres;

import microarch.delivery.core.domain.model.Location;
import microarch.delivery.core.domain.model.Volume;
import microarch.delivery.core.domain.model.order.Order;
import microarch.delivery.core.domain.model.order.OrderStatus;
import microarch.delivery.core.ports.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OrderRepositoryImplTest extends PostgresIntegrationTestBase {

    @Autowired
    private OrderRepository orderRepository;

    private static Order order(int x, int y, int volume) {
        return Order.create(UUID.randomUUID(), Location.create(x, y).getValueOrThrow(),
                Volume.create(volume).getValueOrThrow()).getValueOrThrow();
    }

    private Order assignedOrder() {
        var order = order(1, 1, 1);
        order.assign().getOrElseThrow();
        return order;
    }

    @Test
    void shouldAddOrder() {
        // Arrange
        var order = order(3, 7, 5);

        // Act
        orderRepository.save(order);

        // Assert
        assertThat(orderRepository.findById(order.getId())).isPresent();
    }

    @Test
    void shouldUpdateOrder() {
        // Arrange
        var order = order(2, 2, 3);
        orderRepository.save(order);
        var loaded = orderRepository.findById(order.getId()).orElseThrow();
        loaded.assign().getOrElseThrow();

        // Act
        orderRepository.save(loaded);
        var restored = orderRepository.findById(order.getId());

        // Assert
        assertThat(restored).isPresent();
        assertThat(restored.get().getStatus()).isEqualTo(OrderStatus.ASSIGNED);
    }

    @Test
    void shouldFindOrderById() {
        // Arrange
        var target = order(3, 7, 5);
        orderRepository.save(target);
        orderRepository.save(order(1, 1, 1));

        // Act
        var found = orderRepository.findById(target.getId());

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(target.getId());
        assertThat(found.get().getLocation()).isEqualTo(target.getLocation());
        assertThat(found.get().getVolume()).isEqualTo(target.getVolume());
        assertThat(found.get().getStatus()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    void shouldReturnEmptyWhenOrderNotFound() {
        // Act
        var restored = orderRepository.findById(UUID.randomUUID());

        // Assert
        assertThat(restored).isEmpty();
    }

    @Test
    void shouldFindAnyCreatedOrderAmongSeveral() {
        // Arrange
        var first = order(1, 1, 1);
        var second = order(2, 2, 2);
        orderRepository.save(first);
        orderRepository.save(second);
        orderRepository.save(assignedOrder());

        // Act
        var found = orderRepository.findAnyCreated();

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(found.get().getId()).isIn(first.getId(), second.getId());
    }

    @Test
    void shouldReturnEmptyWhenNoCreatedOrders() {
        // Arrange
        orderRepository.save(assignedOrder());

        // Act
        var found = orderRepository.findAnyCreated();

        // Assert
        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindAllAssignedOrders() {
        // Arrange
        var firstAssigned = assignedOrder();
        var secondAssigned = assignedOrder();
        var completed = assignedOrder();
        completed.complete().getOrElseThrow();
        orderRepository.save(firstAssigned);
        orderRepository.save(secondAssigned);
        orderRepository.save(completed);
        orderRepository.save(order(5, 5, 5));

        // Act
        var assigned = orderRepository.findAllAssigned();

        // Assert
        assertThat(assigned).extracting(Order::getId).containsExactlyInAnyOrder(firstAssigned.getId(),
                secondAssigned.getId());
        assertThat(assigned).allMatch(o -> o.getStatus() == OrderStatus.ASSIGNED);
    }

    @Test
    void shouldFindAllNotCompletedOrders() {
        // Arrange
        var created = order(5, 5, 5);
        var assigned = assignedOrder();
        var completed = assignedOrder();
        completed.complete().getOrElseThrow();
        orderRepository.save(created);
        orderRepository.save(assigned);
        orderRepository.save(completed);

        // Act
        var notCompleted = orderRepository.findAllNotCompleted();

        // Assert
        assertThat(notCompleted).extracting(Order::getId).containsExactlyInAnyOrder(created.getId(), assigned.getId());
    }
}
