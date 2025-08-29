package ch.teko.onlineshopbackend.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "orders") // matches your DDL
@Data
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "order_date", nullable = false)
    private Instant orderDate;

    @Column(name = "order_status", nullable = false)
    private String orderStatus;

    // << this maps the join table order_articles
    @ElementCollection
    @CollectionTable(name = "order_articles", joinColumns = @JoinColumn(name = "order_id"))
    @MapKeyJoinColumn(name = "article_id")
    @Column(name = "quantity", nullable = false)
    private Map<Article, Integer> articles = new HashMap<>();
}
