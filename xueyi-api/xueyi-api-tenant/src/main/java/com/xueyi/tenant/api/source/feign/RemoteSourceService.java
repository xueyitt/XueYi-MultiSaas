package com.xueyi.tenant.api.source.feign;

import com.xueyi.common.core.web.feign.RemoteCacheService;
import com.xueyi.tenant.api.source.feign.factory.RemoteSourceFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * 租户服务 | 策略模块 | 数据源服务
 *
 * @author xueyi
 */
@FeignClient(contextId = "remoteSourceService", path = "/inner/source", value = "${xueyi.remote.service.tenant}", fallbackFactory = RemoteSourceFallbackFactory.class)
public interface RemoteSourceService extends RemoteCacheService {
}