package com.MessageQueue.mqs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class MqsApplication {

	public static void main(String[] args) {
		SpringApplication.run(MqsApplication.class, args);
	}

}
