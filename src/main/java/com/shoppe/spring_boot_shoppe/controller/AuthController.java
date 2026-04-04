package com.shoppe.spring_boot_shoppe.controller;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shoppe.spring_boot_shoppe.dto.LoginRequest;
import com.shoppe.spring_boot_shoppe.dto.RegisterRequest;
import com.shoppe.spring_boot_shoppe.entity.User;
import com.shoppe.spring_boot_shoppe.repository.UserRepository;
import com.shoppe.spring_boot_shoppe.service.JwtService;

import io.jsonwebtoken.Jwt;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {

            // Kiểm tra email đã tồn tại chưa
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                Map<String, Object> error = new HashMap<>();
                error.put("message", "error");
                error.put("errors", "Email đã tồn tại");
                return ResponseEntity.badRequest().body(error);
            }

            String avatarName = null;

            // Xử lý ảnh base64
            if (request.getAvatar() != null && request.getAvatar().contains("base64,")) {
                try {
                    String[] parts = request.getAvatar().split(",");
                    String base64Data = parts[1];

                    // Lấy extension
                    String extension = "png";
                    if (request.getAvatar().contains("image/jpeg")) extension = "jpg";
                    else if (request.getAvatar().contains("image/png")) extension = "png";
                    else if (request.getAvatar().contains("image/webp")) extension = "webp";

                    avatarName = System.currentTimeMillis() + "." + extension;

                    // Tạo thư mục nếu chưa có
                    String uploadDir = "src/main/resources/static/uploads/avatars/";
                    File directory = new File(uploadDir);
                    if (!directory.exists()) {
                        directory.mkdirs();
                    }

                    // Decode và lưu file
                    byte[] imageBytes = Base64.getDecoder().decode(base64Data);
                    File file = new File(uploadDir + avatarName);

                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(imageBytes);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    avatarName = null;
                }
            }

            // Tạo user mới
            User user = new User();
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setPhone(request.getPhone());
            user.setAddress(request.getAddress());
            user.setLevel(request.getLevel() != null ? request.getLevel() : 0);
            user.setAvatar(avatarName);
            user.setIdCountry(null);           // tạm để null
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());

            User savedUser = userRepository.save(user);

            // Response giống Laravel
            Map<String, Object> response = new HashMap<>();
            response.put("message", "success");
            response.put("Auth", savedUser);

            return ResponseEntity.ok(response);
        }
        @PostMapping("/login")
        public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {

            var userOpt = userRepository.findByEmail(request.getEmail());

            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of(
                    "message", "error",
                    "errors", "Email không tồn tại"
                ));
            }

            User user = userOpt.get();

            // 🔥 check password bcrypt
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                return ResponseEntity.status(401).body(Map.of(
                    "message", "error",
                    "errors", "Sai mật khẩu"
                ));
            }

            // (optional) check level
            if (user.getLevel() != 0) {
                return ResponseEntity.status(403).body(Map.of(
                    "message", "error",
                    "errors", "Không có quyền"
                ));
            }

            String token = jwtService.generateToken(user);

            return ResponseEntity.ok(Map.of(
                "success", "success",
                "token", token,
                "Auth", user
            ));
        }
        @PostMapping("/user/update/{id}")
        public ResponseEntity<Map<String, Object>> updateProfile(@PathVariable Long id, @RequestBody RegisterRequest request) {
            //TODO: process POST request
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of(
                    "message", "error",
                    "errors", "User không tồn tại"
                ));
            }
            User user = userOpt.get();

            Optional<User> emailCheck = userRepository.findByEmail(request.getEmail());
            if (emailCheck.isPresent() && !emailCheck.get().getId().equals(id)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "message", "error",
                    "errors", "Email đã tồn tại"
                ));
            }

            String avatarName = user.getAvatar();
            if(request.getAvatar() !=null && request.getAvatar().contains("base64,")){
                try {
                    String[] parts = request.getAvatar().split(",");
                    String base64Data = parts[1];

                    String extension = "png";
                    if (request.getAvatar().contains("image/jpeg")) extension = "jpg";
                    else if (request.getAvatar().contains("image/webp")) extension = "webp";

                    avatarName = System.currentTimeMillis() + "." + extension;

                    String uploadDir = "src/main/resources/static/upload/avatars/";
                    File dir = new File(uploadDir);
                    if (!dir.exists()) dir.mkdirs();

                    // 🔥 xóa avatar cũ
                    if (user.getAvatar() != null) {
                        File oldFile = new File(uploadDir + user.getAvatar());
                        if (oldFile.exists()) oldFile.delete();
                    }

                    byte[] bytes = Base64.getDecoder().decode(base64Data);
                    FileOutputStream fos = new FileOutputStream(uploadDir + avatarName);
                    fos.write(bytes);
                    fos.close();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setAddress(request.getAddress());
            user.setAvatar(avatarName);

            // 🔥 password
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            }

            user.setUpdatedAt(LocalDateTime.now());

            userRepository.save(user);

            // 🔥 tạo lại token (giống Laravel)
            String token = jwtService.generateToken(user);

            // ❗ tránh lộ password
            user.setPassword(null);

            return ResponseEntity.ok(Map.of(
                "response", "success",
                "token", token,
                "Auth", user
            ));
        }
        
    

    
}
