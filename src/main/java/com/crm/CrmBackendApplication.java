package com.crm;

import java.time.LocalDateTime;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CrmBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(CrmBackendApplication.class, args);
//		System.out.println("Java Time = " + LocalDateTime.now());
//		System.out.println("Java Zone = " + java.time.ZoneId.systemDefault());
	}
	

	

}
