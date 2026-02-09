package ee.andu.reisieestis.repository;

import ee.andu.reisieestis.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
}
