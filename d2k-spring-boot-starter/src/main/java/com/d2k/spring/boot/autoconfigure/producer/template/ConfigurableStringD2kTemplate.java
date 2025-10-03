package com.d2k.spring.boot.autoconfigure.producer.template;

import com.d2k.producer.ConfigurableDelayProducer;

/**
 * 字符串类型的可配置 D2K 模板类
 * 继承 ConfigurableD2kTemplate<String, String>，提供简化的字符串消息发送接口
 * 参考 Spring 的 StringRedisTemplate 设计模式
 * 基于 ConfigurableDelayProducer 提供配置化延迟消息功能
 * 
 * @author xiajuan96
 */
public class ConfigurableStringD2kTemplate extends ConfigurableD2kTemplate<String, String> {

    public ConfigurableStringD2kTemplate(ConfigurableDelayProducer<String, String> configurableDelayProducer) {
        super(configurableDelayProducer);
    }

}