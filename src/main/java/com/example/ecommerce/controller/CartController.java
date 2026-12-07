package com.example.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.payload.CartDTO;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.util.AuthUtil;

@RestController 
@RequestMapping("/api")
public class CartController {
    final CartService cartService;
    final AuthUtil authUtil;

    CartController(CartService cartService, AuthUtil authUtil) {
        this.cartService = cartService;
        this.authUtil = authUtil;
    }
    
    @PostMapping("/carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDTO> addProductToCart(@PathVariable Long productId, @PathVariable Integer quantity){
        CartDTO cartDTO = cartService.addProductToCart(productId, quantity);
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.CREATED);
    }

    @GetMapping("/carts")
    public ResponseEntity<List<CartDTO>> getAllCarts(){
        List<CartDTO> cartDTO = cartService.getAllCarts();
        return new ResponseEntity<List<CartDTO>>(cartDTO, HttpStatus.FOUND);
    }

    @GetMapping("carts/user/cart")
    public ResponseEntity<CartDTO> getUserCart(){
        String email = authUtil.loggedInEmail();
        Long cartId = cartService.findIdByEmail(email);
        System.out.println("Find Id by email is >>>>>>>>" + cartId);
        CartDTO cartDTO = cartService.findCartByEmailAndCartId(email, cartId);
        return new ResponseEntity<>(cartDTO, HttpStatus.FOUND);
    }

    @PutMapping("cart/products/{productId}/quantity/{operation}")
    public ResponseEntity<CartDTO> updateProductQuantityInCart(@PathVariable Long productId, @PathVariable String operation){
        CartDTO cartDTO = cartService.updateProductQuantityInCart(productId, operation.equalsIgnoreCase("delete")? -1 : 1);
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.OK);
    }
}
