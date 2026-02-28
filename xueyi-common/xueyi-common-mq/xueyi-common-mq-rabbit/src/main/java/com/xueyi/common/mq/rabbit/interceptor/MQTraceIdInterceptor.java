package com.xueyi.common.mq.rabbit.interceptor;

import com.xueyi.common.core.constant.basic.SecurityConstants;
import com.xueyi.common.monitor.skywalking.constant.SkyWalkingConstants;
import com.xueyi.common.monitor.skywalking.util.SkyWalkingLogUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.stereotype.Component;

/**
 * MQ消息TraceId拦截器
 * 用于在MQ消息发送和接收时处理traceId的传递
 *
 * @author xueyi
 */
@Slf4j
@Component
public class MQTraceIdInterceptor {

    /**
     * 创建消息发送前处理器
     * 该处理器会在MQ消息发送前自动执行，负责将当前上下文中的traceId注入到消息头中
     * 确保分布式调用链路的traceId一致性
     * <p>
     * 处理逻辑：
     * 1. 从MDC中获取当前线程的traceId
     * 2. 使用工具类验证并生成有效的traceId
     * 3. 将traceId设置到消息头中供下游服务使用
     *
     * @return MessagePostProcessor 消息后置处理器
     */
    public MessagePostProcessor beforeSend() {
        return message -> {
            try {
                // 1: 从MDC(ThreadLocal)中获取当前线程上下文中的traceId
                String currentTraceId = MDC.get(SkyWalkingConstants.TRACE_ID_MDC_KEY);

                // 2: 使用工具类验证并生成有效的traceId
                String traceId = SkyWalkingLogUtil.getOrGenerateTraceId(currentTraceId);

                // 3: 将traceId注入到MQ消息头中
                MessageProperties properties = message.getMessageProperties();
                if (properties != null) {
                    properties.setHeader(SecurityConstants.BaseSecurity.TRACE_ID_HEADER.getCode(), traceId);
                }

                // 记录调试日志，便于追踪traceId的传递过程
                log.debug("MQ消息发送前注入traceId: {}", traceId);
            } catch (Exception e) {
                // 异常处理：记录警告日志但不中断主流程
                log.warn("MQ消息发送前处理traceId失败", e);
            }
            return message;
        };
    }

    /**
     * 处理消息接收后的traceId设置
     * 该方法会在MQ消息被消费时自动调用，负责从消息头中提取traceId并设置到MDC中
     * 确保当前线程上下文具有正确的traceId用于日志追踪
     * <p>
     * 处理逻辑：
     * 1. 从消息头中获取traceId
     * 2. 使用工具类验证traceId的有效性
     * 3. 将有效的traceId设置到MDC中供当前线程使用
     * 4. 记录调试日志便于问题排查
     *
     * @param message 接收到的MQ消息对象
     */
    public void afterReceive(Message message) {
        try {
            // 获取消息属性对象
            MessageProperties properties = message.getMessageProperties();
            if (properties != null) {
                // 1: 从MQ消息头中提取traceId
                String currentTraceId = properties.getHeader(SecurityConstants.BaseSecurity.TRACE_ID_HEADER.getCode());

                // 步骤2: 验证并生成有效的traceId
                // 如果消息头中没有有效的traceId，则生成新的
                String traceId = SkyWalkingLogUtil.getOrGenerateTraceId(currentTraceId);

                // 3: 将traceId设置到当前线程的MDC中
                MDC.put(SkyWalkingConstants.TRACE_ID_MDC_KEY, traceId);

                // 记录调试信息
                log.debug("MQ消息接收后设置traceId到MDC: {}", traceId);
            }
        } catch (Exception e) {
            // 异常处理：记录警告日志
            log.warn("MQ消息接收后处理traceId失败", e);
        }
    }

    /**
     * 清理MDC中的traceId上下文
     * 该方法用于在MQ消息处理完成后清理线程本地存储中的traceId
     * 防止traceId污染其他不相关的业务逻辑
     * <p>
     * 注意事项：
     * - 通常在消息处理完成后的finally块中调用
     * - 异常情况下也会尝试清理以避免内存泄漏
     * - 清理失败仅记录警告日志，不影响主业务流程
     */
    public void clearTraceId() {
        try {
            // 从当前线程的MDC中移除traceId
            MDC.remove(SkyWalkingConstants.TRACE_ID_MDC_KEY);
        } catch (Exception e) {
            log.warn("清理MQ traceId失败", e);
        }
    }
}
