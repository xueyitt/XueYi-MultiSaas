## 使用示例

- 创建 Kafka 集群配置文件
```yaml
spring:
  kafka:
    # 通用配置
    default:
      common:
        # 是否启用集群配置
        enable: true
        # Kafka 集群服务器地址列表
        bootstrap-servers: localhost:9092
        # 安全认证用户名
        username: your_username
        # 安全认证密码
        password: your_password
        # 连接超时时间（毫秒）
        connection-timeout-ms: 30000
        # 请求超时时间（毫秒）
        request-timeout-ms: 30000
        # 额外配置属性
        additional-properties:
          # 连接最大空闲时间（毫秒），控制连接在关闭之前可以空闲的时间
            ['connections.max.idle.ms']: 10000
            # API默认超时时间（毫秒），控制API调用的默认超时时间
            ['default.api.timeout.ms']: 30000
            # 重试间隔时间（毫秒），控制重试之间的基本等待时间
            ['retry.backoff.ms']: 1000
            # 最大重试间隔时间（毫秒），确保重试间隔不超过此值
            ['retry.backoff.max.ms']: 2000
      # 生产者配置
      producer:
        # 是否启用生产者
        enable: true
        # 确认模式
        acks: all
        # 重试次数
        retries: 3
        # 批量大小（字节）
        batch-size: 16384
        # 缓冲区内存大小（字节）
        buffer-memory: 33554432
        # 压缩类型
        compression-type: none
        # 事务ID前缀
        transaction-id-prefix: my-transaction
        # 键序列化器类名
        key-serializer: org.apache.kafka.common.serialization.StringSerializer
        # 值序列化器类名
        value-serializer: org.apache.kafka.common.serialization.StringSerializer
        # 生产者额外配置属性
        additional-properties:
          # 生产者延迟时间（毫秒），控制生产者在发送批次前的延迟
            ['linger.ms']: 5
            # 生产者阻塞最长时间（毫秒），控制生产者在抛出异常前可以阻塞的最长时间
            ['max.block.ms']: 60000
            # 消息投递超时时间（毫秒），控制生产者等待acks的总时间
            ['delivery.timeout.ms']: 120000
            # 最大请求大小（字节），控制生产者发送请求的最大大小
            ['max.request.size']: 1048576
            # 压缩类型，可选none, gzip, snappy, lz4, zstd
            ['compression.type']: snappy
      # 消费者配置
      consumer:
        # 是否启用消费者
        enable: true
        # 消费者组ID
        group-id: default-group
        # 监听的主题名称
        topics: topic1,topic2
        # 自动重置偏移量策略
        auto-offset-reset: earliest
        # 是否启用自动提交
        enable-auto-commit: false
        # 键反序列化器类名
        key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
        # 值反序列化器类名
        value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
        # 消费者额外配置属性
        additional-properties:
          # 会话超时时间（毫秒），消费者与broker保持会话的时间，必须大于heartbeat.interval.ms
            ['session.timeout.ms']: 30000
            # 心跳间隔时间（毫秒），必须小于session.timeout.ms
            ['heartbeat.interval.ms']: 10000
            # 单次拉取最大记录数，控制每次poll()调用返回的最大消息数量
            ['max.poll.records']: 100
            # 最小拉取字节数，每次拉取至少返回的数据量
            ['fetch.min.bytes']: 1
            # 最大拉取字节数（字节），单次拉取操作允许的最大数据量
            ['fetch.max.bytes']: 52428800
            # 最大拉取等待时间（毫秒），消费者在没有足够数据时等待的时间
            ['fetch.max.wait.ms']: 500
            # 每个分区最大拉取字节数（字节），单次从一个分区拉取的最大数据量
            ['max.partition.fetch.bytes']: 1048576
        # 监听器配置
        listener:
          # 监听器类型
          type: batch
          # 并发消费者数量
          concurrency: 1
          # 确认模式
          ack-mode: MANUAL_IMMEDIATE
          # 轮询超时时间（毫秒）
          poll-timeout: 3000
          # 异常处理器类名
          error-handler:
          # 死信队列主题后缀
          dlt-suffix: ".DLT"

    # 自定义示例集群配置
    custom:
      demo-example:
        common:
          # 是否启用集群配置
          enable: true
          # Kafka 集群服务器地址列表
          bootstrap-servers: localhost:9092
          # 安全认证用户名
          username: your_username
          # 安全认证密码
          password: your_password
        # 生产者配置
        producer:
          # 是否启用生产者
          enable: true
        # 消费者配置
        consumer:
          # 是否启用消费者
          enable: true
          # 消费者组ID
          group-id: demo-group
          # 监听的主题名称
          topics: demo_topic
```

- 创建 Kafka 集群配置类
```java
import com.xueyi.common.mq.kafka.config.BaseAbstractKafkaConfig;
import com.xueyi.common.mq.kafka.config.properties.KafkaClusterProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;

/**
 * Demo集群配置类
 *
 * @author xueyi
 */
@Slf4j
@Configuration
public class DemoKafkaConfig extends BaseAbstractKafkaConfig {

    @Override
    @Bean("demoClusterProperties")
    @ConfigurationProperties(prefix = "spring.kafka.custom.demo-example")
    public KafkaClusterProperties clusterProperties() {
        return super.clusterProperties();
    }

    @Override
    public String getClusterName() {
        return "demo-example";
    }

    @Override
    @Bean("demoClusterKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, String> createListenerContainerFactory(
            @Qualifier("demoClusterProperties") KafkaClusterProperties properties) {
        return super.createListenerContainerFactory(properties);
    }
}
```

- 创建 Kafka 集群监听器
```java

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * demo示例数据Kafka监听器
 *
 * @author xueyi
 */
@Slf4j
@Component
public class DemoClusterListener {

    private static final String clusterName = "demo示例";

    /**
     * 处理demo示例数据更新消息
     * <p>
     * 监听Kafka主题中的demo示例数据变更消息，批量处理后保存到数据库
     *
     * @param messages       从Kafka接收到的消息列表，每条消息为JSON格式的demo示例数据
     * @param acknowledgment 消息确认对象，用于手动确认消息处理完成
     * @KafkaListener 配置监听的主题、消费者组和容器工厂
     * - topics: 动态获取配置的主题名称
     * - groupId: 动态获取配置的消费者组ID
     * - containerFactory: 使用批量监听器容器工厂
     */
    @KafkaListener(
            topics = "#{@demoClusterProperties.consumer.topics}",
            groupId = "#{@demoClusterProperties.consumer.groupId}",
            containerFactory = "demoClusterKafkaListenerContainerFactory"
    )
    public void handleStoreProductDisplayMessages(List<String> messages, Acknowledgment acknowledgment) {
        log.info("【Kafka】开始处理demo示例数据消息");
        processMessages(messages, acknowledgment);
    }

    /**
     * 批量处理demo示例数据消息
     *
     * @param messages       需要处理的消息列表
     * @param acknowledgment 消息确认对象
     */
    private void processMessages(List<String> messages, Acknowledgment acknowledgment) {
        try {
            log.info("[kafka{}] 接收到 {} 条数据消息", clusterName, messages.size());

            // TODO 业务处理

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("[kafka{}] 处理数据消息时发生异常", clusterName, e);
        }
    }
}
```