package io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String GENERATION_EVENTS_TOPIC = "generation-events";

    @Bean
    public NewTopic generationEventsTopic() {
        return TopicBuilder.name(GENERATION_EVENTS_TOPIC)
            .partitions(3)
            .replicas(1)
            .build();
    }
}
