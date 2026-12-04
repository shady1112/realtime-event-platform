package com.realtime.eventplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class RealtimeEventPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(RealtimeEventPlatformApplication.class, args);
    }
}
