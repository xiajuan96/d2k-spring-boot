package com.d2k.spring.boot.autoconfigure.producer.template;

import com.d2k.producer.ConfigurableDelayProducer;
import com.d2k.producer.DelayCallback;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * D2K 可配置模板类
 * 提供基于配置的延迟消息发送功能，支持动态调整延迟参数
 * 基于 ConfigurableDelayProducer 实现预配置的延迟时间管理
 * 
 * @param <K> 键类型
 * @param <V> 值类型
 * @author xiajuan96
 */
public class ConfigurableD2kTemplate<K, V> extends BaseD2kTemplate<K, V> {

    private static final Logger logger = LoggerFactory.getLogger(ConfigurableD2kTemplate.class);

    private final ConfigurableDelayProducer<K, V> configurableDelayProducer;

    public ConfigurableD2kTemplate(ConfigurableDelayProducer<K, V> configurableDelayProducer) {
        super();
        this.configurableDelayProducer = configurableDelayProducer;
    }


    @Override
    protected void handleSendSuccess(String topic, long startTime) {
        long sendLatency = System.currentTimeMillis() - startTime;
        logger.debug("ConfigurableD2kTemplate send success: topic={}, sendLatency={}ms", 
                topic, sendLatency);
    }

    @Override
    protected void handleSendError(String topic, K key, V value, long delayMs, Exception exception, long startTime) {
        long sendLatency = System.currentTimeMillis() - startTime;
        logger.error("ConfigurableD2kTemplate send failed: topic={}, key={}, value={}, delayMs={}, sendLatency={}ms", 
                topic, key, value, delayMs, sendLatency, exception);
    }

    /**
     * 异步发送延迟消息（使用预配置的延迟时间）
     *
     * @param topic 主题
     * @param key 消息键
     * @param value 消息值
     * @return Future<RecordMetadata> 异步结果
     * @throws IllegalArgumentException 如果 topic 没有配置延迟时间
     */
    public Future<RecordMetadata> send(String topic, K key, V value) {
        return configurableDelayProducer.send(topic, key, value);
    }

    /**
     * 异步发送延迟消息（使用预配置的延迟时间，无键）
     *
     * @param topic 主题
     * @param value 消息值
     * @return Future<RecordMetadata> 异步结果
     * @throws IllegalArgumentException 如果 topic 没有配置延迟时间
     */
    public Future<RecordMetadata> send(String topic, V value) {
        return configurableDelayProducer.send(topic, value);
    }

    /**
     * 同步发送延迟消息（使用预配置的延迟时间）
     *
     * @param topic 主题
     * @param key 消息键
     * @param value 消息值
     * @return RecordMetadata 发送结果
     * @throws RuntimeException 如果发送失败
     * @throws IllegalArgumentException 如果 topic 没有配置延迟时间
     */
    public RecordMetadata sendSync(String topic, K key, V value) {
        try {
            return configurableDelayProducer.send(topic, key, value).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to send message synchronously", e);
        }
    }

    /**
     * 同步发送延迟消息（使用预配置的延迟时间，带超时）
     *
     * @param topic 主题
     * @param key 消息键
     * @param value 消息值
     * @param timeout 超时时间
     * @param unit 时间单位
     * @return RecordMetadata 发送结果
     * @throws RuntimeException 如果发送失败或超时
     * @throws IllegalArgumentException 如果 topic 没有配置延迟时间
     */
    public RecordMetadata sendSync(String topic, K key, V value, long timeout, TimeUnit unit) {
        try {
            return configurableDelayProducer.send(topic, key, value).get(timeout, unit);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            throw new RuntimeException("Failed to send message synchronously", e);
        }
    }


    /**
     * 同步发送延迟消息（使用预配置的延迟时间，无键）
     *
     * @param topic 主题
     * @param value 消息值
     * @return RecordMetadata 发送结果
     * @throws RuntimeException 如果发送失败
     * @throws IllegalArgumentException 如果 topic 没有配置延迟时间
     */
    public RecordMetadata sendSync(String topic, V value) {
        try {
            return configurableDelayProducer.send(topic, value).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to send message synchronously", e);
        }
    }



