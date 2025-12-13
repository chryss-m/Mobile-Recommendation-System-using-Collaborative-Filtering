package com.app.reco.reco_be;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


@SpringBootApplication
@EnableConfigurationProperties({
		com.app.reco.reco_be.geoapify.GeoapifyProperties.class,
		com.app.reco.reco_be.ticketmaster.TicketmasterProperties.class
})
@EnableJpaRepositories(basePackages = "com.app.reco.reco_be.repo")
@EntityScan(basePackages = "com.app.reco.reco_be.entity")
public class RecoBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(RecoBackendApplication.class, args);
	}
} 