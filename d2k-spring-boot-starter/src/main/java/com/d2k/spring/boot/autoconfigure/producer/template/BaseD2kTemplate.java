package com.d2k.spring.boot.autoconfigure.producer.template;

import com.d2k.producer.DelayCallback;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * D2K 模板抽象基类
 * 包含D2kTemplate和ConfigurableD2kTemplate的公共属性和方法
 * 提供回调执行器、内部类和通用方法的实现
 *
 * @param <K> 键类型
 * @param <V> 值类型
 * @author xiajuan96
 */
public abstract class BaseD2kTemplate<K, V> implements D2kOperations<K, V> {

    private static final Logger logger = LoggerFactory.getLogger(BaseD2kTemplate.class);

    protected final AtomicBoolean closed = new AtomicBoolean(false);

    protected BaseD2kTemplate() {
        // 延迟初始化执行器，避免在子类字段初始化前调用
    }

    /**
     * 关闭模板，释放资源
     */
    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            logger.info("Closing BaseD2kTemplate...");

            logger.info("BaseD2kTemplate closed successfully");
        }
    }



    // ========== 内部类 ==========

    /**
     * 带监控的 Future 包装器
     */
    protected class MetricsFuture implements Future<RecordMetadata> {
        private final Future<RecordMetadata> delegate;
        private final String topic;
        private final K key;
        private final V value;
        private final long delayMs;
        private final long startTime;

        public MetricsFuture(Future<RecordMetadata> delegate, String topic, K key, V value, long delayMs, long startTime) {
            this.delegate = delegate;
            this.topic = topic;
            this.key = key;
            this.value = value;
            this.delayMs = delayMs;
            this.startTime = startTime;
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            return delegate.cancel(mayInterruptIfRunning);
        }

        @Override
        public boolean isCancelled() {
            return delegate.isCancelled();
        }

        @Override
        public boolean isDone() {
            return delegate.isDone();
        }

        @Override
        public RecordMetadata get() throws InterruptedException, ExecutionException {
            try {
                RecordMetadata result = delegate.get();
                handleSendSuccess(topic, startTime);
                return result;
            } catch (Exception e) {
                handleSendError(topic, key, value, delayMs, e, startTime);
                throw e;
            }
        }

        @Override
        public RecordMetadata get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
            try {
                RecordMetadata result = delegate.get(timeout, unit);
                handleSendSuccess(topic, startTime);
                return result;
            } catch (Exception e) {
                handleSendError(topic, key, value, delayMs, e, startTime);
                throw e;
            }
        }
    }

    /**
     * 带回调和监控的 Future 包装器
     */
    protected class CallbackFuture extends MetricsFuture {
        private final DelayCallback callback;

        public CallbackFuture(Future<RecordMetadata> delegate, String topic, K key, V value, long delayMs, long startTime,
                              DelayCallback callback) {
            super(delegate, topic, key, value, delayMs, startTime);
            this.callback = callback;

            try {
                RecordMetadata recordMetadata = delegate.get();
                callback.onSuccess(recordMetadata);
            } catch (InterruptedException |ExecutionException e) {
                callback.onFailure(e);
            }
        }

    }

    // ========== 抽象方法，由子类实现 ==========

    /**
     * 处理发送成功的监控逻辑
     * 子类可以重写此方法以提供不同的监控实现
     */
    protected void handleSendSuccess(String topic, long startTime) {
        // 默认实现为空，子类可以重写
        logger.debug("Message sent successfully to topic: {}, latency: {}ms",
                topic, System.currentTimeMillis() - startTime);
    }

    /**
     * 处理发送错误的监控逻辑
     * 子类可以重写此方法以提供不同的错误处理实现
     */
    protected void handleSendError(String topic, K key, V value, long delayMs, Exception e, long startTime) {
        // 默认实现为空，子类可以重写
        logger.error("Failed to send message to topic: {}, delayMs: {}, error: {}",
                topic, delayMs, e.getMessage(), e);
    }
}