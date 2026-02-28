package com.xueyi.common.monitor.skywalking.util;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import com.xueyi.common.core.utils.core.IdUtil;
import com.xueyi.common.core.utils.core.ObjectUtil;
import com.xueyi.common.core.utils.core.StrUtil;
import com.xueyi.common.monitor.skywalking.constant.SkyWalkingConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.log.logback.v1.x.TraceIdPatternLogbackLayout;
import org.apache.skywalking.apm.toolkit.log.logback.v1.x.log.GRPCLogClientAppender;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * SkyWalking日志工具类
 * 提供启用、禁用、检查日志上传状态以及获取当前traceId等功能
 *
 * @author xueyi
 */
@Slf4j
public class SkyWalkingLogUtil {

    /**
     * 启用SkyWalking日志上传功能
     *
     * @return 是否启用成功
     */
    public static boolean enableLogging() {
        try {
            // 获取日志记录器上下文
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            // 获取根日志记录器
            Logger rootLogger = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);

            // 检查是否已存在同名的日志追加器
            Appender<ILoggingEvent> existingAppender = rootLogger.getAppender(SkyWalkingConstants.GRPC_APPENDER_NAME);
            if (existingAppender != null) {
                log.info("【skywalking初始化】SkyWalking日志上传已经启用");
                return true;
            }

            // 创建GRPC日志追加器
            Appender<ILoggingEvent> grpcAppender = createGrpcLogAppender(context);
            if (grpcAppender != null) {
                // 将日志追加器添加到根日志记录器
                rootLogger.addAppender(grpcAppender);
                log.info("【skywalking初始化】SkyWalking日志上传已启用");
                return true;
            }

            return false;
        } catch (Exception e) {
            log.error("【skywalking初始化】启用日志上传失败", e);
            return false;
        }
    }

    /**
     * 禁用SkyWalking日志上传功能
     *
     * @return 是否禁用成功
     */
    public static boolean disableLogging() {
        try {
            // 获取日志记录器上下文
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            // 获取根日志记录器
            Logger rootLogger = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);

            // 获取已存在的GRPC日志追加器
            Appender<ILoggingEvent> grpcAppender = rootLogger.getAppender(SkyWalkingConstants.GRPC_APPENDER_NAME);
            if (grpcAppender != null) {
                // 停止并移除日志追加器
                grpcAppender.stop();
                rootLogger.detachAppender(grpcAppender);
                log.info("【skywalking初始化】SkyWalking日志上传已禁用");
                return true;
            }

            log.info("【skywalking初始化】SkyWalking日志上传未启用");
            return true;
        } catch (Exception e) {
            log.error("【skywalking初始化】禁用日志上传失败", e);
            return false;
        }
    }

    /**
     * 检查SkyWalking日志上传功能是否已启用
     *
     * @return 是否已启用
     */
    public static boolean isLoggingEnabled() {
        try {
            // 获取日志记录器上下文
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            // 获取根日志记录器
            Logger rootLogger = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);

            // 获取GRPC日志追加器
            Appender<ILoggingEvent> grpcAppender = rootLogger.getAppender(SkyWalkingConstants.GRPC_APPENDER_NAME);
            // 判断日志追加器是否存在且已启动
            return grpcAppender != null && grpcAppender.isStarted();
        } catch (Exception e) {
            log.error("【skywalking初始化】检查日志上传状态失败", e);
            return false;
        }
    }

    /**
     * 获取或生成traceId
     * 优先从参数获取，其次从SkyWalking获取，最后生成新的UUID
     *
     * @param providedTraceId 提供的traceId（可能为空）
     * @return 有效的traceId
     */
    public static String getOrGenerateTraceId(String providedTraceId) {
        // 1. 如果提供了traceId且有效，直接返回
        if (isValidTraceId(providedTraceId)) {
            return providedTraceId;
        }

        // 2. 尝试从SkyWalking获取
        String traceId = getCurrentTraceId();
        if (isValidTraceId(traceId)) {
            return traceId;
        }

        // 3. 如果都没有，生成新的UUID
        return IdUtil.fastSimpleUUID();
    }

    /**
     * 校验traceId是否有效
     *
     * @param traceId 待校验的traceId
     * @return 是否有效
     */
    public static boolean isValidTraceId(String traceId) {
        return StrUtil.isNotBlank(traceId) && StrUtil.notEqualsAny(traceId, "Ignored_Trace", StrUtil.N_A);
    }

    /**
     * 获取当前线程的traceId
     *
     * @return 当前traceId，如果不存在则返回null
     */
    public static String getCurrentTraceId() {
        // 先从MDC中获取traceId
        String traceId = MDC.get(SkyWalkingConstants.TRACE_ID_MDC_KEY);
        if (StrUtil.isNotBlank(traceId)) {
            return traceId;
        }

        // 尝试从TraceContext中获取traceId
        try {
            traceId = TraceContext.traceId();
            if(isValidTraceId(traceId)) {
                // 将traceId放入MDC供后续使用
                MDC.put(SkyWalkingConstants.TRACE_ID_MDC_KEY, traceId);
                return traceId;
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return null;
    }

    public static boolean isSkyWalkingLoggingEnabled() {
        return ObjectUtil.isNotNull(getCurrentTraceId());
    }

    /**
     * 创建GRPC日志追加器
     *
     * @param context 日志记录器上下文
     * @return 创建的GRPC日志追加器
     */
    private static Appender<ILoggingEvent> createGrpcLogAppender(LoggerContext context) {
        try {
            // 直接创建GRPC日志追加器实例
            GRPCLogClientAppender<ILoggingEvent> grpcAppender = new GRPCLogClientAppender<>();

            // 设置基本属性
            grpcAppender.setContext(context);
            grpcAppender.setName(SkyWalkingConstants.GRPC_APPENDER_NAME);

            // 设置编码器
            Encoder<ILoggingEvent> encoder = createEncoder(context);
            if (encoder != null) {
                // 直接调用setEncoder方法
                grpcAppender.setEncoder(encoder);
            }

            // 启动日志追加器
            grpcAppender.start();

            return grpcAppender;
        } catch (Exception e) {
            log.error("【skywalking初始化】创建GRPC日志追加器失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 创建日志编码器
     *
     * @param context 日志记录器上下文
     * @return 创建的日志编码器，如果创建失败则返回null
     */
    private static Encoder<ILoggingEvent> createEncoder(LoggerContext context) {
        try {
            // 创建LayoutWrappingEncoder
            LayoutWrappingEncoder<ILoggingEvent> encoder = new LayoutWrappingEncoder<>();
            encoder.setContext(context);

            // 动态创建TraceIdPatternLogbackLayout
            TraceIdPatternLogbackLayout layout = createTraceIdPatternLayout(context);
            if (ObjectUtil.isNotNull(layout)) {
                encoder.setLayout(layout);
            } else {
                log.warn("【skywalking初始化】无法创建TraceIdPatternLogbackLayout，使用默认PatternLayout");
                // 回退到默认PatternLayout
                PatternLayout defaultLayout = new PatternLayout();
                defaultLayout.setContext(context);
                defaultLayout.setPattern(SkyWalkingConstants.LOG_PATTERN);
                defaultLayout.start();
                encoder.setLayout(defaultLayout);
            }

            encoder.start();
            return encoder;
        } catch (Exception e) {
            log.error("【skywalking初始化】创建编码器失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 动态创建TraceIdPatternLogbackLayout
     *
     * @param context 日志记录器上下文
     * @return 创建的TraceIdPatternLogbackLayout实例，如果创建失败则返回null
     */
    private static TraceIdPatternLogbackLayout createTraceIdPatternLayout(LoggerContext context) {
        try {
            // 直接创建 TraceIdPatternLogbackLayout 实例
            TraceIdPatternLogbackLayout layout = new TraceIdPatternLogbackLayout();

            // 设置上下文和日志格式
            layout.setContext(context);
            layout.setPattern(SkyWalkingConstants.LOG_PATTERN);
            layout.start();

            return layout;
        } catch (Exception e) {
            log.warn("【skywalking初始化】创建TraceIdPatternLogbackLayout失败: {}", e.getMessage());
            return null;
        }
    }
}