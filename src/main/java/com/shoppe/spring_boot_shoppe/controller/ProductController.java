package com.shoppe.spring_boot_shoppe.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.shoppe.spring_boot_shoppe.dto.ProductRequest;
import com.shoppe.spring_boot_shoppe.entity.Brand;
import com.shoppe.spring_boot_shoppe.entity.Category;
import com.shoppe.spring_boot_shoppe.entity.Product;
import com.shoppe.spring_boot_shoppe.entity.User;
import com.shoppe.spring_boot_shoppe.repository.BrandRepository;
import com.shoppe.spring_boot_shoppe.repository.CategoryRepository;
import com.shoppe.spring_boot_shoppe.repository.ProductRepository;
import com.shoppe.spring_boot_shoppe.repository.UserRepository;
import com.shoppe.spring_boot_shoppe.service.JwtService;

import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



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

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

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

    @PostMapping("/user/product/add")
    public ResponseEntity<?> addProduct(@ModelAttribute ProductRequest request, @RequestParam("file") List<MultipartFile> files) {
        //TODO: process POST request
        try {
        String uploadDir = "C:\\Code\\spring-boot-shoppe\\src\\main\\resources\\static\\upload\\product\\";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            List<String> imageNames = new ArrayList<>();
            for (MultipartFile file : files) {

                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

                File dest = new File(uploadDir + fileName);
                file.transferTo(dest);

                imageNames.add(fileName);
            }

            Product product = new Product();
            product.setName(request.getName());
            product.setPrice(request.getPrice());
            product.setCategoryId(request.getCategory());
            product.setBrandId(request.getBrand());

            product.setSale(request.getStatus());

            product.setSalePrice(request.getSale());
            product.setCompany(request.getCompany());
            product.setDetail(request.getDetail());
            product.setUserId(request.getUser_id());

            ObjectMapper mapper = new ObjectMapper();
            product.setImage(mapper.writeValueAsString(imageNames));

            productRepository.save(product);

            return ResponseEntity.ok().body(
                    Map.of(
                            "response", "success",
                            "data", product
                    )
            );



        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();

            return ResponseEntity.status(500).body(
                    Map.of(
                            "response", "error",
                            "message", "Upload thất bại"
                    )
            );
        }
    }
    @GetMapping("/user/my-product")
    public ResponseEntity<?> myProduct(HttpServletRequest request) {

        // lấy token
        String header = request.getHeader("Authorization");
        String token = header.substring(7);

        String email = jwtService.extractEmail(token);

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body(
                Map.of("response", "error", "message", "User not found")
            );
        }

        List<Product> products = productRepository
                .findByUserIdOrderByIdDesc(user.getId());

        return ResponseEntity.ok(
            Map.of(
                "response", "success",
                "data", products
            )
        );
    }
    @DeleteMapping("/user/product/delete/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id,
            HttpServletRequest request
    ) {

        // lấy user từ token
        String header = request.getHeader("Authorization");
        String token = header.substring(7);

        String email = jwtService.extractEmail(token);
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body(
                Map.of("response", "error", "message", "User not found")
            );
        }

        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.status(404).body(
                Map.of("response", "error", "message", "Product not found")
            );
        }

        // 🔥 check quyền
        if (!product.getUserId().equals(user.getId())) {
            return ResponseEntity.status(403).body(
                Map.of("response", "error", "message", "Permission denied")
            );
        }

        // 🔥 xóa ảnh
        try {
            String uploadDir = "C:\\Code\\spring-boot-shoppe\\src\\main\\resources\\static\\upload\\product\\";

            ObjectMapper mapper = new ObjectMapper();
            List<String> images = mapper.readValue(
                    product.getImage(),
                    new TypeReference<List<String>>() {}
            );

            for (String img : images) {
                File file = new File(uploadDir + img);
                if (file.exists()) {
                    file.delete();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // 🔥 xóa product
        productRepository.delete(product);

        return ResponseEntity.ok(
            Map.of("response", "success")
        );
    }
    
    
    
}
