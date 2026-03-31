package com.shoppe.spring_boot_shoppe.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shoppe.spring_boot_shoppe.entity.Product;
import com.shoppe.spring_boot_shoppe.repository.ProductRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {
    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/product")
    public ResponseEntity<Map<String,Object>> getHomeProducts() {
        List<Product> products = productRepository.findTop6ByOrderByUpdatedAtDesc();

        Map<String,Object> response = new HashMap<>();
        response.put("response", "success");
        response.put("data", products);

        return ResponseEntity.ok(response);
    }
    
}
