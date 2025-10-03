package com.d2k.spring.boot.autoconfigure;

import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration properties for D2K (Delay to Kafka) integration.
 * <p>
 * This class provides comprehensive configuration options for D2K client,
 * including producer, consumer, template, and various operational settings.
 * <p>
 * The configuration follows Spring Boot's configuration properties pattern,
 * similar to
 * {@code org.springframework.boot.autoconfigure.kafka.KafkaProperties}.
 *
 * @author xiajuan96
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "spring.d2k")
public class D2kProperties {

    /**
     * D2K server bootstrap servers.
     */
    private String bootstrapServers = "localhost:8080";

    /**
     * Additional properties for D2K client configuration.
     */
    private final Map<String, String> properties = new HashMap<>();

    /**
     * Producer configuration.
     */
    @NestedConfigurationProperty
    private final Producer producer = new Producer();

    /**
     * Consumer configuration.
     */
    @NestedConfigurationProperty
    private final Consumer consumer = new Consumer();

    // Getters and Setters
    public String getBootstrapServers() {
        return bootstrapServers;
    }

    public void setBootstrapServers(String bootstrapServers) {
        this.bootstrapServers = bootstrapServers;
    }

    public Map<String, String> getProperties() {
        return properties;
    }

    public Producer getProducer() {
        return producer;
    }

    public Consumer getConsumer() {
        return consumer;
    }

    /**
     * Producer configuration properties.
     */
    public static class Producer {

        /**
         * Kafka bootstrap servers.
         */
        private String bootstrapServers;

        /**
         * Key serializer class.
         */
        private String keySerializer = "org.apache.kafka.common.serialization.StringSerializer";

        /**
         * Value serializer class.
         */
        private String valueSerializer = "org.apache.kafka.common.serialization.StringSerializer";

        /**
         * Client ID for the producer.
         */
        private String clientId;

        /**
         * Additional producer-specific properties.
         */
        private final Map<String, Object> properties = new HashMap<>();

        /**
         * Topic-specific delay configurations.
         */
        private final Map<String, Long> topicDelays = new HashMap<>();

        public String getKeySerializer() {
            return keySerializer;
        }

        public void setKeySerializer(String keySerializer) {
            this.keySerializer = keySerializer;
        }

        public String getValueSerializer() {
            return valueSerializer;
        }

        public void setValueSerializer(String valueSerializer) {
            this.valueSerializer = valueSerializer;
        }

        public Map<String, Object> getProperties() {
            return properties;
        }

        public Map<String, Long> getTopicDelays() {
            return topicDelays;
        }

        public String getBootstrapServers() {
            return bootstrapServers;
        }

