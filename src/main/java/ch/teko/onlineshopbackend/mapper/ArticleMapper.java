package mapper;

import ch.teko.onlineshopbackend.service.dto.ArticleDTO;
import domain.Article;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface ArticleMapper {


    ArticleDTO toDto(Article article);
    Article toEntity(ArticleDTO articleDTO);
}
