package ch.teko.onlineshopbackend.mapper;

import ch.teko.onlineshopbackend.service.dto.ArticleDTO;
import ch.teko.onlineshopbackend.domain.Article;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface ArticleMapper {


    ArticleDTO toDto(Article article);
    Article toEntity(ArticleDTO articleDTO);
}
