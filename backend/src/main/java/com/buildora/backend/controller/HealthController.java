package com.buildora.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController//Bu sınıfın HTTP isteklerini karşılayacağını Spring’e bildirir.
@RequestMapping("/api")//Sınıftaki adreslerin ortak başlangıcıdır.
public class HealthController {//

    @GetMapping("/health")//isteğini bu metoda yönlendirir.
    public String checkHealth() {
        return "Buildora API çalışıyor!";
    }
}