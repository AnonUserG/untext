package net.example.untext;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class UntextApplication {

	public static void main(String[] args) {
		SpringApplication.run(UntextApplication.class, args);
	}

}
