package ch.teko.onlineshopbackend.service.dto;

import lombok.Data;
import java.time.Instant;
import java.util.List;

@Data
public class OrderDTO {
    private Long id;
    private Instant orderDate;
    private String orderStatus;
    private List<Item> items;
    private double total;

    @Data
    public static class Item {
        private Long articleId;
        private String name;
        private String imageUrl;
        private double price;
        private int quantity;
        private double lineTotal;
    }
}
