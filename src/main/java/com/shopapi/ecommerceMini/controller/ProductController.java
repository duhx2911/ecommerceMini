package com.shopapi.ecommerceMini.controller;

import com.shopapi.ecommerceMini.dto.request.product.CreateProductRequest;
import com.shopapi.ecommerceMini.dto.request.product.PatchProductRequest;
import com.shopapi.ecommerceMini.dto.request.product.ProductSearchParams;
import com.shopapi.ecommerceMini.dto.request.product.UpdateProductRequest;
import com.shopapi.ecommerceMini.dto.response.PageResponse;
import com.shopapi.ecommerceMini.dto.response.product.ProductDetailResponse;
import com.shopapi.ecommerceMini.dto.response.product.ProductResponse;
import com.shopapi.ecommerceMini.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Tag(name = "Product", description = "Quản lý và tìm kiếm sản phẩm")
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Tìm kiếm sản phẩm",
            description = "Lọc theo từ khóa, category, khoảng giá. "
                    + "Sắp xếp theo id, name, price, stock.")
    @ApiResponse
    @ApiResponse(responseCode = "400", description = "Sort không hợp lệ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping
    public PageResponse<ProductResponse> search(
            @Valid @ParameterObject ProductSearchParams params,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return productService.search(params, pageable);
    }

    @Operation(summary = "Tìm kiếm sản phẩm theo id")
    @GetMapping("/{id}")
    public ProductDetailResponse getById(@Positive @PathVariable Long id) {
        return productService.getById(id);
    }

    @Operation(summary = "Tạo sản phẩm")
    @ApiResponse(responseCode = "201", description = "Đã tạo")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Category không tồn tại",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = productService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Cập nhật sản phẩm",
               description = "Cập nhật toàn bộ thông tin của sản phẩm đó")
    @ApiResponse(responseCode = "200", description = "Đã cập nhật")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Id sản phẩm không tồn tại",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public ProductResponse update(@Positive @PathVariable Long id,
                                  @Valid @RequestBody UpdateProductRequest request) {
        return productService.update(id, request);
    }

    @Operation(summary = "Cập nhật sản phẩm",
            description = "Cập nhật một phần thông tin của sản phẩm đó")
    @ApiResponse(responseCode = "200", description = "Đã cập nhật")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Id sản phẩm không tồn tại",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}")
    public ProductResponse patch(@Positive @PathVariable Long id,
                                 @Valid @RequestBody PatchProductRequest request) {
        return productService.patch(id, request);
    }

    @Operation(summary = "Xóa sản phẩm")
    @ApiResponse(responseCode = "204", description = "Đã xóa")
    @ApiResponse(responseCode = "404", description = "Id sản phẩm không tồn tại",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Positive @PathVariable Long id) {
        productService.delete(id);
    }
}
