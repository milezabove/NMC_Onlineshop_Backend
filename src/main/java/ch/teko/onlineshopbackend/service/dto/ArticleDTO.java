package ch.teko.onlineshopbackend.service.dto;

import lombok.Data;

@Data
public class ArticleDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;
}

