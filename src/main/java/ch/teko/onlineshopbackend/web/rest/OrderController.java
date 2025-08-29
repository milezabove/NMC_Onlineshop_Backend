package ch.teko.onlineshopbackend.web.rest;

import ch.teko.onlineshopbackend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
