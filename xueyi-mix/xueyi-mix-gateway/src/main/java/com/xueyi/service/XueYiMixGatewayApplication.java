package com.xueyi.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 融合网关模块
 *
 * @author xueyi
 */
@ComponentScan(basePackages = {
        "com.xueyi.gateway",
        "com.xueyi.service"
})
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class XueYiMixGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(XueYiMixGatewayApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  融合网关模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "  _____     __   ____     __        \n" +
                "  \\   _\\   /  /  \\   \\   /  /   \n" +
                "  .-./ ). /  '    \\  _. /  '       \n" +
                "  \\ '_ .') .'      _( )_ .'        \n" +
                " (_ (_) _) '   ___(_ o _)'          \n" +
                "   /    \\   \\ |   |(_,_)'         \n" +
                "   `-'`-'    \\|   `-'  /           \n" +
                "  /  /   \\    \\\\      /          \n" +
                " '--'     '----'`-..-'              ");
    }
}