package com.pccwglobal.epicor.proxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.annotation.PostConstruct;
import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class EpicorProxyApApplication {

	public static void main(String[] args) {
		SpringApplication.run(EpicorProxyApApplication.class, args);
	}

	@PostConstruct
	public void changeTimezone() {
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Hong_Kong"));
	}
}
