
package com.example.spare_parts_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class SparePartsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SparePartsServiceApplication.class, args);
    }
}