        public void setBootstrapServers(String bootstrapServers) {
            this.bootstrapServers = bootstrapServers;
        }

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        /**
         * Build Kafka properties by merging default and custom properties.
         */
        public Map<String, Object> buildKafkaProperties() {
            Map<String, Object> kafkaProps = new HashMap<>();

            // 设置默认的Kafka Producer配置
            kafkaProps.put(ProducerConfig.RETRIES_CONFIG, 3);
            kafkaProps.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 30000);
            kafkaProps.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 120000);
            kafkaProps.put(ProducerConfig.ACKS_CONFIG, "all");
            kafkaProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
            kafkaProps.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 5);
            kafkaProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
            kafkaProps.put(ProducerConfig.LINGER_MS_CONFIG, 0);
            kafkaProps.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);

            kafkaProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, keySerializer);
            kafkaProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, valueSerializer);
            if (bootstrapServers != null) {
                kafkaProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            }

            // 设置默认的client.id，避免启动时的警告日志
            if (StringUtils.isNotEmpty(clientId)) {
                kafkaProps.put(ProducerConfig.CLIENT_ID_CONFIG, clientId);
            } else {
                kafkaProps.put(ProducerConfig.CLIENT_ID_CONFIG, "d2k-producer");
            }

            // 用户自定义配置会覆盖默认配置
            if (properties != null) {
                kafkaProps.putAll(properties);
            }
            return kafkaProps;
        }
    }

    /**
     * Consumer configuration properties.
     */
    public static class Consumer {
        /**
         * Consumer group ID.
         */
        private String groupId = "d2k-consumer-group";

        /**
         * Maximum number of records to fetch in a single poll.
         */
        private int maxPollRecords = 500;

        /**
         * Timeout for poll operations.
         */
        private Duration pollTimeout = Duration.ofSeconds(10);

        /**
         * Additional consumer-specific properties.
         */
        private final Map<String, Object> properties = new HashMap<>();

        /**
         * Whether async processing is enabled.
         */
        private boolean asyncProcessingEnabled = false;

        /**
         * Async core pool size.
         */
        private int asyncCorePoolSize = 2;

        /**
         * Async maximum pool size.
         */
        private int asyncMaximumPoolSize = 10;

        /**
         * Async keep alive time in seconds.
         */
        private long asyncKeepAliveTime = 60L;

        /**
         * Async queue capacity.
         */
        private int asyncQueueCapacity = 100;

        /**
         * Async rejected execution policy.
         */
        private String asyncRejectedExecutionPolicy = "CALLER_RUNS";

        /**
         * Consumer concurrency level.
         */
        private int concurrency = 1;

        /**
         * Bootstrap servers for consumer.
         */
        private String bootstrapServers;

        /**
         * Key deserializer class.
         */
        private String keyDeserializer = "org.apache.kafka.common.serialization.StringDeserializer";

        /**
         * Value deserializer class.
         */
        private String valueDeserializer = "org.apache.kafka.common.serialization.StringDeserializer";

        /**
         * Client ID for consumer.
         */
        private String clientId;

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public int getMaxPollRecords() {
            return maxPollRecords;
        }

        public void setMaxPollRecords(int maxPollRecords) {
            this.maxPollRecords = maxPollRecords;
        }

        public Duration getPollTimeout() {
            return pollTimeout;
        }

        public void setPollTimeout(Duration pollTimeout) {
            this.pollTimeout = pollTimeout;
        }

        public Map<String, Object> getProperties() {
            return properties;
        }

        public String getBootstrapServers() {
            return bootstrapServers;
        }

        public void setBootstrapServers(String bootstrapServers) {
            this.bootstrapServers = bootstrapServers;
        }

        public String getKeyDeserializer() {
            return keyDeserializer;
        }

        public void setKeyDeserializer(String keyDeserializer) {
            this.keyDeserializer = keyDeserializer;
        }

        public String getValueDeserializer() {
            return valueDeserializer;
        }

        public void setValueDeserializer(String valueDeserializer) {
            this.valueDeserializer = valueDeserializer;
        }

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        /**
         * Build Kafka properties by merging default and custom properties.
         */
        public Map<String, Object> buildKafkaProperties() {
            Map<String, Object> kafkaProps = new HashMap<>();

            // 设置基础配置
            if (bootstrapServers != null) {
                kafkaProps.put("bootstrap.servers", bootstrapServers);
            }
            if (keyDeserializer != null) {
                kafkaProps.put("key.deserializer", keyDeserializer);
            }
            if (valueDeserializer != null) {
                kafkaProps.put("value.deserializer", valueDeserializer);
            }
            if (groupId != null) {
                kafkaProps.put("group.id", groupId);
            }
            if (clientId != null) {
                kafkaProps.put("client.id", clientId);
            }

            // 添加自定义属性（可以覆盖默认配置）
            kafkaProps.putAll(properties);
            return kafkaProps;
        }

        public boolean isAsyncProcessingEnabled() {
            return asyncProcessingEnabled;
        }

        public void setAsyncProcessingEnabled(boolean asyncProcessingEnabled) {
            this.asyncProcessingEnabled = asyncProcessingEnabled;
        }

        public int getAsyncCorePoolSize() {
            return asyncCorePoolSize;
        }

        public void setAsyncCorePoolSize(int asyncCorePoolSize) {
            this.asyncCorePoolSize = asyncCorePoolSize;
        }

        public int getAsyncMaximumPoolSize() {
            return asyncMaximumPoolSize;
        }

        public void setAsyncMaximumPoolSize(int asyncMaximumPoolSize) {
            this.asyncMaximumPoolSize = asyncMaximumPoolSize;
        }

        public long getAsyncKeepAliveTime() {
            return asyncKeepAliveTime;
        }

        public void setAsyncKeepAliveTime(long asyncKeepAliveTime) {
            this.asyncKeepAliveTime = asyncKeepAliveTime;
        }

        public int getAsyncQueueCapacity() {
            return asyncQueueCapacity;
        }

        public void setAsyncQueueCapacity(int asyncQueueCapacity) {
            this.asyncQueueCapacity = asyncQueueCapacity;
        }

        public String getAsyncRejectedExecutionPolicy() {
            return asyncRejectedExecutionPolicy;
        }

        public void setAsyncRejectedExecutionPolicy(String asyncRejectedExecutionPolicy) {
            this.asyncRejectedExecutionPolicy = asyncRejectedExecutionPolicy;
        }

        /**
         * Get concurrency level for consumer.
         */
        public int getConcurrency() {
            return concurrency;
        }

        /**
         * Set concurrency level for consumer.
         */
        public void setConcurrency(int concurrency) {
            this.concurrency = concurrency;
        }
    }

}