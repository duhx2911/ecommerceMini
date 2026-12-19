package com.shopapi.ecommerceMini.dto.request.category;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @Schema(description = "Tên danh mục", example = "Phụ kiện")
        @NotBlank(message = "Tên category không được để trống")
        @Size(max = 100, message = "Tối đa {max} kí tự")
        String name) {

}
