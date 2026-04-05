package ru.example.monitoring.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@RestController
@RequestMapping("/api")
public class MyController {
    private final Counter requestsCounter;
    private final Counter error404Counter;
    private final Counter error500Counter;

    @Value("${app.memory-eater.size-mb:1000}")
    private int memorySizeMb;

    public MyController(MeterRegistry registry) {
        this.requestsCounter = Counter.builder("app.http_requests_total")
                .description("Total HTTP requests")
                .register(registry);
        this.error404Counter = Counter.builder("app.http_errors_404_total")
                .description("404 errors")
                .register(registry);
        this.error500Counter = Counter.builder("app.http_errors_500_total")
                .description("500 errors")
                .register(registry);
    }

    @GetMapping("/health")  // 200 OK
    public ResponseEntity<String> health() {
        requestsCounter.increment();
        return ResponseEntity.ok("OK");
    }

    @GetMapping("/not-found")  // 404
    public ResponseEntity<String> notFound() {
        error404Counter.increment();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not Found");
    }


    @GetMapping("/error")
    public ResponseEntity<String> serverError(@RequestParam(defaultValue = "false") boolean throwError) {
        if (throwError) {
            error500Counter.increment();
            throw new RuntimeException("Internal Server Error");
        }
        return ResponseEntity.ok("No error thrown");
    }

    @GetMapping("/eat-memory")  // Memory eater
    public ResponseEntity<String> eatMemory() {
        requestsCounter.increment();
        byte[] memoryHog = new byte[memorySizeMb * 1024 * 1024];
        new Random().nextBytes(memoryHog);
        return ResponseEntity.ok("Consumed " + memorySizeMb + "MB RAM");
    }

    @GetMapping("/requests-count")  // Кастомная метрика
    public ResponseEntity<String> getRequestsCount() {
        requestsCounter.increment();
        return ResponseEntity.ok("Total requests: check /actuator/prometheus");
    }
}

