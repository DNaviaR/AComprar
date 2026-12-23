package com.acomprar.product;

import com.acomprar.category.CategoryResponse;
import java.math.BigDecimal;

public record ProductResponse(Long id, String name, Unit unit, BigDecimal defaultPrice, CategoryResponse category) {}
