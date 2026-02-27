package com.xueyi.common.mq.kafka.config;

import com.xueyi.common.core.utils.bean.BeanUtil;
import com.xueyi.common.core.utils.core.BooleanUtil;
import com.xueyi.common.core.utils.core.MapUtil;
import com.xueyi.common.core.utils.core.ObjectUtil;
import com.xueyi.common.core.utils.core.StrUtil;
import com.xueyi.common.mq.kafka.config.properties.KafkaClusterProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.security.auth.SecurityProtocol;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Kafka配置基类
 * 提供Kafka生产者和消费者工厂的基础配置方法
 * 支持配置合并：自定义配置优先，缺失时使用基础配置
 *
 * @author xueyi
 */
@Slf4j
public abstract class BaseAbstractKafkaConfig {

    /**
     * 基础配置，由子类注入
     */
    @Resource(name = "baseClusterProperties")
    protected KafkaClusterProperties baseProperties;

    /**
     * 获取集群名称（用于日志和标识）
     *
     * @return 返回具体的Kafka集群名称，用于日志输出和组件标识
     */
    public abstract String getClusterName();

    /**
     * 获取合并后的配置，规则：自定义配置优先，缺失时使用基础配置
     * <p>
     * 此方法将基础配置克隆一份，实现配置的隔离和安全使用
     *
     * @return 克隆后的Kafka集群配置对象，确保配置的独立性
     */
    public KafkaClusterProperties clusterProperties() {
        return BeanUtil.copyProperties(baseProperties, KafkaClusterProperties.class);
    }

    /**
     * 创建生产者工厂
     * <p>
     * 此方法先验证Kafka生产者连接可用性，然后根据提供的生产者配置构建生产者工厂
     * 用于创建实际的消息生产者实例
     *
     * @param producerProperties 生产者配置对象，包含服务器地址、认证信息等参数
     * @return 配置好的生产者工厂实例，如果验证失败则返回null
     */
    public ProducerFactory<String, Object> createProducerFactory(KafkaClusterProperties.ProducerConfig producerProperties) {
        validateProducerKafkaConnection(producerProperties);
        return buildProducerFactory(producerProperties);
    }

    /**
     * 创建KafkaTemplate
     * <p>
     * 此方法首先初始化生产者配置，然后根据配置状态决定是否创建生产者工厂，
     * 最终构建KafkaTemplate实例用于发送消息
     *
     * @param properties Kafka集群配置，包含生产者相关配置
     * @return 配置好的KafkaTemplate实例，如果配置禁用或创建失败则返回null
     */
    public KafkaTemplate<String, Object> createKafkaTemplate(KafkaClusterProperties properties) {
        KafkaClusterProperties.ProducerConfig producerProperties = initAndGetProducerProperties(properties);
        if (BooleanUtil.isFalse(producerProperties.getEnable())) {
            log.info("【Kafka】{} 集群已禁用，跳过创建生产者工厂", getClusterName());
            return null;
        }

        ProducerFactory<String, Object> producerFactory = createProducerFactory(producerProperties);
        if (producerFactory == null) {
            return null;
        }
        return new KafkaTemplate<>(producerFactory);
    }

    /**
     * 创建消费者工厂
     * <p>
     * 此方法先验证Kafka连接可用性，然后根据提供的消费者配置构建消费者工厂
     * 用于创建实际的消息消费者实例
     *
     * @param consumerProperties 消费者配置对象，包含服务器地址、认证信息等参数
     * @return 配置好的消费者工厂实例，如果验证失败则返回null
     */
    public ConsumerFactory<String, String> createConsumerFactory(KafkaClusterProperties.ConsumerConfig consumerProperties) {
        validateConsumerKafkaConnection(consumerProperties);
        return buildConsumerFactory(consumerProperties);
    }

    /**
     * 创建Kafka监听器容器工厂
     * <p>
     * 此方法负责初始化消费者配置，验证配置启用状态，创建消费者工厂，
     * 并最终构建监听器容器工厂用于处理消息监听任务
     *
     * @param properties Kafka集群配置，从中提取消费者相关配置
     * @return 配置好的监听器容器工厂实例，如果配置禁用或创建失败则返回null
     */
    public ConcurrentKafkaListenerContainerFactory<String, String> createListenerContainerFactory(KafkaClusterProperties properties) {
        KafkaClusterProperties.ConsumerConfig consumerProperties = initAndGetConsumerProperties(properties);        // 计算是否应该自动启动

        ConsumerFactory<String, String> consumerFactory = createConsumerFactory(consumerProperties);
        ConcurrentKafkaListenerContainerFactory<String, String> factory = buildListenerContainerFactory(consumerFactory, consumerProperties);
        boolean shouldAutoStartup = BooleanUtil.isTrue(consumerProperties.getEnable());
        // 设置自动启动控制
        factory.setAutoStartup(shouldAutoStartup);

        if (BooleanUtil.isFalse(shouldAutoStartup)) {
            log.info("【Kafka】{} 集群监听器容器工厂已创建，但设置为不自动启动", getClusterName());
        } else {
            log.info("【Kafka】{} 集群监听器容器工厂已创建，设置为自动启动", getClusterName());
        }
        return factory;
    }

