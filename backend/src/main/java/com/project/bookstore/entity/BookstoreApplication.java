package com.project.bookstore.entity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookstoreApplication {

	public static void main(String[] args) throws Exception {
		Database.init();
		SpringApplication.run(BookstoreApplication.class, args);
	}

}
