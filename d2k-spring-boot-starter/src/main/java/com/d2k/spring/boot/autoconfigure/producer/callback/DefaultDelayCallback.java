package com.d2k.spring.boot.autoconfigure.producer.callback;

import com.d2k.producer.DelayCallback;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 默认的 D2K 发送回调实现
 * 提供基础的日志记录和错误处理功能
 * 
 * @author xiajuan96
 */
public class DefaultDelayCallback implements DelayCallback {

    private static final Logger logger = LoggerFactory.getLogger(DefaultDelayCallback.class);

    private final String topic;
    private final Object key;
    private final Object value;
    private final long delayMs;
    private final long startTime;

    public DefaultDelayCallback(String topic, Object key, Object value, long delayMs, long startTime) {
        this.topic = topic;
        this.key = key;
        this.value = value;
        this.delayMs = delayMs;
        this.startTime = startTime;
    }

    @Override
    public void onSuccess(RecordMetadata result) {
        long latency = System.currentTimeMillis() - startTime;
        
        if (logger.isDebugEnabled()) {
            logger.debug("D2K message sent successfully - Topic: {}, Partition: {}, Offset: {}, Delay: {}ms, Latency: {}ms",
                    result.topic(), result.partition(), result.offset(), delayMs, latency);
        } else if (logger.isInfoEnabled()) {
            logger.info("D2K message sent to topic '{}' with delay {}ms (latency: {}ms)", 
                    topic, delayMs, latency);
        }
    }

    @Override
    public void onFailure(Exception exception) {
        long latency = System.currentTimeMillis() - startTime;
        
        logger.error("Failed to send D2K message - Topic: {}, Key: {}, Delay: {}ms, Latency: {}ms, Error: {}",
                topic, key, delayMs, latency, exception.getMessage(), exception);
    }

    /**
     * 获取主题
     */
    public String getTopic() {
        return topic;
    }

    /**
     * 获取消息键
     */
    public Object getKey() {
        return key;
    }

    /**
     * 获取消息值
     */
    public Object getValue() {
        return value;
    }

    /**
     * 获取延迟时间
     */
    public long getDelayMs() {
        return delayMs;
    }

    /**
     * 获取开始时间
     */
    public long getStartTime() {
        return startTime;
    }
}