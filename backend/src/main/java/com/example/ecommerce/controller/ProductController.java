package com.example.ecommerce.controller;
import com.example.ecommerce.common.Result;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.service.BrowseLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    @Autowired private ProductRepository productRepository;
    @Autowired private BrowseLogService browseLogService;
    @Autowired private CartRepository cartRepository;

    @GetMapping
    public Result<List<Product>> list(@RequestParam(required = false) String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Result.success(productRepository.findAllByOrderByIdDesc());
        }
        String value = keyword.trim();
        return Result.success(
                productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByIdDesc(value, value)
        );
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id, HttpServletRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        if (Role.CUSTOMER.equals(request.getAttribute("role"))) {
            browseLogService.recordView((Long) request.getAttribute("userId"), product);
        }
        return Result.success(product);
    }

    @PostMapping
    public Result<String> addProduct(@RequestBody Product product) {
        validateProduct(product);
        product.setId(null);
        productRepository.save(product);
        return Result.success("商品发布成功");
    }

    @PutMapping("/{id}")
    public Result<String> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        if (!productRepository.existsById(id)) throw new RuntimeException("商品不存在");
        validateProduct(product);
        product.setId(id);
        productRepository.save(product);
        return Result.success("商品更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) throw new RuntimeException("商品不存在");
        cartRepository.deleteByProductId(id);
        productRepository.deleteById(id);
        return Result.success("商品已删除");
    }

    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new RuntimeException("商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().signum() <= 0) {
            throw new RuntimeException("商品价格必须大于 0");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new RuntimeException("库存不能为负数");
        }
    }
}
