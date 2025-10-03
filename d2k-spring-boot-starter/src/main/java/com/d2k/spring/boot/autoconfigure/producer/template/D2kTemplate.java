package com.d2k.spring.boot.autoconfigure.producer.template;

import com.d2k.producer.DelayCallback;
import com.d2k.producer.DelayProducer;
import com.d2k.spring.boot.autoconfigure.D2kProperties;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * D2K 模板类
 *
 * @param <K> 键类型
 * @param <V> 值类型
 * @author xiajuan96
 */
public class D2kTemplate<K, V> extends BaseD2kTemplate<K, V> {

    private static final Logger logger = LoggerFactory.getLogger(D2kTemplate.class);

    private final DelayProducer<K, V> delayProducer;

    public D2kTemplate(DelayProducer<K, V> delayProducer,
                       D2kProperties configuration) {
        super();
        this.delayProducer = delayProducer;
        // 在字段初始化完成后初始化回调执行器
    }

    // ========== 增强的异步发送方法 ==========

    /**
     * 异步发送消息（立即发送）
     *
     * @param topic 主题
     * @param key   消息键
     * @param value 消息值
     * @return Future<RecordMetadata> 异步结果
     */
    @Override
    public Future<RecordMetadata> send(String topic, K key, V value) {
        throw new UnsupportedOperationException("D2kTemplate不支持不包含延迟时间的消息发送方式，请使用sendAsyncWithDelay或sendAsyncDeliverAt方法");
    }

    /**
     * 异步发送消息（立即发送，带回调）
     *
     * @param topic    主题
     * @param key      消息键
     * @param value    消息值
     * @param callback 发送结果回调
     * @return Future<RecordMetadata> 异步结果
     */
    @Override
    public Future<RecordMetadata> send(String topic, K key, V value, DelayCallback callback) {
        throw new UnsupportedOperationException("D2kTemplate不支持不包含延迟时间的消息发送方式，请使用sendAsyncWithDelay或sendAsyncDeliverAt方法");
    }

    /**
     * 异步发送延迟消息（指定延迟时间）
     *
     * @param topic   主题
     * @param key     消息键
     * @param value   消息值
     * @param delayMs 延迟时间（毫秒）
     * @return Future<RecordMetadata> 异步结果
     */
    public Future<RecordMetadata> sendWithDelay(String topic, K key, V value, long delayMs) {
        return sendWithDelay(topic, key, value, delayMs, null);
    }

    /**
     * 异步发送延迟消息（指定延迟时间，带回调）
     *
     * @param topic    主题
     * @param key      消息键
     * @param value    消息值
     * @param delayMs  延迟时间（毫秒）
     * @param callback 发送结果回调
     * @return Future<RecordMetadata> 异步结果
     */
    public Future<RecordMetadata> sendWithDelay(String topic, K key, V value, long delayMs,
                                                DelayCallback callback) {
        validateSendParameters(topic, delayMs);

        long startTime = System.currentTimeMillis();

        try {
            return delayProducer.sendWithDelay(topic, key, value, delayMs, callback);
        } catch (Exception e) {
            handleSendError(topic, key, value, delayMs, e, startTime);
            throw e;
        }
    }

    /**
     * 异步发送定时消息（指定投递时间戳）
     *
     * @param topic            主题
     * @param key              消息键
     * @param value            消息值
     * @param deliverAtEpochMs 投递时间戳（毫秒）
     * @return Future<RecordMetadata> 异步结果
     */
    public Future<RecordMetadata> sendDeliverAt(String topic, K key, V value, long deliverAtEpochMs) {
        return sendDeliverAt(topic, key, value, deliverAtEpochMs, null);
    }

    /**
     * 异步发送定时消息（指定投递时间戳，带回调）
     *
     * @param topic            主题
     * @param key              消息键
     * @param value            消息值
     * @param deliverAtEpochMs 投递时间戳（毫秒）
     * @param callback         发送结果回调
     * @return Future<RecordMetadata> 异步结果
     */
    public Future<RecordMetadata> sendDeliverAt(String topic, K key, V value, long deliverAtEpochMs,
                                                DelayCallback callback) {
        long delayMs = deliverAtEpochMs - System.currentTimeMillis();
        validateSendParameters(topic, delayMs);

        long startTime = System.currentTimeMillis();


        try {
            return sendDeliverAt(topic, key, value, deliverAtEpochMs, callback);
        } catch (Exception e) {
            handleSendError(topic, key, value, delayMs, e, startTime);
            throw e;
        }
    }

    // ========== 增强的同步发送方法 ==========

    /**
     * 同步发送消息（立即发送）
     *
     * @param topic 主题
     * @param key   消息键
     * @param value 消息值
     * @return RecordMetadata 发送结果
     */
    @Override
    public RecordMetadata sendSync(String topic, K key, V value) {
        throw new UnsupportedOperationException("D2kTemplate不支持不包含延迟时间的消息发送方式，请使用sendSyncWithDelay或sendSyncDeliverAt方法");
    }

    /**
     * 同步发送消息（立即发送，带超时）
     *
     * @param topic   主题
     * @param key     消息键
     * @param value   消息值
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return RecordMetadata 发送结果
     */
    @Override
    public RecordMetadata sendSync(String topic, K key, V value, long timeout, TimeUnit unit) {
        throw new UnsupportedOperationException("D2kTemplate不支持不包含延迟时间的消息发送方式，请使用sendSyncWithDelay或sendSyncDeliverAt方法");
    }

    // ========== 工具方法 ==========

    /**
     * 验证发送参数
     */
    private void validateSendParameters(String topic, long delayMs) {
        if (!StringUtils.hasText(topic)) {
            throw new IllegalArgumentException("Topic cannot be null or empty");
        }
        if (delayMs < 0) {
            throw new IllegalArgumentException("Delay time cannot be negative");
        }
    }

    /**
     * 处理发送成功
     */
    @Override
    protected void handleSendSuccess(String topic, long startTime) {
        long latency = System.currentTimeMillis() - startTime;

    }

    /**
     * 处理发送错误
     */
    @Override
    protected void handleSendError(String topic, K key, V value, long delayMs, Exception e, long startTime) {
        long latency = System.currentTimeMillis() - startTime;
        String errorType = e.getClass().getSimpleName();


        // 简化的错误处理
        logger.error("Failed to send D2K message to topic '{}' with delay {}ms: {}", topic, delayMs, e.getMessage(), e);
    }

    /**
     * 关闭模板
     */
    @Override
    public void close() {
        super.close();
        delayProducer.close();
    }


}