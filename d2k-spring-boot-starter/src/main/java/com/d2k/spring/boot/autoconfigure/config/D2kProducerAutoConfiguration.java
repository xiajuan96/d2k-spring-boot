package com.d2k.spring.boot.autoconfigure.config;

import com.d2k.config.DelayConfig;
import com.d2k.producer.ConfigurableDelayProducer;
import com.d2k.producer.DelayProducer;
import com.d2k.spring.boot.autoconfigure.D2kProperties;
import com.d2k.spring.boot.autoconfigure.producer.template.ConfigurableD2kTemplate;
import com.d2k.spring.boot.autoconfigure.producer.template.ConfigurableStringD2kTemplate;
import com.d2k.spring.boot.autoconfigure.producer.template.D2kTemplate;
import com.d2k.spring.boot.autoconfigure.producer.template.StringD2kTemplate;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * D2K Producer 自动配置类
 * 专门负责 DelayProducer 和相关 Bean 的配置
 * 只有在配置了 spring.d2k.producer.bootstrap-servers 时才会激活
 *
 * @author xiajuan96
 */
@Configuration
@ConditionalOnClass(DelayProducer.class)
@ConditionalOnProperty(prefix = "spring.d2k.producer", name = "bootstrap-servers")
@EnableConfigurationProperties(D2kProperties.class)
public class D2kProducerAutoConfiguration {

    private final D2kProperties d2kProperties;

    public D2kProducerAutoConfiguration(D2kProperties d2kProperties) {
        this.d2kProperties = d2kProperties;
    }

    /**
     * 配置 DelayConfig Bean
     */
    @Bean
    @ConditionalOnMissingBean
    public DelayConfig delayConfig(D2kProperties properties) {
        Map<String, Long> topicDelays = properties.getProducer().getTopicDelays();
        return new DelayConfig(topicDelays, null);
    }

    /**
     * 配置 ConfigurableDelayProducer Bean（Object类型）
     */
    @Bean
    @ConditionalOnMissingBean(name = "configurableDelayProducer")
    public ConfigurableDelayProducer<Object, Object> configurableDelayProducer(D2kProperties properties, DelayConfig delayConfig) {
        Map<String, Object> producerProps = properties.getProducer().buildKafkaProperties();
        return new ConfigurableDelayProducer<>(producerProps, delayConfig);
    }

    /**
     * 配置 DelayProducer Bean（Object类型）
     */
    @Bean
    @ConditionalOnMissingBean(name = "delayProducer")
    public DelayProducer<Object, Object> delayProducer(D2kProperties properties) {
        Map<String, Object> producerProps = properties.getProducer().buildKafkaProperties();
        return new DelayProducer<>(producerProps);
    }

    /**
     * 配置 D2kTemplate Bean（Object类型）
     */
    @Bean
    @ConditionalOnMissingBean(name = "d2kTemplate")
    public D2kTemplate<Object, Object> d2kTemplate(DelayProducer<Object, Object> delayProducer, D2kProperties d2kProperties) {
        return new D2kTemplate<>(delayProducer, d2kProperties );
    }

    /**
     * 配置 ConfigurableD2kTemplate Bean（Object类型）
     */
    @Bean
    @ConditionalOnMissingBean(name = "configurableD2kTemplate")
    public ConfigurableD2kTemplate<Object, Object> configurableD2kTemplate(ConfigurableDelayProducer<Object, Object> configurableDelayProducer) {
        return new ConfigurableD2kTemplate<>(configurableDelayProducer);
    }


    /**
     * 配置 DelayProducer Bean（String类型）
     */
    @Bean
    @ConditionalOnMissingBean(name = "stringDelayProducer")
    public DelayProducer<String, String> stringDelayProducer() {
        Map<String, Object> configMap = d2kProperties.getProducer().buildKafkaProperties();
        return new DelayProducer<>(configMap);
    }

    /**
     * 配置 ConfigurableDelayProducer Bean（Object类型）
     */
    @Bean
    @ConditionalOnMissingBean(name = "stringConfigurableDelayProducer")
    public ConfigurableDelayProducer<String, String> stringConfigurableDelayProducer(D2kProperties properties, DelayConfig delayConfig) {
        Map<String, Object> producerProps = properties.getProducer().buildKafkaProperties();
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        return new ConfigurableDelayProducer<>(producerProps, delayConfig);
    }

    /**
     * 配置 StringD2kTemplate Bean
     */
    @Bean
    @ConditionalOnMissingBean(name = "stringD2kTemplate")
    public StringD2kTemplate stringD2kTemplate(DelayProducer<String, String> stringDelayProducer, D2kProperties d2kPropertiess) {
        return new StringD2kTemplate(stringDelayProducer, d2kProperties );
    }

    /**
     * 配置 ConfigurableStringD2kTemplate Bean
     */
    @Bean
    @ConditionalOnMissingBean(name = "configurableStringD2kTemplate")
    public ConfigurableStringD2kTemplate configurableStringD2kTemplate(ConfigurableDelayProducer<String, String> stringConfigurableDelayProducer) {
        return new ConfigurableStringD2kTemplate(stringConfigurableDelayProducer);
    }

}