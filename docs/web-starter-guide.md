# Web Starter 使用指南

## 成功响应

```java
@GetMapping("/{id}")
public Result<UserVO> getUser(@PathVariable Long id) {
    return Results.success(userService.getById(id));
}
```

## 失败响应

直接抛异常，框架自动捕获并返回统一格式：

```java
throw new ClientException("用户不存在");
throw new ClientException("验证码已过期", UserErrorCode.SMS_CODE_EXPIRED);
throw new RemoteException("订单服务调用失败", e, BaseErrorCode.REMOTE_ERROR);
```

| 异常类型 | 语义 | 默认错误码 |
|---------|------|-----------|
| `ClientException` | 客户端错误（参数、权限） | A000001 |
| `ServiceException` | 服务端错误（内部逻辑） | B000001 |
| `RemoteException` | 远程调用错误（下游服务） | C000001 |

## 自定义错误码

```java
public enum UserErrorCode implements IErrorCode {
    USER_NOT_FOUND("A001001", "用户不存在"),
    USERNAME_DUPLICATE("A001002", "用户名已存在");

    // 省略构造函数和 code()/message() 实现
}
```

## 请求 ID 追踪

开箱即用，无需代码：

- 请求头有 `X-Request-Id` → 复用；没有 → 自动生成 UUID
- 自动写入 MDC、响应头、`Result.requestId`

日志中引用 MDC：

```xml
<pattern>%d{HH:mm:ss.SSS} [%X{requestId}] %-5level %logger{36} - %msg%n</pattern>
```

## i18n

放置资源文件，按 `error.{错误码}` 为 key，框架根据 `Accept-Language` 自动切换：

```properties
# messages.properties
error.A001001=用户不存在

# messages_en.properties
error.A001001=User not found
```

## 配置项

```yaml
bedrock:
  web:
    enabled: true                  # 整体开关
    exception-handler:
      enabled: true                # 全局异常处理器
    request-id:
      enabled: true                # requestId 追踪
```

所有组件均支持 `@ConditionalOnMissingBean`，自定义同类型 Bean 即可覆盖默认实现。
