package com.shoppe.spring_boot_shoppe.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ProductRequest  {
    private String name;
    private BigDecimal price;
    private Long category;
    private Long brand;
    private Boolean status; // true / false
    private BigDecimal sale;
    private String company;
    private String detail;
    private Long user_id;
}
