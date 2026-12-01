package com.api.smartfarm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@ConfigurationPropertiesScan("com.api.smartfarm.config.properties")
public class SmartFarmApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartFarmApplication.class, args);
		System.out.println("Xem API tại: http://localhost:8080/swagger-ui/index.html");
	}

}
