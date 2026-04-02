package com.shoppe.spring_boot_shoppe;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {
        SecurityAutoConfiguration.class,
        UserDetailsServiceAutoConfiguration.class
})
public class SpringBootShoppeApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBootShoppeApplication.class, args);
	}

}
