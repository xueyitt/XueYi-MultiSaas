package com.xueyi.common.monitor.skywalking.config;

import com.xueyi.common.monitor.skywalking.constant.SkyWalkingConstants;
import com.xueyi.common.monitor.skywalking.util.SkyWalkingLogUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

/**
 * SkyWalking日志自动配置类
 * 用于在应用启动时检测并初始化SkyWalking日志上传功能
 *
 * @author xueyi
 */
@Slf4j
@Configuration
public class SkyWalkingLogConfig implements CommandLineRunner {

    @Override
    public void run(String... args) {
        try {
            // 检测SkyWalking日志上传功能是否启用
            boolean enableLogging = isSkyWalkingLoggingEnabled();

            if (enableLogging) {
                log.info("【SkyWalking初始化】检测到日志上传功能已启用，开始执行配置...");
                boolean success = SkyWalkingLogUtil.enableLogging();
                if (success) {
                    log.info("【SkyWalking初始化】日志上传功能配置成功");
                } else {
                    log.warn("【SkyWalking初始化】日志上传功能配置失败");
                }
            } else {
                log.info("【SkyWalking初始化】日志上传功能未启用（默认关闭状态）");
            }
        } catch (Exception e) {
            log.error("【SkyWalking初始化】配置过程中发生异常: {}", e.getMessage());
        }
    }

    /**
     * 判断SkyWalking日志上传功能是否启用
     * 优先通过JVM系统属性进行判断，若未设置则默认关闭
     *
     * @return 是否启用SkyWalking日志上传
     */
    private boolean isSkyWalkingLoggingEnabled() {
        // 1. 检查JVM系统属性（可通过启动参数配置）
        String sysProp = System.getProperty(SkyWalkingConstants.SKYWALKING_ENABLE);
        if (sysProp != null) {
            return Boolean.parseBoolean(sysProp);
        }

        // 2. 默认情况下不启用
        return false;
    }
}