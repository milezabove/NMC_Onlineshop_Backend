package mapper;

import ch.teko.onlineshopbackend.service.dto.OrderDTO;
import domain.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface OrderMapper {

    OrderDTO toDto(Order order);
    Order toEntity(OrderDTO orderDTO);
}
