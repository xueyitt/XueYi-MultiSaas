package com.xueyi.common.mq.kafka.basic;

import com.xueyi.common.mq.kafka.config.properties.KafkaClusterProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 基础集群配置类
 *
 * @author xueyi
 */
@Slf4j
@Configuration
public class BasicKafkaConfig {

    /**
     * 创建基础Kafka集群配置
     *
     * @return Kafka集群配置对象
     */
    @Bean("baseClusterProperties")
    @ConfigurationProperties(prefix = "spring.kafka.default")
    public KafkaClusterProperties baseClusterProperties() {
        KafkaClusterProperties properties = new KafkaClusterProperties();

        // 设置各个配置组件的默认值
        defaultCommonConfig(properties);
        defaultProducerConfig(properties);
        defaultConsumerConfig(properties);

        log.info("【Kafka】初始化基础配置，设置默认值");
        return properties;
    }

    /**
     * 设置通用配置的默认值
     *
     * @param properties 配置属性对象
     */
    private void defaultCommonConfig(KafkaClusterProperties properties) {
        KafkaClusterProperties.CommonConfig common = properties.getCommon();
        // 启用通用配置
        common.setEnable(Boolean.TRUE);
        // 设置连接超时时间为30秒
        common.setConnectionTimeoutMs(30000);
        // 设置请求超时时间为30秒
        common.setRequestTimeoutMs(30000);

        // 设置 Common properties 默认值
        // 连接最大空闲时间10秒
        common.getAdditionalProperties().put(ProducerConfig.CONNECTIONS_MAX_IDLE_MS_CONFIG, "10000");
        // API默认超时时间30秒
        common.getAdditionalProperties().put(ConsumerConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, "30000");
        // 重试间隔时间1秒
        common.getAdditionalProperties().put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, "1000");
        // 设置最大重试间隔时间，应该大于或等于retry.backoff.ms
        common.getAdditionalProperties().put(ProducerConfig.RETRY_BACKOFF_MAX_MS_CONFIG, "2000");
    }

    /**
     * 设置生产者配置的默认值
     *
     * @param properties 配置属性对象
     */
    private void defaultProducerConfig(KafkaClusterProperties properties) {
        KafkaClusterProperties.ProducerConfig producer = properties.getProducer();
        // 启用生产者配置
        producer.setEnable(Boolean.TRUE);
        // 设置键序列化器
        producer.setKeySerializer("org.apache.kafka.common.serialization.StringSerializer");
        // 设置值序列化器
        producer.setValueSerializer("org.apache.kafka.common.serialization.StringSerializer");
        // 设置确认模式为全部副本确认
        producer.setAcks("all");
        // 设置重试次数为3次
        producer.setRetries(3);
        // 设置批次大小为16KB
        producer.setBatchSize(16384);
        // 设置缓冲内存为32MB
        producer.setBufferMemory(33554432L);
        // 设置压缩类型为无压缩
        producer.setCompressionType("none");
    }

    /**
     * 设置消费者配置的默认值
     *
     * @param properties 配置属性对象
     */
    private void defaultConsumerConfig(KafkaClusterProperties properties) {
        KafkaClusterProperties.ConsumerConfig consumer = properties.getConsumer();
        // 启用消费者配置
        consumer.setEnable(Boolean.TRUE);
        // 设置键反序列化器
        consumer.setKeyDeserializer("org.apache.kafka.common.serialization.StringDeserializer");
        // 设置值反序列化器
        consumer.setValueDeserializer("org.apache.kafka.common.serialization.StringDeserializer");
        // 设置自动偏移量重置策略为最早位置
        consumer.setAutoOffsetReset("earliest");
        // 禁用自动提交偏移量
        consumer.setEnableAutoCommit(Boolean.FALSE);

        // 设置 额外配置默认值
        Map<String, Object> additionalProperties = consumer.getAdditionalProperties();
        // 超时配置
        // 会话超时时间，消费者与broker保持会话的时间，默认30秒
        additionalProperties.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, "30000");
        // 心跳间隔时间，必须小于session.timeout.ms，设置为10秒（session.timeout.ms的1/3）
        additionalProperties.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, "10000");
        // 请求超时时间，客户端发起请求后等待响应的最大时间，默认30秒
        additionalProperties.put(ConsumerConfig.REQUEST_TIMEOUT_MS_CONFIG, "30000");

        // 拉取数据配置
        // 单次拉取最大记录数，控制每次poll()调用返回的最大消息数量，避免内存压力
        additionalProperties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "100");
        // 最小拉取字节数，每次拉取至少返回的数据量，设置为1表示不等待数据积累
        additionalProperties.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, "1");
        // 获取数据最大等待时间，消费者在没有足够数据时等待的时间，默认500毫秒
        additionalProperties.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, "500");
        // 最大拉取字节数，单次拉取操作允许的最大数据量（50MB），防止内存溢出
        additionalProperties.put(ConsumerConfig.FETCH_MAX_BYTES_CONFIG, "52428800");
        // 每个分区最大拉取字节数，单次从一个分区拉取的最大数据量（1MB）
        additionalProperties.put(ConsumerConfig.MAX_PARTITION_FETCH_BYTES_CONFIG, "1048576");

        KafkaClusterProperties.ConsumerConfig.ListenerConfig listener = consumer.getListener();
        // 设置监听器类型为批量处理
        listener.setType("batch");
        // 设置并发消费线程数为1
        listener.setConcurrency(1);
        // 设置确认模式为手动立即确认
        listener.setAckMode("MANUAL_IMMEDIATE");
        // 设置轮询超时时间为3秒
        listener.setPollTimeout(3000L);
        // 设置死信队列后缀为.DLT
        listener.setDltSuffix(".DLT");

    }
}
