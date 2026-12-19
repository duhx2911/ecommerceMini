package com.shopapi.ecommerceMini.dto.request.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProductRequest(
        @Schema(description = "Tên sản phẩm", example = "Iphone 16 Pro Max 256GB")
        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 200, message = "Tên sản phẩm tối đa {max} ký tự")
        String name,

        @Size(max = 2000, message = "Mô tả tối đa {max} ký tự")
        String description,

        @Schema(description = "Giá bán (VND)", example = "25000000")
        @NotNull(message = "Giá không được để trống")
        @Positive(message = "Giá phải lớn hơn 0")
        @Digits(integer = 12, fraction = 0, message = "Giá phải là số nguyên, tối đa 12 chữ số")
        BigDecimal price,

        @NotNull(message = "Tồn kho không được để trống")
        @PositiveOrZero(message = "Tồn kho không được âm")
        Integer stock,

        @NotNull(message = "Phải chọn category")
        @Positive(message = "categoryId không hợp lệ")
        Long categoryId
) {
}
