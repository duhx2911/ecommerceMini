package com.shopapi.ecommerceMini.dto.response.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long userId,
        List<CartItemResponse> items,
        BigDecimal totalAmount
) {
    public static CartResponse empty(Long userId) {
        return new CartResponse(userId, List.of(), BigDecimal.ZERO);
    }
}
