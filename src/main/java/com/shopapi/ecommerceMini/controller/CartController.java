package com.shopapi.ecommerceMini.controller;

import com.shopapi.ecommerceMini.dto.request.cart.AddCartItemRequest;
import com.shopapi.ecommerceMini.dto.response.cart.CartResponse;
import com.shopapi.ecommerceMini.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cart", description = "Quản lý giỏ hàng")
@RestController
@RequestMapping("/api/v1/users")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @Operation(summary = "Xem giỏ hàng")
    @ApiResponse(responseCode = "200", description = "Đã lấy giỏ hàng")
    @ApiResponse(responseCode = "400", description = "Mã người dùng không hợp lệ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Người dùng không tồn tại",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{userId}/cart")
    public CartResponse getCart(@Positive @PathVariable Long userId) {return cartService.getCart(userId);}

    @Operation(summary = "Thêm sản phẩm vào giỏ")
    @ApiResponse(responseCode = "200", description = "Thêm thành công")
    @ApiResponse(responseCode = "409", description = "Sản phẩm vượt quá tồn kho hoặc ngưng bán",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "400", description = "Số lượng không hợp lệ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Sản phẩm hoặc user không tồn tại",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/{userId}/cart/items")
    public CartResponse addItem(@Positive @PathVariable Long userId,@Valid @RequestBody AddCartItemRequest request){
        return cartService.addItem(userId, request);
    }

    @Operation(summary = "Bỏ một sản phẩm")
    @ApiResponse(responseCode = "200", description = "Đã xóa sản phẩm khỏi giỏ")
    @ApiResponse(responseCode = "404", description = "Sản phẩm không tồn tại trong giỏ hoặc không tồn tại giỏ",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{userId}/cart/items/{productId}")
    public CartResponse removeItem(@Positive @PathVariable Long userId,@Positive @PathVariable Long productId){
        return cartService.removeItem(userId, productId);
    }

    @Operation(summary = "Xóa giỏ hàng")
    @ApiResponse(responseCode = "204", description = "Đã xóa trống giỏ hàng")
    @ApiResponse(responseCode = "404", description = "Giỏ hàng của user không tồn tại",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{userId}/cart")
    public void clear(@Positive @PathVariable Long userId){
        cartService.clear(userId);
    }
}
