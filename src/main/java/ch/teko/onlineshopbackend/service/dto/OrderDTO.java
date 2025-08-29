package ch.teko.onlineshopbackend.service.dto;

import java.util.Date;
import java.util.Map;

public class OrderDTO {
    Long id;
    UserDTO user;
    Map<ArticleDTO, Integer> articles;
    Date orderDate;
    String orderStatus;
}
