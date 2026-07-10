package com.hk.ticketbooking.app;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
public class TicketBookingApplication {

	public static void main(String[] args) {

		var context = SpringApplication.run(TicketBookingApplication.class, args);
		log.info("Application started with Active profiles: {}",
				(Object) context.getEnvironment().getActiveProfiles());
	}

}
