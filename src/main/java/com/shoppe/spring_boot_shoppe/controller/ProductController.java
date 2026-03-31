package com.shoppe.spring_boot_shoppe.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shoppe.spring_boot_shoppe.entity.Brand;
import com.shoppe.spring_boot_shoppe.entity.Category;
import com.shoppe.spring_boot_shoppe.entity.Product;
import com.shoppe.spring_boot_shoppe.repository.BrandRepository;
import com.shoppe.spring_boot_shoppe.repository.CategoryRepository;
import com.shoppe.spring_boot_shoppe.repository.ProductRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    @GetMapping("/product")
    public ResponseEntity<Map<String,Object>> getHomeProducts() {
        List<Product> products = productRepository.findTop6ByOrderByUpdatedAtDesc();

        Map<String,Object> response = new HashMap<>();
        response.put("response", "success");
        response.put("data", products);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/category-brand")
    public ResponseEntity<Map<String, Object>> getCategoryBrand() {
        List<Category> categories = categoryRepository.findAll();
        List<Brand> brands = brandRepository.findAll();

        Map<String, Object> response = new HashMap<>();
        response.put("category", categories);
        response.put("brand", brands);

        return ResponseEntity.ok(response);
    }

    @GetMapping("product/detail/{id}")
    public ResponseEntity<Map<String, Object>> getProductDetail(@PathVariable Long id) {

        Product product = productRepository.findById(id).orElse(null);
        if(product == null){
            Map<String,Object> error = new HashMap<>();
            error.put("response", "error");
            error.put("message", "Product not found");
            return ResponseEntity.status(404).body(error);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("response", "success");
        response.put("data", product);

        return ResponseEntity.ok(response);
    }
    
    
    
}
