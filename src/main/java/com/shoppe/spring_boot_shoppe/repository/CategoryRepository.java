package com.shoppe.spring_boot_shoppe.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shoppe.spring_boot_shoppe.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long>{
    
}
