# DROP DATABASE IF EXISTS `xy-config`;
#
# CREATE DATABASE  `xy-config` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

# SET NAMES utf8mb4;
# SET FOREIGN_KEY_CHECKS = 0;
#
# USE `xy-config`;


/******************************************/
/*   表名称 = config_info                  */
/******************************************/
CREATE TABLE `config_info` (
    `id`                 bigint(20)    NOT NULL AUTO_INCREMENT COMMENT 'id',
    `data_id`            varchar(255)  NOT NULL COMMENT 'data_id',
    `group_id`           varchar(128)           DEFAULT NULL COMMENT 'group_id',
    `content`            longtext      NOT NULL COMMENT 'content',
    `md5`                varchar(32)            DEFAULT NULL COMMENT 'md5',
    `gmt_create`         datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    `src_user`           text COMMENT 'source user',
    `src_ip`             varchar(50)            DEFAULT NULL COMMENT 'source ip',
    `app_name`           varchar(128)           DEFAULT NULL COMMENT 'app_name',
    `tenant_id`          varchar(128)           DEFAULT '' COMMENT '租户字段',
    `c_desc`             varchar(256)           DEFAULT NULL COMMENT 'configuration description',
    `c_use`              varchar(64)            DEFAULT NULL COMMENT 'configuration usage',
    `effect`             varchar(64)            DEFAULT NULL COMMENT '配置生效的描述',
    `type`               varchar(64)            DEFAULT NULL COMMENT '配置的类型',
    `c_schema`           text COMMENT '配置的模式',
    `encrypted_data_key` varchar(1024) NOT NULL DEFAULT '' COMMENT '密钥',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_configinfo_datagrouptenant` (`data_id`, `group_id`, `tenant_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8
  COLLATE = utf8_bin COMMENT ='config_info';

/******************************************/
/*   表名称 = config_info  since 2.5.0                */
/******************************************/
CREATE TABLE `config_info_gray` (
    `id`                 bigint unsigned NOT NULL AUTO_INCREMENT COMMENT 'id',
    `data_id`            varchar(255)    NOT NULL COMMENT 'data_id',
    `group_id`           varchar(128)    NOT NULL COMMENT 'group_id',
    `content`            longtext        NOT NULL COMMENT 'content',
    `md5`                varchar(32)              DEFAULT NULL COMMENT 'md5',
    `src_user`           text COMMENT 'src_user',
    `src_ip`             varchar(100)             DEFAULT NULL COMMENT 'src_ip',
    `gmt_create`         datetime(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT 'gmt_create',
    `gmt_modified`       datetime(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT 'gmt_modified',
    `app_name`           varchar(128)             DEFAULT NULL COMMENT 'app_name',
    `tenant_id`          varchar(128)             DEFAULT '' COMMENT 'tenant_id',
    `gray_name`          varchar(128)    NOT NULL COMMENT 'gray_name',
    `gray_rule`          text            NOT NULL COMMENT 'gray_rule',
    `encrypted_data_key` varchar(256)    NOT NULL DEFAULT '' COMMENT 'encrypted_data_key',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_configinfogray_datagrouptenantgray` (`data_id`, `group_id`, `tenant_id`, `gray_name`),
    KEY `idx_dataid_gmt_modified` (`data_id`, `gmt_modified`),
    KEY `idx_gmt_modified` (`gmt_modified`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8 COMMENT ='config_info_gray';

/******************************************/
/*   表名称 = config_tags_relation         */
/******************************************/
CREATE TABLE `config_tags_relation` (
    `id`        bigint(20)   NOT NULL COMMENT 'id',
    `tag_name`  varchar(128) NOT NULL COMMENT 'tag_name',
    `tag_type`  varchar(64)  DEFAULT NULL COMMENT 'tag_type',
    `data_id`   varchar(255) NOT NULL COMMENT 'data_id',
    `group_id`  varchar(128) NOT NULL COMMENT 'group_id',
    `tenant_id` varchar(128) DEFAULT '' COMMENT 'tenant_id',
    `nid`       bigint(20)   NOT NULL AUTO_INCREMENT COMMENT 'nid, 自增长标识',
    PRIMARY KEY (`nid`),
    UNIQUE KEY `uk_configtagrelation_configidtag` (`id`, `tag_name`, `tag_type`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8
  COLLATE = utf8_bin COMMENT ='config_tag_relation';

/******************************************/
/*   表名称 = group_capacity               */
/******************************************/
CREATE TABLE `group_capacity` (
    `id`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `group_id`          varchar(128)        NOT NULL DEFAULT '' COMMENT 'Group ID，空字符表示整个集群',
    `quota`             int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '配额，0表示使用默认值',
    `usage`             int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '使用量',
    `max_size`          int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
    `max_aggr_count`    int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '聚合子配置最大个数，，0表示使用默认值',
    `max_aggr_size`     int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
    `max_history_count` int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '最大变更历史数量',
    `gmt_create`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_id` (`group_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8
  COLLATE = utf8_bin COMMENT ='集群、各Group容量信息表';

/******************************************/
/*   表名称 = his_config_info              */
/******************************************/
CREATE TABLE `his_config_info` (
    `id`                 bigint(20) unsigned NOT NULL COMMENT 'id',
    `nid`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT 'nid, 自增标识',
    `data_id`            varchar(255)        NOT NULL COMMENT 'data_id',
    `group_id`           varchar(128)        NOT NULL COMMENT 'group_id',
    `app_name`           varchar(128)                 DEFAULT NULL COMMENT 'app_name',
    `content`            longtext            NOT NULL COMMENT 'content',
    `md5`                varchar(32)                  DEFAULT NULL COMMENT 'md5',
    `gmt_create`         datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified`       datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    `src_user`           text COMMENT 'source user',
    `src_ip`             varchar(50)                  DEFAULT NULL COMMENT 'source ip',
    `op_type`            char(10)                     DEFAULT NULL COMMENT 'operation type',
    `tenant_id`          varchar(128)                 DEFAULT '' COMMENT '租户字段',
    `encrypted_data_key` varchar(1024)       NOT NULL DEFAULT '' COMMENT '密钥',
    `publish_type`       varchar(50)                  DEFAULT 'formal' COMMENT 'publish type gray or formal',
    `gray_name`          varchar(50)                  DEFAULT NULL COMMENT 'gray name',
    `ext_info`           longtext                     DEFAULT NULL COMMENT 'ext info',
    PRIMARY KEY (`nid`),
    KEY `idx_gmt_create` (`gmt_create`),
    KEY `idx_gmt_modified` (`gmt_modified`),
    KEY `idx_did` (`data_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8
  COLLATE = utf8_bin COMMENT ='多租户改造';


/******************************************/
/*   表名称 = tenant_capacity              */
/******************************************/
CREATE TABLE `tenant_capacity` (
    `id`                bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tenant_id`         varchar(128)        NOT NULL DEFAULT '' COMMENT 'Tenant ID',
    `quota`             int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '配额，0表示使用默认值',
    `usage`             int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '使用量',
    `max_size`          int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
    `max_aggr_count`    int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '聚合子配置最大个数',
    `max_aggr_size`     int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
    `max_history_count` int(10) unsigned    NOT NULL DEFAULT '0' COMMENT '最大变更历史数量',
    `gmt_create`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_id` (`tenant_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8
  COLLATE = utf8_bin COMMENT ='租户容量信息表';


CREATE TABLE `tenant_info` (
    `id`            bigint(20)   NOT NULL AUTO_INCREMENT COMMENT 'id',
    `kp`            varchar(128) NOT NULL COMMENT 'kp',
    `tenant_id`     varchar(128) default '' COMMENT 'tenant_id',
    `tenant_name`   varchar(128) default '' COMMENT 'tenant_name',
    `tenant_desc`   varchar(256) DEFAULT NULL COMMENT 'tenant_desc',
    `create_source` varchar(32)  DEFAULT NULL COMMENT 'create_source',
    `gmt_create`    bigint(20)   NOT NULL COMMENT '创建时间',
    `gmt_modified`  bigint(20)   NOT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tenant_info_kptenantid` (`kp`, `tenant_id`),
    KEY `idx_tenant_id` (`tenant_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8
  COLLATE = utf8_bin COMMENT ='tenant_info';

CREATE TABLE `users` (
    `username` varchar(50)  NOT NULL PRIMARY KEY COMMENT 'username',
    `password` varchar(500) NOT NULL COMMENT 'password',
    `enabled`  boolean      NOT NULL COMMENT 'enabled'
);

CREATE TABLE `roles` (
    `username` varchar(50) NOT NULL COMMENT 'username',
    `role`     varchar(50) NOT NULL COMMENT 'role',
    UNIQUE INDEX `idx_user_role` (`username` ASC, `role` ASC) USING BTREE
);

CREATE TABLE `permissions` (
    `role`     varchar(50)  NOT NULL COMMENT 'role',
    `resource` varchar(128) NOT NULL COMMENT 'resource',
    `action`   varchar(8)   NOT NULL COMMENT 'action',
    UNIQUE INDEX `uk_role_permission` (`role`, `resource`, `action`) USING BTREE
);

INSERT INTO config_info (id, data_id, group_id, content, md5, gmt_create, gmt_modified, src_user, src_ip, app_name, tenant_id, c_desc, c_use, effect, type, c_schema, encrypted_data_key)
VALUES  (1, 'application-dev.yml', 'DEFAULT_GROUP', 'spring:\r\n  # feign 配置\r\n  cloud:\r\n    openfeign:\r\n      okhttp:\r\n        enabled: true\r\n      httpclient:\r\n        enabled: false\r\n      client:\r\n        config:\r\n          default:\r\n            connectTimeout: 10000\r\n            readTimeout: 10000\r\n      compression:\r\n        request:\r\n          enabled: true\r\n        response:\r\n          enabled: true\r\nfeign:\r\n  sentinel:\r\n    enabled: true\r\n\r\n# 暴露监控端点\r\nmanagement:\r\n  endpoints:\r\n    web:\r\n      exposure:\r\n        include: \' *\'\r\n\r\nxueyi:\r\n  # 安全配置\r\n  security:\r\n    # 密钥\r\n    secret:\r\n      # 网关地址\r\n      gatewayUrl: ${secret.security.secret.gatewayUrl}\r\n      # 令牌秘钥\r\n      token: ${secret.security.secret.token}\r\n      # 平台登录秘钥\r\n      platform: ${secret.security.secret.platform}', 'fbdbd8e046cef466dc1c71f0d66051c2', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '通用配置', null, null, 'yaml', null, ''),
        (2, 'application-secret-dev.yml', 'DEFAULT_GROUP', 'secret:\r\n  # redis参数信息\r\n  redis:\r\n    host: 127.0.0.1\r\n    port: 6379\r\n    password:\r\n    database: 0\r\n  # 安全配置信息\r\n  security:\r\n    secret:\r\n      # 网关地址\r\n      gatewayUrl: http://localhost:8080\r\n      # 令牌秘钥\r\n      token: sptAaFDyDNKSWjtc0JTWyT5zCX6QGsRShk4b4Zb6SFe4WtJC0rbKcn2mftrWyrPbTmw0HtNAaKai09etfHcTTX3Zt9RKKArp9TfJY59tCEAm7BfBCMN7rKjNXTCydCsJnX0wtzcwZmPnk1i3hEA080t7\r\n      # 平台登录秘钥\r\n      platform: QCSx16hXabG2CdPCdeAA8HPmhz8jfH1T\r\n  # 服务状态监控参数信息\r\n  monitor:\r\n    name: xueyi\r\n    password: xueyi123\r\n    title: 服务状态监控\r\n  # swagger参数信息\r\n  swagger:\r\n    author:\r\n      name: xueyi\r\n      email: xueyitt@qq.com\r\n    version: v3.0.2\r\n    title: 接口文档\r\n    license: Powered By xueyi\r\n    licenseUrl: https://doc.xueyitt.cn\r\n  # datasource主库参数信息\r\n  datasource:\r\n    driver-class-name: com.mysql.cj.jdbc.Driver\r\n    url: jdbc:mysql://localhost:3306/xy-cloud?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&allowMultiQueries=true&serverTimezone=GMT%2B8\r\n    username: root\r\n    password: password\r\n  # nacos参数信息\r\n  nacos:\r\n    serverAddr: 127.0.0.1:8848\r\n    namespace:\r\n    username:\r\n    password:\r\n  # RabbitMQ 配置\r\n  rabbitmq:\r\n    # 开关\r\n    isOpen: false\r\n    # 默认地址\r\n    host: 127.0.0.1\r\n    # 默认端口\r\n    port: 5672\r\n    # 账号\r\n    username: guest\r\n    # 密码\r\n    password: guest\r\n    # 前缀标识\r\n    prefix: xueyitt\r\n    # 环境标识 最终生成/访问的MQ exchange|queue 格式为：前缀标识.环境标识.自定义exchange|queue名称 如：xueyitt.dev.xxxxx\r\n    evn: dev\r\n  # MQTT 配置\r\n  mqtt:\r\n    # 开关\r\n    isOpen: false\r\n    # 连接地址\r\n    hostUrl: tcp://127.0.0.1:1883\r\n    # 账号\r\n    username: admin\r\n    # 密码\r\n    password: password\r\n    # 前缀标识\r\n    prefix: xueyitt\r\n    # 环境标识\r\n    evn: dev\r\n\r\nxueyi:\r\n  # 远程服务映射配置\r\n  remote:\r\n    service:\r\n      # 认证服务\r\n      auth: xueyi-auth\r\n      # 文件服务\r\n      file: xueyi-file\r\n      # 系统服务\r\n      system: xueyi-system\r\n      # 租管服务\r\n      tenant: xueyi-tenant\r\n      # 定时任务服务\r\n      job: xueyi-job\r\n      # 代码生成服务\r\n      gen: xueyi-gen\r\n      # 监控服务\r\n      monitor: xueyi-monitor\r\n      # 服务映射（供融合服务别名转发or定时任务请求转发）\r\n      mapping:\r\n        - service-name: 认证服务\r\n          service-id: xueyi-auth\r\n          mapping-id: xueyi-auth\r\n        - service-name: 文件服务\r\n          service-id: xueyi-file\r\n          mapping-id: xueyi-file\r\n        - service-name: 系统服务\r\n          service-id: xueyi-system\r\n          mapping-id: xueyi-system\r\n        - service-name: 租管服务\r\n          service-id: xueyi-tenant\r\n          mapping-id: xueyi-tenant\r\n        - service-name: 定时任务服务\r\n          service-id: xueyi-job\r\n          mapping-id: xueyi-job\r\n        - service-name: 代码生成服务\r\n          service-id: xueyi-gen\r\n          mapping-id: xueyi-gen\r\n        - service-name: 监控服务\r\n          service-id: xueyi-monitor\r\n          mapping-id: xueyi-monitor\r\n', 'fd87cd5df601aed8b0a2a4d3c9554f85', '2024-03-18 09:14:31', '2026-01-06 14:10:22', 'nacos', '10.42.0.1', '', '', '通用参数配置', '', '', 'yaml', '', ''),
        (3, 'application-datasource-dev.yml', 'DEFAULT_GROUP', '# spring配置\r\nspring:\r\n  data:\r\n    redis:\r\n      host: ${secret.redis.host}\r\n      port: ${secret.redis.port}\r\n      password: ${secret.redis.password}\r\n      database: ${secret.redis.database}\r\n  datasource:\r\n    dynamic:\r\n      hikari:\r\n        # 连接超时时间：毫秒\r\n        connection-timeout: 30000\r\n        # 连接测试活性最长时间：毫秒\r\n        validation-timeout: 5000\r\n        # 空闲连接最大存活时间\r\n        idle-timeout: 300000\r\n        # 连接最大存活时间\r\n        max-lifetime: 600000\r\n        # 最大连接数\r\n        max-pool-size: 20\r\n        # 最小空闲连接\r\n        min-idle: 10\r\n      datasource:\r\n          # 主库数据源\r\n          master:\r\n            driver-class-name: ${secret.datasource.driver-class-name}\r\n            url: ${secret.datasource.url}\r\n            username: ${secret.datasource.username}\r\n            password: ${secret.datasource.password}\r\n          # 数据源信息会通过master库进行获取并生成，请在主库的xy_tenant_source中配置即可\r\n      # seata: true    # 开启seata代理，开启后默认每个数据源都代理，如果某个不需要代理可单独关闭\r\n\r\n# mybatis-plus配置\r\nmybatis-plus:\r\n  global-config:\r\n    # 是否控制台 print mybatis-plus 的 LOGO\r\n    banner: false\r\n    db-config:\r\n      # 字段验证策略之 select\r\n      selectStrategy: NOT_EMPTY\r\n      # 字段验证策略之 insert\r\n      insertStrategy: NOT_NULL\r\n      # 字段验证策略之 update\r\n      updateStrategy: ALWAYS\r\n      # 全局逻辑删除的实体字段名\r\n      logic-delete-field: delFlag\r\n      # 逻辑已删除值\r\n      logic-delete-value: 1\r\n      # 逻辑未删除值\r\n      logic-not-delete-value: 0\r\n  configuration:\r\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\r\n\r\n# seata配置\r\nseata:\r\n  # 默认关闭，如需启用spring.datasource.dynami.seata需要同时开启\r\n  enabled: false\r\n  # Seata 应用编号，默认为 ${spring.application.name}\r\n  application-id: ${spring.application.name}\r\n  # Seata 事务组编号，用于 TC 集群名\r\n  tx-service-group: ${spring.application.name}-group\r\n  # 关闭自动代理\r\n  enable-auto-data-source-proxy: false\r\n  config:\r\n    type: nacos\r\n    nacos:\r\n      serverAddr: ${secret.nacos.serverAddr}\r\n      namespace: ${secret.nacos.namespace}\r\n      username: ${secret.nacos.username}\r\n      password: ${secret.nacos.password}\r\n      group: SEATA_GROUP\r\n  registry:\r\n    type: nacos\r\n    nacos:\r\n      application: seata-server\r\n      server-addr: ${secret.nacos.serverAddr}\r\n      namespace: ${secret.nacos.namespace}\r\n      username: ${secret.nacos.username}\r\n      password: ${secret.nacos.password}\r\n\r\n\r\n## springdoc 配置\r\nspringdoc:\r\n  info:\r\n    title: ${application.title}${secret.swagger.title}\r\n    license:\r\n      name: ${secret.swagger.license}\r\n      url: ${secret.swagger.licenseUrl}\r\n    contact:\r\n      name: ${secret.swagger.author.name}\r\n      email: ${secret.swagger.author.email}\r\n    version: ${secret.swagger.version}\r\n    description: ${application.title}${secret.swagger.title}\r\n    termsOfService: ${secret.swagger.licenseUrl}\r\n  api-docs:\r\n    path: /v3/api-docs\r\n    enabled: true\r\n  group-configs:\r\n    - group: \'default\'\r\n      paths-to-match: \'/**\'\r\n      packages-to-scan:\r\n        - com.xueyi\r\n      display-name: ${application.title}-${secret.swagger.version}\r\n', '96c83b173d9f4a5ca10cd971efdc81e8', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '通用动态多数据源配置', null, null, 'yaml', null, ''),
        (4, 'application-mq-rabbit-dev.yml', 'DEFAULT_GROUP', 'xueyi:\r\n  # MQ配置\r\n  mq:\r\n    # Rabbit配置\r\n    rabbit:\r\n      # 开关\r\n      isOpen: ${secret.rabbitmq.isOpen}\r\n      # 前缀标识\r\n      prefix: ${secret.rabbitmq.prefix}\r\n      # 环境标识\r\n      evn: ${secret.rabbitmq.evn}\r\n\r\nspring:\r\n  # RabbitMQ 配置\r\n  rabbitmq:\r\n    # 地址  \r\n    host: ${secret.rabbitmq.host}\r\n    # 端口\r\n    port: ${secret.rabbitmq.port}\r\n    # 账号\r\n    username: ${secret.rabbitmq.username}\r\n    # 密码\r\n    password: ${secret.rabbitmq.password}\r\n    # 消息监听器配置\r\n    listener:\r\n      # 消息监听容器类型，默认 simple\r\n      type: simple\r\n      simple:\r\n        # 消息确认模式，none、manual和auto\r\n        acknowledge-mode: none\r\n        # 应用启动时是否启动容器，默认true\r\n        auto-startup: true\r\n        # listener最小消费者数\r\n        concurrency: 10\r\n        # listener最大消费者数\r\n        max-concurrency: 100\r\n        # 一个消费者最多可处理的nack消息数量\r\n        prefetch: 10\r\n        # 被拒绝的消息是否重新入队,默认true\r\n        default-requeue-rejected: true\r\n        # 如果容器声明的队列不可用，是否失败；或如果在运行时删除一个或多个队列，是否停止容器,默认true\r\n        missing-queues-fatal: true\r\n        # 空闲容器事件应多久发布一次\r\n        idle-event-interval: 10\r\n        # 重试配置\r\n        retry:\r\n          # 是否开启消费者重试，默认false\r\n          enabled: true\r\n          # 尝试发送消息的时间间隔，默认1000ms\r\n          initial-interval: 5000ms\r\n          # 最大重试次数,默认3\r\n          max-attempts: 3\r\n          # 最大重试间隔，默认10000ms\r\n          max-interval: 10000ms\r\n          # 应用于前一个重试间隔的乘数，间隔时间*乘子=下一次的间隔时间，不能超过max-interval\r\n          # 以initial-interval=5000ms,multiplier=2为例：第一次间隔 5 秒，第二次间隔 10 秒，以此类推\r\n          multiplier: 1\r\n          # 重试是无状态还是有状态,默认true\r\n          stateless: true', 'ef3f8fbcef9fde149d2b6b36cf857b32', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', 'rabbitMQ通用连接配置', null, null, 'yaml', null, ''),
        (5, 'application-mq-mqtt-dev.yml', 'DEFAULT_GROUP', 'xueyi:\r\n  # MQ配置\r\n  mq:\r\n    # mqtt 配置\r\n    mqtt:\r\n      # 开关\r\n      isOpen: ${secret.mqtt.isOpen}\r\n      # 连接地址\r\n      hostUrl: ${secret.mqtt.hostUrl}\r\n      # 账号\r\n      username: ${secret.mqtt.username}\r\n      # 密码\r\n      password: ${secret.mqtt.password}\r\n      # 前缀标识\r\n      prefix: ${secret.mqtt.prefix}\r\n      # 环境标识\r\n      evn: ${secret.mqtt.evn}\r\n      # 客户端Id，同一台服务器下，不允许出现重复的客户端Id\r\n      clientId: ${spring.application.name}-${secret.mqtt.prefix}-${secret.mqtt.evn}', 'ef3f8fbcef9fde149d2b6b36cf857b31', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', 'MQTT通用连接配置', null, null, 'yaml', null, ''),
        (6, 'xueyi-gateway-dev.yml', 'DEFAULT_GROUP', '# spring配置\r\nspring:\r\n  data:\r\n    redis:\r\n      host: ${secret.redis.host}\r\n      port: ${secret.redis.port}\r\n      password: ${secret.redis.password}\r\n      database: ${secret.redis.database}\r\n  cloud:\r\n    gateway:\r\n      server:\r\n        webflux:\r\n          discovery:\r\n            locator:\r\n              lowerCaseServiceId: true\r\n              enabled: true\r\n          routes:\r\n            # 认证中心\r\n            - id: xueyi-auth\r\n              uri: lb://xueyi-auth\r\n              predicates:\r\n                - Path=/auth/**\r\n              filters:\r\n                # 验证码处理\r\n                - CacheRequestFilter\r\n                - ValidateCodeFilter\r\n                - StripPrefix=1\r\n            # 代码生成\r\n            - id: xueyi-gen\r\n              uri: lb://xueyi-gen\r\n              predicates:\r\n                - Path=/code/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 定时任务\r\n            - id: xueyi-job\r\n              uri: lb://xueyi-job\r\n              predicates:\r\n                - Path=/schedule/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 系统模块\r\n            - id: xueyi-system\r\n              uri: lb://xueyi-system\r\n              predicates:\r\n                - Path=/system/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 租户模块\r\n            - id: xueyi-tenant\r\n              uri: lb://xueyi-tenant\r\n              predicates:\r\n                - Path=/tenant/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 文件服务\r\n            - id: xueyi-file\r\n              uri: lb://xueyi-file\r\n              predicates:\r\n                - Path=/file/**\r\n              filters:\r\n                - StripPrefix=1\r\n\r\n# knife4j 网关聚合\r\nknife4j:\r\n  gateway:\r\n    enabled: true\r\n    # 指定服务发现的模式聚合微服务文档，并且是默认 default 分组\r\n    strategy: discover\r\n    discover:\r\n      # OpenAPI 3.0 规范 \r\n      version: openapi3\r\n      enabled: true\r\n      # 需要排除的微服务\r\n      excluded-services:\r\n        - xueyi-auth\r\n        - xueyi-monitor\r\n\r\n# 安全配置\r\nsecurity:\r\n  # 验证码\r\n  captcha:\r\n    enabled: false\r\n    type: math\r\n  # 防止XSS攻击\r\n  xss:\r\n    enabled: false\r\n    excludeUrls:\r\n      - /system/notice\r\n  # 不校验白名单\r\n  ignore:\r\n    whites:\r\n      - /code\r\n      - /system/admin/login/admin/getEnterpriseByDomainName\r\n      - /auth/oauth2/token\r\n      - /auth/oauth2/logout\r\n      - /auth/token/register\r\n      - /doc.html\r\n      - /webjars/**\r\n      - /v3/api-docs/*\r\n      - /*/v3/api-docs\r\n      - /csrf\r\n      - /actuator/*', '85d5da7fa154f52ce0a607a8916f9ab0', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '网关模块', null, null, 'yaml', null, ''),
        (7, 'xueyi-auth-dev.yml', 'DEFAULT_GROUP', '# spring配置\r\nspring:\r\n  data:\r\n    redis:\r\n      host: ${secret.redis.host}\r\n      port: ${secret.redis.port}\r\n      password: ${secret.redis.password}\r\n      database: ${secret.redis.database}\r\n', '74142af8af5c8621fbefb00c2f176ba7', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '认证中心', null, null, 'yaml', null, ''),
        (8, 'xueyi-monitor-dev.yml', 'DEFAULT_GROUP', '# spring配置\r\nspring:\r\n  security:\r\n    user:\r\n      name: ${secret.monitor.name}\r\n      password: ${secret.monitor.password}\r\n  boot:\r\n    admin:\r\n      ui:\r\n        title: ${secret.security.title}\r\n', '84c63fcf0c9fadc553a51f32c4a8e7bd', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '监控中心', null, null, 'yaml', null, ''),
        (9, 'xueyi-tenant-dev.yml', 'DEFAULT_GROUP', 'xueyi:\r\n  # 租户配置\r\n  tenant:\r\n    # 公共表配置\r\n    common-table:\r\n      - sys_menu\r\n      - sys_module\r\n    # 非租户表配置\r\n    exclude-table:\r\n      - te_tenant\r\n      - te_strategy\r\n      - te_source\r\n\r\n# 租户库必需数据表\r\nsource-config:\r\n  slave-table:\r\n    - sys_dept\r\n    - sys_post\r\n    - sys_user\r\n    - sys_user_post_merge\r\n    - sys_role\r\n    - sys_role_module_merge\r\n    - sys_role_menu_merge\r\n    - sys_role_dept_merge\r\n    - sys_role_post_merge\r\n    - sys_organize_role_merge\r\n    - sys_operate_log\r\n    - sys_login_log\r\n    - sys_notice\r\n    - sys_notice_log\r\n    - sys_job_log\r\n    - sys_file\r\n    - sys_file_folder\r\n\r\n# mybatis-plus配置\r\nmybatis-plus:\r\n  # 搜索指定包别名\r\n  typeAliasesPackage: com.xueyi.tenant\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n\r\n#seata配置\r\nseata:\r\n  # 服务配置项\r\n  service:\r\n    # 虚拟组和分组的映射\r\n    vgroup-mapping:\r\n      xueyi-tenant-group: default\r\n', '78eae442b7312725bb57a933d5b55ba1', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '租户模块', null, null, 'yaml', null, ''),
        (10, 'xueyi-system-dev.yml', 'DEFAULT_GROUP', 'xueyi:\r\n  # 租户配置\r\n  tenant:\r\n    # 公共表配置\r\n    common-table:\r\n      - sys_menu\r\n      - sys_module\r\n    # 非租户表配置\r\n    exclude-table:\r\n      - te_tenant\r\n      - te_strategy\r\n      - sys_auth_group\r\n      - sys_auth_group_menu_merge\r\n      - sys_auth_group_module_merge\r\n      - sys_tenant_auth_group_merge\r\n      - sys_oauth_client\r\n  # MQ配置\r\n  mq:\r\n    # Rabbit配置\r\n    rabbit:\r\n      # 交换机配置\r\n      exchangeInfos:\r\n          # 交换机类型（direct直连交换机 topic主题交换机 fanout扇出交换机 headers头交换机 x-delayed-message延时消息交换机）\r\n        - type: x-delayed-message\r\n          # 交换机名称\r\n          name: sys_system\r\n          # 是否持久化\r\n          durable: true\r\n          # 自定义参数\r\n          params: \r\n            x-delayed-type: direct\r\n          # 队列配置\r\n          queueInfos:\r\n              # 队列路由键名（当前仅用于示例，请自定义）\r\n            - routingKey: sys_dict_refresh\r\n              # 队列名\r\n              name: sys_dict_refresh\r\n              # 是否持久化\r\n              durable: true\r\n\r\n# mybatis-plus配置\r\nmybatis-plus:\r\n  # 搜索指定包别名\r\n  typeAliasesPackage: com.xueyi.system\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n\r\n#seata配置\r\nseata:\r\n  # 服务配置项\r\n  service:\r\n    # 虚拟组和分组的映射\r\n    vgroup-mapping:\r\n      xueyi-system-group: default\r\n', '75c323c4a82cf340c2a9b0515d619b02', '2024-03-18 09:14:31', '2026-01-06 14:02:57', 'nacos', '10.42.0.1', '', '', '系统模块', '', '', 'yaml', '', ''),
        (11, 'xueyi-gen-dev.yml', 'DEFAULT_GROUP', 'xueyi:\r\n  # 租户配置\r\n  tenant:\r\n    # 非租户表配置\r\n    exclude-table:\r\n      - gen_table\r\n      - gen_table_column\r\n\r\n# mybatis-plus配置\r\nmybatis-plus:\r\n  # 搜索指定包别名\r\n  typeAliasesPackage: com.xueyi.gen\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    jdbc-type-for-null: \'null\'\r\n\r\n# 代码生成\r\ngen: \r\n  # 作者\r\n  author: xueyi\r\n  # ui路径（空代表生成在后端主路径下，可设置为ui项目地址如：C:UsersxueyiMultiSaas-UI）\r\n  uiPath: \r\n  # 自动去除表前缀，默认是true\r\n  autoRemovePre: true\r\n  # 数据库映射\r\n  data-base:\r\n    # 字符串类型\r\n    type-str: ["char", "varchar", "nvarchar", "varchar2"]\r\n    # 文本类型\r\n    type-text: ["tinytext", "text", "mediumtext", "longtext"]\r\n    # 日期类型\r\n    type-date: ["datetime", "time", "date", "timestamp"]\r\n    # 时间类型\r\n    type-time: ["datetime", "time", "date", "timestamp"]\r\n    # 数字类型\r\n    type-number: ["tinyint", "smallint", "mediumint", "int", "number", "integer"]\r\n    # 长数字类型\r\n    type-long: ["bigint"]\r\n    # 浮点类型\r\n    type-float: ["float", "double", "decimal"]\r\n  # 字段配置\r\n  operate:\r\n    # 隐藏详情显示\r\n    not-view: ["id", "createBy", "createTime", "updateBy", "updateTime"]\r\n    # 隐藏新增显示\r\n    not-insert: ["id", "createBy", "createTime", "updateBy", "updateTime"]\r\n    # 隐藏编辑显示\r\n    not-edit: ["id", "createBy", "createTime", "updateBy", "updateTime"]\r\n    # 隐藏列表显示\r\n    not-list: ["id", "createBy", "createTime", "updateBy", "updateTime", "remark"]\r\n    # 隐藏查询显示\r\n    not-query: ["id", "sort", "createBy", "createTime", "updateBy", "updateTime", "remark"]\r\n    # 隐藏导入显示\r\n    not-import: ["id", "createBy", "createTime", "updateBy", "updateTime"]\r\n    # 隐藏导出显示\r\n    not-export: ["id", "sort", "createBy", "updateBy"]\r\n  # 基类配置\r\n  entity:\r\n    # 必定隐藏字段（前后端均隐藏）\r\n    must-hide: ["delFlag", "tenantId", "ancestors"]\r\n    # 后端基类\r\n    back:\r\n      base: ["id", "name", "status", "sort", "remark", "createBy", "createTime", "updateBy", "updateTime", "delFlag"]\r\n      tree: ["parentId", "ancestors", "level"]\r\n      tenant: ["tenantId"]\r\n      common: ["isCommon"]\r\n    # 前端基类\r\n    front:\r\n      base: ["sort", "remark", "createBy", "createName", "createTime", "updateBy", "updateName", "updateTime", "delFlag"]\r\n      tree: ["parentId", "ancestors", "level"]\r\n      tenant: ["tenantId"]\r\n      common: ["isCommon"]\r\n  # 表前缀（与remove-lists对应）\r\n  dict-type-remove: ["sys_", "te_"]\r\n  # 表更替配置\r\n  remove-lists:\r\n      # 表前缀（生成类名不会包含表前缀）\r\n    - prefix: sys_\r\n      # 默认生成包路径 system 需改成自己的模块名称 如 system monitor tool\r\n      rdPackageName: com.xueyi.system\r\n      fePackageName: system\r\n      backPackageRoute: /xueyi-modules/xueyi-system\r\n    - prefix: te_\r\n      rdPackageName: com.xueyi.tenant\r\n      fePackageName: tenant\r\n      backPackageRoute: /xueyi-modules/xueyi-tenant\r\n', '6958933075c2485ae7d720331854daca', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '代码生成', null, null, 'yaml', null, ''),
        (12, 'xueyi-job-dev.yml', 'DEFAULT_GROUP', '# mybatis-plus配置\r\nmybatis-plus:\r\n  # 搜索指定包别名\r\n  typeAliasesPackage: com.xueyi.job\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n\r\n# seata配置\r\nseata:\r\n  # 服务配置项\r\n  service:\r\n    # 虚拟组和分组的映射\r\n    vgroup-mapping:\r\n      xueyi-job-group: default\r\n', 'e12647d92e460c8fabec88a2eaec11a8', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '定时任务', null, null, 'yaml', null, ''),
        (13, 'xueyi-file-dev.yml', 'DEFAULT_GROUP', '# spring配置\r\nspring:\r\n  data:\r\n    redis:\r\n      host: ${secret.redis.host}\r\n      port: ${secret.redis.port}\r\n      password: ${secret.redis.password}\r\n      database: ${secret.redis.database}\r\n\r\n# 本地文件上传\r\nfile:\r\n  domain: http://127.0.0.1:9300\r\n  path: D:/xueyi/uploadPath\r\n  prefix: /statics\r\n\r\n# FastDFS配置\r\nfdfs:\r\n  domain: http://8.129.231.12\r\n  soTimeout: 3000\r\n  connectTimeout: 2000\r\n  trackerList: 8.129.231.12:22122\r\n\r\n# Minio配置\r\nminio:\r\n  url: http://8.129.231.12:9000\r\n  accessKey: minioadmin\r\n  secretKey: minioadmin\r\n  bucketName: test\r\n\r\nsecurity:\r\n  oauth2:\r\n    ignore:\r\n      whites:\r\n        routine:\r\n          - ${file.prefix}/**\r\n', 'dedd21923e079b46c9989ddd634abad5', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '文件服务', null, null, 'yaml', null, ''),
        (14, 'sentinel-xueyi-gateway', 'DEFAULT_GROUP', '[\r\n    {\r\n        "resource": "xueyi-auth",\r\n        "count": 500,\r\n        "grade": 1,\r\n        "limitApp": "default",\r\n        "strategy": 0,\r\n        "controlBehavior": 0\r\n    },\r\n	{\r\n        "resource": "xueyi-system",\r\n        "count": 1000,\r\n        "grade": 1,\r\n        "limitApp": "default",\r\n        "strategy": 0,\r\n        "controlBehavior": 0\r\n    },\r\n	{\r\n        "resource": "xueyi-tenant",\r\n        "count": 500,\r\n        "grade": 1,\r\n        "limitApp": "default",\r\n        "strategy": 0,\r\n        "controlBehavior": 0\r\n    },\r\n	{\r\n        "resource": "xueyi-gen",\r\n        "count": 200,\r\n        "grade": 1,\r\n        "limitApp": "default",\r\n        "strategy": 0,\r\n        "controlBehavior": 0\r\n    },\r\n	{\r\n        "resource": "xueyi-job",\r\n        "count": 300,\r\n        "grade": 1,\r\n        "limitApp": "default",\r\n        "strategy": 0,\r\n        "controlBehavior": 0\r\n    }\r\n]', 'ef3f8fbcef9fde149d2b6b36cf857b30', '2024-03-18 09:14:31', '2024-03-18 09:14:31', null, '10.161.9.10', '', '', '限流策略', null, null, 'json', null, ''),
        (15, 'xueyi-mix-gateway-dev.yml', 'DEFAULT_GROUP', '# spring配置\r\nspring:\r\n  cloud:\r\n    gateway:\r\n      server:\r\n        webflux:\r\n          routes:\r\n            # 认证中心\r\n            - id: xueyi-auth\r\n              uri: lb://xueyi-mix-service\r\n              predicates:\r\n                - Path=/auth/**\r\n              filters:\r\n                # 验证码处理\r\n                - CacheRequestFilter\r\n                - ValidateCodeFilter\r\n                - StripPrefix=1\r\n            # 代码生成\r\n            - id: xueyi-gen\r\n              uri: lb://xueyi-mix-service\r\n              predicates:\r\n                - Path=/code/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 定时任务\r\n            - id: xueyi-job\r\n              uri: lb://xueyi-mix-service\r\n              predicates:\r\n                - Path=/schedule/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 系统模块\r\n            - id: xueyi-system\r\n              uri: lb://xueyi-mix-service\r\n              predicates:\r\n                - Path=/system/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 租户模块\r\n            - id: xueyi-tenant\r\n              uri: lb://xueyi-mix-service\r\n              predicates:\r\n                - Path=/tenant/**\r\n              filters:\r\n                - StripPrefix=1\r\n            # 文件服务\r\n            - id: xueyi-file\r\n              uri: lb://xueyi-mix-service\r\n              predicates:\r\n                - Path=/file/**\r\n              filters:\r\n                - StripPrefix=1\r\n', 'edb45300e51f300bbc159140cff48f12', '2026-01-06 14:20:51', '2026-01-06 14:21:48', 'nacos', '10.42.0.1', '', '', '融合网关模块', '', '', 'yaml', '', ''),
        (16, 'xueyi-mix-service-dev.yml', 'DEFAULT_GROUP', 'xueyi:\r\n  # 远程服务映射配置\r\n  remote:\r\n    service:\r\n      # 认证服务\r\n      auth: xueyi-mix-service\r\n      # 文件服务\r\n      file: xueyi-mix-service\r\n      # 系统服务\r\n      system: xueyi-mix-service\r\n      # 租管服务\r\n      tenant: xueyi-mix-service\r\n      # 定时任务服务\r\n      job: xueyi-mix-service\r\n      # 代码生成服务\r\n      gen: xueyi-mix-service\r\n      # 监控服务\r\n      monitor: xueyi-mix-service\r\n      # 服务映射（供融合服务别名转发or定时任务请求转发）\r\n      mapping:\r\n        - service-name: 认证服务\r\n          service-id: xueyi-auth\r\n          mapping-id: xueyi-mix-service\r\n        - service-name: 文件服务\r\n          service-id: xueyi-file\r\n          mapping-id: xueyi-mix-service\r\n        - service-name: 系统服务\r\n          service-id: xueyi-system\r\n          mapping-id: xueyi-mix-service\r\n        - service-name: 租管服务\r\n          service-id: xueyi-tenant\r\n          mapping-id: xueyi-mix-service\r\n        - service-name: 定时任务服务\r\n          service-id: xueyi-job\r\n          mapping-id: xueyi-mix-service\r\n        - service-name: 代码生成服务\r\n          service-id: xueyi-gen\r\n          mapping-id: xueyi-mix-service\r\n        - service-name: 监控服务\r\n          service-id: xueyi-monitor\r\n          mapping-id: xueyi-mix-service\r\n\r\n  # 租户配置\r\n  tenant:\r\n    # 公共表配置\r\n    common-table:\r\n      # xueyi-system\r\n      - sys_menu\r\n      - sys_module\r\n    # 非租户表配置\r\n    exclude-table:\r\n      # xueyi-tenant\r\n      - te_tenant\r\n      - te_strategy\r\n      - te_source\r\n      # xueyi-system\r\n      - te_tenant\r\n      - te_strategy\r\n      - sys_auth_group\r\n      - sys_auth_group_menu_merge\r\n      - sys_auth_group_module_merge\r\n      - sys_tenant_auth_group_merge\r\n      - sys_oauth_client\r\n      # xueyi-gen\r\n      - gen_table\r\n      - gen_table_column\r\n\r\n  # MQ配置\r\n  mq:\r\n    # Rabbit配置\r\n    rabbit:\r\n      # 交换机配置\r\n      exchangeInfos:\r\n          # 交换机类型（direct直连交换机 topic主题交换机 fanout扇出交换机 headers头交换机 x-delayed-message延时消息交换机）\r\n        - type: x-delayed-message\r\n          # 交换机名称\r\n          name: sys_system\r\n          # 是否持久化\r\n          durable: true\r\n          # 自定义参数\r\n          params: \r\n            x-delayed-type: direct\r\n          # 队列配置\r\n          queueInfos:\r\n              # 队列路由键名（当前仅用于示例，请自定义）\r\n            - routingKey: sys_dict_refresh\r\n              # 队列名\r\n              name: sys_dict_refresh\r\n              # 是否持久化\r\n              durable: true\r\n\r\n# mybatis-plus配置\r\nmybatis-plus:\r\n  # 搜索指定包别名\r\n  typeAliasesPackage: com.xueyi.system,com.xueyi.tenant,com.xueyi.job,com.xueyi.gen\r\n  # 配置mapper的扫描，找到所有的mapper.xml映射文件\r\n  mapperLocations: classpath:mapper/**/*.xml\r\n  configuration:\r\n    # 设置NULL的默认JDBC类型为 NULL\r\n    jdbc-type-for-null: \'null\'\r\n\r\n#seata配置\r\nseata:\r\n  # 服务配置项\r\n  service:\r\n    # 虚拟组和分组的映射\r\n    vgroup-mapping:\r\n      xueyi-service-group: default\r\n\r\n# 文件服务自定义配置\r\n# 本地文件上传\r\nfile:\r\n  domain: http://localhost:12000\r\n  path: D:/xueyi/uploadPath\r\n  prefix: /statics', '3119353df7e429eec755766eb69b19ca', '2026-01-06 14:20:51', '2026-01-06 14:25:02', 'nacos', '10.42.0.1', '', '', '融合业务模块', '', '', 'yaml', '', '');
