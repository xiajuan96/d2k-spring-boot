package com.d2k.spring.boot.test;

import com.d2k.spring.boot.autoconfigure.D2kProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试 D2kProperties 对 Kafka 原生配置参数的支持
 * 验证基础配置、扩展配置、自定义配置的正确性
 * 以及扩展配置覆盖基础配置的功能
 */
public class ExtendedConfigurationTest {

    @Test
    public void testProducerExtendedConfiguration() {
        // 创建配置属性
        Map<String, Object> properties = new HashMap<>();
        
        // 基础配置
        properties.put("d2k.producer.bootstrap-servers", "localhost:9092");
        properties.put("d2k.producer.key-serializer", "org.apache.kafka.common.serialization.StringSerializer");
        properties.put("d2k.producer.value-serializer", "org.apache.kafka.common.serialization.StringSerializer");
        
        // 扩展配置 - Kafka 原生参数
        properties.put("d2k.producer.properties.acks", "all");
        properties.put("d2k.producer.properties.retries", 3);
        properties.put("d2k.producer.properties.batch.size", 16384);
        properties.put("d2k.producer.properties.linger.ms", 1);
        properties.put("d2k.producer.properties.compression.type", "gzip");
        properties.put("d2k.producer.properties.enable.idempotence", true);
        properties.put("d2k.producer.properties.security.protocol", "SASL_SSL");
        properties.put("d2k.producer.properties.sasl.mechanism", "PLAIN");
        properties.put("d2k.producer.properties.client.id", "test-client");
        
        // D2K 自定义配置
        properties.put("d2k.producer.max-retry-attempts", 5);
        properties.put("d2k.producer.retry-delay-ms", 1000L);
        properties.put("d2k.producer.request-timeout-ms", 30000L);
        properties.put("d2k.producer.async-send-enabled", true);
        properties.put("d2k.producer.async-send-pool-size", 10);
        properties.put("d2k.producer.topic-delays.order-topic", 30000L);
        properties.put("d2k.producer.topic-delays.payment-topic", 60000L);
        
        // delayProducer 配置
        properties.put("d2k.producer.delay-producer.core-pool-size", 2);
        properties.put("d2k.producer.delay-producer.max-pool-size", 4);
        properties.put("d2k.producer.delay-producer.keep-alive-time", 60);
        properties.put("d2k.producer.delay-producer.queue-capacity", 100);
        properties.put("d2k.producer.delay-producer.batch-size", 5000);
        properties.put("d2k.producer.delay-producer.flush-interval", 1000);
        properties.put("d2k.producer.delay-producer.retry-attempts", 3);
        properties.put("d2k.producer.delay-producer.retry-delay", 1000);

        ConfigurationPropertySource source = new MapConfigurationPropertySource(properties);
        Binder binder = new Binder(source);
        D2kProperties d2kProperties = binder.bind("d2k", D2kProperties.class).get();

        // 验证基础配置
        D2kProperties.Producer producer = d2kProperties.getProducer();
        assertEquals("localhost:9092", producer.getBootstrapServers());
        assertEquals("org.apache.kafka.common.serialization.StringSerializer", producer.getKeySerializer());
        assertEquals("org.apache.kafka.common.serialization.StringSerializer", producer.getValueSerializer());

        // 验证扩展配置
        Map<String, Object> extendedProps = producer.getProperties();
        assertEquals("all", extendedProps.get("acks"));
        assertEquals(3, extendedProps.get("retries"));
        assertEquals(16384, extendedProps.get("batch.size"));
        assertEquals(1, extendedProps.get("linger.ms"));
        assertEquals("gzip", extendedProps.get("compression.type"));
        assertTrue((Boolean) extendedProps.get("enable.idempotence"));
        assertEquals("SASL_SSL", extendedProps.get("security.protocol"));
        assertEquals("PLAIN", extendedProps.get("sasl.mechanism"));
        assertEquals("test-client", extendedProps.get("client.id"));


        
        Map<String, Long> topicDelays = producer.getTopicDelays();
        assertEquals(30000L, topicDelays.get("order-topic"));
        assertEquals(60000L, topicDelays.get("payment-topic"));


    }

