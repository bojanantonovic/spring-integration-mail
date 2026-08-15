package ch.antonovic.springintegrationmail;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.integration.annotation.IntegrationComponentScan;

@SpringBootApplication
@IntegrationComponentScan
public class SpringIntegrationMailApplication {

	static void main(String[] args) {
		SpringApplication.run(SpringIntegrationMailApplication.class, args);
	}

}
