# 定义基础镜像变量并设置默认值
ARG BASE_IMAGE=eclipse-temurin:17-jre

# 使用变量作为基础镜像
FROM ${BASE_IMAGE}

# author
MAINTAINER xueyi

# 设定时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 指定路径
WORKDIR /home/xueyi
# 复制jar文件到路径
COPY ./target/xueyi-modules-tenant-exec.jar /home/xueyi/xueyi-modules-tenant.jar

# 启动认证服务 生成安全随机数
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "xueyi-modules-tenant.jar"]