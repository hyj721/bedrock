# Bedrock Web 组件使用指南

## 引入依赖

### 方式一：Spring Boot 项目（推荐）

引入 starter，自动获得全局异常处理、统一返回体、i18n 支持：

```xml
<!-- 版本统一管理（放在 dependencyManagement 中） -->
<dependency>
    <groupId>io.github.hyj721</groupId>
    <artifactId>bedrock-bom</artifactId>
    <version>1.0-SNAPSHOT</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```

```xml
<!-- 实际引入（放在 dependencies 中） -->
<dependency>
    <groupId>io.github.hyj721</groupId>
    <artifactId>bedrock-spring-boot-starter-web</artifactId>
</dependency>
```

starter 会传递依赖 `bedrock-web-core`，无需重复引入。

### 方式二：非 Spring 项目

只需要 Result、异常类、错误码，不需要自动装配：

```xml
<dependency>
    <groupId>io.github.hyj721</groupId>
    <artifactId>bedrock-web-core</artifactId>
</dependency>
```

---

## 基本用法

### 返回成功响应

```java
@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/{id}")
    public Result<UserVO> getUser(@PathVariable Long id) {
        UserVO user = userService.getById(id);
        return Results.success(user);
    }

    @PostMapping
    public Result<Void> createUser(@RequestBody @Valid CreateUserRequest request) {
        userService.create(request);
        return Results.success();
    }
}
```

响应示例：

```json
{
    "code": "0",
    "message": null,
    "data": { "id": 1, "name": "张三" },
    "requestId": null
}
```

### 抛异常表达失败

不需要 try-catch，不需要手动构造失败 Result，直接抛异常即可：

```java
@Service
public class UserService {

    public UserVO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            // 使用默认错误码 A000001
            throw new ClientException("用户不存在");
        }
        return toVO(user);
    }

    public void bindPhone(Long userId, String phone) {
        boolean success = smsService.verify(phone);
        if (!success) {
            // 使用自定义错误码
            throw new ClientException("验证码已过期", UserErrorCode.SMS_CODE_EXPIRED);
        }
    }

    public OrderVO createOrder(Long userId) {
        try {
            return orderClient.create(userId);
        } catch (Exception e) {
            // 远程调用异常，携带原始 cause
            throw new RemoteException("订单服务调用失败", e, BaseErrorCode.REMOTE_ERROR);
        }
    }
}
```

框架自动捕获异常并返回：

```json
{
    "code": "A000001",
    "message": "用户不存在",
    "data": null,
    "requestId": null
}
```

---

## 自定义错误码

实现 `IErrorCode` 接口，按业务域定义错误码枚举：

```java
public enum UserErrorCode implements IErrorCode {

    USER_NOT_FOUND("A001001", "用户不存在"),
    USERNAME_DUPLICATE("A001002", "用户名已存在"),
    SMS_CODE_EXPIRED("A001003", "验证码已过期");

    private final String code;
    private final String message;

    UserErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String code() { return code; }

    @Override
    public String message() { return message; }
}
```

错误码编码规范：

| 前缀 | 含义 | 对应异常 | 示例 |
|------|------|---------|------|
| A    | 客户端错误（参数、权限等） | `ClientException` | A001001 |
| B    | 服务端错误（内部逻辑、DB等） | `ServiceException` | B001001 |
| C    | 远程调用错误（下游服务） | `RemoteException` | C001001 |

使用：

```java
throw new ClientException(UserErrorCode.USER_NOT_FOUND);
throw new ClientException("自定义消息覆盖默认值", UserErrorCode.USER_NOT_FOUND);
```

---

## 国际化（i18n）

框架根据请求头 `Accept-Language` 自动切换错误消息语言。

### 1. 添加资源文件

```
src/main/resources/
  ├── messages.properties           # 默认（中文）
  ├── messages_en.properties        # 英文
  └── messages_ja.properties        # 日文（按需）
```

### 2. 以 `error.{错误码}` 为 key

```properties
# messages.properties
error.A000001=用户端错误
error.A001001=用户不存在
error.B000001=系统执行出错
error.C000001=调用第三方服务出错

# messages_en.properties
error.A000001=Client error
error.A001001=User not found
error.B000001=Internal server error
error.C000001=Remote service error
```

### 3. 效果

```bash
# 中文（默认）
curl -H "Accept-Language: zh-CN" /users/999
# → { "code": "A001001", "message": "用户不存在" }

# 英文
curl -H "Accept-Language: en" /users/999
# → { "code": "A001001", "message": "User not found" }
```

不配置任何资源文件时，回退到异常/错误码中的默认消息，行为不变。

---

## 配置项

通过 `application.yml` 控制：

```yaml
bedrock:
  web:
    enabled: true                      # 整体开关，默认 true
    exception-handler:
      enabled: true                    # 全局异常处理器开关，默认 true
```

设为 `false` 后框架不注册对应 Bean，你可以完全自定义实现。

---

## 覆盖默认异常处理器

异常处理器通过 `@ConditionalOnMissingBean` 注册，自定义一个同类型的 Bean 即可覆盖：

```java
@Configuration
public class MyWebConfig {

    @Bean
    public GlobalExceptionHandler globalExceptionHandler(MessageSource messageSource) {
        return new MyGlobalExceptionHandler(messageSource);
    }
}
```

---

## 三种异常的选择

| 场景 | 异常类型 | 示例 |
|------|---------|------|
| 参数校验失败、权限不足、资源不存在 | `ClientException` | 用户名已存在、无权访问 |
| 内部逻辑错误、数据库异常、空指针 | `ServiceException` | 库存扣减失败、配置缺失 |
| 调用下游 HTTP/RPC 服务失败 | `RemoteException` | 支付网关超时、短信发送失败 |

选择原则：**谁的锅就抛谁的异常**。
