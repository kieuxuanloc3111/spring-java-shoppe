package com.shoppe.spring_boot_shoppe.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String phone;
    private String address;
    private String avatar;        // base64 string
    private Integer level = 0;
}