    @Test
    public void testConsumerExtendedConfiguration() {
        // 创建配置属性
        Map<String, Object> properties = new HashMap<>();
        
        // 基础配置
        properties.put("d2k.consumer.bootstrap-servers", "localhost:9092");
        properties.put("d2k.consumer.group-id", "test-group");
        properties.put("d2k.consumer.key-deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        properties.put("d2k.consumer.value-deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        
        // 扩展配置 - Kafka 原生参数
        properties.put("d2k.consumer.properties.enable.auto.commit", false);
        properties.put("d2k.consumer.properties.auto.commit.interval.ms", 1000);
        properties.put("d2k.consumer.properties.session.timeout.ms", 45000);
        properties.put("d2k.consumer.properties.max.poll.records", 1000);
        properties.put("d2k.consumer.properties.auto.offset.reset", "earliest");
        properties.put("d2k.consumer.properties.isolation.level", "read_committed");
        properties.put("d2k.consumer.properties.security.protocol", "SASL_SSL");
        properties.put("d2k.consumer.properties.sasl.mechanism", "PLAIN");
        properties.put("d2k.consumer.properties.exclude.internal.topics", true);
        
        // D2K 自定义配置
        properties.put("d2k.consumer.concurrency", 3);
        properties.put("d2k.consumer.async-processing-enabled", true);
        properties.put("d2k.consumer.async-core-pool-size", 4);
        properties.put("d2k.consumer.topic-delays.order-topic", 30000L);
        
        // delayConsumerRunnable 配置
        properties.put("d2k.consumer.delay-consumer-runnable.core-pool-size", 2);
        properties.put("d2k.consumer.delay-consumer-runnable.maximum-pool-size", 4);
        properties.put("d2k.consumer.delay-consumer-runnable.keep-alive-time", 60);
        properties.put("d2k.consumer.delay-consumer-runnable.queue-capacity", 100);
        properties.put("d2k.consumer.delay-consumer-runnable.batch-size", 5000);
        properties.put("d2k.consumer.delay-consumer-runnable.flush-interval", 1000);
        properties.put("d2k.consumer.delay-consumer-runnable.retry-attempts", 3);
        properties.put("d2k.consumer.delay-consumer-runnable.retry-delay", 1000);

        ConfigurationPropertySource source = new MapConfigurationPropertySource(properties);
        Binder binder = new Binder(source);
        D2kProperties d2kProperties = binder.bind("d2k", D2kProperties.class).get();

        // 验证基础配置
        D2kProperties.Consumer consumer = d2kProperties.getConsumer();
        assertEquals("localhost:9092", consumer.getBootstrapServers());
        assertEquals("test-group", consumer.getGroupId());

        // 验证扩展配置
        Map<String, Object> extendedProps = consumer.getProperties();
        assertFalse((Boolean) extendedProps.get("enable.auto.commit"));
        assertEquals(1000, extendedProps.get("auto.commit.interval.ms"));
        assertEquals(45000, extendedProps.get("session.timeout.ms"));
        assertEquals(1000, extendedProps.get("max.poll.records"));
        assertEquals("earliest", extendedProps.get("auto.offset.reset"));
        assertEquals("read_committed", extendedProps.get("isolation.level"));
        assertEquals("SASL_SSL", extendedProps.get("security.protocol"));
        assertEquals("PLAIN", extendedProps.get("sasl.mechanism"));
        assertTrue((Boolean) extendedProps.get("exclude.internal.topics"));

        // 验证 D2K 自定义配置
        assertEquals(3, consumer.getConcurrency());
        assertTrue(consumer.isAsyncProcessingEnabled());
        assertEquals(4, consumer.getAsyncCorePoolSize());

    }

    @Test
    public void testExtendedPropertiesOverrideBaseProperties() {
        // 测试扩展配置覆盖基础配置的功能
        Map<String, Object> properties = new HashMap<>();
        properties.put("d2k.producer.bootstrap-servers", "localhost:9092");
        
        // 通过扩展配置覆盖基础配置
        properties.put("d2k.producer.properties.bootstrap.servers", "prod-server:9092");
        properties.put("d2k.producer.properties.retries", 10);

        ConfigurationPropertySource source = new MapConfigurationPropertySource(properties);
        Binder binder = new Binder(source);
        D2kProperties d2kProperties = binder.bind("d2k", D2kProperties.class).get();

        // 验证扩展配置中的参数
        Map<String, Object> extendedProps = d2kProperties.getProducer().getProperties();
        assertEquals("prod-server:9092", extendedProps.get("bootstrap.servers"));
        assertEquals(10, extendedProps.get("retries"));
    }
}