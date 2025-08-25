package com.kancraone.erp_core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Slf4j
@SpringBootApplication
@EnableConfigurationProperties
@EnableJpaAuditing
public class KancraoneApplication {

	public static void main(String[] args) {
		try {
			log.info("Starting ERP Core Application...");
			ConfigurableApplicationContext context = SpringApplication.run(KancraoneApplication.class, args);
			log.info("ERP Core Application started successfully!");
			log.info("Swagger UI available at: http://localhost:8080/swagger-ui.html");
			log.info("API Docs available at: http://localhost:8080/api-docs");
			
			// Add shutdown hook for graceful shutdown
			Runtime.getRuntime().addShutdownHook(new Thread(() -> {
				log.info("Shutting down ERP Core Application...");
				context.close();
				log.info("ERP Core Application shutdown completed.");
			}));
		} catch (Exception e) {
			log.error("Failed to start ERP Core Application", e);
			System.exit(1);
		}
	}
}
