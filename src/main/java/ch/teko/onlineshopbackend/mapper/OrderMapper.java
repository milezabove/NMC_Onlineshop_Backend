package ch.teko.onlineshopbackend.mapper;

import ch.teko.onlineshopbackend.service.dto.OrderDTO;
import ch.teko.onlineshopbackend.domain.Order;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface OrderMapper {

    OrderDTO toDto(Order order);
    Order toEntity(OrderDTO orderDTO);
}
