package ch.teko.onlineshopbackend.service;

import ch.teko.onlineshopbackend.repository.ArticleRepository;
import ch.teko.onlineshopbackend.service.dto.ArticleDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ch.teko.onlineshopbackend.mapper.ArticleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleMapper mapper;

    public List<ArticleDTO> findAll() {
        return articleRepository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    public ArticleDTO getArticleById(Long id) {
        return articleRepository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
    }
}
