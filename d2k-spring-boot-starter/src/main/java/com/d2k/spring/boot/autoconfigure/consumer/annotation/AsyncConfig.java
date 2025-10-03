package com.d2k.spring.boot.autoconfigure.consumer.annotation;

public @interface AsyncConfig {
    /**
     * 异步处理核心线程数
     * 仅在 asyncProcessing=true 时生效
     */
    int asyncCorePoolSize() default 2;

    /**
     * 异步处理最大线程数
     * 仅在 asyncProcessing=true 时生效
     */
    int asyncMaxPoolSize() default 4;

    /**
     * 异步处理队列容量
     * 仅在 asyncProcessing=true 时生效
     */
    int asyncQueueCapacity() default 100;
}
