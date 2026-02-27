package com.xueyi.common.mq.kafka.config.properties;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka集群配置属性类
 * 用于存储和管理Kafka集群连接的相关配置信息
 * 注意：此类不包含默认值，默认值在基础配置中设置
 *
 * @author xueyi
 */
@Data
public class KafkaClusterProperties {

    /** 基础集群配置（适用于生产者和消费者） */
    private CommonConfig common = new CommonConfig();

    /** 生产者专属配置 */
    private ProducerConfig producer = new ProducerConfig();

    /** 消费者专属配置 */
    private ConsumerConfig consumer = new ConsumerConfig();

    @Data
    public static class CommonConfig {

        /** 是否启用该集群配置（总开关） */
        protected Boolean enable;

        /** Kafka集群服务器地址列表，格式为 host:port[,host:port...] */
        protected String bootstrapServers;

        /** 安全认证配置：用户名 */
        protected String username;

        /** 安全认证配置：密码 */
        protected String password;

        /** 连接超时时间（毫秒） */
        protected Integer connectionTimeoutMs;

        /** 请求超时时间（毫秒） */
        protected Integer requestTimeoutMs;

        /** 额外配置属性 */
        protected Map<String, Object> additionalProperties = new HashMap<>();
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class ProducerConfig extends CommonConfig {

        /** 是否启用生产者 */
        private Boolean enable;

        /** 确认模式：all（所有副本确认）、1（仅leader确认）、0（不等待确认） */
        private String acks;

        /** 重试次数 */
        private Integer retries;

        /** 批量大小（字节） */
        private Integer batchSize;

        /** 缓冲区内存大小（字节） */
        private Long bufferMemory;

        /** 压缩类型：none, gzip, snappy, lz4, zstd */
        private String compressionType;

        /** 事务ID前缀（启用事务时需要） */
        private String transactionIdPrefix;

        /** 键序列化器类名 */
        private String keySerializer;

        /** 值序列化器类名 */
        private String valueSerializer;

    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class ConsumerConfig extends CommonConfig {

        /** 是否启用消费者 */
        private Boolean enable;

        /** 消费者组ID，用于标识属于同一消费组的消费者实例 */
        private String groupId;

        /** 监听的主题名称，支持逗号分隔的多个主题 */
        private String topics;

        /** 自动重置偏移量策略：earliest（从最早开始消费）、latest（从最新开始消费）、none（没有偏移量时抛出异常） */
        private String autoOffsetReset;

        /** 是否启用自动提交：true（自动提交）、false（手动提交） */
        private Boolean enableAutoCommit;

        /** 键反序列化器类名 */
        protected String keyDeserializer;

        /** 值反序列化器类名 */
        protected String valueDeserializer;

        /** 监听器专属配置 */
        private ListenerConfig listener = new ListenerConfig();

        @Data
        public static class ListenerConfig {

            /** 监听器类型：single（单条消息处理）、batch（批量消息处理） */
            private String type;

            /** 并发消费者数量，推荐设置为分区数 */
            private Integer concurrency;

            /** 确认模式：RECORD（逐条确认）、BATCH（批量确认）、TIME（定时确认）、COUNT（计数确认）、MANUAL（手动确认）、MANUAL_IMMEDIATE（手动立即确认） */
            private String ackMode;

            /** 轮询超时时间（毫秒） */
            private Long pollTimeout;

            /** 异常处理器类名 */
            private String errorHandler;

            /** 死信队列主题后缀 */
            private String dltSuffix;
        }
    }
}