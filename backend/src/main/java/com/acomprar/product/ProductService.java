package com.acomprar.product;

import com.acomprar.auth.CurrentUser;
import com.acomprar.category.Category;
import com.acomprar.category.CategoryRepository;
import com.acomprar.common.ConflictException;
import com.acomprar.common.NotFoundException;
import com.acomprar.common.PageResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ProductMapper mapper;
    private final CurrentUser currentUser;

    public ProductService(
            ProductRepository products, CategoryRepository categories, ProductMapper mapper, CurrentUser currentUser) {
        this.products = products;
        this.categories = categories;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String search, Long categoryId, Pageable pageable) {
        String text = search == null ? "" : search.strip();
        return PageResponse.from(
                products.search(currentUser.id(), text, categoryId, pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    public ProductResponse create(ProductRequest request) {
        String name = request.name().strip();
        if (products.existsByOwnerIdAndNameIgnoreCase(currentUser.id(), name)) {
            throw duplicated(name);
        }
        Product product = new Product(
                currentUser.reference(), name, request.unit(), request.defaultPrice(), category(request.categoryId()));
        return mapper.toResponse(products.save(product));
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = find(id);
        String name = request.name().strip();
        if (products.existsByOwnerIdAndNameIgnoreCaseAndIdNot(currentUser.id(), name, id)) {
            throw duplicated(name);
        }
        product.update(name, request.unit(), request.defaultPrice(), category(request.categoryId()));
        return mapper.toResponse(product);
    }

    public void delete(Long id) {
        Product product = find(id);
        try {
            products.delete(product);
            // flush para que la base de datos compruebe ya la clave ajena con list_item
            products.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "\"%s\" está en alguna lista y no se puede borrar".formatted(product.getName()));
        }
    }

    /** Un producto de otro usuario se trata como inexistente (404): no revelamos que existe. */
    private Product find(Long id) {
        return products.findWithCategoryByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new NotFoundException("Producto", id));
    }

    private Category category(Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Categoría", id));
    }

    private static ConflictException duplicated(String name) {
        return new ConflictException("Ya existe un producto llamado \"%s\"".formatted(name));
    }
}
