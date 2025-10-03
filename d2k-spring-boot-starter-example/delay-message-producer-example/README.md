# 延迟消息发送示例

本示例演示如何使用D2K Spring Boot Starter发送延迟消息。

## 功能特性

- 演示发送不同延迟时间的消息（5秒、10秒、30秒、1分钟）
- 展示如何使用`ConfigurableStringD2kTemplate`发送延迟消息
- 提供完整的消息发送日志记录
- 自动计算延迟时间戳

## 运行方式

### 1. 启动Kafka

确保Kafka服务运行在`localhost:9092`

### 2. 运行示例

```bash
cd delay-message-producer-example
mvn spring-boot:run
```

### 3. 观察输出

应用会依次发送4条不同延迟时间的消息，并在控制台输出详细的发送日志。

## 核心代码说明

### 发送延迟消息

```java
// 计算延迟时间戳
long delayTimestamp = System.currentTimeMillis() + (delaySeconds * 1000L);

// 发送延迟消息
d2kTemplate.send(topic, message, delayTimestamp);
```

### 配置说明

- `${topic_name}`: 消息主题占位符，实际使用时需要替换为真实的主题名称
- 延迟时间通过时间戳参数控制，而非配置文件中的topic-delays

## 注意事项

- 应用会在发送完所有消息后等待2分钟自动关闭
- 确保Kafka集群正常运行
- 建议配合延迟消息消费示例一起使用，观察完整的消息生命周期