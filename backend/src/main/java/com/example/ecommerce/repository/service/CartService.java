package com.example.ecommerce.repository.service;
import com.example.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {
    @Autowired private CartRepository cartRepository;
    @Autowired private ProductRepository productRepository;

    public void addToCart(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) throw new RuntimeException("商品数量必须大于 0");
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("商品不存在"));
        
        Cart cart = cartRepository.findByUserIdAndProductId(userId, productId).orElseGet(() -> {
            Cart c = new Cart(); c.setUserId(userId); c.setProductId(productId); c.setQuantity(0); return c;
        });
        int newQuantity = cart.getQuantity() + quantity;
        if (product.getStock() < newQuantity) throw new RuntimeException("库存不足");
        cart.setQuantity(newQuantity);
        cartRepository.save(cart);
    }

    public List<CartItemResponse> getCartList(Long userId) {
        List<CartItemResponse> result = new ArrayList<>();
        for (Cart cart : cartRepository.findByUserId(userId)) {
            Product product = productRepository.findById(cart.getProductId()).orElse(null);
            if (product == null) continue;
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            result.add(new CartItemResponse(
                    cart.getId(),
                    product.getId(),
                    product.getName(),
                    product.getImageUrl(),
                    product.getPrice(),
                    cart.getQuantity(),
                    subtotal
            ));
        }
        return result;
    }

    public void deleteCartItem(Long userId, Long cartId) {
        Cart cart = cartRepository.findById(cartId).orElseThrow(() -> new RuntimeException("购物车项不存在"));
        if (!cart.getUserId().equals(userId)) throw new RuntimeException("无权操作");
        cartRepository.delete(cart);
    }
}
