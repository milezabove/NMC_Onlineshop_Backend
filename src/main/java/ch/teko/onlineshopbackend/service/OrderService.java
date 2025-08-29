package ch.teko.onlineshopbackend.service;

import ch.teko.onlineshopbackend.domain.Article;
import ch.teko.onlineshopbackend.domain.Order;
import ch.teko.onlineshopbackend.repository.ArticleRepository;
import ch.teko.onlineshopbackend.repository.OrderRepository;
import ch.teko.onlineshopbackend.repository.UserRepository;
import ch.teko.onlineshopbackend.service.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final ArticleRepository articleRepo;
    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    private final EmailService emailService;

    @Transactional
    public PurchaseResponse purchase(List<Item> items) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var user = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        if (items == null || items.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Keine Artikel");


        Map<Long,Integer> qtyById = new LinkedHashMap<>();
        for (var it : items) {
            if (it.quantity() == null || it.quantity() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültige Menge");
            qtyById.merge(it.articleId(), it.quantity(), Integer::sum);
        }

        var articles = articleRepo.findAllById(qtyById.keySet());
        if (articles.size() != qtyById.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unbekannter Artikel");

        var order = new Order();
        order.setUser(user);
        order.setOrderDate(Instant.now());
        order.setOrderStatus("Bestätigt");

        double total = 0.0;
        for (var a : articles) {
            int q = qtyById.get(a.getId());
            order.getArticles().put(a, q);
            total += a.getPrice() * q;
        }
        total = Math.round(total * 100.0) / 100.0;

        order = orderRepo.save(order); // persists orders + order_articles

        var sb = new StringBuilder("Danke für Ihre Bestellung #"+order.getId()+"\n\n");
        for (var e : order.getArticles().entrySet()) {
            var a = e.getKey(); int q = e.getValue();
            sb.append(String.format("- %s x%d (CHF %.2f)\n", a.getName(), q, a.getPrice()*q));
        }
        sb.append(String.format("\nSumme: CHF %.2f\nStatus: %s\n", total, order.getOrderStatus()));
        emailService.sendOrderConfirmation(user.getEmail(), "Bestellbestätigung #"+order.getId(), sb.toString());

        return new PurchaseResponse(order.getId(), order.getOrderStatus(), total);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrders() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        var orders = orderRepo.findAllByUser_EmailOrderByOrderDateDesc(auth.getName());

        var orderDTOS = new ArrayList<OrderDTO>();
        for (Order o : orders) {
            double total = 0d;
            var items = new ArrayList<OrderDTO.Item>();

            for (Map.Entry<Article, Integer> e : o.getArticles().entrySet()) {
                var a   = e.getKey();
                var qty = Optional.ofNullable(e.getValue()).orElse(0);
                var price = Optional.ofNullable(a.getPrice()).orElse(0d);
                var line  = price * qty;

                var it = new OrderDTO.Item();
                it.setArticleId(a.getId());
                it.setName(a.getName());
                it.setImageUrl(a.getImageUrl());
                it.setPrice(price);
                it.setQuantity(qty);
                it.setLineTotal(line);
                items.add(it);
                total += line;
            }

            var dto = new OrderDTO();
            dto.setId(o.getId());
            dto.setOrderDate(o.getOrderDate());
            dto.setOrderStatus(o.getOrderStatus());
            dto.setItems(items);
            dto.setTotal(Math.round(total * 100.0) / 100.0);
            orderDTOS.add(dto);
        }
        return orderDTOS;
    }



    public record Item(Long articleId, Integer quantity) {}
    public record PurchaseResponse(Long orderId, String status, double total) {}
}
