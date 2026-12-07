package com.example.ecommerce.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.model.Cart;
import com.example.ecommerce.payload.CartDTO;

public interface CartService {

    CartDTO addProductToCart(Long productId, Integer quantity);

    List<CartDTO> getAllCarts();

    Long findIdByEmail(String email);

    CartDTO findCartByEmailAndCartId(String email, Long cartId);

    @Transactional 
    CartDTO updateProductQuantityInCart(Long productId, int i);

}
