package com.d2k.spring.boot.autoconfigure.consumer.factory;

import com.d2k.consumer.AsyncProcessingConfig;
import com.d2k.consumer.DelayConsumerContainer;
import com.d2k.consumer.DelayItemHandler;
import com.d2k.spring.boot.autoconfigure.D2kProperties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * DelayConsumerContainer 工厂类
 * 用于在 Spring Boot 环境中创建和管理 DelayConsumerContainer 实例
 */
public class DelayConsumerContainerFactory {

    private final D2kProperties properties;

    public DelayConsumerContainerFactory(D2kProperties properties) {
        this.properties = properties;
    }

    /**
     * 创建 DelayConsumerContainer 实例
     *
     * @param topics           监听的主题
     * @param delayItemHandler 消息处理器
     * @param <K>              键类型
     * @param <V>              值类型
     * @return DelayConsumerContainer 实例
     */
    @SuppressWarnings("unchecked")
    public <K, V> DelayConsumerContainer<K, V> createContainer(
            Collection<String> topics,
            DelayItemHandler<K, V> delayItemHandler) {
        return createContainer(topics, delayItemHandler,
                (Deserializer<K>) new StringDeserializer(),
                (Deserializer<V>) new StringDeserializer());
    }

    /**
     * 创建 DelayConsumerContainer 实例（指定并发数）
     *
     * @param topics           监听的主题
     * @param delayItemHandler 消息处理器
     * @param concurrency      并发消费者数量
     * @param <K>              键类型
     * @param <V>              值类型
     * @return DelayConsumerContainer 实例
     */
    @SuppressWarnings("unchecked")
    public <K, V> DelayConsumerContainer<K, V> createContainer(
            Collection<String> topics,
            DelayItemHandler<K, V> delayItemHandler,
            int concurrency) {
        return createContainer(topics, delayItemHandler, concurrency,
                (Deserializer<K>) new StringDeserializer(),
                (Deserializer<V>) new StringDeserializer());
    }

    /**
     * 创建 DelayConsumerContainer 实例（指定并发数和异步配置）
     *
     * @param topics           监听的主题
     * @param delayItemHandler 消息处理器
     * @param concurrency      并发消费者数量
     * @param asyncConfig      异步处理配置
     * @param <K>              键类型
     * @param <V>              值类型
     * @return DelayConsumerContainer 实例
     */
    @SuppressWarnings("unchecked")
    public <K, V> DelayConsumerContainer<K, V> createContainer(
            Collection<String> topics,
            DelayItemHandler<K, V> delayItemHandler,
            int concurrency,
            AsyncProcessingConfig asyncConfig) {
        return createContainer(topics, delayItemHandler, concurrency, asyncConfig,
                (Deserializer<K>) new StringDeserializer(),
                (Deserializer<V>) new StringDeserializer());
    }

    /**
     * 创建 DelayConsumerContainer 实例（指定序列化器）
     *
     * @param topics            监听的主题
     * @param delayItemHandler  消息处理器
     * @param keyDeserializer   键反序列化器
     * @param valueDeserializer 值反序列化器
     * @param <K>               键类型
     * @param <V>               值类型
     * @return DelayConsumerContainer 实例
     */
    @SuppressWarnings("unchecked")
    public <K, V> DelayConsumerContainer<K, V> createContainer(
            Collection<String> topics,
            DelayItemHandler<K, V> delayItemHandler,
            Deserializer<K> keyDeserializer,
            Deserializer<V> valueDeserializer) {

        return createContainer(topics, delayItemHandler,
                properties.getConsumer().getConcurrency(),
                keyDeserializer, valueDeserializer);
    }

    /**
     * 创建 DelayConsumerContainer 实例（指定并发数和序列化器）
     *
     * @param topics            监听的主题
     * @param delayItemHandler  消息处理器
     * @param concurrency       并发消费者数量
     * @param keyDeserializer   键反序列化器
     * @param valueDeserializer 值反序列化器
     * @param <K>               键类型
     * @param <V>               值类型
     * @return DelayConsumerContainer 实例
     */
    public <K, V> DelayConsumerContainer<K, V> createContainer(
            Collection<String> topics,
            DelayItemHandler<K, V> delayItemHandler,
            int concurrency,
            Deserializer<K> keyDeserializer,
            Deserializer<V> valueDeserializer) {

        // 构建异步处理配置
        AsyncProcessingConfig asyncConfig = buildAsyncProcessingConfig();

        return createContainer(topics, delayItemHandler, concurrency, asyncConfig,
                keyDeserializer, valueDeserializer);
    }

    /**
     * 创建 DelayConsumerContainer 实例（完整参数版本）
     *
     * @param topics            监听的主题
     * @param delayItemHandler  消息处理器
     * @param concurrency       并发消费者数量
     * @param asyncConfig       异步处理配置
     * @param keyDeserializer   键反序列化器
     * @param valueDeserializer 值反序列化器
     * @param <K>               键类型
     * @param <V>               值类型
     * @return DelayConsumerContainer 实例
     */
    @SuppressWarnings("unchecked")
    public <K, V> DelayConsumerContainer<K, V> createContainer(
            Collection<String> topics,
            DelayItemHandler<K, V> delayItemHandler,
            int concurrency,
            AsyncProcessingConfig asyncConfig,
            Deserializer<K> keyDeserializer,
            Deserializer<V> valueDeserializer) {

        // 构建消费者配置
        Map<String, Object> configs = buildConsumerConfigs(keyDeserializer, valueDeserializer);

        return new DelayConsumerContainer<>(
                concurrency,
                configs,
                topics,
                delayItemHandler,
                asyncConfig
        );
    }

    /**
     * 构建消费者配置
     */
    private <K, V> Map<String, Object> buildConsumerConfigs(Deserializer<K> keyDeserializer, Deserializer<V> valueDeserializer) {
        Map<String, Object> map = properties.getConsumer().buildKafkaProperties();
        if (keyDeserializer != null) {
            map.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, keyDeserializer.getClass().getName());
        }
        if (valueDeserializer != null) {
            map.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, valueDeserializer.getClass().getName());
        }
        return map;
    }

    /**
     * 构建异步处理配置
     * 根据 Consumer 配置中的异步处理参数创建 AsyncProcessingConfig
     */
    private AsyncProcessingConfig buildAsyncProcessingConfig() {
        D2kProperties.Consumer consumerProps = properties.getConsumer();

        AsyncProcessingConfig config = new AsyncProcessingConfig();
        config.setEnabled(consumerProps.isAsyncProcessingEnabled());
        config.setCorePoolSize(consumerProps.getAsyncCorePoolSize());
        config.setMaximumPoolSize(consumerProps.getAsyncMaximumPoolSize());
        config.setKeepAliveTime(consumerProps.getAsyncKeepAliveTime());
        config.setQueueCapacity(consumerProps.getAsyncQueueCapacity());

        // 解析拒绝策略字符串
        try {
            AsyncProcessingConfig.RejectedExecutionPolicy policy =
                    AsyncProcessingConfig.RejectedExecutionPolicy.valueOf(
                            consumerProps.getAsyncRejectedExecutionPolicy().toUpperCase());
            config.setRejectedExecutionPolicy(policy);
        } catch (IllegalArgumentException e) {
            // 如果配置的策略无效，使用默认策略
            config.setRejectedExecutionPolicy(AsyncProcessingConfig.RejectedExecutionPolicy.CALLER_RUNS);
        }

        return config;
    }

}