package com.xueyi.common.liquibase.config;

import com.xueyi.common.core.utils.core.BooleanUtil;
import com.xueyi.common.core.utils.core.CollUtil;
import com.xueyi.common.core.utils.core.StrUtil;
import jakarta.annotation.Resource;
import liquibase.integration.spring.SpringLiquibase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.util.AntPathMatcher;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Liquibase配置类，使用Nacos中的数据库配置
 *
 * @author xueyi
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@EnableConfigurationProperties(LiquibaseProperties.class)
public class LiquibaseConfig {

    @Value("${spring.application.name:unknown-service}")
    private String applicationName;

    @Resource
    private DataSource dataSource;

    /**
     * 自定义Liquibase配置
     */
    @Bean
    public SpringLiquibase liquibase(LiquibaseProperties liquibaseProperties,
                                     ResourceLoader resourceLoader) {
        try {
            SpringLiquibase liquibase = new SpringLiquibase();
            liquibase.setDataSource(dataSource);

            // 设置变更日志路径，默认值为 db/changelog/db.changelog-*.yaml
            // 使用ResourcePatternResolver查找匹配的变更日志文件
            String changeLog;
            List<String> matchedFiles = findMatchingChangelogFiles(liquibaseProperties.getChangeLog());
            if (CollUtil.isNotEmpty(matchedFiles)) {
                // 创建临时主文件来包含所有子文件
                changeLog = createMasterChangelog(matchedFiles);
            } else {
                changeLog = liquibaseProperties.getChangeLog();
            }
            liquibase.setChangeLog(changeLog);

            // 检查变更日志文件是否存在
            if (BooleanUtil.isFalse(isChangeLogFileExists(changeLog, resourceLoader))) {
                log.warn("[Liquibase]变更日志文件不存在: {}, 停用配置", changeLog);
                liquibaseProperties.setEnabled(Boolean.FALSE);
            }

            liquibase.setDefaultSchema(liquibaseProperties.getDefaultSchema());
            liquibase.setDropFirst(liquibaseProperties.isDropFirst());
            liquibase.setShouldRun(liquibaseProperties.isEnabled());
            liquibase.setChangeLogParameters(liquibaseProperties.getParameters());
            liquibase.setRollbackFile(liquibaseProperties.getRollbackFile());
            liquibase.setResourceLoader(resourceLoader);

            return liquibase;
        } catch (Exception e) {
            log.error("[Liquibase]Failed to initialize Liquibase", e);
            throw new RuntimeException("[Liquibase]Failed to initialize Liquibase", e);
        }
    }

    /**
     * 使用ResourcePatternResolver查找匹配的变更日志文件
     *
     * @param changeLogPattern 变更日志模式，如"classpath:/db/changelog/db.changelog-*.yaml"
     * @return 匹配的变更日志文件列表
     */
    private List<String> findMatchingChangelogFiles(String changeLogPattern) {
        List<String> matchedFiles = new ArrayList<>();
        ResourcePatternResolver resourcePatternResolver = new PathMatchingResourcePatternResolver();
        AntPathMatcher pathMatcher = new AntPathMatcher();

        try {
            // 提取文件模式部分，去除"classpath:"前缀和具体文件名
            String pattern = changeLogPattern != null ?
                    changeLogPattern.replace("classpath:", "classpath*:") :
                    "classpath*:db/changelog/db.changelog-*.yaml";

            // 使用通配符模式查找所有匹配的文件
            org.springframework.core.io.Resource[] resources = resourcePatternResolver.getResources(pattern);

            for (org.springframework.core.io.Resource resource : resources) {
                try {
                    String filename = resource.getFilename();
                    if (filename != null) {
                        // 提取文件名模式用于匹配
                        String fileNamePattern = pattern.substring(pattern.lastIndexOf('/') + 1);
                        if (pathMatcher.match(fileNamePattern, filename)) {
                            matchedFiles.add(filename);
                            log.debug("[Liquibase]找到匹配的变更日志文件: {}", filename);
                        }
                    }
                } catch (Exception e) {
                    log.warn("[Liquibase]处理资源时出错: {}", resource.getDescription(), e);
                }
            }
        } catch (IOException e) {
            log.warn("[Liquibase]无法扫描变更日志文件", e);
        }

        log.info("[Liquibase]共找到 {} 个匹配的变更日志文件", matchedFiles.size());
        return matchedFiles;
    }