    // ========== D2kOperations 接口方法实现 ==========

    /**
     * 异步发送延迟消息（指定延迟时间）
     */
    @Override
    public Future<RecordMetadata> sendWithDelay(String topic, K key, V value, long delayMs) {
        return sendWithDelay(topic, key, value, delayMs, null);
    }

    /**
     * 异步发送延迟消息（指定延迟时间，带回调）
     */
    @Override
    public Future<RecordMetadata> sendWithDelay(String topic, K key, V value, long delayMs, DelayCallback callback) {
        long startTime = System.currentTimeMillis();
        
        try {
            Future<RecordMetadata> future = configurableDelayProducer.sendWithDelayMs(topic, key, value, delayMs);
            
            if (callback != null) {
                return new CallbackFuture(future, topic, key, value, delayMs, startTime, callback);
            } else {
                return new MetricsFuture(future, topic, key, value, delayMs, startTime);
            }
        } catch (Exception e) {
            if (callback != null) {
                callback.onFailure(e);
            }
            throw e;
        }
    }

    /**
     * 异步发送定时消息（指定投递时间戳）
     */
    @Override
    public Future<RecordMetadata> sendDeliverAt(String topic, K key, V value, long deliverAtEpochMs) {
        long currentTimeMs = System.currentTimeMillis();
        long delayMs = deliverAtEpochMs - currentTimeMs;
        if (delayMs < 0) {
            delayMs = 0; // 如果投递时间已过，立即发送
        }
        return this.sendWithDelay(topic, key, value, delayMs);
    }

    /**
     * 异步发送定时消息（指定投递时间戳，带回调）
     */
    @Override
    public Future<RecordMetadata> sendDeliverAt(String topic, K key, V value, long deliverAtEpochMs, DelayCallback callback) {
        long currentTimeMs = System.currentTimeMillis();
        long delayMs = deliverAtEpochMs - currentTimeMs;
        if (delayMs < 0) {
            delayMs = 0; // 如果投递时间已过，立即发送
        }
        return sendWithDelay(topic, key, value, delayMs, callback);
    }

    /**
     * 同步发送延迟消息（指定延迟时间）
     */
    @Override
    public RecordMetadata sendSyncWithDelay(String topic, K key, V value, long delayMs) {
        try {
            return this.sendWithDelay(topic, key, value, delayMs).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to send delay message synchronously", e);
        }
    }

    /**
     * 同步发送延迟消息（指定延迟时间，带超时）
     */
    @Override
    public RecordMetadata sendSyncWithDelay(String topic, K key, V value, long delayMs, long timeout, TimeUnit unit) {
        try {
            return this.sendWithDelay(topic, key, value, delayMs).get(timeout, unit);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            throw new RuntimeException("Failed to send delay message synchronously", e);
        }
    }

    /**
     * 同步发送定时消息（指定投递时间戳）
     */
    @Override
    public RecordMetadata sendSyncDeliverAt(String topic, K key, V value, long deliverAtEpochMs) {
        try {
            return sendDeliverAt(topic, key, value, deliverAtEpochMs).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to send deliver-at message synchronously", e);
        }
    }

    /**
     * 同步发送定时消息（指定投递时间戳，带超时）
     */
    @Override
    public RecordMetadata sendSyncDeliverAt(String topic, K key, V value, long deliverAtEpochMs, long timeout, TimeUnit unit) {
        try {
            return sendDeliverAt(topic, key, value, deliverAtEpochMs).get(timeout, unit);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            throw new RuntimeException("Failed to send deliver-at message synchronously", e);
        }
    }




    /**
     * 关闭生产者
     */
    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            try {
                if (configurableDelayProducer != null) {
                    configurableDelayProducer.close();
                }
            } catch (Exception e) {
                logger.error("Error closing ConfigurableDelayProducer", e);
            } finally {
                super.close();
            }
        }
    }
}