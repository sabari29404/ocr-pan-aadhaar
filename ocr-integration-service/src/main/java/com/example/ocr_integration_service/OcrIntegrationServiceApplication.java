package com.example.ocr_integration_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class OcrIntegrationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OcrIntegrationServiceApplication.class, args);
	}

}