    /**
     * 计算配置启用状态
     * <p>
     * 此方法按照层级关系判断配置是否启用：基础通用配置 -> 基础消费者配置 -> 自定义通用配置 -> 自定义消费者配置
     * 只有所有层级的配置都启用，最终结果才为启用状态
     *
     * @param baseCommonEnabled   基础通用配置启用状态
     * @param baseConsumerEnabled 基础消费者配置启用状态
     * @param cusCommonEnabled    自定义通用配置启用状态
     * @param cusConsumerEnabled  自定义消费者配置启用状态
     * @return 计算后的启用状态，任一配置为false则返回false
     */
    protected Boolean initEnabled(Boolean baseCommonEnabled, Boolean baseConsumerEnabled, Boolean cusCommonEnabled, Boolean cusConsumerEnabled) {
        if (BooleanUtil.isFalse(baseCommonEnabled)) {
            return Boolean.FALSE;
        } else if (BooleanUtil.isFalse(baseConsumerEnabled)) {
            return Boolean.FALSE;
        } else if (BooleanUtil.isFalse(cusCommonEnabled)) {
            return Boolean.FALSE;
        } else if (BooleanUtil.isFalse(cusConsumerEnabled)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 构建生产者工厂
     * <p>
     * 此方法根据提供的生产者配置创建DefaultKafkaProducerFactory实例，
     * 包含基础配置、序列化配置、可靠性配置、超时配置、事务配置和安全认证配置等
     *
     * @param producerProperties 生产者配置对象，包含服务器地址、序列化器、可靠性参数等配置信息
     * @return 配置好的生产者工厂实例
     */
    protected ProducerFactory<String, Object> buildProducerFactory(KafkaClusterProperties.ProducerConfig producerProperties) {
        Map<String, Object> configs = new HashMap<>();

        // 基础配置
        configs.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, producerProperties.getBootstrapServers());
        configs.put(ProducerConfig.CLIENT_ID_CONFIG, getProducerClientId());

        // 序列化配置
        configs.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, producerProperties.getKeySerializer());
        configs.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, producerProperties.getValueSerializer());

