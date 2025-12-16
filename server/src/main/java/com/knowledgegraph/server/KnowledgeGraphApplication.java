package com.knowledgegraph.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.cache.annotation.EnableCaching
public class KnowledgeGraphApplication {

	public static void main(String[] args) {
		SpringApplication.run(KnowledgeGraphApplication.class, args);
	}

}
