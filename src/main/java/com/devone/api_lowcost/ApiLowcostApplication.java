package com.devone.api_lowcost;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties
public class ApiLowcostApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiLowcostApplication.class, args);
	}

}
