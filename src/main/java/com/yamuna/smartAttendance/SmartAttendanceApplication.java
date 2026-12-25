package com.yamuna.smartAttendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication

public class SmartAttendanceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartAttendanceApplication.class, args);
	}
}
