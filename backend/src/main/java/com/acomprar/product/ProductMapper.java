package com.acomprar.product;

import com.acomprar.category.CategoryMapper;
import org.mapstruct.Mapper;

@Mapper(uses = CategoryMapper.class)
public interface ProductMapper {

    ProductResponse toResponse(Product product);
}
