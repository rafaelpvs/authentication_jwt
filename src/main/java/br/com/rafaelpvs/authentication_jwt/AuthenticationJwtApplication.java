package br.com.rafaelpvs.authentication_jwt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AuthenticationJwtApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthenticationJwtApplication.class, args);
	}

}
