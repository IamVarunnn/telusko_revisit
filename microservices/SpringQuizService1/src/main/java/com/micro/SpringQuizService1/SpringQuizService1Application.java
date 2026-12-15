package com.micro.SpringQuizService1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class SpringQuizService1Application {

	public static void main(String[] args) {
		SpringApplication.run(SpringQuizService1Application.class, args);
	}

}
