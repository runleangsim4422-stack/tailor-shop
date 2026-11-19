package com.leangsim.tailorshop.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final BootstrapService bootstrapService;

    @Override
    public void run(String... args) {
        bootstrapService.seed();
    }
}