    /**
     * 创建主变更日志文件内容
     */
    private String createMasterChangelog(List<String> matchedFiles) {
        try {
            // 创建包含所有文件的主变更日志内容
            StringBuilder masterContent = new StringBuilder("databaseChangeLog:\n");

            for (String filename : matchedFiles) {
                if (filename.startsWith("db.changelog-") && filename.endsWith(".yaml")) {
                    masterContent.append("  - include:\n")
                            .append("      file: classpath:db/changelog/").append(filename).append("\n");
                }
            }

            String masterContentStr = masterContent.toString();
            log.info("[Liquibase]生成的主变更日志内容:\n{}", masterContentStr);

            // 根据运行环境确定基础目录
            Path baseDir;
            String runtimeMode;

            // 判断是否为jar环境
            String jarPath = LiquibaseConfig.class.getProtectionDomain().getCodeSource().getLocation().getPath();
            if (jarPath.endsWith(".jar")) {
                // jar环境：使用系统临时目录
                baseDir = Paths.get(System.getProperty("java.io.tmpdir"));
                runtimeMode = "JAR环境";
            } else {
                // 开发环境：使用项目根目录下的temp目录
                try {
                    Path projectRoot = Paths.get("").toAbsolutePath();
                    baseDir = projectRoot.resolve("target");
                    runtimeMode = "开发环境";
                } catch (Exception e) {
                    // fallback到系统临时目录
                    baseDir = Paths.get(System.getProperty("java.io.tmpdir"));
                    runtimeMode = "开发环境(fallback)";
                }
            }

            log.info("[Liquibase]运行环境: {}, 基础目录: {}", runtimeMode, baseDir.toAbsolutePath());

            // 创建两层目录结构：liquibase/applicationName
            Path liquibaseDir = baseDir.resolve("liquibase");
            Path tempDir = liquibaseDir.resolve(applicationName.replace(":", "_").replace("/", "_"));

            // 如果目录不存在则创建（包括父目录）
            if (!Files.exists(tempDir)) {
                Files.createDirectories(tempDir);
                log.info("[Liquibase]创建Liquibase临时目录: {}", tempDir.toAbsolutePath());
            }

            Path tempFile = tempDir.resolve("db.changelog-master-temp.yaml");
            // 写入内容到临时文件
            Files.writeString(tempFile, masterContentStr);

            log.info("[Liquibase]创建临时主变更日志文件: {}", tempFile.toAbsolutePath());
            return "file:" + tempFile.toAbsolutePath();

        } catch (Exception e) {
            log.error("[Liquibase]创建主变更日志文件失败", e);
            return "classpath:db/changelog/db.changelog-master.yaml";
        }
    }

    /**
     * 检查变更日志文件是否存在
     *
     * @param changeLog      变更日志路径
     * @param resourceLoader 资源加载器
     * @return 文件存在返回true，否则返回false
     */
    private boolean isChangeLogFileExists(String changeLog, ResourceLoader resourceLoader) {
        try {
            if (StrUtil.isBlank(changeLog)) {
                return false;
            }

            // 处理不同类型的路径
            String resourcePath = changeLog;
            if (changeLog.startsWith("file:")) {
                // 文件系统路径
                Path filePath = Paths.get(changeLog.substring(5));
                return Files.exists(filePath) && Files.isRegularFile(filePath);
            } else if (changeLog.startsWith("classpath:")) {
                // 类路径资源
                resourcePath = changeLog.substring(10); // 去除"classpath:"前缀
            }

            // 使用ResourceLoader检查资源是否存在
            org.springframework.core.io.Resource resource = resourceLoader.getResource(changeLog);
            return resource.exists();

        } catch (Exception e) {
            log.warn("[Liquibase]检查变更日志文件存在性时出错: {}", changeLog, e);
            return false;
        }
    }
}
