package com.d2k.spring.boot.autoconfigure.producer.template;

import com.d2k.producer.DelayCallback;
import org.apache.kafka.clients.producer.RecordMetadata;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * D2K 模板接口
 * 定义延迟消息发送的核心方法
 *
 * @param <K> 键类型
 * @param <V> 值类型
 * @author xiajuan96
 */
public interface D2kOperations<K, V> {

    // ========== 异步发送方法 ==========

    /**
     * 便捷发送消息（立即发送）
     *
     * @param topic 主题
     * @param key   消息键
     * @param value 消息值
     */
    default Future<RecordMetadata> send(String topic, K key, V value) {
        throw new UnsupportedOperationException("send method is not implemented");
    }

    /**
     * 便捷发送消息（立即发送，带回调）
     *
     * @param topic    主题
     * @param key      消息键
     * @param value    消息值
     * @param callback 发送结果回调
     */
    default Future<RecordMetadata> send(String topic, K key, V value, DelayCallback callback) {
        throw new UnsupportedOperationException("send method with callback is not implemented");
    }

    /**
     * 便捷发送延迟消息（指定延迟时间）
     *
     * @param topic   主题
     * @param key     消息键
     * @param value   消息值
     * @param delayMs 延迟时间（毫秒）
     */
    default Future<RecordMetadata> sendWithDelay(String topic, K key, V value, long delayMs) {
        throw new UnsupportedOperationException("sendWithDelay method  is not implemented");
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
    default Future<RecordMetadata> sendWithDelay(String topic, K key, V value, long delayMs, DelayCallback callback) {
        throw new UnsupportedOperationException("sendWithDelay method with callback is not implemented");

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
    default Future<RecordMetadata> sendDeliverAt(String topic, K key, V value, long deliverAtEpochMs) {
        throw new UnsupportedOperationException("sendDeliverAt method is not implemented");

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
    default Future<RecordMetadata> sendDeliverAt(String topic, K key, V value, long deliverAtEpochMs, DelayCallback callback) {
        throw new UnsupportedOperationException("sendDeliverAt method with callback is not implemented");

    }

    // ========== 同步发送方法 ==========

    /**
     * 同步发送消息（立即发送）
     *
     * @param topic 主题
     * @param key   消息键
     * @param value 消息值
     * @return RecordMetadata 发送结果
     */
    default RecordMetadata sendSync(String topic, K key, V value) throws ExecutionException, InterruptedException {
        return send(topic, key, value).get();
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
    default RecordMetadata sendSync(String topic, K key, V value, long timeout, TimeUnit unit) throws ExecutionException, InterruptedException, TimeoutException {
        return send(topic, key, value).get(timeout, unit);
    }

    /**
     * 同步发送延迟消息（指定延迟时间）
     *
     * @param topic   主题
     * @param key     消息键
     * @param value   消息值
     * @param delayMs 延迟时间（毫秒）
     * @return RecordMetadata 发送结果
     */
    default RecordMetadata sendSyncWithDelay(String topic, K key, V value, long delayMs) throws ExecutionException, InterruptedException {
        return sendWithDelay(topic, key, value, delayMs).get();
    }

    /**
     * 同步发送延迟消息（指定延迟时间，带超时）
     *
     * @param topic   主题
     * @param key     消息键
     * @param value   消息值
     * @param delayMs 延迟时间（毫秒）
     * @param timeout 超时时间
     * @param unit    时间单位
     * @return RecordMetadata 发送结果
     */
    default RecordMetadata sendSyncWithDelay(String topic, K key, V value, long delayMs, long timeout, TimeUnit unit) throws ExecutionException, InterruptedException, TimeoutException {
        return sendWithDelay(topic, key, value, delayMs).get(timeout, unit);
    }

    /**
     * 同步发送定时消息（指定投递时间戳）
     *
     * @param topic            主题
     * @param key              消息键
     * @param value            消息值
     * @param deliverAtEpochMs 投递时间戳（毫秒）
     * @return RecordMetadata 发送结果
     */
    default RecordMetadata sendSyncDeliverAt(String topic, K key, V value, long deliverAtEpochMs) throws ExecutionException, InterruptedException {
        return sendDeliverAt(topic, key, value, deliverAtEpochMs).get();
    }

    /**
     * 同步发送定时消息（指定投递时间戳，带超时）
     *
     * @param topic            主题
     * @param key              消息键
     * @param value            消息值
     * @param deliverAtEpochMs 投递时间戳（毫秒）
     * @param timeout          超时时间
     * @param unit             时间单位
     * @return RecordMetadata 发送结果
     */
    default RecordMetadata sendSyncDeliverAt(String topic, K key, V value, long deliverAtEpochMs, long timeout, TimeUnit unit) throws ExecutionException, InterruptedException, TimeoutException {
        return sendDeliverAt(topic, key, value, deliverAtEpochMs).get(timeout, unit);
    }


    /**
     * 关闭模板，释放资源
     */
    void close();
}