# 定义基础镜像变量并设置默认值
ARG BASE_IMAGE=eclipse-temurin:17-jre
# 定义 SkyWalking agent 镜像变量并设置默认值
ARG SKYWALKING_AGENT_IMAGE=apache/skywalking-java-agent:9.5.0-java17

# 第一阶段：从 SkyWalking 官方镜像提取 agent（仅当启用时）
FROM ${SKYWALKING_AGENT_IMAGE} AS skywalking-agent

# 第二阶段：应用构建
FROM ${BASE_IMAGE}

# author
MAINTAINER xueyi

# 设定时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 从第一阶段复制 SkyWalking agent
COPY --from=skywalking-agent /skywalking/agent /skywalking/agent

# 指定路径
WORKDIR /home/xueyi
# 复制jar文件到路径
COPY ./target/xueyi-modules-tenant-exec.jar /home/xueyi/xueyi-modules-tenant.jar

# java附加启动参数
ENV DEFAULT_JAVA_OPTS="-Xms512m -Xmx3g -Duser.timezone=Asia/Shanghai \
-XX:+HeapDumpOnOutOfMemoryError \
-XX:HeapDumpPath=/tmp/heapdump.hprof \
-XX:ErrorFile=/tmp/hs_err_pid%p.log"
ENV JAVA_OPTS = ""

# 设置skywaliking相关参数
# skywalking启动开关 默认关闭
ENV SK_SKYWALKING_ENABLE=false
# 服务名称
ENV SK_AGENT_NAME=xueyi-modules-tenant
# 服务环境标识
ENV SK_ACTIVE_ENV=prod
# skywalkingOAP服务地址
ENV SK_AGENT_AOP_SERVICE=127.0.0.1:11800
# skywalking日志级别
ENV SK_AGENT_LOG_LEVEL=INFO
# skywalking的附加启动参数 - 默认性能监控参数
# ==============================================================================
# 采样跟踪配置
#   skywalking.agent.sample_n_per_3_secs                    每三秒采样数量，默认-1（全量采样）
#   skywalking.agent.slow_dbt                               慢数据库调用阈值（毫秒）
#   skywalking.agent.span_limit_per_segment                 单次跟踪最大span数量限制
#   skywalking.agent.cause_exception_depth                  异常原因链深度
# ==============================================================================
# HTTP/RPC参数收集
#   skywalking.plugin.springmvc.collect_http_params         Spring MVC参数收集
#   skywalking.plugin.tomcat.collect_http_params            Tomcat参数收集
#   skywalking.plugin.httpclient.collect_http_params        HttpClient参数收集
# ==============================================================================
# 数据库/缓存参数收集
#   skywalking.plugin.jdbc.trace_sql_parameters             SQL参数跟踪
#   skywalking.plugin.jdbc.sql_parameters_max_length        SQL参数最大长度
#   skywalking.plugin.lettuce.trace_redis_parameters        Redis参数跟踪
# ==============================================================================
# 静态资源过滤
#   skywalking.agent.ignore_suffix                          忽略跟踪的静态资源后缀
# ==============================================================================
# JVM监控配置
#   skywalking.agent.jvm_info_send_interval                 JVM信息上报间隔（秒）
#   skywalking.agent.jvm_metrics_send_interval              JVM指标上报间隔（秒）
# ==============================================================================
# 缓冲区配置
#   skywalking.buffer.channel_size                          缓冲区通道大小
#   skywalking.buffer.buffer_size                           缓冲区容量大小
# ==============================================================================
# 连接健康检查
#   skywalking.collector.heartbeat_period                   心跳上报间隔（秒）
#   skywalking.collector.grpc_upstream_timeout              gRPC上游超时时间（秒）
#   skywalking.collector.max_retry                          最大重试次数
# ==============================================================================
ENV DEFAULT_JAVA_SKYWALKING_OPTS="\
-Dskywalking.agent.sample_n_per_3_secs=200 \
-Dskywalking.agent.slow_dbt=500 \
-Dskywalking.agent.span_limit_per_segment=300 \
-Dskywalking.agent.cause_exception_depth=5 \
\
-Dskywalking.plugin.springmvc.collect_http_params=true \
-Dskywalking.plugin.tomcat.collect_http_params=true \
-Dskywalking.plugin.httpclient.collect_http_params=true \
\
-Dskywalking.plugin.jdbc.trace_sql_parameters=true \
-Dskywalking.plugin.jdbc.sql_parameters_max_length=512 \
-Dskywalking.plugin.lettuce.trace_redis_parameters=true \
\
-Dskywalking.agent.ignore_suffix=.jpg,.jpeg,.png,.gif,.bmp,.ico,.svg,.webp,.css,.js,.woff,.woff2,.ttf,.eot,.otf,.mp3,.mp4,.wav,.pdf,.zip,.rar,.xml,.json \
\
-Dskywalking.agent.jvm_info_send_interval=60 \
-Dskywalking.agent.jvm_metrics_send_interval=60 \
\
-Dskywalking.buffer.channel_size=5 \
-Dskywalking.buffer.buffer_size=300 \
\
-Dskywalking.collector.heartbeat_period=30 \
-Dskywalking.collector.grpc_upstream_timeout=30 \
-Dskywalking.collector.max_retry=3 \
"
ENV JAVA_SKYWALKING_OPTS=""

# 启动时根据环境变量决定是否启用 SkyWalking agent
ENTRYPOINT ["/bin/sh", "-c", \
    "if [ \"$SK_SKYWALKING_ENABLE\" = \"true\" ]; then \
        echo '=== SkyWalking Agent 已启用 ==='; \
        echo \"JAVA_SKYWALKING_OPTS: $DEFAULT_JAVA_SKYWALKING_OPTS $JAVA_SKYWALKING_OPTS\"; \
        echo \"JAVA_OPTS: $DEFAULT_JAVA_OPTS $JAVA_OPTS\"; \
        java \
        -Dskywalking.enable=$SK_SKYWALKING_ENABLE \
        -javaagent:/skywalking/agent/skywalking-agent.jar \
        -Dskywalking.agent.service_name=[${SK_ACTIVE_ENV}]${SK_AGENT_NAME} \
        -Dskywalking.collector.backend_service=$SK_AGENT_AOP_SERVICE \
        -Dskywalking.logging.level=$SK_AGENT_LOG_LEVEL \
        ${DEFAULT_JAVA_SKYWALKING_OPTS:+$DEFAULT_JAVA_SKYWALKING_OPTS} \
        ${JAVA_SKYWALKING_OPTS:+$JAVA_SKYWALKING_OPTS} \
        ${DEFAULT_JAVA_OPTS:+$DEFAULT_JAVA_OPTS} \
        ${JAVA_OPTS:+$JAVA_OPTS} \
        -jar xueyi-modules-tenant.jar; \
    else \
        echo '=== SkyWalking Agent 已禁用 ==='; \
        echo \"JAVA_OPTS: $DEFAULT_JAVA_OPTS $JAVA_OPTS\"; \
        java \
        ${DEFAULT_JAVA_OPTS:+$DEFAULT_JAVA_OPTS} \
        ${JAVA_OPTS:+$JAVA_OPTS} \
        -jar xueyi-modules-tenant.jar; \
    fi"]