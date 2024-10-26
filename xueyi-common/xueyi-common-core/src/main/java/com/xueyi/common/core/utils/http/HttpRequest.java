package com.xueyi.common.core.utils.http;

import cn.hutool.core.net.url.UrlBuilder;

/**
 * Http客户端工具类
 *
 * @author xueyi
 */
public class HttpRequest extends cn.hutool.http.HttpRequest {

    public HttpRequest(UrlBuilder url) {
        super(url);
    }
}
