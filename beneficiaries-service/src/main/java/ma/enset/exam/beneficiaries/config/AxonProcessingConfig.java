package ma.enset.exam.beneficiaries.config;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.config.EventProcessingConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AxonProcessingConfig {

    /**
     * Subscribing processors update the read model before the command HTTP call returns.
     * That keeps the POC checks deterministic. Axon Server remains the event broker in Docker.
     */
    @Bean
    public ConfigurerModule subscribingProcessors() {
        return configurer -> configurer.eventProcessing(EventProcessingConfigurer::usingSubscribingEventProcessors);
    }
}
