package com.shopapi.ecommerceMini.controller;

import com.shopapi.ecommerceMini.dto.request.payment.PaymentRequest;
import com.shopapi.ecommerceMini.service.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Payment", description = "Quản lý thanh toán")
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final CheckoutService checkoutService;

    public PaymentController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @Operation(summary = "Thanh toán")
    @ApiResponse(responseCode = "200", description = "Thanh toán thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public String pay(@Valid @RequestBody PaymentRequest request){
        return checkoutService.pay(request.method(),request.amount());
    }
}
