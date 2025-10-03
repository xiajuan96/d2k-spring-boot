package example.d2k.producer;

import com.d2k.spring.boot.autoconfigure.producer.template.ConfigurableStringD2kTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 延迟消息发送示例应用
 * 演示如何使用D2K发送延迟消息
 *
 * @author xiajuan96
 */
@SpringBootApplication
public class DelayMessageProducerApplication {

    private static final Logger log = LoggerFactory.getLogger(DelayMessageProducerApplication.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        log.info("[{}] 延迟消息发送示例应用启动中...", LocalDateTime.now().format(formatter));
        SpringApplication.run(DelayMessageProducerApplication.class, args);
    }

    /**
     * 延迟消息生产者组件
     * 演示如何发送不同延迟时间的消息
     */
    @Component
    public static class DelayMessageProducer implements CommandLineRunner {

        private final Logger log = LoggerFactory.getLogger(DelayMessageProducer.class);

        @Autowired
        private ConfigurableStringD2kTemplate configurableStringD2kTemplate;

        @Override
        public void run(String... args) throws Exception {
            log.info("[{}] 开始发送延迟消息示例...", LocalDateTime.now().format(formatter));
            String topic = "test-topic";
            // 示例1: 发送5秒延迟消息
            sendDelayMessage(topic, "Hello D2K - 5秒延迟消息", 5);
            sendDelayMessage(topic, "Hello D2K - 5秒延迟消息", 5);
//
//            // 示例2: 发送10秒延迟消息
//            sendDelayMessage(topic, "Hello D2K - 10秒延迟消息", 10);
//
//            // 示例3: 发送30秒延迟消息
//            sendDelayMessage(topic, "Hello D2K - 30秒延迟消息", 30);
//
//            // 示例4: 发送1分钟延迟消息
//            sendDelayMessage(topic, "Hello D2K - 1分钟延迟消息", 60);

            log.info("[{}] 所有延迟消息已发送完成，应用将在2分钟后自动关闭", LocalDateTime.now().format(formatter));

            // 等待2分钟后关闭应用，确保所有延迟消息都能被处理
            new Thread(() -> {
                try {
                    TimeUnit.MINUTES.sleep(2);
                    log.info("[{}] 应用自动关闭", LocalDateTime.now().format(formatter));
                    System.exit(0);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }

        /**
         * 发送延迟消息
         *
         * @param topic   消息主题
         * @param message 消息内容
         */
        private void sendDelayMessage(String topic, String message) {
            configurableStringD2kTemplate.send(topic, message);
            log.info("[{}] 延迟消息已发送 - 主题: {}, 内容: {}",
                    LocalDateTime.now().format(formatter),
                    topic,
                    message);
        }

        /**
         * 发送延迟消息
         *
         * @param topic        消息主题
         * @param message      消息内容
         * @param delaySeconds 延迟秒数
         */

        private void sendDelayMessage(String topic, String message, int delaySeconds) {
            try {
                // 计算延迟毫秒数
                long delayMs = delaySeconds * 1000L;
                LocalDateTime delayTime = LocalDateTime.now().plusSeconds(delaySeconds);

                // 发送延迟消息（使用延迟毫秒数）
                configurableStringD2kTemplate.sendWithDelay(topic, null, message, delayMs);

                log.info("[{}] 延迟消息已发送 - 主题: {}, 内容: {}, 延迟: {}秒, 预计到达时间: {}",
                        LocalDateTime.now().format(formatter),
                        topic,
                        message,
                        delaySeconds,
                        delayTime.format(formatter)
                );
            } catch (Exception e) {
                log.error("[{}] 发送延迟消息失败 - 主题: {}, 内容: {}, 错误: {}",
                        LocalDateTime.now().format(formatter),
                        topic,
                        message,
                        e.getMessage(), e
                );
            }

        }
    }
}