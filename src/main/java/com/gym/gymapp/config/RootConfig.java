package com.gym.gymapp.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan(basePackages = {
        "com.gym.gymapp.service",
        "com.gym.gymapp.repository",
        "com.gym.gymapp.util",
        "com.gym.gymapp.exception"
})
@Import(PersistenceConfig.class)
public class RootConfig { }
