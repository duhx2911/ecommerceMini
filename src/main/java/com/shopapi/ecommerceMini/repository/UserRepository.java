package com.shopapi.ecommerceMini.repository;

import com.shopapi.ecommerceMini.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
