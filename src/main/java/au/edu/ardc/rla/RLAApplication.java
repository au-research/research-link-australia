package au.edu.ardc.rla;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RLAApplication {

	public static void main(String[] args) {
		SpringApplication.run(RLAApplication.class, args);
	}
}
