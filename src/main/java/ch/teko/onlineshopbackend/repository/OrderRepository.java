package ch.teko.onlineshopbackend.repository;

import ch.teko.onlineshopbackend.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByUser_EmailOrderByOrderDateDesc(String email);
}
