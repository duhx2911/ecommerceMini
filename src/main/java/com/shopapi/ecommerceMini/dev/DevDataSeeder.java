package com.shopapi.ecommerceMini.dev;

import com.shopapi.ecommerceMini.domain.Category;
import com.shopapi.ecommerceMini.domain.Product;
import com.shopapi.ecommerceMini.repository.CategoryRepository;
import com.shopapi.ecommerceMini.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DevDataSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            categoryRepository.save(new Category(null, "Điện thoại"));
            categoryRepository.save(new Category(null, "Laptop"));
            log.info("Đã tạo dữ liệu mẫu cho dev");
        }
        if (productRepository.count() == 0) {
            List<Category> categories = categoryRepository.findAll();
            List<Product> products = new ArrayList<>();
            for (int i = 1; i <= 50; i++) {
                Category category = categories.get(i % categories.size());
                BigDecimal price = BigDecimal.valueOf(500_000L * i);
                products.add(new Product(null, "Sản phẩm " + i, "Mô tả " + i,
                        price, i % 7, category));
            }
            productRepository.saveAll(products);
            log.info("Đã tạo {} sản phẩm mẫu", products.size());
        }
    }
}