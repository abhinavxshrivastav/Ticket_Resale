package com.example.ticketresale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.example.ticketresale")
public class TicketresaleApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketresaleApplication.class, args);
    }
}
