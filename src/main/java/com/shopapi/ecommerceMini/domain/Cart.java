package com.shopapi.ecommerceMini.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "carts")
public class Cart extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "cart",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    protected Cart(){}

    public Cart(User user) {
        this.user = user;
    }

    public void addItem(Product product, int quantity){
        for (CartItem item : items){
            if (item.getProduct().getId().equals(product.getId())){
                item.increaseQuantity(quantity);
                return;
            }
        }
        items.add(new CartItem(this,product,quantity));
    }
    public boolean removeItem(Long productId){
        return items.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    public void clear(){
        items.clear();
    }

    public int quantityOf(Long productId){
        return items.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .mapToInt(CartItem::getQuantity)
                .findFirst()
                .orElse(0);
    }

    public BigDecimal getTotalAmount(){
        return items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
