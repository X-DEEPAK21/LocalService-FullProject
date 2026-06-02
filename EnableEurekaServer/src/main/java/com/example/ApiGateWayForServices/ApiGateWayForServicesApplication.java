package com.example.ApiGateWayForServices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class ApiGateWayForServicesApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGateWayForServicesApplication.class, args);
	}

}
