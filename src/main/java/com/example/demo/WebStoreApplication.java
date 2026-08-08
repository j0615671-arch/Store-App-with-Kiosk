package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WebStoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(WebStoreApplication.class, args);
        System.out.println("\n=================================================");
        System.out.println(" 🌐 웹 키오스크 & 사장님 관리자 서버가 켜졌습니다! ");
        System.out.println(" 👉 손님용 키오스크: http://localhost:8080/kiosk");
        System.out.println(" 👉 사장님 관리자 앱: http://localhost:8080/manager");
        System.out.println("=================================================\n");
    }
}