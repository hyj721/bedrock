# Bedrock 快速接入

`pom.xml` 中引入 BOM 后，各组件无需指定版本：

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.github.hyj721</groupId>
            <artifactId>bedrock-bom</artifactId>
            <version>1.0-SNAPSHOT</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

| 组件 | artifactId | 说明 |
|------|-----------|------|
| Web Starter | `bedrock-spring-boot-starter-web` | 统一返回体、异常处理、requestId 追踪、i18n |
| Web Core | `bedrock-web-core` | 纯 Java 库（无 Spring 依赖） |
| Outbox Starter | `bedrock-outbox-spring-boot-starter` | Outbox 模式事务性消息 |
