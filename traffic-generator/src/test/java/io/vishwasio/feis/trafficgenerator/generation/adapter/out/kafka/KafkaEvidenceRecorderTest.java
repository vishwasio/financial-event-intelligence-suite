package io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka;

import io.vishwasio.feis.trafficgenerator.generation.domain.CustomerId;
import io.vishwasio.feis.trafficgenerator.generation.domain.event.CustomerCreated;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static io.vishwasio.feis.trafficgenerator.generation.adapter.out.kafka.KafkaTopicConfig.GENERATION_EVENTS_TOPIC;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class KafkaEvidenceRecorderTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(
        DockerImageName.parse("confluentinc/cp-kafka:7.4.0"))
        .withKraft();

    private KafkaEvidenceRecorder recorder;
    private Consumer<String, String> consumer;

    @BeforeEach
    void setUp() {
        Map<String, Object> producerProps = KafkaTestUtils.producerProps(kafka.getBootstrapServers());
        producerProps.put(org.apache.kafka.clients.producer.ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
            org.apache.kafka.common.serialization.StringSerializer.class);
        producerProps.put(org.apache.kafka.clients.producer.ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
            org.apache.kafka.common.serialization.StringSerializer.class);
        DefaultKafkaProducerFactory<String, String> producerFactory = new DefaultKafkaProducerFactory<>(producerProps);
        KafkaTemplate<String, String> kafkaTemplate = new KafkaTemplate<>(producerFactory);
        recorder = new KafkaEvidenceRecorder(kafkaTemplate, JsonMapper.builder().build());

        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(
            kafka.getBootstrapServers(), "test-group", "true");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumer = new KafkaConsumer<>(consumerProps);
        consumer.subscribe(List.of(GENERATION_EVENTS_TOPIC));
    }

    @AfterEach
    void tearDown() {
        if (consumer != null) {
            consumer.close();
        }
    }

    @Test
    void record_customerCreated_publishesToTopic() {
        CustomerId customerId = CustomerId.generate();
        recorder.record(new CustomerCreated(customerId, "Jordan Ellis", Instant.now()));

        ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(
            consumer, GENERATION_EVENTS_TOPIC, Duration.ofSeconds(10));

        assertThat(record.key()).isEqualTo(customerId.value().toString());
        assertThat(record.value()).contains("CustomerCreated").contains("Jordan Ellis");
    }
}
