package ch.teko.onlineshopbackend.web.rest;

import ch.teko.onlineshopbackend.service.ArticleService;
import ch.teko.onlineshopbackend.service.dto.ArticleDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {
    private final ArticleService service;

    @GetMapping
    public List<ArticleDTO> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ArticleDTO get(@PathVariable Long id) {
        return service.getArticleById(id);
    }
}
