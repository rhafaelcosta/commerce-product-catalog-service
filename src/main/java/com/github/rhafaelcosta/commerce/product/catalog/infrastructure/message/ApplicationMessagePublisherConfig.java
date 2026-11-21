package com.github.rhafaelcosta.commerce.product.catalog.infrastructure.message;

import com.github.rhafaelcosta.commerce.product.catalog.application.category.ApplicationMessagePublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationMessagePublisherConfig {

    @Bean
    public ApplicationMessagePublisher applicationMessagePublisher(
            ApplicationEventPublisher applicationEventPublisher) {
        return applicationEventPublisher::publishEvent;
    }

}