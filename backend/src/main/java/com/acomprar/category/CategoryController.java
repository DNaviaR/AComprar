package com.acomprar.category;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categorías")
class CategoryController {

    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    CategoryController(CategoryRepository repository, CategoryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Lista todas las categorías de producto")
    List<CategoryResponse> list() {
        return mapper.toResponses(repository.findAllByOrderByIdAsc());
    }
}
