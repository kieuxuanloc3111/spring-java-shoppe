package com.shoppe.spring_boot_shoppe.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shoppe.spring_boot_shoppe.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findTop6ByOrderByUpdatedAtDesc();
    List<Product> findByUserIdOrderByIdDesc(Long userId);
}