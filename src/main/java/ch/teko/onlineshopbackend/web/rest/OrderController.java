package ch.teko.onlineshopbackend.web.rest;

import ch.teko.onlineshopbackend.service.OrderService;
import ch.teko.onlineshopbackend.service.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;

    @PostMapping("/purchase")
    public OrderService.PurchaseResponse purchase(@RequestBody List<OrderService.Item> items) {
        return service.purchase(items);
    }

    @GetMapping()
    public List<OrderDTO> getOrders() {
        return service.getOrders();
    }
}
