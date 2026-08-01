package com.hk.ticketbooking.app;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@Slf4j
@EnableCaching
public class TicketBookingApplication {

	public static void main(String[] args) {

		var context = SpringApplication.run(TicketBookingApplication.class, args);
		log.info("Application started with Active profiles: {}",
				(Object) context.getEnvironment().getActiveProfiles());
	}

}
