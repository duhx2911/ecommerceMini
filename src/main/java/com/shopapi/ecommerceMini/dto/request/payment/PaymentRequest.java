package com.shopapi.ecommerceMini.dto.request.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(
        @Schema(description = "Phương thức thanh toán", example = "cod")
        @NotBlank(message = "Phải chọn phương thức thanh toán")
        String method,

        @Schema(description = "Số tiền (VND)", example = "2500")
        @NotNull(message = "Số tiền không được để trống")
        @Positive(message = "Số tiền phải lớn hơn 0")
        BigDecimal amount) {}