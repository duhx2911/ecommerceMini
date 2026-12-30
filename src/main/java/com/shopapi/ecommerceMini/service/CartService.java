package com.shopapi.ecommerceMini.service;

import com.shopapi.ecommerceMini.domain.Cart;
import com.shopapi.ecommerceMini.domain.Product;
import com.shopapi.ecommerceMini.domain.ProductStatus;
import com.shopapi.ecommerceMini.domain.User;
import com.shopapi.ecommerceMini.dto.request.cart.AddCartItemRequest;
import com.shopapi.ecommerceMini.dto.response.cart.CartItemResponse;
import com.shopapi.ecommerceMini.dto.response.cart.CartResponse;
import com.shopapi.ecommerceMini.exception.BusinessException;
import com.shopapi.ecommerceMini.exception.ErrorCode;
import com.shopapi.ecommerceMini.exception.ResourceNotFoundException;
import com.shopapi.ecommerceMini.repository.CartRepository;
import com.shopapi.ecommerceMini.repository.ProductRepository;
import com.shopapi.ecommerceMini.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId){
        if (!userRepository.existsById(userId)) throw new ResourceNotFoundException("user",userId);
        return cartRepository.findByUserId(userId)
                .map(this::toResponse)
                .orElseGet(() -> CartResponse.empty(userId));
    }

    @Transactional
    public CartResponse addItem(Long userId, AddCartItemRequest request){
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(findUserOrThrow(userId))));

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("sản phẩm", request.productId()));

        if (product.getStatus() != ProductStatus.ACTIVE){
            throw new BusinessException(ErrorCode.PRODUCT_NOT_AVAILABLE,
                    "Sản phẩm '" + product.getName() + "' đang ngừng bán");
        }

        int newQuantity = cart.quantityOf(product.getId()) + request.quantity();
        if (newQuantity > product.getStock()){
            throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK,
                    "Sản phẩm '" + product.getName() + "' chỉ còn " + product.getStock());
        }

        cart.addItem(product, request.quantity());
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(Long userId, Long productId){
        Cart cart = findCartOrThrow(userId);
        if (!cart.removeItem(productId)){
            throw new ResourceNotFoundException("sản phẩm trong giỏ", productId);
        }
        return toResponse(cart);
    }

    @Transactional
    public void clear(Long userId){
        findCartOrThrow(userId).clear();
    }

    private Cart findCartOrThrow(Long userId){
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("giỏ hàng của user", userId));
    }
    private User findUserOrThrow(Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user", userId));
    }

    private CartResponse toResponse(Cart cart){
        List<CartItemResponse> items = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity(),
                        item.getLineTotal()
                )).toList();
        return new CartResponse(cart.getUser().getId(),items,cart.getTotalAmount());
    }
}
