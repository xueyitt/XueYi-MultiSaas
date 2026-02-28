package com.xueyi.common.mq.rabbit.interceptor;

import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ监听器TraceId增强拦截器
 * 用于自动处理MQ消息的traceId传递
 *
 * @author xueyi
 */
@Slf4j
@Component
@AllArgsConstructor
public class RabbitMQTraceInterceptor implements MethodInterceptor {

    private final MQTraceIdInterceptor mqTraceIdInterceptor;

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        Object[] arguments = invocation.getArguments();

        // 检查参数是否包含Message和Channel
        Message message = null;
        Channel channel = null;

        for (Object arg : arguments) {
            if (arg instanceof Message) {
                message = (Message) arg;
            } else if (arg instanceof Channel) {
                channel = (Channel) arg;
            }
        }

        if (message != null) {
            // 在处理消息前设置traceId
            mqTraceIdInterceptor.afterReceive(message);
        }

        try {
            // 执行原方法
            return invocation.proceed();
        } finally {
            // 处理完成后清理traceId
            mqTraceIdInterceptor.clearTraceId();
        }
    }
}
