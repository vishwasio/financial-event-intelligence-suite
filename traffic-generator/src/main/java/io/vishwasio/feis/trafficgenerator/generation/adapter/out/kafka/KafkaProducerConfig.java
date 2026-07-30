package io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka;

import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

/**
 * Spring Boot's autoconfigured KafkaTemplate/ProducerFactory beans are
 * typed {@code <Object, Object>}, which does not satisfy constructor
 * injection asking for the more specific {@code KafkaTemplate<String, String>}.
 * This explicitly builds a correctly-typed pair from the bound
 * {@code spring.kafka.*} properties.
 */
@Configuration
public class KafkaProducerConfig {

//    @Bean
//    public ProducerFactory<String, String> stringProducerFactory(KafkaProperties kafkaProperties) {
//        return new DefaultKafkaProducerFactory<>(kafkaProperties.getProducer().buildProperties());
//    }
    @Bean
    public ProducerFactory<String, String> stringProducerFactory(KafkaProperties kafkaProperties) {
        return new DefaultKafkaProducerFactory<>(kafkaProperties.buildProducerProperties());
    }

    @Bean
    public KafkaTemplate<String, String> stringKafkaTemplate(ProducerFactory<String, String> stringProducerFactory) {
        return new KafkaTemplate<>(stringProducerFactory);
    }
}
