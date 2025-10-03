# 延迟消息消费示例

本示例演示如何使用D2K Spring Boot Starter消费延迟消息。

## 功能特性

- 演示使用`@D2kListener`注解消费延迟消息
- 展示消息的完整信息（主题、分区、偏移量、时间戳等）
- 计算并显示消息的实际延迟时间
- 模拟不同类型消息的业务处理逻辑
- 提供详细的消费日志记录

## 运行方式

### 1. 启动Kafka

确保Kafka服务运行在`localhost:9092`

### 2. 运行示例

```bash
cd delay-message-consumer-example
mvn spring-boot:run
```

### 3. 发送测试消息

可以配合延迟消息发送示例使用，或手动发送消息到`${topic_name}`主题。

## 核心代码说明

### 消费延迟消息

```java
@D2kListener(topic = "${topic_name}", groupId = "delay-consumer-group")
public void handleDelayMessage(ConsumerRecord<String, String> record) {
    // 获取消息信息
    long messageTimestamp = record.timestamp();
    String messageValue = record.value();
    
    // 计算延迟时间
    long delayMillis = System.currentTimeMillis() - messageTimestamp;
    double delaySeconds = delayMillis / 1000.0;
    
    // 处理业务逻辑
    processBusinessLogic(messageValue, delaySeconds);
}
```

### 消息信息展示

消费者会记录以下信息：
- 消息序号和基本信息（主题、分区、偏移量）
- 消息内容（键值对）
- 时间信息（消息时间戳、当前时间、实际延迟）
- 业务处理结果

### 配置说明

- `${topic_name}`: 消息主题占位符，需要与生产者保持一致
- `delay-consumer-group`: 消费者组ID
- 支持异步处理配置，提高消费性能

## 注意事项

- 应用会持续运行，等待消费延迟消息
- 确保消费者组ID与其他消费者不冲突
- 建议先启动消费者，再启动生产者发送消息
- 可以启动多个消费者实例测试负载均衡