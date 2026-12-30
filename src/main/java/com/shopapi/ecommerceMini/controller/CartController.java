package com.shopapi.ecommerceMini.controller;

import com.shopapi.ecommerceMini.dto.request.AddCartItemRequest;
import com.shopapi.ecommerceMini.dto.response.CartResponse;
import com.shopapi.ecommerceMini.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cart", description = "Quản lý giỏ hàng")
@RestController
@RequestMapping("/api/v1/users")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @Operation(summary = "Lấy danh sách giỏ hàng")
    @GetMapping("/{userId}/cart")
    public CartResponse getAll(@Positive @PathVariable Long userId) {return cartService.getCart(userId);}

    @Operation(summary = "Thêm sản phẩm vào giỏ")
    @ApiResponse(responseCode = "200", description = "Thêm thành công")
    @PostMapping("/{userId}/cart/items")
    public CartResponse addItem(@Positive @PathVariable Long userId,@Valid @RequestBody AddCartItemRequest request){
        return cartService.addItem(userId, request);
    }

    @Operation(summary = "Bỏ một sản phẩm")
    @ApiResponse(responseCode = "200", description = "Đã xóa sản phẩm khỏi giỏ")
    @DeleteMapping("/{userId}/cart/items/{productId}")
    public CartResponse removeItem(@Positive @PathVariable Long userId,@Positive @PathVariable Long productId){
        return cartService.removeItem(userId, productId);
    }

    @Operation(summary = "Xóa giỏ hàng")
    @ApiResponse(responseCode = "204", description = "Đã xóa trống giỏ hàng")
    @DeleteMapping("/{userId}/cart")
    public void clear(@Positive @PathVariable Long userId){
        cartService.clear(userId);
    }
}
