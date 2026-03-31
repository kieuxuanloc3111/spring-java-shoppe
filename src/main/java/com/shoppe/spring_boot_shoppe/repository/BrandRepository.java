package com.shoppe.spring_boot_shoppe.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shoppe.spring_boot_shoppe.entity.Brand;

public interface BrandRepository extends JpaRepository<Brand,Long> {
    
}
