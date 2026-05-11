package vn.kurisu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.kurisu.backend.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
