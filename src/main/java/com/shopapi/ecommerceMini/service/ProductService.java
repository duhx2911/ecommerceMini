package com.shopapi.ecommerceMini.service;

import com.shopapi.ecommerceMini.domain.Category;
import com.shopapi.ecommerceMini.domain.Product;
import com.shopapi.ecommerceMini.dto.request.product.CreateProductRequest;
import com.shopapi.ecommerceMini.dto.request.product.PatchProductRequest;
import com.shopapi.ecommerceMini.dto.request.product.ProductSearchParams;
import com.shopapi.ecommerceMini.dto.request.product.UpdateProductRequest;
import com.shopapi.ecommerceMini.dto.response.PageResponse;
import com.shopapi.ecommerceMini.dto.response.product.ProductDetailResponse;
import com.shopapi.ecommerceMini.dto.response.product.ProductResponse;
import com.shopapi.ecommerceMini.exception.BusinessException;
import com.shopapi.ecommerceMini.exception.ErrorCode;
import com.shopapi.ecommerceMini.exception.ResourceNotFoundException;
import com.shopapi.ecommerceMini.mapper.ProductMapper;
import com.shopapi.ecommerceMini.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ProductMapper productMapper;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "price", "stock");

    public ProductService(ProductRepository productRepository, CategoryService categoryService, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.productMapper = productMapper;
    }

//    public List<ProductResponse> getAll(){
//        return productMapper.toResponses(productRepository.findAll());
//    }
    public ProductDetailResponse getById(Long id) {
        return productMapper.toDetailResponse(findProductOrThrow(id));
    }

    public ProductResponse create(CreateProductRequest request) {
        Product product = productMapper.toEntity(request);
        product.setCategory(categoryService.findCategoryOrThrow(request.categoryId()));
        return productMapper.toResponse(productRepository.save(product));
    }

    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = findProductOrThrow(id);
        Category category = categoryService.findCategoryOrThrow(request.categoryId());
        productMapper.updateEntity(request, product);
        product.setCategory(category);
        return productMapper.toResponse(productRepository.save(product));
    }

    public ProductResponse patch(Long id, PatchProductRequest request) {
        Product product = findProductOrThrow(id);
        Category category = request.categoryId() != null
                ? categoryService.findCategoryOrThrow(request.categoryId())
                : null;
        productMapper.patchEntity(request, product);
        if (category != null) {
            product.setCategory(category);
        }
        return productMapper.toResponse(productRepository.save(product));
    }

    public void delete(Long id) {
        productRepository.delete(findProductOrThrow(id));
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("sản phẩm", id));
    }

    public PageResponse<ProductResponse> search(ProductSearchParams params, Pageable pageable) {
        validateSort(pageable.getSort());

        String keyword = (params.keyword() == null || params.keyword().isBlank())
                ? null
                : params.keyword().trim();

        Page<ProductResponse> page = productRepository
                .search(keyword, params.categoryId(), params.minPrice(), params.maxPrice(), pageable)
                .map(productMapper::toResponse);

        return PageResponse.from(page);
    }

    private void validateSort(Sort sort) {
        for (Sort.Order order : sort) {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new BusinessException(ErrorCode.INVALID_SORT_FIELD,
                        "Không hỗ trợ sắp xếp theo '" + order.getProperty()
                                + "'. Hỗ trợ: " + ALLOWED_SORT_FIELDS);
            }
        }
    }
}
