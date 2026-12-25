package com.example.springSecurity1;

import com.example.springSecurity1.entity.User;
import com.example.springSecurity1.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SpringSecurity1ApplicationTests {

	@Autowired
	private JwtService jwtService;

	@Test
	void contextLoads() {

		User user= new User(6L,"anuj@gmail.com","1234");

		String token = jwtService.generateToken(user);
		System.out.println(token);

		Long userId= jwtService.getUserIdFromToken(token);
		System.out.println(userId);

	}

}
