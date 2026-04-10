package com.ramilastanli.silent_signals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
public class SilentSignalsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SilentSignalsApplication.class, args);
	}

}
