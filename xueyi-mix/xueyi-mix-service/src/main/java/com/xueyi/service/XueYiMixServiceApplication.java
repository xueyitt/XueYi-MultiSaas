package com.xueyi.service;

import com.github.tobato.fastdfs.FdfsClientConfig;
import com.xueyi.common.security.annotation.EnableCustomConfig;
import com.xueyi.common.security.annotation.EnableResourceServer;
import com.xueyi.common.security.annotation.EnableRyFeignClients;
import com.xueyi.common.swagger.annotation.EnableCustomSwagger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * 融合业务模块
 *
 * @author xueyi
 */
@EnableCustomConfig
@EnableCustomSwagger
@EnableResourceServer
@EnableRyFeignClients
@ComponentScan(basePackages = {
        "com.xueyi.auth",
        "com.xueyi.system",
        "com.xueyi.tenant",
        "com.xueyi.job",
        "com.xueyi.file"
})
@Import({FdfsClientConfig.class})
@SpringBootApplication
public class XueYiMixServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(XueYiMixServiceApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  融合业务模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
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