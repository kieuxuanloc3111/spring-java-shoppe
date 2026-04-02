package com.shoppe.spring_boot_shoppe.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
    private Integer level = 0;
}
