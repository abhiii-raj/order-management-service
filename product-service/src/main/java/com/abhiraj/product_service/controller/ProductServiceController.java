package com.abhiraj.product_service.controller;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/product")
public class ProductServiceController {
    @GetMapping("/health")
    public String getHealth(){
        return "Product Service is running";
    }
}