        // 可靠性配置
        configs.put(ProducerConfig.ACKS_CONFIG, producerProperties.getAcks());
        configs.put(ProducerConfig.RETRIES_CONFIG, producerProperties.getRetries());
        configs.put(ProducerConfig.BATCH_SIZE_CONFIG, producerProperties.getBatchSize());
        configs.put(ProducerConfig.BUFFER_MEMORY_CONFIG, producerProperties.getBufferMemory());
        configs.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, producerProperties.getCompressionType());

        // 超时配置
        configs.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, producerProperties.getRequestTimeoutMs());
        configs.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, producerProperties.getConnectionTimeoutMs());

        // 事务配置
        if (StrUtil.isNotBlank(producerProperties.getTransactionIdPrefix())) {
            String transactionalId = StrUtil.format("{}-{}", producerProperties.getTransactionIdPrefix(), System.currentTimeMillis());
            configs.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG, transactionalId);
            configs.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, Boolean.TRUE);
        }

        // 安全认证
        configureSecurity(configs, producerProperties.getUsername(), producerProperties.getPassword());
        // 合并通用附加属性到私有附加属性中
        mergeAdditionalProperties(configs, producerProperties.getAdditionalProperties());

        log.info("【Kafka】创建 {} 集群生产者工厂: {}", getClusterName(), producerProperties.getBootstrapServers());
        return new DefaultKafkaProducerFactory<>(configs);
    }

    /**
     * 构建消费者工厂
     * <p>
     * 此方法根据提供的消费者配置创建DefaultKafkaConsumerFactory实例，
     * 包含基础配置、反序列化配置、消费策略配置、超时配置、安全认证配置等
     *
     * @param consumerProperties 消费者配置对象，包含服务器地址、组ID、反序列化器等配置信息
     * @return 配置好的消费者工厂实例，如果配置无效则返回null
     */
    protected ConsumerFactory<String, String> buildConsumerFactory(KafkaClusterProperties.ConsumerConfig consumerProperties) {
        Map<String, Object> configs = new HashMap<>();

        // 基础配置
        configs.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, consumerProperties.getBootstrapServers());
        configs.put(ConsumerConfig.GROUP_ID_CONFIG, consumerProperties.getGroupId());
        configs.put(ConsumerConfig.CLIENT_ID_CONFIG, getConsumerClientId());

        // 反序列化配置
        configs.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, consumerProperties.getKeyDeserializer());
        configs.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, consumerProperties.getValueDeserializer());

        // 消费策略配置
        configs.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, consumerProperties.getAutoOffsetReset());
        configs.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, consumerProperties.getEnableAutoCommit());

        // 超时配置
        configs.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, consumerProperties.getRequestTimeoutMs());
        configs.put(ConsumerConfig.REQUEST_TIMEOUT_MS_CONFIG, consumerProperties.getRequestTimeoutMs());

        // 安全认证
        configureSecurity(configs, consumerProperties.getUsername(), consumerProperties.getPassword());
        // 合并通用附加属性到私有附加属性中
        mergeAdditionalProperties(configs, consumerProperties.getAdditionalProperties());

        log.info("【Kafka】创建 {} 集群消费者工厂: {}", getClusterName(), consumerProperties.getBootstrapServers());
        return new DefaultKafkaConsumerFactory<>(configs);
    }

    /**
     * 构建监听器容器工厂
     * <p>
     * 此方法根据消费者工厂和配置创建ConcurrentKafkaListenerContainerFactory实例，
     * 配置监听器的批量处理、并发数和确认模式等参数
     *
     * @param consumerFactory    消费者工厂实例，用于创建实际的消息消费者
     * @param consumerProperties 消费者配置对象，包含监听器相关配置信息
     * @return 配置好的监听器容器工厂实例
     */
    protected ConcurrentKafkaListenerContainerFactory<String, String> buildListenerContainerFactory(ConsumerFactory<String, String> consumerFactory,
                                                                                                    KafkaClusterProperties.ConsumerConfig consumerProperties) {
        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);

        KafkaClusterProperties.ConsumerConfig.ListenerConfig listener = consumerProperties.getListener();
        // 设置批量监听
        if ("batch".equalsIgnoreCase(listener.getType())) {
            factory.setBatchListener(true);
            factory.getContainerProperties().setPollTimeout(listener.getPollTimeout());
        }

        // 设置并发数
        factory.setConcurrency(listener.getConcurrency());

        // 设置确认模式
        ContainerProperties.AckMode ackMode = ContainerProperties.AckMode.valueOf(listener.getAckMode());
        factory.getContainerProperties().setAckMode(ackMode);

        log.info("【Kafka】创建 {} 集群监听器容器工厂，主题: {}", getClusterName(), consumerProperties.getTopics());
        return factory;
    }

    /**
     * 获取生产者客户端ID
     */
    protected String getProducerClientId() {
        return StrUtil.format("producer-{}-{}", getClusterName(), System.currentTimeMillis());
    }

    /**
     * 获取消费者客户端ID
     */
    protected String getConsumerClientId() {
        return StrUtil.format("consumer-{}-{}", getClusterName(), System.currentTimeMillis());
    }

    /**
     * 配置Kafka安全认证参数
     * <p>
     * 当用户名和密码都不为空时，配置SASL/PLAIN安全认证所需的参数
     * 包括安全协议、认证机制和JAAS登录模块配置
     *
     * @param configs  存储Kafka配置参数的映射，将被更新以包含安全认证相关的配置项
     * @param username 认证用户名，用于SASL/PLAIN认证
     * @param password 认证密码，用于SASL/PLAIN认证
     */
    protected void configureSecurity(Map<String, Object> configs, String username, String password) {
        if (StrUtil.isAllNotBlank(username, password)) {
            // 如果配置中还没有设置安全协议，则使用SASL_PLAINTEXT作为默认安全协议
            if (!configs.containsKey(AdminClientConfig.SECURITY_PROTOCOL_CONFIG)) {
                configs.put(AdminClientConfig.SECURITY_PROTOCOL_CONFIG, SecurityProtocol.SASL_PLAINTEXT.name());
            }
            // 如果配置中还没有设置SASL认证机制，则使用PLAIN作为默认认证机制
            if (!configs.containsKey("sasl.mechanism")) {
                configs.put("sasl.mechanism", "PLAIN");
            }
            configs.put("sasl.jaas.config",
                    StrUtil.format("org.apache.kafka.common.security.plain.PlainLoginModule required username=\"{}\" password=\"{}\";"
                            , username, password));
        }
    }

    /**
     * 初始化并获取消费者配置
     * <p>
     * 此方法负责合并基础配置和自定义配置，并计算最终的启用状态
     *
     * @param properties 自定义Kafka集群配置
     * @return 合并后的消费者配置对象，其中已应用配置继承逻辑和启用状态计算
     */
    protected KafkaClusterProperties.ProducerConfig initAndGetProducerProperties(KafkaClusterProperties properties) {
        // 获取基础配置
        KafkaClusterProperties.CommonConfig baseCommonProperties = baseProperties.getCommon();
        KafkaClusterProperties.ProducerConfig baseConsumerProperties = baseProperties.getProducer();

        // 获取当前配置
        KafkaClusterProperties.CommonConfig commonProperties = properties.getCommon();
        KafkaClusterProperties.ProducerConfig producerProperties = properties.getProducer();

        // 计算启用状态
        producerProperties.setEnable(initEnabled(baseCommonProperties.getEnable(), baseConsumerProperties.getEnable(),
                commonProperties.getEnable(), producerProperties.getEnable()));
        // 配置合并
        initCommonProperties(producerProperties, commonProperties);
        return producerProperties;
    }

    /**
     * 初始化并获取消费者配置
     * <p>
     * 此方法负责合并基础配置和自定义配置，并计算最终的启用状态
     *
     * @param properties 自定义Kafka集群配置
     * @return 合并后的消费者配置对象，其中已应用配置继承逻辑和启用状态计算
     */
    protected KafkaClusterProperties.ConsumerConfig initAndGetConsumerProperties(KafkaClusterProperties properties) {
        // 获取基础配置
        KafkaClusterProperties.CommonConfig baseCommonProperties = baseProperties.getCommon();
        KafkaClusterProperties.ConsumerConfig baseConsumerProperties = baseProperties.getConsumer();

        // 获取当前配置
        KafkaClusterProperties.CommonConfig commonProperties = properties.getCommon();
        KafkaClusterProperties.ConsumerConfig consumerProperties = properties.getConsumer();

        // 计算启用状态
        baseConsumerProperties.setEnable(initEnabled(baseCommonProperties.getEnable(), baseConsumerProperties.getEnable(),
                commonProperties.getEnable(), baseConsumerProperties.getEnable()));
        // 配置合并
        initCommonProperties(baseConsumerProperties, commonProperties);
        return consumerProperties;
    }

    /**
     * 初始化通用配置属性
     * <p>
     * 此方法将基础配置的属性值填充到自定义配置中，如果自定义配置中的相应属性为空
     * 同时也会将基础配置的附加属性合并到自定义配置的附加属性中
     *
     * @param <T>              继承自 KafkaClusterProperties.CommonConfig 的配置类型
     * @param cusProperties    自定义配置对象，将被填充基础配置的值
     * @param commonProperties 基础配置对象，提供默认值来源
     */
    protected <T extends KafkaClusterProperties.CommonConfig> void initCommonProperties(T cusProperties, KafkaClusterProperties.CommonConfig commonProperties) {
        // 配置合并
        ObjectUtil.setObjIfNull(cusProperties.getBootstrapServers(), () -> cusProperties.setBootstrapServers(commonProperties.getBootstrapServers()));
        ObjectUtil.setObjIfNull(cusProperties.getUsername(), () -> cusProperties.setUsername(commonProperties.getUsername()));
        ObjectUtil.setObjIfNull(cusProperties.getPassword(), () -> cusProperties.setPassword(commonProperties.getPassword()));
        ObjectUtil.setObjIfNull(cusProperties.getConnectionTimeoutMs(), () -> cusProperties.setConnectionTimeoutMs(commonProperties.getConnectionTimeoutMs()));
        ObjectUtil.setObjIfNull(cusProperties.getRequestTimeoutMs(), () -> cusProperties.setRequestTimeoutMs(commonProperties.getRequestTimeoutMs()));

        // 合并通用附加属性到私有附加属性中
        mergeAdditionalProperties(cusProperties.getAdditionalProperties(), commonProperties.getAdditionalProperties());
    }

    /**
     * 将附加属性应用到原始配置中
     * <p>
     * 此方法会将附加属性中的键值对合并到原始配置中，但不会覆盖原始配置中已存在的键
     *
     * @param originalConfigs      原始配置映射，将被更新此映射以包含来自附加属性的新键值对
     * @param additionalProperties 附加属性映射，从中复制到原始配置的键值对
     */
    protected void mergeAdditionalProperties(Map<String, Object> originalConfigs, Map<String, Object> additionalProperties) {
        if (MapUtil.isNotEmpty(additionalProperties)) {
            additionalProperties.forEach((key, value) -> {
                // 确保不会覆盖已经设置的专有配置
                if (!originalConfigs.containsKey(key)) {
                    originalConfigs.put(key, value);
                }
            });
        }
    }

    /**
     * 创建AdminClient连接属性
     *
     * @param bootstrapServers 服务器地址
     * @param requestTimeoutMs 请求超时时间
     * @param username         用户名
     * @param password         密码
     * @return 配置好的Properties对象
     */
    private Properties createAdminClientProperties(String bootstrapServers, Integer requestTimeoutMs, String username, String password) {
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, requestTimeoutMs);

        Map<String, Object> securityConfigs = new HashMap<>();
        configureSecurity(securityConfigs, username, password);
        if (MapUtil.isNotEmpty(securityConfigs)) {
            props.putAll(securityConfigs);
        }

        return props;
    }

    /**
     * 验证Kafka生产者连接是否可用
     * <p>
     * 此方法使用AdminClient连接到Kafka集群，验证连接是否正常
     * 并记录连接验证结果的日志信息
     *
     * @param producerProperties 生产者配置，包含服务器地址、认证信息等连接参数
     */
    protected void validateProducerKafkaConnection(KafkaClusterProperties.ProducerConfig producerProperties) {
        Properties props = createAdminClientProperties(
                producerProperties.getBootstrapServers(),
                producerProperties.getRequestTimeoutMs(),
                producerProperties.getUsername(),
                producerProperties.getPassword()
        );

        // 生产者不需要验证特定主题
        performKafkaValidation(props, producerProperties.getBootstrapServers(),
                StrUtil.EMPTY, getClusterName(), "生产者");
    }

    /**
     * 验证Kafka消费者连接是否可用
     * <p>
     * 此方法使用AdminClient连接到Kafka集群，验证指定的topics是否存在
     * 并记录连接验证结果的日志信息
     *
     * @param consumerProperties 消费者配置，包含服务器地址、认证信息和待验证的主题列表
     */
    protected void validateConsumerKafkaConnection(KafkaClusterProperties.ConsumerConfig consumerProperties) {
        Properties props = createAdminClientProperties(
                consumerProperties.getBootstrapServers(),
                consumerProperties.getRequestTimeoutMs(),
                consumerProperties.getUsername(),
                consumerProperties.getPassword()
        );

        performKafkaValidation(props, consumerProperties.getBootstrapServers(),
                consumerProperties.getTopics(), getClusterName(), "消费者");
    }

    /**
     * 执行Kafka连接验证并记录结果
     *
     * @param props            AdminClient连接属性
     * @param serverAddress    服务器地址
     * @param configuredTopics 配置的主题列表
     * @param clusterName      集群名称
     * @param componentType    组件类型（生产者/消费者）
     */
    private void performKafkaValidation(Properties props, String serverAddress, String configuredTopics, String clusterName, String componentType) {
        try (AdminClient adminClient = AdminClient.create(props)) {
            Set<String> availableTopics = adminClient.listTopics().names().get(3, TimeUnit.SECONDS);

            // 验证配置的topics是否都存在
            Set<String> configuredTopicSet = Set.of(configuredTopics);
            Set<String> missingTopics = configuredTopicSet.stream()
                    .filter(topic -> !availableTopics.contains(topic))
                    .collect(Collectors.toSet());

            if (!missingTopics.isEmpty()) {
                log.warn("【Kafka】{} 集群{}连接验证警告 - 以下topics不存在: {}", clusterName, componentType, missingTopics);
            }

            log.info("【Kafka】{} 集群{}连接验证成功 - 服务器: {}, 可用Topics数量: {}, 配置的Topics数量: {}, 缺失Topics: {}",
                    clusterName,
                    componentType,
                    serverAddress,
                    availableTopics.size(),
                    configuredTopicSet.size(),
                    missingTopics.isEmpty() ? "无" : missingTopics);
        } catch (Exception e) {
            log.error("【Kafka】{} {}集群连接验证失败 - 服务器: {}, 错误信息: ", clusterName, componentType, serverAddress, e);
        }
    }
}