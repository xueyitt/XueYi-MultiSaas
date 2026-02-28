package com.xueyi.common.monitor.skywalking.constant;

/**
 * SkyWalking相关常量定义类
 * 用于集中管理SkyWalking日志功能的配置项和标识符
 *
 * @author xueyi
 */
public class SkyWalkingConstants {

    /**
     * SkyWalking日志上传功能启用开关的系统属性名称
     * 可通过JVM参数 `-Dskywalking.enable=true` 启用日志上传功能
     */
    public static final String SKYWALKING_ENABLE = "skywalking.enable";

    /** 定义MDC中存储traceId的键名 */
    public static final String TRACE_ID_MDC_KEY = "tid";

    /**
     * GRPC日志追加器的名称
     * 用于标识SkyWalking的GRPC日志追加器实例
     */
    public static final String GRPC_APPENDER_NAME = "skywalking-grpc-log";

    /**
     * 日志输出格式模板
     * 包含时间戳、traceId、线程名、日志级别、类名及行号、日志消息等信息
     */
    public static final String LOG_PATTERN = "%d{yyyy-MM-dd HH:mm:ss.SSS} [%X{tid:-}] [%thread] %-5level %logger{36}:%L - %msg%n";
}