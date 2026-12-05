package com.example.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.ecommerce.model.Cart;
import com.example.ecommerce.payload.CartDTO;

public interface CartRepository extends JpaRepository<Cart, Long>{
    @Query("SELECT c FROM Cart c WHERE c.user.email=?1")
    Cart cartByEmail(String email);

    @Query("SELECT c.cartId FROM Cart c WHERE c.user.email = ?1")
    Long findIdByEmail(String email);

    @Query("SELECT c FROM Cart c WHERE c.user.email=?1 AND c.id=?2")
    Cart findCartByEmailAndCartId(String email, Long cartId);
}
