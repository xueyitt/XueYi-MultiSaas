## 使用示例

- 本地环境需自己下载skywalking的agent包, 并将javaagent指向skywalking-agent.jar（dockerFile默认构建了skywalking，只是默认关闭状态）
- 添加启动参数（修改为实际参数）
- skywalking.collector.backend_service为skywalking-collector服务地址
- skywalking.agent.service_name为服务名称
- skywalking.agent.sample_n_per_3_secs=-1 数据采集频率
- skywalking.logging.level=INFO 日志等级
- skywalking.enable=true 启动skywalking
```evnironment
-javaagent: /skywalking/agent/skywalking-agent.jar
-Dskywalking.collector.backend_service=127.0.0.1:11800
-Dskywalking.agent.sample_n_per_3_secs=-1
-Dskywalking.logging.level=INFO
-Dskywalking.enable=true
-Dskywalking.agent.service_name=xueyi-system
```
