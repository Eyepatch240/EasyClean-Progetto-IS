package it.unisa.nc30.EasyClean;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class EasyCleanApplication {
	public static void main(String[] args) {
		SpringApplication.run(EasyCleanApplication.class, args);
	}
}