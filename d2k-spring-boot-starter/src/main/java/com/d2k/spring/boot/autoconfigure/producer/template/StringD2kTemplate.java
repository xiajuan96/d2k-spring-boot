package com.d2k.spring.boot.autoconfigure.producer.template;

import com.d2k.producer.DelayProducer;
import com.d2k.spring.boot.autoconfigure.D2kProperties;

/**
 * 字符串类型的 D2K 模板类
 * 继承 D2kTemplate<String, String>，提供简化的字符串消息发送接口
 * 参考 Spring 的 StringRedisTemplate 设计模式
 * 基于 DelayProducer 提供基础延迟消息功能
 * 
 * @author xiajuan96
 */
public class StringD2kTemplate extends D2kTemplate<String, String> {

    public StringD2kTemplate(DelayProducer<String, String> delayProducer, D2kProperties configuration) {
        super(delayProducer, configuration );
    }
    // ========== 使用 DelayProducer 的灵活延迟方法（字符串特化） ==========
}