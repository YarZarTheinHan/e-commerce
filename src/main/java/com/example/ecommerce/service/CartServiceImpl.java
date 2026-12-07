package com.example.ecommerce.service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.exceptions.APIException;
import com.example.ecommerce.exceptions.ResourceNotFoundException;
import com.example.ecommerce.model.Cart;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.payload.CartDTO;
import com.example.ecommerce.payload.ProductDTO;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.util.AuthUtil;

@Service 
public class CartServiceImpl implements CartService{

    final CartRepository cartRepository;

    final CartItemRepository cartItemRepository;

    final ProductRepository productRepository;

    final ModelMapper modelMapper;

    final AuthUtil authUtil;

    CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository, ProductRepository productRepository, ModelMapper modelMapper, AuthUtil authUtil) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
        this.authUtil = authUtil;
    }

    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        Cart cart = createCart();

        Product product = productRepository.findById(productId).orElseThrow(
            ()-> new ResourceNotFoundException("Product","productID", productId));

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(
            cart.getCartId(),
            product.getProductId()
        );

        if(cartItem != null){
            throw new APIException(product.getProductName()+ " is already exist in your cart!");
        }

        if(product.getQuantity() == 0){
            throw new APIException(product.getProductName()+ " is out of stock!");
        }

        if(product.getQuantity() < quantity){
            throw new APIException("Avaliable stock for "+ product.getProductName()+ " is "+product.getQuantity()+ " items!");
        }
        
        CartItem newCartItem = new CartItem();
        newCartItem.setCart(cart);
        newCartItem.setProduct(product);
        newCartItem.setDiscount(product.getDiscount());
        newCartItem.setProductPrice(product.getSpecialPrice());
        newCartItem.setQuantity(quantity);

        cartItemRepository.save(newCartItem);
        // product.setQuantity(product.getQuantity());
        cart.setTotalPrice(cart.getTotalPrice() + (product.getSpecialPrice() * quantity));
        cartRepository.save(cart);

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        List<CartItem> cartItems = cart.getCartItems();
        Stream<ProductDTO> productDTOStream = cartItems.stream().map(
            item -> {
                ProductDTO map = modelMapper.map(item.getProduct(), ProductDTO.class);
                map.setQuantity(item.getQuantity());
                return map;
            });
            cartDTO.setProducts(productDTOStream.toList());

            return cartDTO;
    }

    private Cart createCart(){
        Cart userCart = cartRepository.cartByEmail(authUtil.loggedInEmail());

        if(userCart != null){
            return userCart;
        }
        Cart cart = new Cart();
        cart.setTotalPrice(0.00);
        cart.setUser(authUtil.loggedInUser());
        Cart newCart = cartRepository.save(cart);
        return newCart;
    }

    @Override
    public List<CartDTO> getAllCarts() {
        List<Cart> carts = cartRepository.findAll();

        if(carts.isEmpty()){
            throw new APIException("No carts exist!");
        }

        List<CartDTO> cartDTOs = carts.stream()
            .map(cart-> {
                CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
                List<ProductDTO> products = cart.getCartItems().stream()
                    .map(p -> modelMapper.map(p.getProduct(), ProductDTO.class))
                        .collect(Collectors.toList());

                cartDTO.setProducts(products);
                return cartDTO;
            }).collect(Collectors.toList());
        return cartDTOs;
    }

    @Override
    public Long findIdByEmail(String email) {
        return cartRepository.findIdByEmail(email);
    }

    @Override
    public CartDTO findCartByEmailAndCartId(String email, Long cartId) {
        Cart cart = cartRepository.findCartByEmailAndCartId(email, cartId);

        if(cart == null){
            throw new ResourceNotFoundException("Cart", "Email", email);
        }

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        cart.getCartItems().forEach(c -> c.getProduct().setQuantity(c.getQuantity()));

        List<ProductDTO> productDTOs = cart.getCartItems().stream()
            .map(p -> 
                modelMapper.map(p.getProduct(),ProductDTO.class)
            ).collect(Collectors.toList());
        cartDTO.setProducts(productDTOs);
        return cartDTO;
    }

    @Transactional 
    @Override
    public CartDTO updateProductQuantityInCart(Long productId, int i) {
        String loggedUserEmail = authUtil.loggedInEmail();
        Cart cartByEmail = cartRepository.cartByEmail(loggedUserEmail);
        Long cartId = cartByEmail.getCartId();

        Cart cart = cartRepository.findCartByEmailAndCartId(loggedUserEmail,cartId);

        Product product = productRepository.findById(productId)
        .orElseThrow(()->(new ResourceNotFoundException("ProductId","productId", productId)));

        if(product.getQuantity() == 0){
            throw new APIException(product.getProductName()+ " is out of stock!");
        }

        if(product.getQuantity() < i){
            throw new APIException("Avaliable stock for "+ product.getProductName()+ " is "+product.getQuantity()+ " items!");
        }

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);

        if(cartItem == null){
            throw new APIException("There is no product in the cart!");
        }

        cartItem.setProductPrice(product.getSpecialPrice());
        cartItem.setQuantity(product.getQuantity() + i);
        cartItem.setDiscount(product.getDiscount());
        cart.setTotalPrice(cart.getTotalPrice() + (cartItem.getProductPrice() * i));

        cartRepository.save(cart);

        CartItem savedCartItem = cartItemRepository.save(cartItem);
        if(savedCartItem.getQuantity() == 0){
            cartItemRepository.deleteById(savedCartItem.getCartItemId());
        }

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        List<CartItem> cartItems = cart.getCartItems();

        Stream<ProductDTO> productStream = cartItems.stream().map(item -> {
            ProductDTO productDTO = modelMapper.map(item.getProduct(),ProductDTO.class);
            product.setQuantity(item.getQuantity());
            return productDTO;
        });

        cartDTO.setProducts(productStream.toList());
        return cartDTO;
    }
}

