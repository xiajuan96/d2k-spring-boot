package example.d2k.consumer;

import com.d2k.spring.boot.autoconfigure.consumer.annotation.D2kListener;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 延迟消息消费示例应用
 * 演示如何使用D2K消费延迟消息
 * 
 * @author xiajuan96
 */
@SpringBootApplication
public class DelayMessageConsumerApplication {

    private static final Logger log = LoggerFactory.getLogger(DelayMessageConsumerApplication.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        log.info("[{}] 延迟消息消费示例应用启动中...", LocalDateTime.now().format(formatter));
        SpringApplication.run(DelayMessageConsumerApplication.class, args);
        log.info("[{}] 延迟消息消费示例应用启动完成，等待消费延迟消息...", LocalDateTime.now().format(formatter));
    }

    /**
     * 延迟消息消费者组件
     * 演示如何消费和处理延迟消息
     */
    @Component
    public static class DelayMessageConsumer {

        private final Logger log = LoggerFactory.getLogger(DelayMessageConsumer.class);
        private final AtomicInteger messageCount = new AtomicInteger(0);

        /**
         * 消费延迟消息监听器
         * 使用@D2kListener注解标记消费者方法
         * 
         * @param record Kafka消费记录，包含消息的完整信息
         */
        @D2kListener(topic = "test-topic", groupId = "delay-consumer-group")
        public void handleDelayMessage(ConsumerRecord<String, String> record) {
            try {
                // 获取当前时间
                LocalDateTime currentTime = LocalDateTime.now();
                int count = messageCount.incrementAndGet();

                // 解析消息的时间戳信息
                long messageTimestamp = record.timestamp();
                LocalDateTime messageTime = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(messageTimestamp), 
                    ZoneId.systemDefault()
                );

                // 计算消息延迟时间（实际到达时间 - 消息时间戳）
                long delayMillis = System.currentTimeMillis() - messageTimestamp;
                double delaySeconds = delayMillis / 1000.0;

                // 记录消息消费信息
                log.info("[{}] 收到延迟消息 #{} - 主题: {}, 分区: {}, 偏移量: {}", 
                    currentTime.format(formatter),
                    count,
                    record.topic(),
                    record.partition(),
                    record.offset()
                );

                log.info("[{}] 消息详情 - 键: {}, 值: {}", 
                    currentTime.format(formatter),
                    record.key(),
                    record.value()
                );

                log.info("[{}] 时间信息 - 消息时间: {}, 当前时间: {}, 延迟: {:.2f}秒", 
                    currentTime.format(formatter),
                    messageTime.format(formatter),
                    currentTime.format(formatter),
                    delaySeconds
                );

                // 模拟业务处理逻辑
                processBusinessLogic(record.value(), delaySeconds);

                log.info("[{}] 延迟消息处理完成 #{}", currentTime.format(formatter), count);
                log.info("----------------------------------------");

            } catch (Exception e) {
                log.error("[{}] 处理延迟消息时发生错误: {}", 
                    LocalDateTime.now().format(formatter), 
                    e.getMessage(), e
                );
            }
        }

        /**
         * 模拟业务处理逻辑
         * 
         * @param message 消息内容
         * @param delaySeconds 实际延迟秒数
         */
        private void processBusinessLogic(String message, double delaySeconds) {
            // 根据消息内容和延迟时间执行不同的业务逻辑
            if (message.contains("5秒")) {
                log.info("处理短延迟消息: {}", message);
            } else if (message.contains("10秒")) {
                log.info("处理中等延迟消息: {}", message);
            } else if (message.contains("30秒")) {
                log.info("处理长延迟消息: {}", message);
            } else if (message.contains("1分钟")) {
                log.info("处理超长延迟消息: {}", message);
            } else {
                log.info("处理普通延迟消息: {}, 延迟时间: {:.2f}秒", message, delaySeconds);
            }

            // 模拟业务处理耗时
            try {
                Thread.sleep(100); // 模拟100ms的处理时间
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}