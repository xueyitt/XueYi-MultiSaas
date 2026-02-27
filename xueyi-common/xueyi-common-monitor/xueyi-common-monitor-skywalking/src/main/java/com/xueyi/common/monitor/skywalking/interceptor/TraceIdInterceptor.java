package com.xueyi.common.monitor.skywalking.interceptor;


import com.xueyi.common.core.constant.basic.SecurityConstants;
import com.xueyi.common.core.utils.core.IdUtil;
import com.xueyi.common.core.utils.core.ObjectUtil;
import com.xueyi.common.core.utils.core.StrUtil;
import com.xueyi.common.monitor.skywalking.constant.SkyWalkingConstants;
import com.xueyi.common.monitor.skywalking.util.SkyWalkingLogUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * TraceId拦截器
 * 用于在HTTP请求处理前后生成和管理traceId，支持链路追踪
 *
 * @author xueyi
 */
@Slf4j
@Component
public class TraceIdInterceptor implements HandlerInterceptor {

    /**
     * 在请求处理前执行
     * 1. 尝试从请求头获取traceId
     * 2. 若请求头中无traceId，则尝试从SkyWalking获取
     * 3. 若均未获取到有效traceId，则生成一个新的UUID作为traceId
     * 4. 将traceId存入MDC并添加到响应头中
     * 5. 记录请求开始日志
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  请求处理器
     * @return 是否继续处理请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            // 1. 尝试从请求头获取traceId
            String traceId = request.getHeader(SecurityConstants.BaseSecurity.TRACE_ID_HEADER.getCode());

            // 2. 如果请求头没有，尝试从SkyWalking获取
            if (StrUtil.isEmpty(traceId)) {
                traceId = SkyWalkingLogUtil.getCurrentTraceId();
            }

            // 3. 如果SkyWalking也没有，生成一个UUID作为traceId
            if (!SkyWalkingLogUtil.isValidTraceId(traceId)) {
                traceId = IdUtil.fastSimpleUUID();
            }

            // 4. 将traceId放入MDC和响应头
            MDC.put(SkyWalkingConstants.TRACE_ID_MDC_KEY, traceId);
            response.setHeader(SecurityConstants.BaseSecurity.TRACE_ID_HEADER.getCode(), traceId);

            // 5. 记录请求开始
            log.info("请求开始: {} {}", request.getMethod(), request.getRequestURI());

            return true;
        } catch (Exception e) {
            log.error("TraceIdInterceptor处理失败", e);
            return true; // 继续处理请求
        }
    }

    /**
     * 在请求处理完成后执行
     * 1. 记录请求完成日志
     * 2. 清理MDC中的traceId
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  请求处理器
     * @param ex       异常对象（如有）
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        try {
            if (ObjectUtil.isNotNull(response)) {
                log.info("请求完成, 状态: {}", response.getStatus());
            } else {
                log.info("请求完成");
            }
            // 请求完成后清理MDC
            MDC.remove(SkyWalkingConstants.TRACE_ID_MDC_KEY);
        } catch (Exception e) {
            log.error("清理MDC失败", e);
        }
    }
}
